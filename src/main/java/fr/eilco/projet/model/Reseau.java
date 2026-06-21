package fr.eilco.projet.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente l'ensemble du réseau ferroviaire.
 */
public class Reseau {
    private final List<Noeud> noeuds;
    private final List<Segment> segments;
    private final List<Train> trains;

    public Reseau() {
        this.noeuds = new ArrayList<>();
        this.segments = new ArrayList<>();
        this.trains = new ArrayList<>();
    }

    public void ajouterNoeud(Noeud n) {
        for (Noeud existing : noeuds) {
            if (existing.getId().equals(n.getId())) {
                System.err.println("ERREUR : Un noeud avec l'ID " + n.getId() + " existe déjà.");
                return;
            }
        }
        noeuds.add(n);
    }

    public void ajouterSegment(Segment s) {
        for (Segment existing : segments) {
            if (existing.getId().equals(s.getId())) {
                System.err.println("ERREUR : Un segment avec l'ID " + s.getId() + " existe déjà.");
                return;
            }
        }
        segments.add(s);
    }

    public void ajouterTrain(Train t) {
        for (Train existing : trains) {
            if (existing.getId().equals(t.getId())) {
                System.err.println("ERREUR : Un train avec l'ID " + t.getId() + " existe déjà.");
                return;
            }
        }
        trains.add(t);
    }
    public List<Noeud> getNoeuds() {
        return new ArrayList<>(noeuds);
    }

    public List<Segment> getSegments() {
        return new ArrayList<>(segments);
    }
    
    public List<Train> getTrains() {
        return new ArrayList<>(trains);
    }

    public Signal getSignalAt(Noeud junction, Segment segmentSuivant) {
        for (Noeud n : noeuds) {
            if (n instanceof Signal) {
                Signal sig = (Signal) n;
                // Un signal protège l'entrée d'un segment spécifique
                if (sig.getSegmentAssocie().equals(segmentSuivant)) {
                    return sig;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Votre réseau contient :\n");
        sb.append(segments.size()).append(" segment(s) ").append(noeuds.size()).append(" noeud(s) et ").append(trains.size()).append(" train(s)");
        for (Train t : trains) {
            sb.append("\n").append(t.toString());
        }
        return sb.toString();
    }
}
