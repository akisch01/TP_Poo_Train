package fr.eilco.projet.model;

import java.util.List;

public class TestSeance3 {
    public static void main(String[] args) {
        System.out.println("=== TEST RÉSERVATION ===");
        testReservation();
        
        System.out.println("\n=== TEST AIGUILLAGE ===");
        testAiguillage();
        
        System.out.println("\n=== TEST SÉCURITÉ TRAIN (Attente) ===");
        testSecuriteTrain();
    }

    public static void testReservation() {
        Gare a = new Gare("A", "Gare A", 0, 0);
        Gare b = new Gare("B", "Gare B", 100, 0);
        Segment s1 = new Segment("S1", a, b, 100);
        
        System.out.println("S1 libre ? " + s1.estLibre());
        System.out.println("Réservation t1 : " + s1.reserver("t1"));
        System.out.println("Réservation t2 : " + s1.reserver("t2"));
        System.out.println("Réservé par : " + s1.reservePar());
        s1.liberer("t1");
        System.out.println("Après libération t1, libre ? " + s1.estLibre());
    }

    public static void testAiguillage() {
        Aiguillage aig = new Aiguillage("Aig1", 100, 100);
        Gare c = new Gare("C", "Gare C", 200, 50);
        Gare d = new Gare("D", "Gare D", 200, 150);
        
        Segment s2 = new Segment("S2", aig, c, 100);
        Segment s3 = new Segment("S3", aig, d, 100);
        
        aig.definirSorties(s2, s3);
        System.out.println("Sortie active par défaut : " + aig.getSortieActive().getId());
        aig.basculer();
        System.out.println("Sortie active après bascule : " + aig.getSortieActive().getId());
    }

    public static void testSecuriteTrain() {
        Gare a = new Gare("A", "Gare A", 0, 0);
        Gare b = new Gare("B", "Gare B", 100, 0);
        Gare c = new Gare("C", "Gare C", 200, 0);
        
        Segment s1 = new Segment("S1", a, b, 100);
        Segment s2 = new Segment("S2", b, c, 100);
        
        Itineraire itin = new Itineraire(List.of(s1, s2));
        Train t1 = new Train("t1", 50, itin, null);
        
        // On simule un autre train qui occupe S2
        s2.reserver("t_blocked");
        
        System.out.println("Train t1 part sur S1...");
        t1.avancer(1.0); // s=50
        System.out.println(t1);
        
        System.out.println("Train t1 essaye de passer sur S2 (occupé)...");
        t1.avancer(2.0); // Devrait s'arrêter à s=100 sur S1
        System.out.println(t1);
        
        System.out.println("On libère S2...");
        s2.liberer("t_blocked");
        t1.avancer(1.0); // Devrait maintenant passer sur S2
        System.out.println(t1);
    }
}
