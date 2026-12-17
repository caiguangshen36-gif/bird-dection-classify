package com.birdvision.storage;

import com.birdvision.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StorageServiceTest {

    @TempDir
    Path uploadRoot;

    @Test
    void storesRealPngAndRejectsTraversal() throws Exception {
        StorageService storageService = new StorageService(uploadRoot.toString());
        byte[] png = image("png");

        StorageService.StoredFile stored = storageService.storeImage(
                new MockMultipartFile("file", "bird.png", "image/png", png));

        assertThat(stored.relativePath()).doesNotContain("..");
        assertThat(stored.relativePath()).endsWith(".png");
        assertThat(storageService.loadStored(stored.relativePath()).contentType()).isEqualTo("image/png");

        assertThatThrownBy(() -> storageService.resolveStored("../application.yml"))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> storageService.resolveStored("..\\windows\\win.ini"))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> storageService.resolveStored("/etc/passwd"))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> storageService.resolveStored("C:/Windows/win.ini"))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void checksExtensionMimeAndImageContent() throws Exception {
        StorageService storageService = new StorageService(uploadRoot.toString());
        byte[] png = image("png");
        byte[] jpeg = image("jpg");

        assertThatThrownBy(() -> storageService.storeImage(
                new MockMultipartFile("file", "notes.txt", "image/jpeg", jpeg)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("仅支持 JPG、JPEG 和 PNG 图片");
        assertThatThrownBy(() -> storageService.storeImage(
                new MockMultipartFile("file", "bird.png", "image/jpeg", png)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("仅支持 JPG、JPEG 和 PNG 图片");
        assertThatThrownBy(() -> storageService.storeImage(
                new MockMultipartFile("file", "bird.jpg", "image/jpeg", png)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("上传文件不是有效图片");
        assertThatThrownBy(() -> storageService.storeImage(
                new MockMultipartFile("file", "empty.png", "image/png", new byte[0])))
                .isInstanceOf(BusinessException.class)
                .hasMessage("请选择需要识别的图片");

        StorageService.StoredFile jpegFile = storageService.storeImage(
                new MockMultipartFile("file", "bird.jpeg", "image/jpeg", jpeg));
        assertThat(jpegFile.relativePath()).endsWith(".jpg");
    }

    private byte[] image(String format) throws Exception {
        BufferedImage image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(image, format, output);
        return output.toByteArray();
    }
}
