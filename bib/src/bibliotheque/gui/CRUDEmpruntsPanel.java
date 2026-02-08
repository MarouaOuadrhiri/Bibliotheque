package bibliotheque.gui;

import bibliotheque.exception.*;
import bibliotheque.model.*;
import bibliotheque.service.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUDEmpruntsPanel - VERSION ULTRA MODERNE & PROFESSIONNELLE
 * Interface élégante pour la gestion complète des emprunts
 * 
 * Cette classe représente le panneau principal de gestion des emprunts dans l'application
 * de bibliothèque. Elle fournit une interface graphique moderne pour gérer le cycle complet
 * des emprunts de livres.
 * 
 * Fonctionnalités principales :
 * - Affichage de la liste des emprunts dans un tableau stylisé
 * - Filtrage des emprunts selon différents critères (En cours, Terminés, En retard, etc.)
 * - Création de nouveaux emprunts
 * - Retour de livres empruntés
 * - Prolongation d'emprunts
 * - Affichage des détails complets d'un emprunt
 * - Calcul et affichage automatique des amendes en cas de retard
 * - Affichage de statistiques en temps réel
 * - Visualisation des adhérents et livres disponibles
 */
public class CRUDEmpruntsPanel extends JPanel {
    // ═══════════════════════════════════════════════════════════
    // ATTRIBUTS DE LA CLASSE
    // ═══════════════════════════════════════════════════════════
    
    /** Service principal pour gérer toutes les opérations de la bibliothèque */
    private BibliothequeService bibliothequeService;
    
    /** Composant JTable pour afficher la liste des emprunts sous forme de tableau */
    private JTable table;
    
    /** Modèle de données du tableau, gère les lignes et colonnes des emprunts */
    private DefaultTableModel tableModel;
    
    /** Liste déroulante pour filtrer les emprunts (Tous, En cours, Terminés, etc.) */
    private JComboBox<String> cmbFiltre;
    
    /** Label affichant le nombre total d'emprunts */
    private JLabel lblTotal;
    
    /** Label affichant le nombre d'emprunts en cours (non retournés) */
    private JLabel lblEnCours;
    
    /** Label affichant le nombre d'emprunts en retard */
    private JLabel lblRetards;
    
    // ═══════════════════════════════════════════════════════════
    // PALETTE DE COULEURS PROFESSIONNELLE
    // Ces constantes définissent le thème visuel cohérent de l'application
    // ═══════════════════════════════════════════════════════════
    
    /** Couleur principale (violet/indigo) - utilisée pour les éléments principaux et l'en-tête */
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229);
    
    /** Couleur secondaire (rose) - utilisée pour les actions secondaires comme Annuler */
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153);
    
    /** Couleur de succès (vert) - pour les retours de livres et validations */
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    
    /** Couleur de danger (rouge) - pour les retards et alertes critiques */
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    
    /** Couleur d'avertissement (orange) - pour les amendes et prolongations */
    private static final Color WARNING_COLOR = new Color(245, 158, 11);
    
    /** Couleur d'information (bleu) - pour les actions informatives et détails */
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    
    /** Couleur turquoise - utilisée pour les emprunts en cours */
    private static final Color TEAL_COLOR = new Color(20, 184, 166);
    
    /** Couleur de fond générale de l'application (gris très clair) */
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    
    /** Couleur de fond des cartes et panneaux (blanc pur) */
    private static final Color CARD_BG = Color.WHITE;
    
    /** Couleur des bordures (gris clair) pour séparer les sections */
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    
    /** Couleur du texte principal (gris très foncé, presque noir) */
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    
    /** Couleur du texte secondaire/atténué (gris moyen) pour les sous-titres */
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    
    // ═══════════════════════════════════════════════════════════
    // CONSTRUCTEUR
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Constructeur de la classe CRUDEmpruntsPanel.
     * Initialise le panneau avec le service nécessaire et configure l'interface utilisateur.
     * 
     * @param bibliothequeService Service principal pour gérer les emprunts et accéder aux données
     */
    public CRUDEmpruntsPanel(BibliothequeService bibliothequeService) {
        // Stockage de la référence du service pour utilisation dans toutes les méthodes
        this.bibliothequeService = bibliothequeService;
        
        // Application du thème visuel natif du système d'exploitation
        // Cela permet à l'application de s'intégrer visuellement avec l'OS (Windows, Mac, Linux)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // En cas d'erreur lors de l'application du thème, afficher l'erreur dans la console
            e.printStackTrace();
        }
        
        // Appel de la méthode qui construit toute l'interface graphique du panneau
        initUI();
    }
    
    // ═══════════════════════════════════════════════════════════
    // MÉTHODES UTILITAIRES POUR DESIGN MODERNE
    // Ces méthodes créent des composants graphiques réutilisables avec un style cohérent
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Crée un bouton moderne avec un style personnalisé et des effets interactifs.
     * Le bouton possède des coins arrondis, des effets de survol et une apparence professionnelle.
     * 
     * @param text Texte à afficher sur le bouton (peut inclure des émojis Unicode)
     * @param bgColor Couleur de fond du bouton
     * @return Un JButton stylisé avec effets de survol (hover), pression et relâchement
     */
    private JButton createModernButton(String text, Color bgColor) {
        // Création du bouton avec le texte fourni
        JButton button = new JButton(text);
        
        // Configuration de la police : Segoe UI Emoji pour supporter les émojis, taille 13
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        // Note : ligne commentée qui serait une alternative en gras
        // button.setFont(new Font("Segoe UI ", Font.BOLD, 13));
        
        // Texte blanc pour un bon contraste avec les couleurs de fond vives
        button.setForeground(Color.WHITE);
        
        // Application de la couleur de fond personnalisée
        button.setBackground(bgColor);
        
        // Désactivation du rectangle de focus (aspect plus moderne et épuré)
        button.setFocusPainted(false);
        
        // Curseur en forme de main au survol pour indiquer que le bouton est cliquable
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Configuration de l'affichage : activer le remplissage et désactiver les bordures natives
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setOpaque(true);
        
        // Marges internes pour un bouton plus grand et plus lisible (padding)
        button.setMargin(new Insets(10, 24, 10, 24));
        button.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        
        // Ajout d'un écouteur de souris pour créer des effets visuels interactifs
        button.addMouseListener(new MouseAdapter() {
            // Stockage de la couleur originale pour pouvoir la restaurer après les effets
            Color original = bgColor;
            
            /**
             * Lorsque la souris entre sur le bouton (hover), éclaircir la couleur de fond
             * pour donner un feedback visuel à l'utilisateur
             */
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(brighten(bgColor, 0.15f)); // Éclaircir de 15%
            }
            
            /**
             * Lorsque la souris quitte le bouton, restaurer la couleur originale
             */
            public void mouseExited(MouseEvent evt) {
                button.setBackground(original);
            }
            
            /**
             * Lorsque le bouton est pressé (clic maintenu), assombrir légèrement la couleur
             * pour simuler un enfoncement visuel
             */
            public void mousePressed(MouseEvent evt) {
                button.setBackground(darken(bgColor, 0.1f)); // Assombrir de 10%
            }
            
            /**
             * Lorsque le bouton est relâché après un clic, revenir à la couleur éclaircie du survol
             */
            public void mouseReleased(MouseEvent evt) {
                button.setBackground(brighten(bgColor, 0.15f));
            }
        });
        
        return button;
    }
    
    /**
     * Applique un style moderne à une ComboBox (liste déroulante).
     * Assure la cohérence visuelle avec les autres composants de l'interface.
     * 
     * @param combo La ComboBox à styliser
     */
    private void styleComboBox(JComboBox<?> combo) {
        // Police moderne et claire
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Fond blanc comme les cartes pour cohérence visuelle
        combo.setBackground(CARD_BG);
        
        // Bordure composée : ligne externe grise + marges internes (padding)
        combo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),  // Bordure externe de 1px
            BorderFactory.createEmptyBorder(8, 12, 8, 12)     // Padding : 8px vertical, 12px horizontal
        ));
    }
    
    /**
     * Crée un label (étiquette) moderne avec un style cohérent.
     * Utilisé pour les labels de formulaires et descriptions.
     * 
     * @param text Texte à afficher dans le label
     * @return Un JLabel stylisé avec police et couleur appropriées
     */
    private JLabel createModernLabel(String text) {
        JLabel label = new JLabel(text);
        
        // Police moderne et légère
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Couleur de texte foncée pour un bon contraste
        label.setForeground(TEXT_DARK);
        
        return label;
    }
    
    /**
     * Crée un champ de texte moderne avec bordures et effets de focus.
     * Le champ change d'apparence lorsqu'il est actif (focus) pour indiquer à l'utilisateur
     * où il saisit ses données.
     * 
     * @param columns Nombre de colonnes (largeur approximative du champ)
     * @return Un JTextField stylisé avec effets de focus
     */
    private JTextField createModernTextField(int columns) {
        // Création du champ de texte avec le nombre de colonnes spécifié
        JTextField field = new JTextField(columns);
        
        // Police moderne
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Bordure composée : ligne externe + marges internes pour l'espacement du texte
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),    // Bordure grise de 1px
            BorderFactory.createEmptyBorder(10, 14, 10, 14)     // Padding interne
        ));
        
        // Ajout d'un écouteur de focus pour changer la bordure quand le champ est actif
        field.addFocusListener(new FocusAdapter() {
            /**
             * Quand le champ reçoit le focus (utilisateur clique dedans ou Tab),
             * changer la bordure en couleur primaire pour indiquer qu'il est actif
             */
            public void focusGained(FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),   // Bordure bleue épaisse (2px)
                    BorderFactory.createEmptyBorder(9, 13, 9, 13)       // Padding ajusté (-1px)
                ));
            }
            
            /**
             * Quand le champ perd le focus (utilisateur clique ailleurs),
             * revenir à la bordure grise normale
             */
            public void focusLost(FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
        });
        
        return field;
    }
    
    /**
     * Éclaircit une couleur d'un certain facteur en la rapprochant du blanc.
     * Utilisé pour les effets de survol des boutons et badges.
     * 
     * Algorithme : pour chaque composante RGB, on calcule :
     * nouvelleValeur = ancienneValeur + (255 - ancienneValeur) × facteur
     * 
     * @param color Couleur de base à éclaircir
     * @param factor Facteur d'éclaircissement (0.0 = aucun changement, 1.0 = blanc pur)
     * @return Nouvelle couleur éclaircie
     */
    private Color brighten(Color color, float factor) {
        // Calcul de chaque composante RGB en se rapprochant du blanc (255)
        int r = Math.min(255, (int)(color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int)(color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int)(color.getBlue() + (255 - color.getBlue()) * factor));
        
        return new Color(r, g, b);
    }
    
    /**
     * Assombrit une couleur d'un certain facteur en la rapprochant du noir.
     * Utilisé pour les effets de pression des boutons.
     * 
     * Algorithme : pour chaque composante RGB, on calcule :
     * nouvelleValeur = ancienneValeur × (1 - facteur)
     * 
     * @param color Couleur de base à assombrir
     * @param factor Facteur d'assombrissement (0.0 = aucun changement, 1.0 = noir pur)
     * @return Nouvelle couleur assombrie
     */
    private Color darken(Color color, float factor) {
        // Calcul de chaque composante RGB en se rapprochant du noir (0)
        int r = Math.max(0, (int)(color.getRed() * (1 - factor)));
        int g = Math.max(0, (int)(color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int)(color.getBlue() * (1 - factor)));
        
        return new Color(r, g, b);
    }
    
    // ═══════════════════════════════════════════════════════════
    // INITIALISATION UI MODERNE
    // Méthode principale qui construit toute l'interface graphique du panneau
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Initialise et construit toute l'interface utilisateur du panneau des emprunts.
     * Cette méthode crée tous les composants visuels : en-tête, filtres, table, boutons d'action, etc.
     * L'interface est organisée en plusieurs sections pour une meilleure lisibilité.
     */
    private void initUI() {
        // Configuration du layout principal : BorderLayout avec espacement de 15px
        setLayout(new BorderLayout(15, 15));
        
        // Marges externes du panneau : 20px de chaque côté pour aérer l'interface
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Couleur de fond générale (gris très clair)
        setBackground(BACKGROUND_COLOR);
        
        // ═══════════════════════════════════════════════════════════
        // SECTION HEADER (En-tête avec titre et statistiques)
        // ═══════════════════════════════════════════════════════════
        
        // Panneau d'en-tête avec BorderLayout pour séparer titre (gauche) et stats (droite)
        JPanel headerPanel = new JPanel(new BorderLayout(15, 15));
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0)); // Marge basse de 20px
        
        // Panneau pour le titre et sous-titre (empilés verticalement)
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS)); // Empilage vertical
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        // Titre principal avec émoji pour une touche moderne
        JLabel titleLabel = new JLabel("📋 Gestion des Emprunts");
        titleLabel.setFont(new Font("Segoe UI emoji", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT); // Alignement à gauche
        
        // Sous-titre descriptif en police plus petite et couleur atténuée
        JLabel subtitleLabel = new JLabel("Suivez vos prêts et retours de livres");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        // Ajout du titre et sous-titre au panneau avec espacement vertical
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5)); // Espace de 5px entre titre et sous-titre
        titlePanel.add(subtitleLabel);
        
        // ═══════════════════════════════════════════════════════════
        // BADGES STATISTIQUES (côté droit de l'en-tête)
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les badges de statistiques, alignés à droite
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setBackground(BACKGROUND_COLOR);
        
        // Création des trois badges de statistiques avec différentes couleurs
        lblTotal = createStatBadge("Total", "0", PRIMARY_COLOR);        // Badge total (violet)
        lblEnCours = createStatBadge("En cours", "0", TEAL_COLOR);      // Badge en cours (turquoise)
        lblRetards = createStatBadge("Retards", "0", DANGER_COLOR);     // Badge retards (rouge)
        
        // Ajout des badges au panneau de statistiques
        statsPanel.add(lblTotal);
        statsPanel.add(lblEnCours);
        statsPanel.add(lblRetards);
        
        // Assemblage de l'en-tête : titre à gauche, statistiques à droite
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(statsPanel, BorderLayout.EAST);
        
        // Ajout de l'en-tête complet en haut du panneau principal
        add(headerPanel, BorderLayout.NORTH);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU DE FILTRES
        // Permet de filtrer les emprunts selon différents critères
        // ═══════════════════════════════════════════════════════════
        
        // Panneau de filtres avec fond blanc (style carte)
        JPanel filterPanel = new JPanel(new BorderLayout(15, 15));
        filterPanel.setBackground(CARD_BG);
        
        // Bordure composée : ligne externe + marges internes
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        
        // Panneau pour les champs de filtre (côté gauche)
        JPanel filterFieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterFieldsPanel.setBackground(CARD_BG);
        
        // Icône de recherche/filtre (émoji loupe)
        JLabel filterIcon = new JLabel("🔎");
        filterIcon.setFont(new Font("Segoe UI emoji", Font.PLAIN, 18));
        filterFieldsPanel.add(filterIcon);
        
        // Label "Afficher"
        filterFieldsPanel.add(createModernLabel("Afficher :"));
        
        // ComboBox avec les différentes options de filtrage
        cmbFiltre = new JComboBox<>(new String[]{
            "Tous",              // Afficher tous les emprunts
            "En cours",          // Seulement les emprunts non retournés
            "Terminés",          // Seulement les emprunts retournés
            "En retard",         // Seulement les emprunts en retard
            "Avec amendes"       // Seulement les emprunts ayant des amendes
        });
        styleComboBox(cmbFiltre);
        
        // Filtrer automatiquement dès que l'utilisateur change la sélection
        cmbFiltre.addActionListener(e -> filtrer());
        filterFieldsPanel.add(cmbFiltre);
        
        // Bouton pour actualiser manuellement les données
        JButton btnActualiser = createModernButton("↻ Actualiser", SECONDARY_COLOR);
        btnActualiser.addActionListener(e -> actualiser());
        filterFieldsPanel.add(btnActualiser);
        
        // Ajout du panneau de filtres au conteneur
        filterPanel.add(filterFieldsPanel, BorderLayout.WEST);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU D'ACTIONS (Boutons CRUD)
        // Contient les boutons pour créer, retourner, prolonger et consulter les emprunts
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les boutons d'action, alignés à droite
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        actionsPanel.setBackground(CARD_BG);
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 18, 0, 18)
        ));
        
        // Création des boutons d'action avec différentes couleurs selon leur fonction
        JButton btnNouvel = createModernButton("➕ Nouvel emprunt", PRIMARY_COLOR);
        btnNouvel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        
        JButton btnRetourner = createModernButton("↩️ Retourner", SUCCESS_COLOR);
        btnRetourner.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        
        JButton btnProlonger = createModernButton("⏱️ Prolonger", WARNING_COLOR);
        btnProlonger.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        
        JButton btnDetails = createModernButton("👁️ Détails", INFO_COLOR);
        btnDetails.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        
        // Association des actions aux boutons
        btnNouvel.addActionListener(e -> nouvelEmprunt());         // Créer un nouvel emprunt
        btnRetourner.addActionListener(e -> retournerLivre());     // Enregistrer le retour d'un livre
        btnProlonger.addActionListener(e -> prolongerEmprunt());   // Prolonger un emprunt de 7 jours
        btnDetails.addActionListener(e -> afficherDetails());      // Afficher les détails complets
        
        // Ajout des boutons au panneau d'actions
        actionsPanel.add(btnNouvel);
        actionsPanel.add(btnRetourner);
        actionsPanel.add(btnProlonger);
        actionsPanel.add(btnDetails);
        
        // Conteneur pour filtres + actions (empilés verticalement)
        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setBackground(BACKGROUND_COLOR);
        topContainer.add(filterPanel, BorderLayout.NORTH);    // Filtres en haut
        topContainer.add(actionsPanel, BorderLayout.SOUTH);   // Actions en bas
        
        // ═══════════════════════════════════════════════════════════
        // TABLE D'AFFICHAGE DES EMPRUNTS
        // Affiche tous les emprunts avec leurs détails dans un tableau moderne
        // ═══════════════════════════════════════════════════════════
        
        // Conteneur pour la table
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(CARD_BG);
        tableContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        // Définition des colonnes du tableau
        String[] colonnes = {"ID", "Adhérent", "Livre", "Date emprunt",
                             "Date retour prévue", "Statut", "Retard", "Amende", "Prolongé"};
        
        // Création du modèle de données avec cellules non éditables
        // Cela empêche l'utilisateur de modifier directement les données dans la table
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Toutes les cellules sont en lecture seule
            }
        };
        
        // Création de la table avec le modèle
        table = new JTable(tableModel);
        
        // Configuration de la sélection : une seule ligne à la fois
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Hauteur des lignes pour un meilleur confort visuel et lisibilité
        table.setRowHeight(42);
        
        // Police moderne
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Couleur des lignes de séparation (très claire pour un effet subtil)
        table.setGridColor(new Color(243, 244, 246));
        
        // Masquer les lignes verticales pour un look plus épuré et moderne
        table.setShowVerticalLines(false);
        
        // Espacement entre les cellules (0 horizontal, 1 vertical)
        table.setIntercellSpacing(new Dimension(0, 1));
        
        // Fond de la table
        table.setBackground(CARD_BG);
        
        // ═══════════════════════════════════════════════════════════
        // EN-TÊTE DE LA TABLE (Header)
        // Personnalisation de l'en-tête du tableau
        // ═══════════════════════════════════════════════════════════
        
        // Récupération de l'en-tête de la table
        JTableHeader header = table.getTableHeader();
        
        // Couleur de fond de l'en-tête (violet primaire)
        header.setBackground(PRIMARY_COLOR);
        
        // Texte blanc pour contraster avec le fond violet
        header.setForeground(Color.WHITE);
        
        // Police en gras pour les titres de colonnes
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Hauteur de l'en-tête pour plus de présence visuelle
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        
        // Désactiver la réorganisation des colonnes (glisser-déposer)
        header.setReorderingAllowed(false);
        
        // Supprimer la bordure par défaut de l'en-tête
        header.setBorder(BorderFactory.createEmptyBorder());
        
        // Renderer personnalisé pour forcer la couleur blanche du texte
        // Nécessaire car certains Look&Feel peuvent ignorer setForeground()
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                // Appel de la méthode parente pour obtenir le composant de base
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                
                // Forcer les couleurs personnalisées (certains L&F peuvent les ignorer)
                label.setBackground(PRIMARY_COLOR);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setHorizontalAlignment(JLabel.CENTER);  // Centrer le texte
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                label.setOpaque(true); // Important pour que la couleur de fond s'affiche
                
                return label;
            }
        });
        
        // ═══════════════════════════════════════════════════════════
        // RENDERER DES CELLULES DE LA TABLE
        // Gère l'apparence de chaque cellule (couleurs, alignement, etc.)
        // ═══════════════════════════════════════════════════════════
        
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                // Obtenir le composant de base
                Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                
                // Gestion de la couleur de fond selon la sélection et la parité de la ligne
                if (!isSelected) {
                    // Lignes alternées : blanc / gris très clair (effet "zebra" pour faciliter la lecture)
                    c.setBackground(row % 2 == 0 ? CARD_BG : new Color(249, 250, 251));
                    setForeground(TEXT_DARK);
                } else {
                    // Ligne sélectionnée : couleur primaire avec transparence (alpha = 100)
                    c.setBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), 
                                             PRIMARY_COLOR.getBlue(), 100));
                    c.setForeground(TEXT_DARK);
                }
                
                // Marges internes pour chaque cellule (padding) pour aérer le contenu
                setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                
                // Alignement du texte selon le type de colonne
                // Colonnes numériques et de statut : centrées
                // Colonnes textuelles (Adhérent, Livre) : alignées à gauche
                if (column == 0 || column == 3 || column == 4 || 
                    column == 5 || column == 6 || column == 7 || column == 8) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                // ═══════════════════════════════════════════════════════════
                // COLORATION SPÉCIALE SELON LE CONTENU ET LA COLONNE
                // Pour une meilleure lisibilité et mise en évidence des informations importantes
                // ═══════════════════════════════════════════════════════════
                
                // Colonne 5 : Statut de l'emprunt
                if (column == 5) {
                    if (value.toString().contains("Retourné")) {
                        // Emprunt retourné : vert (succès)
                        setForeground(SUCCESS_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        // Emprunt en cours : bleu (information)
                        setForeground(INFO_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                } 
                // Colonne 6 : Retard (jours de retard)
                else if (column == 6 && value != null && !value.toString().isEmpty()) {
                    // S'il y a un retard : rouge (danger) et en gras pour attirer l'attention
                    setForeground(DANGER_COLOR);
                    setFont(getFont().deriveFont(Font.BOLD));
                } 
                // Colonne 7 : Amende
                else if (column == 7 && value != null && !value.toString().equals("-")) {
                    // S'il y a une amende : orange (avertissement) et en gras
                    setForeground(WARNING_COLOR);
                    setFont(getFont().deriveFont(Font.BOLD));
                } 
                // Colonne 8 : Prolongé (✓ ou -)
                else if (column == 8 && value.toString().equals("✓")) {
                    // Si l'emprunt a été prolongé : vert et en gras
                    setForeground(SUCCESS_COLOR);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                
                return c;
            }
        });
        
        // ═══════════════════════════════════════════════════════════
        // CONFIGURATION DE LA LARGEUR DES COLONNES
        // Pour une meilleure répartition de l'espace et lisibilité
        // ═══════════════════════════════════════════════════════════
        
        table.getColumnModel().getColumn(0).setPreferredWidth(60);   // ID (petit)
        table.getColumnModel().getColumn(1).setPreferredWidth(150);  // Adhérent (nom complet)
        table.getColumnModel().getColumn(2).setPreferredWidth(220);  // Livre (titre peut être long)
        table.getColumnModel().getColumn(3).setPreferredWidth(110);  // Date emprunt
        table.getColumnModel().getColumn(4).setPreferredWidth(130);  // Date retour prévue
        table.getColumnModel().getColumn(5).setPreferredWidth(100);  // Statut
        table.getColumnModel().getColumn(6).setPreferredWidth(90);   // Retard
        table.getColumnModel().getColumn(7).setPreferredWidth(80);   // Amende
        table.getColumnModel().getColumn(8).setPreferredWidth(80);   // Prolongé
        
        // ═══════════════════════════════════════════════════════════
        // SCROLL PANE POUR LA TABLE
        // Permet de faire défiler la table si elle contient beaucoup de lignes
        // ═══════════════════════════════════════════════════════════
        
        // Envelopper la table dans un JScrollPane
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null); // Pas de bordure supplémentaire
        scrollPane.getViewport().setBackground(CARD_BG); // Fond blanc du viewport
        
        // Ajouter le scroll pane au conteneur de la table
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        
        // ═══════════════════════════════════════════════════════════
        // ASSEMBLAGE FINAL DU PANNEAU CENTRAL
        // ═══════════════════════════════════════════════════════════
        
        // Conteneur central qui combine les filtres/actions et la table
        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setBackground(BACKGROUND_COLOR);
        centerContainer.add(topContainer, BorderLayout.NORTH);      // Filtres + actions en haut
        centerContainer.add(tableContainer, BorderLayout.CENTER);   // Table au centre
        
        // Ajout du conteneur central au panneau principal
        add(centerContainer, BorderLayout.CENTER);
    }
    
    // Note : méthode commentée - version simple du badge sans effets visuels avancés
    // private JLabel createStatBadge(String label, String value, Color color) {
    //     JLabel badge = new JLabel(label + ": " + value);
    //     badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
    //     badge.setForeground(Color.WHITE);
    //     badge.setBackground(color);
    //     badge.setOpaque(true);
    //     badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    //     return badge;
    // }
    
    /**
     * Crée un badge de statistique stylisé avec effet de gradient et survol.
     * Ces badges affichent des informations récapitulatives (Total, En cours, Retards).
     * Version avancée avec rendu graphique personnalisé pour un aspect plus professionnel.
     * 
     * @param label Texte du label (ex: "Total", "En cours", "Retards")
     * @param value Valeur à afficher (ex: "42")
     * @param color Couleur principale du badge
     * @return Un JLabel personnalisé avec effet visuel de gradient et interaction
     */
    private JLabel createStatBadge(String label, String value, Color color) {
    // Création d'un label personnalisé avec surcharge de paintComponent pour un rendu avancé
    JLabel badge = new JLabel(label + ": " + value) {
        /**
         * Méthode de rendu personnalisée pour dessiner le fond avec gradient et effets
         */
        @Override
        protected void paintComponent(Graphics g) {
            // Conversion en Graphics2D pour accéder aux fonctionnalités graphiques avancées
            Graphics2D g2 = (Graphics2D) g.create();
            
            // Activation de l'antialiasing pour des bords lisses et arrondis
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // ═══════════════════════════════════════════════════════════
            // DESSIN DU FOND AVEC GRADIENT VERTICAL
            // ═══════════════════════════════════════════════════════════
            
            // Création d'un gradient vertical (du haut vers le bas)
            // Du haut : couleur normale, vers le bas : couleur légèrement assombrie
            GradientPaint gradient = new GradientPaint(
                0, 0, color,                         // Point de départ en haut (couleur normale)
                0, getHeight(), darken(color, 0.1f)  // Point d'arrivée en bas (couleur -10%)
            );
            g2.setPaint(gradient);
            
            // Dessiner un rectangle arrondi avec le gradient
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8); // Coins arrondis de 8px

            // ═══════════════════════════════════════════════════════════
            // AJOUT D'UN HIGHLIGHT (REFLET LUMINEUX)
            // ═══════════════════════════════════════════════════════════
            
            // Ajouter un reflet blanc semi-transparent dans la moitié supérieure
            // Cela donne un effet de brillance et de profondeur au badge
            g2.setColor(new Color(255, 255, 255, 30)); // Blanc avec alpha=30 (très transparent)
            g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 8, 8);

            // Libérer les ressources graphiques
            g2.dispose();
            
            // Appeler la méthode parente pour dessiner le texte par-dessus le fond personnalisé
            super.paintComponent(g);
        }
    };

    // ═══════════════════════════════════════════════════════════
    // PERSONNALISATION DU LABEL
    // ═══════════════════════════════════════════════════════════
    
    // Police en gras pour le badge
    badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
    
    // Texte blanc pour contraster avec le fond coloré
    badge.setForeground(Color.WHITE);
    
    // Centrer le texte horizontalement dans le badge
    badge.setHorizontalAlignment(SwingConstants.CENTER);
    
    // Marges internes (padding) : 8px vertical, 16px horizontal
    badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    
    // Opaque à false pour permettre le fond personnalisé de paintComponent
    badge.setOpaque(false);
    
    // Curseur en forme de main pour indiquer qu'il est interactif
    badge.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // ═══════════════════════════════════════════════════════════
    // EFFET DE SURVOL (HOVER)
    // Crée un effet visuel lorsque l'utilisateur passe la souris sur le badge
    // ═══════════════════════════════════════════════════════════
    
    badge.addMouseListener(new MouseAdapter() {
        // Variable pour suivre l'état de survol (non utilisée actuellement mais disponible)
        private boolean isHovered = false;

        /**
         * Quand la souris entre sur le badge, réduire légèrement le padding
         * pour créer un effet de "zoom in" ou de mise en avant
         */
        @Override
        public void mouseEntered(MouseEvent e) {
            isHovered = true;
            badge.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14)); // Padding réduit
            badge.repaint(); // Redessiner le composant pour appliquer le changement
        }

        /**
         * Quand la souris quitte le badge, restaurer le padding normal
         * pour revenir à l'état initial
         */
        @Override
        public void mouseExited(MouseEvent e) {
            isHovered = false;
            badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16)); // Padding normal
            badge.repaint();
        }
    });

    return badge;
}
    
    /**
     * Actualise l'affichage de la table et des statistiques.
     * Recharge les emprunts en appliquant le filtre actuellement sélectionné.
     * Cette méthode peut être appelée de l'extérieur (public) ou en interne.
     */
    public void actualiser() {
        // Appel de la méthode de filtrage qui va recharger et afficher les données
        filtrer();
    }
    
    /**
     * Filtre les emprunts selon le critère sélectionné dans la ComboBox.
     * Applique le filtre choisi par l'utilisateur et met à jour l'affichage.
     */
    private void filtrer() {
        // Récupération de la liste complète des emprunts (copie pour ne pas modifier l'original)
        List<Emprunt> emprunts = new ArrayList<>(bibliothequeService.getEmprunts());
        
        // Récupération du filtre sélectionné dans la ComboBox
        String filtre = cmbFiltre.getSelectedItem().toString();
        
        // Application du filtre selon le choix de l'utilisateur
        switch (filtre) {
            case "En cours":
                // Garder uniquement les emprunts non retournés
                emprunts.removeIf(Emprunt::isRetourne);
                break;
            case "Terminés":
                // Garder uniquement les emprunts retournés
                emprunts.removeIf(e -> !e.isRetourne());
                break;
            case "En retard":
                // Garder uniquement les emprunts en retard
                emprunts.removeIf(e -> !e.estEnRetard());
                break;
            case "Avec amendes":
                // Garder uniquement les emprunts ayant des amendes (montant > 0)
                emprunts.removeIf(e -> e.getAmendeCalculee() == 0);
                break;
            // Cas "Tous" : aucun filtre, on garde tous les emprunts
        }
        
        // Affichage des emprunts filtrés dans la table
        afficherEmprunts(emprunts);
    }
    
    /**
     * Affiche une liste d'emprunts dans la table et met à jour les statistiques.
     * Vide d'abord la table puis ajoute chaque emprunt comme une nouvelle ligne.
     * Calcule également les statistiques (total, en cours, retards).
     * 
     * @param emprunts Liste des emprunts à afficher
     */
    private void afficherEmprunts(List<Emprunt> emprunts) {
        // Supprimer toutes les lignes existantes de la table
        tableModel.setRowCount(0);
        
        // Compteurs pour les statistiques
        int nbRetards = 0;   // Nombre d'emprunts en retard (non retournés)
        int nbEnCours = 0;   // Nombre d'emprunts en cours (non retournés)
        
        // Parcourir la liste des emprunts et créer une ligne pour chacun
        for (Emprunt emprunt : emprunts) {
            // Construction du nom complet de l'adhérent
            String adherent = emprunt.getAdherent().getNom() + " " + emprunt.getAdherent().getPrenom();
            
            // Titre du livre emprunté
            String livre = emprunt.getLivre().getTitre();
            
            // Statut de l'emprunt avec icône visuelle
            String statut = emprunt.isRetourne() ? "✓ Retourné" : "⏳ En cours";
            
            // Initialisation de la chaîne de retard (vide par défaut)
            String retard = "";
            
            // Si l'emprunt n'est pas retourné, incrémenter le compteur d'emprunts en cours
            if (!emprunt.isRetourne()) {
                nbEnCours++;
            }
            
            // Si l'emprunt est en retard, calculer le nombre de jours et formater
            if (emprunt.estEnRetard()) {
                long jours = emprunt.getJoursRetard();
                retard = jours + " jour(s)";
                
                // Si en retard ET non retourné, compter dans les retards actifs
                if (!emprunt.isRetourne()) nbRetards++;
            }
            
            // Formatage du montant de l'amende (ou "-" si aucune amende)
            String amende = emprunt.getAmendeCalculee() > 0 ?
                    String.format("%.2f€", emprunt.getAmendeCalculee()) : "-";
            
            // Indicateur de prolongation (✓ si prolongé, - sinon)
            String prolonge = emprunt.isProlonge() ? "✓" : "-";
            
            // Création d'un tableau représentant une ligne du tableau
            Object[] row = {
                    emprunt.getId(),                    // Colonne 0: ID de l'emprunt
                    adherent,                           // Colonne 1: Nom complet de l'adhérent
                    livre,                              // Colonne 2: Titre du livre
                    emprunt.getDateEmprunt(),           // Colonne 3: Date d'emprunt
                    emprunt.getDateRetourPrevue(),      // Colonne 4: Date de retour prévue
                    statut,                             // Colonne 5: Statut (Retourné/En cours)
                    retard,                             // Colonne 6: Nombre de jours de retard
                    amende,                             // Colonne 7: Montant de l'amende
                    prolonge                            // Colonne 8: Prolongation (✓/-)
            };
            
            // Ajouter la ligne au modèle de la table
            tableModel.addRow(row);
        }
        
        // Mise à jour des labels de statistiques en haut de l'interface
        lblTotal.setText("Total: " + emprunts.size());
        lblEnCours.setText("En cours: " + nbEnCours);
        lblRetards.setText("Retards: " + nbRetards);
    }
    
    /**
     * Ouvre une boîte de dialogue pour créer un nouvel emprunt.
     * Permet de saisir l'ID de l'adhérent et l'ID du livre, avec des boutons
     * pour consulter les listes d'adhérents et de livres disponibles.
     */
    private void nouvelEmprunt() {
        // ═══════════════════════════════════════════════════════════
        // CRÉATION DE LA FENÊTRE DE DIALOGUE MODALE
        // ═══════════════════════════════════════════════════════════
        
        // Création d'une boîte de dialogue modale (bloque l'interaction avec la fenêtre principale)
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Nouvel emprunt", true);
        dialog.setLayout(new BorderLayout(15, 15));
        
        // Panneau principal avec fond blanc
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25)); // Marges généreuses
        
        // ═══════════════════════════════════════════════════════════
        // EN-TÊTE DE LA BOÎTE DE DIALOGUE
        // ═══════════════════════════════════════════════════════════
        
        // Panneau d'en-tête avec titre et sous-titre empilés verticalement
        JPanel headerDialog = new JPanel();
        headerDialog.setLayout(new BoxLayout(headerDialog, BoxLayout.Y_AXIS));
        headerDialog.setBackground(CARD_BG);
        headerDialog.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Titre de la boîte de dialogue
        JLabel dialogTitle = new JLabel("➕ Nouvel Emprunt");
        dialogTitle.setFont(new Font("Segoe UI Emoji", Font.BOLD, 20));
        dialogTitle.setForeground(TEXT_DARK);
        dialogTitle.setAlignmentX(LEFT_ALIGNMENT);
        
        // Sous-titre explicatif
        JLabel dialogSubtitle = new JLabel("Enregistrez un nouveau prêt de livre");
        dialogSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dialogSubtitle.setForeground(TEXT_MUTED);
        dialogSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        
        // Ajout du titre et sous-titre à l'en-tête
        headerDialog.add(dialogTitle);
        headerDialog.add(Box.createVerticalStrut(5));
        headerDialog.add(dialogSubtitle);
        
        mainPanel.add(headerDialog, BorderLayout.NORTH);
        
        // ═══════════════════════════════════════════════════════════
        // FORMULAIRE DE SAISIE
        // ═══════════════════════════════════════════════════════════
        
        // Panneau de formulaire avec grille 4x2 (4 lignes, 2 colonnes)
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 15, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        formPanel.setBackground(CARD_BG);
        
        // Champs de texte pour saisir les IDs
        JTextField txtIdAdherent = createModernTextField(30);
        JTextField txtIdLivre = createModernTextField(30);
        
        // Ajout des labels et champs au formulaire
        formPanel.add(createModernLabel("ID Adhérent * :"));
        formPanel.add(txtIdAdherent);
        formPanel.add(createModernLabel("ID Livre * :"));
        formPanel.add(txtIdLivre);
        
        // Boutons d'aide pour consulter les listes disponibles
        JButton btnVoirAdherents = createModernButton("📋 Voir adhérents", PRIMARY_COLOR);
        JButton btnVoirLivres = createModernButton("📚 Voir livres", SUCCESS_COLOR);
        
        // Actions des boutons d'aide
        btnVoirAdherents.addActionListener(e -> afficherAdherentsDisponibles());
        btnVoirLivres.addActionListener(e -> afficherLivresDisponibles());
        
        // Ajout des boutons d'aide au formulaire
        formPanel.add(btnVoirAdherents);
        formPanel.add(btnVoirLivres);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // ═══════════════════════════════════════════════════════════
        // BOUTONS DE VALIDATION ET D'ANNULATION
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les boutons, alignés à droite
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR)); // Bordure en haut
        
        JButton btnValider = createModernButton("✓ Valider", PRIMARY_COLOR);
        JButton btnAnnuler = createModernButton("✗ Annuler", SECONDARY_COLOR);
        
        // ═══════════════════════════════════════════════════════════
        // ACTION DU BOUTON VALIDER
        // ═══════════════════════════════════════════════════════════
        
        btnValider.addActionListener(e -> {
            try {
                // Conversion des IDs saisis en entiers
                int idAdherent = Integer.parseInt(txtIdAdherent.getText().trim());
                int idLivre = Integer.parseInt(txtIdLivre.getText().trim());
                
                // Récupération des objets Adherent et Livre depuis le service
                Adherent adherent = bibliothequeService.getAdherentParId(idAdherent);
                Livre livre = bibliothequeService.getLivreParId(idLivre);
                
                // Vérification de l'existence de l'adhérent
                if (adherent == null) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Adhérent introuvable avec l'ID: " + idAdherent,
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Vérification de l'existence du livre
                if (livre == null) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Livre introuvable avec l'ID: " + idLivre,
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                // Construction du message de confirmation avec toutes les informations
                String message = String.format(
                        "Confirmer l'emprunt ?\n\n" +
                        "Adhérent : %s %s (%s)\n" +
                        "Livre : %s\n" +
                        "Auteur : %s\n\n" +
                        "Emprunts actifs : %d / %d",
                        adherent.getNom(), adherent.getPrenom(), adherent.getTypeAbonnement(),
                        livre.getTitre(),
                        livre.getAuteur(),
                        adherent.getNombreEmpruntsActifs(),
                        adherent.getLimiteEmprunts()
                );
                
                // Demande de confirmation à l'utilisateur
                int confirm = JOptionPane.showConfirmDialog(dialog, message,
                        "Confirmation", JOptionPane.YES_NO_OPTION);
                
                // Si l'utilisateur confirme
                if (confirm == JOptionPane.YES_OPTION) {
                    // Création de l'emprunt via le service
                    Emprunt emprunt = bibliothequeService.emprunterLivre(idAdherent, idLivre);
                    
                    // Actualisation de la table
                    actualiser();
                    
                    // Fermeture de la boîte de dialogue
                    dialog.dispose();
                    
                    // Message de succès avec les détails de l'emprunt
                    JOptionPane.showMessageDialog(this,
                            "✓ Emprunt effectué avec succès !\n\n" +
                            "ID Emprunt : " + emprunt.getId() + "\n" +
                            "Date de retour prévue : " + emprunt.getDateRetourPrevue(),
                            "Succès", JOptionPane.INFORMATION_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                // Erreur si les IDs ne sont pas des nombres valides
                JOptionPane.showMessageDialog(dialog, 
                    "Les IDs doivent être des nombres valides",
                    "Erreur de format", JOptionPane.ERROR_MESSAGE);
            } catch (AdherentInexistantException | LivreIndisponibleException ex) {
                // Gestion des exceptions métier (adhérent inexistant, livre indisponible, etc.)
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // Action du bouton Annuler : simplement fermer la boîte de dialogue
        btnAnnuler.addActionListener(e -> dialog.dispose());
        
        // Ajout des boutons au panneau
        buttonPanel.add(btnValider);
        buttonPanel.add(btnAnnuler);
        
        // ═══════════════════════════════════════════════════════════
        // ASSEMBLAGE ET AFFICHAGE DE LA BOÎTE DE DIALOGUE
        // ═══════════════════════════════════════════════════════════
        
        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setSize(550, 400);
        dialog.setLocationRelativeTo(this); // Centrer par rapport au panneau parent
        dialog.setVisible(true); // Afficher la boîte de dialogue (bloquant)
    }
    
    /**
     * Affiche une fenêtre avec la liste des adhérents disponibles pour emprunter.
     * Un adhérent est disponible s'il est actif et n'a pas atteint sa limite d'emprunts.
     */
    private void afficherAdherentsDisponibles() {
        // StringBuilder pour construire la chaîne de texte affichée
        StringBuilder liste = new StringBuilder();
        
        // En-tête avec bordures ASCII art
        liste.append("╔═══════════════════════════════════════════════╗\n");
        liste.append("║     ADHÉRENTS DISPONIBLES                     ║\n");
        liste.append("╚═══════════════════════════════════════════════╝\n\n");
        
        // Compteur d'adhérents disponibles
        int count = 0;
        
        // Parcourir tous les adhérents de la bibliothèque
        for (Adherent a : bibliothequeService.getAdherents()) {
            // Vérifier si l'adhérent peut emprunter :
            // 1. Son compte doit être actif
            // 2. Il ne doit pas avoir atteint sa limite d'emprunts
            if (a.isActif() && a.getNombreEmpruntsActifs() < a.getLimiteEmprunts()) {
                // Affichage des informations de l'adhérent
                liste.append(String.format("  ID : %d\n", a.getId()));
                liste.append(String.format("  Nom : %s %s\n", a.getNom(), a.getPrenom()));
                liste.append(String.format("  Email : %s\n", a.getEmail()));
                liste.append(String.format("  Type : %s\n", a.getTypeAbonnement()));
                liste.append(String.format("  Emprunts : %d / %d\n", 
                        a.getNombreEmpruntsActifs(), a.getLimiteEmprunts()));
                
                // Si l'adhérent a des amendes, les afficher avec un avertissement
                if (a.getSoldeAmendes() > 0) {
                    liste.append(String.format("  ⚠️ Amendes : %.2f€\n", a.getSoldeAmendes()));
                }
                
                // Séparateur entre chaque adhérent
                liste.append("\n───────────────────────────────────────────────\n\n");
                count++;
            }
        }
        
        // Si aucun adhérent disponible
        if (count == 0) {
            liste.append("  Aucun adhérent disponible pour emprunter.\n");
        } else {
            // Insérer le total au début de la liste
            liste.insert(0, String.format("Total : %d adhérent(s) disponible(s)\n\n", count));
        }
        
        // Afficher la liste dans une boîte de dialogue
        afficherDialogueInfo("📋 Adhérents disponibles", liste.toString(), 600, 550);
    }
    
    /**
     * Affiche une fenêtre avec la liste des livres disponibles à l'emprunt.
     * Un livre est disponible s'il n'est pas actuellement emprunté.
     */
    private void afficherLivresDisponibles() {
        // StringBuilder pour construire la chaîne de texte
        StringBuilder liste = new StringBuilder();
        
        // En-tête avec bordures ASCII art
        liste.append("╔═══════════════════════════════════════════════╗\n");
        liste.append("║     LIVRES DISPONIBLES                        ║\n");
        liste.append("╚═══════════════════════════════════════════════╝\n\n");
        
        // Compteur de livres disponibles
        int count = 0;
        
        // Parcourir tous les livres du catalogue
        for (Livre l : bibliothequeService.getCatalogue()) {
            // Vérifier si le livre est disponible (non emprunté)
            if (l.isDisponible()) {
                // Affichage des informations de base du livre
                liste.append(String.format("  ID : %d\n", l.getId()));
                liste.append(String.format("  Titre : %s\n", l.getTitre()));
                liste.append(String.format("  Auteur : %s\n", l.getAuteur()));
                liste.append(String.format("  Type : %s\n", l.getType()));
                liste.append(String.format("  Année : %d\n", l.getAnneePublication()));
                liste.append(String.format("  Emplacement : %s\n", l.getEmplacement()));
                
                // Afficher la note si le livre a été évalué
                if (l.getNote() > 0) {
                    liste.append(String.format("  Note : %.1f/5 ⭐ (%d avis)\n", 
                            l.getNote(), l.getNombreAvis()));
                }
                
                // Affichage des informations spécifiques selon le type de livre
                if (l instanceof Roman) {
                    // Si c'est un Roman : afficher le genre et le nombre de pages
                    Roman r = (Roman) l;
                    liste.append(String.format("  Genre : %s | %d pages\n", 
                            r.getGenre(), r.getNombrePages()));
                } else if (l instanceof These) {
                    // Si c'est une Thèse : afficher le domaine et l'université
                    These t = (These) l;
                    liste.append(String.format("  Domaine : %s\n", t.getDomaine()));
                    liste.append(String.format("  Université : %s\n", t.getUniversite()));
                }
                
                // Séparateur entre chaque livre
                liste.append("\n───────────────────────────────────────────────\n\n");
                count++;
            }
        }
        
        // Si aucun livre disponible
        if (count == 0) {
            liste.append("  Aucun livre disponible actuellement.\n");
        } else {
            // Insérer le total au début de la liste
            liste.insert(0, String.format("Total : %d livre(s) disponible(s)\n\n", count));
        }
        
        // Afficher la liste dans une boîte de dialogue
        afficherDialogueInfo("📚 Livres disponibles", liste.toString(), 650, 550);
    }
    
    /**
     * Enregistre le retour d'un livre emprunté.
     * Calcule automatiquement les amendes en cas de retard.
     */
    private void retournerLivre() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        // Récupérer l'index de la ligne sélectionnée
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            // Aucune ligne sélectionnée
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un emprunt", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // ═══════════════════════════════════════════════════════════
        // RÉCUPÉRATION DE L'EMPRUNT
        // ═══════════════════════════════════════════════════════════
        
        // Récupérer l'ID de l'emprunt depuis la première colonne
        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        
        // Rechercher l'emprunt correspondant dans la liste des emprunts
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)  // Filtrer par ID
                .findFirst()                           // Prendre le premier (normalement unique)
                .orElse(null);                         // Ou null si non trouvé
        
        // Si l'emprunt n'existe pas, sortir
        if (emprunt == null) return;
        
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DU STATUT
        // ═══════════════════════════════════════════════════════════
        
        // Vérifier si le livre a déjà été retourné
        if (emprunt.isRetourne()) {
            JOptionPane.showMessageDialog(this, 
                "Ce livre a déjà été retourné", 
                "Déjà retourné",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // ═══════════════════════════════════════════════════════════
        // CONSTRUCTION DU MESSAGE DE CONFIRMATION
        // ═══════════════════════════════════════════════════════════
        
        StringBuilder message = new StringBuilder();
        message.append("Confirmer le retour ?\n\n");
        message.append("Livre : ").append(emprunt.getLivre().getTitre()).append("\n");
        message.append("Adhérent : ").append(emprunt.getAdherent().getNom())
                .append(" ").append(emprunt.getAdherent().getPrenom()).append("\n");
        
        // Si l'emprunt est en retard, calculer et afficher l'amende
        if (emprunt.estEnRetard()) {
            long joursRetard = emprunt.getJoursRetard();
            double amende = joursRetard * 1.5;  // Amende : 1.5€ par jour de retard
            message.append("\n⚠️ RETARD : ").append(joursRetard).append(" jour(s)\n");
            message.append("Amende : ").append(String.format("%.2fDH", amende)).append("\n");
        }
        
        // ═══════════════════════════════════════════════════════════
        // DEMANDE DE CONFIRMATION
        // ═══════════════════════════════════════════════════════════
        
        int confirm = JOptionPane.showConfirmDialog(this, message.toString(),
                "Confirmer le retour", JOptionPane.YES_NO_OPTION);
        
        // ═══════════════════════════════════════════════════════════
        // TRAITEMENT DU RETOUR SI CONFIRMÉ
        // ═══════════════════════════════════════════════════════════
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Enregistrer le retour via le service
            bibliothequeService.retournerLivre(idEmprunt);
            
            // Actualiser la table
            actualiser();
            
            // Message de succès différent selon qu'il y a une amende ou non
            if (emprunt.getAmendeCalculee() > 0) {
                JOptionPane.showMessageDialog(this,
                        String.format("✓ Livre retourné !\n\nAmende de %.2f€ ajoutée au compte de l'adhérent.",
                                emprunt.getAmendeCalculee()),
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "✓ Livre retourné avec succès !",
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
    
    /**
     * Prolonge un emprunt de 7 jours supplémentaires.
     * La prolongation n'est possible qu'une seule fois et seulement si l'emprunt n'est pas en retard.
     */
    private void prolongerEmprunt() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un emprunt", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // ═══════════════════════════════════════════════════════════
        // RÉCUPÉRATION DE L'EMPRUNT
        // ═══════════════════════════════════════════════════════════
        
        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);
        
        if (emprunt == null) return;
        
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATIONS DES CONDITIONS DE PROLONGATION
        // ═══════════════════════════════════════════════════════════
        
        // Vérification 1 : L'emprunt ne doit pas être terminé
        if (emprunt.isRetourne()) {
            JOptionPane.showMessageDialog(this, 
                "Impossible de prolonger un emprunt terminé",
                "Emprunt terminé", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Vérification 2 : L'emprunt ne doit pas avoir été déjà prolongé
        if (emprunt.isProlonge()) {
            JOptionPane.showMessageDialog(this, 
                "Cet emprunt a déjà été prolongé une fois",
                "Déjà prolongé", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Vérification 3 : L'emprunt ne doit pas être en retard
        if (emprunt.estEnRetard()) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de prolonger un emprunt en retard",
                    "Emprunt en retard", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // ═══════════════════════════════════════════════════════════
        // DEMANDE DE CONFIRMATION
        // ═══════════════════════════════════════════════════════════
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Prolonger l'emprunt de 7 jours ?\n\n" +
                "Nouvelle date de retour : " + emprunt.getDateRetourPrevue().plusWeeks(1),
                "Confirmer la prolongation", JOptionPane.YES_NO_OPTION);
        
        // ═══════════════════════════════════════════════════════════
        // TRAITEMENT DE LA PROLONGATION SI CONFIRMÉE
        // ═══════════════════════════════════════════════════════════
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Tenter de prolonger l'emprunt
            if (emprunt.prolonger()) {
                // Si succès : actualiser la table et afficher un message de confirmation
                actualiser();
                JOptionPane.showMessageDialog(this,
                        "✓ Emprunt prolongé jusqu'au " + emprunt.getDateRetourPrevue(),
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Si échec : afficher un message d'erreur
                JOptionPane.showMessageDialog(this, 
                    "Échec de la prolongation",
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Affiche les détails complets d'un emprunt dans une boîte de dialogue.
     * Présente toutes les informations de l'emprunt, de l'adhérent et du livre
     * dans un format structuré et lisible.
     */
    private void afficherDetails() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un emprunt", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // ═══════════════════════════════════════════════════════════
        // RÉCUPÉRATION DE L'EMPRUNT
        // ═══════════════════════════════════════════════════════════
        
        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);
        
        if (emprunt != null) {
            // ═══════════════════════════════════════════════════════════
            // CONSTRUCTION DU TEXTE DE DÉTAILS
            // ═══════════════════════════════════════════════════════════
            
            StringBuilder details = new StringBuilder();
            
            // Section 1 : INFORMATIONS EMPRUNT
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     INFORMATIONS EMPRUNT                      ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  ID Emprunt : ").append(emprunt.getId()).append("\n");
            details.append("  Date d'emprunt : ").append(emprunt.getDateEmprunt()).append("\n");
            details.append("  Date retour prévue : ").append(emprunt.getDateRetourPrevue()).append("\n");
            
            // Si le livre a été retourné, afficher la date de retour effective
            if (emprunt.isRetourne()) {
                details.append("  Date retour effective : ").append(emprunt.getDateRetourEffective()).append("\n");
            }
            
            details.append("  Statut : ").append(emprunt.isRetourne() ? "✓ Retourné" : "⏳ En cours").append("\n");
            details.append("  Prolongé : ").append(emprunt.isProlonge() ? "Oui" : "Non").append("\n\n");
            
            // Section 2 : ADHÉRENT
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     ADHÉRENT                                  ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            Adherent adherent = emprunt.getAdherent();
            details.append("  Nom : ").append(adherent.getNom()).append(" ")
                    .append(adherent.getPrenom()).append("\n");
            details.append("  Email : ").append(adherent.getEmail()).append("\n");
            details.append("  Type : ").append(adherent.getTypeAbonnement()).append("\n\n");
            
            // Section 3 : LIVRE
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     LIVRE                                     ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            Livre livre = emprunt.getLivre();
            details.append("  Titre : ").append(livre.getTitre()).append("\n");
            details.append("  Auteur : ").append(livre.getAuteur()).append("\n");
            details.append("  Type : ").append(livre.getType()).append("\n");
            details.append("  Emplacement : ").append(livre.getEmplacement()).append("\n\n");
            
            // Section 4 : RETARD (si applicable)
            if (emprunt.estEnRetard()) {
                details.append("╔═══════════════════════════════════════════════╗\n");
                details.append("║     ⚠️  RETARD                                 ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append("  Jours de retard : ").append(emprunt.getJoursRetard()).append("\n");
                details.append("  Amende : ").append(String.format("%.2f€", emprunt.getAmendeCalculee())).append("\n");
            }
            
            // Section 5 : REMARQUES (si présentes)
            if (!emprunt.getRemarques().isEmpty()) {
                details.append("\n╔═══════════════════════════════════════════════╗\n");
                details.append("║     REMARQUES                                 ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append(emprunt.getRemarques()).append("\n");
            }
            
            // Affichage dans une boîte de dialogue
            afficherDialogueInfo("👁️ Détails de l'emprunt", details.toString(), 600, 600);
        }
    }
    
    /**
     * Méthode utilitaire pour afficher une boîte de dialogue d'information avec texte formaté.
     * Utilisée pour afficher les listes d'adhérents, de livres et les détails d'emprunts.
     * 
     * @param titre Titre de la boîte de dialogue
     * @param contenu Contenu textuel à afficher (peut être long et formaté)
     * @param width Largeur de la fenêtre en pixels
     * @param height Hauteur de la fenêtre en pixels
     */
    private void afficherDialogueInfo(String titre, String contenu, int width, int height) {
        // Création d'une zone de texte pour afficher le contenu
        JTextArea textArea = new JTextArea(contenu);
        
        // Configuration de la zone de texte
        textArea.setEditable(false);  // Non éditable (lecture seule)
        textArea.setFont(new Font("Consolas", Font.PLAIN, 13));  // Police monospace pour alignement
        textArea.setBackground(new Color(250, 250, 250));  // Fond gris très clair
        textArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));  // Marges internes
        textArea.setCaretPosition(0);  // Positionner le curseur au début (scroll en haut)
        
        // Envelopper dans un JScrollPane pour permettre le défilement
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(width, height));  // Taille de la fenêtre
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));  // Bordure grise
        
        // Affichage de la boîte de dialogue
        JOptionPane.showMessageDialog(this, scrollPane, titre, JOptionPane.INFORMATION_MESSAGE);
    }
}