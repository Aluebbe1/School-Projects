package stockportfolioproject;

public class DividendStock extends Stock {

    private double dividendAmount;

    public DividendStock(String symbol,
                         int sharesOwned,
                         double pricePaidPerShare,
                         double currentPrice,
                         double dividendAmount) {
        super(symbol, sharesOwned, pricePaidPerShare, currentPrice);

        if (dividendAmount < 0) {
            throw new IllegalArgumentException(
                "Dividend amount cannot be negative.");
        }

        this.dividendAmount = dividendAmount;
    }

    public double getDividendAmount() {
        return dividendAmount;
    }

    @Override
    public String getAssetType() {
        return "Dividend Stock";
    }

    @Override
    public String toFileString() {
        return "DIVIDEND_STOCK," +
               symbol + "," +
               (int) sharesOwned + "," +
               pricePaidPerShare + "," +
               currentPrice + "," +
               dividendAmount;
    }
}