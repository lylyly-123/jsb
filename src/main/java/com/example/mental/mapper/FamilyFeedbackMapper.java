package com.example.mental.mapper;

import com.example.mental.entity.FamilyFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FamilyFeedbackMapper {
    List<FamilyFeedback> findAll(@Param("patientId") Long patientId,
                                 @Param("medicalId") Long medicalId,
                                 @Param("familyUserId") Long familyUserId);

    int insert(FamilyFeedback feedback);
}
