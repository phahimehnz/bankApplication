package bankApplication.services;

import bankApplication.domain.Card;
import bankApplication.domain.Transaction;
import bankApplication.domain.TransactionStatus;
import bankApplication.domain.TransactionType;
import bankApplication.repository.CardRepository;
import bankApplication.repository.TransactionRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class TransactionService {
    private final TransactionRepository trRepo;
    private final CardRepository cardRepo;
    private final Connection con;

    public TransactionService(TransactionRepository trRepo, CardRepository cardRepo, Connection con) {
        this.trRepo = trRepo;
        this.cardRepo = cardRepo;
        this.con = con;
    }


    //transfer NORMAL
    public void transferNormal(String fromNumber, String toNumber, BigDecimal amount) throws SQLException {

        con.setAutoCommit(false);
        try {

            Card from = cardRepo.findByCardNumber(fromNumber);
            Card to = cardRepo.findByCardNumber(toNumber);

            if (from == null || to == null) {
                saveFailed(TransactionType.CARD_TO_CARD, fromNumber, toNumber, amount, "Card not found");
                throw new IllegalArgumentException("No card found");
            }

            if (amount.compareTo(BigDecimal.valueOf(15_000_000)) > 0) {
                saveFailed(TransactionType.CARD_TO_CARD, fromNumber, toNumber, amount, "Amount exceeded limit");
                throw new IllegalArgumentException("card to cart limit is 15,000,000");
            }

            BigDecimal fee = CalNormalFee(from, to, amount);
            BigDecimal total = amount.add(fee);

            if (from.getBalance().compareTo(total) < 0) {
                saveFailed(TransactionType.CARD_TO_CARD, fromNumber, toNumber, amount, "Insufficient balance");
                throw new IllegalArgumentException("Not enough money in your account");
            }


            from.setBalance(from.getBalance().subtract(total));
            to.setBalance(to.getBalance().add(amount));

            cardRepo.updateBalance(from.getId(), from.getBalance());
            cardRepo.updateBalance(to.getId(), to.getBalance());

            saveSuccess(TransactionType.CARD_TO_CARD, from.getId(), to.getId(), toNumber, amount, fee);

            con.commit();


        } catch (Exception e) {

            con.rollback();
            throw e;

        } finally {
            con.setAutoCommit(true);
        }


    }

    private BigDecimal CalNormalFee(Card from, Card to, BigDecimal amount) {
        if (Objects.equals(from.getBankId(), to.getBankId())) {
            return BigDecimal.ZERO;
        }

        BigDecimal fee = BigDecimal.valueOf(720);

        if (amount.compareTo(BigDecimal.valueOf(10_000_000)) > 0) {
            BigDecimal extra = amount.subtract(BigDecimal.valueOf(10_000_000));

            int millions = extra.divide(BigDecimal.valueOf(1_000_000)).intValue();
            int extraFee = millions * 100;

            if (extraFee > 1000)
                extraFee = 1000;

            fee = fee.add(BigDecimal.valueOf(extraFee));

        }
        return fee;

    }


    //transfer single PAYA
    public void transferPaya(String fromNumber, String toNumber, BigDecimal amount) throws SQLException {

        con.setAutoCommit(false);
        try {

            Card from = cardRepo.findByCardNumber(fromNumber);
            Card to = cardRepo.findByCardNumber(toNumber);

            if (from == null || to == null) {
                saveFailed(TransactionType.PAYA_SINGLE, fromNumber, toNumber, amount, "Card not found");
                throw new IllegalArgumentException("no card found");
            }

            if (amount.compareTo(BigDecimal.valueOf(50_000_000)) > 0) {
                saveFailed(TransactionType.PAYA_SINGLE, fromNumber, toNumber, amount, "Amount exceeded limit");
                throw new IllegalArgumentException("Paya transfer limit is 50,000,000");
            }

            BigDecimal fee = amount.multiply(BigDecimal.valueOf(0.001));
            BigDecimal total = amount.add(fee);

            if (from.getBalance().compareTo(total) < 0) {
                saveFailed(TransactionType.PAYA_SINGLE, fromNumber, toNumber, amount, "Insufficient balance");
                throw new IllegalArgumentException("Not enough money in your account");
            }

            from.setBalance(from.getBalance().subtract(total));
            to.setBalance(to.getBalance().add(amount));

            cardRepo.updateBalance(from.getId(), from.getBalance());
            cardRepo.updateBalance(to.getId(), to.getBalance());
            saveSuccess(TransactionType.PAYA_SINGLE, from.getId(), to.getId(), toNumber, amount, fee);
            con.commit();


        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            {
                con.setAutoCommit(true);
            }
        }

    }


    //transfer paya batch
    public void transferPayaBatch(String fromNumber, List<TransactionReq> toBatchNums) throws SQLException {

        con.setAutoCommit(false);

        try {
            Card from = cardRepo.findByCardNumber(fromNumber);
            if (from == null) {
                saveFailed(TransactionType.PAYA_BATCH, fromNumber, null, BigDecimal.ZERO, "source card not found");
                throw new IllegalArgumentException("Source card not found");
            }
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (TransactionReq t : toBatchNums) {
                if (t.amount.compareTo(BigDecimal.valueOf(50_000_000)) > 0) {
                    saveFailed(TransactionType.PAYA_BATCH, fromNumber, t.toCardNum, t.amount, "Amount exceeded limit");
                    throw new IllegalArgumentException("one transaction exceeded 50,000,000");
                }
                totalAmount = totalAmount.add(t.amount);
            }

            BigDecimal fee = calBachFee(toBatchNums.size());
            BigDecimal total = totalAmount.add(fee);

            if (from.getBalance().compareTo(total) < 0) {
                saveFailed(TransactionType.PAYA_BATCH, fromNumber, null, totalAmount, "Insufficient balance");
                throw new IllegalArgumentException("insufficient balance");
            }

            from.setBalance(from.getBalance().subtract(total));
            cardRepo.updateBalance(from.getId(), from.getBalance());

            for (TransactionReq t : toBatchNums) {
                Card to = cardRepo.findByCardNumber(t.toCardNum);

                if (to == null) {
                    saveFailed(TransactionType.PAYA_BATCH, fromNumber, t.toCardNum, totalAmount, "One destination card not found");
                    throw new IllegalArgumentException("One destination card not found");
                }
                to.setBalance(to.getBalance().add(t.amount));
                cardRepo.updateBalance(to.getId(), to.getBalance());

                saveSuccess(TransactionType.PAYA_BATCH, from.getId(), to.getId(),to.getCardNumber(), t.amount, BigDecimal.ZERO);

            }
            con.commit();
        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }

    }

    public BigDecimal calBachFee(int count) {
        if (count <= 10) {
            return BigDecimal.valueOf(12_000);
        } else {
            int extra = (count - 10) * 1200;
            return BigDecimal.valueOf(12_000 + extra);
        }

    }


    //transfer SATNA
    public void transferSatna(String fromCardNumber, String toCardNumber, BigDecimal amount) throws SQLException {

        con.setAutoCommit(false);

        try {

            Card from = cardRepo.findByCardNumber(fromCardNumber);
            Card to = cardRepo.findByCardNumber(toCardNumber);

            if (from == null || to == null) {
                saveFailed(TransactionType.SATNA, fromCardNumber, toCardNumber, amount, "Card not found");
                throw new IllegalArgumentException("No card found");
            }

            if (amount.compareTo(BigDecimal.valueOf(200_000_000)) > 0) {
                saveFailed(TransactionType.SATNA, fromCardNumber, toCardNumber, amount, "Amount exceeded limit");
                throw new IllegalArgumentException("satna transfer limit is 200,000,000");
            }

            if (amount.compareTo(BigDecimal.valueOf(50_000_000)) <= 0) {
                saveFailed(TransactionType.SATNA, fromCardNumber, toCardNumber, amount, "Amount did not meat the permissible limit");
                throw new IllegalArgumentException("satna transfer limit at least 50,000,000");
            }

            BigDecimal fee = amount.multiply(BigDecimal.valueOf(0.002));
            BigDecimal total = amount.add(fee);

            if (from.getBalance().compareTo(total) < 0) {
                saveFailed(TransactionType.SATNA, fromCardNumber, toCardNumber, amount, "Insufficient balance");
                throw new IllegalArgumentException("Insufficient balance");
            }

            from.setBalance(from.getBalance().subtract(total));
            to.setBalance(to.getBalance().add(amount));

            cardRepo.updateBalance(from.getId(), from.getBalance());
            cardRepo.updateBalance(to.getId(), to.getBalance());

            saveSuccess(TransactionType.SATNA, from.getId(), to.getId(), toCardNumber, amount, fee);
            con.commit();

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }


    }

    public static class TransactionReq {

        private String toCardNum;
        private BigDecimal amount;

        public TransactionReq(String toCardNum, BigDecimal amount) {
            this.toCardNum = toCardNum;
            this.amount = amount;
        }

    }

    private void saveFailed(TransactionType type, String fromCardNumber, String toCardNumber, BigDecimal amount, String reason) throws SQLException {

        Card from = fromCardNumber != null ? cardRepo.findByCardNumber(fromCardNumber) : null;
        Card to   = toCardNumber   != null ? cardRepo.findByCardNumber(toCardNumber)   : null;

        Transaction tr = new Transaction();
        tr.setType(type);
        tr.setFromCardId(from != null ? from.getId() : null);
        tr.setToCardId(to != null ? to.getId() : null);
        tr.setToCardNumber(toCardNumber);
        tr.setAmount(amount);
        tr.setFee(BigDecimal.ZERO);
        tr.setStatus(TransactionStatus.FAILED);
        tr.setReason(reason);

        trRepo.save(tr);
    }


    private void saveSuccess(TransactionType type, Integer fromCardId, Integer toCardId, String toCardNumber, BigDecimal amount, BigDecimal fee) throws SQLException {

        Transaction tr = new Transaction();

        tr.setType(type);
        tr.setFromCardId(fromCardId);
        tr.setToCardId(toCardId);
        tr.setToCardNumber(toCardNumber);
        tr.setAmount(amount);
        tr.setFee(fee);
        tr.setStatus(TransactionStatus.SUCCESSFUL);

        trRepo.save(tr);
    }


}



