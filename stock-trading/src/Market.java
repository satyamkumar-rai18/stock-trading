import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** The simulated exchange: holds all listed stocks and moves time forward. */
public class Market implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random rng = new Random();
    private int tickCount = 0;

    public void addStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    public Stock getStock(String symbol) throws TradingException {
        Stock s = stocks.get(symbol.trim().toUpperCase());
        if (s == null) throw new TradingException("Unknown symbol: " + symbol.trim().toUpperCase());
        return s;
    }

    public Collection<Stock> getStocks() { return stocks.values(); }
    public int getTickCount() { return tickCount; }

    /** Advance every stock by one trading day. */
    public void tick() {
        for (Stock s : stocks.values()) s.tick(rng);
        tickCount++;
    }

    /** A default market with a mix of stable and volatile stocks and 30 days of history. */
    public static Market createDefault() {
        Market m = new Market();
        m.addStock(new Stock("AAPL", "Apple Inc.",            190.00, 0.015,  0.0004));
        m.addStock(new Stock("MSFT", "Microsoft Corp.",       410.00, 0.014,  0.0005));
        m.addStock(new Stock("GOOG", "Alphabet Inc.",         150.00, 0.016,  0.0004));
        m.addStock(new Stock("AMZN", "Amazon.com Inc.",       175.00, 0.018,  0.0004));
        m.addStock(new Stock("TSLA", "Tesla Inc.",            240.00, 0.035,  0.0002));
        m.addStock(new Stock("NVDA", "NVIDIA Corp.",          480.00, 0.030,  0.0008));
        m.addStock(new Stock("JPM",  "JPMorgan Chase & Co.",  185.00, 0.012,  0.0003));
        m.addStock(new Stock("KO",   "Coca-Cola Co.",          60.00, 0.008,  0.0002));
        for (int i = 0; i < 30; i++) m.tick(); // warm-up so charts have data from the start
        return m;
    }
}
