package bankApplication.domain;

import java.math.BigDecimal;

public class Card {
    private Integer id;
    private String cardNumber;
    private Integer userId;
    private Integer bankId;
    private BigDecimal balance;


    public Card() {
    }

    public Card(Integer id, String cardNumber, Integer userId, Integer bank_id, BigDecimal balance) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.userId = userId;
        this.bankId = bank_id;
        this.balance = balance;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getBankId() {
        return bankId;
    }

    public void setBankId(Integer bankId) {
        this.bankId = bankId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
