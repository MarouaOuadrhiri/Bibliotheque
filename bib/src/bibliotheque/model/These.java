package bibliotheque.model;
//Classe représentant un livre de type "Thèse".
public class These extends Livre {
// Propriétés spécifiques à These (en plus de celles héritées de Livre)
    private String domaine; // Domaine de recherche de la thèse
    private String universite;// Université de soutenance
    private String directeurThese;// Nom du directeur de thèse
     // Constructeur
    public These(String titre, String auteur, int anneePublication, 
                 String isbn, String domaine, String universite, String directeurThese) {
        super(titre, auteur, anneePublication, isbn); // Initialisation des propriétés communes
        this.domaine = domaine;// Initialisation du domaine spécifique
        this.universite = universite; // Initialisation de l'université
        this.directeurThese = directeurThese;// Initialisation du directeur de thèse
    }
    
    @Override
    public String getType() {
        return "Thèse";
    }
     // Getters et Setters
    public String getDomaine() { return domaine; }
    public void setDomaine(String domaine) { this.domaine = domaine; }
    
    public String getUniversite() { return universite; }
    public void setUniversite(String universite) { this.universite = universite; }
    
    public String getDirecteurThese() { return directeurThese; }
    public void setDirecteurThese(String directeurThese) { 
        this.directeurThese = directeurThese; 
    }
}