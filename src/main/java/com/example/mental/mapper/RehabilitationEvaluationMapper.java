package com.example.mental.mapper;

import com.example.mental.entity.RehabilitationEvaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RehabilitationEvaluationMapper {
    RehabilitationEvaluation findById(@Param("id") Long id);

    List<RehabilitationEvaluation> findAll(@Param("patientId") Long patientId,
                                           @Param("medicalId") Long medicalId);

    int insert(RehabilitationEvaluation evaluation);
}
