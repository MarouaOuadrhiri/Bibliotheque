// ═══════════════════════════════════════════════════════════════════════════════
// STATPANEL - TABLEAU DE BORD MODERNE POUR BIBLIOTHÈQUE
// Design professionnel optimisé pour 900x700 pixels
// ═══════════════════════════════════════════════════════════════════════════════
package bibliotheque.gui;

import bibliotheque.model.*;
import bibliotheque.service.StatistiqueService;
import bibliotheque.service.BibliothequeService;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * ════════════════════════════════════════════════════════════════════════════
 * STATPANEL - PANNEAU DE STATISTIQUES MODERNE
 * ════════════════════════════════════════════════════════════════════════════
 * 
 * Panneau de statistiques avec design moderne type dashboard admin
 * Optimisé pour une fenêtre de 900x700 pixels
 * 
 * FONCTIONNALITÉS:
 * - 4 cartes statistiques avec icônes persistantes
 * - Top 10 des livres les plus empruntés
 * - Liste des emprunts en retard
 * - Mise à jour dynamique sans perdre les icônes
 * 
 * @version 2.0 - Design moderne avec icônes fixes
 */
public class StatPanel extends JPanel {
    
    // ═══════════════════════════════════════════════════════════════════════════
    // SERVICES ET DONNÉES
    // ═══════════════════════════════════════════════════════════════════════════
    
    private StatistiqueService statistiqueService;
    private BibliothequeService bibliothequeService;
    
    // ═══════════════════════════════════════════════════════════════════════════
    // LABELS DES VALEURS (pour mise à jour sans recréer les cartes)
    // ═══════════════════════════════════════════════════════════════════════════
    // IMPORTANT: On garde les références pour changer uniquement le texte
    
    private JLabel lblValeurTotalLivres;      // Nombre total de livres
    private JLabel lblValeurDisponibles;      // Livres disponibles
    private JLabel lblValeurEmpruntes;        // Livres empruntés
    private JLabel lblValeurAdherents;        // Nombre d'adhérents
    private JLabel lblValeurEmpruntsActifs;   //Nombre Emprunt Actifs
    private JLabel lblValeurRetards;          //Nombre Emprunt en retrd

    // ═══════════════════════════════════════════════════════════════════════════
    // COMPOSANTS UI - TABLES
    // ═══════════════════════════════════════════════════════════════════════════
    
    private JTable tableTopLivres;
    private DefaultTableModel modelTopLivres;
    
    private JTable tableRetards;
    private DefaultTableModel modelRetards;
    
    // ═══════════════════════════════════════════════════════════════════════════
    // PALETTE DE COULEURS MODERNE ET PROFESSIONNELLE
    // ═══════════════════════════════════════════════════════════════════════════
    
    private static final Color PRIMARY_BLUE = new Color(79, 70, 229);       // Bleu indigo
    private static final Color ACCENT_GREEN = new Color(16, 185, 129);      // Vert succès
    private static final Color ACCENT_ORANGE = new Color(251, 146, 60);     // Orange attention
    private static final Color ACCENT_RED = new Color(239, 68, 68);         // Rouge danger
    private static final Color TEAL_COLOR   = new Color(0, 150, 136); // teal
    private static final Color DANGER_COLOR = new Color(231, 76, 60); // red

    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251); // Fond gris clair
    private static final Color CARD_BG = Color.WHITE;                       // Fond des cartes
    private static final Color BORDER_COLOR = new Color(229, 231, 235);     // Bordures
    private static final Color TEXT_DARK = new Color(17, 24, 39);           // Texte foncé
    private static final Color TEXT_MUTED = new Color(107, 114, 128);       // Texte atténué
    
    // ═══════════════════════════════════════════════════════════════════════════
    // CONSTRUCTEUR
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Crée le panneau de statistiques
     * 
     * @param statistiqueService Service pour les calculs statistiques
     * @param bibliothequeService Service pour accéder aux données
     */
    public StatPanel(StatistiqueService statistiqueService, BibliothequeService bibliothequeService) {
        this.statistiqueService = statistiqueService;
        this.bibliothequeService = bibliothequeService;
        
        // Utiliser le look and feel du système
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initUI();
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // MÉTHODES UTILITAIRES POUR LE DESIGN
    // ═══════════════════════════════════════════════════════════════════════════

    private JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 6));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(100, 30));
        
        // Bordures arrondies
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 0, 0, 0), 1, true),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        
        // Override paint pour les coins arrondis
        button.setContentAreaFilled(false);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Ombre portée
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(2, 3, c.getWidth() - 4, c.getHeight() - 3, 10, 10);
                
                // Fond du bouton
                g2.setColor(button.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight() - 2, 10, 10);
                
                g2.dispose();
                super.paint(g, c);
            }
        });
        
        // Effet hover avec animation douce
        button.addMouseListener(new MouseAdapter() {
            Color original = bgColor;
            Color hover = brighten(bgColor, 0.12f);
            Color pressed = darken(bgColor, 0.1f);
            
            @Override
            public void mousePressed(MouseEvent evt) {
                button.setBackground(pressed);
            }
            
            @Override
            public void mouseReleased(MouseEvent evt) {
                button.setBackground(hover);
            }
        });
        
        return button;
    }
        
    /**
     * Éclaircit une couleur
     */
    private Color brighten(Color color, float factor) {
        int r = Math.min(255, (int)(color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int)(color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int)(color.getBlue() + (255 - color.getBlue()) * factor));
        return new Color(r, g, b);
    }
    
    /**
     * Assombrit une couleur
     */
    private Color darken(Color color, float factor) {
        int r = Math.max(0, (int)(color.getRed() * (1 - factor)));
        int g = Math.max(0, (int)(color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int)(color.getBlue() * (1 - factor)));
        return new Color(r, g, b);
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // INITIALISATION DE L'INTERFACE UTILISATEUR
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Initialise tous les composants de l'interface
     */
    private void initUI() {
        // Configuration du layout principal
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(BACKGROUND_COLOR);
        
        // ═══════════════════════════════════════════════════════════════════════
        // SECTION 1: HEADER AVEC TITRE ET BOUTON D'ACTUALISATION
        // ═══════════════════════════════════════════════════════════════════════
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        
        // Conteneur titre et sous-titre
        JPanel titleContainer = new JPanel();
        titleContainer.setLayout(new BoxLayout(titleContainer, BoxLayout.Y_AXIS));
        titleContainer.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("📊 Tableau de bord");
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Vue d'ensemble de votre bibliothèque");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        titleContainer.add(titleLabel);
        titleContainer.add(Box.createVerticalStrut(3));
        titleContainer.add(subtitleLabel);
        
        // Bouton actualiser
        JButton btnActualiser = createModernButton("⟳ Actualiser", PRIMARY_BLUE);
        btnActualiser.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnActualiser.addActionListener(e -> actualiser());
        
        headerPanel.add(titleContainer, BorderLayout.WEST);
        headerPanel.add(btnActualiser, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // ═══════════════════════════════════════════════════════════════════════
        // SECTION 2: CARTES DE STATISTIQUES (4 CARTES EN 2x2)
        // ═══════════════════════════════════════════════════════════════════════
        
        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        cardsPanel.setBackground(BACKGROUND_COLOR);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        
        // ───────────────────────────────────────────────────────────────────────
        // Création des 4 cartes avec callback pour récupérer les labels
        // ───────────────────────────────────────────────────────────────────────
        // Les cartes sont créées UNE SEULE FOIS, on garde juste les références
        // des labels de valeurs pour les mettre à jour
        
        cardsPanel.add(creerCarteStatModerne(
            "📚",                          // Icône (reste fixe)
            "Total Livres",               // Titre
            "0",                          // Valeur initiale
            PRIMARY_BLUE,                 // Couleur
            ref -> lblValeurTotalLivres = ref  // Callback pour garder la référence
        ));
        
        cardsPanel.add(creerCarteStatModerne(
            "✅",
            "Disponibles",
            "0",
            ACCENT_GREEN,
            ref -> lblValeurDisponibles = ref
        ));
        
        cardsPanel.add(creerCarteStatModerne(
            "📖",
            "Empruntés",
            "0",
            ACCENT_ORANGE,
            ref -> lblValeurEmpruntes = ref
        ));
        
        cardsPanel.add(creerCarteStatModerne(
            "👥",
            "Adhérents",
            "0",
            ACCENT_RED,
            ref -> lblValeurAdherents = ref
        ));

        cardsPanel.add(creerCarteStatModerne(
            "📋",
            "Emprunts actifs",
            "0",
            TEAL_COLOR,
            ref -> lblValeurEmpruntsActifs = ref
        ));

        cardsPanel.add(creerCarteStatModerne(
            "⚠",
            "Retards",
            "0",
            DANGER_COLOR,
            ref -> lblValeurRetards = ref
        ));
        
        // ═══════════════════════════════════════════════════════════════════════
        // SECTION 3: CONTENU PRINCIPAL - TABLES
        // ═══════════════════════════════════════════════════════════════════════
        
        JPanel mainContent = new JPanel(new BorderLayout(0, 0));
        
        mainContent.setBackground(BACKGROUND_COLOR);
        mainContent.add(cardsPanel, BorderLayout.NORTH);
        
        // Split pane pour diviser en deux sections
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(430);
        splitPane.setBackground(BACKGROUND_COLOR);
        splitPane.setBorder(null);
        splitPane.setDividerSize(6);
        
        // ───────────────────────────────────────────────────────────────────────
        // PANEL GAUCHE: TOP 10 LIVRES
        // ───────────────────────────────────────────────────────────────────────
        JPanel panelTopLivres = creerPanelTable(
            "🏆 Top 10 livres",
            "Les favoris de vos lecteurs",
            PRIMARY_BLUE
        );

          
        
        String[] colonnesTop = {"#", "Titre", "Auteur", "Emprunts"};
        modelTopLivres = new DefaultTableModel(colonnesTop, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableTopLivres = creerTableModerne(modelTopLivres, PRIMARY_BLUE);
        
        tableTopLivres.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableTopLivres.getColumnModel().getColumn(1).setPreferredWidth(180);
        tableTopLivres.getColumnModel().getColumn(2).setPreferredWidth(140);
        tableTopLivres.getColumnModel().getColumn(3).setPreferredWidth(70);
        
        JScrollPane scrollTop = new JScrollPane(tableTopLivres);
        scrollTop.setBorder(null);
        scrollTop.getViewport().setBackground(CARD_BG);
        panelTopLivres.add(scrollTop, BorderLayout.CENTER);
        
        // ───────────────────────────────────────────────────────────────────────
        // PANEL DROIT: EMPRUNTS EN RETARD
        // ───────────────────────────────────────────────────────────────────────
        
        JPanel panelRetards = creerPanelTable(
            "⚠ Emprunts en retard",
            "Nécessitent une attention",
            ACCENT_RED
        ); 
        
        String[] colonnesRetards = {"Adhérent", "Livre", "Retard (j)"};
        modelRetards = new DefaultTableModel(colonnesRetards, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableRetards = creerTableModerne(modelRetards, ACCENT_RED);
        
        tableRetards.getColumnModel().getColumn(0).setPreferredWidth(140);
        tableRetards.getColumnModel().getColumn(1).setPreferredWidth(200);
        tableRetards.getColumnModel().getColumn(2).setPreferredWidth(80);
        
        JScrollPane scrollRetards = new JScrollPane(tableRetards);
        scrollRetards.setBorder(null);
        scrollRetards.getViewport().setBackground(CARD_BG);
        panelRetards.add(scrollRetards, BorderLayout.CENTER);
        
        // Ajout au split pane
        splitPane.setLeftComponent(panelTopLivres);
        splitPane.setRightComponent(panelRetards);
        
        mainContent.add(splitPane, BorderLayout.CENTER);
        
        add(mainContent, BorderLayout.CENTER);
        
        // Charger les données initiales
        actualiser();
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // INTERFACE CALLBACK POUR RÉCUPÉRER LES RÉFÉRENCES DES LABELS
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Interface fonctionnelle pour passer la référence du label au panel parent
     */
    @FunctionalInterface
    private interface LabelCallback {
        void onLabelCreated(JLabel label);
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // CRÉATION D'UNE CARTE STATISTIQUE MODERNE AVEC BORDURES ARRONDIES
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Crée une carte statistique moderne avec:
     * - Bordures arrondies
     * - Ombre portée
     * - Effet hover
     * - Icône fixe (ne change jamais)
     * - Valeur dynamique (mise à jour via callback)
     * 
     * @param icone Emoji ou icône
     * @param titre Titre de la statistique
     * @param valeur Valeur initiale
     * @param couleur Couleur thématique
     * @param labelCallback Callback pour récupérer la référence du label
     * @return Panel de la carte
     */
    private JPanel creerCarteStatModerne(String icone, String titre, String valeur, 
                                         Color couleur, LabelCallback labelCallback) {
        // Conteneur externe transparent
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBackground(BACKGROUND_COLOR);
        
        // Couleur de bordure actuelle (change au hover)
        final Color[] currentBorderColor = {BORDER_COLOR};
        
        // ───────────────────────────────────────────────────────────────────────
        // PANEL PRINCIPAL AVEC COINS ARRONDIS
        // ───────────────────────────────────────────────────────────────────────
        
        JPanel roundedPanel = new JPanel(new BorderLayout(12, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                
                // Antialiasing pour bords lisses
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                
                // ÉTAPE 1: Ombre portée
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 12, 12);
                
                // ÉTAPE 2: Fond avec gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, CARD_BG,
                    0, getHeight(), new Color(
                        Math.max(0, CARD_BG.getRed() - 3),
                        Math.max(0, CARD_BG.getGreen() - 3),
                        Math.max(0, CARD_BG.getBlue() - 3)
                    )
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 12, 12);
                
                // ÉTAPE 3: Bordure colorée
                g2.setColor(currentBorderColor[0]);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 5, getHeight() - 5, 12, 12);
                
                g2.dispose();
            }
        };
        
        roundedPanel.setOpaque(false);
        roundedPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        
        // ───────────────────────────────────────────────────────────────────────
        // EFFET HOVER
        // ───────────────────────────────────────────────────────────────────────
        
        roundedPanel.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                currentBorderColor[0] = couleur;
                roundedPanel.repaint();
            }
            public void mouseExited(MouseEvent e) {
                currentBorderColor[0] = BORDER_COLOR;
                roundedPanel.repaint();
            }
        });
        
        // ───────────────────────────────────────────────────────────────────────
        // PANEL ICÔNE (NE CHANGE JAMAIS)
        // ───────────────────────────────────────────────────────────────────────
        
        JPanel iconPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fond coloré avec transparence
                g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), 
                                     couleur.getBlue(), 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2.dispose();
            }
        };
        
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(55, 55));
        
        // ╔═══════════════════════════════════════════════════════════════════╗
        // ║ ICÔNE FIXE - Utilise le paramètre 'icone', jamais modifié       ║
        // ╚═══════════════════════════════════════════════════════════════════╝
        JLabel lblIcone = new JLabel(icone, SwingConstants.CENTER);
        lblIcone.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        iconPanel.add(lblIcone, BorderLayout.CENTER);
        
        roundedPanel.add(iconPanel, BorderLayout.WEST);
        
        // ───────────────────────────────────────────────────────────────────────
        // PANEL TEXTE: TITRE ET VALEUR
        // ───────────────────────────────────────────────────────────────────────
        
        JPanel panelTexte = new JPanel();
        panelTexte.setLayout(new BoxLayout(panelTexte, BoxLayout.Y_AXIS));
        panelTexte.setOpaque(false);
        
        // Titre
        JLabel lblTitre = new JLabel(titre.toUpperCase());
        lblTitre.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblTitre.setForeground(TEXT_MUTED);
        lblTitre.setAlignmentX(LEFT_ALIGNMENT);
        
        // ╔═══════════════════════════════════════════════════════════════════╗
        // ║ VALEUR DYNAMIQUE - Sera modifiée via setText() dans actualiser() ║
        // ╚═══════════════════════════════════════════════════════════════════╝
        JLabel lblValeur = new JLabel(valeur);
        lblValeur.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValeur.setForeground(couleur);
        lblValeur.setAlignmentX(LEFT_ALIGNMENT);
        
        // ───────────────────────────────────────────────────────────────────────
        // CALLBACK: Envoie la référence du label au panel parent
        // ───────────────────────────────────────────────────────────────────────
        if (labelCallback != null) {
            labelCallback.onLabelCreated(lblValeur);
        }
        
        panelTexte.add(lblTitre);
        panelTexte.add(Box.createVerticalStrut(3));
        panelTexte.add(lblValeur);
        
        roundedPanel.add(panelTexte, BorderLayout.CENTER);
        
        panel.add(roundedPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // CRÉATION D'UN PANEL POUR CONTENIR UNE TABLE
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Crée un conteneur stylisé pour une table
     */
    private JPanel creerPanelTable(String titre, String subtitle, Color couleur) {
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(CARD_BG);
        container.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        
        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(CARD_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        lblTitre.setForeground(TEXT_DARK);
        lblTitre.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 11));
        lblSubtitle.setForeground(TEXT_MUTED);
        lblSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        
        headerPanel.add(lblTitre);
        headerPanel.add(Box.createVerticalStrut(2));
        headerPanel.add(lblSubtitle);
        
        container.add(headerPanel, BorderLayout.NORTH);
        
        return container;
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // CRÉATION D'UNE TABLE MODERNE
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * Crée une table avec design moderne
     */
    private JTable creerTableModerne(DefaultTableModel model, Color headerColor) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI emoji", Font.PLAIN, 12));
        table.setGridColor(new Color(243, 244, 246));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(CARD_BG);
        
        // Header
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setBorder(BorderFactory.createEmptyBorder());
        
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                
                label.setBackground(headerColor);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI Emoji", Font.BOLD, 11));
                label.setHorizontalAlignment(JLabel.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                label.setOpaque(true);
                
                return label;
            }
        });
        
        // Renderer des cellules
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD_BG : new Color(249, 250, 251));
                    setForeground(TEXT_DARK);
                } else {
                    c.setBackground(new Color(headerColor.getRed(), headerColor.getGreen(), 
                                             headerColor.getBlue(), 80));
                    c.setForeground(TEXT_DARK);
                }
                
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                
                if (column == 0 || (value != null && value.toString().matches("\\d+"))) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                return c;
            }
        });
        
        return table;
    }
    
    // ═══════════════════════════════════════════════════════════════════════════
    // ACTUALISATION DES DONNÉES
    // ═══════════════════════════════════════════════════════════════════════════
    
    /**
     * ═════════════════════════════════════════════════════════════════════
     * ACTUALISER LES STATISTIQUES
     * ═════════════════════════════════════════════════════════════════════
     * 
     * Met à jour UNIQUEMENT les valeurs numériques des cartes,
     * SANS recréer les cartes (les icônes restent en place).
     * Met aussi à jour les tables.
     */
    public void actualiser() {
        // ───────────────────────────────────────────────────────────────────────
        // MISE À JOUR DES CARTES STATISTIQUES
        // ───────────────────────────────────────────────────────────────────────
        
        int totalLivres = bibliothequeService.getCatalogue().size();
        long disponibles = bibliothequeService.getCatalogue().stream()
                                              .filter(Livre::isDisponible)
                                              .count();
        long empruntes = totalLivres - disponibles;
        int totalAdherents = bibliothequeService.getAdherents().size();
        
        // Mise à jour UNIQUEMENT du texte (les icônes restent fixes)
        if (lblValeurTotalLivres != null) {
            lblValeurTotalLivres.setText(String.valueOf(totalLivres));
        }
        
        if (lblValeurDisponibles != null) {
            lblValeurDisponibles.setText(String.valueOf(disponibles));
        }
        
        if (lblValeurEmpruntes != null) {
            lblValeurEmpruntes.setText(String.valueOf(empruntes));
        }
        
        if (lblValeurAdherents != null) {
            lblValeurAdherents.setText(String.valueOf(totalAdherents));
        }
        // 📋 Emprunts actifs
        if (lblValeurEmpruntsActifs != null) {
            int totalEmpruntsActifs = 0;
            for (Adherent a : bibliothequeService.getAdherents()) {
                totalEmpruntsActifs += a.getNombreEmpruntsActifs();
            }
            lblValeurEmpruntsActifs.setText(
                String.valueOf(totalEmpruntsActifs)
            );
        }
        // ⚠ Retards
        if (lblValeurRetards != null) {
            lblValeurRetards.setText(
                String.valueOf(bibliothequeService.getEmpruntsEnRetard().size())
            );
        }
        

       
        
        // ───────────────────────────────────────────────────────────────────────
        // MISE À JOUR DE LA TABLE TOP 10 LIVRES
        // ───────────────────────────────────────────────────────────────────────
        
        modelTopLivres.setRowCount(0);
        List<Livre> topLivres = statistiqueService.getTopLivresEmpruntes(10);
        
        for (int i = 0; i < topLivres.size(); i++) {
            Livre livre = topLivres.get(i);
            Object[] row = {
                (i + 1),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getNombreEmprunts()
            };
            modelTopLivres.addRow(row);
        }
        
        // ───────────────────────────────────────────────────────────────────────
        // MISE À JOUR DE LA TABLE DES RETARDS
        // ───────────────────────────────────────────────────────────────────────
        
        modelRetards.setRowCount(0);
        List<Emprunt> empruntsEnRetard = bibliothequeService.getEmpruntsEnRetard();
        
        for (Emprunt emprunt : empruntsEnRetard) {
            Object[] row = {
                emprunt.getAdherent().getNom() + " " + emprunt.getAdherent().getPrenom(),
                emprunt.getLivre().getTitre(),
                emprunt.getJoursRetard()
            };
            modelRetards.addRow(row);
        }
    }
}
