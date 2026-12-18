# Stock Trading Simulator (Java)

A console stock-trading simulation built with object-oriented Java (no external libraries, Java 17+).

## Run
    mkdir -p out && javac -d out src/*.java
    java -cp out TradingPlatform

Progress is saved to `trading_data.ser` in the working directory (on quit, on option 9, and on user switch).
Delete that file to reset the whole simulation.

## Features
- **Market data**: 8 stocks with random-walk prices (per-stock volatility and drift); price, daily change, % change and your owned shares.
- **Buy / sell**: validates symbols, quantities, available cash and shares owned; tracks average cost and realized P/L.
- **Performance tracking**: net worth is snapshotted every simulated day; view return %, high/low, max drawdown and an ASCII chart.
- **Stock detail**: all-time high/low/average and a price-history chart.
- **Multiple users**: each with their own $10,000 portfolio, sharing one market.
- **Persistence**: whole platform state saved via Java serialization.

## Class overview
| Class | Role |
|---|---|
| `Stock` | A listed stock; price random walk and price history |
| `Market` | Holds stocks, advances time (`tick`), builds the default market |
| `Holding` | One position: quantity, average cost, unrealized P/L |
| `Transaction` | Immutable record of a buy or sell |
| `Portfolio` | Cash, holdings, transactions, performance history; `buy`/`sell` logic |
| `PerformancePoint` | (day, net worth) snapshot |
| `User` | Username + portfolio |
| `PlatformState` | Market + all users; advances time for everyone |
| `DataStore` | Save/load with atomic file replace |
| `AsciiChart` | Text line charts |
| `TradingException` | Invalid trade / input errors |
| `TradingPlatform` | CLI menu and `main` |

## Notes
Money uses `double` rounded to cents for readability; a production system should use `BigDecimal`.
