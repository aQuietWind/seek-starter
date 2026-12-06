drop table "t_error_message";
SET TIME ZONE 'Asia/Shanghai';
CREATE TABLE "t_error_message" (
                                   message_id bigserial PRIMARY KEY,
                                   origin_message_json text NOT NULL ,
                                   origin_queue varchar(50) NOT NULL,
                                   redeliver_count integer NOT NULL DEFAULT 0,
                                   create_time timestamptz NOT NULL DEFAULT now()
);
create index "idx_destination" on "t_error_message" (origin_queue);

drop table "t_global_handle";
CREATE TABLE "t_global_handle" (
                                   origin_queue bigserial PRIMARY KEY,
                                   max_redeliver_count integer NOT NULL default 2,
                                   delay_level integer NOT NULL DEFAULT 0,
                                   last_update_time timestamptz NOT NULL DEFAULT now(),
                                   create_time timestamptz NOT NULL DEFAULT now()
);
create index "idx_destination" on "t_error_message" (origin_queue);