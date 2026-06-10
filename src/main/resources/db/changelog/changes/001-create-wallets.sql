--liquibase formatted sql

--changeset mainframe-86:001-create-wallets
CREATE TABLE wallets (
    id UUID NOT NULL PRIMARY KEY,
    balance NUMERIC(19, 2) NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0
);

ALTER TABLE wallets
    ADD CONSTRAINT chk_wallets_balance_non_negative
    CHECK (balance >= 0);
