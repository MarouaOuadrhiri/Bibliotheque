package bibliotheque.model;
// Classe représentant un livre de type "Roman"
// Cette classe hérite de Livre et ajoute des propriétés spécifiques
public class Roman extends Livre {
    // Propriétés SUPPLÉMENTAIRES (en plus de Livre)
    private String genre; // Genre littéraire du roman
    private int nombrePages;// Nombre de pages du roman
    
    // Constructeur
    public Roman(String titre, String auteur, int anneePublication, 
                 String isbn, String genre, int nombrePages) {
        // super() = appelle le constructeur de Livre (la classe mère)
        super(titre, auteur, anneePublication, isbn);// Initialisation des propriétés de Livre
        // Puis on ajoute nos propriétés spécifiques
        this.genre = genre;// Initialisation du genre spécifique
        this.nombrePages = nombrePages; // Initialisation du nombre de pages
    }
    
    // On DOIT définir cette méthode (elle était abstraite dans Livre)
    @Override
    public String getType() {
        return "Roman";
    }
    
    // Getters/Setters spécifiques
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    
    public int getNombrePages() { return nombrePages; }
    public void setNombrePages(int nombrePages) { this.nombrePages = nombrePages; }
}