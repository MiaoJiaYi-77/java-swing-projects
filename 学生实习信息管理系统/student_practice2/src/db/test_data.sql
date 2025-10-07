USE student_practice2;

-- 添加用户数据
INSERT INTO user (username, password, role) VALUES
                                                ('student2', '123456', 1),
                                                ('student3', '123456', 1),
                                                ('student4', '123456', 1),
                                                ('teacher2', '123456', 2),
                                                ('teacher3', '123456', 2),
                                                ('company2', '123456', 3),
                                                ('company3', '123456', 3);

-- 添加学生数据
INSERT INTO student (user_id, name, department, major, class_name, teacher_id, skills) VALUES
                                                                                           (5, '李明', '计算机学院', '软件工程', '软工2001', 1, 'Java, Python, Web开发'),
                                                                                           (6, '王芳', '信息工程学院', '通信工程', '通信2002', 1, 'C++, 网络协议, 信号处理'),
                                                                                           (7, '赵强', '电子工程学院', '电子信息', '电子2001', 2, '单片机, 电路设计, PCB布局');

-- 添加教师数据
INSERT INTO teacher (user_id, name, department, title) VALUES
                                                           (8, '张教授', '计算机学院', '副教授'),
                                                           (9, '刘老师', '信息工程学院', '讲师');

-- 添加企业数据
INSERT INTO company (user_id, name, address, contact, phone, description) VALUES
                                                                              (10, '互联网科技有限公司', '上海市浦东新区', '陈经理', '13911112222', '专注于移动应用开发的科技公司'),
                                                                              (11, '智能系统有限公司', '广州市天河区', '林总监', '15822223333', '专注于人工智能和大数据分析的创新企业');

USE student_practice2;

-- 添加岗位数据
INSERT INTO job (company_id, title, description, requirements, count, publish_date) VALUES
                                                                                        (1, 'Java开发工程师', '负责公司核心业务系统的开发和维护', '熟悉Java编程，了解Spring框架，有实际项目经验', 2, CURRENT_TIMESTAMP),
                                                                                        (1, '前端开发工程师', '负责公司Web前端界面的设计和实现', '熟悉HTML/CSS/JavaScript，掌握Vue或React框架', 1, CURRENT_TIMESTAMP),
                                                                                        (2, '数据分析师', '负责公司业务数据的分析和报告', '熟悉SQL，掌握Python数据分析库，有数据可视化经验', 3, CURRENT_TIMESTAMP);

-- 添加应聘数据
INSERT INTO application (student_id, job_id, apply_date, status) VALUES
                                                                     (1, 1, CURRENT_TIMESTAMP, 0),
                                                                     (1, 2, CURRENT_TIMESTAMP, 1),
                                                                     (2, 3, CURRENT_TIMESTAMP, 2);

-- 添加评分数据
INSERT INTO score (student_id, teacher_id, score, comment, create_time) VALUES
                                                                            (1, 1, 85.5, '工作认真负责，能够按时完成任务', CURRENT_TIMESTAMP),
                                                                            (2, 1, 92.0, '表现优秀，能够主动解决问题', CURRENT_TIMESTAMP),
                                                                            (3, 2, 88.5, '实习表现良好，有较强的学习能力', CURRENT_TIMESTAMP);

USE student_practice2;

-- 添加日志数据
INSERT INTO journal (student_id, title, content, create_time) VALUES
                                                                  (1, '第一周实习总结', '本周主要熟悉了公司的开发环境和工作流程，学习了项目相关技术栈。', CURRENT_TIMESTAMP),
                                                                  (1, '第二周实习总结', '本周参与了新功能的开发，学习了团队协作和代码审查流程。', CURRENT_TIMESTAMP),
                                                                  (2, '实习日志', '今天完成了分配的任务，学习了新的技术知识。', CURRENT_TIMESTAMP);

-- 添加讨论数据
INSERT INTO discussion (publisher_id, title, content, create_time) VALUES
                                                                       (5, '关于Java开发的问题', '在实习中遇到了一些技术难点，希望能得到指导。', CURRENT_TIMESTAMP),
                                                                       (6, '实习经验分享', '分享一下这段时间实习的心得和经验。', CURRENT_TIMESTAMP),
                                                                       (8, '实习指导建议', '关于实习过程中的一些重要注意事项。', CURRENT_TIMESTAMP);

-- 添加讨论回复
INSERT INTO discussion (parent_id, publisher_id, content, create_time) VALUES
                                                                           (1, 8, '建议你先仔细阅读相关文档，如果还有问题可以随时询问。', CURRENT_TIMESTAMP),
                                                                           (1, 6, '我也遇到过类似问题，可以参考XX解决方案。', CURRENT_TIMESTAMP),
                                                                           (2, 9, '感谢分享，对其他同学很有帮助。', CURRENT_TIMESTAMP);

-- 添加任务数据
INSERT INTO task (student_id, assigner_id, title, description, create_time, deadline, status) VALUES
                                                                                                  (1, 3, '完成用户管理模块', '实现用户的增删改查功能，包括前端界面和后端接口', CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 7 DAY), 0),
                                                                                                  (2, 3, '系统测试', '对系统进行全面测试，编写测试报告', CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 5 DAY), 0),
                                                                                                  (3, 6, '文档编写', '编写项目技术文档和使用手册', CURRENT_TIMESTAMP, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 3 DAY), 1);