import java.awt.*;
import javax.swing.*;

public class Plateau extends JPanel {
 
    private Case[][] monPlateau;

    public Plateau() {
        setLayout(new GridLayout(6,5));
	    monPlateau = new Case[6][5];

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 5; j++) {
                 Case c = new Case(Color.BLACK, j, i, 0);
                 monPlateau[i][j] = c;
                 add(c);
            }
        }
    }

    public boolean isIn(Case c){
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 5; j++) {
                 if (monPlateau[i][j] == c) {
                 return true;
                 }
            }
        }
        return false;
    }

    public int coupValide(Case dep, Case arr) { 
//Teste si la Pion qui est en dep peut de deplacer en arr : renvoie 0 si deplacement interdit, 1 si deplacement valide, 2 si prise valide
	
      boolean arrLibre = !arr.isOccupe();
      boolean hor = verifieDeplacementHor(dep, arr);
      boolean ver = verifieDeplacementVert(dep, arr);
      boolean horPrise = verifieDeplacementHorPrise(dep, arr);
      boolean verPrise = verifieDeplacementVertPrise(dep, arr);

      if (arrLibre && (hor || ver)) {
          return 1;
      } else if (horPrise || verPrise) {
          return 2;
      } else {
          return 0;
      }
    }

    public boolean verifieDeplacementVertPrise(Case dep, Case arr){
	
      boolean memeColonne = (dep.getAbscisse() == arr.getAbscisse());
      boolean deuxEnHaut = (dep.getOrdonnee() == arr.getOrdonnee() + 2);
      boolean deuxEnBas = (dep.getOrdonnee() == arr.getOrdonnee() - 2);

        if (!(memeColonne && (deuxEnHaut || deuxEnBas))) {
            return false;
        }

        int ordonneeMilieu;
        if (deuxEnHaut) {
            ordonneeMilieu = dep.getOrdonnee() - 1;
        } else {
            ordonneeMilieu = dep.getOrdonnee() + 1;
        }
        Case milieu = monPlateau[ordonneeMilieu][dep.getAbscisse()];

        if (arr.isOccupe()) {
            return false;
        }
        if (!milieu.isOccupe()) {
            return false;
        }
        return milieu.getPion().getCouleur() != dep.getPion().getCouleur();
    }


    public boolean verifieDeplacementHorPrise(Case dep, Case arr){

    boolean memeLigne = (dep.getOrdonnee() == arr.getOrdonnee());
    boolean deuxAGauche = (dep.getAbscisse() == arr.getAbscisse() + 2);
    boolean deuxADroite = (dep.getAbscisse() == arr.getAbscisse() - 2);

      if (!(memeLigne && (deuxADroite || deuxAGauche))) {
          return false;
      }

      int abscisseMilieu;
      if (deuxADroite) {
          abscisseMilieu = dep.getAbscisse() + 1;
      } else {
          abscisseMilieu = dep.getAbscisse() - 1;
      }
      Case milieu = monPlateau[dep.getOrdonnee()][abscisseMilieu];

      if (arr.isOccupe()) {
          return false;
      }
      if (!milieu.isOccupe()) {
          return false;
      }
      return milieu.getPion().getCouleur() != dep.getPion().getCouleur();
    }

    public boolean verifieDeplacementVert(Case dep, Case arr){
      
      boolean memeColonne = (dep.getAbscisse() == arr.getAbscisse());
      boolean unCranEnHaut = (dep.getOrdonnee() == arr.getOrdonnee() + 1);
      boolean unCranEnBas = (dep.getOrdonnee() == arr.getOrdonnee() - 1);
    
      return memeColonne && (unCranEnBas || unCranEnHaut);
    }

    public boolean verifieDeplacementHor(Case dep, Case arr){
      
      boolean memeLigne = (dep.getOrdonnee() == arr.getOrdonnee());
      boolean unCranAGauche = (dep.getAbscisse() == arr.getAbscisse() + 1);
      boolean unCranADroite = (dep.getAbscisse() == arr.getAbscisse() - 1);
      
      return memeLigne && (unCranADroite || unCranAGauche);
    }

    public Case casePrise(Case dep, Case arr){
        Case milieu;

    if (dep.getOrdonnee() == arr.getOrdonnee()) {
        
        int abscisseMilieu;
        if (arr.getAbscisse() > dep.getAbscisse()) {
            abscisseMilieu = dep.getAbscisse() + 1;
        } else {
            abscisseMilieu = dep.getAbscisse() - 1;
        }
        milieu = monPlateau[dep.getOrdonnee()][abscisseMilieu];

    } else {
        int ordonneeMilieu;
        if (arr.getOrdonnee() > dep.getOrdonnee()) {
            ordonneeMilieu = dep.getOrdonnee() + 1;
        } else {
            ordonneeMilieu = dep.getOrdonnee() - 1;
        }
        milieu = monPlateau[ordonneeMilieu][dep.getAbscisse()];
    }

    return milieu;
    }

   public void jouerCoupPrise(Case dep, Case arr) {
        arr.setPion(dep.getPion());
        dep.setPion(null);
        dep.setBorder(Yote.empty);

        Case milieu = casePrise(dep, arr);
        milieu.setPion(null);

        if (Yote.joueur == CouleurPion.blanc) {
            Yote.nbPionNoir--;
        } else {
            Yote.nbPionBlanc--;
        }

        Yote.etat=2;
   }

    public void jouerCoup(Case dep, Case arr) {
        arr.setPion(dep.getPion());
        dep.setPion(null);
        dep.setBorder(Yote.empty);
        Fenetre.boutonAnnuler.setEnabled(true);

        if (Yote.joueur == CouleurPion.blanc) {
            Yote.joueur = CouleurPion.noir;
        } else {
            Yote.joueur = CouleurPion.blanc;
        }
        Yote.etat=0;
    }


    public void annulerCoup(Case dep, Case arr) {
	
        dep.setPion(arr.getPion());
        arr.setPion(null);
        arr.setBorder(Yote.empty);
        Fenetre.boutonAnnuler.setEnabled(false);

        if (Yote.joueur == CouleurPion.blanc) {
            Yote.joueur = CouleurPion.noir;
        } else {
            Yote.joueur = CouleurPion.blanc;
        }
        Yote.etat=0;
    }

    public void reinitialiser() {
        
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 5; j++) {
                monPlateau[i][j].setPion(null);
                monPlateau[i][j].setBorder(Yote.empty);
            }
        }

        for (int i = 0; i < 12; i++) {
            Case caseBlanc = (Case) Yote.stockBlanc.getComponent(i);
            caseBlanc.setPion(new Pion(CouleurPion.blanc));

            Case caseNoir = (Case) Yote.stockNoir.getComponent(i);
            caseNoir.setPion(new Pion(CouleurPion.noir));
        }

        Yote.nbPionBlanc = 12;
        Yote.nbPionNoir = 12;
        Yote.scoreBlanc.setText("Score Joueur Blanc \n " + Yote.nbPionBlanc);
        Yote.scoreNoir.setText("Score Joueur Noir \n" + Yote.nbPionNoir);
        Yote.joueur = CouleurPion.blanc;
        Yote.etat = 0;
    }

}
