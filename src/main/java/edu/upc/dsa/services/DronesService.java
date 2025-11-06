package edu.upc.dsa.services;

import edu.upc.dsa.DronManager;
import edu.upc.dsa.DronManagerImpl;
import edu.upc.dsa.exceptions.DronNotFoundException;
import edu.upc.dsa.exceptions.PilotoNotFoundException;
import edu.upc.dsa.exceptions.ReservaConflictException;
import edu.upc.dsa.models.Dron;
import edu.upc.dsa.models.Piloto;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.*;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Api(value = "/drones", description = "Endpoint to Drones Service")
@Path("/")
public class DronesService {

    private DronManager dm;

    public DronesService() {
        this.dm = DronManagerImpl.getInstance();
        // Si el manager está vacío, añadimos datos de prueba para facilitar el testeo
        if (this.dm.listaDronesPorHoras().isEmpty() && this.dm.listaPilotosPorHoras().isEmpty()) {
            this.dm.añadirDron(new Dron("D001", "Droncito", "DJI", "Mavic Mini", 25.0));
            this.dm.añadirDron(new Dron("D002", "Volador", "Parrot", "Anafi", 10.0));
            this.dm.añadirPiloto(new Piloto("P001", "Juan", "Perez", 30.0));
        }
    }

    public static class ReservaParams {
        public String dronId;
        public String pilotoId;
        public String fecha;
        public double tiempoReserva;
        public String posicionInicio;
        public String posicionDestino;
    }

    @POST
    @Path("/drones")
    @ApiOperation(value = "Añadir un nuevo dron", notes = "Añade un nuevo dron al sistema")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Dron añadido correctamente", response = Dron.class),
            @ApiResponse(code = 400, message = "Petición inválida")
    })
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response añadirDron(Dron dron) {
        if (dron.getId() == null || dron.getNombre() == null) {
            return Response.status(400).entity("Faltan datos del dron (id, nombre)").build();
        }
        this.dm.añadirDron(dron);
        return Response.status(201).entity(dron).build();
    }

    @GET
    @Path("/drones")
    @ApiOperation(value = "Obtener lista de drones", notes = "Devuelve la lista de drones ordenados por horas de vuelo descendentes")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Lista de drones obtenida", response = Dron.class, responseContainer = "List"),
    })
    @Produces(MediaType.APPLICATION_JSON)
    public Response listaDronesPorHoras() {
        List<Dron> drones = this.dm.listaDronesPorHoras();
        GenericEntity<List<Dron>> entity = new GenericEntity<List<Dron>>(drones) {};
        return Response.status(200).entity(entity).build();
    }

    @POST
    @Path("/drones/{id}/maintenance")
    @ApiOperation(value = "Guardar un dron en el almacén", notes = "Mueve un dron al almacén de mantenimiento")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Dron guardado en almacén"),
            @ApiResponse(code = 404, message = "Dron no encontrado")
    })
    public Response guardarDronAlmacen(@PathParam("id") String id) {
        try {
            this.dm.guardarDronAlmacen(id);
            return Response.status(200).build();
        } catch (DronNotFoundException e) {
            return Response.status(404).entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/reservas")
    @ApiOperation(value = "Añadir una nueva reserva", notes = "Crea una nueva reserva de vuelo para un dron y un piloto")
    @ApiResponses(value = {
            @ApiResponse(code = 201, message = "Reserva creada correctamente"),
            @ApiResponse(code = 400, message = "Faltan datos en la petición"),
            @ApiResponse(code = 404, message = "Dron o Piloto no encontrado"),
            @ApiResponse(code = 409, message = "Conflicto de horario")
    })
    @Consumes(MediaType.APPLICATION_JSON)
    public Response añadirReserva(ReservaParams params) {
        if (params.dronId == null || params.pilotoId == null || params.fecha == null) {
            return Response.status(400).entity("Faltan datos de la reserva (dronId, pilotoId, fecha)").build();
        }
        try {
            this.dm.añadirReserva(params.dronId, params.pilotoId, params.fecha, params.tiempoReserva, params.posicionInicio, params.posicionDestino);
            return Response.status(201).build();
        } catch (DronNotFoundException e) {
            return Response.status(404).entity(e.getMessage()).build();
        } catch (PilotoNotFoundException e) {
            return Response.status(404).entity(e.getMessage()).build();
        } catch (ReservaConflictException e) {
            return Response.status(409).entity(e.getMessage()).build();
        }
    }
}
