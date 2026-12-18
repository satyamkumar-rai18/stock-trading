import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/** Command-line front end for the stock trading simulator. */
public class TradingPlatform {
    private static final String SAVE_FILE = "trading_data.ser";
    private static final double STARTING_CASH = 10_000.00;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Thrown when input ends (Ctrl+D / piped input exhausted) so we can exit cleanly. */
    private static class QuitException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private final Scanner in = new Scanner(System.in);
    private PlatformState state;
    private User user;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        new TradingPlatform().run();
    }

    private void run() {
        state = DataStore.load(SAVE_FILE);
        System.out.println("==============================================");
        System.out.println("        STOCK TRADING SIMULATOR (Java)");
        System.out.println("==============================================");
        try {
            login();
            mainLoop();
        } catch (QuitException e) {
            System.out.println();
        } finally {
            saveQuietly();
            System.out.println("Progress saved. Goodbye!");
        }
    }

    // ---------------------------------------------------------------- input helpers

    private String prompt(String message) {
        System.out.print(message);
        System.out.flush();
        if (!in.hasNextLine()) throw new QuitException();
        return in.nextLine().trim();
    }

    private int promptInt(String message, int defaultValue) throws TradingException {
        String s = prompt(message);
        if (s.isEmpty() && defaultValue >= 0) return defaultValue;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new TradingException("'" + s + "' is not a valid whole number.");
        }
    }

    // ---------------------------------------------------------------- login & menu

    private void login() {
        while (true) {
            String name = prompt("\nEnter username (letters/digits/_, 2-20 chars): ");
            if (!name.matches("[A-Za-z0-9_]{2,20}")) {
                System.out.println("[!] Invalid username.");
                continue;
            }
            User existing = state.getUser(name);
            if (existing == null) {
                user = state.createUser(name, STARTING_CASH);
                System.out.printf("New account created for %s with $%,.2f starting cash.%n", name, STARTING_CASH);
            } else {
                user = existing;
                System.out.printf("Welcome back, %s!%n", user.getUsername());
            }
            return;
        }
    }

    private void mainLoop() {
        while (true) {
            printMenu();
            String choice = prompt("Choose an option: ");
            try {
                switch (choice) {
                    case "1": showMarket(); break;
                    case "2": showStockDetail(); break;
                    case "3": buy(); break;
                    case "4": sell(); break;
                    case "5": showPortfolio(); break;
                    case "6": showPerformance(); break;
                    case "7": showTransactions(); break;
                    case "8": advanceTime(); break;
                    case "9": saveWithMessage(); break;
                    case "10": saveQuietly(); login(); break;
                    case "0": return;
                    default: System.out.println("[!] Unknown option.");
                }
            } catch (TradingException e) {
                System.out.println("[!] " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        Market m = state.getMarket();
        System.out.printf("%n--- %s | Day %d | Cash $%,.2f | Net worth $%,.2f ---%n",
            user.getUsername(), m.getTickCount(),
            user.getPortfolio().getCash(), user.getPortfolio().getTotalValue(m));
        System.out.println(" 1) Market data          6) Performance over time");
        System.out.println(" 2) Stock detail/chart   7) Transaction history");
        System.out.println(" 3) Buy shares           8) Advance time");
        System.out.println(" 4) Sell shares          9) Save");
        System.out.println(" 5) My portfolio        10) Switch user");
        System.out.println(" 0) Save & quit");
    }

    // ---------------------------------------------------------------- actions

    private void showMarket() {
        Market m = state.getMarket();
        System.out.printf("%nMARKET DATA - Day %d%n", m.getTickCount());
        System.out.printf("%-6s %-22s %10s %9s %8s %6s%n", "SYMBOL", "COMPANY", "PRICE", "CHANGE", "CHG %", "OWNED");
        System.out.println("-".repeat(68));
        for (Stock s : m.getStocks()) {
            Holding h = user.getPortfolio().getHolding(s.getSymbol());
            System.out.printf("%-6s %-22s %10.2f %+9.2f %+7.2f%% %6s%n",
                s.getSymbol(), s.getName(), s.getPrice(), s.getChange(), s.getChangePercent(),
                h == null ? "-" : String.valueOf(h.getQuantity()));
        }
    }

    private void showStockDetail() throws TradingException {
        Stock s = state.getMarket().getStock(prompt("Symbol: "));
        List<Double> hist = s.getHistory();
        double avg = hist.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        System.out.printf("%n%s - %s%n", s.getSymbol(), s.getName());
        System.out.printf("Price: $%.2f (%+.2f, %+.2f%%)%n", s.getPrice(), s.getChange(), s.getChangePercent());
        System.out.printf("All-time range: low $%.2f | high $%.2f | average $%.2f%n", s.getLow(), s.getHigh(), avg);
        int from = Math.max(0, hist.size() - 60);
        System.out.printf("%nPrice history (last %d days):%n", hist.size() - from);
        System.out.print(AsciiChart.render(hist.subList(from, hist.size()), 60, 10));
    }

    private void buy() throws TradingException {
        Market m = state.getMarket();
        Stock s = m.getStock(prompt("Symbol to buy: "));
        Portfolio p = user.getPortfolio();
        int maxAffordable = (int) Math.floor((p.getCash() + 1e-9) / s.getPrice());
        System.out.printf("%s is $%.2f. Cash: $%,.2f (max %d shares).%n",
            s.getSymbol(), s.getPrice(), p.getCash(), maxAffordable);
        int qty = promptInt("Quantity: ", -1);
        Transaction t = p.buy(s, qty, m.getTickCount());
        p.recordSnapshot(m);
        System.out.printf("[OK] Bought %d %s @ $%.2f = $%,.2f%n", t.getQuantity(), t.getSymbol(), t.getPrice(), t.getTotal());
    }

    private void sell() throws TradingException {
        Market m = state.getMarket();
        Stock s = m.getStock(prompt("Symbol to sell: "));
        Portfolio p = user.getPortfolio();
        Holding h = p.getHolding(s.getSymbol());
        System.out.printf("%s is $%.2f. You own %d share(s).%n", s.getSymbol(), s.getPrice(), h == null ? 0 : h.getQuantity());
        int qty = promptInt("Quantity: ", -1);
        double pnlBefore = p.getRealizedPnL();
        Transaction t = p.sell(s, qty, m.getTickCount());
        p.recordSnapshot(m);
        System.out.printf("[OK] Sold %d %s @ $%.2f = $%,.2f (realized P/L on this sale: %+,.2f)%n",
            t.getQuantity(), t.getSymbol(), t.getPrice(), t.getTotal(), p.getRealizedPnL() - pnlBefore);
    }

    private void showPortfolio() {
        Market m = state.getMarket();
        Portfolio p = user.getPortfolio();
        System.out.printf("%nPORTFOLIO - %s (Day %d)%n", user.getUsername(), m.getTickCount());
        if (p.getHoldings().isEmpty()) {
            System.out.println("No open positions.");
        } else {
            System.out.printf("%-6s %6s %10s %10s %12s %12s %8s%n", "SYMBOL", "QTY", "AVG COST", "PRICE", "VALUE", "P/L", "P/L %");
            System.out.println("-".repeat(70));
            for (Holding h : p.getHoldings()) {
                double price;
                try { price = m.getStock(h.getSymbol()).getPrice(); } catch (TradingException e) { continue; }
                System.out.printf("%-6s %6d %10.2f %10.2f %,12.2f %+,12.2f %+7.2f%%%n",
                    h.getSymbol(), h.getQuantity(), h.getAvgCost(), price,
                    h.marketValue(price), h.unrealizedPnL(price), h.unrealizedPnLPercent(price));
            }
            System.out.println("-".repeat(70));
        }
        double total = p.getTotalValue(m);
        double ret = total - p.getStartingCash();
        System.out.printf("Cash:            $%,12.2f%n", p.getCash());
        System.out.printf("Holdings value:  $%,12.2f%n", p.getHoldingsValue(m));
        System.out.printf("Total value:     $%,12.2f%n", total);
        System.out.printf("Realized P/L:    %+,13.2f%n", p.getRealizedPnL());
        System.out.printf("Total return:    %+,13.2f (%+.2f%%)%n", ret, ret / p.getStartingCash() * 100.0);
    }

    private void showPerformance() {
        Market m = state.getMarket();
        Portfolio p = user.getPortfolio();
        p.recordSnapshot(m);
        List<PerformancePoint> perf = p.getPerformance();
        System.out.printf("%nPERFORMANCE - %s%n", user.getUsername());
        if (perf.size() < 2) {
            System.out.println("Not enough history yet. Advance time (option 8) to build a performance record.");
            return;
        }
        double start = perf.get(0).getTotalValue();
        double current = perf.get(perf.size() - 1).getTotalValue();
        double high = start, low = start, peak = start, maxDrawdown = 0;
        for (PerformancePoint pt : perf) {
            double v = pt.getTotalValue();
            high = Math.max(high, v);
            low = Math.min(low, v);
            peak = Math.max(peak, v);
            maxDrawdown = Math.max(maxDrawdown, (peak - v) / peak);
        }
        System.out.printf("Tracked: Day %d to Day %d (%d points)%n",
            perf.get(0).getTick(), perf.get(perf.size() - 1).getTick(), perf.size());
        System.out.printf("Start: $%,.2f | Current: $%,.2f | Return: %+.2f%%%n", start, current, (current - start) / start * 100.0);
        System.out.printf("High: $%,.2f | Low: $%,.2f | Max drawdown: %.2f%%%n", high, low, maxDrawdown * 100.0);
        System.out.println("\nNet worth over time:");
        List<Double> values = perf.stream().map(PerformancePoint::getTotalValue).toList();
        System.out.print(AsciiChart.render(values, 60, 10));
        System.out.printf("%12s Day %d%s Day %d%n", "", perf.get(0).getTick(), " ".repeat(Math.max(1, Math.min(values.size(), 60) - 12)), perf.get(perf.size() - 1).getTick());
    }

    private void showTransactions() {
        List<Transaction> txs = user.getPortfolio().getTransactions();
        System.out.printf("%nTRANSACTION HISTORY - %s%n", user.getUsername());
        if (txs.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        System.out.printf("%-3s %-16s %4s %-4s %-6s %5s %10s %12s%n", "#", "TIME", "DAY", "TYPE", "SYMBOL", "QTY", "PRICE", "TOTAL");
        System.out.println("-".repeat(70));
        int i = 1;
        for (Transaction t : txs) {
            System.out.printf("%-3d %-16s %4d %-4s %-6s %5d %10.2f %,12.2f%n",
                i++, t.getTimestamp().format(TIME_FMT), t.getTick(), t.getType(), t.getSymbol(),
                t.getQuantity(), t.getPrice(), t.getTotal());
        }
    }

    private void advanceTime() throws TradingException {
        int days = promptInt("Trading days to advance [1]: ", 1);
        if (days < 1 || days > 365) throw new TradingException("Enter a number of days between 1 and 365.");
        Market m = state.getMarket();
        double before = user.getPortfolio().getTotalValue(m);
        state.advance(days);
        double after = user.getPortfolio().getTotalValue(m);
        System.out.printf("Advanced %d day(s) to Day %d. Net worth: $%,.2f -> $%,.2f (%+,.2f)%n",
            days, m.getTickCount(), before, after, after - before);
    }

    // ---------------------------------------------------------------- persistence

    private void saveWithMessage() {
        try {
            DataStore.save(state, SAVE_FILE);
            System.out.println("[OK] Saved to " + SAVE_FILE);
        } catch (IOException e) {
            System.out.println("[!] Save failed: " + e.getMessage());
        }
    }

    private void saveQuietly() {
        try {
            DataStore.save(state, SAVE_FILE);
        } catch (IOException e) {
            System.out.println("[!] Save failed: " + e.getMessage());
        }
    }
}
