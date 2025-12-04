package bankApplication.repository.repositoryImpl;

import bankApplication.domain.Transaction;
import bankApplication.repository.TransactionRepository;

import java.sql.*;

public class TransactionRepositoryImpl implements TransactionRepository {
    private final Connection con;

    public TransactionRepositoryImpl(Connection con) {
        this.con = con;
    }

    @Override
    public void save(Transaction record) throws SQLException {

        String sql = "INSERT INTO transactions (tr_type, from_card_id, to_card_id, " +
                "to_card_number, amount, fee, status, reason) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement pr = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        pr.setString(1, record.getType().name());
        pr.setObject(2, record.getFromCardId());
        pr.setObject(3, record.getToCardId());
        pr.setString(4, record.getToCardNumber());
        pr.setBigDecimal(5, record.getAmount());
        pr.setBigDecimal(6, record.getFee());
        pr.setString(7, record.getStatus().name());
        pr.setString(8, record.getReason());

        pr.executeUpdate();

        ResultSet keys = pr.getGeneratedKeys();
        if (keys.next()) {
            record.setId(keys.getInt(1));
        }
    }

}
