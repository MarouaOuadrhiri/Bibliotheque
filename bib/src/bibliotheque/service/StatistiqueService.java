package bibliotheque.service;

import bibliotheque.model.*;
import java.util.*;
import java.util.stream.Collectors;
// Service responsable du calcul des statistiques de la bibliothèque
public class StatistiqueService {
     // Référence au service principal de la bibliothèque
    // Permet d'accéder au catalogue, aux adhérents et aux emprunts
    private BibliothequeService bibliotheque;
    // Constructeur : injection du service BibliothequeService
    // Cela permet de partager les mêmes données dans toute l’application
    public StatistiqueService(BibliothequeService bibliotheque) {
        this.bibliotheque = bibliotheque;
    }
     // TOP DES LIVRES EMPRUNTÉS
    // ==============================
    // Retourne une liste des livres les plus empruntés
    // Le paramètre "limite" définit combien de livres retourner
    
    public List<Livre> getTopLivresEmpruntes(int limite) {
        return bibliotheque.getCatalogue().stream()
        // Tri des livres selon le nombre d'emprunts (du plus grand au plus petit)
                .sorted((l1, l2) -> Integer.compare(l2.getNombreEmprunts(), l1.getNombreEmprunts()))
                // Limitation du résultat au nombre demandé
                .limit(limite)
                // Conversion du stream en liste
                .collect(Collectors.toList());
    }
    // ==============================
    // STATISTIQUES PAR TYPE DE LIVRE
    // ==============================
   //* Calcule le nombre de livres par type (Roman, Thèse, etc.) 
    public Map<String, Integer> getStatistiquesParType() {
        Map<String, Integer> stats = new HashMap<>();
        // Parcours de tous les livres du catalogue
        for (Livre livre : bibliotheque.getCatalogue()) {
            String type = livre.getType();
            // Incrémente le compteur pour chaque type
            stats.put(type, stats.getOrDefault(type, 0) + 1);
        }
        
        return stats;
    }
     // STATISTIQUES PAR GENRE (ROMANS)
    //Calcule le nombre de romans par genre (Policier, Fantasy, etc.)
    public Map<String, Integer> getStatistiquesParGenre() {
        Map<String, Integer> stats = new HashMap<>();
         // Parcours de tous les livres
        for (Livre livre : bibliotheque.getCatalogue()) {
              // Vérifie si le livre est un Roman
            if (livre instanceof Roman) {
                 // Cast obligatoire pour accéder aux méthodes spécifiques
                String genre = ((Roman) livre).getGenre();
                // Incrémente le compteur du genre
                stats.put(genre, stats.getOrDefault(genre, 0) + 1);
            }
        }
        
        return stats;
    }
  // Retourne le nombre total de livres dans la bibliothèque  
    public int getNombreTotalLivres() {
        return bibliotheque.getCatalogue().size();
    }
    // Retourne le nombre de livres disponibles (non empruntés)
    public int getNombreLivresDisponibles() {
        return (int) bibliotheque.getCatalogue().stream()
            // Filtre uniquement les livres disponibles
                .filter(Livre::isDisponible)
                .count();
    }
    // Calcule le nombre de livres empruntés
    // = Total - Disponibles
    public int getNombreLivresEmpruntes() {
        return getNombreTotalLivres() - getNombreLivresDisponibles();
    }
    // Retourne le nombre total d’adhérents
    public int getNombreAdherents() {
        return bibliotheque.getAdherents().size();
    }
     // Retourne le nombre d’emprunts actifs
    // (emprunts qui ne sont pas encore retournés)
    public int getNombreEmpruntsActifs() {
        return (int) bibliotheque.getEmprunts().stream()
        // Filtre les emprunts non retournés
                .filter(e -> !e.isRetourne())
                .count();
    }
    // Retourne le nombre total d’emprunts en retard
    public int getNombreEmpruntsEnRetard() {
        return bibliotheque.getEmpruntsEnRetard().size();
    }
    // ==============================
    // ADHÉRENTS AVEC RETARDS
    // ==============================
     // Retourne la liste des adhérents ayant au moins un emprunt en retard
    public List<Adherent> getAdherentsAvecRetards() {
         // Set pour éviter les doublons
        Set<Adherent> adherentsRetard = new HashSet<>();
        // Parcours des emprunts en retard
        for (Emprunt emprunt : bibliotheque.getEmpruntsEnRetard()) {
            adherentsRetard.add(emprunt.getAdherent());
        }
         // Conversion du Set en List
        return new ArrayList<>(adherentsRetard);
    }
     // ==============================
    // STATISTIQUES GLOBALES
    // ==============================
    //Regroupe les statistiques générales de la bibliothèque
    public Map<String, Object> getStatistiquesGenerales() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("Total livres", getNombreTotalLivres());
        stats.put("Livres disponibles", getNombreLivresDisponibles());
        stats.put("Livres empruntés", getNombreLivresEmpruntes());
        stats.put("Total adhérents", getNombreAdherents());
        stats.put("Emprunts actifs", getNombreEmpruntsActifs());
        stats.put("Emprunts en retard", getNombreEmpruntsEnRetard());
        
        return stats;
    }
    // ==============================
    // TAUX D’OCCUPATION
    // ==============================
    //Calcule le taux d'occupation de la bibliothèque
    public double getTauxOccupation() {
        int total = getNombreTotalLivres();
         // Évite une division par zéro
        if (total == 0) return 0.0;
          // Calcul du pourcentage
        return (double) getNombreLivresEmpruntes() / total * 100;
    }
}