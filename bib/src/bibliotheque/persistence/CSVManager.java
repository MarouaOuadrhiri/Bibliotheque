package bibliotheque.persistence;

import bibliotheque.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CSVManager {

    // =====================================================
    // MÉTHODES POUR SAUVEGARDER ET CHARGER LES LIVRES
    // =====================================================

    /**
     * Sauvegarde la liste de livres dans un fichier CSV
     * Chaque type de livre (Roman ou Thèse) a ses champs supplémentaires
     */
    public static void sauvegarderLivres(List<Livre> livres, String fichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {
            // Écrire l'en-tête du CSV
            writer.println("id,type,titre,auteur,annee,isbn,disponible,emprunts,emplacement,note,nombreAvis,info_supplementaire");

            // Parcourir chaque livre
            for (Livre livre : livres) {
                StringBuilder ligne = new StringBuilder();
                ligne.append(livre.getId()).append(",");
                ligne.append(livre.getType()).append(",");
                ligne.append(echapper(livre.getTitre())).append(",");
                ligne.append(echapper(livre.getAuteur())).append(",");
                ligne.append(livre.getAnneePublication()).append(",");
                ligne.append(livre.getIsbn()).append(",");
                ligne.append(livre.isDisponible()).append(",");
                ligne.append(livre.getNombreEmprunts()).append(",");
                ligne.append(livre.getEmplacement()).append(",");
                ligne.append(livre.getNote()).append(",");
                ligne.append(livre.getNombreAvis()).append(",");

                // Champs spécifiques selon le type de livre
                if (livre instanceof Roman) {
                    Roman roman = (Roman) livre;
                    ligne.append(roman.getGenre()).append("|").append(roman.getNombrePages());
                } else if (livre instanceof These) {
                    These these = (These) livre;
                    ligne.append(these.getDomaine()).append("|")
                         .append(these.getUniversite()).append("|")
                         .append(these.getDirecteurThese());
                }

                writer.println(ligne.toString()); // Écrire la ligne dans le fichier
            }
        }
    }

    /**
     * Charge les livres depuis un fichier CSV
     * Reconstruit les objets Roman et Thèse selon le type
     */
    public static List<Livre> chargerLivres(String fichier) throws IOException {
        List<Livre> livres = new ArrayList<>();
        File file = new File(fichier);

        if (!file.exists()) { // Si le fichier n'existe pas, retourner une liste vide
            return livres;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {
            reader.readLine(); // Ignorer l'en-tête

            String ligne;
            while ((ligne = reader.readLine()) != null) {
                String[] parts = ligne.split(",", -1); // -1 pour garder les valeurs vides

                if (parts.length >= 12) {
                    int id = Integer.parseInt(parts[0]);
                    String type = parts[1];
                    String titre = desechapper(parts[2]);
                    String auteur = desechapper(parts[3]);
                    int annee = Integer.parseInt(parts[4]);
                    String isbn = parts[5];
                    boolean disponible = Boolean.parseBoolean(parts[6]);
                    int emprunts = Integer.parseInt(parts[7]);
                    String emplacement = parts[8];
                    double note = Double.parseDouble(parts[9]);
                    int nombreAvis = Integer.parseInt(parts[10]);
                    String[] infos = parts[11].split("\\|"); // Champs spécifiques séparés par '|'

                    Livre livre;
                    if (type.equals("Roman") && infos.length >= 2) {
                        livre = new Roman(titre, auteur, annee, isbn,
                                          infos[0], Integer.parseInt(infos[1]));
                    } else if (type.equals("Thèse") && infos.length >= 3) {
                        livre = new These(titre, auteur, annee, isbn,
                                          infos[0], infos[1], infos[2]);
                    } else {
                        continue; // Ignorer si format invalide
                    }

                    // Remplir les attributs communs
                    livre.setId(id);
                    livre.setDisponible(disponible);
                    livre.setEmplacement(emplacement);
                    livre.setNote(note);
                    livre.setNombreAvis(nombreAvis);
                    for (int i = 0; i < emprunts; i++) {
                        livre.incrementerEmprunts();
                    }

                    livres.add(livre); // Ajouter à la liste finale
                }
            }
        }

        return livres;
    }

    // =====================================================
    // MÉTHODES POUR SAUVEGARDER ET CHARGER LES ADHÉRENTS
    // =====================================================

    public static void sauvegarderAdherents(List<Adherent> adherents, String fichier) throws IOException {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {

            // En-tête CSV
            writer.println("id,nom,prenom,email,telephone,adresse,dateInscription,typeAbonnement,actif,soldeAmendes");

            // Parcourir chaque adhérent et écrire ses données
            for (Adherent a : adherents) {
                writer.printf(Locale.US,
                        "%d,%s,%s,%s,%s,%s,%s,%s,%s,%.2f%n",
                        a.getId(),
                        echapper(a.getNom()),              // FIXE: escapeCsv() → echapper()
                        echapper(a.getPrenom()),           // FIXE: escapeCsv() → echapper()
                        echapper(a.getEmail()),            // FIXE: escapeCsv() → echapper()
                        echapper(a.getTelephone()),        // FIXE: escapeCsv() → echapper()
                        echapper(a.getAdresse()),          // FIXE: escapeCsv() → echapper()
                        a.getDateInscription() != null ? a.getDateInscription().format(formatter) : "",
                        echapper(String.valueOf(a.getTypeAbonnement())),  // FIXE: escapeCsv() → echapper()
                        a.isActif(),
                        a.getSoldeAmendes()
                );
            }
        }
    }

    /**
     * Charge les adhérents depuis un fichier CSV
     */
    public static List<Adherent> chargerAdherents(String fichier) throws IOException {
        List<Adherent> adherents = new ArrayList<>();
        File file = new File(fichier);

        if (!file.exists()) {
            return adherents;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fichier), StandardCharsets.UTF_8))) {
            reader.readLine(); // Ignorer l'en-tête

            String ligne;
            while ((ligne = reader.readLine()) != null) {
                // FIXE: Utiliser parseCsvLine au lieu de split simple
                String[] parts = parseCsvLine(ligne);

                if (parts.length >= 10) {
                    int id = Integer.parseInt(parts[0]);
                    String nom = desechapper(parts[1]);
                    String prenom = desechapper(parts[2]);
                    String email = desechapper(parts[3]);
                    String telephone = desechapper(parts[4]);
                    String adresse = desechapper(parts[5]);
                    LocalDate dateInscription = parts[6].isEmpty() ? LocalDate.now() : LocalDate.parse(parts[6]);
                    String typeAbonnement = desechapper(parts[7]);
                    boolean actif = Boolean.parseBoolean(parts[8]);
                    double soldeAmendes = Double.parseDouble(parts[9]);

                    // Créer objet Adherent et remplir les champs
                    Adherent adherent = new Adherent(nom, prenom, email);
                    adherent.setId(id);
                    adherent.setTelephone(telephone);
                    adherent.setAdresse(adresse);
                    adherent.setDateInscription(dateInscription);
                    adherent.setTypeAbonnement(typeAbonnement);
                    adherent.setActif(actif);
                    adherent.setSoldeAmendes(soldeAmendes);

                    adherents.add(adherent);
                }
            }
        }

        return adherents;
    }

    // =====================================================
    // MÉTHODES POUR SAUVEGARDER ET CHARGER LES EMPRUNTS
    // =====================================================

    /**
     * Sauvegarde les emprunts dans un fichier CSV
     */
    public static void sauvegarderEmprunts(List<Emprunt> emprunts, String fichier) throws IOException {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {

            writer.println("id,idAdherent,idLivre,dateEmprunt,dateRetourPrevue,dateRetourEffective,retourne,prolonge,amendeCalculee,remarques");

            for (Emprunt emprunt : emprunts) {
                writer.printf(Locale.US,
                        "%d,%d,%d,%s,%s,%s,%s,%s,%.2f,%s%n",
                        emprunt.getId(),
                        emprunt.getAdherent().getId(),
                        emprunt.getLivre().getId(),
                        emprunt.getDateEmprunt().format(formatter),
                        emprunt.getDateRetourPrevue().format(formatter),
                        emprunt.getDateRetourEffective() != null ?
                                emprunt.getDateRetourEffective().format(formatter) : "",
                        emprunt.isRetourne(),
                        emprunt.isProlonge(),
                        emprunt.getAmendeCalculee(),
                        echapper(emprunt.getRemarques())  // FIXE: escapeCsv() → echapper()
                );
            }
        }
    }

    /**
     * Charge les emprunts depuis un CSV et associe les livres et adhérents
     */
    public static List<Emprunt> chargerEmprunts(String fichier,
                                                 List<Adherent> adherents,
                                                 List<Livre> livres) throws IOException {
        List<Emprunt> emprunts = new ArrayList<>();
        File file = new File(fichier);

        if (!file.exists()) {
            return emprunts;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fichier), StandardCharsets.UTF_8))) {
            reader.readLine(); // Ignorer l'en-tête

            String ligne;
            while ((ligne = reader.readLine()) != null) {
                // FIXE: Utiliser parseCsvLine au lieu de split simple
                String[] parts = parseCsvLine(ligne);

                if (parts.length >= 10) {
                    try {
                        int id = Integer.parseInt(parts[0]);
                        int idAdherent = Integer.parseInt(parts[1]);
                        int idLivre = Integer.parseInt(parts[2]);
                        LocalDate dateEmprunt = LocalDate.parse(parts[3]);
                        LocalDate dateRetourPrevue = LocalDate.parse(parts[4]);
                        LocalDate dateRetourEffective = parts[5].isEmpty() ? null : LocalDate.parse(parts[5]);
                        boolean retourne = Boolean.parseBoolean(parts[6]);
                        boolean prolonge = Boolean.parseBoolean(parts[7]);
                        double amendeCalculee = Double.parseDouble(parts[8]);
                        String remarques = desechapper(parts[9]);

                        // Associer l'adhérent
                        Adherent adherent = adherents.stream()
                                .filter(a -> a.getId() == idAdherent)
                                .findFirst()
                                .orElse(null);

                        // Associer le livre
                        Livre livre = livres.stream()
                                .filter(l -> l.getId() == idLivre)
                                .findFirst()
                                .orElse(null);

                        if (adherent != null && livre != null) {
                            Emprunt emprunt = new Emprunt(adherent, livre);
                            emprunt.setId(id);
                            emprunt.setDateEmprunt(dateEmprunt);
                            emprunt.setDateRetourPrevue(dateRetourPrevue);
                            emprunt.setDateRetourEffective(dateRetourEffective);
                            emprunt.setRetourne(retourne);
                            emprunt.setProlonge(prolonge);
                            emprunt.setAmendeCalculee(amendeCalculee);
                            emprunt.setRemarques(remarques);

                            // Mettre à jour la disponibilité du livre
                            if (!retourne) {
                                livre.setDisponible(false);
                            }

                            // Ajouter l'emprunt à l'adhérent
                            adherent.ajouterEmprunt(emprunt);

                            emprunts.add(emprunt);
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur lors du chargement de l'emprunt: " + e.getMessage());
                    }
                }
            }
        }

        return emprunts;
    }

    // =====================================================
    // MÉTHODES UTILITAIRES POUR ÉCHAPPER / DÉÉCHAPPER LES CHAMPS CSV
    // =====================================================

    /**
     * Échappe les virgules et guillemets pour un champ CSV
     */
    private static String echapper(String texte) {
        if (texte == null) return "";
        if (texte.contains(",") || texte.contains("\"") || texte.contains("\n")) {
            return "\"" + texte.replace("\"", "\"\"") + "\"";
        }
        return texte;
    }

    /**
     * Déséchappe un champ CSV pour retrouver la valeur originale
     */
    private static String desechapper(String texte) {
        if (texte == null || texte.isEmpty()) return "";
        if (texte.startsWith("\"") && texte.endsWith("\"")) {
            return texte.substring(1, texte.length() - 1).replace("\"\"", "\"");
        }
        return texte;
    }

    /**
     * Parse une ligne CSV en tenant compte des guillemets
     * Gère correctement les virgules à l'intérieur des champs entre guillemets
     */
    private static String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean insideQuotes = false;
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                // Vérifier si c'est un guillemet échappé ("")
                if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    currentField.append('"');
                    i++; // Skip le prochain guillemet
                } else {
                    // Toggle l'état insideQuotes
                    insideQuotes = !insideQuotes;
                    currentField.append(c);
                }
            } else if (c == ',' && !insideQuotes) {
                // Fin du champ
                result.add(currentField.toString());
                currentField = new StringBuilder();
            } else {
                currentField.append(c);
            }
        }
        
        // Ajouter le dernier champ
        result.add(currentField.toString());
        
        return result.toArray(new String[0]);
    }
}