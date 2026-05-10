-- 默认密码均为 admin123，使用 SHA-256 种子哈希保存；系统新增用户密码使用 BCrypt。
INSERT INTO sys_user (id, username, password_hash, real_name, role, phone, email, status) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '系统管理员', 'ADMIN', '13800000000', 'admin@example.com', 1),
(2, 'doctor01', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '李医生', 'MEDICAL', '13800000001', 'doctor01@example.com', 1),
(3, 'doctor02', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '王护士', 'MEDICAL', '13800000002', 'doctor02@example.com', 1),
(4, 'family01', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '张家属', 'FAMILY', '13800000003', 'family01@example.com', 1),
(5, 'family02', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '刘家属', 'FAMILY', '13800000004', 'family02@example.com', 1);

INSERT INTO patient (id, name, gender, age, id_card, phone, guardian_name, guardian_phone, address, diagnosis_type, risk_level, treatment_status, responsible_medical_id, family_user_id, remark) VALUES
(1, '张明', '男', 35, '110101198901010011', '13900000001', '张家属', '13800000003', '和平社区一号楼', '精神分裂症康复期', 'HIGH', 'FOLLOWING', 2, 4, '需重点关注服药规律'),
(2, '李华', '女', 42, '110101198201010022', '13900000002', '李父', '13911110002', '康宁街道二号院', '双相情感障碍康复期', 'MEDIUM', 'STABLE', 2, NULL, '近期情绪平稳'),
(3, '王强', '男', 29, '110101199501010033', '13900000003', '王母', '13911110003', '阳光小区三号楼', '精神障碍康复随访', 'LOW', 'STABLE', 2, NULL, '能够正常参加社区活动'),
(4, '赵敏', '女', 50, '110101197401010044', '13900000004', '刘家属', '13800000004', '新城社区四号楼', '精神分裂症康复期', 'HIGH', 'WARNING', 3, 5, '睡眠波动，需定期随访'),
(5, '陈刚', '男', 47, '110101197701010055', '13900000005', '陈妻', '13911110005', '健康路五号院', '抑郁障碍康复期', 'MEDIUM', 'FOLLOWING', 3, NULL, '家属配合度较好');

INSERT INTO followup_plan (id, patient_id, medical_id, plan_date, followup_type, plan_content, status) VALUES
(1, 1, 2, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'PHONE', '电话确认近期服药和睡眠情况', 'COMPLETED'),
(2, 2, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 'OUTPATIENT', '门诊复查前随访提醒', 'PENDING'),
(3, 3, 2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'ONLINE', '线上了解社区活动参与情况', 'PENDING'),
(4, 4, 3, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'HOME_VISIT', '入户了解睡眠和异常行为情况', 'PENDING'),
(5, 5, 3, DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'PHONE', '电话随访情绪变化', 'COMPLETED'),
(6, 2, 2, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'PHONE', '电话确认稳定情况', 'COMPLETED'),
(7, 4, 3, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'HOME_VISIT', '入户观察睡眠和行为', 'COMPLETED'),
(8, 3, 2, DATE_SUB(CURDATE(), INTERVAL 30 DAY), 'ONLINE', '线上随访社区活动情况', 'COMPLETED');

INSERT INTO followup_record (id, plan_id, patient_id, medical_id, followup_date, mood_status, medication_status, sleep_status, abnormal_behavior, rehabilitation_status, followup_result, next_advice) VALUES
(1, 1, 1, 2, DATE_SUB(CURDATE(), INTERVAL 5 DAY), '情绪略有波动，可沟通', '偶有漏服，家属已提醒', '夜间睡眠较浅', '未发现明显异常行为', '生活自理基本正常', '继续随访，提醒规律服药', '一周后复查服药情况'),
(2, 5, 5, 3, DATE_SUB(CURDATE(), INTERVAL 10 DAY), '情绪稳定', '按医嘱服药', '睡眠正常', '无异常行为', '能参与家庭活动', '恢复情况较好', '保持当前康复计划'),
(3, 6, 2, 2, DATE_SUB(CURDATE(), INTERVAL 12 DAY), '情绪平稳', '服药规律', '睡眠良好', '无异常', '自理能力良好', '状态稳定', '按期门诊复查'),
(4, 7, 4, 3, DATE_SUB(CURDATE(), INTERVAL 20 DAY), '焦虑增加', '服药基本规律', '入睡困难', '夜间走动增多', '需家属陪同外出', '建议增加家庭观察', '必要时联系医生'),
(5, 8, 3, 2, DATE_SUB(CURDATE(), INTERVAL 30 DAY), '情绪积极', '服药规律', '睡眠正常', '无异常', '社区活动参与良好', '康复趋势良好', '继续参加社区活动');

INSERT INTO rehabilitation_evaluation (id, patient_id, medical_id, evaluation_date, self_care_score, social_function_score, medication_compliance_score, emotional_stability_score, total_score, evaluation_level, suggestion) VALUES
(1, 1, 2, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 18, 16, 14, 15, 63, '一般', '加强家属监督和服药提醒'),
(2, 3, 2, DATE_SUB(CURDATE(), INTERVAL 7 DAY), 23, 22, 24, 23, 92, '优秀', '保持社区活动与规律作息'),
(3, 4, 3, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 15, 14, 18, 12, 59, '一般', '重点关注睡眠和情绪波动');

INSERT INTO family_feedback (id, patient_id, family_user_id, feedback_date, mood_description, medication_feedback, sleep_feedback, abnormal_description, other_feedback) VALUES
(1, 1, 4, DATE_SUB(CURDATE(), INTERVAL 2 DAY), '偶尔烦躁，沟通后可缓解', '有一次忘记服药，已补充提醒', '睡眠一般', '无明显异常行为', '希望增加电话随访'),
(2, 4, 5, DATE_SUB(CURDATE(), INTERVAL 1 DAY), '近日焦虑明显', '基本按时服药', '夜间醒来次数增加', '偶有来回走动', '家属会继续观察'),
(3, 1, 4, CURDATE(), '今天情绪较平稳', '已按时服药', '昨晚睡眠改善', '未发现异常', '暂无其他情况');
