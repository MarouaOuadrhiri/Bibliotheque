package bibliotheque.gui;

import bibliotheque.model.*;
import bibliotheque.service.*;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * CRUDLivresPanel - VERSION ULTRA MODERNE & PROFESSIONNELLE
 * Interface élégante pour la gestion complète des livres
 * 
 * Cette classe représente le panneau principal de gestion des livres dans l'application
 * de bibliothèque. Elle fournit une interface graphique moderne pour gérer l'ensemble
 * du catalogue de livres (Romans et Thèses).
 * 
 * Fonctionnalités principales :
 * - Affichage du catalogue complet dans un tableau stylisé
 * - Recherche et filtrage avancé des livres (par type, disponibilité, titre, auteur)
 * - Ajout de nouveaux livres (Romans ou Thèses) avec formulaires adaptés
 * - Modification des informations des livres existants
 * - Suppression de livres (avec vérification de disponibilité)
 * - Affichage des détails complets d'un livre
 * - Système de notation des livres (0-5 étoiles)
 * - Affichage de statistiques en temps réel (Total, Disponibles, Empruntés)
 * - Support du polymorphisme : gestion différenciée des Romans et Thèses
 */
public class CRUDLivresPanel extends JPanel {
    // ═══════════════════════════════════════════════════════════
    // ATTRIBUTS DE LA CLASSE
    // ═══════════════════════════════════════════════════════════
    
    /** Service principal pour gérer toutes les opérations sur les livres */
    private BibliothequeService bibliothequeService;
    
    /** Service spécialisé pour les opérations de recherche de livres */
    private RechercheService rechercheService;
    
    /** Composant JTable pour afficher le catalogue de livres sous forme de tableau */
    private JTable table;
    
    /** Modèle de données du tableau, gère les lignes et colonnes du catalogue */
    private DefaultTableModel tableModel;
    
    /** Champ de texte pour saisir les critères de recherche (titre, auteur, etc.) */
    private JTextField txtRecherche;
    
    /** Liste déroulante pour filtrer par type de livre (Tous, Roman, Thèse) */
    private JComboBox<String> cmbType;
    
    /** Liste déroulante pour filtrer par disponibilité (Tous, Disponible, Emprunté) */
    private JComboBox<String> cmbDisponibilite;
    
    /** Label affichant le nombre total de livres dans le catalogue */
    private JLabel lblTotal;
    
    /** Label affichant le nombre de livres disponibles (non empruntés) */
    private JLabel lblDisponibles;
    
    /** Label affichant le nombre de livres actuellement empruntés */
    private JLabel lblEmpruntes;
    
    // ═══════════════════════════════════════════════════════════
    // PALETTE DE COULEURS PROFESSIONNELLE
    // Ces constantes définissent le thème visuel cohérent de l'application
    // ═══════════════════════════════════════════════════════════
    
    /** Couleur principale (violet/indigo) - utilisée pour les éléments principaux */
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229);
    
    /** Couleur secondaire (rose) - utilisée pour les actions secondaires */
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153);
    
    /** Couleur de succès (vert) - pour les livres disponibles et validations */
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    
    /** Couleur de danger (rouge) - pour les suppressions et livres empruntés */
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    
    /** Couleur d'avertissement (orange) - pour les notes et actions nécessitant attention */
    private static final Color WARNING_COLOR = new Color(245, 158, 11);
    
    /** Couleur d'information (bleu) - pour les modifications et actions informatives */
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    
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
     * Constructeur de la classe CRUDLivresPanel.
     * Initialise le panneau avec les services nécessaires et configure l'interface utilisateur.
     * 
     * @param bibliothequeService Service principal pour gérer les opérations sur les livres
     * @param rechercheService Service pour effectuer les recherches dans le catalogue
     */
    public CRUDLivresPanel(BibliothequeService bibliothequeService, 
                           RechercheService rechercheService) {
        // Stockage des références des services pour utilisation dans toutes les méthodes
        this.bibliothequeService = bibliothequeService;
        this.rechercheService = rechercheService;
        
        // Application du thème visuel natif du système d'exploitation
        // Cela permet à l'application de s'intégrer visuellement avec l'OS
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
     * Le bouton possède des effets de survol, pression et relâchement pour une meilleure UX.
     * 
     * @param text Texte à afficher sur le bouton (peut inclure des émojis Unicode)
     * @param bgColor Couleur de fond du bouton
     * @return Un JButton stylisé avec effets visuels interactifs
     */
    private JButton createModernButton(String text, Color bgColor) {
        // Création du bouton avec le texte fourni
        JButton button = new JButton(text);
        
        // Configuration de la police : Segoe UI emoji pour supporter les émojis, gras, taille 13
        button.setFont(new Font("Segoe UI emoji", Font.BOLD, 13));
        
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
     * Applique un style moderne à une ComboBox (liste déroulante) avec bordures arrondies.
     * Cette version utilise une bordure personnalisée avec antialiasing pour des coins arrondis.
     * 
     * @param combo La ComboBox à styliser
     */
    private void styleComboBox(JComboBox<?> combo) {
        // Police moderne et légèrement plus grande
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Fond blanc comme les cartes
        combo.setBackground(CARD_BG);
        
        // Bordure composée : bordure arrondie personnalisée + marges internes
        combo.setBorder(BorderFactory.createCompoundBorder(
            // Bordure externe personnalisée avec coins arrondis
            new AbstractBorder() {
                /**
                 * Dessine une bordure arrondie avec antialiasing pour des bords lisses
                 */
                @Override
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                    Graphics2D g2 = (Graphics2D) g;
                    // Activation de l'antialiasing pour des bords lisses
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BORDER_COLOR);
                    g2.setStroke(new BasicStroke(1));
                    // Dessiner un rectangle arrondi avec rayon de 8px
                    g2.drawRoundRect(x, y, width - 1, height - 1, 8, 8);
                }

                /**
                 * Définit les marges de la bordure (1px de chaque côté)
                 */
                @Override
                public Insets getBorderInsets(Component c) {
                    return new Insets(1, 1, 1, 1);
                }

                /**
                 * Méthode alternative pour définir les marges
                 */
                @Override
                public Insets getBorderInsets(Component c, Insets insets) {
                    insets.left = insets.right = insets.top = insets.bottom = 1;
                    return insets;
                }
            },
            // Bordure interne vide pour le padding
            BorderFactory.createEmptyBorder(5, 7, 6, 5)
        ));
    }
    
    // Note : méthode commentée - version simple du label
    // private JLabel createModernLabel(String text) {
    //     JLabel label = new JLabel(text);
    //     label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    //     label.setForeground(TEXT_DARK);
    //     return label;
    // }
    
    /**
     * Crée un label (étiquette) moderne avec style cohérent et en gras.
     * Cette version améliorée utilise une police en gras et ajoute une marge basse.
     * 
     * @param text Texte à afficher dans le label
     * @return Un JLabel stylisé avec police en gras et marge basse
     */
    private JLabel createModernLabel(String text) {
        JLabel label = new JLabel(text);
        
        // Police moderne en GRAS pour les labels de formulaire
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Couleur de texte foncée pour un bon contraste
        label.setForeground(TEXT_DARK);
        
        // Marge basse de 5px pour espacer du champ suivant
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        
        return label;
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
     * Initialise et construit toute l'interface utilisateur du panneau des livres.
     * Cette méthode crée tous les composants visuels : en-tête, recherche, filtres,
     * table, boutons d'action, etc. L'interface est organisée en plusieurs sections
     * pour une meilleure lisibilité et expérience utilisateur.
     */
    private void initUI() {
        // Configuration du layout principal : BorderLayout avec espacement de 15px
        setLayout(new BorderLayout(15, 15));
        
        // Marges externes du panneau : 20px de chaque côté pour aérer l'interface
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Couleur de fond générale (gris très clair)
        setBackground(BACKGROUND_COLOR);
        
        // ═══════════════════════════════════════════════════════════
        // HEADER AVEC TITRE ET STATISTIQUES RAPIDES
        // Section d'en-tête affichant le titre et les statistiques du catalogue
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
        JLabel titleLabel = new JLabel("📚 Gestion des Livres");
        titleLabel.setFont(new Font("Segoe UI emoji", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT); // Alignement à gauche
        
        // Sous-titre descriptif en police plus petite et couleur atténuée
        JLabel subtitleLabel = new JLabel("Gérez votre catalogue de livres");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        // Ajout du titre et sous-titre au panneau avec espacement vertical
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5)); // Espace de 5px entre titre et sous-titre
        titlePanel.add(subtitleLabel);
        
        // ═══════════════════════════════════════════════════════════
        // MINI STATISTIQUES RAPIDES (côté droit de l'en-tête)
        // Badges affichant les statistiques du catalogue en temps réel
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les badges de statistiques, alignés à droite
        JPanel statsQuickPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsQuickPanel.setBackground(BACKGROUND_COLOR);
        
        // Création des trois badges de statistiques avec différentes couleurs
        lblTotal = createStatBadge("Total", "0", PRIMARY_COLOR);           // Badge total (violet)
        lblDisponibles = createStatBadge("Disponibles", "0", SUCCESS_COLOR); // Badge disponibles (vert)
        lblEmpruntes = createStatBadge("Empruntés", "0", WARNING_COLOR);   // Badge empruntés (orange)
        
        // Ajout des badges au panneau de statistiques
        statsQuickPanel.add(lblTotal);
        statsQuickPanel.add(lblDisponibles);
        statsQuickPanel.add(lblEmpruntes);
        
        // Assemblage de l'en-tête : titre à gauche, statistiques à droite
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(statsQuickPanel, BorderLayout.EAST);
        
        // Ajout de l'en-tête complet en haut du panneau principal
        add(headerPanel, BorderLayout.NORTH);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU DE RECHERCHE ET FILTRES
        // Permet de rechercher et filtrer les livres selon différents critères
        // ═══════════════════════════════════════════════════════════
        
        // Panneau de recherche avec fond blanc (style carte)
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(CARD_BG);
        
        // Bordure composée : ligne externe + marges internes
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 10, 12, 10)
        ));
        
        // Panneau pour les champs de recherche et filtres (côté gauche)
        JPanel searchFieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchFieldsPanel.setBackground(CARD_BG);
        
        // Icône de recherche (émoji loupe)
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI emoji", Font.PLAIN, 12));
        searchFieldsPanel.add(searchIcon);
        
        // Champ de recherche textuelle
        searchFieldsPanel.add(createModernLabel("Rechercher :"));
        txtRecherche = createModernTextField(8);
        txtRecherche.addActionListener(e -> rechercher()); // Recherche lors de la pression d'Entrée
        searchFieldsPanel.add(txtRecherche);
        
        // Espacement horizontal
        searchFieldsPanel.add(Box.createHorizontalStrut(5));
        
        // Filtre par type de livre (Tous, Roman, Thèse)
        searchFieldsPanel.add(createModernLabel("Type :"));
        cmbType = new JComboBox<>(new String[]{"Tous", "Roman", "Thèse"});
        styleComboBox(cmbType);
        searchFieldsPanel.add(cmbType);
        
        // Espacement horizontal
        searchFieldsPanel.add(Box.createHorizontalStrut(10));
        
        // Filtre par disponibilité (Tous, Disponible, Emprunté)
        searchFieldsPanel.add(createModernLabel("Disponibilité :"));
        cmbDisponibilite = new JComboBox<>(new String[]{"Tous", "Disponible", "Emprunté"});
        styleComboBox(cmbDisponibilite);
        searchFieldsPanel.add(cmbDisponibilite);
        
        // Panneau pour les boutons de recherche (côté droit)
        JPanel searchButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchButtonsPanel.setBackground(CARD_BG);
        
        // Bouton "Rechercher"
        JButton btnRechercher = createModernButton("🔍 Rechercher", PRIMARY_COLOR);
        btnRechercher.addActionListener(e -> rechercher());
        
        // Bouton "Réinitialiser" pour effacer tous les filtres
        JButton btnReset = createModernButton("↻ Réinitialiser", SECONDARY_COLOR);
        btnReset.addActionListener(e -> { 
            txtRecherche.setText("");          // Vider le champ de recherche
            cmbType.setSelectedIndex(0);       // Remettre sur "Tous"
            cmbDisponibilite.setSelectedIndex(0); // Remettre sur "Tous"
            actualiser();                       // Recharger tous les livres
        });
        
        // Ajout des boutons au panneau
        searchButtonsPanel.add(btnRechercher);
        searchButtonsPanel.add(btnReset);
        
        // Assemblage du panneau de recherche
        searchPanel.add(searchFieldsPanel, BorderLayout.WEST);
        searchPanel.add(searchButtonsPanel, BorderLayout.EAST);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU D'ACTIONS CRUD
        // Contient les boutons pour créer, modifier, supprimer, consulter et noter les livres
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les boutons d'action, alignés à droite
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        actionsPanel.setBackground(CARD_BG);
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 18, 0, 18)
        ));
        
        // Création des boutons d'action avec différentes couleurs selon leur fonction
        JButton btnAjouter = createModernButton("➕ Ajouter", PRIMARY_COLOR);     // Ajouter (violet)
        JButton btnModifier = createModernButton("✏️ Modifier", INFO_COLOR);     // Modifier (bleu)
        JButton btnSupprimer = createModernButton("🗑️ Supprimer", DANGER_COLOR); // Supprimer (rouge)
        JButton btnDetails = createModernButton("👁️ Détails", SUCCESS_COLOR);   // Détails (vert)
        JButton btnNoter = createModernButton("⭐ Noter", WARNING_COLOR);        // Noter (orange)
        
        // Association des actions aux boutons
        btnAjouter.addActionListener(e -> ajouterLivre());
        btnModifier.addActionListener(e -> modifierLivre());
        btnSupprimer.addActionListener(e -> supprimerLivre());
        btnDetails.addActionListener(e -> afficherDetails());
        btnNoter.addActionListener(e -> noterLivre());
        
        // Ajout des boutons au panneau d'actions
        actionsPanel.add(btnAjouter);
        actionsPanel.add(btnModifier);
        actionsPanel.add(btnSupprimer);
        actionsPanel.add(btnDetails);
        actionsPanel.add(btnNoter);
        
        // Conteneur pour recherche + actions (empilés verticalement)
        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setBackground(BACKGROUND_COLOR);
        topContainer.add(searchPanel, BorderLayout.NORTH);    // Recherche en haut
        topContainer.add(actionsPanel, BorderLayout.SOUTH);   // Actions en bas
        
        // ═══════════════════════════════════════════════════════════
        // TABLE ULTRA MODERNE
        // Affiche tous les livres du catalogue avec leurs détails
        // ═══════════════════════════════════════════════════════════
        
        // Conteneur pour la table
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(CARD_BG);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        // Définition des colonnes du tableau
        String[] colonnes = {"ID", "Type", "Titre", "Auteur", "Année", "ISBN", 
                           "Disponible", "Emplacement", "Note", "Emprunts"};
        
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
        // HEADER ULTRA MODERNE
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
        // RENDERER AVEC ALTERNANCE MODERNE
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
                // Colonnes 0,4,6,7,8,9 : centrées (ID, Année, Disponible, Emplacement, Note, Emprunts)
                // Autres colonnes : alignées à gauche (Type, Titre, Auteur, ISBN)
                if (column == 0 || column == 4 || column == 6 || 
                    column == 7 || column == 8 || column == 9) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                // ═══════════════════════════════════════════════════════════
                // MISE EN ÉVIDENCE DES VALEURS IMPORTANTES
                // Coloration spéciale selon le contenu pour une meilleure lisibilité
                // ═══════════════════════════════════════════════════════════
                
                // Colonne 6 : Disponibilité
                if (column == 6) {
                    if (value.toString().equals("✓")) {
                        // Livre disponible : vert (succès)
                        setForeground(SUCCESS_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        // Livre emprunté : rouge (danger)
                        setForeground(DANGER_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                } 
                // Colonne 8 : Note
                else if (column == 8) {
                    // Note en orange (avertissement) et en gras pour attirer l'attention
                    setForeground(WARNING_COLOR);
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
        table.getColumnModel().getColumn(1).setPreferredWidth(80);   // Type
        table.getColumnModel().getColumn(2).setPreferredWidth(280);  // Titre (large, peut être long)
        table.getColumnModel().getColumn(3).setPreferredWidth(180);  // Auteur
        table.getColumnModel().getColumn(4).setPreferredWidth(70);   // Année
        table.getColumnModel().getColumn(5).setPreferredWidth(130);  // ISBN
        table.getColumnModel().getColumn(6).setPreferredWidth(90);   // Disponible
        table.getColumnModel().getColumn(7).setPreferredWidth(100);  // Emplacement
        table.getColumnModel().getColumn(8).setPreferredWidth(80);   // Note
        table.getColumnModel().getColumn(9).setPreferredWidth(90);   // Emprunts
        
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
        
        // Conteneur central qui combine la recherche/actions et la table
        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setBackground(BACKGROUND_COLOR);
        centerContainer.add(topContainer, BorderLayout.NORTH);      // Recherche + actions en haut
        centerContainer.add(tableContainer, BorderLayout.CENTER);   // Table au centre
        
        // Ajout du conteneur central au panneau principal
        add(centerContainer, BorderLayout.CENTER);
    }

    /**
     * Crée un badge de statistique stylisé avec effet de gradient et survol.
     * Ces badges affichent des informations récapitulatives (Total, Disponibles, Empruntés).
     * Version avancée avec rendu graphique personnalisé pour un aspect plus professionnel.
     * 
     * @param label Texte du label (ex: "Total", "Disponibles", "Empruntés")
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
     * Recharge tous les livres depuis le service et met à jour les compteurs.
     * Cette méthode peut être appelée de l'extérieur (public) ou en interne.
     */
    public void actualiser() {
        // Récupération de la liste complète des livres depuis le service
        List<Livre> livres = bibliothequeService.getCatalogue();
        
        // Affichage des livres dans la table
        afficherLivres(livres);
        
        // ═══════════════════════════════════════════════════════════
        // MISE À JOUR DES BADGES DE STATISTIQUES
        // ═══════════════════════════════════════════════════════════
        
        // Calcul du nombre de livres disponibles avec les streams Java
        long disponibles = livres.stream().filter(Livre::isDisponible).count();
        
        // Calcul du nombre de livres empruntés (total - disponibles)
        long empruntes = livres.size() - disponibles;
        
        // Mise à jour des labels de statistiques
        lblTotal.setText("Total: " + livres.size());
        lblDisponibles.setText("Disponibles: " + disponibles);
        lblEmpruntes.setText("Empruntés: " + empruntes);
    }
    
    /**
     * Effectue une recherche avancée de livres selon les critères saisis.
     * Utilise le texte de recherche et les filtres sélectionnés pour affiner les résultats.
     * Cette méthode combine recherche textuelle, filtre par type et filtre par disponibilité.
     */
    private void rechercher() {
        // Récupération du texte de recherche (suppression des espaces en début/fin)
        String recherche = txtRecherche.getText().trim();
        
        // Récupération du type sélectionné dans la ComboBox
        String type = cmbType.getSelectedItem().toString();
        
        // Traitement du filtre de disponibilité
        Boolean disponible = null;  // null = tous les livres
        
        String disp = cmbDisponibilite.getSelectedItem().toString();
        if (disp.equals("Disponible")) disponible = true;      // Seulement les livres disponibles
        else if (disp.equals("Emprunté")) disponible = false;  // Seulement les livres empruntés
        // Si "Tous" est sélectionné, disponible reste null
        
        // Appel du service de recherche avec tous les critères
        // Le texte de recherche est utilisé pour le titre ET l'auteur (deux premiers paramètres)
        // null pour l'ISBN (troisième paramètre)
        List<Livre> resultats = rechercheService.rechercheAvancee(
                recherche, recherche, null, type, disponible);
        
        // Affichage des résultats filtrés
        afficherLivres(resultats);
    }
    
    /**
     * Affiche une liste de livres dans la table.
     * Vide d'abord la table puis ajoute chaque livre comme une nouvelle ligne.
     * 
     * @param livres Liste des livres à afficher
     */
    private void afficherLivres(List<Livre> livres) {
        // Supprimer toutes les lignes existantes de la table
        tableModel.setRowCount(0);
        
        // Parcourir la liste des livres et créer une ligne pour chacun
        for (Livre livre : livres) {
            // Création d'un tableau représentant une ligne du tableau
            Object[] row = {
                livre.getId(),                                    // Colonne 0: ID
                livre.getType(),                                  // Colonne 1: Type (Roman/Thèse)
                livre.getTitre(),                                 // Colonne 2: Titre
                livre.getAuteur(),                                // Colonne 3: Auteur
                livre.getAnneePublication(),                      // Colonne 4: Année
                livre.getIsbn(),                                  // Colonne 5: ISBN
                livre.isDisponible() ? "✓" : "✗",                // Colonne 6: Disponibilité (✓/✗)
                livre.getEmplacement(),                           // Colonne 7: Emplacement
                String.format("%.1f ⭐", livre.getNote()),        // Colonne 8: Note avec étoile
                livre.getNombreEmprunts()                         // Colonne 9: Nombre d'emprunts
            };
            
            // Ajouter la ligne au modèle de la table
            tableModel.addRow(row);
        }
    }
    
    /**
     * Ouvre une boîte de dialogue pour ajouter un nouveau livre.
     * Affiche un formulaire dynamique qui s'adapte au type de livre choisi (Roman ou Thèse).
     * Les champs spécifiques s'affichent ou se masquent selon le type sélectionné.
     */
    private void ajouterLivre() {
        // ═══════════════════════════════════════════════════════════
        // CRÉATION DE LA FENÊTRE DE DIALOGUE MODALE
        // ═══════════════════════════════════════════════════════════
        
        // Création d'une boîte de dialogue modale (bloque l'interaction avec la fenêtre principale)
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Ajouter un livre", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        // Panneau principal avec fond blanc
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Marges généreuses
        
        // ═══════════════════════════════════════════════════════════
        // EN-TÊTE DU DIALOGUE
        // ═══════════════════════════════════════════════════════════
        
        // Panneau d'en-tête avec titre et sous-titre empilés verticalement
        JPanel headerDialog = new JPanel();
        headerDialog.setLayout(new BoxLayout(headerDialog, BoxLayout.Y_AXIS));
        headerDialog.setBackground(CARD_BG);
        headerDialog.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Titre de la boîte de dialogue
        JLabel dialogTitle = new JLabel("➕ Nouveau Livre");
        dialogTitle.setFont(new Font("Segoe UI emoji", Font.BOLD, 13));
        dialogTitle.setForeground(TEXT_DARK);
        dialogTitle.setAlignmentX(LEFT_ALIGNMENT);
        
        // Sous-titre explicatif
        JLabel dialogSubtitle = new JLabel("Ajoutez un nouveau livre à votre catalogue");
        dialogSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dialogSubtitle.setForeground(TEXT_MUTED);
        dialogSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        
        // Ajout du titre et sous-titre à l'en-tête
        headerDialog.add(dialogTitle);
        headerDialog.add(Box.createVerticalStrut(5));
        headerDialog.add(dialogSubtitle);
        
        mainPanel.add(headerDialog, BorderLayout.NORTH);
        
        // ═══════════════════════════════════════════════════════════
        // FORMULAIRE PRINCIPAL
        // ═══════════════════════════════════════════════════════════
        
        // Panneau de formulaire avec GridBagLayout pour un positionnement flexible
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        
        // Configuration du gestionnaire de placement
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Espacement entre les composants
        gbc.fill = GridBagConstraints.HORIZONTAL; // Remplir horizontalement
        gbc.weightx = 1.0; // Permettre l'expansion horizontale
        
        // ═══════════════════════════════════════════════════════════
        // SÉLECTION DU TYPE DE LIVRE
        // ═══════════════════════════════════════════════════════════
        
        // ComboBox pour choisir entre Roman et Thèse
        JComboBox<String> cmbTypeLivre = new JComboBox<>(new String[]{"Roman", "Thèse"});
        styleComboBox(cmbTypeLivre);
        
        // ═══════════════════════════════════════════════════════════
        // CHAMPS COMMUNS (pour tous les types de livres)
        // ═══════════════════════════════════════════════════════════
        
        JTextField txtTitre = createModernTextField(15);
        JTextField txtAuteur = createModernTextField(15);
        JTextField txtAnnee = createModernTextField(5);
        JTextField txtIsbn = createModernTextField(5);
        JTextField txtEmplacement = createModernTextField(5);
        
        // ═══════════════════════════════════════════════════════════
        // CHAMPS SPÉCIFIQUES AUX ROMANS
        // ═══════════════════════════════════════════════════════════
        
        JTextField txtGenre = createModernTextField(10);
        JTextField txtPages = createModernTextField(10);
        
        // ═══════════════════════════════════════════════════════════
        // CHAMPS SPÉCIFIQUES AUX THÈSES
        // ═══════════════════════════════════════════════════════════
        
        JTextField txtDomaine = createModernTextField(10);
        JTextField txtUniversite = createModernTextField(20);
        JTextField txtDirecteur = createModernTextField(20);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAUX SPÉCIFIQUES (ROMAN ET THÈSE)
        // Affichés/masqués selon le type sélectionné
        // ═══════════════════════════════════════════════════════════
        
        // Panneau pour les informations spécifiques aux Romans
        JPanel panelRoman = createFieldsetPanel("Informations Roman", PRIMARY_COLOR);
        panelRoman.setLayout(new GridLayout(2, 2, 12, 12)); // Grille 2x2
        panelRoman.add(createModernLabel("Genre :"));
        panelRoman.add(txtGenre);
        panelRoman.add(createModernLabel("Nombre de pages :"));
        panelRoman.add(txtPages);
        
        // Panneau pour les informations spécifiques aux Thèses
        JPanel panelThese = createFieldsetPanel("Informations Thèse", PRIMARY_COLOR);
        panelThese.setLayout(new GridLayout(3, 2, 12, 12)); // Grille 3x2
        panelThese.add(createModernLabel("Domaine :"));
        panelThese.add(txtDomaine);
        panelThese.add(createModernLabel("Université :"));
        panelThese.add(txtUniversite);
        panelThese.add(createModernLabel("Directeur de thèse :"));
        panelThese.add(txtDirecteur);
        panelThese.setVisible(false); // Masqué par défaut (Roman est sélectionné)
        
        // ═══════════════════════════════════════════════════════════
        // GESTION DYNAMIQUE DE L'AFFICHAGE DES PANNEAUX
        // ═══════════════════════════════════════════════════════════
        
        // Écouteur pour afficher/masquer les panneaux selon le type sélectionné
        cmbTypeLivre.addActionListener(e -> {
            boolean isRoman = cmbTypeLivre.getSelectedItem().equals("Roman");
            panelRoman.setVisible(isRoman);      // Afficher Roman si Roman est sélectionné
            panelThese.setVisible(!isRoman);     // Afficher Thèse si Thèse est sélectionnée
            dialog.pack();                        // Réajuster la taille de la fenêtre
        });
        
        // ═══════════════════════════════════════════════════════════
        // AJOUT DES CHAMPS AU FORMULAIRE
        // ═══════════════════════════════════════════════════════════
        
        int row = 0; // Compteur de ligne
        addFormField(formPanel, gbc, row++, "Type de livre :", cmbTypeLivre);
        addFormField(formPanel, gbc, row++, "Titre * :", txtTitre);          // Champ obligatoire
        addFormField(formPanel, gbc, row++, "Auteur * :", txtAuteur);        // Champ obligatoire
        addFormField(formPanel, gbc, row++, "Année de publication * :", txtAnnee); // Champ obligatoire
        addFormField(formPanel, gbc, row++, "ISBN * :", txtIsbn);            // Champ obligatoire
        addFormField(formPanel, gbc, row++, "Emplacement :", txtEmplacement); // Champ optionnel
        
        // Ajout des panneaux spécifiques (sur toute la largeur)
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2; // Occuper les 2 colonnes
        formPanel.add(panelRoman, gbc);
        
        gbc.gridy = row++;
        formPanel.add(panelThese, gbc);
        
        // ═══════════════════════════════════════════════════════════
        // SCROLL PANE POUR LE FORMULAIRE
        // Permet de faire défiler si le formulaire est trop grand
        // ═══════════════════════════════════════════════════════════
        
        JScrollPane scrollForm = new JScrollPane(formPanel);
        scrollForm.setBorder(null);
        scrollForm.getVerticalScrollBar().setUnitIncrement(10); // Vitesse de défilement
        
        mainPanel.add(scrollForm, BorderLayout.CENTER);
        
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
                // Récupération et nettoyage des valeurs communes
                String titre = txtTitre.getText().trim();
                String auteur = txtAuteur.getText().trim();
                int annee = Integer.parseInt(txtAnnee.getText().trim());
                String isbn = txtIsbn.getText().trim();
                String emplacement = txtEmplacement.getText().trim();
                
                // Validation : vérification que les champs obligatoires sont remplis
                if (titre.isEmpty() || auteur.isEmpty() || isbn.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Tous les champs marqués * sont obligatoires", 
                        "Champs manquants", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Création de l'objet Livre approprié selon le type
                Livre livre;
                if (cmbTypeLivre.getSelectedItem().equals("Roman")) {
                    // Création d'un Roman
                    String genre = txtGenre.getText().trim();
                    int pages = Integer.parseInt(txtPages.getText().trim());
                    livre = new Roman(titre, auteur, annee, isbn, genre, pages);
                } else {
                    // Création d'une Thèse
                    String domaine = txtDomaine.getText().trim();
                    String universite = txtUniversite.getText().trim();
                    String directeur = txtDirecteur.getText().trim();
                    livre = new These(titre, auteur, annee, isbn, domaine, universite, directeur);
                }
                
                // Définir l'emplacement si renseigné
                if (!emplacement.isEmpty()) {
                    livre.setEmplacement(emplacement);
                }
                
                // Ajout du livre via le service
                bibliothequeService.ajouterLivre(livre);
                
                // Actualisation de la table
                actualiser();
                
                // Fermeture de la boîte de dialogue
                dialog.dispose();
                
                // Message de confirmation avec l'ID généré
                JOptionPane.showMessageDialog(this, 
                    "✓ Livre ajouté avec succès !\n\nID: " + livre.getId(), 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (NumberFormatException ex) {
                // Erreur si l'année ou le nombre de pages ne sont pas des nombres valides
                JOptionPane.showMessageDialog(dialog, 
                    "Les champs Année et Pages doivent contenir des nombres valides", 
                    "Erreur de format", JOptionPane.ERROR_MESSAGE);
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
        dialog.setSize(650, 700);
        dialog.setLocationRelativeTo(this); // Centrer par rapport au panneau parent
        dialog.setVisible(true); // Afficher la boîte de dialogue (bloquant)
    }
    
    /**
     * Crée un panneau avec bordure titrée (fieldset) pour regrouper des champs.
     * Utilisé pour les sections "Informations Roman" et "Informations Thèse".
     * 
     * @param title Titre du fieldset
     * @param borderColor Couleur de la bordure
     * @return Un JPanel avec bordure titrée
     */
    private JPanel createFieldsetPanel(String title, Color borderColor) {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        
        // Création d'une bordure titrée avec couleur personnalisée
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(borderColor, 1),  // Bordure colorée
            title,                                            // Titre du fieldset
            0, 0,                                             // Position par défaut
            new Font("Segoe UI", Font.BOLD, 13),             // Police du titre
            borderColor                                       // Couleur du titre
        ));
        
        return panel;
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
     * Ouvre une boîte de dialogue pour modifier un livre existant.
     * Pré-remplit le formulaire avec les données actuelles du livre sélectionné.
     * Permet de modifier uniquement les champs communs (pas les champs spécifiques au type).
     */
    private void modifierLivre() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        // Récupérer l'index de la ligne sélectionnée
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            // Aucune ligne sélectionnée : afficher un message d'avertissement
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // ═══════════════════════════════════════════════════════════
        // RÉCUPÉRATION DU LIVRE
        // ═══════════════════════════════════════════════════════════
        
        // Récupérer l'ID du livre depuis la première colonne (colonne 0)
        int id = (int) table.getValueAt(selectedRow, 0);
        
        // Récupérer l'objet Livre complet depuis le service
        Livre livre = bibliothequeService.getLivreParId(id);
        
        // Si le livre n'existe pas (cas d'erreur), sortir
        if (livre == null) return;
        
        // ═══════════════════════════════════════════════════════════
        // CRÉATION DU FORMULAIRE DE MODIFICATION
        // ═══════════════════════════════════════════════════════════
        
        // Création et pré-remplissage des champs avec les valeurs actuelles
        JTextField txtTitre = createModernTextField(30);
        txtTitre.setText(livre.getTitre());
        
        JTextField txtAuteur = createModernTextField(30);
        txtAuteur.setText(livre.getAuteur());
        
        JTextField txtAnnee = createModernTextField(10);
        txtAnnee.setText(String.valueOf(livre.getAnneePublication()));
        
        JTextField txtIsbn = createModernTextField(20);
        txtIsbn.setText(livre.getIsbn());
        
        JTextField txtEmplacement = createModernTextField(10);
        txtEmplacement.setText(livre.getEmplacement());
        
        // Panneau de formulaire avec grille 5x2
        JPanel panel = new JPanel(new GridLayout(5, 2, 15, 15));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Ajout des champs au formulaire
        panel.add(createModernLabel("Titre :"));
        panel.add(txtTitre);
        panel.add(createModernLabel("Auteur :"));
        panel.add(txtAuteur);
        panel.add(createModernLabel("Année :"));
        panel.add(txtAnnee);
        panel.add(createModernLabel("ISBN :"));
        panel.add(txtIsbn);
        panel.add(createModernLabel("Emplacement :"));
        panel.add(txtEmplacement);
        
        // ═══════════════════════════════════════════════════════════
        // AFFICHAGE DE LA BOÎTE DE DIALOGUE
        // ═══════════════════════════════════════════════════════════
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
                "✏️ Modifier le livre", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        // ═══════════════════════════════════════════════════════════
        // TRAITEMENT SI L'UTILISATEUR A CLIQUÉ SUR OK
        // ═══════════════════════════════════════════════════════════
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                // Mise à jour des informations du livre avec les nouvelles valeurs
                livre.setTitre(txtTitre.getText().trim());
                livre.setAuteur(txtAuteur.getText().trim());
                livre.setAnneePublication(Integer.parseInt(txtAnnee.getText().trim()));
                livre.setIsbn(txtIsbn.getText().trim());
                livre.setEmplacement(txtEmplacement.getText().trim());
                
                // Actualiser la table pour refléter les modifications
                actualiser();
                
                // Message de confirmation
                JOptionPane.showMessageDialog(this, 
                    "✓ Livre modifié avec succès !", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (NumberFormatException e) {
                // Erreur si l'année n'est pas un nombre valide
                JOptionPane.showMessageDialog(this, 
                    "L'année doit être un nombre valide", 
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Supprime le livre sélectionné après confirmation.
     * Vérifie d'abord que le livre est disponible (non emprunté) avant de permettre la suppression.
     */
    private void supprimerLivre() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            // Aucune ligne sélectionnée
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Récupération du livre
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA DISPONIBILITÉ
        // ═══════════════════════════════════════════════════════════
        
        // Interdire la suppression d'un livre actuellement emprunté
        if (livre != null && !livre.isDisponible()) {
            JOptionPane.showMessageDialog(this, 
                "Impossible de supprimer un livre actuellement emprunté", 
                "Livre emprunté", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // ═══════════════════════════════════════════════════════════
        // DEMANDE DE CONFIRMATION
        // ═══════════════════════════════════════════════════════════
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer ce livre ?\n\n" +
                "Titre : " + livre.getTitre() + "\n" +
                "Auteur : " + livre.getAuteur(),
                "Confirmer la suppression", 
                JOptionPane.YES_NO_OPTION,         // Boutons Oui/Non
                JOptionPane.WARNING_MESSAGE);      // Icône d'avertissement
        
        // ═══════════════════════════════════════════════════════════
        // SUPPRESSION SI CONFIRMÉ
        // ═══════════════════════════════════════════════════════════
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Suppression via le service
            bibliothequeService.supprimerLivre(id);
            
            // Actualisation de la table
            actualiser();
            
            // Message de succès
            JOptionPane.showMessageDialog(this, 
                "✓ Livre supprimé avec succès !", 
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Affiche les détails complets d'un livre dans une boîte de dialogue.
     * Présente toutes les informations du livre dans un format structuré et lisible.
     * Affiche les informations communes et les informations spécifiques selon le type (Roman/Thèse).
     */
    private void afficherDetails() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Récupération du livre
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre != null) {
            // ═══════════════════════════════════════════════════════════
            // CONSTRUCTION DU TEXTE DE DÉTAILS
            // ═══════════════════════════════════════════════════════════
            
            StringBuilder details = new StringBuilder();
            
            // Section 1 : INFORMATIONS GÉNÉRALES
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║         INFORMATIONS GÉNÉRALES                ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  ID : ").append(livre.getId()).append("\n");
            details.append("  Type : ").append(livre.getType()).append("\n");
            details.append("  Titre : ").append(livre.getTitre()).append("\n");
            details.append("  Auteur : ").append(livre.getAuteur()).append("\n");
            details.append("  Année : ").append(livre.getAnneePublication()).append("\n");
            details.append("  ISBN : ").append(livre.getIsbn()).append("\n");
            details.append("  Emplacement : ").append(livre.getEmplacement()).append("\n");
            details.append("  Statut : ").append(livre.isDisponible() ? "✓ Disponible" : "✗ Emprunté").append("\n\n");
            
            // Section 2 : STATISTIQUES D'UTILISATION
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║         STATISTIQUES D'UTILISATION            ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  Nombre d'emprunts : ").append(livre.getNombreEmprunts()).append("\n");
            details.append("  Note moyenne : ").append(String.format("%.1f/5 ⭐", livre.getNote()));
            details.append(" (").append(livre.getNombreAvis()).append(" avis)\n\n");
            
            // Section 3 : INFORMATIONS SPÉCIFIQUES SELON LE TYPE
            // Utilisation du polymorphisme pour afficher les informations appropriées
            if (livre instanceof Roman) {
                // Informations spécifiques aux Romans
                Roman roman = (Roman) livre;
                details.append("╔═══════════════════════════════════════════════╗\n");
                details.append("║         INFORMATIONS ROMAN                    ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append("  Genre : ").append(roman.getGenre()).append("\n");
                details.append("  Nombre de pages : ").append(roman.getNombrePages()).append("\n");
            } else if (livre instanceof These) {
                // Informations spécifiques aux Thèses
                These these = (These) livre;
                details.append("╔═══════════════════════════════════════════════╗\n");
                details.append("║         INFORMATIONS THÈSE                    ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append("  Domaine : ").append(these.getDomaine()).append("\n");
                details.append("  Université : ").append(these.getUniversite()).append("\n");
                details.append("  Directeur : ").append(these.getDirecteurThese()).append("\n");
            }
            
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
                    "👁️ Détails du livre", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * Permet de noter un livre avec un système d'étoiles (0-5).
     * Utilise un JSlider pour une saisie intuitive de la note.
     * La note est ajoutée aux avis du livre et la moyenne est recalculée automatiquement.
     */
    private void noterLivre() {
        // ═══════════════════════════════════════════════════════════
        // VÉRIFICATION DE LA SÉLECTION
        // ═══════════════════════════════════════════════════════════
        
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Récupération du livre
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre != null) {
            // ═══════════════════════════════════════════════════════════
            // CRÉATION DU SLIDER POUR LA NOTE
            // ═══════════════════════════════════════════════════════════
            
            // Slider de 0 à 5, avec valeur initiale à 3 (milieu)
            JSlider slider = new JSlider(0, 5, 3);
            slider.setMajorTickSpacing(1);     // Graduations principales tous les 1
            slider.setPaintTicks(true);         // Afficher les graduations
            slider.setPaintLabels(true);        // Afficher les labels (0, 1, 2, 3, 4, 5)
            slider.setFont(new Font("Segoe UI", Font.BOLD, 12));
            slider.setBackground(CARD_BG);
            
            // ═══════════════════════════════════════════════════════════
            // CRÉATION DU PANNEAU DE NOTATION
            // ═══════════════════════════════════════════════════════════
            
            JPanel panel = new JPanel(new BorderLayout(15, 15));
            panel.setBackground(CARD_BG);
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            // Titre du panneau
            JLabel titleLabel = new JLabel("Évaluez ce livre");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(TEXT_DARK);
            
            // Sous-titre explicatif
            JLabel subtitleLabel = new JLabel("Déplacez le curseur pour donner votre note");
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            subtitleLabel.setForeground(TEXT_MUTED);
            
            // Panneau d'en-tête avec titre et sous-titre
            JPanel headerPanel = new JPanel();
            headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
            headerPanel.setBackground(CARD_BG);
            headerPanel.add(titleLabel);
            headerPanel.add(Box.createVerticalStrut(5));
            headerPanel.add(subtitleLabel);
            
            // Label affichant la note actuelle du livre
            JLabel currentNote = new JLabel("Note actuelle : " + String.format("%.1f/5 ⭐", livre.getNote()));
            currentNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            currentNote.setForeground(TEXT_MUTED);
            
            // Assemblage du panneau
            panel.add(headerPanel, BorderLayout.NORTH);
            panel.add(slider, BorderLayout.CENTER);
            panel.add(currentNote, BorderLayout.SOUTH);
            
            // ═══════════════════════════════════════════════════════════
            // AFFICHAGE DE LA BOÎTE DE DIALOGUE
            // ═══════════════════════════════════════════════════════════
            
            int result = JOptionPane.showConfirmDialog(this, panel,
                    "⭐ Noter : " + livre.getTitre(), 
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            
            // ═══════════════════════════════════════════════════════════
            // TRAITEMENT SI L'UTILISATEUR A CLIQUÉ SUR OK
            // ═══════════════════════════════════════════════════════════
            
            if (result == JOptionPane.OK_OPTION) {
                // Ajout de la note au livre (la moyenne est recalculée automatiquement)
                livre.ajouterAvis(slider.getValue());
                
                // Actualisation de la table pour afficher la nouvelle note
                actualiser();
                
                // Message de confirmation avec la nouvelle moyenne
                JOptionPane.showMessageDialog(this, 
                        "✓ Note ajoutée avec succès !\n\nNouvelle moyenne : " + 
                        String.format("%.1f/5 ⭐", livre.getNote()),
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}