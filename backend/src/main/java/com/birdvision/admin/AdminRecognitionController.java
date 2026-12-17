package com.birdvision.admin;

import com.birdvision.common.ApiResponse;
import com.birdvision.common.PageResponse;
import com.birdvision.recognition.RecognitionService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/recognitions")
public class AdminRecognitionController {

    private final RecognitionService recognitionService;

    public AdminRecognitionController(RecognitionService recognitionService) {
        this.recognitionService = recognitionService;
    }

    @GetMapping
    public ApiResponse<PageResponse<RecognitionService.AdminRecognitionSummary>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String speciesName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(recognitionService.adminRecords(
                username, page, size, status, speciesName, startTime, endTime));
    }

    @GetMapping("/{id}")
    public ApiResponse<RecognitionService.AdminRecognitionView> detail(@PathVariable Long id) {
        return ApiResponse.ok(recognitionService.adminRecord(id));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(@PathVariable Long id) {
        RecognitionService.ImageResource image = recognitionService.openAdminImage(id);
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
        recognitionService.deleteByAdmin(authentication.getName(), id);
        return ApiResponse.ok("识别记录已删除", null);
    }
}
