-- ===================== media_files 媒资信息 =====================
CREATE TABLE media_files (
    id varchar(32) NOT NULL,
    filename varchar(255) NOT NULL,
    file_type varchar(12) DEFAULT NULL,
    tags varchar(120) DEFAULT NULL,
    bucket varchar(128) DEFAULT NULL,
    file_path varchar(512) DEFAULT NULL,
    file_id varchar(32) NOT NULL,
    url varchar(1024) DEFAULT NULL,
    username varchar(60) DEFAULT NULL,
    create_date timestamp DEFAULT NULL,
    change_date timestamp DEFAULT NULL,
    status varchar(12) DEFAULT '1',
    remark varchar(32) DEFAULT NULL,
    audit_status varchar(12) DEFAULT NULL,
    audit_mind varchar(255) DEFAULT NULL,
    file_size bigint DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE (file_id)
);
COMMENT ON TABLE media_files IS '媒资信息';
COMMENT ON COLUMN media_files.id IS '文件id,md5值';
COMMENT ON COLUMN media_files.filename IS '文件名称';
COMMENT ON COLUMN media_files.file_type IS '文件类型（图片、文档，视频）';
COMMENT ON COLUMN media_files.tags IS '标签';
COMMENT ON COLUMN media_files.bucket IS '存储目录';
COMMENT ON COLUMN media_files.file_path IS '存储路径';
COMMENT ON COLUMN media_files.file_id IS '文件id';
COMMENT ON COLUMN media_files.url IS '媒资文件访问地址';
COMMENT ON COLUMN media_files.username IS '上传人';
COMMENT ON COLUMN media_files.create_date IS '上传时间';
COMMENT ON COLUMN media_files.change_date IS '修改时间';
COMMENT ON COLUMN media_files.status IS '状态,1:正常，0:不展示';
COMMENT ON COLUMN media_files.remark IS '备注';
COMMENT ON COLUMN media_files.audit_status IS '审核状态';
COMMENT ON COLUMN media_files.audit_mind IS '审核意见';
COMMENT ON COLUMN media_files.file_size IS '文件大小';

-- 测试数据
INSERT INTO media_files(id,filename,file_type,tags,bucket,file_path,file_id,url,username,create_date,change_date,status,remark,audit_status,audit_mind,file_size)
VALUES
('md5001','java8_lambda.avi','视频','java,课程','media-bucket','/video/java8_lambda.avi','m001','http://127.0.0.1:9000/media/m001.avi','admin',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'1','','','',10485760);


-- ===================== media_process 媒资处理任务 =====================
CREATE TABLE media_process (
    id BIGSERIAL NOT NULL,
    file_id varchar(120) NOT NULL,
    filename varchar(255) NOT NULL,
    bucket varchar(128) NOT NULL,
    file_path varchar(512) DEFAULT NULL,
    status varchar(12) NOT NULL,
    create_date timestamp NOT NULL,
    finish_date timestamp DEFAULT NULL,
    url varchar(1024) DEFAULT NULL,
    errormsg varchar(1024) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE (file_id)
);
COMMENT ON TABLE media_process IS '媒资处理任务';
COMMENT ON COLUMN media_process.id IS '主键';
COMMENT ON COLUMN media_process.file_id IS '文件标识';
COMMENT ON COLUMN media_process.filename IS '文件名称';
COMMENT ON COLUMN media_process.bucket IS '存储桶';
COMMENT ON COLUMN media_process.file_path IS '存储路径';
COMMENT ON COLUMN media_process.status IS '状态,1:未处理，2：处理成功  3处理失败';
COMMENT ON COLUMN media_process.create_date IS '上传时间';
COMMENT ON COLUMN media_process.finish_date IS '完成时间';
COMMENT ON COLUMN media_process.url IS '媒资文件访问地址';
COMMENT ON COLUMN media_process.errormsg IS '失败原因';

-- 测试数据
INSERT INTO media_process(file_id,filename,bucket,file_path,status,create_date,finish_date,url,errormsg)
VALUES
('m001','java8_lambda.avi','media-bucket','/video/java8_lambda.avi','2',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'http://127.0.0.1:9000/media/m001.avi','');


-- ===================== media_process_history 媒资处理历史 =====================
CREATE TABLE media_process_history (
    id bigint NOT NULL,
    file_id varchar(120) NOT NULL,
    filename varchar(255) NOT NULL,
    bucket varchar(128) NOT NULL,
    status varchar(12) NOT NULL,
    create_date timestamp NOT NULL,
    finish_date timestamp NOT NULL,
    url varchar(1024) NOT NULL,
    file_path varchar(512) DEFAULT NULL,
    errormsg varchar(1024) DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE media_process_history IS '媒资处理历史';
COMMENT ON COLUMN media_process_history.id IS '主键';
COMMENT ON COLUMN media_process_history.file_id IS '文件标识';
COMMENT ON COLUMN media_process_history.filename IS '文件名称';
COMMENT ON COLUMN media_process_history.bucket IS '存储源';
COMMENT ON COLUMN media_process_history.status IS '状态,1:未处理，2：处理成功  3处理失败';
COMMENT ON COLUMN media_process_history.create_date IS '上传时间';
COMMENT ON COLUMN media_process_history.finish_date IS '完成时间';
COMMENT ON COLUMN media_process_history.url IS '媒资文件访问地址';
COMMENT ON COLUMN media_process_history.file_path IS '文件路径';
COMMENT ON COLUMN media_process_history.errormsg IS '失败原因';

-- 测试数据
INSERT INTO media_process_history(id,file_id,filename,bucket,status,create_date,finish_date,url,file_path,errormsg)
VALUES
(1,'m001','java8_lambda.avi','media-bucket','2',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'http://127.0.0.1:9000/media/m001.avi','/video/java8_lambda.avi','');


-- ===================== mq_message（新版本，id为字符串uuid） =====================
CREATE TABLE mq_message (
    id varchar(64) NOT NULL,
    message_type varchar(32) NOT NULL,
    business_key1 varchar(64) DEFAULT NULL,
    business_key2 varchar(255) DEFAULT NULL,
    business_key3 varchar(512) DEFAULT NULL,
    mq_host varchar(32) NOT NULL,
    mq_port int NOT NULL,
    mq_virtualhost varchar(32) NOT NULL,
    mq_queue varchar(32) NOT NULL,
    inform_num int NOT NULL,
    state char(1) NOT NULL,
    returnfailure_date timestamp DEFAULT NULL,
    returnsuccess_date timestamp DEFAULT NULL,
    returnfailure_msg varchar(2048) DEFAULT NULL,
    inform_date timestamp DEFAULT NULL,
    stage_state1 char(1) DEFAULT NULL,
    stage_state2 char(1) DEFAULT NULL,
    stage_state3 char(1) DEFAULT NULL,
    stage_state4 char(1) DEFAULT NULL,
    PRIMARY KEY (id)
);
COMMENT ON TABLE mq_message IS 'mq消息表';
COMMENT ON COLUMN mq_shturl.cc/ IS '消息id';
COMMENT ON COLUMN mq_message.message_type IS '消息类型代码';
COMMENT ON COLUMN mq_message.business_key1 IS '关联业务信息';
COMMENT ON COLUMN mq_message.business_key2 IS '关联业务信息';
COMMENT ON COLUMN mq_message.business_key3 IS '关联业务信息';
COMMENT ON COLUMN mq_message.mq_host IS '消息队列主机';
COMMENT ON COLUMN mq_message.mq_port IS '消息队列端口';
COMMENT ON COLUMN mq_message.mq_virtualhost IS '消息队列虚拟主机';
COMMENT ON COLUMN mq_message.mq_queue IS '队列名称';
COMMENT ON COLUMN mq_message.inform_num IS '通知次数';
COMMENT ON COLUMN mq_message.state IS '处理状态，0:初始，1:成功';
COMMENT ON COLUMN mq_message.returnfailure_date IS '回复失败时间';
COMMENT ON COLUMN mq_message.returnsuccess_date IS '回复成功时间';
COMMENT ON COLUMN mq_message.returnfailure_msg IS '回复失败内容';
COMMENT ON COLUMN mq_message.inform_date IS '最近通知时间';
COMMENT ON COLUMN mq_message.stage_state1 IS '阶段1处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message.stage_state2 IS '阶段2处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message.stage_state3 IS '阶段3处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message.stage_state4 IS '阶段4处理状态, 0:初始，1:成功';

-- 测试原始样例数据
INSERT INTO mq_message(id,message_type,business_key1,business_key2,business_key3,mq_host,mq_port,mq_virtualhost,mq_queue,inform_num,state,returnfailure_date,returnsuccess_date,returnfailure_msg,inform_date,stage_state1,stage_state2,stage_state3,stage_state4)
VALUES
('f29a3149-7429-40be-8a4e-9909f32003b0','xc.mq.msgsync.coursepub','111',NULL,NULL,'127.0.0.1',5607,'/','xc.course.publish.queue',0,'0',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL);


-- ===================== mq_message_history =====================
CREATE TABLE mq_message_history (
    id varchar(64) NOT NULL,
    message_type varchar(32) NOT NULL,
    business_key1 varchar(64) DEFAULT NULL,
    business_key2 varchar(255) DEFAULT NULL,
    business_key3 varchar(512) DEFAULT NULL,
    mq_host varchar(32) NOT NULL,
    mq_port int NOT NULL,
    mq_virtualhost varchar(32) NOT NULL,
    mq_queue varchar(32) NOT NULL,
    inform_num int DEFAULT NULL,
    state int DEFAULT NULL,
    returnfailure_date timestamp DEFAULT NULL,
    returnsuccess_date timestamp DEFAULT NULL,
    returnfailure_msg varchar(255) DEFAULT NULL,
    inform_date timestamp DEFAULT NULL,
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
COMMENT ON COLUMN mq_message_history.mq_host IS '消息队列主机';
COMMENT ON COLUMN mq_message_history.mq_port IS '消息队列端口';
COMMENT ON COLUMN mq_message_history.mq_virtualhost IS '消息队列虚拟主机';
COMMENT ON COLUMN mq_message_history.mq_queue IS '队列名称';
COMMENT ON COLUMN mq_message_history.inform_num IS '通知次数';
COMMENT ON COLUMN mq_message_history.state IS '处理状态，0:初始，1:成功，2:失败';
COMMENT ON COLUMN mq_message_history.returnfailure_date IS '回复失败时间';
COMMENT ON COLUMN mq_message_history.returnsuccess_date IS '回复成功时间';
COMMENT ON COLUMN mq_message_history.returnfailure_msg IS '回复失败内容';
COMMENT ON COLUMN mq_message_history.inform_date IS '最近通知时间';
COMMENT ON COLUMN mq_message_history.stage_state1 IS '阶段1处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message_history.stage_state2 IS '阶段2处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message_history.stage_state3 IS '阶段3处理状态, 0:初始，1:成功';
COMMENT ON COLUMN mq_message_history.stage_state4 IS '阶段4处理状态, 0:初始，1:成功';

-- 测试数据
INSERT INTO mq_message_history(id,message_type,business_key1,business_key2,business_key3,mq_host,mq_port,mq_virtualhost,mq_queue,inform_num,state,returnfailure_date,returnsuccess_date,returnfailure_msg,inform_date,stage_state1,stage_state2,stage_state3,stage_state4)
VALUES
('h-f29a3149-7429-40be-8a4e-9909f32003b0','xc.mq.msgsync.coursepub','111',NULL,NULL,'127.0.0.1',5607,'/','xc.course.publish.queue',0,1,NULL,CURRENT_TIMESTAMP,NULL,CURRENT_TIMESTAMP,'1','1','0','0');
