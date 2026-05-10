DROP TABLE IF EXISTS family_feedback;
DROP TABLE IF EXISTS rehabilitation_evaluation;
DROP TABLE IF EXISTS followup_record;
DROP TABLE IF EXISTS followup_plan;
DROP TABLE IF EXISTS patient;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL COMMENT 'ADMIN/MEDICAL/FAMILY',
    phone VARCHAR(20),
    email VARCHAR(100),
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1 enabled, 0 disabled',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_role (role),
    INDEX idx_user_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE patient (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    age INT NOT NULL,
    id_card VARCHAR(30) NOT NULL UNIQUE,
    phone VARCHAR(20),
    guardian_name VARCHAR(50),
    guardian_phone VARCHAR(20),
    address VARCHAR(255),
    diagnosis_type VARCHAR(80),
    risk_level VARCHAR(20) NOT NULL COMMENT 'LOW/MEDIUM/HIGH',
    treatment_status VARCHAR(20) NOT NULL COMMENT 'STABLE/FOLLOWING/WARNING/CLOSED',
    responsible_medical_id BIGINT NOT NULL,
    family_user_id BIGINT,
    remark VARCHAR(500),
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_patient_medical FOREIGN KEY (responsible_medical_id) REFERENCES sys_user(id),
    CONSTRAINT fk_patient_family FOREIGN KEY (family_user_id) REFERENCES sys_user(id),
    INDEX idx_patient_medical (responsible_medical_id),
    INDEX idx_patient_family (family_user_id),
    INDEX idx_patient_risk (risk_level),
    INDEX idx_patient_status (treatment_status),
    INDEX idx_patient_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者基础信息表';

CREATE TABLE followup_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    medical_id BIGINT NOT NULL,
    plan_date DATE NOT NULL,
    followup_type VARCHAR(30) NOT NULL COMMENT 'PHONE/HOME_VISIT/OUTPATIENT/ONLINE',
    plan_content VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/COMPLETED/CANCELLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_plan_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_plan_medical FOREIGN KEY (medical_id) REFERENCES sys_user(id),
    INDEX idx_plan_patient (patient_id),
    INDEX idx_plan_medical (medical_id),
    INDEX idx_plan_date (plan_date),
    INDEX idx_plan_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='随访计划表';

CREATE TABLE followup_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    medical_id BIGINT NOT NULL,
    followup_date DATE NOT NULL,
    mood_status VARCHAR(200),
    medication_status VARCHAR(200),
    sleep_status VARCHAR(200),
    abnormal_behavior VARCHAR(300),
    rehabilitation_status VARCHAR(300),
    followup_result VARCHAR(500),
    next_advice VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_record_plan FOREIGN KEY (plan_id) REFERENCES followup_plan(id),
    CONSTRAINT fk_record_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_record_medical FOREIGN KEY (medical_id) REFERENCES sys_user(id),
    UNIQUE KEY uk_record_plan (plan_id),
    INDEX idx_record_patient (patient_id),
    INDEX idx_record_medical (medical_id),
    INDEX idx_record_date (followup_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='随访记录表';

CREATE TABLE rehabilitation_evaluation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    medical_id BIGINT NOT NULL,
    evaluation_date DATE NOT NULL,
    self_care_score INT NOT NULL,
    social_function_score INT NOT NULL,
    medication_compliance_score INT NOT NULL,
    emotional_stability_score INT NOT NULL,
    total_score INT NOT NULL,
    evaluation_level VARCHAR(20) NOT NULL,
    suggestion VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_eval_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_eval_medical FOREIGN KEY (medical_id) REFERENCES sys_user(id),
    INDEX idx_eval_patient (patient_id),
    INDEX idx_eval_medical (medical_id),
    INDEX idx_eval_date (evaluation_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='康复评估表';

CREATE TABLE family_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    patient_id BIGINT NOT NULL,
    family_user_id BIGINT NOT NULL,
    feedback_date DATE NOT NULL,
    mood_description VARCHAR(300),
    medication_feedback VARCHAR(300),
    sleep_feedback VARCHAR(300),
    abnormal_description VARCHAR(300),
    other_feedback VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_patient FOREIGN KEY (patient_id) REFERENCES patient(id),
    CONSTRAINT fk_feedback_family FOREIGN KEY (family_user_id) REFERENCES sys_user(id),
    INDEX idx_feedback_patient (patient_id),
    INDEX idx_feedback_family (family_user_id),
    INDEX idx_feedback_date (feedback_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家属反馈表';
