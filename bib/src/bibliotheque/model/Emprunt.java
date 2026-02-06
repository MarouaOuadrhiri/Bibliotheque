package bibliotheque.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
// * Classe représentant un emprunt de livre par un adhérent
public class Emprunt implements Serializable {
 // Compteur pour générer des ID uniques
    private static int compteurId = 1;
 // ATTRIBUTS   
    private int id;  // ID unique de l'emprunt
    private Adherent adherent;// L'adhérent qui emprunte le livre
    private Livre livre; // Livre emprunté
    private LocalDate dateEmprunt;// Date de début de l'emprunt
    private LocalDate dateRetourPrevue;// Date de retour prévue
    private LocalDate dateRetourEffective;//Date de retour réelle
    private boolean retourne; // Indique si le livre a été retourné
    private boolean prolonge;// // Indique si l'emprunt a été prolongé
    private double amendeCalculee;//Amende calculée en cas de retard
    private String remarques;// Commentaires ou notes supplémentaires
      // Constructeur
    public Emprunt(Adherent adherent, Livre livre) {
        this.id = compteurId++; // Génération d'un ID unique
        this.adherent = adherent;
        this.livre = livre;
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = calculerDateRetour(adherent);// Date de retour selon type d'abonnement
        this.retourne = false;
        this.prolonge = false;
        this.amendeCalculee = 0.0;
        this.remarques = "";
    }
     /**
     * Calcule la date de retour prévue en fonction du type d'abonnement :
     * - Standard : 14 jours
     * - Premium : 21 jours
     * - VIP : 30 jours
     */
    
    private LocalDate calculerDateRetour(Adherent adherent) {
        int jours;
        switch (adherent.getTypeAbonnement()) {
            case "Premium": jours = 21;
                break;
            case "VIP": jours = 30;
                break;
            default: jours = 14;
        }
        return dateEmprunt.plusDays(jours);// Retour prévu = date d'emprunt + durée
    }
    
     /**
     * Effectue le retour du livre.
     * - Met à jour la date de retour effective
     * - Marque l'emprunt comme retourné
     * - Rend le livre disponible
     * - Si retard, calcule l'amende correspondante
     */
    
    public void effectuerRetour() {
        this.dateRetourEffective = LocalDate.now();
        this.retourne = true;
        livre.setDisponible(true);
        
        if (estEnRetard()) {
            calculerAmende();
        }
    }
    /**
     * Vérifie si l'emprunt est en retard.
     * Si le livre est retourné, compare la date de retour effective à la date prévue.
     * Sinon, compare la date actuelle à la date prévue.
     * 
     */
    
    public boolean estEnRetard() {
        if (retourne) {
            return dateRetourEffective.isAfter(dateRetourPrevue);
        }
        return LocalDate.now().isAfter(dateRetourPrevue);
    }
     /**
     * Calcule le nombre de jours de retard.
     * Si pas de retard, retourne 0.
     */
    
    public long getJoursRetard() {
        if (!estEnRetard()) return 0;
        
        LocalDate dateReference = retourne ? dateRetourEffective : LocalDate.now();
        return ChronoUnit.DAYS.between(dateRetourPrevue, dateReference);
    }
     /**
     * Calcule l'amende en fonction du nombre de jours de retard.
     * Chaque jour de retard = 0.50€.
     * L'amende est ajoutée au solde de l'adhérent.
     */
    
    private void calculerAmende() {
        long joursRetard = getJoursRetard();
        amendeCalculee = joursRetard * 0.5; // 0.50€ par jour
        adherent.ajouterAmende(amendeCalculee);
    }
    /**
     * Prolonge l'emprunt d'une semaine si possible.
     * Retourne false si déjà prolongé, en retard ou déjà retourné.
     */
    
    public boolean prolonger() {
        if (prolonge || estEnRetard() || retourne) {
            return false;
        }
        dateRetourPrevue = dateRetourPrevue.plusWeeks(1);
        prolonge = true;
        return true;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; compteurId = Math.max(compteurId, id + 1); }
    
    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }
    
    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }
    
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { 
        this.dateEmprunt = dateEmprunt; 
    }
    
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { 
        this.dateRetourPrevue = dateRetourPrevue; 
    }
    
    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(LocalDate dateRetourEffective) { 
        this.dateRetourEffective = dateRetourEffective; 
    }
    
    public boolean isRetourne() { return retourne; }
    public void setRetourne(boolean retourne) { this.retourne = retourne; }
    
    public boolean isProlonge() { return prolonge; }
    public void setProlonge(boolean prolonge) { this.prolonge = prolonge; }
    
    public double getAmendeCalculee() { return amendeCalculee; }
    public void setAmendeCalculee(double amendeCalculee) { 
        this.amendeCalculee = amendeCalculee; 
    }
    
    public String getRemarques() { return remarques; }
    public void setRemarques(String remarques) { this.remarques = remarques; }
}