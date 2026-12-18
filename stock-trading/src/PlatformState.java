import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/** Everything that gets persisted: the market plus all users. */
public class PlatformState implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Market market;
    private final Map<String, User> users = new LinkedHashMap<>();

    public PlatformState(Market market) {
        this.market = market;
    }

    public Market getMarket() { return market; }

    public User getUser(String username) {
        return users.get(username.toLowerCase());
    }

    public User createUser(String username, double startingCash) {
        User u = new User(username, startingCash);
        u.getPortfolio().recordSnapshot(market);
        users.put(username.toLowerCase(), u);
        return u;
    }

    /** Move the market forward and record every user's portfolio value after each day. */
    public void advance(int days) {
        for (int i = 0; i < days; i++) {
            market.tick();
            for (User u : users.values()) u.getPortfolio().recordSnapshot(market);
        }
    }
}
