import java.awt.*;
import javax.swing.*;

public class StockPion extends JPanel {
    private Case[][] monStockPion;
    private CouleurPion couleur;

    public StockPion(CouleurPion couleur) {
        
	    setLayout(new GridLayout(6,5));
           this.couleur = couleur;
	       monStockPion = new Case[6][2];

           for (int i = 0; i < 6; i++) {
               for (int j = 0; j < 2; j++) {
                    Case c = new Case(Color.WHITE, j, i, 1);
                    c.setPion(new Pion(couleur));
                    monStockPion[i][j] = c;
                    add(c);
                }
            }
    }
}
