SET TIME ZONE 'Asia/Shanghai';
drop table if exists "t_error_message";
CREATE TABLE "t_error_message" (
    message_id bigserial PRIMARY KEY,
    data text NOT NULL ,
    queue_name varchar(50) NOT NULL,
    redeliver_count integer NOT NULL DEFAULT 1,
    last_redeliver_time timestamptz NOT NULL DEFAULT now(),
    create_time timestamptz NOT NULL DEFAULT now()
);

create index "idx_queue" on "t_error_message" (queue_name);

drop table if exists "t_error_handle_rule";
CREATE TABLE "t_error_handle_rule" (
    queue_name varchar(50) PRIMARY KEY,
    delay_level integer NOT NULL DEFAULT 2,
    max_redeliver_count integer NOT NULL default 2,
    throw_count integer NOT NULL default 0,
    redeliver_count integer NOT NULL default 0,
    last_update_time timestamptz NOT NULL DEFAULT now(),
    create_time timestamptz NOT NULL DEFAULT now()
);
create index "idx_redeliver" on "t_error_handle_rule" ("redeliver_count");
create index "idx_throw" on "t_error_handle_rule" ("throw_count");
