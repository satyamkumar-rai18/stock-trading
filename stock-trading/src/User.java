import java.io.Serializable;
import java.time.LocalDateTime;

/** A platform user who owns exactly one portfolio. */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String username;
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final Portfolio portfolio;

    public User(String username, double startingCash) {
        this.username = username;
        this.portfolio = new Portfolio(startingCash);
    }

    public String getUsername() { return username; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Portfolio getPortfolio() { return portfolio; }
}
