
CREATE TABLE t_user (
                        error_message_id bigserial PRIMARY KEY,
                        username text NOT NULL,
                        ip_addr inet,
                        status order_status NOT NULL DEFAULT 'PENDING',
                        tags text[] DEFAULT ARRAY[]::text[],
                        ext_info jsonb DEFAULT '{}'::jsonb,
                        create_at timestamptz NOT NULL DEFAULT now(),
                        update_at timestamptz NOT NULL DEFAULT now()
);