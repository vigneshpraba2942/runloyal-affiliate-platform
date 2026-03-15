-- Multi-tenant affiliate management platform schema (shared DB; tenant_id column isolation)

CREATE TABLE IF NOT EXISTS tenants (
  id            BIGSERIAL PRIMARY KEY,
  name          VARCHAR(200) NOT NULL,
  domain        VARCHAR(100) NOT NULL UNIQUE,
  status        VARCHAR(30)  NOT NULL,
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS affiliates (
  id            BIGSERIAL PRIMARY KEY,
  tenant_id     BIGINT       NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  name          VARCHAR(200) NOT NULL,
  email         VARCHAR(320) NOT NULL,
  status        VARCHAR(30)  NOT NULL,
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  CONSTRAINT uq_affiliates_tenant_email UNIQUE (tenant_id, email)
);
CREATE INDEX IF NOT EXISTS idx_affiliates_tenant_id ON affiliates(tenant_id);

CREATE TABLE IF NOT EXISTS items (
  id            BIGSERIAL PRIMARY KEY,
  tenant_id     BIGINT        NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  name          VARCHAR(200)  NOT NULL,
  type          VARCHAR(30)   NOT NULL,
  category      VARCHAR(100)  NOT NULL,
  price         NUMERIC(12,2) NOT NULL,
  created_at    TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_items_tenant_id ON items(tenant_id);

CREATE TABLE IF NOT EXISTS campaigns (
  id            BIGSERIAL PRIMARY KEY,
  tenant_id     BIGINT       NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  name          VARCHAR(200) NOT NULL,
  description   TEXT         NOT NULL,
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_campaigns_tenant_id ON campaigns(tenant_id);

CREATE TABLE IF NOT EXISTS affiliate_links (
  id            BIGSERIAL PRIMARY KEY,
  tenant_id     BIGINT      NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  affiliate_id  BIGINT      NOT NULL REFERENCES affiliates(id) ON DELETE CASCADE,
  item_id       BIGINT      NOT NULL REFERENCES items(id) ON DELETE CASCADE,
  campaign_id   BIGINT          NULL REFERENCES campaigns(id) ON DELETE SET NULL,
  utm_source    VARCHAR(120) NOT NULL,
  utm_campaign  VARCHAR(120) NOT NULL,
  target_path   VARCHAR(500) NOT NULL,
  full_url      VARCHAR(1200) NOT NULL,
  short_code    VARCHAR(40) NULL,
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
  CONSTRAINT uq_affiliate_links_short_code UNIQUE (short_code)
);
CREATE INDEX IF NOT EXISTS idx_affiliate_links_tenant_created_at ON affiliate_links(tenant_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_affiliate_links_tenant_utm ON affiliate_links(tenant_id, utm_source, utm_campaign);

CREATE TABLE IF NOT EXISTS click_events (
  id            BIGSERIAL PRIMARY KEY,
  tenant_id     BIGINT      NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  affiliate_id  BIGINT          NULL REFERENCES affiliates(id) ON DELETE SET NULL,
  item_id       BIGINT          NULL REFERENCES items(id) ON DELETE SET NULL,
  campaign_id   BIGINT          NULL REFERENCES campaigns(id) ON DELETE SET NULL,
  occurred_at   TIMESTAMPTZ NOT NULL,
  ip_address    VARCHAR(64)  NOT NULL,
  user_agent    VARCHAR(512) NOT NULL,
  utm_source    VARCHAR(120) NOT NULL,
  utm_campaign  VARCHAR(120) NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_click_events_tenant_occurred_at ON click_events(tenant_id, occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_click_events_tenant_affiliate_occurred_at ON click_events(tenant_id, affiliate_id, occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_click_events_tenant_campaign_occurred_at ON click_events(tenant_id, campaign_id, occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_click_events_tenant_item_occurred_at ON click_events(tenant_id, item_id, occurred_at DESC);

CREATE TABLE IF NOT EXISTS orders (
  id            BIGSERIAL PRIMARY KEY,
  tenant_id     BIGINT        NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  affiliate_id  BIGINT            NULL REFERENCES affiliates(id) ON DELETE SET NULL,
  item_id       BIGINT        NOT NULL REFERENCES items(id) ON DELETE CASCADE,
  campaign_id   BIGINT            NULL REFERENCES campaigns(id) ON DELETE SET NULL,
  order_value   NUMERIC(12,2) NOT NULL,
  utm_source    VARCHAR(120)  NOT NULL,
  utm_campaign  VARCHAR(120)  NOT NULL,
  occurred_at   TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_orders_tenant_occurred_at ON orders(tenant_id, occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_orders_tenant_affiliate_occurred_at ON orders(tenant_id, affiliate_id, occurred_at DESC);

CREATE TABLE IF NOT EXISTS commissions (
  id            BIGSERIAL PRIMARY KEY,
  tenant_id     BIGINT        NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
  order_id      BIGINT        NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
  affiliate_id  BIGINT            NULL REFERENCES affiliates(id) ON DELETE SET NULL,
  item_id       BIGINT        NOT NULL REFERENCES items(id) ON DELETE CASCADE,
  commission    NUMERIC(12,2) NOT NULL,
  occurred_at   TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS idx_commissions_tenant_occurred_at ON commissions(tenant_id, occurred_at DESC);

