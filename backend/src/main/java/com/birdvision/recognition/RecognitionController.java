package com.birdvision.recognition;

import com.birdvision.common.ApiResponse;
import com.birdvision.common.PageResponse;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/recognitions")
public class RecognitionController {

    private final RecognitionService recognitionService;

    public RecognitionController(RecognitionService recognitionService) {
        this.recognitionService = recognitionService;
    }

    @PostMapping
    public ApiResponse<RecognitionService.RecognitionView> recognize(
            Authentication authentication,
            @RequestPart("file") MultipartFile file) {
        return ApiResponse.ok("识别完成",
                recognitionService.recognize(authentication.getName(), file));
    }

    @GetMapping
    public ApiResponse<PageResponse<RecognitionService.RecognitionSummary>> myRecords(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String speciesName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ApiResponse.ok(recognitionService.myRecords(
                authentication.getName(), page, size, status, speciesName, startTime, endTime));
    }

    @GetMapping("/{id}")
    public ApiResponse<RecognitionService.RecognitionView> myRecord(
            Authentication authentication,
            @PathVariable Long id) {
        return ApiResponse.ok(recognitionService.myRecord(authentication.getName(), isAdmin(authentication), id));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(Authentication authentication, @PathVariable Long id) {
        RecognitionService.ImageResource image = recognitionService.openImage(
                authentication.getName(), isAdmin(authentication), id);
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(image.filename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new FileSystemResource(image.path()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(Authentication authentication, @PathVariable Long id) {
        recognitionService.delete(authentication.getName(), id);
        return ApiResponse.ok("识别记录已删除", null);
    }

    @PostMapping("/{id}/retry")
    public ApiResponse<RecognitionService.RecognitionView> retry(
            Authentication authentication,
            @PathVariable Long id) {
        return ApiResponse.ok("识别完成", recognitionService.retry(authentication.getName(), id));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}
