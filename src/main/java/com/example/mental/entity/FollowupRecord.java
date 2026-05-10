package com.example.mental.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FollowupRecord {
    private Long id;
    private Long planId;
    private Long patientId;
    private Long medicalId;
    private LocalDate followupDate;
    private String moodStatus;
    private String medicationStatus;
    private String sleepStatus;
    private String abnormalBehavior;
    private String rehabilitationStatus;
    private String followupResult;
    private String nextAdvice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String patientName;
    private String medicalName;
    private LocalDate planDate;
    private String followupType;
}
