package stockportfolioproject;

public class MutualFund extends Asset {

    public MutualFund(String symbol,
                      double sharesOwned,
                      double pricePaidPerShare,
                      double currentPrice) {

        super(symbol,
              sharesOwned,
              pricePaidPerShare,
              currentPrice);
    }

    @Override
    public String toFileString() {
        return "MUTUAL_FUND," +
               symbol + "," +
               sharesOwned + "," +
               pricePaidPerShare + "," +
               currentPrice;
    }
    
    @Override
    public String getAssetType() {
        return "Mutual Fund";
    }
}