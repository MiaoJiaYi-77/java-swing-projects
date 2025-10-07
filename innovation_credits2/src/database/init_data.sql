-- 插入教师账号
INSERT INTO users (username, password, role, name, college) VALUES
('teacher1', 'teacher123', 'teacher', '张教授', '计算机学院'),
('teacher2', 'teacher123', 'teacher', '李教授', '机械工程学院'),
('teacher3', 'teacher123', 'teacher', '王教授', '电子工程学院');

-- 插入学生账号
INSERT INTO users (username, password, role, name, college, student_id) VALUES
('student1', 'student123', 'student', '张三', '计算机学院', '2021001'),
('student2', 'student123', 'student', '李四', '计算机学院', '2021002'),
('student3', 'student123', 'student', '王五', '机械工程学院', '2021003'),
('student4', 'student123', 'student', '赵六', '电子工程学院', '2021004');

-- 插入创新学分标准
INSERT INTO credit_standards (category, item_name, max_score, description) VALUES
('学科竞赛', '国家级竞赛一等奖', 5.0, '在国家级学科竞赛中获得一等奖'),
('学科竞赛', '国家级竞赛二等奖', 4.0, '在国家级学科竞赛中获得二等奖'),
('学科竞赛', '国家级竞赛三等奖', 3.0, '在国家级学科竞赛中获得三等奖'),
('学科竞赛', '省级竞赛一等奖', 3.0, '在省级学科竞赛中获得一等奖'),
('学科竞赛', '省级竞赛二等奖', 2.0, '在省级学科竞赛中获得二等奖'),
('学科竞赛', '省级竞赛三等奖', 1.0, '在省级学科竞赛中获得三等奖'),

('科研成果', '发明专利', 5.0, '获得发明专利授权'),
('科研成果', '实用新型专利', 3.0, '获得实用新型专利授权'),
('科研成果', '外观设计专利', 2.0, '获得外观设计专利授权'),
('科研成果', 'SCI论文', 5.0, '发表SCI收录论文'),
('科研成果', 'EI论文', 4.0, '发表EI收录论文'),
('科研成果', '核心期刊论文', 3.0, '发表核心期刊论文'),

('创新创业', '创业项目获奖', 5.0, '创业项目在省级及以上比赛中获奖'),
('创新创业', '创新项目结题', 4.0, '完成省级及以上创新项目'),
('创新创业', '创业实践', 3.0, '参与创业实践并取得成果'),

('技能证书', '高级职业资格证书', 4.0, '获得高级职业资格证书'),
('技能证书', '中级职业资格证书', 3.0, '获得中级职业资格证书'),
('技能证书', '初级职业资格证书', 2.0, '获得初级职业资格证书');

-- 建立学生-导师关系
INSERT INTO student_teacher (student_id, teacher_id) 
SELECT s.id, t.id 
FROM users s, users t 
WHERE s.username = 'student1' AND t.username = 'teacher1';

INSERT INTO student_teacher (student_id, teacher_id) 
SELECT s.id, t.id 
FROM users s, users t 
WHERE s.username = 'student2' AND t.username = 'teacher1';

INSERT INTO student_teacher (student_id, teacher_id) 
SELECT s.id, t.id 
FROM users s, users t 
WHERE s.username = 'student3' AND t.username = 'teacher2';

INSERT INTO student_teacher (student_id, teacher_id) 
SELECT s.id, t.id 
FROM users s, users t 
WHERE s.username = 'student4' AND t.username = 'teacher3';

-- 插入一些学分申请记录
INSERT INTO credit_applications (student_id, teacher_id, standard_id, applied_score, approved_score, content, status, feedback, materials_path)
SELECT 
    s.id, 
    t.id, 
    cs.id,
    4.0,
    3.5,
    '参加2023年全国大学生数学建模竞赛，获得省级一等奖。附件为获奖证书和参赛论文。',
    'approved',
    '认真完成，成果突出，给予3.5分。',
    'uploads/2023/math_modeling_certificate.pdf'
FROM users s, users t, credit_standards cs
WHERE s.username = 'student1' 
AND t.username = 'teacher1'
AND cs.category = '学科竞赛' 
AND cs.item_name = '省级竞赛一等奖';

INSERT INTO credit_applications (student_id, teacher_id, standard_id, applied_score, content, status, materials_path)
SELECT 
    s.id, 
    t.id, 
    cs.id,
    3.0,
    '申请发表的论文《基于深度学习的图像识别算法研究》已被核心期刊接收。附件为录用通知书。',
    'pending',
    'uploads/2023/paper_acceptance.pdf'
FROM users s, users t, credit_standards cs
WHERE s.username = 'student2' 
AND t.username = 'teacher1'
AND cs.category = '科研成果' 
AND cs.item_name = '核心期刊论文';

INSERT INTO credit_applications (student_id, teacher_id, standard_id, applied_score, approved_score, content, status, feedback, materials_path)
SELECT 
    s.id, 
    t.id, 
    cs.id,
    4.0,
    4.0,
    '获得机械设计工程师中级职业资格证书。附件为证书扫描件。',
    'approved',
    '证书真实有效，符合认定标准，同意认定4.0分。',
    'uploads/2023/mechanical_engineer_cert.pdf'
FROM users s, users t, credit_standards cs
WHERE s.username = 'student3' 
AND t.username = 'teacher2'
AND cs.category = '技能证书' 
AND cs.item_name = '中级职业资格证书'; 