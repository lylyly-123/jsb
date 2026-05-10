package com.example.mental.service;

import com.example.mental.entity.FollowupPlan;
import com.example.mental.entity.SysUser;

import java.util.List;

public interface FollowupPlanService {
    FollowupPlan findById(Long id);

    FollowupPlan findAccessible(Long id, SysUser currentUser);

    List<FollowupPlan> list(Long patientId, String status, SysUser currentUser);

    List<FollowupPlan> upcoming(SysUser currentUser, int limit);

    void save(FollowupPlan plan, SysUser currentUser);

    void cancel(Long id, SysUser currentUser);
}
