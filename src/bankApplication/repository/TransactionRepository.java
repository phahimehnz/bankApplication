package bankApplication.repository;

import bankApplication.domain.Transaction;

import java.sql.SQLException;

public interface TransactionRepository {
    void save(Transaction record) throws SQLException;
}
