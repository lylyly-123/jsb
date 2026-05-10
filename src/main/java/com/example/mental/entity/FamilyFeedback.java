package com.example.mental.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FamilyFeedback {
    private Long id;
    private Long patientId;
    private Long familyUserId;
    private LocalDate feedbackDate;
    private String moodDescription;
    private String medicationFeedback;
    private String sleepFeedback;
    private String abnormalDescription;
    private String otherFeedback;
    private LocalDateTime createdAt;

    private String patientName;
    private String familyName;
}
