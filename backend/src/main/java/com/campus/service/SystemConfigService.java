package com.campus.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.entity.SystemConfig;
import com.campus.mapper.SystemConfigMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SystemConfigService extends ServiceImpl<SystemConfigMapper, SystemConfig> {

    public String getValue(String key, String defaultValue) {
        SystemConfig config = getOne(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key));
        return config != null ? config.getConfigValue() : defaultValue;
    }

    public Map<String, String> getAllConfigs() {
        return list().stream().collect(Collectors.toMap(SystemConfig::getConfigKey, c -> c.getConfigValue() != null ? c.getConfigValue() : ""));
    }

    public void saveConfig(String key, String value) {
        SystemConfig config = getOne(new LambdaQueryWrapper<SystemConfig>().eq(SystemConfig::getConfigKey, key));
        if (config == null) {
            config = new SystemConfig();
            config.setConfigKey(key);
        }
        config.setConfigValue(value);
        saveOrUpdate(config);
    }

    public void batchSave(Map<String, String> configs) {
        configs.forEach(this::saveConfig);
    }
}
