package stockportfolioproject;

import javax.swing.SwingUtilities;

public class StockPortfolioProject {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new PortfolioGUI().setVisible(true);
        });

    }
}