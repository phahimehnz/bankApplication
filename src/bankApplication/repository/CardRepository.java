package bankApplication.repository;
import bankApplication.domain.Card;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;


public interface CardRepository {
    void save(Card card) throws SQLException;
    void deleteByCardNumber(String cardNumber) throws SQLException;
    Card findByCardNumber(String CardNumber) throws SQLException;
    List<Card> findByBankId(Integer bankId) throws SQLException;
    List<Card> findByUserId(Integer userId) throws SQLException;
    List<Card> findAll() throws SQLException;
    void updateBalance (Integer cardId,BigDecimal newBalance) throws SQLException;


}
