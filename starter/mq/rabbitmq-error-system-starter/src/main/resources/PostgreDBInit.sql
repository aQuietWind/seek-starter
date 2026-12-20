SET TIME ZONE 'Asia/Shanghai';

-- 异常消息记录表
drop table if exists "t_error_message";
CREATE TABLE "t_error_message" (
                                   message_id varchar(50) PRIMARY KEY,
                                   data text NOT NULL ,
                                   queue_name varchar(50),
                                   error_count integer NOT NULL DEFAULT 1,
                                   last_redeliver_time timestamptz NOT NULL DEFAULT now(),
                                   create_time timestamptz NOT NULL DEFAULT now(),
                                   is_abandoned boolean NOT NULL DEFAULT false
);

create index "idx_queue" on "t_error_message" (queue_name);


--异常消息处理规则表
drop table if exists "t_error_handle_rule";
CREATE TABLE "t_error_handle_rule" (
                                       queue_name varchar(50) PRIMARY KEY,
                                       delay_level integer NOT NULL DEFAULT 2,
                                       max_redeliver_count integer NOT NULL default 2,
                                       abandon_count integer NOT NULL default 0,
                                       error_count integer NOT NULL default 0,
                                       last_update_time timestamptz NOT NULL DEFAULT now(),
                                       create_time timestamptz NOT NULL DEFAULT now()
);

create index "idx_error" on "t_error_handle_rule" ("error_count");
create index "idx_throw" on "t_error_handle_rule" ("abandon_count");

-- 更新abandoned_count的函数
DROP FUNCTION IF EXISTS "sync_abandon_count_function";
CREATE OR REPLACE FUNCTION sync_abandon_count_function()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.is_abandoned = true and OLD.is_abandoned=false THEN
UPDATE t_error_handle_rule SET abandon_count = abandon_count + 1 WHERE queue_name = NEW.queue_name;
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS "sync_abandon_count" on "t_error_message";
CREATE TRIGGER "sync_abandon_count"
    AFTER  UPDATE of is_abandoned on "t_error_message"
    FOR EACH ROW
    EXECUTE FUNCTION sync_abandon_count_function();


--更新error_count的函数
DROP FUNCTION IF EXISTS "sync_error_count_function";
CREATE OR REPLACE FUNCTION sync_error_count_function()
RETURNS TRIGGER AS $$
BEGIN
UPDATE t_error_handle_rule SET error_count = error_count + 1 WHERE queue_name = NEW.queue_name;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS "sync_error_count" on "t_error_message";
CREATE TRIGGER "sync_error_count"
    AFTER INSERT OR UPDATE of error_count on "t_error_message"
    FOR EACH ROW
    EXECUTE FUNCTION sync_error_count_function();
