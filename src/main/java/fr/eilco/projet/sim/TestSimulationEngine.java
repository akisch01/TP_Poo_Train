package fr.eilco.projet.sim;

import fr.eilco.projet.model.*;
import java.util.List;

public class TestSimulationEngine {
    public static void main(String [] args){
        Reseau reseau = new Reseau();
        
        Gare a = new Gare("A", "Gare A", 100, 300);
        Gare b = new Gare("B", "Gare B", 250, 180);
        Gare c = new Gare("C", "Gare C", 650, 420);
        
        reseau.ajouterNoeud(a);
        reseau.ajouterNoeud(b);
        reseau.ajouterNoeud(c);
        
        Segment s1 = new Segment("S1", a, b, 100.0);
        Segment s2 = new Segment("S2", b, c, 100.0);
        
        reseau.ajouterSegment(s1);
        reseau.ajouterSegment(s2);
        
        Itineraire itineraire = new Itineraire(reseau.getSegments());
        
        SimulationEngine simulationEngine = new SimulationEngine(reseau);
        
        Train train = new Train("t1", 90.0, itineraire, reseau);
        System.out.println("lancement d'un train");
        reseau.ajouterTrain(train);
        
        System.out.println(reseau);
        
        simulationEngine.step(1.0);
        System.out.println(reseau);
        
        simulationEngine.step(1.0);
        System.out.println(reseau);
        
        simulationEngine.step(1.0);
        System.out.println(reseau);
    }
}
