package bibliotheque.model;

import java.io.Serializable;
//Classe abstraite représentant un livre générique dans la bibliothèque
public abstract class Livre implements Serializable {
// Champ statique pour générer automatiquement un identifiant unique pour chaque livre
    private static int compteurId = 1;
 // Attributs
    private int id;     // Identifiant unique du livre
    private String titre;// Titre du livre
    private String auteur;// Auteur du livre
    private int anneePublication; // Année de publication
    private String isbn; // Code ISBN du livre
    private boolean disponible;// Disponibilité pour l'emprunt (true = disponible)
    private int nombreEmprunts;// Nombre total de fois que le livre a été emprunté
    private String emplacement; // Nouvelle propriété : rayon/étagère
    private double note; // Note moyenne sur 5
    private int nombreAvis; // Nombre d'avis
  // Constructeur principal   
    public Livre(String titre, String auteur, int anneePublication, String isbn) {
        this.id = compteurId++; // Attribution d'un ID unique
        this.titre = titre;
        this.auteur = auteur;
        this.anneePublication = anneePublication;
        this.isbn = isbn;
        this.disponible = true;// Livre disponible par défaut
        this.nombreEmprunts = 0; // Aucun emprunt initialement
        this.emplacement = "A-" + (id % 10); // Emplacement automatique (ex: A-1, A-2...)
        this.note = 0.0;  // Pas encore de note
        this.nombreAvis = 0; // Aucun avis pour l'instant
    }
    
    public abstract String getType();
    
    public void ajouterAvis(double nouvelleNote) {
        double totalActuel = note * nombreAvis;// Somme des notes existantes
        nombreAvis++; // Incrémentation du nombre d'avis
        note = (totalActuel + nouvelleNote) / nombreAvis;// Nouvelle moyenne
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; compteurId = Math.max(compteurId, id + 1); }
    
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    
    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }
    
    public int getAnneePublication() { return anneePublication; }
    public void setAnneePublication(int anneePublication) { 
        this.anneePublication = anneePublication; 
    }
    
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    
    public int getNombreEmprunts() { return nombreEmprunts; }
    public void incrementerEmprunts() { this.nombreEmprunts++; }
    
    public String getEmplacement() { return emplacement; }
    public void setEmplacement(String emplacement) { this.emplacement = emplacement; }
    
    public double getNote() { return note; }
    public void setNote(double note) { this.note = note; }
    
    public int getNombreAvis() { return nombreAvis; }
    public void setNombreAvis(int nombreAvis) { this.nombreAvis = nombreAvis; }
    // * Représentation textuelle du livre.
    // * Affiche le titre, l'auteur et l'année de publication.
    @Override
    public String toString() {
        return titre + " - " + auteur + " (" + anneePublication + ")";
    }
}