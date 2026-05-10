package com.example.mental.service;

import com.example.mental.entity.RehabilitationEvaluation;
import com.example.mental.entity.SysUser;

import java.util.List;

public interface RehabilitationEvaluationService {
    List<RehabilitationEvaluation> list(Long patientId, SysUser currentUser);

    void save(RehabilitationEvaluation evaluation, SysUser currentUser);
}
