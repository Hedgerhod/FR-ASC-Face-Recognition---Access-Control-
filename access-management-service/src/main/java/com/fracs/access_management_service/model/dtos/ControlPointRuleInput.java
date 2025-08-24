package com.fracs.access_management_service.model.dtos;

import java.util.List;

public class ControlPointRuleInput {
    private Long controlPointId;
    private List<Long> ruleIds;

    public Long getControlPointId() { return controlPointId; }
    public void setControlPointId(Long controlPointId) { this.controlPointId = controlPointId; }
    public List<Long> getRuleIds() { return ruleIds; }
    public void setRuleIds(List<Long> ruleIds) { this.ruleIds = ruleIds; }
} 