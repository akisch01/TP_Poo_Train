package fr.eilco.projet.model;

public class Train {
    private String id;
    private double vitesse;
    private Itineraire itineraire;
    private Segment segmentCourant;
    private double s;
    private int indexSegment;
    private Reseau reseau;

    public Train(String id, double vitesse, Itineraire itineraire, Reseau reseau) {
        this.id = id;
        this.vitesse = vitesse;
        this.itineraire = itineraire;
        this.reseau = reseau;
        this.s = 0.0;
        this.indexSegment = 0;
        if (itineraire != null && !itineraire.estVide()) {
            this.segmentCourant = itineraire.getSegments().get(indexSegment);
            // Tenter de réserver le premier segment
            if (!this.segmentCourant.reserver(this.id)) {
                // Si on ne peut pas réserver, on commence bloqué
            }
        } else {
            this.segmentCourant = null;
        }
    }

    public void avancer(double dt) {
        if (estTermine()) {
            return;
        }

        if (segmentCourant == null) return;

        // Respecter la vitesse max du segment actuel
        double vitesseEffective = Math.min(this.vitesse, segmentCourant.getVitesseMax());

        // Si le train n'a pas pu réserver son segment actuel au départ, il réessaie à chaque tick
        if (!segmentCourant.reserver(this.id)) {
            return; // Bloqué au départ
        }

        double nouvellePosition = s + vitesseEffective * dt;

        while (segmentCourant != null && nouvellePosition >= segmentCourant.longueur()) {
            double L = segmentCourant.longueur();
            double reste = nouvellePosition - L;
            
            int nextIndex = indexSegment + 1;
            if (nextIndex < itineraire.getSegments().size()) {
                Segment suivant = itineraire.getSegments().get(nextIndex);
                
                boolean passagePossible = true;

                Noeud junction;
                if (segmentCourant.getNoeudA().equals(suivant.getNoeudA()) || segmentCourant.getNoeudA().equals(suivant.getNoeudB())) {
                    junction = segmentCourant.getNoeudA();
                } else {
                    junction = segmentCourant.getNoeudB();
                }

                // 1. Vérification de l'Aiguillage
                if (junction instanceof Aiguillage) {
                    Aiguillage a = (Aiguillage) junction;
                    if (a.getSortieActive() != suivant) {
                        passagePossible = false;
                    }
                }
                
                // 2. Vérification du Signal
                if (passagePossible && reseau != null) {
                    Signal sig = reseau.getSignalAt(junction, suivant);
                    if (sig != null && !sig.estVert()) {
                        passagePossible = false;
                    }
                }

                // 3. Tentative de réservation seulement si le passage est physiquement possible
                if (passagePossible) {
                    if (suivant.reserver(this.id)) {
                        segmentCourant.liberer(this.id);
                        segmentCourant = suivant;
                        indexSegment = nextIndex;
                        nouvellePosition = reste;
                    } else {
                        // Segment suivant occupé par un autre train
                        s = L;
                        return;
                    }
                } else {
                    // Bloqué par aiguillage ou signal
                    s = L;
                    return; 
                }
            } else {
                segmentCourant.liberer(this.id);
                segmentCourant = null;
                s = L;
                return;
            }
        }
        
        s = nouvellePosition;
    }

    public void recommencer() {
        if (itineraire != null && !itineraire.estVide()) {
            this.indexSegment = 0;
            this.s = 0.0;
            this.segmentCourant = itineraire.getSegments().get(0);
        }
    }

    public Itineraire getItineraire() {
        return itineraire;
    }

    public boolean estTermine() {
        return segmentCourant == null;
    }

    public String getId() {
        return id;
    }

    public double getVitesse() {
        return vitesse;
    }

    public Segment getSegmentCourant() {
        return segmentCourant;
    }

    public double getS() {
        return s;
    }
    
    public int getIndexSegment() {
        return indexSegment;
    }

    @Override
    public String toString() {
        String segmentId = (segmentCourant != null) ? segmentCourant.getId() : "null";
        return "Train{" +
                "id='" + id + '\'' +
                ", vitesse=" + vitesse +
                ", indexSegment=" + indexSegment +
                ", segmentCourant=" + segmentId +
                ", s=" + String.format("%.2f", s) +
                '}';
    }
}
