package com.example.mental.service.impl;

import com.example.mental.entity.Patient;
import com.example.mental.entity.SysUser;
import com.example.mental.mapper.FollowupRecordMapper;
import com.example.mental.mapper.PatientMapper;
import com.example.mental.service.PatientService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class PatientServiceImpl implements PatientService {
    private final PatientMapper patientMapper;
    private final FollowupRecordMapper recordMapper;

    public PatientServiceImpl(PatientMapper patientMapper, FollowupRecordMapper recordMapper) {
        this.patientMapper = patientMapper;
        this.recordMapper = recordMapper;
    }

    @Override
    public Patient findById(Long id) {
        return patientMapper.findById(id);
    }

    @Override
    public Patient findAccessible(Long id, SysUser currentUser) {
        if ("ADMIN".equals(currentUser.getRole())) {
            return patientMapper.findById(id);
        }
        if ("MEDICAL".equals(currentUser.getRole())) {
            return patientMapper.findAccessibleById(id, currentUser.getId(), null);
        }
        return patientMapper.findAccessibleById(id, null, currentUser.getId());
    }

    @Override
    public Patient findByFamilyUserId(Long familyUserId) {
        return patientMapper.findByFamilyUserId(familyUserId);
    }

    @Override
    public List<Patient> list(String name, String riskLevel, String treatmentStatus, SysUser currentUser) {
        Long medicalId = "MEDICAL".equals(currentUser.getRole()) ? currentUser.getId() : null;
        Long familyUserId = "FAMILY".equals(currentUser.getRole()) ? currentUser.getId() : null;
        return patientMapper.findAll(name, riskLevel, treatmentStatus, medicalId, familyUserId);
    }

    @Override
    public void save(Patient patient, SysUser currentUser) {
        if (!StringUtils.hasText(patient.getName()) || !StringUtils.hasText(patient.getIdCard())) {
            throw new IllegalArgumentException("患者姓名和身份证号不能为空");
        }
        if (patientMapper.countByIdCard(patient.getIdCard(), patient.getId()) > 0) {
            throw new IllegalArgumentException("身份证号已存在");
        }
        if ("MEDICAL".equals(currentUser.getRole())) {
            patient.setResponsibleMedicalId(currentUser.getId());
        }
        if (patient.getResponsibleMedicalId() == null) {
            throw new IllegalArgumentException("请选择负责医护人员");
        }
        if (patient.getId() == null) {
            patientMapper.insert(patient);
        } else {
            Patient old = findAccessible(patient.getId(), currentUser);
            if (old == null) {
                throw new IllegalArgumentException("无权编辑该患者");
            }
            patientMapper.update(patient);
        }
    }

    @Override
    public void delete(Long id) {
        if (recordMapper.countByPatient(id) > 0) {
            throw new IllegalArgumentException("该患者已有随访记录，不能直接删除，可在论文中说明此处采用逻辑删除策略");
        }
        patientMapper.logicalDelete(id);
    }
}
