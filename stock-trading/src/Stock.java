import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** A tradable stock whose price follows a random walk with drift and volatility. */
public class Stock implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String symbol;
    private final String name;
    private final double volatility; // std-dev of per-tick return, e.g. 0.02 = 2%
    private final double drift;      // average per-tick return
    private double price;
    private double previousPrice;
    private final List<Double> history = new ArrayList<>();

    public Stock(String symbol, String name, double price, double volatility, double drift) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.price = price;
        this.previousPrice = price;
        this.volatility = volatility;
        this.drift = drift;
        this.history.add(price);
    }

    /** Advance the price by one simulated trading day. */
    public void tick(Random rng) {
        previousPrice = price;
        double ret = drift + rng.nextGaussian() * volatility;
        price = Math.max(1.00, Math.round(price * (1 + ret) * 100.0) / 100.0);
        history.add(price);
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getChange() { return price - previousPrice; }
    public double getChangePercent() { return previousPrice == 0 ? 0 : getChange() / previousPrice * 100.0; }
    public List<Double> getHistory() { return Collections.unmodifiableList(history); }

    public double getHigh() { return Collections.max(history); }
    public double getLow() { return Collections.min(history); }
}
