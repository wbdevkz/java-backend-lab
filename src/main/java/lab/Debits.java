package lab;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Debits {
    private final JdbcTemplate db;
    public Debits(JdbcTemplate db) { this.db=db; }

    public enum Result { APPLIED, REPLAY, CONFLICT, INSUFFICIENT }

    public UUID open() {
        UUID id=UUID.randomUUID();
        db.update("INSERT INTO wallets VALUES (?,10000)",id);
        return id;
    }

    @Transactional
    public Result charge(UUID wallet, UUID key, long cents) {
        if (cents<=0) throw new IllegalArgumentException("Positive cents required");
        long balance=db.queryForObject("SELECT balance FROM wallets WHERE id=? FOR UPDATE",Long.class,wallet);
        var previous=db.queryForList("SELECT amount FROM debits WHERE wallet=? AND request_id=?",Long.class,wallet,key);
        if (!previous.isEmpty()) return previous.get(0)==cents ? Result.REPLAY : Result.CONFLICT;
        if (balance<cents) return Result.INSUFFICIENT;
        db.update("UPDATE wallets SET balance=balance-? WHERE id=?",cents,wallet);
        db.update("INSERT INTO debits VALUES (?,?,?)",wallet,key,cents);
        return Result.APPLIED;
    }

    public long balance(UUID wallet) {
        return db.queryForObject("SELECT balance FROM wallets WHERE id=?",Long.class,wallet);
    }

    @Transactional
    public void close(UUID wallet) {
        db.update("DELETE FROM debits WHERE wallet=?",wallet);
        db.update("DELETE FROM wallets WHERE id=?",wallet);
    }
}
