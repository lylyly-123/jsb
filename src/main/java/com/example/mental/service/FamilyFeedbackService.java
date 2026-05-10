package com.example.mental.service;

import com.example.mental.entity.FamilyFeedback;
import com.example.mental.entity.SysUser;

import java.util.List;

public interface FamilyFeedbackService {
    List<FamilyFeedback> list(Long patientId, SysUser currentUser);

    void save(FamilyFeedback feedback, SysUser currentUser);
}
