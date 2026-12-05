-- ============================================================
-- CareerPilot 示例数据（可选）
-- 用法：mysql -uroot -p career_pilot < sql/data.sql
--
-- 内容：3 个角色、2 个测试账号、1 家示例企业、6 个在招岗位
--   求职者 interview_test_1201 / test123456
--   招聘方 match_hr_1201       / test123456
--
-- 说明：company.owner_user_id 上有唯一约束（一个 HR 一家企业），
--       所以示例企业挂在 match_hr_1201 名下。
-- ============================================================

SET NAMES utf8mb4;
USE career_pilot;

-- ---------- 角色 ----------
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`) VALUES (1, 'CANDIDATE', '求职者');
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`) VALUES (2, 'RECRUITER', '企业HR');
INSERT INTO `sys_role` (`id`, `role_code`, `role_name`) VALUES (3, 'ADMIN', '管理员');

-- ---------- 测试账号（密码均为 test123456，BCrypt 哈希）----------
INSERT INTO `sys_user` (`id`, `username`, `password_hash`, `phone`, `email`, `status`, `created_at`, `updated_at`)
VALUES (24, 'match_hr_1201', '$2a$10$.jrQJwhAA/AA06CBFYrj8ufS8qg8yUbVyZv2z8PeCV7OmStBACjZ.', '13900001201', 'matchhr1201@test.com', 1, NOW(), NOW());

INSERT INTO `sys_user` (`id`, `username`, `password_hash`, `phone`, `email`, `status`, `created_at`, `updated_at`)
VALUES (26, 'interview_test_1201', '$2a$10$KpjYM2xEgM39LijfjN5/EOfatL6gtQKWbfB3iuSZo5MeABkRGeKNq', '13600001201', 'itv1201@test.com', 1, NOW(), NOW());

INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (24, 2);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (26, 1);

-- ---------- 示例企业（status: 0 待审核 / 1 已通过 / 2 已拒绝）----------
INSERT INTO `company` (`id`, `owner_user_id`, `name`, `status`, `created_at`, `updated_at`, `deleted`)
VALUES (1, 24, '云启科技（示例）', 1, NOW(), NOW(), 0);

-- ---------- 示例岗位（status: 1 在招）----------
INSERT INTO `job` (`id`, `company_id`, `title`, `city`, `salary_min`, `salary_max`, `experience`, `description`, `status`, `created_at`, `updated_at`, `deleted`)
VALUES (1, 1, 'Java 后端开发工程师', '北京', 15000, 25000, '3-5年',
        '负责招聘平台核心服务的设计与开发。要求熟悉 Java 21、Spring Boot 3、MySQL 与 Redis，有高并发接口与领域建模经验者优先。', 1, NOW(), NOW(), 0);

INSERT INTO `job` (`id`, `company_id`, `title`, `city`, `salary_min`, `salary_max`, `experience`, `description`, `status`, `created_at`, `updated_at`, `deleted`)
VALUES (2, 1, '前端开发工程师', '北京', 12000, 20000, '1-3年',
        '负责 Vue 3 + Vite 技术栈的业务前端开发，配合后端完成接口联调。要求熟悉 Composition API、Pinia、Element Plus，了解工程化与性能优化。', 1, NOW(), NOW(), 0);

INSERT INTO `job` (`id`, `company_id`, `title`, `city`, `salary_min`, `salary_max`, `experience`, `description`, `status`, `created_at`, `updated_at`, `deleted`)
VALUES (3, 1, '算法工程师（LLM 应用）', '深圳', 25000, 40000, '3-5年',
        '负责简历解析、岗位匹配与面试问答等 LLM 应用落地。要求有 RAG / Agent 实践经验，熟悉提示词工程与效果评估方法。', 1, NOW(), NOW(), 0);

INSERT INTO `job` (`id`, `company_id`, `title`, `city`, `salary_min`, `salary_max`, `experience`, `description`, `status`, `created_at`, `updated_at`, `deleted`)
VALUES (4, 1, 'Java 开发工程师（应届生）', '杭州', 8000, 14000, '1年以内',
        '参与业务模块开发与单元测试，导师带教。要求掌握 Java 基础、常用数据结构与 SQL，有课程项目或实习经历者优先。', 1, NOW(), NOW(), 0);

INSERT INTO `job` (`id`, `company_id`, `title`, `city`, `salary_min`, `salary_max`, `experience`, `description`, `status`, `created_at`, `updated_at`, `deleted`)
VALUES (5, 1, '测试开发工程师', '上海', 14000, 22000, '3-5年',
        '负责接口与端到端测试体系搭建，编写自动化用例并接入 CI。要求熟悉 JUnit / Playwright，有质量度量与缺陷分析经验。', 1, NOW(), NOW(), 0);

INSERT INTO `job` (`id`, `company_id`, `title`, `city`, `salary_min`, `salary_max`, `experience`, `description`, `status`, `created_at`, `updated_at`, `deleted`)
VALUES (6, 1, '产品经理（招聘方向）', '北京', 18000, 30000, '3-5年',
        '负责求职者与招聘方两端的需求梳理、流程设计与迭代推进。要求有 B 端或双边平台产品经验，能独立完成原型与需求文档。', 1, NOW(), NOW(), 0);