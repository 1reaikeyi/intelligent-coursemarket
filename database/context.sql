-- 1. course_audit 课程审核
CREATE TABLE course_audit (
    id BIGSERIAL NOT NULL,
    course_id bigint NOT NULL,
    audit_mind varchar(255) DEFAULT NULL,
    audit_status varchar(10) NOT NULL,
    audit_people varchar(50) DEFAULT NULL,
    audit_date timestamp DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE course_audit IS '课程审核';
COMMENT ON COLUMN course_audit.id IS '主键';
COMMENT ON COLUMN course_audit.course_id IS '课程id';
COMMENT ON COLUMN course_audit.audit_mind IS '审核意见';
COMMENT ON COLUMN course_audit.audit_status IS '审核状态';
COMMENT ON COLUMN course_audit.audit_people IS '审核人';
COMMENT ON COLUMN course_audit.audit_date IS '审核时间';

-- 2. course_base 课程基本信息
CREATE TABLE course_base (
    id BIGSERIAL NOT NULL,
    company_id bigint NOT NULL,
    company_name varchar(255) DEFAULT NULL,
    name varchar(100) NOT NULL,
    users varchar(500) DEFAULT NULL,
    tags varchar(50) DEFAULT NULL,
    mt varchar(20) NOT NULL,
    st varchar(20) NOT NULL,
    grade varchar(32) NOT NULL,
    teachmode varchar(32) NOT NULL,
    description text,
    pic varchar(500) DEFAULT NULL,
    create_date timestamp DEFAULT NULL,
    change_date timestamp DEFAULT NULL,
    create_people varchar(50) DEFAULT NULL,
    change_people varchar(50) DEFAULT NULL,
    audit_status varchar(10) NOT NULL,
    status varchar(10) NOT NULL DEFAULT '1',
    PRIMARY KEY (id)
);
COMMENT ON TABLE course_base IS '课程基本信息';
COMMENT ON COLUMN course_base.id IS '主键';
COMMENT ON COLUMN course_base.company_id IS '机构ID';
COMMENT ON COLUMN course_base.company_name IS '机构名称';
COMMENT ON COLUMN course_base.name IS '课程名称';
COMMENT ON COLUMN course_base.users IS '适用人群';
COMMENT ON COLUMN course_base.tags IS '课程标签';
COMMENT ON COLUMN course_base.mt IS '大分类';
COMMENT ON COLUMN course_base.st IS '小分类';
COMMENT ON COLUMN course_base.grade IS '课程等级';
COMMENT ON COLUMN course_base.teachmode IS '教育模式(common普通，record 录播，live直播等）';
COMMENT ON COLUMN course_base.description IS '课程介绍';
COMMENT ON COLUMN course_base.pic IS '课程图片';
COMMENT ON COLUMN course_base.create_date IS '创建时间';
COMMENT ON COLUMN course_base.change_date IS '修改时间';
COMMENT ON COLUMN course_base.create_people IS '创建人';
COMMENT ON COLUMN course_base.change_people IS '更新人';
COMMENT ON COLUMN course_base.audit_status IS '审核状态';
COMMENT ON COLUMN course_base.status IS '课程发布状态 未发布  已发布 下线';

-- 3. course_category 课程分类
CREATE TABLE course_category (
    id varchar(20) NOT NULL,
    name varchar(32) NOT NULL,
    label varchar(32) DEFAULT NULL,
    parentid varchar(20) NOT NULL DEFAULT '0',
    is_show smallint DEFAULT NULL,
    orderby int DEFAULT NULL,
    is_leaf smallint DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE course_category IS '课程分类';
COMMENT ON COLUMN course_category.id IS '主键';
COMMENT ON COLUMN course_category.name IS '分类名称';
COMMENT ON COLUMN course_category.label IS '分类标签默认和名称一样';
COMMENT ON COLUMN course_category.parentid IS '父结点id（第一级的父节点是0，自关联字段id）';
COMMENT ON COLUMN course_category.is_show IS '是否显示';
COMMENT ON COLUMN course_category.orderby IS '排序字段';
COMMENT ON COLUMN course_category.is_leaf IS '是否叶子';

-- 4. course_market 课程营销信息
CREATE TABLE course_market (
    id bigint NOT NULL,
    charge varchar(32) NOT NULL,
    price numeric(10,2) DEFAULT NULL,
    original_price numeric(10,2) DEFAULT NULL,
    qq varchar(32) DEFAULT NULL,
    wechat varchar(64) DEFAULT NULL,
    phone varchar(32) DEFAULT NULL,
    valid_days int DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE course_market IS '课程营销信息';
COMMENT ON COLUMN course_market.id IS '主键，课程id';
COMMENT ON COLUMN course_market.charge IS '收费规则，对应数据字典';
COMMENT ON COLUMN course_market.price IS '现价';
COMMENT ON COLUMN course_market.original_price IS '原价';
COMMENT ON COLUMN course_market.qq IS '咨询qq';
COMMENT ON COLUMN course_market.wechat IS '微信';
COMMENT ON COLUMN course_market.phone IS '电话';
COMMENT ON COLUMN course_market.valid_days IS '有效期天数';

-- 5. course_publish 课程发布
CREATE TABLE course_publish (
    id bigint NOT NULL,
    company_id bigint NOT NULL,
    company_name varchar(255) DEFAULT NULL,
    name varchar(100) NOT NULL,
    users varchar(500) NOT NULL,
    tags varchar(32) DEFAULT NULL,
    username varchar(32) DEFAULT NULL,
    mt varchar(20) NOT NULL,
    mt_name varchar(255) NOT NULL,
    st varchar(20) NOT NULL,
    st_name varchar(255) NOT NULL,
    grade varchar(32) NOT NULL,
    teachmode varchar(32) NOT NULL,
    pic varchar(500) NOT NULL,
    description text,
    market text,
    teachplan text,
    teachers text,
    create_date timestamp DEFAULT NULL,
    online_date timestamp DEFAULT NULL,
    offline_date timestamp DEFAULT NULL,
    status varchar(10) DEFAULT '1',
    remark varchar(500) DEFAULT NULL,
    charge varchar(32) DEFAULT NULL,
    price numeric(10,2) DEFAULT NULL,
    original_price numeric(10,2) DEFAULT NULL,
    valid_days int DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE course_publish IS '课程发布';
COMMENT ON COLUMN course_publish.id IS '主键';
COMMENT ON COLUMN course_publish.company_id IS '机构ID';
COMMENT ON COLUMN course_publish.company_name IS '公司名称';
COMMENT ON COLUMN course_publish.name IS '课程名称';
COMMENT ON COLUMN course_publish.users IS '适用人群';
COMMENT ON COLUMN course_publish.tags IS '标签';
COMMENT ON COLUMN course_publish.username IS '创建人';
COMMENT ON COLUMN course_publish.mt IS '大分类';
COMMENT ON COLUMN course_publish.mt_name IS '大分类名称';
COMMENT ON COLUMN course_publish.st IS '小分类';
COMMENT ON COLUMN course_publish.st_name IS '小分类名称';
COMMENT ON COLUMN course_publish.grade IS '课程等级';
COMMENT ON COLUMN course_publish.teachmode IS '教育模式';
COMMENT ON COLUMN course_publish.pic IS '课程图片';
COMMENT ON COLUMN course_publish.description IS '课程介绍';
COMMENT ON COLUMN course_publish.market IS '课程营销信息，json格式';
COMMENT ON COLUMN course_publish.teachplan IS '所有课程计划，json格式';
COMMENT ON COLUMN course_publish.teachers IS '教师信息，json格式';
COMMENT ON COLUMN course_publish.create_date IS '发布时间';
COMMENT ON COLUMN course_publish.online_date IS '上架时间';
COMMENT ON COLUMN course_publish.offline_date IS '下架时间';
COMMENT ON COLUMN course_publish.status IS '发布状态';
COMMENT ON COLUMN course_publish.remark IS '备注';
COMMENT ON COLUMN course_publish.charge IS '收费规则，对应数据字典--203';
COMMENT ON COLUMN course_publish.price IS '现价';
COMMENT ON COLUMN course_publish.original_price IS '原价';
COMMENT ON COLUMN course_publish.valid_days IS '课程有效期天数';

-- 6. course_publish_pre 课程发布预表
CREATE TABLE course_publish_pre (
    id bigint NOT NULL,
    company_id bigint NOT NULL,
    company_name varchar(255) DEFAULT NULL,
    name varchar(100) NOT NULL,
    users varchar(500) NOT NULL,
    tags varchar(32) DEFAULT NULL,
    username varchar(32) DEFAULT NULL,
    mt varchar(20) NOT NULL,
    mt_name varchar(255) NOT NULL,
    st varchar(20) NOT NULL,
    st_name varchar(255) NOT NULL,
    grade varchar(32) NOT NULL,
    teachmode varchar(32) NOT NULL,
    pic varchar(500) NOT NULL,
    description text,
    market text,
    teachplan text,
    teachers text,
    create_date timestamp DEFAULT NULL,
    audit_date timestamp DEFAULT NULL,
    status varchar(10) DEFAULT '1',
    remark varchar(500) DEFAULT NULL,
    charge varchar(32) DEFAULT NULL,
    price numeric(10,2) DEFAULT NULL,
    original_price numeric(10,2) DEFAULT NULL,
    valid_days int DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE course_publish_pre IS '课程发布预表';
COMMENT ON COLUMN course_publish_pre.id IS '主键';
COMMENT ON COLUMN course_publish_pre.company_id IS '机构ID';
COMMENT ON COLUMN course_publish_pre.company_name IS '公司名称';
COMMENT ON COLUMN course_publish_pre.name IS '课程名称';
COMMENT ON COLUMN course_publish_pre.users IS '适用人群';
COMMENT ON COLUMN course_publish_pre.tags IS '标签';
COMMENT ON COLUMN course_publish_pre.username IS '创建人';
COMMENT ON COLUMN course_publish_pre.mt IS '大分类';
COMMENT ON COLUMN course_publish_pre.mt_name IS '大分类名称';
COMMENT ON COLUMN course_publish_pre.st IS '小分类';
COMMENT ON COLUMN course_publish_pre.st_name IS '小分类名称';
COMMENT ON COLUMN course_publish_pre.grade IS '课程等级';
COMMENT ON COLUMN course_publish_pre.teachmode IS '教育模式';
COMMENT ON COLUMN course_publish_pre.pic IS '课程图片';
COMMENT ON COLUMN course_publish_pre.description IS '课程介绍';
COMMENT ON COLUMN course_publish_pre.market IS '课程营销信息，json格式';
COMMENT ON COLUMN course_publish_pre.teachplan IS '所有课程计划，json格式';
COMMENT ON COLUMN course_publish_pre.teachers IS '教师信息，json格式';
COMMENT ON COLUMN course_publish_pre.create_date IS '提交时间';
COMMENT ON COLUMN course_publish_pre.audit_date IS '审核时间';
COMMENT ON COLUMN course_publish_pre.status IS '状态';
COMMENT ON COLUMN course_publish_pre.remark IS '备注';
COMMENT ON COLUMN course_publish_pre.charge IS '收费规则，对应数据字典--203';
COMMENT ON COLUMN course_publish_pre.price IS '现价';
COMMENT ON COLUMN course_publish_pre.original_price IS '原价';
COMMENT ON COLUMN course_publish_pre.valid_days IS '课程有效期天数';

-- 7. course_teacher 课程‑教师关系表
CREATE TABLE course_teacher (
    id BIGSERIAL NOT NULL,
    course_id bigint DEFAULT NULL,
    teacher_name varchar(60) DEFAULT NULL,
    position varchar(255) DEFAULT NULL,
    introduction varchar(1024) DEFAULT NULL,
    photograph varchar(1024) DEFAULT NULL,
    create_date timestamp DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE (course_id, teacher_name)
);
COMMENT ON TABLE course_teacher IS '课程-教师关系表';
COMMENT ON COLUMN course_teacher.id IS '主键';
COMMENT ON COLUMN course_teacher.course_id IS '课程标识';
COMMENT ON COLUMN course_teacher.teacher_name IS '教师标识';
COMMENT ON COLUMN course_teacher.position IS '教师职位';
COMMENT ON COLUMN course_teacher.introduction IS '教师简介';
COMMENT ON COLUMN course_teacher.photograph IS '照片';
COMMENT ON COLUMN course_teacher.create_date IS '创建时间';

-- 8. mq_message mq消息表
CREATE TABLE mq_message (
    id BIGSERIAL NOT NULL,
    message_type varchar(32) NOT NULL,
    business_key1 varchar(64) DEFAULT NULL,
    business_key2 varchar(255) DEFAULT NULL,
    business_key3 varchar(512) DEFAULT NULL,
    execute_num integer NOT NULL DEFAULT 0,
    state char(1) NOT NULL DEFAULT '0',
    returnfailure_date timestamp DEFAULT NULL,
    returnsuccess_date timestamp DEFAULT NULL,
    returnfailure_msg varchar(2048) DEFAULT NULL,
    execute_date timestamp DEFAULT NULL,
    stage_state1 char(1) NOT NULL DEFAULT '0',
    stage_state2 char(1) NOT NULL DEFAULT '0',
    stage_state3 char(1) NOT NULL DEFAULT '0',
    stage_state4 char(1) NOT NULL DEFAULT '0',
    PRIMARY KEY (id)
);
COMMENT ON TABLE mq_message IS 'mq消息表';
COMMENT ON COLUMN mq_message.id IS '消息id';
COMMENT ON COLUMN mq_message.message_type IS '消息类型代码: course_publish ,  media_test';
COMMENT ON COLUMN mq_message.business_key1 IS '关联业务信息';
COMMENT ON COLUMN mq_message.business_key2 IS '关联业务信息';
COMMENT ON COLUMN mq_message.business_key3 IS '关联业务信息';
COMMENT ON COLUMN mq_message.execute_num IS '通知次数';
COMMENT ON COLUMN mq_message.state IS '处理状态，0:初始，1:成功';
COMMENT ON COLUMN mq_message.returnfailure_date IS '回复失败时间';
COMMENT ON COLUMN mq_message.returnsuccess_date IS '回复成功时间';
COMMENT ON COLUMN mq_message.returnfailure_msg IS '回复失败内容';
COMMENT ON COLUMN mq_message.execute_date IS '最近通知时间';
COMMENT ON COLUMN mq_message.stage_state1 IS '阶段1处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message.stage_state2 IS '阶段2处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message.stage_state3 IS '阶段3处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message.stage_state4 IS '阶段4处理状态, 0:初始，1:成功';

-- 9. mq_message_history mq消息历史表
CREATE TABLE mq_message_history (
    id bigint NOT NULL,
    message_type varchar(32) NOT NULL,
    business_key1 varchar(64) DEFAULT NULL,
    business_key2 varchar(255) DEFAULT NULL,
    business_key3 varchar(512) DEFAULT NULL,
    execute_num integer DEFAULT NULL,
    state integer DEFAULT NULL,
    returnfailure_date timestamp DEFAULT NULL,
    returnsuccess_date timestamp DEFAULT NULL,
    returnfailure_msg varchar(255) DEFAULT NULL,
    execute_date timestamp DEFAULT NULL,
    stage_state1 char(1) DEFAULT NULL,
    stage_state2 char(1) DEFAULT NULL,
    stage_state3 char(1) DEFAULT NULL,
    stage_state4 char(1) DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE mq_message_history IS 'mq消息历史表';
COMMENT ON COLUMN mq_message_history.id IS '消息id';
COMMENT ON COLUMN mq_message_history.message_type IS '消息类型代码';
COMMENT ON COLUMN mq_message_history.business_key1 IS '关联业务信息';
COMMENT ON COLUMN mq_message_history.business_key2 IS '关联业务信息';
COMMENT ON COLUMN mq_message_history.business_key3 IS '关联业务信息';
COMMENT ON COLUMN mq_message_history.execute_num IS '通知次数';
COMMENT ON COLUMN mq_message_history.state IS '处理状态，0:初始，1:成功，2:失败';
COMMENT ON COLUMN mq_message_history.returnfailure_date IS '回复失败时间';
COMMENT ON COLUMN mq_message_history.returnsuccess_date IS '回复成功时间';
COMMENT ON COLUMN mq_message_history.returnfailure_msg IS '回复失败内容';
COMMENT ON COLUMN mq_message_history.execute_date IS '最近通知时间';

--10. teachplan 课程计划（章节/小节）
CREATE TABLE teachplan (
    id BIGSERIAL NOT NULL,
    pname varchar(64) NOT NULL,
    parentid bigint NOT NULL,
    grade smallint NOT NULL,
    media_type varchar(10) DEFAULT NULL,
    start_time timestamp DEFAULT NULL,
    end_time timestamp DEFAULT NULL,
    description varchar(500) DEFAULT NULL,
    timelength varchar(30) DEFAULT NULL,
    orderby int DEFAULT 0,
    course_id bigint NOT NULL,
    course_pub_id bigint DEFAULT NULL,
    status int NOT NULL DEFAULT 1,
    is_preview char(1) DEFAULT '0',
    create_date timestamp DEFAULT NULL,
    change_date timestamp DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE teachplan IS '课程计划';
COMMENT ON COLUMN teachplan.id IS '主键';
COMMENT ON COLUMN teachplan.pname IS '课程计划名称';
COMMENT ON COLUMN teachplan.parentid IS '课程计划父级Id';
COMMENT ON COLUMN teachplan.grade IS '层级，分为1、2、3级';
COMMENT ON COLUMN teachplan.media_type IS '课程类型:1视频、2文档';
COMMENT ON COLUMN teachplan.start_time IS '开始直播时间';
COMMENT ON COLUMN teachplan.end_time IS '直播结束时间';
COMMENT ON COLUMN teachplan.description IS '章节及课程时介绍';
COMMENT ON COLUMN teachplan.timelength IS '时长，单位时:分:秒';
COMMENT ON COLUMN teachplan.orderby IS '排序字段';
COMMENT ON COLUMN teachplan.course_id IS '课程标识';
COMMENT ON COLUMN teachplan.course_pub_id IS '课程发布标识';
COMMENT ON COLUMN teachplan.status IS '状态（1正常  0删除）';
COMMENT ON COLUMN teachplan.is_preview IS '是否支持试学或预览（试看）';
COMMENT ON COLUMN teachplan.create_date IS '创建时间';
COMMENT ON COLUMN teachplan.change_date IS '修改时间';

--11. teachplan_media 课程计划媒资关联
CREATE TABLE teachplan_media (
    id BIGSERIAL NOT NULL,
    media_id varchar(32) DEFAULT NULL,
    teachplan_id bigint NOT NULL,
    course_id bigint NOT NULL,
    media_fileName varchar(150) NOT NULL,
    create_date timestamp DEFAULT NULL,
    create_people varchar(60) DEFAULT NULL,
    change_people varchar(60) DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE teachplan_media IS '课程计划媒资关联';
COMMENT ON COLUMN teachplan_media.id IS '主键';
COMMENT ON COLUMN teachplan_media.media_id IS '媒资文件id';
COMMENT ON COLUMN teachplan_media.teachplan_id IS '课程计划标识';
COMMENT ON COLUMN teachplan_media.course_id IS '课程标识';
COMMENT ON COLUMN teachplan_media.media_fileName IS '媒资文件原始名称';
COMMENT ON COLUMN teachplan_media.create_date IS '创建时间';
COMMENT ON COLUMN teachplan_media.create_people IS '创建人';
COMMENT ON COLUMN teachplan_media.change_people IS '修改人';

--12. teachplan_work 课程计划作业关联
CREATE TABLE teachplan_work (
    id BIGSERIAL NOT NULL,
    work_id bigint NOT NULL,
    work_title varchar(60) NOT NULL,
    teachplan_id bigint NOT NULL,
    course_id bigint DEFAULT NULL,
    create_date timestamp DEFAULT NULL,
    course_pub_id bigint DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE teachplan_work IS '课程计划作业关联';
COMMENT ON COLUMN teachplan_work.id IS '主键';
COMMENT ON COLUMN teachplan_work.work_id IS '作业信息标识';
COMMENT ON COLUMN teachplan_work.work_title IS '作业标题';
COMMENT ON COLUMN teachplan_work.teachplan_id IS '课程计划标识';
COMMENT ON COLUMN teachplan_work.course_id IS '课程标识';
COMMENT ON COLUMN teachplan_work.create_date IS '创建时间';
COMMENT ON COLUMN teachplan_work.course_pub_id IS '课程发布标识';
