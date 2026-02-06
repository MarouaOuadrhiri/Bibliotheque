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
 */
public class CRUDEmpruntsPanel extends JPanel {
    private BibliothequeService bibliothequeService;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> cmbFiltre;
    private JLabel lblTotal, lblEnCours, lblRetards;
    
    // === PALETTE DE COULEURS PROFESSIONNELLE ===
    private static final Color PRIMARY_COLOR = new Color(79, 70, 229);
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153);
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private static final Color DANGER_COLOR = new Color(239, 68, 68);
    private static final Color WARNING_COLOR = new Color(245, 158, 11);
    private static final Color INFO_COLOR = new Color(59, 130, 246);
    private static final Color TEAL_COLOR = new Color(20, 184, 166);
    private static final Color BACKGROUND_COLOR = new Color(249, 250, 251);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color TEXT_DARK = new Color(17, 24, 39);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);
    
    public CRUDEmpruntsPanel(BibliothequeService bibliothequeService) {
        this.bibliothequeService = bibliothequeService;
        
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
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
       // button.setFont(new Font("Segoe UI ", Font.BOLD, 13));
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
        
        JLabel titleLabel = new JLabel("📋 Gestion des Emprunts");
        titleLabel.setFont(new Font("Segoe UI emoji", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_DARK);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Suivez vos prêts et retours de livres");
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
        lblEnCours = createStatBadge("En cours", "0", TEAL_COLOR);
        lblRetards = createStatBadge("Retards", "0", DANGER_COLOR);
        
        statsPanel.add(lblTotal);
        statsPanel.add(lblEnCours);
        statsPanel.add(lblRetards);
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(statsPanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Panneau de filtres
        JPanel filterPanel = new JPanel(new BorderLayout(15, 15));
        filterPanel.setBackground(CARD_BG);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        
        JPanel filterFieldsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterFieldsPanel.setBackground(CARD_BG);
        
        JLabel filterIcon = new JLabel("🔎");
        filterIcon.setFont(new Font("Segoe UI emoji", Font.PLAIN, 18));
        filterFieldsPanel.add(filterIcon);
        
        filterFieldsPanel.add(createModernLabel("Afficher :"));
        cmbFiltre = new JComboBox<>(new String[]{
            "Tous", "En cours", "Terminés", "En retard", "Avec amendes"
        });
        styleComboBox(cmbFiltre);
        cmbFiltre.addActionListener(e -> filtrer());
        filterFieldsPanel.add(cmbFiltre);
        
        JButton btnActualiser = createModernButton("↻ Actualiser", SECONDARY_COLOR);
        btnActualiser.addActionListener(e -> actualiser());
        filterFieldsPanel.add(btnActualiser);
        
        filterPanel.add(filterFieldsPanel, BorderLayout.WEST);
        
        // Panneau d'actions
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 18));
        actionsPanel.setBackground(CARD_BG);
        actionsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(0, 18, 0, 18)
        ));
        
        JButton btnNouvel = createModernButton("➕ Nouvel emprunt", PRIMARY_COLOR);
        btnNouvel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JButton btnRetourner = createModernButton("↩️ Retourner", SUCCESS_COLOR);
        btnRetourner.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JButton btnProlonger = createModernButton("⏱️ Prolonger", WARNING_COLOR);
        btnProlonger.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JButton btnDetails = createModernButton("👁️ Détails", INFO_COLOR);
        btnDetails.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        
        btnNouvel.addActionListener(e -> nouvelEmprunt());
        btnRetourner.addActionListener(e -> retournerLivre());
        btnProlonger.addActionListener(e -> prolongerEmprunt());
        btnDetails.addActionListener(e -> afficherDetails());
        
        actionsPanel.add(btnNouvel);
        actionsPanel.add(btnRetourner);
        actionsPanel.add(btnProlonger);
        actionsPanel.add(btnDetails);
        
        JPanel topContainer = new JPanel(new BorderLayout(0, 15));
        topContainer.setBackground(BACKGROUND_COLOR);
        topContainer.add(filterPanel, BorderLayout.NORTH);
        topContainer.add(actionsPanel, BorderLayout.SOUTH);
        
        // Table ultra moderne
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(CARD_BG);
        tableContainer.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        String[] colonnes = {"ID", "Adhérent", "Livre", "Date emprunt",
                             "Date retour prévue", "Statut", "Retard", "Amende", "Prolongé"};
        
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
        
        // Header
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
        
        // Renderer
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
                
                if (column == 0 || column == 3 || column == 4 || 
                    column == 5 || column == 6 || column == 7 || column == 8) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(JLabel.LEFT);
                }
                
                // Coloration spéciale
                if (column == 5) { // Statut
                    if (value.toString().contains("Retourné")) {
                        setForeground(SUCCESS_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(INFO_COLOR);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                } else if (column == 6 && value != null && !value.toString().isEmpty()) { // Retard
                    setForeground(DANGER_COLOR);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (column == 7 && value != null && !value.toString().equals("-")) { // Amende
                    setForeground(WARNING_COLOR);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (column == 8 && value.toString().equals("✓")) { // Prolongé
                    setForeground(SUCCESS_COLOR);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                
                return c;
            }
        });
        
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD_BG);
        
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        
        JPanel centerContainer = new JPanel(new BorderLayout(0, 15));
        centerContainer.setBackground(BACKGROUND_COLOR);
        centerContainer.add(topContainer, BorderLayout.NORTH);
        centerContainer.add(tableContainer, BorderLayout.CENTER);
        
        add(centerContainer, BorderLayout.CENTER);
    }
    
    // private JLabel createStatBadge(String label, String value, Color color) {
    //     JLabel badge = new JLabel(label + ": " + value);
    //     badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
    //     badge.setForeground(Color.WHITE);
    //     badge.setBackground(color);
    //     badge.setOpaque(true);
    //     badge.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    //     return badge;
    // }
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
        filtrer();
    }
    
    private void filtrer() {
        List<Emprunt> emprunts = new ArrayList<>(bibliothequeService.getEmprunts());
        String filtre = cmbFiltre.getSelectedItem().toString();
        
        switch (filtre) {
            case "En cours":
                emprunts.removeIf(Emprunt::isRetourne);
                break;
            case "Terminés":
                emprunts.removeIf(e -> !e.isRetourne());
                break;
            case "En retard":
                emprunts.removeIf(e -> !e.estEnRetard());
                break;
            case "Avec amendes":
                emprunts.removeIf(e -> e.getAmendeCalculee() == 0);
                break;
        }
        
        afficherEmprunts(emprunts);
    }
    
    private void afficherEmprunts(List<Emprunt> emprunts) {
        tableModel.setRowCount(0);
        int nbRetards = 0;
        int nbEnCours = 0;
        
        for (Emprunt emprunt : emprunts) {
            String adherent = emprunt.getAdherent().getNom() + " " + emprunt.getAdherent().getPrenom();
            String livre = emprunt.getLivre().getTitre();
            String statut = emprunt.isRetourne() ? "✓ Retourné" : "⏳ En cours";
            String retard = "";
            
            if (!emprunt.isRetourne()) {
                nbEnCours++;
            }
            
            if (emprunt.estEnRetard()) {
                long jours = emprunt.getJoursRetard();
                retard = jours + " jour(s)";
                if (!emprunt.isRetourne()) nbRetards++;
            }
            
            String amende = emprunt.getAmendeCalculee() > 0 ?
                    String.format("%.2f€", emprunt.getAmendeCalculee()) : "-";
            
            String prolonge = emprunt.isProlonge() ? "✓" : "-";
            
            Object[] row = {
                    emprunt.getId(),
                    adherent,
                    livre,
                    emprunt.getDateEmprunt(),
                    emprunt.getDateRetourPrevue(),
                    statut,
                    retard,
                    amende,
                    prolonge
            };
            tableModel.addRow(row);
        }
        
        lblTotal.setText("Total: " + emprunts.size());
        lblEnCours.setText("En cours: " + nbEnCours);
        lblRetards.setText("Retards: " + nbRetards);
    }
    
    private void nouvelEmprunt() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
                                    "Nouvel emprunt", true);
        dialog.setLayout(new BorderLayout(15, 15));
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(CARD_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        // En-tête
        JPanel headerDialog = new JPanel();
        headerDialog.setLayout(new BoxLayout(headerDialog, BoxLayout.Y_AXIS));
        headerDialog.setBackground(CARD_BG);
        headerDialog.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel dialogTitle = new JLabel("➕ Nouvel Emprunt");
        dialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        dialogTitle.setForeground(TEXT_DARK);
        dialogTitle.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel dialogSubtitle = new JLabel("Enregistrez un nouveau prêt de livre");
        dialogSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        dialogSubtitle.setForeground(TEXT_MUTED);
        dialogSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        
        headerDialog.add(dialogTitle);
        headerDialog.add(Box.createVerticalStrut(5));
        headerDialog.add(dialogSubtitle);
        
        mainPanel.add(headerDialog, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 15, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        formPanel.setBackground(CARD_BG);
        
        JTextField txtIdAdherent = createModernTextField(30);
        JTextField txtIdLivre = createModernTextField(30);
        
        formPanel.add(createModernLabel("ID Adhérent * :"));
        formPanel.add(txtIdAdherent);
        formPanel.add(createModernLabel("ID Livre * :"));
        formPanel.add(txtIdLivre);
        
        JButton btnVoirAdherents = createModernButton("📋 Voir adhérents", PRIMARY_COLOR);
        JButton btnVoirLivres = createModernButton("📚 Voir livres", SUCCESS_COLOR);
        
        btnVoirAdherents.addActionListener(e -> afficherAdherentsDisponibles());
        btnVoirLivres.addActionListener(e -> afficherLivresDisponibles());
        
        formPanel.add(btnVoirAdherents);
        formPanel.add(btnVoirLivres);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        buttonPanel.setBackground(CARD_BG);
        buttonPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        
        JButton btnValider = createModernButton("✓ Valider", PRIMARY_COLOR);
        JButton btnAnnuler = createModernButton("✗ Annuler", SECONDARY_COLOR);
        
        btnValider.addActionListener(e -> {
            try {
                int idAdherent = Integer.parseInt(txtIdAdherent.getText().trim());
                int idLivre = Integer.parseInt(txtIdLivre.getText().trim());
                
                Adherent adherent = bibliothequeService.getAdherentParId(idAdherent);
                Livre livre = bibliothequeService.getLivreParId(idLivre);
                
                if (adherent == null) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Adhérent introuvable avec l'ID: " + idAdherent,
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                if (livre == null) {
                    JOptionPane.showMessageDialog(dialog, 
                        "Livre introuvable avec l'ID: " + idLivre,
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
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
                
                int confirm = JOptionPane.showConfirmDialog(dialog, message,
                        "Confirmation", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    Emprunt emprunt = bibliothequeService.emprunterLivre(idAdherent, idLivre);
                    actualiser();
                    dialog.dispose();
                    
                    JOptionPane.showMessageDialog(this,
                            "✓ Emprunt effectué avec succès !\n\n" +
                            "ID Emprunt : " + emprunt.getId() + "\n" +
                            "Date de retour prévue : " + emprunt.getDateRetourPrevue(),
                            "Succès", JOptionPane.INFORMATION_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, 
                    "Les IDs doivent être des nombres valides",
                    "Erreur de format", JOptionPane.ERROR_MESSAGE);
            } catch (AdherentInexistantException | LivreIndisponibleException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnAnnuler.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(btnValider);
        buttonPanel.add(btnAnnuler);
        
        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setSize(550, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void afficherAdherentsDisponibles() {
        StringBuilder liste = new StringBuilder();
        liste.append("╔═══════════════════════════════════════════════╗\n");
        liste.append("║     ADHÉRENTS DISPONIBLES                     ║\n");
        liste.append("╚═══════════════════════════════════════════════╝\n\n");
        
        int count = 0;
        for (Adherent a : bibliothequeService.getAdherents()) {
            if (a.isActif() && a.getNombreEmpruntsActifs() < a.getLimiteEmprunts()) {
                liste.append(String.format("  ID : %d\n", a.getId()));
                liste.append(String.format("  Nom : %s %s\n", a.getNom(), a.getPrenom()));
                liste.append(String.format("  Email : %s\n", a.getEmail()));
                liste.append(String.format("  Type : %s\n", a.getTypeAbonnement()));
                liste.append(String.format("  Emprunts : %d / %d\n", 
                        a.getNombreEmpruntsActifs(), a.getLimiteEmprunts()));
                if (a.getSoldeAmendes() > 0) {
                    liste.append(String.format("  ⚠️ Amendes : %.2f€\n", a.getSoldeAmendes()));
                }
                liste.append("\n───────────────────────────────────────────────\n\n");
                count++;
            }
        }
        
        if (count == 0) {
            liste.append("  Aucun adhérent disponible pour emprunter.\n");
        } else {
            liste.insert(0, String.format("Total : %d adhérent(s) disponible(s)\n\n", count));
        }
        
        afficherDialogueInfo("📋 Adhérents disponibles", liste.toString(), 600, 550);
    }
    
    private void afficherLivresDisponibles() {
        StringBuilder liste = new StringBuilder();
        liste.append("╔═══════════════════════════════════════════════╗\n");
        liste.append("║     LIVRES DISPONIBLES                        ║\n");
        liste.append("╚═══════════════════════════════════════════════╝\n\n");
        
        int count = 0;
        for (Livre l : bibliothequeService.getCatalogue()) {
            if (l.isDisponible()) {
                liste.append(String.format("  ID : %d\n", l.getId()));
                liste.append(String.format("  Titre : %s\n", l.getTitre()));
                liste.append(String.format("  Auteur : %s\n", l.getAuteur()));
                liste.append(String.format("  Type : %s\n", l.getType()));
                liste.append(String.format("  Année : %d\n", l.getAnneePublication()));
                liste.append(String.format("  Emplacement : %s\n", l.getEmplacement()));
                
                if (l.getNote() > 0) {
                    liste.append(String.format("  Note : %.1f/5 ⭐ (%d avis)\n", 
                            l.getNote(), l.getNombreAvis()));
                }
                
                if (l instanceof Roman) {
                    Roman r = (Roman) l;
                    liste.append(String.format("  Genre : %s | %d pages\n", 
                            r.getGenre(), r.getNombrePages()));
                } else if (l instanceof These) {
                    These t = (These) l;
                    liste.append(String.format("  Domaine : %s\n", t.getDomaine()));
                    liste.append(String.format("  Université : %s\n", t.getUniversite()));
                }
                
                liste.append("\n───────────────────────────────────────────────\n\n");
                count++;
            }
        }
        
        if (count == 0) {
            liste.append("  Aucun livre disponible actuellement.\n");
        } else {
            liste.insert(0, String.format("Total : %d livre(s) disponible(s)\n\n", count));
        }
        
        afficherDialogueInfo("📚 Livres disponibles", liste.toString(), 650, 550);
    }
    
    private void retournerLivre() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un emprunt", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);
        
        if (emprunt == null) return;
        
        if (emprunt.isRetourne()) {
            JOptionPane.showMessageDialog(this, 
                "Ce livre a déjà été retourné", 
                "Déjà retourné",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        StringBuilder message = new StringBuilder();
        message.append("Confirmer le retour ?\n\n");
        message.append("Livre : ").append(emprunt.getLivre().getTitre()).append("\n");
        message.append("Adhérent : ").append(emprunt.getAdherent().getNom())
                .append(" ").append(emprunt.getAdherent().getPrenom()).append("\n");
        
        if (emprunt.estEnRetard()) {
            long joursRetard = emprunt.getJoursRetard();
            double amende = joursRetard * 0.5;
            message.append("\n⚠️ RETARD : ").append(joursRetard).append(" jour(s)\n");
            message.append("Amende : ").append(String.format("%.2f€", amende)).append("\n");
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, message.toString(),
                "Confirmer le retour", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            bibliothequeService.retournerLivre(idEmprunt);
            actualiser();
            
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
    
    private void prolongerEmprunt() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un emprunt", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);
        
        if (emprunt == null) return;
        
        if (emprunt.isRetourne()) {
            JOptionPane.showMessageDialog(this, 
                "Impossible de prolonger un emprunt terminé",
                "Emprunt terminé", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (emprunt.isProlonge()) {
            JOptionPane.showMessageDialog(this, 
                "Cet emprunt a déjà été prolongé une fois",
                "Déjà prolongé", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (emprunt.estEnRetard()) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de prolonger un emprunt en retard",
                    "Emprunt en retard", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Prolonger l'emprunt de 7 jours ?\n\n" +
                "Nouvelle date de retour : " + emprunt.getDateRetourPrevue().plusWeeks(1),
                "Confirmer la prolongation", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (emprunt.prolonger()) {
                actualiser();
                JOptionPane.showMessageDialog(this,
                        "✓ Emprunt prolongé jusqu'au " + emprunt.getDateRetourPrevue(),
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Échec de la prolongation",
                    "Erreur", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void afficherDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un emprunt", 
                "Aucune sélection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idEmprunt = (int) table.getValueAt(selectedRow, 0);
        Emprunt emprunt = bibliothequeService.getEmprunts().stream()
                .filter(e -> e.getId() == idEmprunt)
                .findFirst()
                .orElse(null);
        
        if (emprunt != null) {
            StringBuilder details = new StringBuilder();
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     INFORMATIONS EMPRUNT                      ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            details.append("  ID Emprunt : ").append(emprunt.getId()).append("\n");
            details.append("  Date d'emprunt : ").append(emprunt.getDateEmprunt()).append("\n");
            details.append("  Date retour prévue : ").append(emprunt.getDateRetourPrevue()).append("\n");
            
            if (emprunt.isRetourne()) {
                details.append("  Date retour effective : ").append(emprunt.getDateRetourEffective()).append("\n");
            }
            
            details.append("  Statut : ").append(emprunt.isRetourne() ? "✓ Retourné" : "⏳ En cours").append("\n");
            details.append("  Prolongé : ").append(emprunt.isProlonge() ? "Oui" : "Non").append("\n\n");
            
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     ADHÉRENT                                  ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            Adherent adherent = emprunt.getAdherent();
            details.append("  Nom : ").append(adherent.getNom()).append(" ")
                    .append(adherent.getPrenom()).append("\n");
            details.append("  Email : ").append(adherent.getEmail()).append("\n");
            details.append("  Type : ").append(adherent.getTypeAbonnement()).append("\n\n");
            
            details.append("╔═══════════════════════════════════════════════╗\n");
            details.append("║     LIVRE                                     ║\n");
            details.append("╚═══════════════════════════════════════════════╝\n\n");
            
            Livre livre = emprunt.getLivre();
            details.append("  Titre : ").append(livre.getTitre()).append("\n");
            details.append("  Auteur : ").append(livre.getAuteur()).append("\n");
            details.append("  Type : ").append(livre.getType()).append("\n");
            details.append("  Emplacement : ").append(livre.getEmplacement()).append("\n\n");
            
            if (emprunt.estEnRetard()) {
                details.append("╔═══════════════════════════════════════════════╗\n");
                details.append("║     ⚠️  RETARD                                 ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append("  Jours de retard : ").append(emprunt.getJoursRetard()).append("\n");
                details.append("  Amende : ").append(String.format("%.2f€", emprunt.getAmendeCalculee())).append("\n");
            }
            
            if (!emprunt.getRemarques().isEmpty()) {
                details.append("\n╔═══════════════════════════════════════════════╗\n");
                details.append("║     REMARQUES                                 ║\n");
                details.append("╚═══════════════════════════════════════════════╝\n\n");
                details.append(emprunt.getRemarques()).append("\n");
            }
            
            afficherDialogueInfo("👁️ Détails de l'emprunt", details.toString(), 600, 600);
        }
    }
    
    private void afficherDialogueInfo(String titre, String contenu, int width, int height) {
        JTextArea textArea = new JTextArea(contenu);
        textArea.setEditable(false);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        textArea.setBackground(new Color(250, 250, 250));
        textArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        textArea.setCaretPosition(0);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(width, height));
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        
        JOptionPane.showMessageDialog(this, scrollPane, titre, JOptionPane.INFORMATION_MESSAGE);
    }
}
