package com.birdvision.storage;

import com.birdvision.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

@Service
public class StorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png");
    private static final byte[] JPEG_MAGIC = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG_MAGIC = {(byte) 0x89, 0x50, 0x4E, 0x47};

    /** 解码后像素上限（与 AI 侧一致），在解码前按头部尺寸拒绝，防止解压炸弹吃满内存。 */
    private static final long MAX_IMAGE_PIXELS = 20_000_000L;

    private final Path uploadRoot;

    public StorageService(@Value("${app.storage.upload-dir:./uploads}") String uploadDir) {
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public StoredFile storeImage(MultipartFile file) {
        return storeIn(file, datedDirectory());
    }

    public StoredFile storeSpeciesImage(MultipartFile file) {
        return storeIn(file, Path.of("species").resolve(datedDirectory()));
    }

    private StoredFile storeIn(MultipartFile file, Path relativeDirectory) {
        String extension = validatedExtension(file);
        Path directory = uploadRoot.resolve(relativeDirectory).normalize();
        if (!directory.startsWith(uploadRoot)) {
            throw BusinessException.badRequest("文件保存路径无效");
        }

        String storedName = java.util.UUID.randomUUID() + storedExtension(extension);
        Path target = directory.resolve(storedName).normalize();
        try {
            Files.createDirectories(directory);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new IllegalStateException("图片保存失败", exception);
        }

        return new StoredFile(target, uploadRoot.relativize(target).toString().replace('\\', '/'));
    }

    private Path datedDirectory() {
        LocalDate today = LocalDate.now();
        return Path.of(
                String.valueOf(today.getYear()),
                String.format(Locale.ROOT, "%02d", today.getMonthValue()));
    }

    public StoredImage loadStored(String relativePath) {
        Path path = resolveStored(relativePath);
        if (!Files.isRegularFile(path)) {
            throw BusinessException.badRequest("图片文件不存在");
        }
        return new StoredImage(path, contentType(path));
    }

    public void deleteStored(String relativePath) {
        try {
            Files.deleteIfExists(resolveStored(relativePath));
        } catch (IOException exception) {
            throw new IllegalStateException("图片删除失败", exception);
        }
    }

    public Path resolveStored(String relativePath) {
        if (relativePath == null
                || relativePath.isBlank()
                || relativePath.indexOf('\\') >= 0
                || relativePath.indexOf(':') >= 0
                || relativePath.contains("..")) {
            throw BusinessException.badRequest("图片文件不存在");
        }
        Path relative = Path.of(relativePath);
        if (relative.isAbsolute() || relative.getRoot() != null) {
            throw BusinessException.badRequest("图片文件不存在");
        }
        Path resolved = uploadRoot.resolve(relative).normalize();
        if (!resolved.startsWith(uploadRoot)) {
            throw BusinessException.badRequest("图片文件不存在");
        }
        return resolved;
    }

    private String contentType(Path path) {
        String filename = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (filename.endsWith(".png")) {
            return "image/png";
        }
        return "image/jpeg";
    }

    private String validatedExtension(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw BusinessException.badRequest("请选择需要识别的图片");
        }
        String extension = extensionOf(file.getOriginalFilename());
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension)) {
            throw BusinessException.badRequest("仅支持 JPG、JPEG 和 PNG 图片");
        }
        if (!contentTypeMatches(extension, file.getContentType())) {
            throw BusinessException.badRequest("仅支持 JPG、JPEG 和 PNG 图片");
        }
        try {
            if (!magicMatches(extension, readHeader(file))) {
                throw BusinessException.badRequest("上传文件不是有效图片");
            }
            rejectOversized(file);
            if (ImageIO.read(file.getInputStream()) == null) {
                throw BusinessException.badRequest("上传文件不是有效图片");
            }
        } catch (IOException exception) {
            throw BusinessException.badRequest("无法读取上传图片");
        }
        return extension;
    }

    /**
     * 解码前读取图片头部尺寸，拒绝像素过大的图片（解压炸弹：几十 KB 的高分辨率 PNG
     * 解码后可达上百 MB，只卡压缩字节的 10MB 限制形同虚设）。
     */
    private void rejectOversized(MultipartFile file) {
        try (ImageInputStream input = ImageIO.createImageInputStream(file.getInputStream())) {
            if (input == null) {
                throw BusinessException.badRequest("上传文件不是有效图片");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw BusinessException.badRequest("上传文件不是有效图片");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                if (pixels > MAX_IMAGE_PIXELS) {
                    throw BusinessException.badRequest("图片像素过大，请上传不超过 2000 万像素的图片");
                }
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw BusinessException.badRequest("无法读取上传图片");
        }
    }

    private String extensionOf(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return null;
        }
        String name = originalFilename.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return null;
        }
        return name.substring(dot).toLowerCase(Locale.ROOT);
    }

    private boolean contentTypeMatches(String extension, String contentType) {
        if (contentType == null) {
            return false;
        }
        String normalized = contentType.toLowerCase(Locale.ROOT);
        int semicolon = normalized.indexOf(';');
        if (semicolon >= 0) {
            normalized = normalized.substring(0, semicolon).trim();
        }
        if (".png".equals(extension)) {
            return "image/png".equals(normalized);
        }
        return "image/jpeg".equals(normalized);
    }

    private byte[] readHeader(MultipartFile file) throws IOException {
        try (InputStream input = file.getInputStream()) {
            return input.readNBytes(8);
        }
    }

    private boolean magicMatches(String extension, byte[] header) {
        if (".png".equals(extension)) {
            return startsWith(header, PNG_MAGIC);
        }
        return startsWith(header, JPEG_MAGIC);
    }

    private boolean startsWith(byte[] header, byte[] magic) {
        if (header.length < magic.length) {
            return false;
        }
        for (int index = 0; index < magic.length; index++) {
            if (header[index] != magic[index]) {
                return false;
            }
        }
        return true;
    }

    private String storedExtension(String extension) {
        return ".png".equals(extension) ? ".png" : ".jpg";
    }

    public record StoredFile(Path absolutePath, String relativePath) {
    }

    public record StoredImage(Path path, String contentType) {
    }
}
