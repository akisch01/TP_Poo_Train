package fr.eilco.projet.model;

/**
 * Représente un point de connexion dans le réseau ferroviaire.
 * Un noeud peut être une gare, un aiguillage ou une simple jonction.
 */
public abstract class Noeud {
    private final String id;
    private final double x;
    private final double y;

    public Noeud(String id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public String getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
