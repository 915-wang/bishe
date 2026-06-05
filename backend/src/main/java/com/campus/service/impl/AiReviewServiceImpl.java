package com.campus.service.impl;

import com.campus.config.ArkAiProperties;
import com.campus.model.dto.AiReviewResult;
import com.campus.service.AiReviewService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiReviewServiceImpl implements AiReviewService {

    private final ArkAiProperties arkAiProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    public AiReviewServiceImpl(ArkAiProperties arkAiProperties) {
        this.arkAiProperties = arkAiProperties;
    }

    @Override
    public AiReviewResult reviewContent(String title, String content, String category) {
        try {
            String prompt = buildPrompt(title, content, category);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(arkAiProperties.getApiKey());

            Map<String, Object> body = new HashMap<>();
            body.put("model", arkAiProperties.getModel());

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(buildMessage("system", "你是校园信息共享平台的内容审核助手，只能返回JSON格式结果。"));
            messages.add(buildMessage("user", prompt));
            body.put("messages", messages);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    arkAiProperties.getBaseUrl(),
                    request,
                    String.class
            );

            return parseResponse(response.getBody());
        } catch (Exception e) {
            return fallbackResult();
        }
    }

    private Map<String, String> buildMessage(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private String buildPrompt(String title, String content, String category) {
        return "请对以下校园信息发布内容进行审核，判断是否存在广告引流、辱骂攻击、诈骗风险、隐私泄露、违法违规、无效灌水等问题。"
                + "请只返回JSON，不要输出其他文字。"
                + "JSON格式如下：{\"riskLevel\":0,\"riskType\":\"无\",\"reason\":\"内容正常\",\"suggestion\":\"人工复核\"}。"
                + "风险等级说明：0低风险，1中风险，2高风险。"
                + "标题：" + safe(title)
                + "；内容：" + safe(content)
                + "；分类：" + safe(category);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private AiReviewResult parseResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode choices = root.path("choices");

        if (!choices.isArray() || choices.size() == 0) {
            return fallbackResult();
        }

        String content = choices.get(0).path("message").path("content").asText();

        int start = content.indexOf("{");
        int end = content.lastIndexOf("}");
        if (start >= 0 && end > start) {
            content = content.substring(start, end + 1);
        }

        AiReviewResult result = objectMapper.readValue(content, AiReviewResult.class);

        if (result.getRiskLevel() == null) {
            result.setRiskLevel(1);
        }
        if (result.getRiskType() == null || result.getRiskType().trim().length() == 0) {
            result.setRiskType("未知");
        }
        if (result.getReason() == null || result.getReason().trim().length() == 0) {
            result.setReason("AI未返回明确原因");
        }
        if (result.getSuggestion() == null || result.getSuggestion().trim().length() == 0) {
            result.setSuggestion("人工复核");
        }

        return result;
    }

    private AiReviewResult fallbackResult() {
        AiReviewResult result = new AiReviewResult();
        result.setRiskLevel(1);
        result.setRiskType("AI审核异常");
        result.setReason("AI审核服务调用失败，需管理员人工复核");
        result.setSuggestion("人工复核");
        return result;
    }
}