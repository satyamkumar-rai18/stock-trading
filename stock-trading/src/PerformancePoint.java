import java.io.Serializable;

/** A snapshot of total portfolio value (cash + holdings) at a given market tick. */
public class PerformancePoint implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int tick;
    private final double totalValue;

    public PerformancePoint(int tick, double totalValue) {
        this.tick = tick;
        this.totalValue = totalValue;
    }

    public int getTick() { return tick; }
    public double getTotalValue() { return totalValue; }
}
