import java.time.LocalDate;

/** Écrit la ligne de log. */
public class JournalService {
  public void enregistrer(String client, String produit, String modePaiement) {
    System.out.println("LOG -> " + client + " a commandé " + produit + " (" +
                       modePaiement + ") le " + LocalDate.now());
  }
}
