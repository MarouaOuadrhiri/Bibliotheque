package bibliotheque.gui;

import bibliotheque.exception.*;
import bibliotheque.model.*;
import bibliotheque.service.*;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * CRUDAdherentsPanel - VERSION ULTRA MODERNE & PROFESSIONNELLE
 * Interface élégante pour la gestion complète des adhérents
 * 
 * Cette classe représente le panneau principal de gestion des adhérents dans l'application
 * de bibliothèque. Elle fournit une interface graphique moderne pour effectuer toutes les
 * opérations CRUD (Create, Read, Update, Delete) sur les adhérents.
 * 
 * Fonctionnalités principales :
 * - Affichage de la liste des adhérents dans un tableau stylisé
 * - Recherche et filtrage des adhérents
 * - Ajout de nouveaux adhérents
 * - Modification des informations des adhérents existants
 * - Suppression d'adhérents
 * - Affichage des détails complets d'un adhérent
 * - Gestion des paiements d'amendes
 * - Affichage de statistiques en temps réel
 */
public class CRUDAdherentsPanel extends JPanel {
    // ═══════════════════════════════════════════════════════════
    // ATTRIBUTS DE LA CLASSE
    // ═══════════════════════════════════════════════════════════
    
    /** Service principal pour gérer les opérations sur la bibliothèque */
    private BibliothequeService bibliothequeService;
    
    /** Service spécialisé pour les opérations de recherche d'adhérents */
    private RechercheService rechercheService;
    
    /** Composant JTable pour afficher la liste des adhérents sous forme de tableau */
    private JTable tableAdherents;
    
    /** Modèle de données du tableau, gère les lignes et colonnes */
    private DefaultTableModel modelAdherents;
    
    /** Champ de texte pour saisir les critères de recherche */
    private JTextField txtRecherche;
    
    /** Liste déroulante pour sélectionner un filtre (Tous, Actifs, Inactifs, etc.) */
    private JComboBox<String> cmbFiltre;
    
    /** Label affichant le nombre total d'adhérents */
    private JLabel lblTotal;
    
    /** Label affichant le nombre d'adhérents actifs */
    private JLabel lblActifs;
    
    /** Label affichant le nombre d'adhérents ayant des amendes */
    private JLabel lblAmendes;
    
    // ═══════════════════════════════════════════════════════════
    // PALETTE DE COULEURS PROFESSIONNELLE
    // Ces constantes définissent le thème visuel de l'application
    // ═══════════════════════════════════════════════════════════
    
    /** Couleur principale (violet/indigo) - utilisée pour les éléments principaux */
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229);
    
    /** Couleur secondaire (rose) - utilisée pour les actions secondaires */
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153);
    
    /** Couleur de succès (vert) - pour les messages positifs et validations */
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    
    /** Couleur de danger (rouge) - pour les suppressions et alertes */
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    
    /** Couleur d'avertissement (orange) - pour les amendes et actions nécessitant attention */
    private static final Color WARNING_COLOR = new Color(245, 158, 11);
    
    /** Couleur d'information (bleu) - pour les actions informatives */
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    
    /** Couleur violette - utilisée pour les éléments VIP */
    private static final Color PURPLE_COLOR = new Color(168, 85, 247);
    
    /** Couleur de fond générale de l'application (gris très clair) */
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    
    /** Couleur de fond des cartes et panneaux (blanc pur) */
    private static final Color CARD_BG = Color.WHITE;
    
    /** Couleur des bordures (gris clair) */
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    
    /** Couleur du texte principal (gris très foncé) */
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    
    /** Couleur du texte secondaire/atténué (gris moyen) */
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    
    // ═══════════════════════════════════════════════════════════
    // CONSTRUCTEUR
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Constructeur de la classe CRUDAdherentsPanel.
     * Initialise le panneau avec les services nécessaires et configure l'interface utilisateur.
     * 
     * @param bibliothequeService Service principal pour gérer les opérations de bibliothèque
     * @param rechercheService Service pour effectuer les recherches d'adhérents
     */
    public CRUDAdherentsPanel(BibliothequeService bibliothequeService,
                              RechercheService rechercheService) {
        // Initialisation des services - stockage des références passées en paramètre
        this.bibliothequeService = bibliothequeService;
        this.rechercheService = rechercheService;
        
        // Application du thème visuel du système d'exploitation pour une meilleure intégration
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // En cas d'erreur, afficher la trace dans la console
            e.printStackTrace();
        }
        
        // Appel de la méthode qui construit toute l'interface graphique
        initUI();
    }
    
    // ═══════════════════════════════════════════════════════════
    // MÉTHODES UTILITAIRES POUR DESIGN MODERNE
    // Ces méthodes créent des composants graphiques avec un style moderne
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Crée un bouton moderne avec un style personnalisé.
     * Le bouton a des coins arrondis, des effets de survol et une apparence professionnelle.
     * 
     * @param text Texte à afficher sur le bouton (peut inclure des émojis)
     * @param bgColor Couleur de fond du bouton
     * @return Un JButton stylisé avec effets de survol
     */
    private JButton createModernButton(String text, Color bgColor) {
        // Création du bouton avec le texte fourni
        JButton button = new JButton(text);
        
        // Configuration de la police : Segoe UI Emoji pour supporter les émojis, gras, taille 13
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        
        // Texte blanc pour un bon contraste avec la couleur de fond
        button.setForeground(Color.WHITE);
        
        // Application de la couleur de fond
        button.setBackground(bgColor);
        
        // Désactivation du rectangle de focus (aspect plus propre)
        button.setFocusPainted(false);
        
        // Curseur en forme de main au survol pour indiquer qu'il est cliquable
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Configuration de l'affichage : remplissage et bordure
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setOpaque(true);
        
        // Marges internes pour un bouton plus grand et plus lisible
        button.setMargin(new Insets(10, 24, 10, 24));
        button.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        
        // Ajout d'un écouteur de souris pour créer des effets visuels interactifs
        button.addMouseListener(new MouseAdapter() {
            // Stockage de la couleur originale pour la restaurer après le survol
            Color original = bgColor;
            
            /**
             * Lorsque la souris entre sur le bouton, éclaircir la couleur de fond
             */
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(brighten(bgColor, 0.15f));
            }
            
            /**
             * Lorsque la souris quitte le bouton, restaurer la couleur originale
             */
            public void mouseExited(MouseEvent evt) {
                button.setBackground(original);
            }
            
            /**
             * Lorsque le bouton est pressé, assombrir légèrement la couleur
             */
            public void mousePressed(MouseEvent evt) {
                button.setBackground(darken(bgColor, 0.1f));
            }
            
            /**
             * Lorsque le bouton est relâché, revenir à la couleur éclaircie du survol
             */
            public void mouseReleased(MouseEvent evt) {
                button.setBackground(brighten(bgColor, 0.15f));
            }
        });
        
        return button;
    }
    
    /**
     * Crée un champ de texte moderne avec bordures et effets de focus.
     * 
     * @param columns Nombre de colonnes (largeur approximative du champ)
     * @return Un JTextField stylisé avec effets de focus
     */
    private JTextField createModernTextField(int columns) {
        // Création du champ de texte avec le nombre de colonnes spécifié
        JTextField field = new JTextField(columns);
        
        // Police Segoe UI pour un rendu moderne
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Bordure composée : ligne externe + marges internes pour l'espacement
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1), // Bordure externe grise de 1px
            BorderFactory.createEmptyBorder(10, 14, 10, 14)  // Marges internes (padding)
        ));
        
        // Ajout d'un écouteur de focus pour changer la bordure quand le champ est actif
        field.addFocusListener(new FocusAdapter() {
            /**
             * Quand le champ reçoit le focus, changer la bordure en couleur primaire
             */
            public void focusGained(FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2), // Bordure bleue de 2px
                    BorderFactory.createEmptyBorder(9, 13, 9, 13)     // Marges ajustées (-1px)
                ));
            }
            
            /**
             * Quand le champ perd le focus, revenir à la bordure grise normale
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
     * Applique un style moderne à une ComboBox (liste déroulante).
     * 
     * @param combo La ComboBox à styliser
     */
    private void styleComboBox(JComboBox<?> combo) {
        // Police moderne
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Fond blanc comme les cartes
        combo.setBackground(CARD_BG);
        
        // Bordure similaire aux champs de texte pour cohérence visuelle
        combo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }
    
    /**
     * Crée un label (étiquette) moderne avec style cohérent.
     * 
     * @param text Texte à afficher dans le label
     * @return Un JLabel stylisé
     */
    private JLabel createModernLabel(String text) {
        JLabel label = new JLabel(text);
        
        // Police moderne
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Couleur de texte foncée pour bon contraste
        label.setForeground(TEXT_DARK);
        
        return label;
    }
    
    /**
     * Éclaircit une couleur d'un certain facteur.
     * Utilisé pour les effets de survol des boutons.
     * 
     * @param color Couleur de base
     * @param factor Facteur d'éclaircissement (0.0 à 1.0)
     * @return Nouvelle couleur éclaircie
     */
    private Color brighten(Color color, float factor) {
        // Calcul de chaque composante RGB en se rapprochant du blanc (255)
        // La formule : nouvelleValeur = ancienneValeur + (255 - ancienneValeur) * facteur
        int r = Math.min(255, (int)(color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int)(color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int)(color.getBlue() + (255 - color.getBlue()) * factor));
        
        return new Color(r, g, b);
    }
    
    /**
     * Assombrit une couleur d'un certain facteur.
     * Utilisé pour les effets de pression des boutons.
     * 
     * @param color Couleur de base
     * @param factor Facteur d'assombrissement (0.0 à 1.0)
     * @return Nouvelle couleur assombrie
     */
    private Color darken(Color color, float factor) {
        // Calcul de chaque composante RGB en se rapprochant du noir (0)
        // La formule : nouvelleValeur = ancienneValeur * (1 - facteur)
        int r = Math.max(0, (int)(color.getRed() * (1 - factor)));
        int g = Math.max(0, (int)(color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int)(color.getBlue() * (1 - factor)));
        
        return new Color(r, g, b);
    }
    
    // ═══════════════════════════════════════════════════════════
    // INITIALISATION UI MODERNE
    // Méthode principale qui construit toute l'interface graphique
    // ═══════════════════════════════════════════════════════════
    
    /**
     * Initialise et construit toute l'interface utilisateur du panneau.
     * Cette méthode crée tous les composants visuels : en-tête, recherche, table, etc.
     */
    private void initUI() {
        // Configuration du layout principal : BorderLayout avec espacement de 15px
        setLayout(new BorderLayout(15, 15));
        
        // Marges externes du panneau : 20px de chaque côté
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Couleur de fond générale
        setBackground(BACKGROUND_COLOR);
        
        // ═══════════════════════════════════════════════════════════
        // SECTION HEADER (En-tête avec titre et statistiques)
        // ═══════════════════════════════════════════════════════════
        
        // Panneau d'en-tête avec BorderLayout
        JPanel headerPanel = new JPanel(new BorderLayout(15, 15));
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0)); // Marge basse
        
        // Panneau pour le titre et sous-titre (côté gauche)
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS)); // Empilage vertical
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        // Titre principal avec émoji
        JLabel titleLabel = new JLabel("👥 Gestion des Adhérents");
        titleLabel.setFont(new Font("Segoe UI emoji", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT); // Alignement à gauche
        
        // Sous-titre descriptif
        JLabel subtitleLabel = new JLabel("Gérez vos membres et abonnements");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED); // Couleur atténuée
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        // Ajout du titre et sous-titre au panneau avec espacement vertical
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5)); // Espace de 5px
        titlePanel.add(subtitleLabel);
        
        // ═══════════════════════════════════════════════════════════
        // BADGES STATISTIQUES (côté droit de l'en-tête)
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les badges de statistiques
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setBackground(BACKGROUND_COLOR);
        
        // Création des trois badges de statistiques avec différentes couleurs
        lblTotal = createStatBadge("Total", "0", PRIMARY_COLOR);      // Badge total (violet)
        lblActifs = createStatBadge("Actifs", "0", SUCCESS_COLOR);    // Badge actifs (vert)
        lblAmendes = createStatBadge("Avec amendes", "0", WARNING_COLOR); // Badge amendes (orange)
        
        // Ajout des badges au panneau de statistiques
        statsPanel.add(lblTotal);
        statsPanel.add(lblActifs);
        statsPanel.add(lblAmendes);
        
        // Assemblage de l'en-tête : titre à gauche, stats à droite
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(statsPanel, BorderLayout.EAST);
        
        // Ajout de l'en-tête complet en haut du panneau principal
        add(headerPanel, BorderLayout.NORTH);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU DE RECHERCHE
        // ═══════════════════════════════════════════════════════════
        
        // Panneau de recherche avec fond blanc (carte)
        JPanel searchPanel = new JPanel(new BorderLayout(15, 15));
        searchPanel.setBackground(CARD_BG);
        
        // Bordure composée : ligne externe + marges internes
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        
        // Panneau pour les champs de recherche (côté gauche)
        JPanel searchFieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchFieldsPanel.setBackground(CARD_BG);
        
        // Icône de recherche (émoji loupe)
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI emoji", Font.PLAIN, 18));
        searchFieldsPanel.add(searchIcon);
        
        // Label "Rechercher"
        searchFieldsPanel.add(createModernLabel("Rechercher :"));
        
        // Champ de texte pour la recherche
        txtRecherche = createModernTextField(12);
        txtRecherche.addActionListener(e -> rechercher()); // Recherche lors de la pression d'Entrée
        searchFieldsPanel.add(txtRecherche);
        
        // Espacement horizontal
        searchFieldsPanel.add(Box.createHorizontalStrut(10));
        
        // Label et ComboBox pour le filtre
        searchFieldsPanel.add(createModernLabel("Filtrer par :"));
        cmbFiltre = new JComboBox<>(new String[]{"Tous", "Actifs", "Inactifs", "Avec amendes"});
        styleComboBox(cmbFiltre);
        searchFieldsPanel.add(cmbFiltre);
        
        // Panneau pour les boutons de recherche (côté droit)
        JPanel searchButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchButtonsPanel.setBackground(CARD_BG);
        
        // Bouton "Rechercher"
        JButton btnRechercher = createModernButton("🔍 Rechercher", PRIMARY_COLOR);
        btnRechercher.addActionListener(e -> rechercher());
        
        // Bouton "Réinitialiser" pour effacer la recherche et afficher tous les adhérents
        JButton btnReset = createModernButton("↻ Réinitialiser", SECONDARY_COLOR);
        btnReset.addActionListener(e -> { 
            txtRecherche.setText("");          // Vider le champ de recherche
            cmbFiltre.setSelectedIndex(0);     // Remettre le filtre sur "Tous"
            actualiser();                       // Recharger tous les adhérents
        });
        
        // Ajout des boutons au panneau
        searchButtonsPanel.add(btnRechercher);
        searchButtonsPanel.add(btnReset);
        
        // Assemblage du panneau de recherche
        searchPanel.add(searchFieldsPanel, BorderLayout.WEST);
        searchPanel.add(searchButtonsPanel, BorderLayout.EAST);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU D'ACTIONS (Boutons CRUD)
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les boutons d'action
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        actionsPanel.setBackground(CARD_BG);
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 18, 0, 18)
        ));
        
        // Création des boutons d'action avec différentes couleurs selon leur fonction
        JButton btnAjouter = createModernButton("➕ Ajouter", PRIMARY_COLOR);       // Ajouter (violet)
        JButton btnModifier = createModernButton("✏️ Modifier", INFO_COLOR);       // Modifier (bleu)
        JButton btnSupprimer = createModernButton("🗑️ Supprimer", DANGER_COLOR);  // Supprimer (rouge)
        JButton btnDetails = createModernButton("ℹ️ Détails", SUCCESS_COLOR);     // Détails (vert)
        JButton btnPayerAmende = createModernButton("💰 Payer amende", WARNING_COLOR); // Payer amende (orange)

        // Association des actions aux boutons
        btnAjouter.addActionListener(e -> ajouterAdherent());
        btnModifier.addActionListener(e -> modifierAdherent());
        btnSupprimer.addActionListener(e -> supprimerAdherent());
        btnDetails.addActionListener(e -> afficherDetails());
        btnPayerAmende.addActionListener(e -> payerAmende());
        
        // Ajout des boutons au panneau d'actions
        actionsPanel.add(btnAjouter);
        actionsPanel.add(btnModifier);
        actionsPanel.add(btnSupprimer);
        actionsPanel.add(btnDetails);
        actionsPanel.add(btnPayerAmende);
        
        // Conteneur pour recherche + actions (empilés verticalement)
        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setBackground(BACKGROUND_COLOR);
        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(actionsPanel, BorderLayout.SOUTH);
        
        // ═══════════════════════════════════════════════════════════
        // TABLE D'AFFICHAGE DES ADHÉRENTS
        // ═══════════════════════════════════════════════════════════
        
        // Conteneur pour la table
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(CARD_BG);
        tableContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        // Définition des colonnes du tableau
        String[] colonnes = {"ID", "Nom", "Prénom", "Email", "Téléphone", 
                           "Type", "Emprunts actifs", "Amendes", "Statut"};
        
        // Création du modèle de données avec cellules non éditables
        modelAdherents = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Aucune cellule n'est éditable directement dans la table
            }
        };
        
        // Création de la table avec le modèle
        tableAdherents = new JTable(modelAdherents);
        
        // Configuration de la sélection : une seule ligne à la fois
        tableAdherents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Hauteur des lignes pour un meilleur confort visuel
        tableAdherents.setRowHeight(42);
        
        // Police moderne
        tableAdherents.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Couleur des lignes de séparation (très claire)
        tableAdherents.setGridColor(new Color(243, 244, 246));
        
        // Masquer les lignes verticales pour un look plus épuré
        tableAdherents.setShowVerticalLines(false);
        
        // Espacement entre les cellules
        tableAdherents.setIntercellSpacing(new Dimension(0, 1));
        
        // Fond de la table
        tableAdherents.setBackground(CARD_BG);
        
        // ═══════════════════════════════════════════════════════════
        // EN-TÊTE DE LA TABLE (Header)
        // ═══════════════════════════════════════════════════════════
        
        // Récupération de l'en-tête de la table
        JTableHeader header = tableAdherents.getTableHeader();
        
        // Couleur de fond de l'en-tête (violet)
        header.setBackground(PRIMARY_COLOR);
        
        // Texte blanc pour contraster avec le fond violet
        header.setForeground(Color.WHITE);
        
        // Police en gras pour l'en-tête
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Hauteur de l'en-tête
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        
        // Désactiver la réorganisation des colonnes
        header.setReorderingAllowed(false);
        
        // Supprimer la bordure par défaut
        header.setBorder(BorderFactory.createEmptyBorder());
        
        // Renderer personnalisé pour forcer la couleur blanche du texte
        // (nécessaire car certains Look&Feel peuvent l'ignorer)
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                // Appel de la méthode parente pour obtenir le composant de base
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                
                // Forcer les couleurs personnalisées
                label.setBackground(PRIMARY_COLOR);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setHorizontalAlignment(JLabel.CENTER); // Centrer le texte
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                label.setOpaque(true); // Important pour que la couleur de fond s'affiche
                
                return label;
            }
        });
        
        // ═══════════════════════════════════════════════════════════
        // RENDERER DES CELLULES DE LA TABLE
        // Gère l'apparence de chaque cellule du tableau
        // ═══════════════════════════════════════════════════════════
        
        tableAdherents.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                // Obtenir le composant de base
                Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                
                // Gestion de la couleur de fond selon la sélection et la parité de la ligne
                if (!isSelected) {
                    // Lignes alternées : blanc / gris très clair (effet "zebra")
                    c.setBackground(row % 2 == 0 ? CARD_BG : new Color(249, 250, 251));
                    setForeground(TEXT_DARK);
                } else {
                    // Ligne sélectionnée : couleur primaire avec transparence
                    c.setBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), 
                                             PRIMARY_COLOR.getBlue(), 100));
                    c.setForeground(TEXT_DARK);
                }
                
                // Marges internes pour chaque cellule (padding)
                setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                
                // Alignement du texte selon la colonne
                // Colonnes 0,5,6,7,8 : centrées (ID, Type, Emprunts, Amendes, Statut)
                // Autres colonnes : alignées à gauche (Nom, Prénom, Email, Téléphone)
                if (column == 0 || column == 5 || column == 6 || column == 7 || column == 8) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                // ═══════════════════════════════════════════════════════════
                // COLORATION SPÉCIALE SELON LE CONTENU
                // ═══════════════════════════════════════════════════════════
                
                // Colonne 7 : Amendes - en rouge si montant > 0
                if (column == 7) {
                    if (!value.toString().equals("0.00€")) {
                        setForeground(DANGER_COLOR);  // Rouge pour attirer l'attention
                        setFont(getFont().deriveFont(Font.BOLD)); // Texte en gras
                    }
                } 
                // Colonne 8 : Statut - vert si actif, gris si inactif
                else if (column == 8) {
                    if (value.toString().contains("Actif")) {
                        setForeground(SUCCESS_COLOR); // Vert
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(TEXT_MUTED); // Gris atténué
                    }
                } 
                // Colonne 5 : Type d'abonnement - couleurs spéciales pour VIP et Premium
                else if (column == 5) {
                    if (value.toString().equals("VIP")) {
                        setForeground(PURPLE_COLOR); // Violet pour VIP
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (value.toString().equals("Premium")) {
                        setForeground(INFO_COLOR); // Bleu pour Premium
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                
                return c;
            }
        });
        
        // ═══════════════════════════════════════════════════════════
        // CONFIGURATION DE LA LARGEUR DES COLONNES
        // ═══════════════════════════════════════════════════════════
        
        tableAdherents.getColumnModel().getColumn(0).setPreferredWidth(60);   // ID
        tableAdherents.getColumnModel().getColumn(1).setPreferredWidth(120);  // Nom
        tableAdherents.getColumnModel().getColumn(2).setPreferredWidth(120);  // Prénom
        tableAdherents.getColumnModel().getColumn(3).setPreferredWidth(200);  // Email (plus large)
        tableAdherents.getColumnModel().getColumn(4).setPreferredWidth(120);  // Téléphone
        tableAdherents.getColumnModel().getColumn(5).setPreferredWidth(100);  // Type
        tableAdherents.getColumnModel().getColumn(6).setPreferredWidth(120);  // Emprunts actifs
        tableAdherents.getColumnModel().getColumn(7).setPreferredWidth(90);   // Amendes
        tableAdherents.getColumnModel().getColumn(8).setPreferredWidth(90);   // Statut
        
        // ═══════════════════════════════════════════════════════════
        // SCROLL PANE POUR LA TABLE
        // ═══════════════════════════════════════════════════════════
        
        // Envelopper la table dans un JScrollPane pour permettre le défilement
        JScrollPane scrollPane = new JScrollPane(tableAdherents);
        scrollPane.setBorder(null); // Pas de bordure supplémentaire
        scrollPane.getViewport().setBackground(CARD_BG); // Fond blanc
        
        // Ajouter le scroll pane au conteneur de la table
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        
        // ═══════════════════════════════════════════════════════════
        // ASSEMBLAGE FINAL DU PANNEAU CENTRAL
        // ═══════════════════════════════════════════════════════════
        
        // Conteneur central qui combine la recherche/actions et la table
        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setBackground(BACKGROUND_COLOR);
        centerContainer.add(topContainer, BorderLayout.NORTH);   // Recherche + actions en haut
        centerContainer.add(tableContainer, BorderLayout.CENTER); // Table au centre
        
        // Ajout du conteneur central au panneau principal
        add(centerContainer, BorderLayout.CENTER);
    }
   
    /**
     * Crée un badge de statistique stylisé avec effet de gradient et survol.
     * Ces badges affichent des informations récapitulatives (Total, Actifs, Avec amendes).
     * 
     * @param label Texte du label (ex: "Total", "Actifs")
     * @param value Valeur à afficher (ex: "42")
     * @param color Couleur du badge
     * @return Un JLabel personnalisé avec effet visuel
     */
    private JLabel createStatBadge(String label, String value, Color color) {
    // Création d'un label personnalisé avec surcharge de paintComponent pour un rendu graphique avancé
    JLabel badge = new JLabel(label + ": " + value) {
        @Override
        protected void paintComponent(Graphics g) {
            // Conversion en Graphics2D pour accéder aux fonctionnalités avancées
            Graphics2D g2 = (Graphics2D) g.create();
            
            // Activation de l'antialiasing pour des bords lisses
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Création d'un gradient vertical (du haut vers le bas)
            // Du haut : couleur normale, vers le bas : couleur légèrement assombrie
            GradientPaint gradient = new GradientPaint(
                0, 0, color,                    // Point de départ (haut)
                0, getHeight(), darken(color, 0.1f) // Point d'arrivée (bas)
            );
            g2.setPaint(gradient);
            
            // Dessiner un rectangle arrondi avec le gradient
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8); // Coins arrondis de 8px

            // Ajouter un highlight (reflet lumineux) dans la moitié supérieure
            g2.setColor(new Color(255, 255, 255, 30)); // Blanc semi-transparent
            g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 8, 8);

            // Libérer les ressources graphiques
            g2.dispose();
            
            // Appeler la méthode parente pour dessiner le texte par-dessus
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
    
    // Centrer le texte horizontalement
    badge.setHorizontalAlignment(SwingConstants.CENTER);
    
    // Marges internes (padding) : 8px vertical, 16px horizontal
    badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    
    // Opaque à false pour permettre le fond personnalisé
    badge.setOpaque(false);
    
    // Curseur en forme de main pour indiquer qu'il est interactif
    badge.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // ═══════════════════════════════════════════════════════════
    // EFFET DE SURVOL (HOVER)
    // ═══════════════════════════════════════════════════════════
    
    badge.addMouseListener(new MouseAdapter() {
        // Variable pour suivre l'état de survol
        private boolean isHovered = false;

        /**
         * Quand la souris entre sur le badge, réduire légèrement le padding
         * pour créer un effet de "zoom in"
         */
        @Override
        public void mouseEntered(MouseEvent e) {
            isHovered = true;
            badge.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14)); // Padding réduit
            badge.repaint(); // Redessiner le composant
        }

        /**
         * Quand la souris quitte le badge, restaurer le padding normal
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
     * Recharge tous les adhérents depuis le service et met à jour les compteurs.
     * Cette méthode est appelée après chaque modification (ajout, modification, suppression).
     */
    public void actualiser() {
        // Récupération de la liste complète des adhérents depuis le service
        List<Adherent> adherents = bibliothequeService.getAdherents();
        
        // Affichage des adhérents dans la table
        afficherAdherents(adherents);
        
        // Calcul des statistiques avec les streams Java
        // Compter le nombre d'adhérents actifs
        long actifs = adherents.stream().filter(Adherent::isActif).count();
        
        // Compter le nombre d'adhérents ayant des amendes (solde > 0)
        long avecAmendes = adherents.stream().filter(a -> a.getSoldeAmendes() > 0).count();
        
        // Mise à jour des labels de statistiques
        lblTotal.setText("Total: " + adherents.size());
        lblActifs.setText("Actifs: " + actifs);
        lblAmendes.setText("Avec amendes: " + avecAmendes);
    }
    
    /**
     * Effectue une recherche d'adhérents selon les critères saisis.
     * Utilise le texte de recherche et le filtre sélectionné pour affiner les résultats.
     */
    private void rechercher() {
        // Récupération du texte de recherche (suppression des espaces en début/fin)
        String recherche = txtRecherche.getText().trim();
        
        // Utilisation du service de recherche pour trouver les adhérents correspondants
        List<Adherent> resultats = rechercheService.rechercherAdherent(recherche);
        
        // Application du filtre sélectionné dans la ComboBox
        String filtre = cmbFiltre.getSelectedItem().toString();
        
        if (filtre.equals("Actifs")) {
            // Garder uniquement les adhérents actifs
            resultats.removeIf(a -> !a.isActif());
        } else if (filtre.equals("Inactifs")) {
            // Garder uniquement les adhérents inactifs
            resultats.removeIf(Adherent::isActif);
        } else if (filtre.equals("Avec amendes")) {
            // Garder uniquement les adhérents ayant des amendes
            resultats.removeIf(a -> a.getSoldeAmendes() == 0);
        }
        // Si "Tous" est sélectionné, aucun filtre n'est appliqué
        
        // Affichage des résultats filtrés
        afficherAdherents(resultats);
    }
    
    /**
     * Affiche une liste d'adhérents dans la table.
     * Vide d'abord la table puis ajoute chaque adhérent comme une nouvelle ligne.
     * 
     * @param adherents Liste des adhérents à afficher
     */
    private void afficherAdherents(List<Adherent> adherents) {
        // Supprimer toutes les lignes existantes de la table
        modelAdherents.setRowCount(0);
        
        // Parcourir la liste des adhérents et créer une ligne pour chacun
        for (Adherent adherent : adherents) {
            // Création d'un tableau représentant une ligne du tableau
            Object[] row = {
                adherent.getId(),                                                    // Colonne 0: ID
                adherent.getNom(),                                                   // Colonne 1: Nom
                adherent.getPrenom(),                                                // Colonne 2: Prénom
                adherent.getEmail(),                                                 // Colonne 3: Email
                adherent.getTelephone(),                                             // Colonne 4: Téléphone
                adherent.getTypeAbonnement(),                                        // Colonne 5: Type
                adherent.getNombreEmpruntsActifs() + "/" + adherent.getLimiteEmprunts(), // Colonne 6: Emprunts (ex: "3/5")
                String.format("%.2fDH", adherent.getSoldeAmendes()),                // Colonne 7: Amendes formatées
                adherent.isActif() ? "✓ Actif" : "✗ Inactif"                       // Colonne 8: Statut avec icône
            };
            
            // Ajouter la ligne au modèle de la table
            modelAdherents.addRow(row);
        }
    }
    
    /**
     * Ouvre une boîte de dialogue pour ajouter un nouvel adhérent.
     * Affiche un formulaire avec tous les champs nécessaires, valide les données
     * et crée l'adhérent dans le système.
     */
    private void ajouterAdherent() {
        // ═══════════════════════════════════════════════════════════
        // CRÉATION DU PANNEAU DE FORMULAIRE
        // ═══════════════════════════════════════════════════════════
        
        // Panneau principal avec GridBagLayout pour un positionnement flexible
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Marges
        
        // Configuration du gestionnaire de placement (GridBagConstraints)
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Espacement entre les composants
        gbc.fill = GridBagConstraints.HORIZONTAL; // Remplir horizontalement
        gbc.weightx = 1.0; // Permettre l'expansion horizontale
        
        // ═══════════════════════════════════════════════════════════
        // CRÉATION DES CHAMPS DU FORMULAIRE
        // ═══════════════════════════════════════════════════════════
        
        JTextField txtNom = createModernTextField(20);
        JTextField txtPrenom = createModernTextField(20);
        JTextField txtEmail = createModernTextField(30);
        JTextField txtTelephone = createModernTextField(15);
        JTextField txtAdresse = createModernTextField(40);
        
        // ComboBox pour le type d'abonnement
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standard", "Premium", "VIP"});
        styleComboBox(cmbType);
        
        // ═══════════════════════════════════════════════════════════
        // AJOUT DES CHAMPS AU FORMULAIRE
        // ═══════════════════════════════════════════════════════════
        
        int row = 0; // Compteur de ligne
        addFormField(panel, gbc, row++, "Nom * :", txtNom);          // Champ obligatoire (*)
        addFormField(panel, gbc, row++, "Prénom * :", txtPrenom);    // Champ obligatoire (*)
        addFormField(panel, gbc, row++, "Email * :", txtEmail);      // Champ obligatoire (*)
        addFormField(panel, gbc, row++, "Téléphone :", txtTelephone); // Champ optionnel
        addFormField(panel, gbc, row++, "Adresse :", txtAdresse);    // Champ optionnel
        addFormField(panel, gbc, row++, "Type d'abonnement :", cmbType);
        
        // ═══════════════════════════════════════════════════════════
        // AFFICHAGE DE LA BOÎTE DE DIALOGUE
        // ═══════════════════════════════════════════════════════════
        
        int result = JOptionPane.showConfirmDialog(this, panel,
                "➕ Nouvel adhérent", 
                JOptionPane.OK_CANCEL_OPTION,      // Boutons OK et Annuler
                JOptionPane.PLAIN_MESSAGE);        // Pas d'icône par défaut
        
        // ═══════════════════════════════════════════════════════════
        // TRAITEMENT SI L'UTILISATEUR A CLIQUÉ SUR OK
        // ═══════════════════════════════════════════════════════════
        
        if (result == JOptionPane.OK_OPTION) {
            // Récupération et nettoyage des valeurs saisies
            String nom = txtNom.getText().trim();
            String prenom = txtPrenom.getText().trim();
            String email = txtEmail.getText().trim();
            
            // Validation : vérification que les champs obligatoires sont remplis
            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Les champs Nom, Prénom et Email sont obligatoires",
                        "Champs manquants", 
                        JOptionPane.WARNING_MESSAGE);
                return; // Sortir de la méthode sans créer l'adhérent
            }
            
            // Création de l'objet Adherent avec les informations obligatoires
            Adherent adherent = new Adherent(nom, prenom, email);
            
            // Ajout des informations optionnelles
            adherent.setTelephone(txtTelephone.getText().trim());
            adherent.setAdresse(txtAdresse.getText().trim());
            adherent.setTypeAbonnement(cmbType.getSelectedItem().toString());
            
            // Ajout de l'adhérent via le service
            bibliothequeService.ajouterAdherent(adherent);
            
            // Actualisation de la table pour afficher le nouvel adhérent
            actualiser();
            
            // Message de confirmation avec l'ID généré
            JOptionPane.showMessageDialog(this, 
                "✓ Adhérent ajouté avec succès !\n\nID: " + adherent.getId(),
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
        }
        // Si l'utilisateur a cliqué sur Annuler, rien ne se passe
    }
    
    /**
     * Méthode utilitaire pour ajouter un champ au formulaire avec son label.
     * Simplifie l'ajout de paires label/champ dans le GridBagLayout.
     * 
     * @param panel Panneau parent où ajouter le champ
     * @param gbc Contraintes de placement GridBag
     * @param row Numéro de ligne
     * @param label Texte du label
     * @param field Composant du champ (JTextField, JComboBox, etc.)
     */
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        // ═══════════════════════════════════════════════════════════
        // AJOUT DU LABEL (colonne 0)
        // ═══════════════════════════════════════════════════════════
        
        gbc.gridx = 0;           // Colonne 0 (gauche)
        gbc.gridy = row;         // Ligne spécifiée
        gbc.gridwidth = 1;       // Occuper une seule colonne
        gbc.weightx = 0.3;       // 30% de l'espace horizontal
        
        // Création du label avec style en gras
        JLabel lbl = createModernLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        panel.add(lbl, gbc);
        
        // ═══════════════════════════════════════════════════════════
        // AJOUT DU CHAMP (colonne 1)
        // ═══════════════════════════════════════════════════════════
        
        gbc.gridx = 1;           // Colonne 1 (droite)
        gbc.weightx = 0.7;       // 70% de l'espace horizontal
        
        panel.add(field, gbc);
    }
    
    /**
     * Ouvre une boîte de dialogue pour modifier un adhérent existant.
     * Pré-remplit le formulaire avec les données actuelles de l'adhérent sélectionné.
     */
    private void modifierAdherent() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        // Récupérer l'index de la ligne sélectionnée (-1 si aucune sélection)
        int selectedRow = tableAdherents.getSelectedRow();
        
        if (selectedRow == -1) {
            // Aucune ligne sélectionnée : afficher un message d'avertissement
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return; // Sortir de la méthode
        }
        
        // ═══════════════════════════════════════════════════════════
        // RÉCUPÉRATION DE L'ADHÉRENT
        // ═══════════════════════════════════════════════════════════
        
        // Récupérer l'ID de l'adhérent depuis la première colonne (colonne 0)
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        
        // Récupérer l'objet Adherent complet depuis le service
        Adherent adherent = bibliothequeService.getAdherentParId(id);
        
        // Si l'adhérent n'existe pas (cas d'erreur), sortir
        if (adherent == null) return;
        
        // ═══════════════════════════════════════════════════════════
        // CRÉATION DU FORMULAIRE DE MODIFICATION
        // ═══════════════════════════════════════════════════════════
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // ═══════════════════════════════════════════════════════════
        // CRÉATION ET PRÉ-REMPLISSAGE DES CHAMPS
        // ═══════════════════════════════════════════════════════════
        
        // Champ Nom - pré-rempli avec la valeur actuelle
        JTextField txtNom = createModernTextField(20);
        txtNom.setText(adherent.getNom());
        
        // Champ Prénom
        JTextField txtPrenom = createModernTextField(20);
        txtPrenom.setText(adherent.getPrenom());
        
        // Champ Email
        JTextField txtEmail = createModernTextField(30);
        txtEmail.setText(adherent.getEmail());
        
        // Champ Téléphone
        JTextField txtTelephone = createModernTextField(15);
        txtTelephone.setText(adherent.getTelephone());
        
        // Champ Adresse
        JTextField txtAdresse = createModernTextField(40);
        txtAdresse.setText(adherent.getAdresse());
        
        // ComboBox Type d'abonnement - pré-sélectionné
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standard", "Premium", "VIP"});
        styleComboBox(cmbType);
        cmbType.setSelectedItem(adherent.getTypeAbonnement());
        
        // Case à cocher pour le statut actif/inactif
        JCheckBox chkActif = new JCheckBox("Compte actif", adherent.isActif());
        chkActif.setBackground(CARD_BG);
        chkActif.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // ═══════════════════════════════════════════════════════════
        // AJOUT DES CHAMPS AU FORMULAIRE
        // ═══════════════════════════════════════════════════════════
        
        int row = 0;
        addFormField(panel, gbc, row++, "Nom :", txtNom);
        addFormField(panel, gbc, row++, "Prénom :", txtPrenom);
        addFormField(panel, gbc, row++, "Email :", txtEmail);
        addFormField(panel, gbc, row++, "Téléphone :", txtTelephone);
        addFormField(panel, gbc, row++, "Adresse :", txtAdresse);
        addFormField(panel, gbc, row++, "Type :", cmbType);
        addFormField(panel, gbc, row++, "Statut :", chkActif);
        
        // ═══════════════════════════════════════════════════════════
        // AFFICHAGE DE LA BOÎTE DE DIALOGUE
        // ═══════════════════════════════════════════════════════════
        
        int result = JOptionPane.showConfirmDialog(this, panel,
                "✏️ Modifier l'adhérent", 
                JOptionPane.OK_CANCEL_OPTION, 
                JOptionPane.PLAIN_MESSAGE);
        
        // ═══════════════════════════════════════════════════════════
        // TRAITEMENT SI L'UTILISATEUR A CLIQUÉ SUR OK
        // ═══════════════════════════════════════════════════════════
        
        if (result == JOptionPane.OK_OPTION) {
            // Mise à jour des informations de l'adhérent avec les nouvelles valeurs
            adherent.setNom(txtNom.getText().trim());
            adherent.setPrenom(txtPrenom.getText().trim());
            adherent.setEmail(txtEmail.getText().trim());
            adherent.setTelephone(txtTelephone.getText().trim());
            adherent.setAdresse(txtAdresse.getText().trim());
            adherent.setTypeAbonnement(cmbType.getSelectedItem().toString());
            adherent.setActif(chkActif.isSelected());
            
            // Actualiser la table pour refléter les modifications
            actualiser();
            
            // Message de confirmation
            JOptionPane.showMessageDialog(this, 
                "✓ Adhérent modifié avec succès !",
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Supprime l'adhérent sélectionné après confirmation.
     * Demande une confirmation avant de procéder à la suppression.
     */
    private void supprimerAdherent() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = tableAdherents.getSelectedRow();
        
        if (selectedRow == -1) {
            // Aucune ligne sélectionnée
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Récupération de l'ID de l'adhérent à supprimer
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        
        // ═══════════════════════════════════════════════════════════
        // DEMANDE DE CONFIRMATION
        // ═══════════════════════════════════════════════════════════
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer cet adhérent ?",
                "Confirmer la suppression", 
                JOptionPane.YES_NO_OPTION,         // Boutons Oui/Non
                JOptionPane.WARNING_MESSAGE);      // Icône d'avertissement
        
        // ═══════════════════════════════════════════════════════════
        // SUPPRESSION SI CONFIRMÉ
        // ═══════════════════════════════════════════════════════════
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Tentative de suppression via le service
                bibliothequeService.supprimerAdherent(id);
                
                // Actualisation de la table
                actualiser();
                
                // Message de succès
                JOptionPane.showMessageDialog(this, 
                    "✓ Adhérent supprimé !",
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (AdherentInexistantException | IllegalStateException e) {
                // Gestion des erreurs :
                // - AdherentInexistantException : l'adhérent n'existe pas
                // - IllegalStateException : l'adhérent a des emprunts en cours
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Erreur", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
        // Si l'utilisateur a cliqué sur Non, rien ne se passe
    }
    
    /**
     * Affiche les détails complets d'un adhérent dans une boîte de dialogue.
     * Présente toutes les informations de l'adhérent dans un format structuré et lisible.
     */
    private void afficherDetails() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = tableAdherents.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Récupération de l'adhérent
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);
        
        if (adherent != null) {
            // ═══════════════════════════════════════════════════════════
            // CONSTRUCTION DU TEXTE DE DÉTAILS
            // ═══════════════════════════════════════════════════════════
            
            StringBuilder details = new StringBuilder();
            
            // Section : INFORMATIONS PERSONNELLES
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     INFORMATIONS PERSONNELLES                 ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  ID : ").append(adherent.getId()).append("\n");
            details.append("  Nom complet : ").append(adherent.getNom()).append(" ")
                   .append(adherent.getPrenom()).append("\n");
            details.append("  Email : ").append(adherent.getEmail()).append("\n");
            details.append("  Téléphone : ").append(adherent.getTelephone()).append("\n");
            details.append("  Adresse : ").append(adherent.getAdresse()).append("\n\n");
            
            // Section : ABONNEMENT
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     ABONNEMENT                                ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  Type : ").append(adherent.getTypeAbonnement()).append("\n");
            details.append("  Date d'inscription : ").append(adherent.getDateInscription()).append("\n");
            details.append("  Statut : ").append(adherent.isActif() ? "✓ Actif" : "✗ Inactif").append("\n");
            details.append("  Limite d'emprunts : ").append(adherent.getLimiteEmprunts()).append("\n\n");
            
            // Section : ACTIVITÉ
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     ACTIVITÉ                                  ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  Emprunts actifs : ").append(adherent.getNombreEmpruntsActifs()).append("\n");
            details.append("  Total emprunts : ").append(adherent.getEmprunts().size()).append("\n");
            details.append("  Solde amendes : ").append(String.format("%.2f€", adherent.getSoldeAmendes())).append("\n");
            
            // ═══════════════════════════════════════════════════════════
            // CRÉATION DE LA ZONE DE TEXTE POUR L'AFFICHAGE
            // ═══════════════════════════════════════════════════════════
            
            // JTextArea pour afficher le texte formaté
            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);                           // Non éditable
            textArea.setFont(new Font("Consolas", Font.PLAIN, 13)); // Police monospace
            textArea.setBackground(new Color(250, 250, 250));      // Fond gris très clair
            textArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Envelopper dans un JScrollPane pour permettre le défilement
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 500)); // Taille de la fenêtre
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
            
            // ═══════════════════════════════════════════════════════════
            // AFFICHAGE DE LA BOÎTE DE DIALOGUE
            // ═══════════════════════════════════════════════════════════
            
            JOptionPane.showMessageDialog(this, scrollPane,
                    "👁️ Détails de l'adhérent", 
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Permet de payer (totalement ou partiellement) l'amende d'un adhérent.
     * Demande le montant à payer et met à jour le solde de l'adhérent.
     */
    private void payerAmende() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = tableAdherents.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Récupération de l'adhérent
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);
        
        if (adherent != null) {
            // ═══════════════════════════════════════════════════════════
            // VÉRIFICATION DU SOLDE D'AMENDES
            // ═══════════════════════════════════════════════════════════
            
            if (adherent.getSoldeAmendes() == 0) {
                // Pas d'amendes à payer
                JOptionPane.showMessageDialog(this, 
                    "Cet adhérent n'a pas d'amendes à payer", 
                    "Aucune amende",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // ═══════════════════════════════════════════════════════════
            // DEMANDE DU MONTANT À PAYER
            // ═══════════════════════════════════════════════════════════
            
            // Affichage du solde actuel et demande du montant
            String input = JOptionPane.showInputDialog(this,
                    String.format("Solde actuel : %.2f€\n\nMontant à payer :", 
                                adherent.getSoldeAmendes()),
                    "💰 Paiement d'amende",
                    JOptionPane.PLAIN_MESSAGE);
            
            // ═══════════════════════════════════════════════════════════
            // TRAITEMENT DU PAIEMENT
            // ═══════════════════════════════════════════════════════════
            
            if (input != null && !input.trim().isEmpty()) {
                try {
                    // Conversion du texte saisi en nombre décimal
                    double montant = Double.parseDouble(input.trim());
                    
                    // Validation : le montant doit être positif
                    if (montant <= 0) {
                        JOptionPane.showMessageDialog(this, 
                            "Le montant doit être positif",
                            "Montant invalide", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    // Enregistrement du paiement
                    adherent.payerAmende(montant);
                    
                    // Actualisation de la table
                    actualiser();
                    
                    // Message de confirmation avec le nouveau solde
                    JOptionPane.showMessageDialog(this,
                            String.format("✓ Paiement enregistré !\n\nNouveau solde : %.2f€", 
                                        adherent.getSoldeAmendes()),
                            "Succès", 
                            JOptionPane.INFORMATION_MESSAGE);
                    
                } catch (NumberFormatException e) {
                    // Erreur si le texte saisi n'est pas un nombre valide
                    JOptionPane.showMessageDialog(this, 
                        "Veuillez entrer un montant valide",
                        "Erreur de format", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            // Si l'utilisateur a annulé ou laissé vide, rien ne se passe
        }
    }
}