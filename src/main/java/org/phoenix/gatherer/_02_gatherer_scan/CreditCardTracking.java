package org.phoenix.gatherer._02_gatherer_scan;

import java.util.*;
import java.util.stream.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CreditCardTracking {

  enum TransactionType {PURCHASE, PAYMENT, REFUND}

  record Transaction(
      LocalDateTime date,
      String description,
      TransactionType type,
      double amount
  ) {

  }

  record AccountState(
      LocalDateTime date,
      String transactionDescription,
      double transactionAmount,
      double currentBalance,
      double usedLimit,
      double availableLimit
  ) {

    private static final double CREDIT_LIMIT = 20000;

    public static AccountState initial() {
      return new AccountState(
          LocalDateTime.now(),
          "Initial State",
          0,
          0,
          0,
          CREDIT_LIMIT
      );
    }

    public AccountState applyTransaction(Transaction transaction) {
      double newBalance = switch (transaction.type) {
        case PURCHASE -> currentBalance + transaction.amount;
        case PAYMENT -> Math.max(0, currentBalance - transaction.amount);
        case REFUND -> Math.max(0, currentBalance - transaction.amount);
      };

      return new AccountState(
          transaction.date,
          transaction.description,
          transaction.amount,
          newBalance,
          newBalance,
          CREDIT_LIMIT - newBalance
      );
    }
  }

  void main(String[] args) {
    List<Transaction> transactions = List.of(
        new Transaction(LocalDateTime.now().minusDays(10), "Grocery Shopping",
            TransactionType.PURCHASE, 850),
        new Transaction(LocalDateTime.now().minusDays(8), "Fuel", TransactionType.PURCHASE, 1200),
        new Transaction(LocalDateTime.now().minusDays(7), "Restaurant", TransactionType.PURCHASE,
            450),
        new Transaction(LocalDateTime.now().minusDays(5), "Online Shopping",
            TransactionType.PURCHASE, 2300),
        new Transaction(LocalDateTime.now().minusDays(4), "Payment", TransactionType.PAYMENT, 1500),
        new Transaction(LocalDateTime.now().minusDays(3), "Cancel/Refund", TransactionType.REFUND,
            450),
        new Transaction(LocalDateTime.now().minusDays(2), "Bill Payment", TransactionType.PURCHASE,
            680),
        new Transaction(LocalDateTime.now().minusDays(1), "Payment", TransactionType.PAYMENT, 2000)
    );

    List<AccountState> statement = transactions.stream()
        .gather(Gatherers.scan(
            AccountState::initial,
            AccountState::applyTransaction
        ))
        .skip(1)
        .toList();

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    System.out.println(
        "╔══════════════════════════════════════════════════════════════════════════════╗");
    System.out.println(
        "║                          CREDIT CARD STATEMENT                               ║");
    System.out.println(
        "╠══════════════════════════════════════════════════════════════════════════════╣");
    System.out.printf("║ %-20s │ %-25s │ %10s │ %10s │ %10s ║\n",
        "Date", "Transaction", "Amount", "Balance", "Available");
    System.out.println(
        "╟──────────────────────┼───────────────────────────┼────────────┼────────────┼────────────╢");

    for (AccountState state : statement) {
      System.out.printf("║ %-20s │ %-25s │ %,10.2f │ %,10.2f │ %,10.2f ║\n",
          state.date.format(formatter),
          state.transactionDescription,
          state.transactionAmount,
          state.currentBalance,
          state.availableLimit
      );
    }

    System.out.println(
        "╚══════════════════════════════════════════════════════════════════════════════╝");

    // Credit limit warnings
    statement.stream()
        .filter(s -> s.availableLimit < 1000)
        .forEach(
            s -> System.out.printf("⚠️ WARNING: Critical credit limit on %s! Available: %.2f USD\n",
                s.date.format(formatter), s.availableLimit));
  }
}