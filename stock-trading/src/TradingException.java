/** Thrown when a trade or account operation is invalid (bad quantity, no funds, etc.). */
public class TradingException extends Exception {
    private static final long serialVersionUID = 1L;

    public TradingException(String message) {
        super(message);
    }
}
