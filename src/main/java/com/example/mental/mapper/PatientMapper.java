package com.example.mental.mapper;

import com.example.mental.entity.Patient;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PatientMapper {
    Patient findById(@Param("id") Long id);

    Patient findAccessibleById(@Param("id") Long id,
                               @Param("responsibleMedicalId") Long responsibleMedicalId,
                               @Param("familyUserId") Long familyUserId);

    Patient findByFamilyUserId(@Param("familyUserId") Long familyUserId);

    List<Patient> findAll(@Param("name") String name,
                          @Param("riskLevel") String riskLevel,
                          @Param("treatmentStatus") String treatmentStatus,
                          @Param("responsibleMedicalId") Long responsibleMedicalId,
                          @Param("familyUserId") Long familyUserId);

    int countByIdCard(@Param("idCard") String idCard, @Param("excludeId") Long excludeId);

    int insert(Patient patient);

    int update(Patient patient);

    int logicalDelete(@Param("id") Long id);

    int countAll(@Param("responsibleMedicalId") Long responsibleMedicalId);

    int countHighRisk(@Param("responsibleMedicalId") Long responsibleMedicalId);

    List<Map<String, Object>> countByRisk(@Param("responsibleMedicalId") Long responsibleMedicalId);
}
