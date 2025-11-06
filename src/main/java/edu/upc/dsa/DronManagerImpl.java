package edu.upc.dsa;

import edu.upc.dsa.exceptions.DronNotFoundException;
import edu.upc.dsa.exceptions.PilotoNotFoundException;
import edu.upc.dsa.exceptions.ReservaConflictException;
import edu.upc.dsa.models.Dron;
import edu.upc.dsa.models.Piloto;
import edu.upc.dsa.models.Reserva;
import org.apache.log4j.Logger;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class DronManagerImpl implements DronManager {

    private static DronManagerImpl instance;
    final static Logger logger = Logger.getLogger(DronManagerImpl.class);

    private List<Dron> drones;
    private List<Piloto> pilotos;
    private Queue<Dron> almacen;
    private List<Reserva> reservas;

    private DronManagerImpl() {
        this.drones = new ArrayList<>();
        this.pilotos = new ArrayList<>();
        this.almacen = new LinkedList<>();
        this.reservas = new ArrayList<>();
    }

    public static DronManagerImpl getInstance() {
        if (instance == null) {
            instance = new DronManagerImpl();
        }
        return instance;
    }

    @Override
    public void añadirDron(Dron dron) {
        logger.info("Inicio añadirDron: " + dron);
        this.drones.add(dron);
        logger.info("Fin añadirDron");
    }

    @Override
    public void añadirPiloto(Piloto piloto) {
        logger.info("Inicio añadirPiloto: " + piloto);
        this.pilotos.add(piloto);
        logger.info("Fin añadirPiloto");
    }

    @Override
    public List<Dron> listaDronesPorHoras() {
        logger.info("Inicio listaDronesPorHoras");
        List<Dron> copia = new ArrayList<>(this.drones);
        Collections.sort(copia, (d1, d2) -> Double.compare(d2.getHorasVuelo(), d1.getHorasVuelo()));
        logger.info("Fin listaDronesPorHoras: " + copia);
        return copia;
    }

    @Override
    public List<Piloto> listaPilotosPorHoras() {
        logger.info("Inicio listaPilotosPorHoras");
        List<Piloto> copia = new ArrayList<>(this.pilotos);
        Collections.sort(copia, (p1, p2) -> Double.compare(p2.getHorasVuelo(), p1.getHorasVuelo()));
        logger.info("Fin listaPilotosPorHoras: " + copia);
        return copia;
    }

    @Override
    public void guardarDronAlmacen(String dronId) throws DronNotFoundException {
        logger.info("Inicio guardarDronAlmacen: " + dronId);
        Dron dron = null;
        for(Dron d: this.drones){
            if(d.getId().equals(dronId)){
                dron = d;
                break;
            }
        }
        if (dron == null) {
            logger.error("El dron no existe o no está disponible");
            throw new DronNotFoundException();
        }
        this.almacen.add(dron);
        this.drones.remove(dron);
        logger.info("Fin guardarDronAlmacen. Drones en almacen: " + this.almacen.size());
    }

    @Override
    public Dron repararDronAlmacen() {
        logger.info("Inicio repararDronAlmacen");
        if (this.almacen.isEmpty()) {
            logger.warn("El almacen está vacío");
            return null;
        }
        Dron dronReparado = this.almacen.poll();
        this.drones.add(dronReparado);
        logger.info("Fin repararDronAlmacen. Dron reparado: " + dronReparado);
        return dronReparado;
    }

    @Override
    public void añadirReserva(String dronId, String pilotoId, String fecha, double tiempoReserva, String posicionInicio, String posicionDestino) throws DronNotFoundException, PilotoNotFoundException, ReservaConflictException {
        logger.info("Inicio añadirReserva: dronId=" + dronId + ", pilotoId=" + pilotoId);
        Dron dron = null;
        for(Dron d: this.drones){
            if(d.getId().equals(dronId)){
                dron = d;
                break;
            }
        }
        if (dron == null) {
            logger.error("El dron no existe o está en mantenimiento");
            throw new DronNotFoundException();
        }

        Piloto piloto = null;
        for(Piloto p: this.pilotos){
            if(p.getId().equals(pilotoId)){
                piloto = p;
                break;
            }
        }
        if (piloto == null) {
            logger.error("El piloto no existe");
            throw new PilotoNotFoundException();
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        try {
            Date inicioNueva = sdf.parse(fecha);
            Date finNueva = new Date(inicioNueva.getTime() + (long)tiempoReserva * 3600 * 1000L);

            for (Reserva r : this.reservas) {
                if (r.getDron().getId().equals(dronId) || r.getPiloto().getId().equals(pilotoId)) {
                    Date inicioExistente = sdf.parse(r.getFecha());
                    Date finExistente = new Date(inicioExistente.getTime() + (long)r.getTiempoReserva() * 3600 * 1000L);

                    if (inicioNueva.before(finExistente) && finNueva.after(inicioExistente)) {
                        logger.error("Conflicto de horario");
                        throw new ReservaConflictException();
                    }
                }
            }
        } catch (ParseException e) {
            logger.fatal("Error al parsear la fecha", e);
            // En un caso real, podríamos lanzar una excepción de formato de fecha inválido
            return;
        }

        String reservaId = UUID.randomUUID().toString();
        Reserva nuevaReserva = new Reserva(reservaId, dron, piloto, fecha, tiempoReserva, posicionInicio, posicionDestino);
        this.reservas.add(nuevaReserva);

        dron.setHorasVuelo(dron.getHorasVuelo() + tiempoReserva);
        piloto.setHorasVuelo(piloto.getHorasVuelo() + tiempoReserva);

        logger.info("Fin añadirReserva: " + nuevaReserva);
    }

    @Override
    public List<Reserva> listaReservasPiloto(String pilotoId) {
        logger.info("Inicio listaReservasPiloto: " + pilotoId);
        List<Reserva> reservasPiloto = new ArrayList<>();
        for(Reserva r: this.reservas){
            if(r.getPiloto().getId().equals(pilotoId)){
                reservasPiloto.add(r);
            }
        }
        logger.info("Fin listaReservasPiloto: " + reservasPiloto);
        return reservasPiloto;
    }

    @Override
    public List<Reserva> listaReservasDron(String dronId) {
        logger.info("Inicio listaReservasDron: " + dronId);
        List<Reserva> reservasDron = new ArrayList<>();
        for(Reserva r: this.reservas){
            if(r.getDron().getId().equals(dronId)){
                reservasDron.add(r);
            }
        }
        logger.info("Fin listaReservasDron: " + reservasDron);
        return reservasDron;
    }
}
