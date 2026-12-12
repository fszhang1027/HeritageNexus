package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.common.exception.CustomException;
import com.sheng.heritagenexus.service.FileStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FileController {
    private final FileStorage storage;

    @OperationLog(module = "文件管理", action = "上传")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return Result.success(storage.save(file));
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> download(@PathVariable String fileName) {
        Path path = storage.find(fileName);
        if (path == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(fileName, StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(path));
    }

    @OperationLog(module = "文件管理", action = "编辑器上传")
    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload(@RequestParam("file") MultipartFile file) {
        try {
            String url = storage.save(file);
            return Map.of("errno", 0, "data", List.of(Map.of("url", url)));
        } catch (CustomException invalid) {
            return Map.of("errno", 1, "message", invalid.getMsg(), "data", List.of());
        } catch (IOException ex) {
            log.error("富文本附件保存失败", ex);
            return Map.of("errno", 1, "message", "文件上传失败", "data", List.of());
        }
    }
}
