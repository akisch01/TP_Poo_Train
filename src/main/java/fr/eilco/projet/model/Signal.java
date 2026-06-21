package fr.eilco.projet.model;

public class Signal extends Noeud {

    private final Segment segmentAssocie;
    private boolean forceRouge = false;

    public Signal(String id, Segment segment) {
        super(id, calculerX(segment), calculerY(segment));
        this.segmentAssocie = segment;
    }

    private static double calculerX(Segment s) {
        double xA = s.getNoeudA().getX();
        double xB = s.getNoeudB().getX();
        double yA = s.getNoeudA().getY();
        double yB = s.getNoeudB().getY();
        double L = s.longueur();
        if (L < 1) return xB;
        
        // On se place à la FIN du segment (noeud B)
        // On recule de 40 pixels par rapport à la fin pour être visible avant la jonction
        double dx = (xB - xA) / L;
        double dy = (yB - yA) / L;
        
        // Position près de la fin + décalage perpendiculaire
        return xB - dx * 40 - dy * 25;
    }

    private static double calculerY(Segment s) {
        double xA = s.getNoeudA().getX();
        double xB = s.getNoeudB().getX();
        double yA = s.getNoeudA().getY();
        double yB = s.getNoeudB().getY();
        double L = s.longueur();
        if (L < 1) return yB;
        
        double dx = (xB - xA) / L;
        double dy = (yB - yA) / L;
        
        return yB - dy * 40 + dx * 25;
    }

    public Segment getSegmentAssocie() { return segmentAssocie; }

    public void basculer() {
        this.forceRouge = !this.forceRouge;
    }

    /** Vert si le segment associé est libre ET que le signal n'est pas forcé au rouge. */
    public boolean estVert() {
        if (forceRouge) return false;
        return segmentAssocie.estLibre();
    }
}