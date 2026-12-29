-- ============================================================
-- 智考在线考试系统 数据库脚本（MySQL 8）
-- 数据库：zhikao_exam  字符集：utf8mb4
-- 说明：包含 10 张业务表的建表语句与演示用初始化数据
-- 演示账号：管理员 admin / 123456；学生 zonghua、liming、wangfang、chenchen、zhaolei、sunyue / 123456
-- ============================================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS zhikao_exam;
CREATE DATABASE zhikao_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE zhikao_exam;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE t_user (
    id              INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username        VARCHAR(30)  NOT NULL COMMENT '登录账号',
    password        CHAR(32)     NOT NULL COMMENT 'MD5(盐值+明文)密码',
    salt            VARCHAR(16)  NOT NULL COMMENT '随机盐值',
    real_name       VARCHAR(30)  NOT NULL COMMENT '真实姓名',
    role            VARCHAR(10)  NOT NULL DEFAULT 'STUDENT' COMMENT '角色：STUDENT学生 / ADMIN管理员',
    student_no      VARCHAR(20)  DEFAULT NULL COMMENT '学号',
    college         VARCHAR(50)  DEFAULT NULL COMMENT '学院',
    major           VARCHAR(50)  DEFAULT NULL COMMENT '专业',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email           VARCHAR(60)  DEFAULT NULL COMMENT '邮箱',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    last_login_time DATETIME     DEFAULT NULL COMMENT '最近登录时间',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 考试科目表
-- ------------------------------------------------------------
CREATE TABLE t_subject (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '科目ID',
    name        VARCHAR(40)  NOT NULL COMMENT '科目名称',
    icon        VARCHAR(10)  DEFAULT '📘' COMMENT '图标',
    description VARCHAR(200) DEFAULT NULL COMMENT '科目简介',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序值',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试科目表';

-- ------------------------------------------------------------
-- 3. 题库表
-- ------------------------------------------------------------
CREATE TABLE t_question (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '题目ID',
    subject_id  INT          NOT NULL COMMENT '所属科目ID',
    type        TINYINT      NOT NULL DEFAULT 1 COMMENT '题型：1单选 2多选 3判断 4填空 5简答',
    difficulty  TINYINT      NOT NULL DEFAULT 1 COMMENT '难度：1简单 2中等 3困难',
    content     TEXT         NOT NULL COMMENT '题干',
    options     TEXT         DEFAULT NULL COMMENT '选项JSON数组（选择题使用）',
    answer      TEXT         NOT NULL COMMENT '标准答案',
    analysis    TEXT         DEFAULT NULL COMMENT '答案解析',
    score       DECIMAL(5,1) NOT NULL DEFAULT 5.0 COMMENT '建议分值',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_subject (subject_id),
    KEY idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库表';

-- ------------------------------------------------------------
-- 4. 考试表
-- ------------------------------------------------------------
CREATE TABLE t_exam (
    id           INT AUTO_INCREMENT PRIMARY KEY COMMENT '考试ID',
    title        VARCHAR(100) NOT NULL COMMENT '考试名称',
    subject_id   INT          NOT NULL COMMENT '所属科目ID',
    description  VARCHAR(500) DEFAULT NULL COMMENT '考试说明',
    start_time   DATETIME     NOT NULL COMMENT '开考时间',
    end_time     DATETIME     NOT NULL COMMENT '结束时间',
    duration_min INT          NOT NULL DEFAULT 60 COMMENT '考试时长（分钟）',
    total_score  DECIMAL(6,1) NOT NULL DEFAULT 100.0 COMMENT '试卷总分',
    pass_score   DECIMAL(6,1) NOT NULL DEFAULT 60.0 COMMENT '及格分',
    switch_limit INT          NOT NULL DEFAULT 3 COMMENT '允许切屏次数上限',
    show_answer  TINYINT      NOT NULL DEFAULT 1 COMMENT '是否公布答案：1是 0否',
    status       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1已发布 2已结束',
    create_by    INT          DEFAULT NULL COMMENT '创建人ID',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_subject (subject_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试表';

-- ------------------------------------------------------------
-- 5. 试卷题目关联表（组卷）
-- ------------------------------------------------------------
CREATE TABLE t_exam_question (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    exam_id     INT          NOT NULL COMMENT '考试ID',
    question_id INT          NOT NULL COMMENT '题目ID',
    score       DECIMAL(5,1) NOT NULL DEFAULT 5.0 COMMENT '本卷中该题分值',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '题目顺序',
    UNIQUE KEY uk_exam_question (exam_id, question_id),
    KEY idx_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷题目关联表';

-- ------------------------------------------------------------
-- 6. 考试记录表（答卷）
-- ------------------------------------------------------------
CREATE TABLE t_exam_record (
    id               INT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    exam_id          INT          NOT NULL COMMENT '考试ID',
    user_id          INT          NOT NULL COMMENT '考生ID',
    start_time       DATETIME     NOT NULL COMMENT '开始答题时间',
    submit_time      DATETIME     DEFAULT NULL COMMENT '交卷时间',
    status           TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0进行中 1待阅卷 2已完成',
    objective_score  DECIMAL(6,1) NOT NULL DEFAULT 0.0 COMMENT '客观题得分',
    subjective_score DECIMAL(6,1) NOT NULL DEFAULT 0.0 COMMENT '主观题得分',
    total_score      DECIMAL(6,1) NOT NULL DEFAULT 0.0 COMMENT '总分',
    passed           TINYINT      NOT NULL DEFAULT 0 COMMENT '是否及格：1是 0否',
    switch_count     INT          NOT NULL DEFAULT 0 COMMENT '切屏次数',
    away_seconds     INT          NOT NULL DEFAULT 0 COMMENT '离开页面累计秒数',
    risk_level       VARCHAR(10)  NOT NULL DEFAULT 'NORMAL' COMMENT '风险等级：NORMAL正常 WARN警告 HIGH高风险',
    abnormal         TINYINT      NOT NULL DEFAULT 0 COMMENT '是否异常：1是 0否',
    auto_submitted   TINYINT      NOT NULL DEFAULT 0 COMMENT '是否自动交卷：1是 0否',
    answers_json     LONGTEXT     DEFAULT NULL COMMENT '考生作答JSON',
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_exam_user (exam_id, user_id),
    KEY idx_user (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- ------------------------------------------------------------
-- 7. 异常行为日志表
-- ------------------------------------------------------------
CREATE TABLE t_exam_behavior (
    id            INT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    record_id     INT          NOT NULL COMMENT '考试记录ID',
    behavior_type VARCHAR(20)  NOT NULL COMMENT '行为类型：SWITCH切屏 BLUR失焦 PASTE粘贴 COPY复制 CONTEXT右键',
    detail        VARCHAR(200) DEFAULT NULL COMMENT '行为详情',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    KEY idx_record (record_id),
    KEY idx_type (behavior_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常行为日志表';

-- ------------------------------------------------------------
-- 8. 错题本表
-- ------------------------------------------------------------
CREATE TABLE t_wrong_question (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    user_id     INT      NOT NULL COMMENT '用户ID',
    question_id INT      NOT NULL COMMENT '题目ID',
    exam_id     INT      DEFAULT NULL COMMENT '最近一次答错的考试ID',
    wrong_times INT      NOT NULL DEFAULT 1 COMMENT '累计答错次数',
    last_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最近答错时间',
    UNIQUE KEY uk_user_question (user_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='错题本表';

-- ------------------------------------------------------------
-- 9. 公告表
-- ------------------------------------------------------------
CREATE TABLE t_notice (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '公告ID',
    title       VARCHAR(120) NOT NULL COMMENT '公告标题',
    category    VARCHAR(20)  NOT NULL DEFAULT '系统公告' COMMENT '分类：考试安排 / 系统公告 / 政策通知',
    content     TEXT         NOT NULL COMMENT '公告正文',
    top         TINYINT      NOT NULL DEFAULT 0 COMMENT '是否置顶：1是 0否',
    views       INT          NOT NULL DEFAULT 0 COMMENT '浏览次数',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1发布 0隐藏',
    create_by   INT          DEFAULT NULL COMMENT '发布人ID',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ------------------------------------------------------------
-- 10. 站内消息表
-- ------------------------------------------------------------
CREATE TABLE t_notification (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '消息ID',
    user_id     INT          NOT NULL COMMENT '接收用户ID',
    title       VARCHAR(100) NOT NULL COMMENT '消息标题',
    content     VARCHAR(500) DEFAULT NULL COMMENT '消息内容',
    type        VARCHAR(20)  NOT NULL DEFAULT 'SYSTEM' COMMENT '类型：EXAM考试 GRADE成绩 SYSTEM系统',
    link        VARCHAR(200) DEFAULT NULL COMMENT '跳转链接',
    is_read     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读：1是 0否',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_user_read (user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息表';

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 初始化数据
-- ============================================================

-- 用户（统一盐值 zk202600，密码均为 123456）
INSERT INTO t_user (id, username, password, salt, real_name, role, student_no, college, major, phone, email, status, last_login_time, create_time) VALUES
(1, 'admin', 'a9de9aa358827bc28ea62dee6b879c32', 'zk202600', '教务处管理员', 'ADMIN', NULL, '信息工程学院', '教务管理', '0851-88880001', 'admin@zhikao.edu.cn', 1, '2026-12-25 09:12:00', '2026-09-01 08:00:00'),
(2, 'zonghua', 'a9de9aa358827bc28ea62dee6b879c32', 'zk202600', '宗华', 'STUDENT', '24136502949', '信息工程学院', '计算机科学与技术', '13800001001', 'zonghua@stu.zhikao.edu.cn', 1, '2026-12-25 20:40:00', '2026-09-05 09:10:00'),
(3, 'liming', 'a9de9aa358827bc28ea62dee6b879c32', 'zk202600', '李明', 'STUDENT', '24136502950', '信息工程学院', '计算机科学与技术', '13800001002', 'liming@stu.zhikao.edu.cn', 1, '2026-12-24 18:20:00', '2026-09-05 09:12:00'),
(4, 'wangfang', 'a9de9aa358827bc28ea62dee6b879c32', 'zk202600', '王芳', 'STUDENT', '24136502951', '信息工程学院', '计算机科学与技术', '13800001003', 'wangfang@stu.zhikao.edu.cn', 1, '2026-12-24 16:05:00', '2026-09-05 09:15:00'),
(5, 'chenchen', 'a9de9aa358827bc28ea62dee6b879c32', 'zk202600', '陈晨', 'STUDENT', '24136502952', '信息工程学院', '计算机科学与技术', '13800001004', 'chenchen@stu.zhikao.edu.cn', 1, '2026-12-23 15:10:00', '2026-09-05 09:18:00'),
(6, 'zhaolei', 'a9de9aa358827bc28ea62dee6b879c32', 'zk202600', '赵磊', 'STUDENT', '24136502953', '信息工程学院', '计算机科学与技术', '13800001005', 'zhaolei@stu.zhikao.edu.cn', 1, '2026-12-22 21:30:00', '2026-09-05 09:20:00'),
(7, 'sunyue', 'a9de9aa358827bc28ea62dee6b879c32', 'zk202600', '孙悦', 'STUDENT', '24136502954', '信息工程学院', '计算机科学与技术', '13800001006', 'sunyue@stu.zhikao.edu.cn', 1, '2026-12-21 19:00:00', '2026-09-05 09:22:00');

-- 考试科目
INSERT INTO t_subject (id, name, icon, description, sort_order, status, create_time) VALUES
(1, 'Java程序设计', '☕', 'Java 基础语法、面向对象、集合框架与异常处理', 1, 1, '2026-09-01 08:10:00'),
(2, '数据库原理', '🗄️', '关系模型、SQL 查询、事务与范式设计', 2, 1, '2026-09-01 08:11:00'),
(3, '数据结构', '🌳', '线性表、栈与队列、树、查找与排序算法', 3, 1, '2026-09-01 08:12:00'),
(4, '计算机网络', '🌐', 'TCP/IP 体系结构、传输层与应用层协议', 4, 1, '2026-09-01 08:13:00'),
(5, '操作系统', '⚙️', '进程与线程、处理机调度、死锁与存储管理', 5, 1, '2026-09-01 08:14:00');

-- 题库（40 题：单选 16、多选 6、判断 8、填空 5、简答 5）
INSERT INTO t_question (id, subject_id, type, difficulty, content, options, answer, analysis, score, status, create_time) VALUES
(1, 1, 1, 1, 'Java 中用于定义常量的关键字是（ ）。', '["static","final","const","abstract"]', 'B', 'final 修饰的变量只能赋值一次，即为常量；const 在 Java 中是保留字但未使用。', 10.0, 1, '2026-10-08 09:00:00'),
(2, 1, 1, 1, '下列哪个不是 Java 的基本数据类型？', '["int","boolean","String","char"]', 'C', 'Java 的 8 种基本数据类型为 byte、short、int、long、float、double、char、boolean，String 是引用类型。', 8.0, 1, '2026-10-08 09:05:00'),
(3, 1, 1, 2, '设有 int a = 7, b = 2; 则表达式 a / b 的值是（ ）。', '["3.5","3","4","1"]', 'B', '两个 int 相除执行整数除法，结果向零取整，7 / 2 = 3。', 10.0, 1, '2026-10-08 09:10:00'),
(4, 1, 1, 2, '下列关于构造方法的说法，正确的是（ ）。', '["构造方法可以有返回值类型","构造方法名必须与类名相同","构造方法不能重载","构造方法只能被对象显式调用"]', 'B', '构造方法名必须与类名相同且没有返回值类型，可以重载，在创建对象时由 new 自动调用。', 12.0, 1, '2026-10-08 09:15:00'),
(5, 1, 1, 2, '子类重写父类方法时，方法签名必须满足（ ）。', '["方法名相同、参数列表相同","方法名可以不同、参数列表相同","方法名相同、参数列表可以不同","返回值类型可以任意"]', 'A', '重写要求方法名与参数列表完全相同，返回值类型相同或是其子类，访问权限不能比父类更严格。', 10.0, 1, '2026-10-08 09:20:00'),
(6, 1, 1, 3, '执行 String s = "hello"; s.toUpperCase(); 后，变量 s 的值是（ ）。', '["HELLO","hello","Hello","编译错误"]', 'B', 'String 是不可变对象，toUpperCase() 返回新字符串而不会修改原对象，因此 s 仍为 hello。', 10.0, 1, '2026-10-08 09:25:00'),
(7, 2, 1, 1, 'SQL 中用于查询数据的语句是（ ）。', '["INSERT","UPDATE","SELECT","DELETE"]', 'C', 'SELECT 用于数据查询，INSERT、UPDATE、DELETE 分别用于新增、修改和删除。', 15.0, 1, '2026-10-09 09:00:00'),
(8, 2, 1, 2, '下列 SQL 聚集函数中，用于统计记录条数的是（ ）。', '["SUM()","COUNT()","AVG()","MAX()"]', 'B', 'COUNT() 统计行数，SUM() 求和，AVG() 求平均值，MAX() 求最大值。', 15.0, 1, '2026-10-09 09:05:00'),
(9, 2, 1, 2, '在学生表 student 中查询所有姓“张”的学生，正确的条件写法是（ ）。', '["name LIKE ''张%''","name LIKE ''%张''","name = ''张''","name LIKE ''张_''"]', 'A', 'LIKE 中 % 匹配任意长度字符，_ 匹配单个字符，姓张即前缀匹配“张%”。', 15.0, 1, '2026-10-09 09:10:00'),
(10, 3, 1, 1, '下列数据结构中，属于线性结构的是（ ）。', '["二叉树","图","栈","哈希表"]', 'C', '栈是一种操作受限的线性表，二叉树和图属于非线性结构。', 15.0, 1, '2026-10-10 09:00:00'),
(11, 3, 1, 2, '在具有 n 个元素的顺序表中，按位置访问第 i 个元素的时间复杂度是（ ）。', '["O(1)","O(log n)","O(n)","O(n²)"]', 'A', '顺序表支持随机存取，通过下标可直接定位元素，时间复杂度为 O(1)。', 15.0, 1, '2026-10-10 09:05:00'),
(12, 3, 1, 3, '对含有 n 个元素的有序顺序表进行折半查找，成功查找的时间复杂度是（ ）。', '["O(1)","O(log n)","O(n)","O(n log n)"]', 'B', '折半查找每次将查找区间缩小一半，时间复杂度为 O(log n)。', 15.0, 1, '2026-10-10 09:10:00'),
(13, 4, 1, 1, 'HTTP 协议默认使用的端口号是（ ）。', '["21","25","80","443"]', 'C', 'HTTP 默认端口为 80，HTTPS 为 443，FTP 为 21，SMTP 为 25。', 15.0, 1, '2026-10-11 09:00:00'),
(14, 4, 1, 2, '负责将域名解析为 IP 地址的协议是（ ）。', '["DHCP","DNS","FTP","ARP"]', 'B', 'DNS 负责域名到 IP 地址的解析，DHCP 用于动态分配 IP 地址。', 15.0, 1, '2026-10-11 09:05:00'),
(15, 5, 1, 1, '在操作系统中，进程是（ ）。', '["程序本身","系统进行资源分配和调度的基本单位","一条指令","一种外设"]', 'B', '进程是程序的一次执行过程，是系统进行资源分配和调度的基本单位。', 15.0, 1, '2026-10-12 09:00:00'),
(16, 5, 1, 2, '下列页面置换算法中，可能出现 Belady 异常的是（ ）。', '["LRU","FIFO","OPT","Clock"]', 'B', 'FIFO 算法在分配物理块增多时可能出现缺页率反而升高的 Belady 异常，LRU 与 OPT 属于堆栈类算法不会出现。', 15.0, 1, '2026-10-12 09:05:00'),
(17, 1, 2, 2, '下列属于 Java 面向对象三大特征的是（ ）。', '["封装","继承","多态","重载"]', 'ABC', '面向对象三大特征为封装、继承、多态；重载只是一种多态的表现形式（编译期多态），不属于三大特征本身。', 12.0, 1, '2026-10-08 09:30:00'),
(18, 1, 2, 2, '关于 ArrayList 与 LinkedList，下列说法正确的有（ ）。', '["ArrayList 底层基于动态数组","LinkedList 底层基于双向链表","ArrayList 按索引访问效率较高","LinkedList 在中间位置插入元素通常比 ArrayList 慢"]', 'ABC', 'ArrayList 基于数组，随机访问 O(1)，中间插入需要移动元素；LinkedList 基于双向链表，中间插入只需修改指针，通常更快。', 12.0, 1, '2026-10-08 09:35:00'),
(19, 2, 2, 2, '下列属于数据库事务特性的有（ ）。', '["原子性","一致性","隔离性","持久性"]', 'ABCD', '事务具有 ACID 四大特性：原子性（Atomicity）、一致性（Consistency）、隔离性（Isolation）、持久性（Durability）。', 20.0, 1, '2026-10-09 09:15:00'),
(20, 3, 2, 2, '下列排序算法中，属于不稳定排序的有（ ）。', '["快速排序","希尔排序","堆排序","归并排序"]', 'ABC', '快速排序、希尔排序、堆排序都是不稳定排序，归并排序是稳定排序。', 20.0, 1, '2026-10-10 09:15:00'),
(21, 4, 2, 2, '下列属于 TCP 协议特点的有（ ）。', '["面向连接","可靠传输","首部开销比 UDP 小","提供字节流服务"]', 'ABD', 'TCP 面向连接、可靠、提供字节流服务，首部最小 20 字节，比 UDP 的 8 字节开销大。', 20.0, 1, '2026-10-11 09:10:00'),
(22, 5, 2, 2, '下列关于进程与线程的说法，正确的有（ ）。', '["进程是资源分配的基本单位","线程是 CPU 调度的基本单位","同一进程内的线程共享地址空间","线程之间切换开销通常比进程大"]', 'ABC', '线程共享所属进程的地址空间和资源，线程切换只需保存少量寄存器，开销比进程切换小。', 20.0, 1, '2026-10-12 09:10:00'),
(23, 1, 3, 1, 'Java 中一个类可以同时继承多个类。', NULL, '错', 'Java 只支持单继承，一个类只能有一个直接父类，但可以通过实现多个接口来扩展功能。', 6.0, 1, '2026-10-08 09:40:00'),
(24, 2, 3, 1, '主键的值可以为 NULL。', NULL, '错', '主键用于唯一标识一行记录，其值必须唯一且不能为 NULL。', 10.0, 1, '2026-10-09 09:20:00'),
(25, 3, 3, 1, '栈是一种先进先出（FIFO）的线性表。', NULL, '错', '栈是后进先出（LIFO）的线性表，队列才是先进先出。', 10.0, 1, '2026-10-10 09:20:00'),
(26, 4, 3, 2, 'UDP 是一种面向连接的可靠传输协议。', NULL, '错', 'UDP 是无连接、不保证可靠交付的传输层协议，面向连接和可靠传输是 TCP 的特点。', 15.0, 1, '2026-10-11 09:15:00'),
(27, 4, 3, 1, 'IP 地址 192.168.1.1 属于 C 类私有地址。', NULL, '对', 'C 类私有地址范围为 192.168.0.0 ~ 192.168.255.255，192.168.1.1 属于其中。', 10.0, 1, '2026-10-11 09:20:00'),
(28, 5, 3, 1, '时间片轮转调度算法属于交互式调度算法。', NULL, '对', '时间片轮转使每个就绪进程轮流获得一个时间片，响应及时，适合分时交互式系统。', 10.0, 1, '2026-10-12 09:15:00'),
(29, 5, 3, 2, '死锁的四个必要条件中，只要破坏其中一个条件就可以预防死锁。', NULL, '对', '死锁的四个必要条件是互斥、请求与保持、不可剥夺、循环等待，破坏其中任意一个即可防止死锁发生。', 10.0, 1, '2026-10-12 09:20:00'),
(30, 5, 3, 1, '操作系统中，虚拟内存的容量可以无限大。', NULL, '错', '虚拟内存受限于外存容量和地址位数（如 32 位系统地址空间为 4GB），不可能无限大。', 10.0, 1, '2026-10-12 09:25:00'),
(31, 1, 4, 1, '在 Java 中，使用关键字____来继承一个类。', NULL, 'extends', '类继承使用关键字 extends，实现接口使用关键字 implements。', 10.0, 1, '2026-10-08 09:45:00'),
(32, 1, 4, 2, '在 Java 中，异常处理结构由 try、catch 和____组成。', NULL, 'finally', '完整的异常处理结构为 try-catch-finally，finally 块中的代码无论是否发生异常都会执行。', 10.0, 1, '2026-10-08 09:50:00'),
(33, 2, 4, 1, 'SQL 中用于对查询结果分组的子句是____。', NULL, 'GROUP BY', 'GROUP BY 子句按照指定列对查询结果分组，常与聚集函数配合使用。', 15.0, 1, '2026-10-09 09:25:00'),
(34, 3, 4, 2, '队列是一种____（先进先出/后进先出）的线性表。', NULL, '先进先出', '队列只允许在队尾插入、在队头删除，因此是先进先出（FIFO）的线性表。', 10.0, 1, '2026-10-10 09:25:00'),
(35, 5, 4, 2, '若系统中有 3 个并发进程共享 2 台打印机，每个进程最多需要 1 台，则系统____（会/不会）发生死锁。', NULL, '不会', '每个进程最多申请 1 台打印机，在 3 个进程 2 台资源的情况下，至少有一个进程能获得资源并执行完成释放资源，不会形成循环等待，因此不会死锁。', 10.0, 1, '2026-10-12 09:30:00'),
(36, 1, 5, 2, '简述 Java 中方法重载（Overload）与方法重写（Override）的区别。', NULL, '重载发生在同一个类中，方法名相同而参数列表不同，与返回值类型无关，在编译期确定调用哪个方法；重写发生在子类与父类之间，方法名、参数列表和返回值类型都相同，访问权限不能更严格，在运行期通过动态绑定确定调用哪个方法。', '答出“同一类中、方法名相同、参数列表不同、编译期绑定”以及“子类与父类之间、方法签名相同、运行期动态绑定”即可得分。', 10.0, 1, '2026-10-08 09:55:00'),
(37, 2, 5, 2, '简述数据库第一范式、第二范式和第三范式的含义。', NULL, '第一范式要求字段具有原子性，不可再分；第二范式在满足第一范式的基础上，要求非主属性完全依赖于主键，消除部分依赖；第三范式在满足第二范式的基础上，要求非主属性不依赖于其他非主属性，消除传递依赖。', '按三个范式逐条答出要点即可：原子性、消除部分依赖、消除传递依赖。', 10.0, 1, '2026-10-09 09:30:00'),
(38, 3, 5, 3, '简述快速排序的基本思想及其平均时间复杂度。', NULL, '快速排序通过一趟排序选取基准元素，将待排序序列划分为两部分，使左侧元素均不大于基准、右侧元素均不小于基准，然后对左右两部分递归地进行同样的操作，直到整个序列有序；其平均时间复杂度为 O(n log n)。', '答出基准划分、递归处理左右子序列及平均时间复杂度 O(n log n) 即可。', 15.0, 1, '2026-10-10 09:30:00'),
(39, 4, 5, 2, '简述 TCP 三次握手的过程。', NULL, '第一次握手：客户端发送 SYN 报文，请求建立连接；第二次握手：服务器收到后回复 SYN+ACK 报文，表示同意连接；第三次握手：客户端再发送 ACK 报文进行确认。三次握手完成后，双方进入连接建立状态，开始可靠传输数据。', '按 SYN、SYN+ACK、ACK 三次报文交互顺序描述即可。', 25.0, 1, '2026-10-11 09:25:00'),
(40, 5, 5, 3, '简述死锁产生的四个必要条件。', NULL, '互斥条件，即资源在一段时间内只能被一个进程占用；请求与保持条件，即进程已保持至少一个资源又提出新的资源请求；不可剥夺条件，即进程已获得的资源在使用完之前不能被强行剥夺；循环等待条件，即存在一个进程资源的环形等待链。', '答出互斥、请求与保持、不可剥夺、循环等待四个条件并简要解释即可。', 10.0, 1, '2026-10-12 09:35:00');

-- 考试（5 场：进行中 2 场、未开始 1 场、已结束 1 场、草稿 1 场）
INSERT INTO t_exam (id, title, subject_id, description, start_time, end_time, duration_min, total_score, pass_score, switch_limit, show_answer, status, create_by, create_time) VALUES
(1, 'Java程序设计期中测试', 1, '覆盖 Java 基础语法、面向对象、集合框架与异常处理等核心知识，题型包括单选、多选、判断、填空与简答。请提前 5 分钟进入系统，开考后 60 分钟内完成作答。', '2026-12-22 08:00:00', '2026-12-31 23:59:59', 60, 100.0, 60.0, 3, 1, 1, 1, '2026-12-15 10:00:00'),
(2, '数据库原理随堂测验', 2, '针对 SQL 查询、事务特性与范式设计的阶段测验，共 7 题，限时 45 分钟。允许切屏 2 次，超过将自动交卷。', '2026-12-24 09:00:00', '2026-12-30 22:00:00', 45, 100.0, 60.0, 2, 1, 1, 1, '2026-12-16 14:30:00'),
(3, '数据结构单元测试', 3, '线性表、栈与队列、查找与排序章节单元测试，将于 2027 年 1 月 5 日统一开考，请同学们提前复习。', '2027-01-05 09:00:00', '2027-01-05 18:00:00', 50, 100.0, 60.0, 3, 1, 1, 1, '2026-12-18 09:20:00'),
(4, '计算机网络基础测验', 4, 'TCP/IP 体系结构、HTTP 与 DNS 等应用层协议专项测验，已于 2026 年 11 月 20 日结束。', '2026-11-12 08:00:00', '2026-11-20 22:00:00', 40, 100.0, 60.0, 2, 1, 2, 1, '2026-11-05 08:30:00'),
(5, '操作系统章节测试', 5, '进程与线程、处理机调度、死锁与页面置换章节测试，试卷已组好，待教研组审核后发布。', '2027-01-10 09:00:00', '2027-01-10 17:00:00', 45, 100.0, 60.0, 2, 1, 0, 1, '2026-12-20 11:00:00');

-- 组卷：考试 1（10 题，共 100 分）
INSERT INTO t_exam_question (exam_id, question_id, score, sort_order) VALUES
(1, 1, 10.0, 1), (1, 2, 8.0, 2), (1, 3, 10.0, 3), (1, 4, 12.0, 4), (1, 5, 10.0, 5),
(1, 17, 12.0, 6), (1, 18, 12.0, 7), (1, 23, 6.0, 8), (1, 31, 10.0, 9), (1, 36, 10.0, 10);

-- 组卷：考试 2（7 题，共 100 分）
INSERT INTO t_exam_question (exam_id, question_id, score, sort_order) VALUES
(2, 7, 15.0, 1), (2, 8, 15.0, 2), (2, 9, 15.0, 3), (2, 19, 20.0, 4), (2, 24, 10.0, 5), (2, 33, 15.0, 6), (2, 37, 10.0, 7);

-- 组卷：考试 3（7 题，共 100 分）
INSERT INTO t_exam_question (exam_id, question_id, score, sort_order) VALUES
(3, 10, 15.0, 1), (3, 11, 15.0, 2), (3, 12, 15.0, 3), (3, 20, 20.0, 4), (3, 25, 10.0, 5), (3, 34, 10.0, 6), (3, 38, 15.0, 7);

-- 组卷：考试 4（6 题，共 100 分）
INSERT INTO t_exam_question (exam_id, question_id, score, sort_order) VALUES
(4, 13, 15.0, 1), (4, 14, 15.0, 2), (4, 21, 20.0, 3), (4, 26, 15.0, 4), (4, 27, 10.0, 5), (4, 39, 25.0, 6);

-- 组卷：考试 5（8 题，共 100 分）
INSERT INTO t_exam_question (exam_id, question_id, score, sort_order) VALUES
(5, 15, 15.0, 1), (5, 16, 15.0, 2), (5, 22, 20.0, 3), (5, 28, 10.0, 4), (5, 29, 10.0, 5), (5, 30, 10.0, 6), (5, 35, 10.0, 7), (5, 40, 10.0, 8);

-- 考试记录（答卷）：考试 1 共 4 份（含 1 份待阅卷、2 份异常）
INSERT INTO t_exam_record (id, exam_id, user_id, start_time, submit_time, status, objective_score, subjective_score, total_score, passed, switch_count, away_seconds, risk_level, abnormal, auto_submitted, answers_json, create_time) VALUES
(1, 1, 3, '2026-12-23 10:00:00', '2026-12-23 10:38:00', 2, 78.0, 8.0, 86.0, 1, 0, 0, 'NORMAL', 0, 0, '{"1":"B","2":"C","3":"B","4":"A","5":"A","17":"ABC","18":"ABC","23":"错","31":"extends","36":"重载发生在同一个类中，方法名相同而参数列表不同，与返回值类型无关；重写发生在子类与父类之间，方法名、参数列表和返回值类型都相同。通过动态绑定在运行期确定调用哪个方法。"}', '2026-12-23 10:00:00'),
(2, 1, 4, '2026-12-23 14:00:00', '2026-12-23 14:42:00', 2, 70.0, 6.0, 76.0, 1, 1, 14, 'WARN', 0, 0, '{"1":"B","2":"A","3":"B","4":"B","5":"A","17":"ABC","18":"AB","23":"错","31":"extends","36":"重载可以发生在同一个类中，也可以发生在子类中；重写要求方法名相同、参数列表相同。"}', '2026-12-23 14:00:00'),
(3, 1, 5, '2026-12-23 15:00:00', '2026-12-23 15:02:10', 1, 70.0, 0.0, 70.0, 0, 4, 35, 'HIGH', 1, 1, '{"1":"B","2":"C","3":"C","4":"B","5":"B","17":"ABC","18":"ABC","23":"错","31":"extends","36":"重载是同一个类中方法名相同、参数列表不同，重写是子类重新实现父类的方法，两者在编译期和运行期确定调用的方式不同。"}', '2026-12-23 15:00:00'),
(4, 1, 6, '2026-12-24 09:05:00', '2026-12-24 09:11:30', 2, 32.0, 5.0, 37.0, 0, 7, 60, 'HIGH', 1, 1, '{"1":"B","2":"A","3":"C","4":"A","5":"B","17":"AB","18":"ABC","23":"对","31":"extends","36":"重载和重写的区别主要是参数列表不同，重载在同一个类中，重写在子类中。"}', '2026-12-24 09:05:00');

-- 考试记录：考试 4 共 6 份（已结束）
INSERT INTO t_exam_record (id, exam_id, user_id, start_time, submit_time, status, objective_score, subjective_score, total_score, passed, switch_count, away_seconds, risk_level, abnormal, auto_submitted, answers_json, create_time) VALUES
(5, 4, 2, '2026-11-14 09:00:00', '2026-11-14 09:32:00', 2, 65.0, 22.0, 87.0, 1, 0, 0, 'NORMAL', 0, 0, '{"13":"C","14":"B","21":"ABD","26":"错","27":"错","39":"第一次握手客户端发送 SYN 报文请求建立连接；第二次握手服务器回复 SYN+ACK 报文表示同意连接；第三次握手客户端发送 ACK 报文确认，连接建立。"}', '2026-11-14 09:00:00'),
(6, 4, 3, '2026-11-14 10:00:00', '2026-11-14 10:30:00', 2, 60.0, 20.0, 80.0, 1, 0, 0, 'NORMAL', 0, 0, '{"13":"C","14":"B","21":"ABD","26":"对","27":"对","39":"客户端先发送 SYN 请求连接，服务器回复 SYN+ACK，客户端再回复 ACK 确认，三次握手完成后双方开始传输数据。"}', '2026-11-14 10:00:00'),
(7, 4, 4, '2026-11-14 14:00:00', '2026-11-14 14:35:00', 2, 40.0, 18.0, 58.0, 0, 1, 9, 'WARN', 0, 0, '{"13":"C","14":"B","21":"AB","26":"对","27":"对","39":"第一次握手客户端发送 SYN；第二次握手服务器回复 SYN 和 ACK；第三次握手客户端回复 ACK，连接建立后开始传输数据。"}', '2026-11-14 14:00:00'),
(8, 4, 5, '2026-11-15 09:00:00', '2026-11-15 09:26:00', 2, 75.0, 21.0, 96.0, 1, 0, 0, 'NORMAL', 0, 0, '{"13":"C","14":"B","21":"ABD","26":"错","27":"对","39":"三次握手：第一次客户端发送 SYN；第二次服务器回复 SYN+ACK；第三次客户端发送 ACK。目的是同步序列号并确认双方收发能力正常。"}', '2026-11-15 09:00:00'),
(9, 4, 6, '2026-11-15 10:00:00', '2026-11-15 10:08:00', 2, 40.0, 12.0, 52.0, 0, 4, 41, 'HIGH', 1, 1, '{"13":"D","14":"B","21":"ABC","26":"错","27":"对","39":"客户端和服务器互相发送报文确认连接，三次握手完成之后即可通信。"}', '2026-11-15 10:00:00'),
(10, 4, 7, '2026-11-15 14:00:00', '2026-11-15 14:31:00', 2, 60.0, 23.0, 83.0, 1, 0, 0, 'NORMAL', 0, 0, '{"13":"C","14":"A","21":"ABD","26":"错","27":"对","39":"第一次握手：客户端发送 SYN；第二次握手：服务器回复 SYN+ACK；第三次握手：客户端发送 ACK，连接正式建立。"}', '2026-11-15 14:00:00');

-- 异常行为日志
INSERT INTO t_exam_behavior (record_id, behavior_type, detail, create_time) VALUES
(2, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-23 14:12:31'),
(2, 'BLUR', '浏览器窗口失去焦点', '2026-12-23 14:12:30'),
(3, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-23 15:00:32'),
(3, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-23 15:00:55'),
(3, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-23 15:01:18'),
(3, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-23 15:01:40'),
(3, 'BLUR', '浏览器窗口失去焦点', '2026-12-23 15:00:31'),
(3, 'BLUR', '浏览器窗口失去焦点', '2026-12-23 15:01:17'),
(3, 'COPY', '尝试复制题目内容', '2026-12-23 15:00:45'),
(4, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-24 09:06:10'),
(4, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-24 09:06:42'),
(4, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-24 09:07:15'),
(4, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-24 09:07:48'),
(4, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-24 09:08:20'),
(4, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-24 09:09:01'),
(4, 'SWITCH', '答题过程中切换到其他标签页', '2026-12-24 09:09:36'),
(4, 'BLUR', '浏览器窗口失去焦点', '2026-12-24 09:06:09'),
(4, 'BLUR', '浏览器窗口失去焦点', '2026-12-24 09:07:47'),
(4, 'PASTE', '尝试粘贴外部文本', '2026-12-24 09:08:05'),
(7, 'SWITCH', '答题过程中切换到其他标签页', '2026-11-14 14:15:22'),
(7, 'BLUR', '浏览器窗口失去焦点', '2026-11-14 14:15:21'),
(9, 'SWITCH', '答题过程中切换到其他标签页', '2026-11-15 10:01:05'),
(9, 'SWITCH', '答题过程中切换到其他标签页', '2026-11-15 10:01:44'),
(9, 'SWITCH', '答题过程中切换到其他标签页', '2026-11-15 10:02:20'),
(9, 'SWITCH', '答题过程中切换到其他标签页', '2026-11-15 10:03:02'),
(9, 'COPY', '尝试复制题目内容', '2026-11-15 10:01:30'),
(9, 'CONTEXT', '尝试使用鼠标右键', '2026-11-15 10:02:40');

-- 错题本
INSERT INTO t_wrong_question (user_id, question_id, exam_id, wrong_times, last_time) VALUES
(3, 4, 1, 1, '2026-12-23 10:38:00'),
(3, 26, 4, 1, '2026-11-14 10:30:00'),
(4, 2, 1, 1, '2026-12-23 14:42:00'),
(4, 18, 1, 1, '2026-12-23 14:42:00'),
(4, 21, 4, 1, '2026-11-14 14:35:00'),
(4, 26, 4, 1, '2026-11-14 14:35:00'),
(5, 3, 1, 1, '2026-12-23 15:02:10'),
(5, 5, 1, 1, '2026-12-23 15:02:10'),
(6, 2, 1, 1, '2026-12-24 09:11:30'),
(6, 3, 1, 1, '2026-12-24 09:11:30'),
(6, 4, 1, 1, '2026-12-24 09:11:30'),
(6, 5, 1, 1, '2026-12-24 09:11:30'),
(6, 17, 1, 1, '2026-12-24 09:11:30'),
(6, 23, 1, 1, '2026-12-24 09:11:30'),
(6, 13, 4, 1, '2026-11-15 10:08:00'),
(6, 21, 4, 1, '2026-11-15 10:08:00'),
(2, 27, 4, 1, '2026-11-14 09:32:00'),
(7, 14, 4, 1, '2026-11-15 14:31:00');

-- 公告
INSERT INTO t_notice (id, title, category, content, top, views, status, create_by, create_time, update_time) VALUES
(1, '关于 2026-2027 学年第一学期期末在线考试安排的通知', '考试安排', '各位同学：\n本学期期末在线考试将于 2026 年 12 月 22 日至 2027 年 1 月 10 日期间陆续进行，现将有关事项通知如下：\n一、考试科目包括 Java 程序设计、数据库原理、数据结构、计算机网络、操作系统，具体考试时间以“考试大厅”显示为准。\n二、每场考试均在规定的时间窗口内开考，开考后系统自动按考试时长倒计时，倒计时结束将自动交卷，请合理安排答题时间。\n三、考生须使用本人账号登录，独立完成作答。考试期间系统会记录切屏、窗口失焦、复制粘贴等异常行为，切屏次数超过试卷上限将自动交卷并标记为异常答卷。\n四、如遇网络故障等特殊情况，请在倒计时结束后及时联系任课教师或教务处说明情况。\n\n贵阳信息科技学院 教务处\n2026 年 12 月 20 日', 1, 328, 1, 1, '2026-12-20 09:00:00', '2026-12-20 09:00:00'),
(2, '智考在线考试系统考生操作指南', '系统公告', '为帮助同学们顺利完成在线考试，现将系统操作流程说明如下：\n1. 登录系统：在登录页输入账号、密码与图形验证码，学生账号由教务统一分配，初始密码为 123456。\n2. 进入考试：在“考试大厅”选择状态为“进行中”的考试，阅读考试说明与考场规则后点击“开始考试”。\n3. 在线作答：左侧为题目列表，右侧为答题卡，可点击题号快速定位；系统每 30 秒自动保存一次作答进度，也可手动点击“保存进度”。\n4. 提交试卷：确认所有题目作答完成后点击“交卷”，系统将自动批改单选、多选、判断与填空题，含简答题的试卷提交后进入待阅卷状态。\n5. 查看结果：交卷后可在“我的考试”中查看成绩与逐题解析，答错的题目会自动收录到错题本。', 0, 256, 1, 1, '2026-12-18 14:20:00', '2026-12-18 14:20:00'),
(3, '在线考试考场纪律与异常行为认定办法', '政策通知', '为维护在线考试的公平性与严肃性，现将考场纪律及异常行为认定办法公布如下：\n一、考生应在安静、光线充足且网络稳定的环境中独立作答，不得与他人交流或查阅资料。\n二、考试过程中切换浏览器标签页、最小化窗口或使页面失去焦点，系统将记录一次切屏行为；切屏次数超过试卷设定的上限时，系统将强制交卷。\n三、复制、粘贴、右键菜单等操作将被系统记录并写入异常行为日志，作为阅卷与成绩认定的参考依据。\n四、异常行为记录分为正常（NORMAL）、警告（WARN）、高风险（HIGH）三个风险等级，高风险答卷将由教务处人工复核。\n五、对存在严重违纪行为的考生，学校将依据有关规定处理。', 0, 412, 1, 1, '2026-12-16 10:00:00', '2026-12-16 10:00:00'),
(4, 'Java程序设计期中测试成绩发布通知', '考试安排', 'Java 程序设计期中测试阅卷工作已接近完成，已完成阅卷的答卷成绩已在系统中公布，请同学们登录后在“我的考试”中查询成绩与逐题解析。对成绩有疑问的同学，请于本周五前向任课教师反馈。', 0, 187, 1, 1, '2026-12-24 16:00:00', '2026-12-24 16:00:00'),
(5, '数据库原理随堂测验开考提醒', '考试安排', '数据库原理随堂测验现已开放作答，考试时间窗口为 2026 年 12 月 24 日 09:00 至 2026 年 12 月 30 日 22:00，考试时长 45 分钟，允许切屏 2 次。请同学们合理安排时间，在截止前完成作答。', 0, 143, 1, 1, '2026-12-24 09:00:00', '2026-12-24 09:00:00'),
(6, '智考在线考试系统维护升级公告', '系统公告', '为提升系统稳定性，平台将于 2026 年 12 月 28 日 00:00 至 02:00 进行例行维护升级，期间可能短暂无法访问。请同学们避开维护时段参加考试，由此带来的不便敬请谅解。', 0, 96, 1, 1, '2026-12-25 11:30:00', '2026-12-25 11:30:00');

-- 站内消息
INSERT INTO t_notification (user_id, title, content, type, link, is_read, create_time) VALUES
(2, '欢迎使用智考在线考试系统', '你的账号已开通，可在“考试大厅”查看已发布的考试安排，祝取得好成绩！', 'SYSTEM', '/exam/hall', 1, '2026-12-20 09:30:00'),
(3, '欢迎使用智考在线考试系统', '你的账号已开通，可在“考试大厅”查看已发布的考试安排，祝取得好成绩！', 'SYSTEM', '/exam/hall', 1, '2026-12-20 09:30:00'),
(4, '欢迎使用智考在线考试系统', '你的账号已开通，可在“考试大厅”查看已发布的考试安排，祝取得好成绩！', 'SYSTEM', '/exam/hall', 0, '2026-12-20 09:30:00'),
(5, '欢迎使用智考在线考试系统', '你的账号已开通，可在“考试大厅”查看已发布的考试安排，祝取得好成绩！', 'SYSTEM', '/exam/hall', 0, '2026-12-20 09:30:00'),
(6, '欢迎使用智考在线考试系统', '你的账号已开通，可在“考试大厅”查看已发布的考试安排，祝取得好成绩！', 'SYSTEM', '/exam/hall', 0, '2026-12-20 09:30:00'),
(7, '欢迎使用智考在线考试系统', '你的账号已开通，可在“考试大厅”查看已发布的考试安排，祝取得好成绩！', 'SYSTEM', '/exam/hall', 0, '2026-12-20 09:30:00'),
(3, '成绩通知：Java程序设计期中测试', '你的 Java程序设计期中测试 已完成阅卷，总分 86.0 分，已通过。点击查看答卷解析。', 'GRADE', '/exam/result?id=1', 1, '2026-12-24 17:00:00'),
(4, '成绩通知：Java程序设计期中测试', '你的 Java程序设计期中测试 已完成阅卷，总分 76.0 分，已通过。点击查看答卷解析。', 'GRADE', '/exam/result?id=2', 0, '2026-12-24 17:00:00'),
(3, '成绩通知：计算机网络基础测验', '你的 计算机网络基础测验 已完成阅卷，总分 80.0 分，已通过。点击查看答卷解析。', 'GRADE', '/exam/result?id=6', 0, '2026-11-18 10:00:00'),
(2, '成绩通知：计算机网络基础测验', '你的 计算机网络基础测验 已完成阅卷，总分 87.0 分，已通过。点击查看答卷解析。', 'GRADE', '/exam/result?id=5', 0, '2026-11-18 10:00:00'),
(5, '试卷提交通知：Java程序设计期中测试', '你的 Java程序设计期中测试 因切屏次数超过限制已自动交卷，答卷已进入待阅卷状态。', 'GRADE', '/exam/result?id=3', 0, '2026-12-23 15:02:10'),
(6, '成绩通知：Java程序设计期中测试', '你的 Java程序设计期中测试 已完成阅卷，总分 37.0 分，未达到及格线。点击查看答卷解析。', 'GRADE', '/exam/result?id=4', 0, '2026-12-24 17:10:00'),
(2, '数据库原理随堂测验开考提醒', '数据库原理随堂测验已开放作答，请于 2026-12-30 22:00 前完成，考试时长 45 分钟。', 'EXAM', '/exam/detail?id=2', 0, '2026-12-24 09:05:00'),
(3, '数据库原理随堂测验开考提醒', '数据库原理随堂测验已开放作答，请于 2026-12-30 22:00 前完成，考试时长 45 分钟。', 'EXAM', '/exam/detail?id=2', 0, '2026-12-24 09:05:00'),
(4, '数据库原理随堂测验开考提醒', '数据库原理随堂测验已开放作答，请于 2026-12-30 22:00 前完成，考试时长 45 分钟。', 'EXAM', '/exam/detail?id=2', 0, '2026-12-24 09:05:00'),
(5, '数据库原理随堂测验开考提醒', '数据库原理随堂测验已开放作答，请于 2026-12-30 22:00 前完成，考试时长 45 分钟。', 'EXAM', '/exam/detail?id=2', 0, '2026-12-24 09:05:00'),
(6, '数据库原理随堂测验开考提醒', '数据库原理随堂测验已开放作答，请于 2026-12-30 22:00 前完成，考试时长 45 分钟。', 'EXAM', '/exam/detail?id=2', 0, '2026-12-24 09:05:00'),
(7, '数据库原理随堂测验开考提醒', '数据库原理随堂测验已开放作答，请于 2026-12-30 22:00 前完成，考试时长 45 分钟。', 'EXAM', '/exam/detail?id=2', 0, '2026-12-24 09:05:00');
