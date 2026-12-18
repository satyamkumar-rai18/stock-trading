import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A user's cash, holdings, trade history and value-over-time record. */
public class Portfolio implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double startingCash;
    private double cash;
    private double realizedPnL;
    private final Map<String, Holding> holdings = new TreeMap<>();
    private final List<Transaction> transactions = new ArrayList<>();
    private final List<PerformancePoint> performance = new ArrayList<>();

    public Portfolio(double startingCash) {
        this.startingCash = startingCash;
        this.cash = startingCash;
    }

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    public Transaction buy(Stock stock, int qty, int tick) throws TradingException {
        if (qty <= 0) throw new TradingException("Quantity must be a positive whole number.");
        double cost = round2(stock.getPrice() * qty);
        if (cost > cash + 1e-9) {
            throw new TradingException(String.format(
                "Insufficient funds: order costs $%,.2f but you only have $%,.2f.", cost, cash));
        }
        cash = round2(cash - cost);
        holdings.computeIfAbsent(stock.getSymbol(), Holding::new).addShares(qty, stock.getPrice());
        Transaction t = new Transaction(Transaction.Type.BUY, stock.getSymbol(), qty, stock.getPrice(), tick);
        transactions.add(t);
        return t;
    }

    public Transaction sell(Stock stock, int qty, int tick) throws TradingException {
        if (qty <= 0) throw new TradingException("Quantity must be a positive whole number.");
        Holding h = holdings.get(stock.getSymbol());
        int owned = (h == null) ? 0 : h.getQuantity();
        if (qty > owned) {
            throw new TradingException(String.format(
                "Insufficient shares: you own %d share(s) of %s but tried to sell %d.",
                owned, stock.getSymbol(), qty));
        }
        double proceeds = round2(stock.getPrice() * qty);
        realizedPnL += (stock.getPrice() - h.getAvgCost()) * qty;
        cash = round2(cash + proceeds);
        h.removeShares(qty);
        if (h.getQuantity() == 0) holdings.remove(stock.getSymbol());
        Transaction t = new Transaction(Transaction.Type.SELL, stock.getSymbol(), qty, stock.getPrice(), tick);
        transactions.add(t);
        return t;
    }

    public double getHoldingsValue(Market market) {
        double total = 0;
        for (Holding h : holdings.values()) {
            try {
                total += h.marketValue(market.getStock(h.getSymbol()).getPrice());
            } catch (TradingException ignored) { /* delisted stock: counts as 0 */ }
        }
        return total;
    }

    public double getTotalValue(Market market) {
        return cash + getHoldingsValue(market);
    }

    /** Record (or refresh) the portfolio value for the market's current tick. */
    public void recordSnapshot(Market market) {
        PerformancePoint p = new PerformancePoint(market.getTickCount(), round2(getTotalValue(market)));
        if (!performance.isEmpty() && performance.get(performance.size() - 1).getTick() == p.getTick()) {
            performance.set(performance.size() - 1, p);
        } else {
            performance.add(p);
        }
    }

    public double getStartingCash() { return startingCash; }
    public double getCash() { return cash; }
    public double getRealizedPnL() { return realizedPnL; }
    public Collection<Holding> getHoldings() { return Collections.unmodifiableCollection(holdings.values()); }
    public Holding getHolding(String symbol) { return holdings.get(symbol); }
    public List<Transaction> getTransactions() { return Collections.unmodifiableList(transactions); }
    public List<PerformancePoint> getPerformance() { return Collections.unmodifiableList(performance); }
}
