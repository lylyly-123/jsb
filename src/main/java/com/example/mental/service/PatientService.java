package com.example.mental.service;

import com.example.mental.entity.Patient;
import com.example.mental.entity.SysUser;

import java.util.List;

public interface PatientService {
    Patient findById(Long id);

    Patient findAccessible(Long id, SysUser currentUser);

    Patient findByFamilyUserId(Long familyUserId);

    List<Patient> list(String name, String riskLevel, String treatmentStatus, SysUser currentUser);

    void save(Patient patient, SysUser currentUser);

    void delete(Long id);
}
