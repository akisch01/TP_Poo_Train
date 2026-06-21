package fr.eilco.projet.model;

/**
 * Exception levée lorsqu'une opération sur le réseau ferroviaire échoue
 * (ex: collision évitée, réservation impossible).
 */
public class SimulationException extends Exception {
    public SimulationException(String message) {
        super(message);
    }
}
