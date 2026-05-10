package com.example.mental.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class RehabilitationEvaluation {
    private Long id;
    private Long patientId;
    private Long medicalId;
    private LocalDate evaluationDate;
    private Integer selfCareScore;
    private Integer socialFunctionScore;
    private Integer medicationComplianceScore;
    private Integer emotionalStabilityScore;
    private Integer totalScore;
    private String evaluationLevel;
    private String suggestion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String patientName;
    private String medicalName;
}
