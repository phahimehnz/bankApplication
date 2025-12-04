package bankApplication.app;

import bankApplication.domain.Card;
import bankApplication.domain.User;
import bankApplication.repository.BankRepository;
import bankApplication.repository.CardRepository;
import bankApplication.repository.repositoryImpl.BankRepositoryImpl;
import bankApplication.repository.repositoryImpl.CardRepositoryImpl;
import bankApplication.repository.repositoryImpl.TransactionRepositoryImpl;
import bankApplication.repository.repositoryImpl.UserRepositoryImpl;
import bankApplication.repository.TransactionRepository;
import bankApplication.repository.UserRepository;
import bankApplication.services.AuthenticationService;
import bankApplication.services.CardService;
import bankApplication.services.TransactionService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {
    static Scanner scanner = new Scanner(System.in);
    private static User loggedInUser = null;
    private final AuthenticationService authService;
    private final CardService cardService;
    private final TransactionService trService;

    public App(Connection con) {
        UserRepository userRepo = new UserRepositoryImpl(con);
        BankRepository bankRepo = new BankRepositoryImpl(con);
        CardRepository cardRepo = new CardRepositoryImpl(con);
        TransactionRepository trRepo = new TransactionRepositoryImpl(con);

        authService = new AuthenticationService(userRepo);
        cardService = new CardService(cardRepo);
        trService = new TransactionService(trRepo, cardRepo, con);

    }

    public void start() throws SQLException {
        while (true) {

            System.out.println("==welcome to my bank program==");
            System.out.println("1.Register");
            System.out.println("2.Login");
            System.out.println("3.Exit");
            System.out.print("Please enter your choice : ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> doRegister();
                case "2" -> {
                    if (doLogin()) {
                        loggedMenu();
                    }
                }
                case "3" -> {
                    System.out.println("goodbye 👋🏻 see you soon");
                    return;
                }
                default -> System.out.println("please enter a VALID choice.");
            }
        }

    }

    //register
    public void doRegister() {
        System.out.print("enter a username:");
        String username = scanner.nextLine();

        System.out.print("enter a password:");
        String password = scanner.nextLine();
        try {
            User user = authService.register(username, password);
            System.out.println("Register successfully " + username);
        } catch (Exception e) {
            System.out.println("❌ failed : " + e.getMessage());
        }

    }

    //login
    public boolean doLogin() throws SQLException {
        System.out.print("enter your username: ");
        String username = scanner.nextLine();
        System.out.print("enter your password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);

        if (user != null) {
            loggedInUser = user;
            System.out.println("😀 welcome " + username);
            return true;
        } else {
            System.out.println("❌ username/password is incorrect.");
            return false;
        }

    }

    //loggedMenu
    public void loggedMenu() {
        boolean isRunning = true;

        while (isRunning) {
            System.out.println("1.Card operations 💳");
            System.out.println("2.financial operations 💰 ");
            System.out.println("3.back 🔙");
            System.out.print("Please enter your choice :");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> cardOp();
                case "2" -> financialOp();
                case "3" -> isRunning = false;
                default -> System.out.println("Please enter a VALID choice.");
            }


        }

    }


    public void cardOp() {

        Boolean isRunning = true;
        while (isRunning) {
            System.out.println("==card operations==");
            System.out.println("1.Register card");
            System.out.println("2.Delete card");
            System.out.println("3.Find by number");
            System.out.println("4.Find by bank id");
            System.out.println("5.Find by user id");
            System.out.println("6..Find all");
            System.out.println("7.back");
            System.out.print("Please enter your choice: ");
            String choice = scanner.nextLine();

            try {
                switch (choice) {

                    case "1" -> {
                        System.out.print("Enter your card number: ");
                        String cardNumber = scanner.nextLine();

                        System.out.print("enter you bank id: ");
                        Integer bankId = Integer.parseInt(scanner.nextLine());

                        System.out.print("Enter your balance: ");
                        BigDecimal balance = new BigDecimal(scanner.nextLine());

                        Card card = new Card();
                        card.setCardNumber(cardNumber);
                        card.setBankId(bankId);
                        card.setUserId(loggedInUser.getId());
                        card.setBalance(balance);

                        cardService.addCard(card);
                    }
                    case "2" -> {
                        System.out.print("Enter a card number you want to delete: ");
                        String cardNumber = scanner.nextLine();
                        Card card = cardService.findByNumber(cardNumber);
                        if (card != null) {
                            cardService.deleteCard(cardNumber);
                        } else {
                            System.out.println("card with this number NOT found ! ❌");
                        }
                    }
                    case "3" -> {
                        System.out.print("Enter your card number: ");
                        String cardNumber = scanner.nextLine();
                        Card card = cardService.findByNumber(cardNumber);
                        if (card != null) {
                            System.out.println("found card : " + card.getCardNumber() + " ,balance: " + card.getBalance());
                        } else {
                            System.out.println("card with this number NOT found ! ❌");
                        }

                    }
                    case "4" -> {
                        System.out.print("Enter your bank id: ");
                        Integer bankId = Integer.parseInt(scanner.nextLine());
                        List<Card> cards = cardService.listByBankId(bankId);
                        for (Card card : cards) {
                            System.out.println(
                                    "card number : " + card.getCardNumber() + " ,balance: " + card.getBalance()
                            );
                        }

                    }
                    case "5" -> {
                        List<Card> cards = cardService.listByUserId(loggedInUser.getId());
                        for (Card card : cards) {
                            System.out.println(
                                    "card number : " + card.getCardNumber() + " ,balance: " + card.getBalance()
                            );
                        }
                    }
                    case "6" -> {

                        List<Card> cards = cardService.listAllCards();
                        for (Card card : cards) {
                            System.out.println(
                                    "card number : " + card.getCardNumber() + " ,balance: " + card.getBalance()
                            );
                        }

                    }
                    case "7" -> isRunning = false;

                }
            } catch (Exception e) {
                System.out.println("Error !" + e.getMessage());
                ;
            }
        }

    }


    public void financialOp() {

        Boolean isRunning = true;

        try {
            while (isRunning) {

                System.out.println("==Financial operations==");
                System.out.println("1.CARD to CARD");
                System.out.println("2.PAYA single");
                System.out.println("3.PAYA batch");
                System.out.println("4.SATNA");
                System.out.println("5.back");
                System.out.print("Please enter your choice: ");
                String choice = scanner.nextLine();

                switch (choice) {

                    case "1" -> {
                        System.out.print("Enter source card number: ");
                        String from = scanner.nextLine();

                        System.out.print("Enter destination card number: ");
                        String to = scanner.nextLine();

                        System.out.print("Enter the amount: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine());
//                        BigDecimal amount = BigDecimal.valueOf(Long.parseLong(scanner.nextLine()));

                        trService.transferNormal(from, to, amount);
                        System.out.println("card to card completed.");
                    }
                    case "2" -> {
                        System.out.print("Enter source card number: ");
                        String from = scanner.nextLine();

                        System.out.print("Enter destination card number: ");
                        String to = scanner.nextLine();

                        System.out.println("Enter the amount: ");
                        BigDecimal amount = new BigDecimal(scanner.nextLine());


                        trService.transferPaya(from, to, amount);
                        System.out.println("PAYA completed.");

                    }
                    case "3" -> {
                        List<TransactionService.TransactionReq> list = new ArrayList<>();
                        System.out.println("Please enter batch like NUMBER,AMOUNT (press Q to end)");

                        while (true) {

                            String input = scanner.nextLine().trim();
                            if (input.equalsIgnoreCase("Q")) {
                                break;
                            }
                            String[] pair = input.split(",");
                            if (pair.length != 2) {
                                System.out.println("wrong fromat");
                                continue;
                            }
                            list.add(new TransactionService.TransactionReq(pair[0].trim(), new BigDecimal(pair[1].trim())));

                        }
                        System.out.print("Enter source card number :");
                        String sCard= scanner.nextLine();

                        trService.transferPayaBatch(sCard,list);
                        System.out.println("Paya batch completed.");

                    }
                    case "4" ->{
                        System.out.print("Please enter your source card number: ");
                        String from= scanner.nextLine();

                        System.out.print("Please enter your destination card number: ");
                        String to= scanner.nextLine();

                        System.out.print("Please enter the amount: ");
                        BigDecimal amount = BigDecimal.valueOf(Long.parseLong(scanner.nextLine()));

                        trService.transferSatna(from,to,amount);
                        System.out.println("SATNA completed.");


                    }
                    case "5" ->isRunning=false;

                    default -> System.out.println("Invalid choice.");



                }

            }
        } catch (Exception e) {
            System.out.println("Error : " + e.getMessage());
        }


    }

    ;


}





