package com.campus.model.dto;

public class AiReviewResult {

    private Integer riskLevel;   // 0低风险，1中风险，2高风险
    private String riskType;     // 广告引流、辱骂攻击、诈骗风险、隐私泄露、违法违规、无
    private String reason;       // AI判断原因
    private String suggestion;   // 可进入审核、人工复核、建议驳回

    public Integer getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(Integer riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getRiskType() {
        return riskType;
    }

    public void setRiskType(String riskType) {
        this.riskType = riskType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }
}