package edu.upc.dsa.exceptions;

public class DronNotFoundException extends Exception {
    public DronNotFoundException() {
        super("El dron no ha sido encontrado");
    }
}
