package stockportfolioproject;

public class Stock extends Asset {

    public Stock(String symbol,
                 int sharesOwned,
                 double pricePaidPerShare,
                 double currentPrice) {

        super(symbol,
              sharesOwned,
              pricePaidPerShare,
              currentPrice);

        if (sharesOwned <= 0) {
            throw new IllegalArgumentException(
                "Stock shares must be a positive whole number.");
        }
    }

    @Override
    public String toFileString() {
        return "STOCK," +
               symbol + "," +
               (int) sharesOwned + "," +
               pricePaidPerShare + "," +
               currentPrice;
    }
    
    @Override
    public String getAssetType() {
        return "Stock";
    }
}