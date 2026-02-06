package bibliotheque.service;

import bibliotheque.exception.*;
import bibliotheque.model.*;
import java.util.*;
//Classe service pour gérer la bibliothèque

public class BibliothequeService {
    // LISTES PRINCIPALES
    private List<Livre> catalogue;// Liste de tous les livres présents dans la bibliothèque 
    private List<Adherent> adherents;//Liste de tous les adhérents inscrits à la bibliothèque 
    private List<Emprunt> emprunts;// Liste de tous les emprunts effectués
    // CONSTRUCTEUR
    //Initialise les listes vides au démarrage du service 
    public BibliothequeService() {
        this.catalogue = new ArrayList<>();
        this.adherents = new ArrayList<>();
        this.emprunts = new ArrayList<>();
    }
    
    // Gestion du catalogue
    public void ajouterLivre(Livre livre) { // Ajoute un livre unique au catalogue 
        catalogue.add(livre);
    }
    /** Ajoute plusieurs livres d’un coup */
    public void ajouterLivres(List<Livre> livres) {
        catalogue.addAll(livres);
    }
    /** Supprime un livre en fonction de son ID */
    public void supprimerLivre(int idLivre) {
        catalogue.removeIf(l -> l.getId() == idLivre);
    }
     /** Recherche un livre par son ID, retourne null si non trouvé */
    public Livre getLivreParId(int id) {
        return catalogue.stream()
                .filter(l -> l.getId() == id)
                .findFirst()
                .orElse(null);
    }
    
    // Gestion des adhérents
     /** Ajoute un adhérent unique */
    public void ajouterAdherent(Adherent adherent) {
        adherents.add(adherent);
    }
    /** Ajoute plusieurs adhérents d’un coup */
    public void ajouterAdherents(List<Adherent> nouveauxAdherents) {
        adherents.addAll(nouveauxAdherents);
    }
    /**
     * Supprime un adhérent par ID
     * - Vérifie d'abord s'il existe, sinon lève une exception
     * - Empêche la suppression si l’adhérent a des emprunts actifs
     * @throws AdherentInexistantException si l'adhérent n'existe pas
     * @throws IllegalStateException si des emprunts actifs existent
     */
    public void supprimerAdherent(int idAdherent) throws AdherentInexistantException {
        Adherent adherent = getAdherentParId(idAdherent);
        if (adherent == null) {
            throw new AdherentInexistantException("Adhérent introuvable avec l'ID: " + idAdherent);
        }
        
        if (adherent.getNombreEmpruntsActifs() > 0) {
            throw new IllegalStateException("Impossible de supprimer un adhérent avec des emprunts actifs");
        }
        
        adherents.removeIf(a -> a.getId() == idAdherent);
    }
    /** Recherche un adhérent par son ID, retourne null si non trouvé */
    public Adherent getAdherentParId(int id) {
        return adherents.stream()
                .filter(a -> a.getId() == id)
                .findFirst()
                .orElse(null);
    }
    
    // Gestion des emprunts
      /**
     * Permet à un adhérent d’emprunter un livre
     * - Vérifie que l'adhérent existe
     * - Vérifie que le livre existe et est disponible
     * - Vérifie que l'adhérent n’a pas dépassé sa limite d’emprunts
     * - Crée l’emprunt, met le livre comme indisponible, ajoute à l’adhérent et à la liste des emprunts
     */
    public Emprunt emprunterLivre(int idAdherent, int idLivre) 
            throws AdherentInexistantException, LivreIndisponibleException {
        
        Adherent adherent = getAdherentParId(idAdherent);
        if (adherent == null) {
            throw new AdherentInexistantException("Adhérent introuvable avec l'ID: " + idAdherent);
        }
        
        Livre livre = getLivreParId(idLivre);
        if (livre == null || !livre.isDisponible()) {
            throw new LivreIndisponibleException("Le livre n'est pas disponible");
        }
        
        if (adherent.getNombreEmpruntsActifs() >= adherent.getLimiteEmprunts()) {
            throw new LivreIndisponibleException("L'adhérent a atteint le nombre maximum d'emprunts");
        }
        
        Emprunt emprunt = new Emprunt(adherent, livre);
        livre.setDisponible(false); // Le livre devient indisponible
        livre.incrementerEmprunts();// Compteur d’emprunts du livre
        adherent.ajouterEmprunt(emprunt);// Ajout à l'adhérent
        emprunts.add(emprunt);// Ajout à la liste globale
        
        return emprunt;
    }
     /**
     * Retourne un livre via son emprunt
     * - Met à jour l’état du livre et de l’emprunt
     * - Retire l’emprunt de la liste de l’adhérent
     */
    
    public void retournerLivre(int idEmprunt) {
        Emprunt emprunt = emprunts.stream()
                .filter(e -> e.getId() == idEmprunt && !e.isRetourne())
                .findFirst()
                .orElse(null);
        
        if (emprunt != null) {
            emprunt.effectuerRetour();
            emprunt.getAdherent().retirerEmprunt(emprunt);
        }
    }
    /**
     * Retourne la liste des emprunts actuellement en retard
     */
    
    public List<Emprunt> getEmpruntsEnRetard() {
        List<Emprunt> enRetard = new ArrayList<>();
        for (Emprunt e : emprunts) {
            if (!e.isRetourne() && e.estEnRetard()) {
                enRetard.add(e);
            }
        }
        return enRetard;
    }
    
    // NOUVELLES MÉTHODES pour la persistance
    /** Ajoute plusieurs emprunts en une seule fois (ex: depuis CSV ou test) */
    public void ajouterEmprunts(List<Emprunt> nouveauxEmprunts) {
        emprunts.addAll(nouveauxEmprunts);
    }
     /** Vide la liste des emprunts */
    public void viderEmprunts() {
        emprunts.clear();
    }
    
    // Getters
    public List<Livre> getCatalogue() { return new ArrayList<>(catalogue); }
    public List<Adherent> getAdherents() { return new ArrayList<>(adherents); }
    public List<Emprunt> getEmprunts() { return new ArrayList<>(emprunts); }
    
    public void viderCatalogue() { catalogue.clear(); }
    public void viderAdherents() { adherents.clear(); }
}
