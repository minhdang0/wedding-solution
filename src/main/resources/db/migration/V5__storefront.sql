ALTER TABLE users ADD token_version bigint NOT NULL DEFAULT 0 CHECK (token_version >= 0);
ALTER TABLE templates
    ADD tagline text,
    ADD tags text[] NOT NULL DEFAULT '{}',
    ADD colors text[] NOT NULL DEFAULT '{}',
    ADD features text[] NOT NULL DEFAULT '{}',
    ADD badge text,
    ADD view_count bigint NOT NULL DEFAULT 0 CHECK (view_count >= 0);
CREATE INDEX ix_template_tags ON templates USING gin(tags) WHERE NOT deleted_flag;

-- NULL duration = trọn đời. Giữ giá gói độc lập với giá mẫu.
ALTER TABLE plans ALTER COLUMN duration_days DROP NOT NULL;
ALTER TABLE plans ADD card_limit smallint NOT NULL DEFAULT 1 CHECK (card_limit IN (1,2));

CREATE TABLE template_favorites (
    user_id bigint REFERENCES users,
    template_id bigint REFERENCES templates,
    created_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY(user_id, template_id)
);

CREATE TABLE contact_messages (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    phone varchar(30) NOT NULL CHECK (phone ~ '^(0|[+]84)[0-9]{9,10}$'),
    message text NOT NULL CHECK (length(btrim(message)) >= 5),
    status text NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW','PROCESSING','DONE','SPAM')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_flag boolean NOT NULL DEFAULT false,
    update_count integer NOT NULL DEFAULT 0
);
CREATE INDEX ix_contacts_queue ON contact_messages(status,created_at DESC) WHERE NOT deleted_flag;

-- Khách chưa có user/card vẫn gửi được yêu cầu.
CREATE TABLE order_requests (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code varchar(40) NOT NULL UNIQUE DEFAULT gen_random_uuid()::text,
    template_id bigint NOT NULL REFERENCES templates,
    plan_id bigint NOT NULL REFERENCES plans,
    groom_name varchar(40) NOT NULL CHECK (btrim(groom_name) <> ''),
    bride_name varchar(40) NOT NULL CHECK (btrim(bride_name) <> ''),
    wedding_date date NOT NULL,
    ceremony_time time NOT NULL,
    feast_time time NOT NULL,
    venue text NOT NULL CHECK (btrim(venue) <> ''),
    contact_name varchar(150) NOT NULL CHECK (btrim(contact_name) <> ''),
    phone varchar(30) NOT NULL CHECK (phone ~ '^(0|[+]84)[0-9]{9,10}$'),
    email varchar(255),
    note text,
    status text NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW','PROCESSING','CONVERTED','CANCELLED')),
    order_id bigint UNIQUE REFERENCES orders,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_flag boolean NOT NULL DEFAULT false,
    update_count integer NOT NULL DEFAULT 0,
    CHECK ((status='CONVERTED') = (order_id IS NOT NULL))
);
CREATE INDEX ix_requests_queue ON order_requests(status,created_at DESC) WHERE NOT deleted_flag;

-- Một đơn thanh toán có thiệp chính và tối đa một thiệp phụ cùng chủ.
ALTER TABLE orders ADD UNIQUE(id,user_id);
CREATE TABLE order_cards (
    order_id bigint NOT NULL,
    user_id bigint NOT NULL,
    card_id bigint NOT NULL,
    slot smallint NOT NULL CHECK (slot IN (1,2)),
    PRIMARY KEY(order_id,card_id),
    UNIQUE(order_id,slot),
    FOREIGN KEY(order_id,user_id) REFERENCES orders(id,user_id),
    FOREIGN KEY(card_id,user_id) REFERENCES cards(id,owner_id)
);
INSERT INTO order_cards SELECT id,user_id,card_id,1 FROM orders;
CREATE FUNCTION sync_primary_card() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO order_cards VALUES(NEW.id,NEW.user_id,NEW.card_id,1)
    ON CONFLICT(order_id,slot) DO UPDATE SET card_id=excluded.card_id,user_id=excluded.user_id;
    RETURN NEW;
END $$;
CREATE TRIGGER sync_primary_card AFTER INSERT OR UPDATE OF card_id ON orders
FOR EACH ROW EXECUTE FUNCTION sync_primary_card();
CREATE FUNCTION check_order_slot() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM orders o LEFT JOIN plans p ON p.id=o.plan_id
        WHERE o.id=NEW.order_id AND ((NEW.slot=1 AND NEW.card_id=o.card_id)
            OR (NEW.slot=2 AND p.card_limit=2 AND NEW.card_id<>o.card_id))) THEN
        RAISE EXCEPTION 'Invalid card slot for order %', NEW.order_id;
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER check_order_slot BEFORE INSERT OR UPDATE ON order_cards
FOR EACH ROW EXECUTE FUNCTION check_order_slot();
ALTER TABLE deployments DROP CONSTRAINT fk_deployment_order_card,
    ADD FOREIGN KEY(order_id,card_id) REFERENCES order_cards(order_id,card_id);
DROP INDEX uq_deployment_order;
CREATE UNIQUE INDEX uq_deployment_order_card ON deployments(order_id,card_id)
    WHERE order_id IS NOT NULL AND NOT deleted_flag;

CREATE TABLE card_guests (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    card_id bigint NOT NULL REFERENCES cards,
    public_id uuid NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    guest_name varchar(150) NOT NULL CHECK (btrim(guest_name)<>''),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_flag boolean NOT NULL DEFAULT false,
    update_count integer NOT NULL DEFAULT 0,
    UNIQUE(card_id,id)
);
ALTER TABLE rsvps ADD guest_id bigint, ADD FOREIGN KEY(card_id,guest_id) REFERENCES card_guests(card_id,id);
