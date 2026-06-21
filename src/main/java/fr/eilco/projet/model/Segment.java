package fr.eilco.projet.model;

/**
 * Représente un segment ferroviaire reliant deux noeuds.
 */
public class Segment implements Reservable {
    private final String id;
    private final Noeud noeudA;
    private final Noeud noeudB;
    private final double vitesseMax;
    private String reservePar = null;

    public Segment(String id, Noeud a, Noeud b, double vitesseMax) {
        this.id = id;
        this.noeudA = a;
        this.noeudB = b;
        this.vitesseMax = vitesseMax;
    }

    @Override
    public boolean reserver(String trainId) {
        if (reservePar == null || reservePar.equals(trainId)) {
            reservePar = trainId;
            return true;
        }
        return false;
    }

    @Override
    public void liberer(String trainId) {
        if (trainId.equals(reservePar)) {
            reservePar = null;
        }
    }

    @Override
    public boolean estLibre() {
        return reservePar == null;
    }

    @Override
    public String reservePar() {
        return reservePar;
    }

    /**
     * Calcule la longueur du segment via la distance euclidienne entre les noeuds.
     */
    public double longueur() {
        double dx = noeudB.getX() - noeudA.getX();
        double dy = noeudB.getY() - noeudA.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Retourne l'extrémité opposée au noeud fourni.
     */
    public Noeud autreExtremite(Noeud n) {
        if (n.equals(noeudA)) {
            return noeudB;
        } else if (n.equals(noeudB)) {
            return noeudA;
        }
        return null; // Ou lever une exception si le noeud ne fait pas partie du segment
    }

    public String getId() {
        return id;
    }

    public double getVitesseMax() {
        return vitesseMax;
    }

    public Noeud getNoeudA() {
        return noeudA;
    }

    public Noeud getNoeudB() {
        return noeudB;
    }
}
