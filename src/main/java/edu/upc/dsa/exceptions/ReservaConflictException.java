package edu.upc.dsa.exceptions;

public class ReservaConflictException extends Exception {
    public ReservaConflictException() {
        super("Conflicto de horario: El dron o el piloto ya tienen una reserva en el intervalo de tiempo especificado");
    }
}
