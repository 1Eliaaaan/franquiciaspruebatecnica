-- =============================================
-- Franchise Management API - Database Schema
-- =============================================

CREATE TABLE IF NOT EXISTS franchise (
    id    BIGSERIAL    PRIMARY KEY,
    name  VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS branch (
    id            BIGSERIAL    PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    franchise_id  BIGINT       NOT NULL,
    CONSTRAINT fk_branch_franchise
        FOREIGN KEY (franchise_id) REFERENCES franchise (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS product (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    stock      INTEGER      NOT NULL DEFAULT 0,
    branch_id  BIGINT       NOT NULL,
    CONSTRAINT fk_product_branch
        FOREIGN KEY (branch_id) REFERENCES branch (id) ON DELETE CASCADE
);

-- Indexes for frequent lookups
CREATE INDEX IF NOT EXISTS idx_branch_franchise_id ON branch (franchise_id);
CREATE INDEX IF NOT EXISTS idx_product_branch_id ON product (branch_id);
