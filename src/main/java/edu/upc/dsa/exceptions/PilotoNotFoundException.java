package edu.upc.dsa.exceptions;

public class PilotoNotFoundException extends Exception {
    public PilotoNotFoundException() {
        super("El piloto no ha sido encontrado");
    }
}
