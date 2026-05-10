package com.example.mental.entity;

import com.example.mental.util.DictUtil;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Patient {
    private Long id;
    private String name;
    private String gender;
    private Integer age;
    private String idCard;
    private String phone;
    private String guardianName;
    private String guardianPhone;
    private String address;
    private String diagnosisType;
    private String riskLevel;
    private String treatmentStatus;
    private Long responsibleMedicalId;
    private Long familyUserId;
    private String remark;
    private Integer deleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String responsibleMedicalName;
    private String familyUserName;

    public String getRiskLevelLabel() {
        return DictUtil.label(DictUtil.RISK_LEVELS, riskLevel);
    }

    public String getTreatmentStatusLabel() {
        return DictUtil.label(DictUtil.TREATMENT_STATUS, treatmentStatus);
    }
}
