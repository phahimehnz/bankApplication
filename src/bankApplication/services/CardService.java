package bankApplication.services;

import bankApplication.domain.Card;
import bankApplication.repository.CardRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class CardService {
    public final CardRepository cardRepo;

    public CardService(CardRepository cardRepo) {
        this.cardRepo = cardRepo;
    }

    public void addCard(Card card) throws SQLException {
        cardRepo.save(card);
    }
    public void deleteCard(String cardNumber) throws SQLException {
        cardRepo.deleteByCardNumber(cardNumber);
    }
    public Card findByNumber(String cardNumber) throws SQLException {
        return cardRepo.findByCardNumber(cardNumber);
    }
    public List<Card> listByBankId(Integer bankId) throws SQLException {
        return cardRepo.findByBankId(bankId);
    }
    public List<Card> listByUserId(Integer userId) throws SQLException {
        return cardRepo.findByUserId(userId);
    }
    public List<Card> listAllCards() throws SQLException {
        return cardRepo.findAll();
    }
    public void updateBalance(Integer cardId, BigDecimal newBalance) throws SQLException {
        cardRepo.updateBalance(cardId,newBalance);
    }


}
