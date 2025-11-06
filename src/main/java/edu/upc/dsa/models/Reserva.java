package edu.upc.dsa.models;

public class Reserva {

    private String id;
    private Dron dron;
    private Piloto piloto;
    private String fecha; //formato "dd-MM-yyyy HH:mm"
    private double tiempoReserva; //en horas
    private String posicionInicio;
    private String posicionDestino;

    public Reserva(String id, Dron dron, Piloto piloto, String fecha, double tiempoReserva, String posicionInicio, String posicionDestino) {
        this.id = id;
        this.dron = dron;
        this.piloto = piloto;
        this.fecha = fecha;
        this.tiempoReserva = tiempoReserva;
        this.posicionInicio = posicionInicio;
        this.posicionDestino = posicionDestino;
    }
    public Reserva(){}

    public String getPilotoId(){
        return piloto.getId();
    }
    public void setPilotoId(String pilotoId){
        this.piloto.setId(pilotoId);
    }
    public String getDronId(){
        return dron.getId();
    }
    public void setDronId(String dronId){
        this.dron.setId(dronId);
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Dron getDron() {
        return dron;
    }

    public void setDron(Dron dron) {
        this.dron = dron;
    }

    public Piloto getPiloto() {
        return piloto;
    }

    public void setPiloto(Piloto piloto) {
        this.piloto = piloto;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public double getTiempoReserva() {
        return tiempoReserva;
    }

    public void setTiempoReserva(double tiempoReserva) {
        this.tiempoReserva = tiempoReserva;
    }

    public String getPosicionInicio() {
        return posicionInicio;
    }

    public void setPosicionInicio(String posicionInicio) {
        this.posicionInicio = posicionInicio;
    }

    public String getPosicionDestino() {
        return posicionDestino;
    }

    public void setPosicionDestino(String posicionDestino) {
        this.posicionDestino = posicionDestino;
    }
}
