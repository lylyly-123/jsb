package com.example.mental.entity;

import com.example.mental.util.DictUtil;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FollowupPlan {
    private Long id;
    private Long patientId;
    private Long medicalId;
    private LocalDate planDate;
    private String followupType;
    private String planContent;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String patientName;
    private String medicalName;
    private String riskLevel;

    public String getFollowupTypeLabel() {
        return DictUtil.label(DictUtil.FOLLOWUP_TYPES, followupType);
    }

    public String getEffectiveStatus() {
        if ("PENDING".equals(status) && planDate != null && planDate.isBefore(LocalDate.now())) {
            return "OVERDUE";
        }
        return status;
    }

    public String getEffectiveStatusLabel() {
        return DictUtil.label(DictUtil.PLAN_STATUS, getEffectiveStatus());
    }

    public boolean isOverdue() {
        return "OVERDUE".equals(getEffectiveStatus());
    }
}
