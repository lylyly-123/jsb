package com.example.mental.config;

import com.example.mental.util.DictUtil;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute("roles")
    public Map<String, String> roles() {
        return DictUtil.ROLES;
    }

    @ModelAttribute("riskLevels")
    public Map<String, String> riskLevels() {
        return DictUtil.RISK_LEVELS;
    }

    @ModelAttribute("treatmentStatuses")
    public Map<String, String> treatmentStatuses() {
        return DictUtil.TREATMENT_STATUS;
    }

    @ModelAttribute("followupTypes")
    public Map<String, String> followupTypes() {
        return DictUtil.FOLLOWUP_TYPES;
    }

    @ModelAttribute("planStatuses")
    public Map<String, String> planStatuses() {
        return DictUtil.PLAN_STATUS;
    }
}
