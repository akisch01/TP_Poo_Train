package fr.eilco.projet.ui;

import fr.eilco.projet.model.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class ReseauView extends Pane {

    private final Reseau reseau;
    private final Canvas canvas = new Canvas(900, 560);
    
    private final Image railStraight = loadImageOrNull("/images/rail_transparent.png");
    private final Image trainImg = loadImageOrNull("/images/loco.png");

    public ReseauView(Reseau reseau) {
        this.reseau = reseau;
        getChildren().add(canvas);

        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        canvas.setOnMouseClicked(event -> {
            double mouseX = event.getX();
            double mouseY = event.getY();
            
            for (Noeud n : reseau.getNoeuds()) {
                double dx = n.getX() - mouseX;
                double dy = n.getY() - mouseY;
                if (Math.sqrt(dx*dx + dy*dy) < 20) {
                    if (n instanceof Aiguillage) {
                        ((Aiguillage) n).basculer();
                        redraw();
                        return;
                    } else if (n instanceof Signal) {
                        ((Signal) n).basculer();
                        redraw();
                        return;
                    }
                }
            }
        });
    }

    private Image loadImageOrNull(String path) {
        var is = getClass().getResourceAsStream(path);
        if (is == null) return null;
        return new Image(is);
    }

    public void redraw() {

        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#F4F4F4"));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // 1) Segments
        for (Segment s : reseau.getSegments()) {
            double xA = s.getNoeudA().getX();
            double yA = s.getNoeudA().getY();
            double xB = s.getNoeudB().getX();
            double yB = s.getNoeudB().getY();
            
            // Vérifier si c'est un segment de sortie d'aiguillage inactif
            boolean estInactif = false;
            if (s.getNoeudA() instanceof Aiguillage) {
                Aiguillage aig = (Aiguillage) s.getNoeudA();
                if (aig.getSortieActive() != s && (aig.getSortie1() == s || aig.getSortie2() == s || aig.getSortie3() == s)) {
                    estInactif = true;
                }
            }

            if (railStraight != null) {
                double length = s.longueur();
                double angle = Math.toDegrees(Math.atan2(yB - yA, xB - xA));
                
                g.save();
                g.translate(xA, yA);
                g.rotate(angle);
                
                if (estInactif) {
                    g.setGlobalAlpha(0.3); // Rendre les rails inactifs semi-transparents
                }

                double railH = 60.0;
                double scale = railH / railStraight.getHeight();
                double drawW = railStraight.getWidth() * scale;
                double step = drawW * 0.4;
                
                for (double d = 0; d < length; d += step) {
                    g.drawImage(railStraight, d, -railH / 2, drawW, railH);
                }
                
                // --- AJOUT : Coloration si le segment est réservé ---
                if (!s.estLibre()) {
                    g.setGlobalAlpha(0.4);
                    g.setFill(Color.RED);
                    // On dessine un rectangle de la longueur du segment
                    g.fillRect(0, -5, length, 10);
                }
                // ----------------------------------------------------

                g.restore();
                g.setGlobalAlpha(1.0);
            } else {
                if (!s.estLibre()) {
                    g.setStroke(Color.RED);
                    g.setLineWidth(4);
                } else {
                    g.setStroke(estInactif ? Color.GRAY : Color.BLACK);
                    g.setLineWidth(2);
                }
                if (estInactif) g.setLineDashes(10, 5);
                g.strokeLine(xA, yA, xB, yB);
                g.setLineDashes(null);
            }
        }

        // 2) Nœuds (Gares, Aiguillages, Signaux)
        for (Noeud n : reseau.getNoeuds()) {
            if (n instanceof Aiguillage) {
                Aiguillage aig = (Aiguillage) n;
                g.setFill(Color.ORANGE);
                double r = 10;
                g.fillOval(n.getX() - r, n.getY() - r, 2 * r, 2 * r);
                g.setStroke(Color.BLACK);
                g.setLineWidth(1);
                g.strokeOval(n.getX() - r, n.getY() - r, 2 * r, 2 * r);
                
                // Ligne indicatrice de direction (Vert fluo comme dans la vidéo)
                Segment active = aig.getSortieActive();
                if (active != null) {
                    Noeud target = active.getNoeudA().equals(aig) ? active.getNoeudB() : active.getNoeudA();
                    double dx = target.getX() - aig.getX();
                    double dy = target.getY() - aig.getY();
                    double dist = Math.sqrt(dx*dx + dy*dy);
                    g.setStroke(Color.LIME);
                    g.setLineWidth(3);
                    g.strokeLine(aig.getX(), aig.getY(), aig.getX() + (dx/dist)*50, aig.getY() + (dy/dist)*50);
                    g.setLineWidth(1);
                }
            } else if (n instanceof Signal) {
                Signal sig = (Signal) n;
                // Support du signal
                g.setStroke(Color.GRAY);
                g.setLineWidth(2);
                g.strokeLine(n.getX(), n.getY(), n.getX(), n.getY() + 20);
                
                // Boitier du signal
                g.setFill(Color.BLACK);
                g.fillRoundRect(n.getX() - 10, n.getY() - 10, 20, 20, 5, 5);
                
                // Feu
                g.setFill(sig.estVert() ? Color.LIME : Color.RED);
                g.fillOval(n.getX() - 7, n.getY() - 7, 14, 14);
                
                // Petit reflet pour faire "réel"
                g.setFill(Color.web("white", 0.3));
                g.fillOval(n.getX() - 4, n.getY() - 4, 4, 4);
            } else if (n instanceof Gare) {
                Gare gare = (Gare) n;
                double r = 6;
                g.setFill(Color.BLACK);
                g.fillOval(n.getX() - r, n.getY() - r, 2 * r, 2 * r);
                
                // Texte au-dessus de la gare (décalage Y de -15)
                g.setFill(Color.DARKBLUE);
                g.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 14));
                g.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
                g.fillText(gare.getNom(), n.getX(), n.getY() - 15);
                g.setTextAlign(javafx.scene.text.TextAlignment.LEFT); // Reset alignement
            } else {
                // Noeuds simples (petits points noirs)
                double r = 4;
                g.setFill(Color.BLACK);
                g.fillOval(n.getX() - r, n.getY() - r, 2 * r, 2 * r);
            }
        }

        // 3) Trains
        for (Train t : reseau.getTrains()) {
            Segment seg = t.getSegmentCourant();
            if (seg != null) {
                double u = t.getS() / seg.longueur();
                double x = seg.getNoeudA().getX() * (1 - u) + seg.getNoeudB().getX() * u;
                double y = seg.getNoeudA().getY() * (1 - u) + seg.getNoeudB().getY() * u;
                
                double dx = seg.getNoeudB().getX() - seg.getNoeudA().getX();
                double dy = seg.getNoeudB().getY() - seg.getNoeudA().getY();
                double angle = Math.toDegrees(Math.atan2(dy, dx));
                
                // Affichage esthétique du nom du train (Bulle de texte)
                String label = t.getId();
                double labelPadding = 4;
                double labelX = x + 15;
                double labelY = y - 25;
                
                // On peut utiliser une estimation de la largeur du texte (environ 7-8px par caractère)
                double textWidth = label.length() * 7; 
                
                g.setGlobalAlpha(0.7);
                g.setFill(Color.WHITE);
                g.fillRoundRect(labelX - labelPadding, labelY - 12, textWidth + (labelPadding * 2), 18, 10, 10);
                g.setStroke(Color.DARKRED);
                g.setLineWidth(1);
                g.strokeRoundRect(labelX - labelPadding, labelY - 12, textWidth + (labelPadding * 2), 18, 10, 10);
                g.setGlobalAlpha(1.0);
                
                g.setFill(Color.DARKRED);
                g.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 12));
                g.fillText(label, labelX, labelY + 2);

                g.save();
                g.translate(x, y);
                g.rotate(angle);
                
                if (trainImg != null) {
                    double scale = 0.5;
                    double w = trainImg.getWidth() * scale;
                    double h = trainImg.getHeight() * scale;
                    g.drawImage(trainImg, -w/2, -h/2, w, h);
                } else {
                    g.setFill(Color.BLUE);
                    g.fillRect(-15, -10, 30, 20);
                }
                g.restore();
            }
        }
    }
}
