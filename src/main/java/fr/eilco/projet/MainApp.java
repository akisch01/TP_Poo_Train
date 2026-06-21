package fr.eilco.projet;

import fr.eilco.projet.model.*;
import fr.eilco.projet.sim.SimulationEngine;
import fr.eilco.projet.ui.ReseauView;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import java.util.List;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        Reseau reseau = new Reseau();
        
        // Création d'un réseau plus complexe comme dans la vidéo
        Gare gA = new Gare("Gare A", "Gare A", 100, 400);
        Gare gB = new Gare("Gare B", "Gare B", 400, 400);
        Aiguillage aig = new Aiguillage("Aig1", 600, 400);
        Gare gC = new Gare("Gare C", "Gare C", 900, 200);
        Gare gD = new Gare("Gare D", "Gare D", 900, 600);
        Gare gE = new Gare("Gare E", "Gare E", 900, 400);
        
        reseau.ajouterNoeud(gA);
        reseau.ajouterNoeud(gB);
        reseau.ajouterNoeud(aig);
        reseau.ajouterNoeud(gC);
        reseau.ajouterNoeud(gD);
        reseau.ajouterNoeud(gE);

        Segment s1 = new Segment("S1", gA, gB, 100.0);
        Segment s2 = new Segment("S2", gB, aig, 100.0);
        Segment s3 = new Segment("S3", aig, gC, 100.0);
        Segment s4 = new Segment("S4", aig, gD, 100.0);
        Segment s5 = new Segment("S5", aig, gE, 100.0);
        
        reseau.ajouterSegment(s1);
        reseau.ajouterSegment(s2);
        reseau.ajouterSegment(s3);
        reseau.ajouterSegment(s4);
        reseau.ajouterSegment(s5);
        
        aig.definirSorties(s3, s4, s5);
        
        // Signaux protégeant les entrées des segments de sortie de l'aiguillage
        reseau.ajouterNoeud(new Signal("Sig-VersC", s3));
        reseau.ajouterNoeud(new Signal("Sig-VersD", s4));
        reseau.ajouterNoeud(new Signal("Sig-VersE", s5));

        // ITINÉRAIRES
        Itineraire itinVersC = new Itineraire(List.of(s1, s2, s3));
        Itineraire itinVersD = new Itineraire(List.of(s1, s2, s4));
        Itineraire itinVersE = new Itineraire(List.of(s1, s2, s5));

        // TRAINS
        // Train 1 : Part tout de suite vers C
        Train t1 = new Train("TGV-1", 80.0, itinVersC, reseau);
        reseau.ajouterTrain(t1);

        // Train 2 : Partira sur le même segment S1 dès que T1 l'aura libéré (vers D)
        Train t2 = new Train("TER-2", 50.0, itinVersD, reseau);
        reseau.ajouterTrain(t2); 

        // Train 3 : Partira après T2 (vers E)
        Train t3 = new Train("TER-3", 65.0, itinVersE, reseau);
        reseau.ajouterTrain(t3);

        SimulationEngine engine = new SimulationEngine(reseau);
        ReseauView view = new ReseauView(reseau);

        // PANNEAU DE CONTRÔLE
        javafx.scene.control.Button btnPause = new javafx.scene.control.Button("Démarrer");
        final boolean[] isPaused = {true}; // Commencer en pause
        btnPause.setOnAction(e -> {
            isPaused[0] = !isPaused[0];
            btnPause.setText(isPaused[0] ? "Démarrer" : "Pause");
        });

        javafx.scene.layout.HBox controls = new javafx.scene.layout.HBox(10);
        controls.setPadding(new javafx.geometry.Insets(10));
        controls.getChildren().add(btnPause);

        BorderPane root = new BorderPane();
        root.setTop(controls);
        root.setCenter(view);

        Scene scene = new Scene(root, 1000, 800);
        stage.setTitle("Simulateur Ferroviaire");
        stage.setScene(scene);
        stage.show();

        // Afficher le réseau une première fois avant de démarrer
        view.redraw();

        AnimationTimer timer = new AnimationTimer() {
            private long lastUpdate = 0;
            @Override
            public void handle(long now) {
                if (lastUpdate > 0) {
                    if (!isPaused[0]) {
                        double dt = (now - lastUpdate) / 1_000_000_000.0;
                        
                        // Logique de boucle infinie
                        for (Train t : reseau.getTrains()) {
                            if (t.estTermine()) {
                                if (t.getItineraire().getSegments().get(0).estLibre()) {
                                    t.recommencer();
                                }
                            }
                        }
                        
                        engine.step(dt);
                        view.redraw();
                    }
                }
                lastUpdate = now;
            }
        };
        timer.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
