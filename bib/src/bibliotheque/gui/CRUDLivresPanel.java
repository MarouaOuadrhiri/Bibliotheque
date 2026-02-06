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
 */
public class CRUDLivresPanel extends JPanel {
    private BibliothequeService bibliothequeService;
    private RechercheService rechercheService;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtRecherche;
    private JComboBox<String> cmbType, cmbDisponibilite;
    private JLabel lblTotal, lblDisponibles, lblEmpruntes;
    
    // === PALETTE DE COULEURS PROFESSIONNELLE ===
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229);
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153);
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    private static final Color WARNING_COLOR = new Color(245, 158, 11);
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    
    public CRUDLivresPanel(BibliothequeService bibliothequeService, 
                           RechercheService rechercheService) {
        this.bibliothequeService = bibliothequeService;
        this.rechercheService = rechercheService;
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        initUI();
    }
    
    // ═══════════════════════════════════════════════════════════
    // MÉTHODES UTILITAIRES POUR DESIGN MODERNE
    // ═══════════════════════════════════════════════════════════
    
    private JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI emoji", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setMargin(new Insets(10, 24, 10, 24));
        button.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        
        button.addMouseListener(new MouseAdapter() {
            Color original = bgColor;
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(brighten(bgColor, 0.15f));
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(original);
            }
            public void mousePressed(MouseEvent evt) {
                button.setBackground(darken(bgColor, 0.1f));
            }
            public void mouseReleased(MouseEvent evt) {
                button.setBackground(brighten(bgColor, 0.15f));
            }
        });
        
        return button;
    }
    
    private JTextField createModernTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(9, 13, 9, 13)
                ));
            }
            public void focusLost(FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
        });
        
        return field;
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(CARD_BG);
        combo.setBorder(BorderFactory.createCompoundBorder(
            new AbstractBorder() {
                @Override
                public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BORDER_COLOR);
                    g2.setStroke(new BasicStroke(1));
                    g2.drawRoundRect(x, y, width - 1, height - 1, 8, 8);
                }

                @Override
                public Insets getBorderInsets(Component c) {
                    return new Insets(1, 1, 1, 1);
                }

                @Override
                public Insets getBorderInsets(Component c, Insets insets) {
                    insets.left = insets.right = insets.top = insets.bottom = 1;
                    return insets;
                }
            },
            BorderFactory.createEmptyBorder(5, 7, 6, 5)
        ));
    }
    
    // private JLabel createModernLabel(String text) {
    //     JLabel label = new JLabel(text);
    //     label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    //     label.setForeground(TEXT_DARK);
    //     return label;
    // }
    private JLabel createModernLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(TEXT_DARK);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        return label;
    }
    
    private Color brighten(Color color, float factor) {
        int r = Math.min(255, (int)(color.getRed() + (255 - color.getRed()) * factor));
        int g = Math.min(255, (int)(color.getGreen() + (255 - color.getGreen()) * factor));
        int b = Math.min(255, (int)(color.getBlue() + (255 - color.getBlue()) * factor));
        return new Color(r, g, b);
    }
    
    private Color darken(Color color, float factor) {
        int r = Math.max(0, (int)(color.getRed() * (1 - factor)));
        int g = Math.max(0, (int)(color.getGreen() * (1 - factor)));
        int b = Math.max(0, (int)(color.getBlue() * (1 - factor)));
        return new Color(r, g, b);
    }
    
    // ═══════════════════════════════════════════════════════════
    // INITIALISATION UI MODERNE
    // ═══════════════════════════════════════════════════════════
    
    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(BACKGROUND_COLOR);
        
        // ═══════════════════════════════════════════════════════════
        // HEADER AVEC TITRE ET STATISTIQUES RAPIDES
        // ═══════════════════════════════════════════════════════════
        
        JPanel headerPanel = new JPanel(new BorderLayout(15, 15));
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("📚 Gestion des Livres");
        titleLabel.setFont(new Font("Segoe UI emoji", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Gérez votre catalogue de livres");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        
        // Mini statistiques rapides
        JPanel statsQuickPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsQuickPanel.setBackground(BACKGROUND_COLOR);
        
        lblTotal = createStatBadge("Total", "0", PRIMARY_COLOR);
        lblDisponibles = createStatBadge("Disponibles", "0", SUCCESS_COLOR);
        lblEmpruntes = createStatBadge("Empruntés", "0", WARNING_COLOR);
        
        statsQuickPanel.add(lblTotal);
        statsQuickPanel.add(lblDisponibles);
        statsQuickPanel.add(lblEmpruntes);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(statsQuickPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU DE RECHERCHE ET FILTRES
        // ═══════════════════════════════════════════════════════════
        
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(CARD_BG);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 10, 12, 10)
        ));
        
        JPanel searchFieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchFieldsPanel.setBackground(CARD_BG);
        
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI emoji", Font.PLAIN, 12));
        searchFieldsPanel.add(searchIcon);
        
        searchFieldsPanel.add(createModernLabel("Rechercher :"));
        txtRecherche = createModernTextField(8);
        txtRecherche.addActionListener(e -> rechercher());
        searchFieldsPanel.add(txtRecherche);
        
        searchFieldsPanel.add(Box.createHorizontalStrut(5));
        searchFieldsPanel.add(createModernLabel("Type :"));
        cmbType = new JComboBox<>(new String[]{"Tous", "Roman", "Thèse"});
        styleComboBox(cmbType);
        searchFieldsPanel.add(cmbType);
        
        searchFieldsPanel.add(Box.createHorizontalStrut(10));
        searchFieldsPanel.add(createModernLabel("Disponibilité :"));
        cmbDisponibilite = new JComboBox<>(new String[]{"Tous", "Disponible", "Emprunté"});
        styleComboBox(cmbDisponibilite);
        searchFieldsPanel.add(cmbDisponibilite);
        
        JPanel searchButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchButtonsPanel.setBackground(CARD_BG);
        
        JButton btnRechercher = createModernButton("🔍 Rechercher", PRIMARY_COLOR);
        btnRechercher.addActionListener(e -> rechercher());
        
        JButton btnReset = createModernButton("↻ Réinitialiser", SECONDARY_COLOR);
        btnReset.addActionListener(e -> { 
            txtRecherche.setText(""); 
            cmbType.setSelectedIndex(0);
            cmbDisponibilite.setSelectedIndex(0);
            actualiser(); 
        });
        
        searchButtonsPanel.add(btnRechercher);
        searchButtonsPanel.add(btnReset);
        
        searchPanel.add(searchFieldsPanel, BorderLayout.WEST);
        searchPanel.add(searchButtonsPanel, BorderLayout.EAST);
        
        // ═══════════════════════════════════════════════════════════
        // PANNEAU D'ACTIONS CRUD
        // ═══════════════════════════════════════════════════════════
        
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        actionsPanel.setBackground(CARD_BG);
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 18, 0, 18)
        ));
        
        JButton btnAjouter = createModernButton("➕ Ajouter", PRIMARY_COLOR);
        JButton btnModifier = createModernButton("✏️ Modifier", INFO_COLOR);
        JButton btnSupprimer = createModernButton("🗑️ Supprimer", DANGER_COLOR);
        JButton btnDetails = createModernButton("👁️ Détails", SUCCESS_COLOR);
        JButton btnNoter = createModernButton("⭐ Noter", WARNING_COLOR);
        
        btnAjouter.addActionListener(e -> ajouterLivre());
        btnModifier.addActionListener(e -> modifierLivre());
        btnSupprimer.addActionListener(e -> supprimerLivre());
        btnDetails.addActionListener(e -> afficherDetails());
        btnNoter.addActionListener(e -> noterLivre());
        
        actionsPanel.add(btnAjouter);
        actionsPanel.add(btnModifier);
        actionsPanel.add(btnSupprimer);
        actionsPanel.add(btnDetails);
        actionsPanel.add(btnNoter);
        
        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setBackground(BACKGROUND_COLOR);
        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(actionsPanel, BorderLayout.SOUTH);
        
        // ═══════════════════════════════════════════════════════════
        // TABLE ULTRA MODERNE
        // ═══════════════════════════════════════════════════════════
        
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(CARD_BG);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)
        ));
        
        String[] colonnes = {"ID", "Type", "Titre", "Auteur", "Année", "ISBN", 
                           "Disponible", "Emplacement", "Note", "Emprunts"};
        
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(42);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(new Color(243, 244, 246));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(CARD_BG);
        
        // Header ultra moderne
        JTableHeader header = table.getTableHeader();
        header.setBackground(PRIMARY_COLOR);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createEmptyBorder());
        
        // Renderer personnalisé pour forcer la couleur blanche
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
                label.setBackground(PRIMARY_COLOR);
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setHorizontalAlignment(JLabel.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                label.setOpaque(true);
                return label;
            }
        });
        
        // Renderer avec alternance moderne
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
                    c.setBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), 
                                             PRIMARY_COLOR.getBlue(), 100));
                    c.setForeground(TEXT_DARK);
                }
                
                setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                
                // Centrage pour colonnes spécifiques
                if (column == 0 || column == 4 || column == 6 || 
                    column == 7 || column == 8 || column == 9) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                // Mise en évidence des valeurs
                if (column == 6) { // Disponibilité
                    if (value.toString().equals("✓")) {
                        setForeground(SUCCESS_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(DANGER_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                } else if (column == 8) { // Note
                    setForeground(WARNING_COLOR);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                
                return c;
            }
        });
        
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(280);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(130);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);
        table.getColumnModel().getColumn(9).setPreferredWidth(90);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_BG);
        
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        
        // Assemblage final
        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setBackground(BACKGROUND_COLOR);
        centerContainer.add(topContainer, BorderLayout.NORTH);
        centerContainer.add(tableContainer, BorderLayout.CENTER);
        
        add(centerContainer, BorderLayout.CENTER);
    }

    
    private JLabel createStatBadge(String label, String value, Color color) {
    // Create a custom label with the badge design
        JLabel badge = new JLabel(label + ": " + value) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw background with gradient
                GradientPaint gradient = new GradientPaint(
                    0, 0, color,
                    0, getHeight(), darken(color, 0.1f)
                );
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // Add subtle highlight
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 8, 8);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        // Customize the label
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setForeground(Color.WHITE);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        badge.setOpaque(false);
        badge.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect
        badge.addMouseListener(new MouseAdapter() {
            private boolean isHovered = false;

            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                badge.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
                badge.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
                badge.repaint();
            }
        });

        return badge;
    }
    public void actualiser() {
        List<Livre> livres = bibliothequeService.getCatalogue();
        afficherLivres(livres);
        
        // Mise à jour des badges
        long disponibles = livres.stream().filter(Livre::isDisponible).count();
        long empruntes = livres.size() - disponibles;
        
        lblTotal.setText("Total: " + livres.size());
        lblDisponibles.setText("Disponibles: " + disponibles);
        lblEmpruntes.setText("Empruntés: " + empruntes);
    }
    
    private void rechercher() {
        String recherche = txtRecherche.getText().trim();
        String type = cmbType.getSelectedItem().toString();
        Boolean disponible = null;
        
        String disp = cmbDisponibilite.getSelectedItem().toString();
        if (disp.equals("Disponible")) disponible = true;
        else if (disp.equals("Emprunté")) disponible = false;
        
        List<Livre> resultats = rechercheService.rechercheAvancee(
                recherche, recherche, null, type, disponible);
        
        afficherLivres(resultats);
    }
    
    private void afficherLivres(List<Livre> livres) {
        tableModel.setRowCount(0);
        
        for (Livre livre : livres) {
            Object[] row = {
                livre.getId(),
                livre.getType(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getAnneePublication(),
                livre.getIsbn(),
                livre.isDisponible() ? "✓" : "✗",
                livre.getEmplacement(),
                String.format("%.1f ⭐", livre.getNote()),
                livre.getNombreEmprunts()
            };
            tableModel.addRow(row);
        }
    }
    
    private void ajouterLivre() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Ajouter un livre", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // En-tête du dialogue
        JPanel headerDialog = new JPanel();
        headerDialog.setLayout(new BoxLayout(headerDialog, BoxLayout.Y_AXIS));
        headerDialog.setBackground(CARD_BG);
        headerDialog.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel dialogTitle = new JLabel("➕ Nouveau Livre");
        dialogTitle.setFont(new Font("Segoe UI emoji", Font.BOLD, 13));
        dialogTitle.setForeground(TEXT_DARK);
        dialogTitle.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel dialogSubtitle = new JLabel("Ajoutez un nouveau livre à votre catalogue");
        dialogSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dialogSubtitle.setForeground(TEXT_MUTED);
        dialogSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        
        headerDialog.add(dialogTitle);
        headerDialog.add(Box.createVerticalStrut(5));
        headerDialog.add(dialogSubtitle);
        
        mainPanel.add(headerDialog, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Sélection du type
        JComboBox<String> cmbTypeLivre = new JComboBox<>(new String[]{"Roman", "Thèse"});
        styleComboBox(cmbTypeLivre);
        
        // Champs communs
        JTextField txtTitre = createModernTextField(15);
        JTextField txtAuteur = createModernTextField(15);
        JTextField txtAnnee = createModernTextField(5);
        JTextField txtIsbn = createModernTextField(5);
        JTextField txtEmplacement = createModernTextField(5);
        
        // Champs Roman
        JTextField txtGenre = createModernTextField(10);
        JTextField txtPages = createModernTextField(10);
        
        // Champs Thèse
        JTextField txtDomaine = createModernTextField(10);
        JTextField txtUniversite = createModernTextField(20);
        JTextField txtDirecteur = createModernTextField(20);
        
        // Panneaux spécifiques
        JPanel panelRoman = createFieldsetPanel("Informations Roman", PRIMARY_COLOR);
        panelRoman.setLayout(new GridLayout(2, 2, 12, 12));
        panelRoman.add(createModernLabel("Genre :"));
        panelRoman.add(txtGenre);
        panelRoman.add(createModernLabel("Nombre de pages :"));
        panelRoman.add(txtPages);
        
        JPanel panelThese = createFieldsetPanel("Informations Thèse", PRIMARY_COLOR);
        panelThese.setLayout(new GridLayout(3, 2, 12, 12));
        panelThese.add(createModernLabel("Domaine :"));
        panelThese.add(txtDomaine);
        panelThese.add(createModernLabel("Université :"));
        panelThese.add(txtUniversite);
        panelThese.add(createModernLabel("Directeur de thèse :"));
        panelThese.add(txtDirecteur);
        panelThese.setVisible(false);
        
        cmbTypeLivre.addActionListener(e -> {
            boolean isRoman = cmbTypeLivre.getSelectedItem().equals("Roman");
            panelRoman.setVisible(isRoman);
            panelThese.setVisible(!isRoman);
            dialog.pack();
        });
        
        // Ajout des champs
        int row = 0;
        addFormField(formPanel, gbc, row++, "Type de livre :", cmbTypeLivre);
        addFormField(formPanel, gbc, row++, "Titre * :", txtTitre);
        addFormField(formPanel, gbc, row++, "Auteur * :", txtAuteur);
        addFormField(formPanel, gbc, row++, "Année de publication * :", txtAnnee);
        addFormField(formPanel, gbc, row++, "ISBN * :", txtIsbn);
        addFormField(formPanel, gbc, row++, "Emplacement :", txtEmplacement);
        
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        formPanel.add(panelRoman, gbc);
        
        gbc.gridy = row++;
        formPanel.add(panelThese, gbc);
        
        JScrollPane scrollForm = new JScrollPane(formPanel);
        scrollForm.setBorder(null);
        scrollForm.getVerticalScrollBar().setUnitIncrement(10);
        
        mainPanel.add(scrollForm, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        
        JButton btnValider = createModernButton("✓ Valider", PRIMARY_COLOR);
        JButton btnAnnuler = createModernButton("✗ Annuler", SECONDARY_COLOR);
        
        btnValider.addActionListener(e -> {
            try {
                String titre = txtTitre.getText().trim();
                String auteur = txtAuteur.getText().trim();
                int annee = Integer.parseInt(txtAnnee.getText().trim());
                String isbn = txtIsbn.getText().trim();
                String emplacement = txtEmplacement.getText().trim();
                
                if (titre.isEmpty() || auteur.isEmpty() || isbn.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Tous les champs marqués * sont obligatoires", 
                        "Champs manquants", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                Livre livre;
                if (cmbTypeLivre.getSelectedItem().equals("Roman")) {
                    String genre = txtGenre.getText().trim();
                    int pages = Integer.parseInt(txtPages.getText().trim());
                    livre = new Roman(titre, auteur, annee, isbn, genre, pages);
                } else {
                    String domaine = txtDomaine.getText().trim();
                    String universite = txtUniversite.getText().trim();
                    String directeur = txtDirecteur.getText().trim();
                    livre = new These(titre, auteur, annee, isbn, domaine, universite, directeur);
                }
                
                if (!emplacement.isEmpty()) {
                    livre.setEmplacement(emplacement);
                }
                
                bibliothequeService.ajouterLivre(livre);
                actualiser();
                dialog.dispose();
                
                JOptionPane.showMessageDialog(this, 
                    "✓ Livre ajouté avec succès !\n\nID: " + livre.getId(), 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, 
                    "Les champs Année et Pages doivent contenir des nombres valides", 
                    "Erreur de format", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnAnnuler.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnValider);
        buttonPanel.add(btnAnnuler);
        
        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setSize(650, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private JPanel createFieldsetPanel(String title, Color borderColor) {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            title,
            0, 0, 
            new Font("Segoe UI", Font.BOLD, 13), 
            borderColor
        ));
        return panel;
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0.3;
        JLabel lbl = createModernLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(lbl, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(field, gbc);
    }
    
    private void modifierLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre == null) return;
        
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
        
        JPanel panel = new JPanel(new GridLayout(5, 2, 15, 15));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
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
        
        int result = JOptionPane.showConfirmDialog(this, panel, 
                "✏️ Modifier le livre", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                livre.setTitre(txtTitre.getText().trim());
                livre.setAuteur(txtAuteur.getText().trim());
                livre.setAnneePublication(Integer.parseInt(txtAnnee.getText().trim()));
                livre.setIsbn(txtIsbn.getText().trim());
                livre.setEmplacement(txtEmplacement.getText().trim());
                
                actualiser();
                JOptionPane.showMessageDialog(this, 
                    "✓ Livre modifié avec succès !", 
                    "Succès", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "L'année doit être un nombre valide", 
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void supprimerLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre != null && !livre.isDisponible()) {
            JOptionPane.showMessageDialog(this, 
                "Impossible de supprimer un livre actuellement emprunté", 
                "Livre emprunté", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer ce livre ?\n\n" +
                "Titre : " + livre.getTitre() + "\n" +
                "Auteur : " + livre.getAuteur(),
                "Confirmer la suppression", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            bibliothequeService.supprimerLivre(id);
            actualiser();
            JOptionPane.showMessageDialog(this, 
                "✓ Livre supprimé avec succès !", 
                "Succès", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void afficherDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre != null) {
            StringBuilder details = new StringBuilder();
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
            
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║         STATISTIQUES D'UTILISATION            ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  Nombre d'emprunts : ").append(livre.getNombreEmprunts()).append("\n");
            details.append("  Note moyenne : ").append(String.format("%.1f/5 ⭐", livre.getNote()));
            details.append(" (").append(livre.getNombreAvis()).append(" avis)\n\n");
            
            if (livre instanceof Roman) {
                Roman roman = (Roman) livre;
                details.append("╔═══════════════════════════════════════════════╗\n");
                details.append("║         INFORMATIONS ROMAN                    ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append("  Genre : ").append(roman.getGenre()).append("\n");
                details.append("  Nombre de pages : ").append(roman.getNombrePages()).append("\n");
            } else if (livre instanceof These) {
                These these = (These) livre;
                details.append("╔═══════════════════════════════════════════════╗\n");
                details.append("║         INFORMATIONS THÈSE                    ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append("  Domaine : ").append(these.getDomaine()).append("\n");
                details.append("  Université : ").append(these.getUniversite()).append("\n");
                details.append("  Directeur : ").append(these.getDirecteurThese()).append("\n");
            }
            
            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Consolas", Font.PLAIN, 13));
            textArea.setBackground(new Color(250, 250, 250));
            textArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 500));
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
            
            JOptionPane.showMessageDialog(this, scrollPane,
                    "👁️ Détails du livre", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void noterLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un livre dans la liste", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) table.getValueAt(selectedRow, 0);
        Livre livre = bibliothequeService.getLivreParId(id);
        
        if (livre != null) {
            JSlider slider = new JSlider(0, 5, 3);
            slider.setMajorTickSpacing(1);
            slider.setPaintTicks(true);
            slider.setPaintLabels(true);
            slider.setFont(new Font("Segoe UI", Font.BOLD, 12));
            slider.setBackground(CARD_BG);
            
            JPanel panel = new JPanel(new BorderLayout(15, 15));
            panel.setBackground(CARD_BG);
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JLabel titleLabel = new JLabel("Évaluez ce livre");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(TEXT_DARK);
            
            JLabel subtitleLabel = new JLabel("Déplacez le curseur pour donner votre note");
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            subtitleLabel.setForeground(TEXT_MUTED);
            
            JPanel headerPanel = new JPanel();
            headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
            headerPanel.setBackground(CARD_BG);
            headerPanel.add(titleLabel);
            headerPanel.add(Box.createVerticalStrut(5));
            headerPanel.add(subtitleLabel);
            
            JLabel currentNote = new JLabel("Note actuelle : " + String.format("%.1f/5 ⭐", livre.getNote()));
            currentNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            currentNote.setForeground(TEXT_MUTED);
            
            panel.add(headerPanel, BorderLayout.NORTH);
            panel.add(slider, BorderLayout.CENTER);
            panel.add(currentNote, BorderLayout.SOUTH);
            
            int result = JOptionPane.showConfirmDialog(this, panel,
                    "⭐ Noter : " + livre.getTitre(), 
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                livre.ajouterAvis(slider.getValue());
                actualiser();
                JOptionPane.showMessageDialog(this, 
                        "✓ Note ajoutée avec succès !\n\nNouvelle moyenne : " + 
                        String.format("%.1f/5 ⭐", livre.getNote()),
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}