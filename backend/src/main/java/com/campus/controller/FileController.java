package com.campus.controller;

import com.campus.common.R;
import com.campus.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public R<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileService.upload(file);
            return R.ok(url);
        } catch (Exception e) {
            return R.fail("文件上传失败：" + e.getMessage());
        }
    }
}
