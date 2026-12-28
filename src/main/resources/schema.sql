CREATE TABLE wallets(id UUID PRIMARY KEY, balance BIGINT NOT NULL CHECK(balance >= 0));
CREATE TABLE debits(wallet UUID REFERENCES wallets(id), request_id UUID, amount BIGINT NOT NULL CHECK(amount>0), PRIMARY KEY(wallet,request_id));
