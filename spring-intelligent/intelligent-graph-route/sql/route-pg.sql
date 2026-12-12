-- 0. 建库（按需执行）
CREATE DATABASE use_graph_route WITH ENCODING 'UTF8' TEMPLATE template0;

-- 1. 会话表
CREATE TABLE IF NOT EXISTS chat_session
(
    id          BIGINT       NOT NULL,
    session_id  VARCHAR(64)  NOT NULL,
    user_id     BIGINT,
    title       VARCHAR(255),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    CONSTRAINT pk_chat_session PRIMARY KEY (id)
);

COMMENT ON TABLE chat_session IS '会话表';
COMMENT ON COLUMN chat_session.id IS '主键，雪花ID';
COMMENT ON COLUMN chat_session.session_id IS '会话业务ID';
COMMENT ON COLUMN chat_session.user_id IS '用户ID';
COMMENT ON COLUMN chat_session.title IS '会话标题';
COMMENT ON COLUMN chat_session.create_time IS '创建时间';
COMMENT ON COLUMN chat_session.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_chat_session_session_id ON chat_session (session_id);
CREATE INDEX IF NOT EXISTS idx_chat_session_update_time ON chat_session (update_time DESC);

-- 2. 对话记录表
CREATE TABLE IF NOT EXISTS chat_record
(
    id          BIGINT       NOT NULL,
    session_id  VARCHAR(64)  NOT NULL,
    data        TEXT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    CONSTRAINT pk_chat_record PRIMARY KEY (id)
);

COMMENT ON TABLE chat_record IS '对话记录表';
COMMENT ON COLUMN chat_record.id IS '主键，雪花ID';
COMMENT ON COLUMN chat_record.session_id IS '会话业务ID';
COMMENT ON COLUMN chat_record.data IS '消息内容（JSON）';
COMMENT ON COLUMN chat_record.create_time IS '创建时间';
COMMENT ON COLUMN chat_record.update_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_chat_record_session_time ON chat_record (session_id, create_time);

-- 3. 课程表
CREATE TABLE IF NOT EXISTS course
(
    id             BIGINT            NOT NULL,
    name           VARCHAR(255),
    price          DOUBLE PRECISION,
    valid_duration INTEGER,
    use_people     VARCHAR(255),
    detail         TEXT,
    CONSTRAINT pk_course PRIMARY KEY (id)
);

COMMENT ON TABLE course IS '课程表';
COMMENT ON COLUMN course.id IS '主键，雪花ID';
COMMENT ON COLUMN course.name IS '课程名称';
COMMENT ON COLUMN course.price IS '价格';
COMMENT ON COLUMN course.valid_duration IS '有效时长';
COMMENT ON COLUMN course.use_people IS '适用人群';
COMMENT ON COLUMN course.detail IS '课程详情';
