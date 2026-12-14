package cinex.model;

import java.util.Date;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private String transactionId;
    private String userId;
    private String module;
    private double amount;
    private String description;
    private Date timestamp;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a")
            .withZone(ZoneId.systemDefault());

    public Transaction() {
        this.transactionId = "TXN" + java.util.UUID.randomUUID();
        this.timestamp = new Date();
    }

    public Transaction(String userId, String module, double amount, String description) {
        this();
        this.userId = userId;
        this.module = module;
        this.amount = amount;
        this.description = description;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getUserId() {
        return userId;
    }

    public String getModule() {
        return module;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public Date getTimestamp() {
        return new Date(timestamp.getTime());
    }

    public String getFormattedDate() {
        return DF.format(timestamp.toInstant());
    }
}
