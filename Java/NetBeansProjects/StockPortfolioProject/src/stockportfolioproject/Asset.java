package stockportfolioproject;

public abstract class Asset {

    protected String symbol;
    protected double sharesOwned;
    protected double pricePaidPerShare;
    protected double currentPrice;

    public Asset(String symbol,
                 double sharesOwned,
                 double pricePaidPerShare,
                 double currentPrice) {
        this.symbol = symbol;
        this.sharesOwned = sharesOwned;
        this.pricePaidPerShare = pricePaidPerShare;
        this.currentPrice = currentPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public double getSharesOwned() {
        return sharesOwned;
    }

    public double getPricePaidPerShare() {
        return pricePaidPerShare;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public double getCurrentMarketValue() {
        return sharesOwned * currentPrice;
    }

    public double getNetValue() {
        return getCurrentMarketValue() - (sharesOwned * pricePaidPerShare);
    }

    public abstract String getAssetType();

    public abstract String toFileString();
}