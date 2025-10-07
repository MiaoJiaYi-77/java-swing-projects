-- 使用数据库
USE innovation_credit;

-- 插入管理员用户
INSERT INTO users (id, username, password, role, name) VALUES
('admin', 'admin', '123456', 'admin', '系统管理员');

-- 插入教师用户
INSERT INTO users (id, username, password, role, name) VALUES
('t001', 't_zhang', '123456', 'teacher', '张明'),
('t002', 't_wang', '123456', 'teacher', '王丽'),
('t003', 't_liu', '123456', 'teacher', '刘强'),
('t004', 't_chen', '123456', 'teacher', '陈华');

-- 插入教师信息
INSERT INTO teachers (id, teacher_id, college, title) VALUES
('t001', 'CS001', '计算机学院', '教授'),
('t002', 'CS002', '计算机学院', '副教授'),
('t003', 'EE001', '电子工程学院', '教授'),
('t004', 'ME001', '机械工程学院', '副教授');

-- 插入学生用户
INSERT INTO users (id, username, password, role, name) VALUES
('s001', 's_li', '123456', 'student', '李明'),
('s002', 's_zhang', '123456', 'student', '张华'),
('s003', 's_wang', '123456', 'student', '王芳'),
('s004', 's_zhao', '123456', 'student', '赵强'),
('s005', 's_chen', '123456', 'student', '陈杰');

-- 插入学生信息
INSERT INTO students (id, student_id, college, grade, teacher_id) VALUES
('s001', '2024001', '计算机学院', '2024', 't001'),
('s002', '2024002', '计算机学院', '2024', 't001'),
('s003', '2024003', '电子工程学院', '2024', 't003'),
('s004', '2024001', '机械工程学院', '2024', 't004'),
('s005', '2024002', '计算机学院', '2024', 't002');

-- 插入认证标准
INSERT INTO credit_standards (id, type, name, description, max_credits) VALUES
('cs001', '科技创新', '发明专利', '获得发明专利授权', 4.0),
('cs002', '科技创新', '实用新型专利', '获得实用新型专利授权', 2.0),
('cs003', '学科竞赛', '国家级竞赛一等奖', '在国家级学科竞赛中获得一等奖', 4.0),
('cs004', '学科竞赛', '国家级竞赛二等奖', '在国家级学科竞赛中获得二等奖', 3.0),
('cs005', '学科竞赛', '国家级竞赛三等奖', '在国家级学科竞赛中获得三等奖', 2.0),
('cs006', '创新项目', '国家级大创项目', '参与国家级大学生创新创业项目', 3.0),
('cs007', '创新项目', '省级大创项目', '参与省级大学生创新创业项目', 2.0),
('cs008', '学术论文', 'SCI论文', '发表SCI收录论文', 4.0),
('cs009', '学术论文', 'EI论文', '发表EI收录论文', 3.0),
('cs010', '创业实践', '创业项目', '创办注册公司或企业', 4.0);

-- 插入一些示例学分申请
INSERT INTO credit_applications (id, student_id, teacher_id, type, project, content, applied_credits, approved_credits, grade, status, comment, materials, apply_date, review_date) VALUES
('ca001', 's001', 't001', '学科竞赛', '全国大学生数学建模竞赛', '作为队长带领团队参加比赛并获得全国一等奖', 4.0, 4.0, '优秀', '已审核', '表现优秀，资料完整', 'uploads/ca001_award.pdf', '2024-01-10 10:00:00', '2024-01-15 14:30:00'),
('ca002', 's002', 't001', '创新项目', '智能家居控制系统', '开发基于物联网的智能家居控制系统', 3.0, 2.5, '良好', '已审核', '项目完成度较高', 'uploads/ca002_project.pdf', '2024-01-12 11:20:00', '2024-01-16 09:15:00'),
('ca003', 's003', 't003', '科技创新', '新型传感器设计', '设计并实现了一种新型环境传感器', 3.0, NULL, NULL, '待审核', NULL, 'uploads/ca003_patent.pdf', '2024-01-18 15:40:00', NULL),
('ca004', 's004', 't004', '创业实践', '校园快递服务平台', '开发并运营校园快递代收平台', 4.0, NULL, NULL, '待审核', NULL, 'uploads/ca004_business.pdf', '2024-01-20 16:50:00', NULL); 