CREATE TABLE users (
    user_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE wallets (
    wallet_id INT PRIMARY KEY,
    user_id INT NOT NULL,
    balance INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE transfers (
    txn_id VARCHAR(50) PRIMARY KEY,
    idempotency_key VARCHAR(50) NOT NULL UNIQUE,
    from_wallet_id INT NOT NULL,
    to_wallet_id INT NOT NULL,
    amount INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (from_wallet_id) REFERENCES wallets(wallet_id),
    FOREIGN KEY (to_wallet_id) REFERENCES wallets(wallet_id)
);

CREATE INDEX idx_idempotency_key ON transfers(idempotency_key);
CREATE INDEX idx_from_wallet ON transfers(from_wallet_id);
