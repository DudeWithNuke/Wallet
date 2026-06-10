--liquibase formatted sql

--changeset mainframe-86:002-insert-default-wallet
INSERT INTO wallets (id, balance, version)
VALUES (
    '11111111-1111-1111-1111-111111111111',
    1000.00,
    0
);
