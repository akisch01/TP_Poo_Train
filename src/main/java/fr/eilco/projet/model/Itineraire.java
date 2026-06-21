package fr.eilco.projet.model;

import java.util.List;
import java.util.ArrayList;

public class Itineraire {
    private List<Segment> segments;

    public Itineraire(List<Segment> segments) {
        this.segments = new ArrayList<>(segments);
    }

    public List<Segment> getSegments() {
        return segments;
    }

    public boolean estVide() {
        return segments.isEmpty();
    }
}
