package bankApplication.repository.repositoryImpl;

import bankApplication.domain.Bank;
import bankApplication.repository.BankRepository;

import java.sql.*;

public class BankRepositoryImpl implements BankRepository {
    private final Connection con;

    public BankRepositoryImpl(Connection con) {
        this.con = con;
    }

    @Override
    public void save(Bank bank) throws SQLException {
        String sql = "insert into banks (name) values (?) ";
        PreparedStatement pr= con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pr.setString(1, bank.getName());
        pr.executeUpdate();
        ResultSet keys= pr.getGeneratedKeys();
        if (keys.next()){
            bank.setId(keys.getInt(1));
        }

    }
}
