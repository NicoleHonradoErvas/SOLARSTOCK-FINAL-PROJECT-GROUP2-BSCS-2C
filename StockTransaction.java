import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StockTransaction {
    private final int transactionId;
    private final String productId;
    private final String transactionType;
    private final int quantity;
    private final LocalDateTime transactionDate;

    public StockTransaction(int transactionId, String productId, String transactionType, int quantity) {
        this.transactionId = transactionId;
        this.productId = productId;
        this.transactionType = transactionType;
        this.quantity = quantity;
        this.transactionDate = LocalDateTime.now();
    }

    public int getTransactionId() { return transactionId; }
    public String getProductId() { return productId; }
    public String getTransactionType() { return transactionType; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getTransactionDate() { return transactionDate; }

    public String getFormattedDate() {
        return transactionDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public void displayTransaction() {
        System.out.printf("%-8d %-12s %-15s %-10d %-20s%n",
                transactionId, productId, transactionType, quantity, getFormattedDate());
    }
}
