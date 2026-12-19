/**
 * Calcul du total d'une commande (remise fidélité + TVA).
 * Ne connaît ni la base, ni le paiement, ni la facture.
 */
public class CalculateurPrix {

  /** La seule implémentation de la formule. */
  public TotalCommande calculer(int quantite, double prixUnitaire,
                                int seuilRemise, double tauxRemise,
                                double tauxTVA) {
    double totalHT = quantite * prixUnitaire;
    double remise = 0;
    if (quantite >= seuilRemise)
      remise = totalHT * tauxRemise;
    double apresRemise = totalHT - remise;
    double tva = apresRemise * tauxTVA;
    return new TotalCommande(totalHT, apresRemise + tva);
  }

  /** Choisit les paramètres selon la catégorie, sans aucun calcul. */
  public TotalCommande calculerPourCategorie(String categorie, int quantite,
                                             double prixUnitaire) {
    if (categorie.equals("ELECTRONIQUE")) {
      return calculer(quantite, prixUnitaire, 3, 0.05, 0.20);
    } else if (categorie.equals("VETEMENT")) {
      return calculer(quantite, prixUnitaire, 2, 0.10, 0.20);
    } else if (categorie.equals("ALIMENTAIRE")) {
      return calculer(quantite, prixUnitaire, 5, 0.02, 0.055);
    } else {
      throw new IllegalArgumentException("Catégorie inconnue : " + categorie);
    }
  }
}
