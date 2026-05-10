# 精神病患者康复随访管理系统

本科毕业设计项目：精神病患者康复随访管理系统设计与实现。系统面向基层精神卫生机构，用于患者建档、随访计划、随访记录、康复评估、家属反馈和统计分析。

本系统仅用于随访管理和康复信息记录，不做精神疾病诊断，不提供自动诊断结论；初始化数据均为模拟数据。

## 技术栈

- Java 17
- Spring Boot 3.3.5
- Spring MVC
- MyBatis
- MySQL 8
- Maven
- Thymeleaf
- Bootstrap 5
- Session + HandlerInterceptor 权限控制
- BCrypt 密码哈希，新建账号使用 BCrypt；初始化账号使用 SHA-256 哈希并由登录逻辑兼容校验

## 项目目录结构

```text
mental-followup-system
├── pom.xml
├── README.md
└── src
    └── main
        ├── java/com/example/mental
        │   ├── MentalFollowupApplication.java
        │   ├── config
        │   ├── controller
        │   ├── entity
        │   ├── interceptor
        │   ├── mapper
        │   ├── service
        │   └── util
        └── resources
            ├── application.yml
            ├── mapper
            ├── sql
            │   ├── schema.sql
            │   └── data.sql
            ├── static
            │   ├── css/app.css
            │   └── js/app.js
            └── templates
                ├── admin
                ├── family
                ├── fragments
                ├── medical
                ├── login.html
                ├── register.html
                └── error.html
```

## 功能模块

- 登录与注册：登录后按 ADMIN、MEDICAL、FAMILY 跳转不同首页。
- 用户管理：管理员维护用户，支持角色筛选、启用、禁用、删除。
- 患者管理：管理员查看全部患者；医护人员只能管理本人负责患者；家属只能查看绑定患者。
- 随访计划：医护人员创建、编辑、取消计划；超过计划日期且未完成时页面展示为已逾期。
- 随访记录：医护人员根据计划填写记录，保存后计划状态自动变为已完成。
- 康复评估：四项 0-25 分自动计算总分，并生成“较差、一般、良好、优秀”等级。
- 家属反馈：家属提交情绪、服药、睡眠和异常行为反馈，医护人员按负责患者查看。
- 统计分析：展示患者总数、高风险数量、待随访、已完成、逾期和最近 7 天记录等统计。

## 数据库创建方式

```sql
CREATE DATABASE mental_followup
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

然后依次执行：

```text
src/main/resources/sql/schema.sql
src/main/resources/sql/data.sql
```

## 运行步骤

1. 安装 JDK 17、Maven、MySQL 8。
2. 创建数据库 `mental_followup`。
3. 执行 `src/main/resources/sql/schema.sql` 和 `src/main/resources/sql/data.sql`。
4. 修改 `src/main/resources/application.yml` 中的 MySQL 用户名和密码。
5. 在项目根目录执行：

```bash
mvn spring-boot:run
```

6. 浏览器访问：

```text
http://localhost:8080/login
```

也可以直接双击项目根目录下的 `start-system.bat` 一键启动。脚本会自动使用 `C:\Program Files\Java\jdk-17`，在源码更新时重新打包，启动 8080 服务并打开登录页。

## 默认账号

默认密码均为 `admin123`。

| 角色 | 用户名 | 说明 |
| --- | --- | --- |
| ADMIN | admin | 系统管理员 |
| MEDICAL | doctor01 | 医护人员 |
| MEDICAL | doctor02 | 医护人员 |
| FAMILY | family01 | 患者家属，绑定患者张明 |
| FAMILY | family02 | 患者家属，绑定患者赵敏 |

## 页面访问地址

- 登录：`/login`
- 注册：`/register`
- 管理员首页：`/admin/index`
- 医护首页：`/medical/index`
- 家属首页：`/family/index`

## 测试说明

### 1. 登录与权限测试

- 使用 `admin / admin123` 登录，进入管理员首页。
- 使用 `doctor01 / admin123` 登录，进入医护人员首页。
- 使用 `family01 / admin123` 登录，进入家属首页。
- 使用错误密码登录，页面提示用户名或密码错误。
- 未登录访问 `/medical/patients`，应跳转到 `/login`。
- 家属登录后访问 `/admin/users`，应跳转错误页并提示无权访问。

### 2. 患者管理测试

- 医护人员进入 `/medical/patients/add`，新增患者成功。
- 编辑患者风险等级和治疗状态，列表显示更新后的值。
- 在患者列表按姓名查询，结果只显示匹配患者。
- `doctor01` 不能通过 URL 查看 `doctor02` 负责的患者详情。

### 3. 随访计划测试

- 医护人员为本人负责患者新增随访计划成功。
- 在计划列表取消待随访计划，状态更新为已取消。
- 将计划日期设置为当前日期之前且状态为待随访，列表展示为已逾期。

### 4. 随访记录测试

- 在待随访计划点击填写记录，录入情绪、服药、睡眠和建议。
- 保存记录后，对应随访计划状态变为已完成。
- 在患者详情或随访记录页面查看历史记录。

### 5. 康复评估测试

- 为患者录入四项评分。
- 页面实时预览总分，保存后数据库写入 `total_score`。
- 根据总分自动生成评估等级：0-39 较差，40-69 一般，70-89 良好，90-100 优秀。

### 6. 家属反馈测试

- 家属进入 `/family/feedbacks/add` 提交反馈成功。
- 对应负责医护在 `/medical/feedbacks` 查看反馈。
- 家属账号只能看到自己提交、且与绑定患者相关的反馈。

## 注意事项

- `data.sql` 中的初始化密码使用 SHA-256 哈希保存；系统注册和管理员新增账号使用 BCrypt 哈希保存。
- 家属账号需要通过患者信息中的 `family_user_id` 绑定患者后才能查看患者信息和提交反馈。
- 删除患者前会检查是否存在随访记录；已有记录时不允许直接删除。
- 本项目使用 Session + 拦截器控制登录态和角色权限，未引入完整 Spring Security 登录流程，便于本科毕设阅读和答辩展示。
