package com.example.mental.mapper;

import com.example.mental.entity.FollowupPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface FollowupPlanMapper {
    FollowupPlan findById(@Param("id") Long id);

    FollowupPlan findAccessibleById(@Param("id") Long id,
                                    @Param("medicalId") Long medicalId,
                                    @Param("familyUserId") Long familyUserId);

    List<FollowupPlan> findAll(@Param("patientId") Long patientId,
                               @Param("medicalId") Long medicalId,
                               @Param("familyUserId") Long familyUserId,
                               @Param("status") String status);

    List<FollowupPlan> findUpcoming(@Param("medicalId") Long medicalId,
                                    @Param("familyUserId") Long familyUserId,
                                    @Param("limit") Integer limit);

    int insert(FollowupPlan plan);

    int update(FollowupPlan plan);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int countPending(@Param("medicalId") Long medicalId);

    int countCompleted(@Param("medicalId") Long medicalId);

    int countOverdue(@Param("medicalId") Long medicalId, @Param("today") LocalDate today);

    List<Map<String, Object>> countByStatus(@Param("medicalId") Long medicalId, @Param("today") LocalDate today);
}
