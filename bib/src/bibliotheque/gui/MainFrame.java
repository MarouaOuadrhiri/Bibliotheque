package bibliotheque.gui;

import bibliotheque.model.*;
import bibliotheque.service.*;
import bibliotheque.persistence.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

/**
 * MODERN ADMIN DASHBOARD - Version Premium
 * Interface ultra-moderne avec design professionnel
 */
public class MainFrame extends JFrame {
    // ===================== SERVICES =====================
    private BibliothequeService bibliothequeService;
    private RechercheService rechercheService;
    private StatistiqueService statistiqueService;
    
    // ===================== COMPOSANTS UI =====================
    private JPanel contentPanel;
    private CRUDLivresPanel livresPanel;
    private CRUDAdherentsPanel adherentsPanel;
    private CRUDEmpruntsPanel empruntsPanel;
    private StatPanel statPanel;
    
    // === PALETTE DE COULEURS MODERNE ===
    private static final Color PRIMARY_BG = new Color(15, 23, 42);
    private static final Color SIDEBAR_BG = new Color(30, 41, 59);
    private static final Color SIDEBAR_HOVER = new Color(51, 65, 85);
    private static final Color SIDEBAR_ACTIVE = new Color(99, 102, 241);
    private static final Color CONTENT_BG = new Color(248, 250, 252);
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_PURPLE = new Color(139, 92, 246);
    private static final Color ACCENT_GREEN = new Color(34, 197, 94);
    private static final Color ACCENT_ORANGE = new Color(251, 146, 60);
    private static final Color TEXT_LIGHT = new Color(241, 245, 249);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    
    private JButton currentActiveButton = null;
    
    public MainFrame() {
        initServices();
        initModernUI();
        
        // 🔥 CHARGEMENT CSV APRÈS L'INITIALISATION COMPLÈTE DE L'UI
        SwingUtilities.invokeLater(() -> {
            chargerDonneesCSV();
        });
    }
    
    private void initServices() {
        bibliothequeService = new BibliothequeService();
        rechercheService = new RechercheService(bibliothequeService);
        statistiqueService = new StatistiqueService(bibliothequeService);
    }
    
    /**
     * Interface ultra-moderne avec sidebar et design professionnel
     */
    private void initModernUI() {
        setTitle("📚 Admin Dashboard - Bibliothèque");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        
        // Panel principal avec sidebar
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(CONTENT_BG);
        
        // ========== SIDEBAR MODERNE ==========
        JPanel sidebar = createModernSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);
        
        // ========== ZONE DE CONTENU ==========
        JPanel rightPanel = new JPanel(new BorderLayout(0, 0));
        rightPanel.setBackground(CONTENT_BG);
        
        // Zone de contenu avec padding
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CONTENT_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Initialisation des panels
        livresPanel = new CRUDLivresPanel(bibliothequeService, rechercheService);
        adherentsPanel = new CRUDAdherentsPanel(bibliothequeService, rechercheService);
        empruntsPanel = new CRUDEmpruntsPanel(bibliothequeService);
        statPanel = new StatPanel(statistiqueService, bibliothequeService);
        
        // Afficher le dashboard par défaut
        contentPanel.add(statPanel, BorderLayout.CENTER);
        
        rightPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Status bar moderne
        JPanel statusBar = createModernStatusBar();
        rightPanel.add(statusBar, BorderLayout.SOUTH);
        
        mainPanel.add(rightPanel, BorderLayout.CENTER);
        add(mainPanel);
    }
    
    /**
     * Crée une sidebar moderne avec navigation
     */
    private JPanel createModernSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, getHeight()));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85)));
        
        // Logo et titre
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBackground(PRIMARY_BG);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        logoPanel.setMaximumSize(new Dimension(280, 100));
        
        JLabel lblLogo = new JLabel("📚 Bibliothèque");
        lblLogo.setFont(new Font("Segoe UI emoji", Font.BOLD, 22));
        lblLogo.setForeground(TEXT_LIGHT);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblSubtitle = new JLabel("Admin Dashboard");
        lblSubtitle.setFont(new Font("Segoe UI emoji", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(148, 163, 184));
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        logoPanel.add(lblLogo);
        logoPanel.add(Box.createVerticalStrut(5));
        logoPanel.add(lblSubtitle);
        
        sidebar.add(logoPanel);
        sidebar.add(Box.createVerticalStrut(20));
        
        // Section Navigation
        JLabel lblNav = new JLabel("  NAVIGATION");
        lblNav.setFont(new Font("Segoe UI emoji", Font.BOLD, 11));
        lblNav.setForeground(new Color(148, 163, 184));
        lblNav.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNav.setMaximumSize(new Dimension(280, 25));
        sidebar.add(lblNav);
        sidebar.add(Box.createVerticalStrut(10));
        
        // Boutons de navigation
        JButton btnDashboard = createSidebarButton("📊 Dashboard", true);
        btnDashboard.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JButton btnLivres = createSidebarButton("📚 Livres", false);
        btnLivres.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JButton btnAdherents = createSidebarButton("👥 Adhérents", false);
        btnAdherents.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        JButton btnEmprunts = createSidebarButton("📋 Emprunts", false);
        btnEmprunts.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        
        // Actions
        btnDashboard.addActionListener(e -> {
            switchPanel(statPanel);
            setActiveButton(btnDashboard);
            statPanel.actualiser();
        });
        
        btnLivres.addActionListener(e -> {
            switchPanel(livresPanel);
            setActiveButton(btnLivres);
            livresPanel.actualiser();
        });
        
        btnAdherents.addActionListener(e -> {
            switchPanel(adherentsPanel);
            setActiveButton(btnAdherents);
            adherentsPanel.actualiser();
        });
        
        btnEmprunts.addActionListener(e -> {
            switchPanel(empruntsPanel);
            setActiveButton(btnEmprunts);
            empruntsPanel.actualiser();
        });
        
        sidebar.add(btnDashboard);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(btnLivres);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(btnAdherents);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(btnEmprunts);
        
        currentActiveButton = btnDashboard;
        
        sidebar.add(Box.createVerticalStrut(30));
        
        // Section Actions
        JLabel lblActions = new JLabel("  ACTIONS");
        lblActions.setFont(new Font("Segoe UI emoji", Font.BOLD, 11));
        lblActions.setForeground(new Color(148, 163, 184));
        lblActions.setMaximumSize(new Dimension(280, 25));
        sidebar.add(lblActions);
        sidebar.add(Box.createVerticalStrut(10));
        
        // Bouton Sauvegarder
        JButton btnSave = createSidebarButton("💾 Sauvegarder", false);
        btnSave.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnSave.addActionListener(e -> sauvegarderDonnees());
        
        // Bouton Charger
        JButton btnLoad = createSidebarButton("📂 Recharger CSV", false);
        btnLoad.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnLoad.addActionListener(e -> chargerDonneesCSV());
        
        // Bouton Guide
        JButton btnGuide = createSidebarButton("📖 Guide", false);
        btnGuide.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnGuide.addActionListener(e -> afficherGuide());
        
        // Bouton Quitter
        JButton btnQuit = createSidebarButton("🚪 Quitter", false);
        btnQuit.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnQuit.addActionListener(e -> quitterApplication());
        
        sidebar.add(btnSave);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(btnLoad);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(btnGuide);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(btnQuit);
        
        sidebar.add(Box.createVerticalGlue());
        
        return sidebar;
    }
    
    /**
     * Crée un bouton de sidebar
     */
    private JButton createSidebarButton(String text, boolean isActive) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(TEXT_LIGHT);
        button.setBackground(isActive ? SIDEBAR_ACTIVE : SIDEBAR_BG);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(280, 45));
        button.setPreferredSize(new Dimension(280, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, isActive ? ACCENT_BLUE : SIDEBAR_BG),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button != currentActiveButton) {
                    button.setBackground(SIDEBAR_HOVER);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (button != currentActiveButton) {
                    button.setBackground(SIDEBAR_BG);
                }
            }
        });
        
        return button;
    }
    
    /**
     * Switch entre les panels
     */
    private void switchPanel(JPanel newPanel) {
        contentPanel.removeAll();
        contentPanel.add(newPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    /**
     * Met à jour le bouton actif
     */
    private void setActiveButton(JButton button) {
        if (currentActiveButton != null) {
            currentActiveButton.setBackground(SIDEBAR_BG);
            currentActiveButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, SIDEBAR_BG),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
            ));
        }
        
        currentActiveButton = button;
        button.setBackground(SIDEBAR_ACTIVE);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT_BLUE),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
    }
    
    /**
     * Crée la barre de statut moderne
     */
    private JPanel createModernStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(12, 25, 12, 25)
        ));
        
        JLabel lblStatus = new JLabel("● Système opérationnel");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblStatus.setForeground(ACCENT_GREEN);
        
        statusBar.add(lblStatus);
        
        return statusBar;
    }
    
    /**
     * Chargement des données CSV avec gestion d'erreurs améliorée
     */
    private void chargerDonneesCSV() {
        try {
            File fichierLivres = new File("livres.csv");
            File fichierAdherents = new File("adherents.csv");
            File fichierEmprunts = new File("emprunts.csv");
            
            System.out.println("🔍 Vérification des fichiers CSV...");
            System.out.println("  - livres.csv existe: " + fichierLivres.exists());
            System.out.println("  - adherents.csv existe: " + fichierAdherents.exists());
            System.out.println("  - emprunts.csv existe: " + fichierEmprunts.exists());
            
            if (!fichierLivres.exists() && !fichierAdherents.exists()) {
                System.out.println("⚠️ Aucun fichier CSV trouvé - Démarrage avec données vides");
                showModernDialog(
                    "Information",
                    "Aucune donnée CSV trouvée.\nDémarrage avec une base vide.",
                    JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }
            
            // Vider les données existantes
            bibliothequeService.viderCatalogue();
            bibliothequeService.viderAdherents();
            bibliothequeService.viderEmprunts();
            
            int nbLivres = 0;
            int nbAdherents = 0;
            int nbEmprunts = 0;
            
            // Charger les livres
            if (fichierLivres.exists()) {
                System.out.println("📚 Chargement des livres...");
                var livres = CSVManager.chargerLivres("livres.csv");
                bibliothequeService.ajouterLivres(livres);
                nbLivres = livres.size();
                System.out.println("  ✓ " + nbLivres + " livres chargés");
            }
            
            // Charger les adhérents
            if (fichierAdherents.exists()) {
                System.out.println("👥 Chargement des adhérents...");
                var adherents = CSVManager.chargerAdherents("adherents.csv");
                bibliothequeService.ajouterAdherents(adherents);
                nbAdherents = adherents.size();
                System.out.println("  ✓ " + nbAdherents + " adhérents chargés");
            }
            
            // Charger les emprunts
            if (fichierEmprunts.exists() && nbLivres > 0 && nbAdherents > 0) {
                System.out.println("📋 Chargement des emprunts...");
                var emprunts = CSVManager.chargerEmprunts(
                    "emprunts.csv",
                    bibliothequeService.getAdherents(),
                    bibliothequeService.getCatalogue()
                );
                bibliothequeService.ajouterEmprunts(emprunts);
                nbEmprunts = emprunts.size();
                System.out.println("  ✓ " + nbEmprunts + " emprunts chargés");
            }
            
            // Actualiser tous les panels
            System.out.println("🔄 Actualisation de l'interface...");
            livresPanel.actualiser();
            adherentsPanel.actualiser();
            empruntsPanel.actualiser();
            statPanel.actualiser();
            
            System.out.println("✅ Chargement terminé avec succès!");
            
            // Afficher le résumé
            showModernDialog(
                "✅ Chargement réussi",
                String.format(
                    "📚 %d livres chargés\n" +
                    "👥 %d adhérents chargés\n" +
                    "📋 %d emprunts chargés",
                    nbLivres,
                    nbAdherents,
                    nbEmprunts
                ),
                JOptionPane.INFORMATION_MESSAGE
            );
            
        } catch (Exception e) {
            System.err.println("❌ ERREUR lors du chargement CSV:");
            e.printStackTrace();
            
            showModernDialog(
                "❌ Erreur de chargement",
                "Impossible de charger les données CSV:\n\n" + 
                e.getClass().getSimpleName() + ": " + e.getMessage() +
                "\n\nVérifiez les fichiers CSV et leur format.",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    /**
     * Sauvegarde des données
     */
    private void sauvegarderDonnees() {
        try {
            System.out.println("💾 Sauvegarde des données...");
            
            CSVManager.sauvegarderLivres(bibliothequeService.getCatalogue(), "livres.csv");
            System.out.println("  ✓ Livres sauvegardés");
            
            CSVManager.sauvegarderAdherents(bibliothequeService.getAdherents(), "adherents.csv");
            System.out.println("  ✓ Adhérents sauvegardés");
            
            CSVManager.sauvegarderEmprunts(bibliothequeService.getEmprunts(), "emprunts.csv");
            System.out.println("  ✓ Emprunts sauvegardés");
            
            System.out.println("✅ Sauvegarde terminée!");
            
            showModernDialog(
                "✅ Succès",
                String.format(
                    "Données sauvegardées avec succès!\n\n" +
                    "📚 %d livres\n" +
                    "👥 %d adhérents\n" +
                    "📋 %d emprunts",
                    bibliothequeService.getCatalogue().size(),
                    bibliothequeService.getAdherents().size(),
                    bibliothequeService.getEmprunts().size()
                ),
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            System.err.println("❌ ERREUR lors de la sauvegarde:");
            ex.printStackTrace();
            
            showModernDialog(
                "❌ Erreur",
                "Impossible de sauvegarder:\n\n" + ex.getMessage(),
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    /**
     * Quitter l'application
     */
    private void quitterApplication() {
        int choix = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous sauvegarder avant de quitter ?",
            "Confirmation",
            JOptionPane.YES_NO_CANCEL_OPTION
        );
        
        if (choix == JOptionPane.YES_OPTION) {
            sauvegarderDonnees();
            System.exit(0);
        } else if (choix == JOptionPane.NO_OPTION) {
            System.exit(0);
        }
    }
    
    /**
     * Affiche le guide utilisateur
     */
    // private void afficherGuide() {
    //     String guide = "═══ GUIDE D'UTILISATION ═══\n\n" +
    //             "📊 DASHBOARD\n" +
    //             "• Vue d'ensemble des statistiques\n" +
    //             "• Graphiques et métriques clés\n\n" +
                
    //             "📚 GESTION DES LIVRES\n" +
    //             "• Ajouter, modifier, supprimer des livres\n" +
    //             "• Système de notation (0-5 étoiles)\n" +
    //             "• Recherche et filtres avancés\n\n" +
                
    //             "👥 GESTION DES ADHÉRENTS\n" +
    //             "• Gérer les abonnements (Standard, Premium, VIP)\n" +
    //             "• Suivi des amendes\n" +
    //             "• Historique des emprunts\n\n" +
                
    //             "📋 GESTION DES EMPRUNTS\n" +
    //             "• Créer et retourner des emprunts\n" +
    //             "• Prolongations automatiques\n" +
    //             "• Gestion des retards et amendes\n\n" +
                
    //             "💾 SAUVEGARDE\n" +
    //             "• Format CSV automatique\n" +
    //             "• Bouton de sauvegarde dans la sidebar\n" +
    //             "• Rechargement manuel possible\n\n" +
                
    //             "⚡ ASTUCES\n" +
    //             "• Double-clic pour voir les détails\n" +
    //             "• Utilisez les filtres pour affiner les résultats\n" +
    //             "• Navigation rapide via la sidebar\n" +
    //             "• Les données se chargent automatiquement au démarrage";
        
    //     JTextArea textArea = new JTextArea(guide);
    //     textArea.setEditable(false);
    //     textArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    //     textArea.setBackground(new Color(248, 250, 252));
    //     textArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
    //     JScrollPane scrollPane = new JScrollPane(textArea);
    //     scrollPane.setPreferredSize(new Dimension(600, 500));
    //     scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        
    //     JOptionPane.showMessageDialog(
    //         this,
    //         scrollPane,
    //         "📖 Guide d'utilisation",
    //         JOptionPane.PLAIN_MESSAGE
    //     );
    // }
     private void afficherGuide() {
        String guide = "╔═══════════════════════════════════════════════════════════╗\n" +
                "║        📖  GUIDE D'UTILISATION COMPLET                    ║\n" +
                "╚═══════════════════════════════════════════════════════════╝\n\n" +
                
                "┌─────────────────────────────────────────────────────────┐\n" +
                "│  📚  GESTION DES LIVRES                                 │\n" +
                "└─────────────────────────────────────────────────────────┘\n\n" +
                
                "  ➕ Ajouter\n" +
                "     • Créer un nouveau livre (Roman ou Thèse)\n" +
                "     • Remplir tous les champs obligatoires (*)\n\n" +
                
                "  ✏️  Modifier\n" +
                "     • Sélectionner un livre dans la liste\n" +
                "     • Éditer les informations\n\n" +
                
                "  🗑️  Supprimer\n" +
                "     • Uniquement pour les livres disponibles\n" +
                "     • Confirmation requise\n\n" +
                
                "  ⭐ Noter\n" +
                "     • Évaluer de 0 à 5 étoiles\n" +
                "     • Calcul automatique de la moyenne\n\n" +
                
                "  🔍 Rechercher\n" +
                "     • Par titre, auteur, type\n" +
                "     • Filtres de disponibilité\n\n" +
                
                "┌─────────────────────────────────────────────────────────┐\n" +
                "│  👥  GESTION DES ADHÉRENTS                              │\n" +
                "└─────────────────────────────────────────────────────────┘\n\n" +
                
                "  Types d'abonnement :\n" +
                "     • Standard : 5 emprunts max, 14 jours\n" +
                "     • Premium  : 10 emprunts max, 21 jours\n" +
                "     • VIP      : 20 emprunts max, 30 jours\n\n" +
                
                "  Fonctionnalités :\n" +
                "     • Activation/Désactivation de compte\n" +
                "     • Gestion des amendes\n" +
                "     • Historique des emprunts\n\n" +
                
                "┌─────────────────────────────────────────────────────────┐\n" +
                "│  📋  GESTION DES EMPRUNTS                               │\n" +
                "└─────────────────────────────────────────────────────────┘\n\n" +
                
                "  ➕ Nouvel emprunt\n" +
                "     • Vérification de disponibilité\n" +
                "     • Respect des limites d'emprunt\n\n" +
                
                "  ↩️  Retourner\n" +
                "     • Marquer comme retourné\n" +
                "     • Calcul automatique des amendes\n\n" +
                
                "  ⏱️  Prolonger\n" +
                "     • Extension de 7 jours\n" +
                "     • Une seule fois par emprunt\n" +
                "     • Impossible si retard en cours\n\n" +
                
                "  Système d'amendes :\n" +
                "     • 1,50DH par jour de retard\n" +
                "     • Ajout automatique au compte\n\n" +
                
                "┌─────────────────────────────────────────────────────────┐\n" +
                "│  📊  STATISTIQUES                                       │\n" +
                "└─────────────────────────────────────────────────────────┘\n\n" +
                
                "  Indicateurs clés :\n" +
                "     • Total de livres et disponibilité\n" +
                "     • Nombre d'adhérents actifs\n" +
                "     • Taux d'occupation\n" +
                "     • Emprunts en retard\n\n" +
                
                "  Analyses visuelles :\n" +
                "     • Top 10 des livres populaires\n" +
                "     • Répartition par type et genre\n" +
                "     • Graphiques en barres\n\n" +
                
                "┌─────────────────────────────────────────────────────────┐\n" +
                "│  ⌨️  RACCOURCIS CLAVIER                                 │\n" +
                "└─────────────────────────────────────────────────────────┘\n\n" +
                
                "  Ctrl + S  →  Sauvegarder\n" +
                "  Ctrl + R  →  Recharger les données\n" +
                "  Ctrl + Q  →  Quitter l'application\n" +
                "  F1        →  Afficher ce guide\n\n" +
                
                "┌─────────────────────────────────────────────────────────┐\n" +
                "│  💡  ASTUCES ET BONNES PRATIQUES                        │\n" +
                "└─────────────────────────────────────────────────────────┘\n\n" +
                
                "  • Sauvegardez régulièrement vos données\n" +
                "  • Utilisez les filtres pour affiner vos recherches\n" +
                "  • Consultez les statistiques pour optimiser votre gestion\n" +
                "  • Les champs avec * sont obligatoires\n" +
                "  • Double-clic sur une ligne pour voir les détails\n\n" +
                
                "═══════════════════════════════════════════════════════════\n" +
                "  Pour plus d'aide, contactez le support technique\n" +
                "═══════════════════════════════════════════════════════════";
        
        afficherDialogueInfo("Guide d'utilisation", guide, 600, 650);
    }
        
    private void afficherDialogueInfo(String titre, String contenu, int width, int height) {
        JTextArea textArea = new JTextArea(contenu);
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        //textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setBackground(new Color(250, 250, 250));
        textArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        textArea.setCaretPosition(0);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(width, height));
        scrollPane.setBorder(BorderFactory.createLineBorder(TEXT_DARK, 1));
        
        JOptionPane.showMessageDialog(this, scrollPane, titre, JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Dialog moderne personnalisé
     */
    private void showModernDialog(String title, String message, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}