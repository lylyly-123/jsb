package com.example.mental.service;

import com.example.mental.entity.SysUser;

import java.util.Map;

public interface StatisticsService {
    Map<String, Object> overview(SysUser currentUser);
}
