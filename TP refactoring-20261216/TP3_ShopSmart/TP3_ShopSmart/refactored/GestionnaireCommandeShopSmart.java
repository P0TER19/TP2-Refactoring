import java.sql.SQLException;
import java.util.Map;

/**
 * Orchestrateur : calcul, paiement, enregistrement, facture, notification,
 * log. Chaque étape est déléguée à sa classe.
 */
public class GestionnaireCommandeShopSmart {

  private final Map<String, ModePaiement> modesPaiement =
      Map.of("CB", new PaiementCB(),
             "PAYPAL", new PaiementPayPal(),
             "VIREMENT", new PaiementVirement());

  private final CalculateurPrix calculateur = new CalculateurPrix();
  private final CommandeRepository repository = new CommandeRepository();
  private final FactureService factures = new FactureService();
  private final NotificationService notifications = new NotificationService();
  private final JournalService journal = new JournalService();

  public void traiterCommande(String client, String produit, String categorie,
                              int quantite, double prixUnitaire,
                              String modePaiement) throws SQLException {
    TotalCommande total =
        calculateur.calculerPourCategorie(categorie, quantite, prixUnitaire);
    trouverModePaiement(modePaiement).payer(total.totalTTC());
    repository.sauvegarder(client, produit, categorie, quantite, prixUnitaire,
                           modePaiement, total);
    factures.afficher(client, produit, categorie, quantite, total);
    notifications.confirmer(client, produit, total.totalTTC());
    journal.enregistrer(client, produit, modePaiement);
  }

  private ModePaiement trouverModePaiement(String code) {
    ModePaiement mode = modesPaiement.get(code);
    if (mode == null)
      throw new IllegalArgumentException("Mode de paiement inconnu : " + code);
    return mode;
  }

  public static void main(String[] args) throws SQLException {
    GestionnaireCommandeShopSmart gestionnaire =
        new GestionnaireCommandeShopSmart();
    gestionnaire.traiterCommande("Amina", "Casque Bluetooth", "ELECTRONIQUE", 3,
                                 40.0, "CB");
    gestionnaire.traiterCommande("Karim", "T-shirt ShopSmart", "VETEMENT", 2,
                                 15.0, "PAYPAL");
    gestionnaire.traiterCommande("Sofia", "Panier de fruits", "ALIMENTAIRE", 6,
                                 8.0, "VIREMENT");
  }
}
