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
 */
public class CRUDAdherentsPanel extends JPanel {
    private BibliothequeService bibliothequeService;
    private RechercheService rechercheService;
    private JTable tableAdherents;
    private DefaultTableModel modelAdherents;
    private JTextField txtRecherche;
    private JComboBox<String> cmbFiltre;
    private JLabel lblTotal, lblActifs, lblAmendes;
    
    // === PALETTE DE COULEURS PROFESSIONNELLE ===
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229);
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153);
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    private static final Color WARNING_COLOR = new Color(245, 158, 11);
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    private static final Color PURPLE_COLOR = new Color(168, 85, 247);
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    
    public CRUDAdherentsPanel(BibliothequeService bibliothequeService,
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
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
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
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(CARD_BG);
        combo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }
    
    private JLabel createModernLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT_DARK);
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
        
        // Header avec titre et badges
        JPanel headerPanel = new JPanel(new BorderLayout(15, 15));
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        JLabel titleLabel = new JLabel("👥 Gestion des Adhérents");
        titleLabel.setFont(new Font("Segoe UI emoji", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Gérez vos membres et abonnements");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED);
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        
        // Badges statistiques
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setBackground(BACKGROUND_COLOR);
        
        lblTotal = createStatBadge("Total", "0", PRIMARY_COLOR);
        lblActifs = createStatBadge("Actifs", "0", SUCCESS_COLOR);
        lblAmendes = createStatBadge("Avec amendes", "0", WARNING_COLOR);
        
        statsPanel.add(lblTotal);
        statsPanel.add(lblActifs);
        statsPanel.add(lblAmendes);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(statsPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Panneau de recherche
        JPanel searchPanel = new JPanel(new BorderLayout(15, 15));
        searchPanel.setBackground(CARD_BG);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        
        JPanel searchFieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        searchFieldsPanel.setBackground(CARD_BG);
        
        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI emoji", Font.PLAIN, 18));
        searchFieldsPanel.add(searchIcon);
        
        searchFieldsPanel.add(createModernLabel("Rechercher :"));
        txtRecherche = createModernTextField(12);
        txtRecherche.addActionListener(e -> rechercher());
        searchFieldsPanel.add(txtRecherche);
        
        searchFieldsPanel.add(Box.createHorizontalStrut(10));
        searchFieldsPanel.add(createModernLabel("Filtrer par :"));
        cmbFiltre = new JComboBox<>(new String[]{"Tous", "Actifs", "Inactifs", "Avec amendes"});
        styleComboBox(cmbFiltre);
        searchFieldsPanel.add(cmbFiltre);
        
        JPanel searchButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchButtonsPanel.setBackground(CARD_BG);
        
        JButton btnRechercher = createModernButton("🔍 Rechercher", PRIMARY_COLOR);
        btnRechercher.addActionListener(e -> rechercher());
        
        JButton btnReset = createModernButton("↻ Réinitialiser", SECONDARY_COLOR);
        btnReset.addActionListener(e -> { 
            txtRecherche.setText(""); 
            cmbFiltre.setSelectedIndex(0);
            actualiser(); 
        });
        
        searchButtonsPanel.add(btnRechercher);
        searchButtonsPanel.add(btnReset);
        
        searchPanel.add(searchFieldsPanel, BorderLayout.WEST);
        searchPanel.add(searchButtonsPanel, BorderLayout.EAST);
        
        // Panneau d'actions
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        actionsPanel.setBackground(CARD_BG);
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 18, 0, 18)
        ));
        
        JButton btnAjouter = createModernButton("➕ Ajouter", PRIMARY_COLOR);
        JButton btnModifier = createModernButton("✏️ Modifier", INFO_COLOR);
        JButton btnSupprimer = createModernButton("🗑️ Supprimer", DANGER_COLOR);
        JButton btnDetails = createModernButton("ℹ️ Détails", SUCCESS_COLOR);
        JButton btnPayerAmende = createModernButton("💰 Payer amende", WARNING_COLOR);

        
        btnAjouter.addActionListener(e -> ajouterAdherent());
        btnModifier.addActionListener(e -> modifierAdherent());
        btnSupprimer.addActionListener(e -> supprimerAdherent());
        btnDetails.addActionListener(e -> afficherDetails());
        btnPayerAmende.addActionListener(e -> payerAmende());
        
        actionsPanel.add(btnAjouter);
        actionsPanel.add(btnModifier);
        actionsPanel.add(btnSupprimer);
        actionsPanel.add(btnDetails);
        actionsPanel.add(btnPayerAmende);
        
        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setBackground(BACKGROUND_COLOR);
        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(actionsPanel, BorderLayout.SOUTH);
        
        // Table moderne
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(CARD_BG);
        tableContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        String[] colonnes = {"ID", "Nom", "Prénom", "Email", "Téléphone", 
                           "Type", "Emprunts actifs", "Amendes", "Statut"};
        
        modelAdherents = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableAdherents = new JTable(modelAdherents);
        tableAdherents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableAdherents.setRowHeight(42);
        tableAdherents.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableAdherents.setGridColor(new Color(243, 244, 246));
        tableAdherents.setShowVerticalLines(false);
        tableAdherents.setIntercellSpacing(new Dimension(0, 1));
        tableAdherents.setBackground(CARD_BG);
        
        // Header
        JTableHeader header = tableAdherents.getTableHeader();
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
        
        // Renderer
        tableAdherents.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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
                
                if (column == 0 || column == 5 || column == 6 || column == 7 || column == 8) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                // Coloration spéciale
                if (column == 7) { // Amendes
                    if (!value.toString().equals("0.00€")) {
                        setForeground(DANGER_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                } else if (column == 8) { // Statut
                    if (value.toString().contains("Actif")) {
                        setForeground(SUCCESS_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(TEXT_MUTED);
                    }
                } else if (column == 5) { // Type abonnement
                    if (value.toString().equals("VIP")) {
                        setForeground(PURPLE_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else if (value.toString().equals("Premium")) {
                        setForeground(INFO_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                
                return c;
            }
        });
        
        tableAdherents.getColumnModel().getColumn(0).setPreferredWidth(60);
        tableAdherents.getColumnModel().getColumn(1).setPreferredWidth(120);
        tableAdherents.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableAdherents.getColumnModel().getColumn(3).setPreferredWidth(200);
        tableAdherents.getColumnModel().getColumn(4).setPreferredWidth(120);
        tableAdherents.getColumnModel().getColumn(5).setPreferredWidth(100);
        tableAdherents.getColumnModel().getColumn(6).setPreferredWidth(120);
        tableAdherents.getColumnModel().getColumn(7).setPreferredWidth(90);
        tableAdherents.getColumnModel().getColumn(8).setPreferredWidth(90);
        
        JScrollPane scrollPane = new JScrollPane(tableAdherents);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_BG);
        
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        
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
        List<Adherent> adherents = bibliothequeService.getAdherents();
        afficherAdherents(adherents);
        
        long actifs = adherents.stream().filter(Adherent::isActif).count();
        long avecAmendes = adherents.stream().filter(a -> a.getSoldeAmendes() > 0).count();
        
        lblTotal.setText("Total: " + adherents.size());
        lblActifs.setText("Actifs: " + actifs);
        lblAmendes.setText("Avec amendes: " + avecAmendes);
    }
    
    private void rechercher() {
        String recherche = txtRecherche.getText().trim();
        List<Adherent> resultats = rechercheService.rechercherAdherent(recherche);
        
        String filtre = cmbFiltre.getSelectedItem().toString();
        if (filtre.equals("Actifs")) {
            resultats.removeIf(a -> !a.isActif());
        } else if (filtre.equals("Inactifs")) {
            resultats.removeIf(Adherent::isActif);
        } else if (filtre.equals("Avec amendes")) {
            resultats.removeIf(a -> a.getSoldeAmendes() == 0);
        }
        
        afficherAdherents(resultats);
    }
    
    private void afficherAdherents(List<Adherent> adherents) {
        modelAdherents.setRowCount(0);
        
        for (Adherent adherent : adherents) {
            Object[] row = {
                adherent.getId(),
                adherent.getNom(),
                adherent.getPrenom(),
                adherent.getEmail(),
                adherent.getTelephone(),
                adherent.getTypeAbonnement(),
                adherent.getNombreEmpruntsActifs() + "/" + adherent.getLimiteEmprunts(),
                String.format("%.2f€", adherent.getSoldeAmendes()),
                adherent.isActif() ? "✓ Actif" : "✗ Inactif"
            };
            modelAdherents.addRow(row);
        }
    }
    
    private void ajouterAdherent() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField txtNom = createModernTextField(20);
        JTextField txtPrenom = createModernTextField(20);
        JTextField txtEmail = createModernTextField(30);
        JTextField txtTelephone = createModernTextField(15);
        JTextField txtAdresse = createModernTextField(40);
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standard", "Premium", "VIP"});
        styleComboBox(cmbType);
        
        int row = 0;
        addFormField(panel, gbc, row++, "Nom * :", txtNom);
        addFormField(panel, gbc, row++, "Prénom * :", txtPrenom);
        addFormField(panel, gbc, row++, "Email * :", txtEmail);
        addFormField(panel, gbc, row++, "Téléphone :", txtTelephone);
        addFormField(panel, gbc, row++, "Adresse :", txtAdresse);
        addFormField(panel, gbc, row++, "Type d'abonnement :", cmbType);
        
        int result = JOptionPane.showConfirmDialog(this, panel,
                "➕ Nouvel adhérent", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String nom = txtNom.getText().trim();
            String prenom = txtPrenom.getText().trim();
            String email = txtEmail.getText().trim();
            
            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Les champs Nom, Prénom et Email sont obligatoires",
                        "Champs manquants", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Adherent adherent = new Adherent(nom, prenom, email);
            adherent.setTelephone(txtTelephone.getText().trim());
            adherent.setAdresse(txtAdresse.getText().trim());
            adherent.setTypeAbonnement(cmbType.getSelectedItem().toString());
            
            bibliothequeService.ajouterAdherent(adherent);
            actualiser();
            JOptionPane.showMessageDialog(this, 
                "✓ Adhérent ajouté avec succès !\n\nID: " + adherent.getId(),
                "Succès", JOptionPane.INFORMATION_MESSAGE);
        }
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
    
    private void modifierAdherent() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);
        
        if (adherent == null) return;
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        JTextField txtNom = createModernTextField(20);
        txtNom.setText(adherent.getNom());
        JTextField txtPrenom = createModernTextField(20);
        txtPrenom.setText(adherent.getPrenom());
        JTextField txtEmail = createModernTextField(30);
        txtEmail.setText(adherent.getEmail());
        JTextField txtTelephone = createModernTextField(15);
        txtTelephone.setText(adherent.getTelephone());
        JTextField txtAdresse = createModernTextField(40);
        txtAdresse.setText(adherent.getAdresse());
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"Standard", "Premium", "VIP"});
        styleComboBox(cmbType);
        cmbType.setSelectedItem(adherent.getTypeAbonnement());
        JCheckBox chkActif = new JCheckBox("Compte actif", adherent.isActif());
        chkActif.setBackground(CARD_BG);
        chkActif.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        int row = 0;
        addFormField(panel, gbc, row++, "Nom :", txtNom);
        addFormField(panel, gbc, row++, "Prénom :", txtPrenom);
        addFormField(panel, gbc, row++, "Email :", txtEmail);
        addFormField(panel, gbc, row++, "Téléphone :", txtTelephone);
        addFormField(panel, gbc, row++, "Adresse :", txtAdresse);
        addFormField(panel, gbc, row++, "Type :", cmbType);
        addFormField(panel, gbc, row++, "Statut :", chkActif);
        
        int result = JOptionPane.showConfirmDialog(this, panel,
                "✏️ Modifier l'adhérent", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            adherent.setNom(txtNom.getText().trim());
            adherent.setPrenom(txtPrenom.getText().trim());
            adherent.setEmail(txtEmail.getText().trim());
            adherent.setTelephone(txtTelephone.getText().trim());
            adherent.setAdresse(txtAdresse.getText().trim());
            adherent.setTypeAbonnement(cmbType.getSelectedItem().toString());
            adherent.setActif(chkActif.isSelected());
            
            actualiser();
            JOptionPane.showMessageDialog(this, 
                "✓ Adhérent modifié avec succès !",
                "Succès", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void supprimerAdherent() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer cet adhérent ?",
                "Confirmer la suppression", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bibliothequeService.supprimerAdherent(id);
                actualiser();
                JOptionPane.showMessageDialog(this, 
                    "✓ Adhérent supprimé !",
                    "Succès", JOptionPane.INFORMATION_MESSAGE);
            } catch (AdherentInexistantException | IllegalStateException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void afficherDetails() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);
        
        if (adherent != null) {
            StringBuilder details = new StringBuilder();
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     INFORMATIONS PERSONNELLES                 ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  ID : ").append(adherent.getId()).append("\n");
            details.append("  Nom complet : ").append(adherent.getNom()).append(" ")
                   .append(adherent.getPrenom()).append("\n");
            details.append("  Email : ").append(adherent.getEmail()).append("\n");
            details.append("  Téléphone : ").append(adherent.getTelephone()).append("\n");
            details.append("  Adresse : ").append(adherent.getAdresse()).append("\n\n");
            
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     ABONNEMENT                                ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  Type : ").append(adherent.getTypeAbonnement()).append("\n");
            details.append("  Date d'inscription : ").append(adherent.getDateInscription()).append("\n");
            details.append("  Statut : ").append(adherent.isActif() ? "✓ Actif" : "✗ Inactif").append("\n");
            details.append("  Limite d'emprunts : ").append(adherent.getLimiteEmprunts()).append("\n\n");
            
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     ACTIVITÉ                                  ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  Emprunts actifs : ").append(adherent.getNombreEmpruntsActifs()).append("\n");
            details.append("  Total emprunts : ").append(adherent.getEmprunts().size()).append("\n");
            details.append("  Solde amendes : ").append(String.format("%.2f€", adherent.getSoldeAmendes())).append("\n");
            
            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Consolas", Font.PLAIN, 13));
            textArea.setBackground(new Color(250, 250, 250));
            textArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(600, 500));
            scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
            
            JOptionPane.showMessageDialog(this, scrollPane,
                    "👁️ Détails de l'adhérent", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void payerAmende() {
        int selectedRow = tableAdherents.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un adhérent", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) tableAdherents.getValueAt(selectedRow, 0);
        Adherent adherent = bibliothequeService.getAdherentParId(id);
        
        if (adherent != null) {
            if (adherent.getSoldeAmendes() == 0) {
                JOptionPane.showMessageDialog(this, 
                    "Cet adhérent n'a pas d'amendes à payer", 
                    "Aucune amende",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            String input = JOptionPane.showInputDialog(this,
                    String.format("Solde actuel : %.2f€\n\nMontant à payer :", 
                                adherent.getSoldeAmendes()),
                    "💰 Paiement d'amende",
                    JOptionPane.PLAIN_MESSAGE);
            
            if (input != null && !input.trim().isEmpty()) {
                try {
                    double montant = Double.parseDouble(input.trim());
                    if (montant <= 0) {
                        JOptionPane.showMessageDialog(this, 
                            "Le montant doit être positif",
                            "Montant invalide", 
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    adherent.payerAmende(montant);
                    actualiser();
                    JOptionPane.showMessageDialog(this,
                            String.format("✓ Paiement enregistré !\n\nNouveau solde : %.2f€", 
                                        adherent.getSoldeAmendes()),
                            "Succès", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, 
                        "Veuillez entrer un montant valide",
                        "Erreur de format", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}