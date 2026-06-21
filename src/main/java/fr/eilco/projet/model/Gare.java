package fr.eilco.projet.model;

/**
 * Représente une gare dans le réseau.
 * Hérite de la classe Noeud.
 */
public class Gare extends Noeud {
    private final String nom;

    public Gare(String id, String nom, double x, double y) {
        super(id, x, y); // Appel au constructeur de la classe mère (Noeud)
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    @Override
    public String toString() {
        return "Gare " + nom;
    }
}
