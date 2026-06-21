package fr.eilco.projet.model;

public class Aiguillage extends Noeud {
    private Segment sortie1;
    private Segment sortie2;
    private Segment sortie3;
    private Segment sortieActive;

    public Aiguillage(String id, double x, double y) {
        super(id, x, y);
    }

    public void definirSorties(Segment s1, Segment s2, Segment s3) {
        this.sortie1 = s1;
        this.sortie2 = s2;
        this.sortie3 = s3;
        this.sortieActive = s1;
    }

    public void definirSorties(Segment s1, Segment s2) {
        definirSorties(s1, s2, null);
    }

    public Segment getSortieActive() {
        return sortieActive;
    }

    public Segment getSortie1() {
        return sortie1;
    }

    public Segment getSortie2() {
        return sortie2;
    }

    public Segment getSortie3() {
        return sortie3;
    }

    public void basculer() {
        if (sortieActive == sortie1) {
            sortieActive = sortie2;
        } else if (sortieActive == sortie2) {
            if (sortie3 != null) {
                sortieActive = sortie3;
            } else {
                sortieActive = sortie1;
            }
        } else {
            sortieActive = sortie1;
        }
    }
}
