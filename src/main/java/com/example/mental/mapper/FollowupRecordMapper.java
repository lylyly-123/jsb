package com.example.mental.mapper;

import com.example.mental.entity.FollowupRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface FollowupRecordMapper {
    FollowupRecord findById(@Param("id") Long id);

    FollowupRecord findByPlanId(@Param("planId") Long planId);

    List<FollowupRecord> findAll(@Param("patientId") Long patientId,
                                 @Param("medicalId") Long medicalId,
                                 @Param("familyUserId") Long familyUserId,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);

    int insert(FollowupRecord record);

    int countByPatient(@Param("patientId") Long patientId);

    int countRecent(@Param("medicalId") Long medicalId, @Param("startDate") LocalDate startDate);

    List<Map<String, Object>> countLast7Days(@Param("medicalId") Long medicalId, @Param("startDate") LocalDate startDate);
}
