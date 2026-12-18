import java.io.Serializable;

/** A position in a single stock, tracking share count and average cost basis. */
public class Holding implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String symbol;
    private int quantity;
    private double avgCost;

    public Holding(String symbol) {
        this.symbol = symbol;
    }

    public void addShares(int qty, double price) {
        avgCost = (avgCost * quantity + price * qty) / (quantity + qty);
        quantity += qty;
    }

    public void removeShares(int qty) {
        quantity -= qty; // average cost is unchanged when selling
    }

    public double marketValue(double currentPrice) { return currentPrice * quantity; }
    public double unrealizedPnL(double currentPrice) { return (currentPrice - avgCost) * quantity; }
    public double unrealizedPnLPercent(double currentPrice) {
        return avgCost == 0 ? 0 : (currentPrice - avgCost) / avgCost * 100.0;
    }

    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getAvgCost() { return avgCost; }
}
