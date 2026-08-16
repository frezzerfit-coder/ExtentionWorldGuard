package fr.serveur.claims.model;

/**
 * Une taille de claim achetable, définie dans config.yml (section "sizes").
 */
public class ClaimSizeDef {

    private final String key;
    private final String displayName;
    private final int dimension; // côté du carré, en blocs
    private final double price;

    public ClaimSizeDef(String key, String displayName, int dimension, double price) {
        this.key = key;
        this.displayName = displayName;
        this.dimension = dimension;
        this.price = price;
    }

    public String getKey() { return key; }
    public String getDisplayName() { return displayName; }
    public int getDimension() { return dimension; }
    public double getPrice() { return price; }
}
