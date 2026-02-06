package bibliotheque.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
//Classe représentant un adhérent de la bibliothèque
public class Adherent implements Serializable {
 // ATTRIBUTS
 //Compteur pour générer automatiquement des IDs uniques pour chaque adhérent 
    private static int compteurId = 1;
    
    private int id;// ID unique de l'adhérent
    private String nom; // Nom de l'adhérent
    private String prenom;// Prénom de l'adhérent
    private String email;// Email de contact
    private String telephone; // Numéro de téléphone (optionnel)
    private String adresse;// Adresse physique (optionnel)
    private LocalDate dateInscription;// Date d'inscription à la bibliothèque
    private String typeAbonnement;  // Type d'abonnement : Standard, Premium, VIP
    private boolean actif;// Statut actif/inactif (peut être utilisé pour suspendre un adhérent)
    private double soldeAmendes;// Somme due pour les retards
    private List<Emprunt> emprunts;// Liste des emprunts effectués par l'adhérent

// CONSTRUCTEUR
    public Adherent(String nom, String prenom, String email) {
        this.id = compteurId++; // Génération automatique de l'ID
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = "";// Champ vide par défaut
        this.adresse = "";// Champ vide par défaut
        this.dateInscription = LocalDate.now();
        this.typeAbonnement = "Standard"; // Abonnement par défaut
        this.actif = true;
        this.soldeAmendes = 0.0;
        this.emprunts = new ArrayList<>();// Liste vide au départ
    }
    //* Ajoute un emprunt à la liste des emprunts de l'adhérent
    public void ajouterEmprunt(Emprunt emprunt) {
        emprunts.add(emprunt);
    }
    // Retire un emprunt de la liste des emprunts
    public void retirerEmprunt(Emprunt emprunt) {
        emprunts.remove(emprunt);
    }
    
    public List<Emprunt> getEmpruntsActifs() {
        List<Emprunt> actifs = new ArrayList<>();
        for (Emprunt e : emprunts) {
            if (!e.isRetourne()) {
                actifs.add(e);
            }
        }
        return actifs;
    }
    
    public int getNombreEmpruntsActifs() {
        return getEmpruntsActifs().size();
    }
    
    public int getLimiteEmprunts() {
        switch (typeAbonnement) {
            case "Premium": return 10;
            case "VIP": return 20;
            default: return 5;
        }
    }
    
    public void ajouterAmende(double montant) {
        this.soldeAmendes += montant;
    }
    
    public void payerAmende(double montant) {
        this.soldeAmendes = Math.max(0, this.soldeAmendes - montant);
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; compteurId = Math.max(compteurId, id + 1); }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    
    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { 
        this.dateInscription = dateInscription; 
    }
    
    public String getTypeAbonnement() { return typeAbonnement; }
    public void setTypeAbonnement(String typeAbonnement) { 
        this.typeAbonnement = typeAbonnement; 
    }
    
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    
    public double getSoldeAmendes() { return soldeAmendes; }
    public void setSoldeAmendes(double soldeAmendes) { this.soldeAmendes = soldeAmendes; }
    
    public List<Emprunt> getEmprunts() { return emprunts; }
    
    @Override
    public String toString() {
        return nom + " " + prenom + " (" + email + ")";
    }
}