package bankApplication.repository;

import bankApplication.domain.Bank;

import java.sql.SQLException;


public interface BankRepository {
     void save(Bank bank) throws SQLException;
}
