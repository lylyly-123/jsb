package com.example.mental.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class DictUtil {
    public static final Map<String, String> ROLES = orderedMap(
            "ADMIN", "系统管理员",
            "MEDICAL", "医护人员",
            "FAMILY", "患者家属"
    );

    public static final Map<String, String> RISK_LEVELS = orderedMap(
            "LOW", "低风险",
            "MEDIUM", "中风险",
            "HIGH", "高风险"
    );

    public static final Map<String, String> TREATMENT_STATUS = orderedMap(
            "STABLE", "稳定",
            "FOLLOWING", "随访中",
            "WARNING", "需关注",
            "CLOSED", "结案"
    );

    public static final Map<String, String> FOLLOWUP_TYPES = orderedMap(
            "PHONE", "电话随访",
            "HOME_VISIT", "入户随访",
            "OUTPATIENT", "门诊随访",
            "ONLINE", "线上随访"
    );

    public static final Map<String, String> PLAN_STATUS = orderedMap(
            "PENDING", "待随访",
            "COMPLETED", "已完成",
            "CANCELLED", "已取消",
            "OVERDUE", "已逾期"
    );

    private DictUtil() {
    }

    public static String label(Map<String, String> dict, String code) {
        return dict.getOrDefault(code, code == null ? "" : code);
    }

    private static Map<String, String> orderedMap(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return map;
    }
}
