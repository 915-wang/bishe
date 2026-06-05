package com.campus.controller.admin;

import com.campus.common.R;
import com.campus.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/system")
@RequiredArgsConstructor
public class AdminSystemController {

    private final SystemConfigService systemConfigService;

    @GetMapping("/config")
    public R<Map<String, String>> getConfig() {
        return R.ok(systemConfigService.getAllConfigs());
    }

    @PostMapping("/config")
    public R<?> saveConfig(@RequestBody Map<String, String> configs) {
        systemConfigService.batchSave(configs);
        return R.ok();
    }
}
