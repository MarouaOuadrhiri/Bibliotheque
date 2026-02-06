package bibliotheque.service;

import bibliotheque.model.*;
import java.util.*;
import java.util.stream.Collectors;
//Service responsable de la RECHERCHE dans la bibliothèque
public class RechercheService {
    /**
     * Référence vers le service principal de la bibliothèque.
     * Permet d’accéder :
     * - au catalogue des livres
     * - à la liste des adhérents
     */
    private BibliothequeService bibliotheque;
    
    public RechercheService(BibliothequeService bibliotheque) {
        this.bibliotheque = bibliotheque;
    }
    // Recherche des livres par TITRE (recherche partielle, insensible à la casse)
    public List<Livre> rechercherParTitre(String titre) {
        if (titre == null || titre.trim().isEmpty()) {// Si aucun titre n’est saisi, on retourne tout le catalogue
            return bibliotheque.getCatalogue();
        }
        // Normalisation du texte (minuscules + suppression des espaces)
        String recherche = titre.toLowerCase().trim();
        // Filtrage avec Stream API
        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getTitre().toLowerCase().contains(recherche))
                .collect(Collectors.toList());
    }
        // Recherche des livres par AUTEUR
    public List<Livre> rechercherParAuteur(String auteur) {
        if (auteur == null || auteur.trim().isEmpty()) {//Si aucun auteur saisi → tous les livres
            return bibliotheque.getCatalogue();
        }
        
        String recherche = auteur.toLowerCase().trim();
        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getAuteur().toLowerCase().contains(recherche))
                .collect(Collectors.toList());
    }
    //Recherche des livres par ANNÉE DE PUBLICATION
    public List<Livre> rechercherParAnnee(Integer annee) {
        if (annee == null) {// Si l’année est null → aucun filtre
            return bibliotheque.getCatalogue();
        }
        
        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getAnneePublication() == annee)
                .collect(Collectors.toList());
    }
    //Recherche par TYPE de livre (Roman / Thèse)
    public List<Livre> rechercherParType(String type) {
        //// Si "Tous" ou vide → aucun filtrage
        if (type == null || type.trim().isEmpty() || type.equals("Tous")) {
            return bibliotheque.getCatalogue();
        }
        
        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.getType().equals(type))
                .collect(Collectors.toList());
    }
    //Recherche selon la DISPONIBILITÉ
    public List<Livre> rechercherParDisponibilite(Boolean disponible) {
        // Si aucun choix → tout le catalogue
        if (disponible == null) {
            return bibliotheque.getCatalogue();
        }
        
        return bibliotheque.getCatalogue().stream()
                .filter(l -> l.isDisponible() == disponible)
                .collect(Collectors.toList());
    }
    
    // RECHERCHE AVANCÉE MULTI-CRITÈRES
     /**
     * Recherche avancée combinant plusieurs critères.
     * 
     * Chaque critère est optionnel :
     * - s’il est null ou vide, il est ignoré
     * - les filtres sont appliqués progressivement
     */
    public List<Livre> rechercheAvancee(String titre, String auteur, 
                                        Integer annee, String type, 
                                        Boolean disponible) {
    // On commence avec tout le catalogue
        List<Livre> resultats = bibliotheque.getCatalogue();
     // Filtre par titre    
        if (titre != null && !titre.trim().isEmpty()) {
            String rechercheTitre = titre.toLowerCase().trim();
            resultats = resultats.stream()
                    .filter(l -> l.getTitre().toLowerCase().contains(rechercheTitre))
                    .collect(Collectors.toList());
        }
    // Filtre par auteur  
        if (auteur != null && !auteur.trim().isEmpty()) {
            String rechercheAuteur = auteur.toLowerCase().trim();
            resultats = resultats.stream()
                    .filter(l -> l.getAuteur().toLowerCase().contains(rechercheAuteur))
                    .collect(Collectors.toList());
        }
      // Filtre par année   
        if (annee != null) {
            resultats = resultats.stream()
                    .filter(l -> l.getAnneePublication() == annee)
                    .collect(Collectors.toList());
        }
      // Filtre par type
        if (type != null && !type.trim().isEmpty() && !type.equals("Tous")) {
            resultats = resultats.stream()
                    .filter(l -> l.getType().equals(type))
                    .collect(Collectors.toList());
        }
      // Filtre par disponibilité
        if (disponible != null) {
            resultats = resultats.stream()
                    .filter(l -> l.isDisponible() == disponible)
                    .collect(Collectors.toList());
        }
        
        return resultats; // Résultat final après tous les filtres
    }
    
    // Recherche d'adhérents
    //Recherche d’adhérents par nom, prénom ou email
    public List<Adherent> rechercherAdherent(String nom) {
        // Si aucun texte saisi → tous les adhérents
        if (nom == null || nom.trim().isEmpty()) {
            return bibliotheque.getAdherents();
        }
        
        String recherche = nom.toLowerCase().trim();
        return bibliotheque.getAdherents().stream()
                .filter(a -> a.getNom().toLowerCase().contains(recherche) ||
                           a.getPrenom().toLowerCase().contains(recherche) ||
                           a.getEmail().toLowerCase().contains(recherche))
                .collect(Collectors.toList());
    }
}