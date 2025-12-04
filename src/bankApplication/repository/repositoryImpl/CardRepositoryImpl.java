package bankApplication.repository.repositoryImpl;

import bankApplication.domain.Card;
import bankApplication.repository.CardRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CardRepositoryImpl implements CardRepository {
    private final Connection con;

    public CardRepositoryImpl(Connection con) {
        this.con = con;
    }

    private Card mapRow(ResultSet rs) throws SQLException {
        Card card = new Card();
        card.setId(rs.getInt("id"));
        card.setCardNumber(rs.getString("card_number"));
        card.setUserId(rs.getInt("user_id"));
        card.setBankId(rs.getInt("bank_id"));
        card.setBalance(rs.getBigDecimal("balance"));
        return card;
    }

    @Override
    public void save(Card card) throws SQLException {
        String sql = "INSERT INTO cards (card_number, user_id, bank_id, balance) VALUES (?, ?, ?, ?)";

        PreparedStatement pr = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pr.setString(1, card.getCardNumber());
        pr.setInt(2, card.getUserId());
        pr.setInt(3, card.getBankId());
        pr.setBigDecimal(4, card.getBalance());

        pr.executeUpdate();

        ResultSet keys = pr.getGeneratedKeys();
        if (keys.next()) {
            card.setId(keys.getInt(1));
        }
    }

    @Override
    public void deleteByCardNumber(String cardNumber) throws SQLException {
        String sql = "DELETE FROM cards WHERE card_number = ?";
        PreparedStatement pr = con.prepareStatement(sql);
        pr.setString(1, cardNumber);
        pr.executeUpdate();
    }

    @Override
    public Card findByCardNumber(String cardNumber) throws SQLException {
        String sql = "SELECT * FROM cards WHERE card_number=?";
        PreparedStatement pr = con.prepareStatement(sql);
        pr.setString(1, cardNumber);
        ResultSet rs = pr.executeQuery();

        if (rs.next()) {
            return mapRow(rs);
        }
        return null;
    }

    @Override
    public List<Card> findByBankId(Integer bankId) throws SQLException {
        List<Card> result = new ArrayList<>();

        String sql = "SELECT * FROM cards WHERE bank_id=?";
        PreparedStatement pr = con.prepareStatement(sql);
        pr.setInt(1, bankId);
        ResultSet rs = pr.executeQuery();

        while (rs.next()) {
            result.add(mapRow(rs));
        }
        return result;
    }

    @Override
    public List<Card> findByUserId(Integer userId) throws SQLException {
        List<Card> result = new ArrayList<>();

        String sql = "SELECT * FROM cards WHERE user_id=?";
        PreparedStatement pr = con.prepareStatement(sql);
        pr.setInt(1, userId);
        ResultSet rs = pr.executeQuery();

        while (rs.next()) {
            result.add(mapRow(rs));
        }
        return result;
    }

    @Override
    public List<Card> findAll() throws SQLException {
        List<Card> result = new ArrayList<>();

        String sql = "SELECT * FROM cards";
        PreparedStatement pr = con.prepareStatement(sql);
        ResultSet rs = pr.executeQuery();

        while (rs.next()) {
            result.add(mapRow(rs));
        }
        return result;
    }

    @Override
    public void updateBalance(Integer cardId,BigDecimal newBalance) throws SQLException {
        String sql="update cards set balance=? where id=?";
        PreparedStatement pr = con.prepareStatement(sql);
        pr.setBigDecimal(1,newBalance);
        pr.setInt(2,cardId);
        pr.executeUpdate();


    }


}
