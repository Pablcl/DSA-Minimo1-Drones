package edu.upc.dsa;
import edu.upc.dsa.exceptions.DronNotFoundException;
import edu.upc.dsa.exceptions.PilotoNotFoundException;
import edu.upc.dsa.exceptions.ReservaConflictException;
import edu.upc.dsa.models.Dron;
import edu.upc.dsa.models.Piloto;
import edu.upc.dsa.models.Reserva;

import java.util.List;

public interface DronManager {

    public void añadirDron(Dron dron);
    public void añadirPiloto(Piloto piloto);
    public List<Dron> listaDronesPorHoras(); //desc
    public List<Piloto> listaPilotosPorHoras(); //desc
    public void guardarDronAlmacen(String dronId) throws DronNotFoundException;
    public Dron repararDronAlmacen();
    public void añadirReserva(String dronId, String pilotoId, String fecha, double tiempoReserva, String posicionInicio, String posicionDestino) throws DronNotFoundException, PilotoNotFoundException, ReservaConflictException;
    public List<Reserva> listaReservasPiloto(String pilotoId);
    public List<Reserva> listaReservasDron(String dronId);
}
