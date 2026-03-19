package bank.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Immutable record of a single account transaction. */
public class Transaction {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final TransactionType type;
    private final double          amount;
    private final double          balanceAfter;
    private final String          description;
    private final LocalDateTime   timestamp;

    public Transaction(TransactionType type, double amount, double balanceAfter, String description) {
        this.type         = type;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
        this.description  = description == null ? "" : description.trim();
        this.timestamp    = LocalDateTime.now();
    }

    public TransactionType getType()        { return type; }
    public double          getAmount()      { return amount; }
    public double          getBalanceAfter(){ return balanceAfter; }
    public String          getDescription() { return description; }
    public LocalDateTime   getTimestamp()   { return timestamp; }

    @Override
    public String toString() {
        String sign = (type == TransactionType.DEPOSIT) ? "+" : "-";
        return String.format("%-22s | %-10s | %s PKR %10.2f | Balance: PKR %10.2f | %s",
                timestamp.format(FMT),
                type,
                sign,
                amount,
                balanceAfter,
                description);
    }
}
