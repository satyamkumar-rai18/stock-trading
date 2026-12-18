import java.io.Serializable;
import java.time.LocalDateTime;

/** An immutable record of one completed buy or sell. */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { BUY, SELL }

    private final Type type;
    private final String symbol;
    private final int quantity;
    private final double price;
    private final int tick;
    private final LocalDateTime timestamp;

    public Transaction(Type type, String symbol, int quantity, double price, int tick) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.tick = tick;
        this.timestamp = LocalDateTime.now();
    }

    public Type getType() { return type; }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public int getTick() { return tick; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getTotal() { return Math.round(price * quantity * 100.0) / 100.0; }
}
