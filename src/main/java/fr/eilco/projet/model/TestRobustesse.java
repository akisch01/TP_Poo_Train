package fr.eilco.projet.model;

import java.util.List;

public class TestRobustesse {
    public static void main(String[] args) {
        System.out.println("=== TEST 1 : Déplacement simple ===");
        test1();
        
        System.out.println("\n=== TEST 2 : Passage au segment suivant ===");
        test2();
        
        System.out.println("\n=== TEST 3 : dt grand (cas critique) ===");
        test3();
        
        System.out.println("\n=== TEST 4 : Plusieurs dt ===");
        test4();
    }

    public static void test1() {
        Gare a = new Gare("A", "Gare A", 0, 0);
        Gare b = new Gare("B", "Gare B", 100, 0);
        Segment s1 = new Segment("S1", a, b, 100);
        Itineraire itin = new Itineraire(List.of(s1));
        Train t = new Train("t1", 50, itin, null);
        
        System.out.println("Avant : " + t);
        t.avancer(1.0);
        System.out.println("Après avancer(1.0) : " + t);
        // Attendu : s=50, segment=S1
    }

    public static void test2() {
        Gare a = new Gare("A", "Gare A", 0, 0);
        Gare b = new Gare("B", "Gare B", 100, 0);
        Gare c = new Gare("C", "Gare C", 200, 0);
        Segment s1 = new Segment("S1", a, b, 100);
        Segment s2 = new Segment("S2", b, c, 100);
        Itineraire itin = new Itineraire(List.of(s1, s2));
        Train t = new Train("t1", 100, itin, null);
        
        System.out.println("Avant : " + t);
        t.avancer(1.5);
        System.out.println("Après avancer(1.5) : " + t);
        // Attendu : s=50, segment=S2, index=1
    }

    public static void test3() {
        Gare a = new Gare("A", "Gare A", 0, 0);
        Gare b = new Gare("B", "Gare B", 100, 0);
        Segment s1 = new Segment("S1", a, b, 100);
        Itineraire itin = new Itineraire(List.of(s1));
        Train t = new Train("t1", 50, itin, null);
        
        System.out.println("Avant : " + t);
        t.avancer(10.0); // 50 * 10 = 500 units, for a 100 unit path
        System.out.println("Après avancer(10.0) : " + t);
        System.out.println("Est terminé ? " + t.estTermine());
        // Attendu : segment=null, estTermine=true
    }

    public static void test4() {
        Gare a = new Gare("A", "Gare A", 0, 0);
        Gare b = new Gare("B", "Gare B", 100, 0);
        Segment s1 = new Segment("S1", a, b, 100);
        Itineraire itin = new Itineraire(List.of(s1));
        Train t = new Train("t1", 5, itin, null);
        
        System.out.println("Position initiale : " + t.getS());
        for(int i=1; i<=3; i++) {
            t.avancer(1.0);
            System.out.println("Après tick " + i + " : s=" + t.getS());
        }
    }
}
