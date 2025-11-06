package edu.upc.dsa;

import edu.upc.dsa.exceptions.DronNotFoundException;
import edu.upc.dsa.exceptions.PilotoNotFoundException;
import edu.upc.dsa.exceptions.ReservaConflictException;
import edu.upc.dsa.models.Dron;
import edu.upc.dsa.models.Piloto;
import org.apache.log4j.Logger;
import org.junit.*;
import org.junit.runners.MethodSorters;

import java.util.List;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class DronManagerTest {

    private static DronManager dm;
    final static Logger logger = Logger.getLogger(DronManagerTest.class);

    @Before
    public void setUp() {
        dm = DronManagerImpl.getInstance();
    }

    @After
    public void tearDown() {
        dm = null;
    }

    @Test
    public void AñadirDronYPiloto() {
        dm.añadirDron(new Dron("D001", "Dron", "DJI", "Mavic Mini", 25.0));
        dm.añadirPiloto(new Piloto("P001", "Juan", "Perez", 30.0));

        Assert.assertEquals(1, dm.listaDronesPorHoras().size());
        Assert.assertEquals(1, dm.listaPilotosPorHoras().size());

        logger.info("test1_AñadirDronYPiloto passed.");
    }

    @Test
    public void test2_ListarDronesYPilotosPorHoras() {
        logger.info("Running test2_ListarDronesYPilotosPorHoras...");

        // 1. Añadimos más drones y pilotos para probar la ordenación
        dm.añadirDron(new Dron("D002", "Volador", "Parrot", "Anafi", 10.0));
        dm.añadirDron(new Dron("D003", "NuevoDron", "Xiaomi", "Fimi X8", 50.0));
        dm.añadirPiloto(new Piloto("P002", "Maria", "Gomez", 15.0));

        // 2. Verificamos que la lista de drones está ordenada por horas de vuelo
        List<Dron> dronesOrdenados = dm.listaDronesPorHoras();
        Assert.assertEquals(3, dronesOrdenados.size());
        Assert.assertEquals("D003", dronesOrdenados.get(0).getId()); // 50.0 horas
        Assert.assertEquals("D001", dronesOrdenados.get(1).getId()); // 25.0 horas
        Assert.assertEquals("D002", dronesOrdenados.get(2).getId()); // 10.0 horas

        // 3. Verificamos que la lista de pilotos está ordenada por horas de vuelo
        List<Piloto> pilotosOrdenados = dm.listaPilotosPorHoras();
        Assert.assertEquals(2, pilotosOrdenados.size());
        Assert.assertEquals("P001", pilotosOrdenados.get(0).getId()); // 30.0 horas
        Assert.assertEquals("P002", pilotosOrdenados.get(1).getId()); // 15.0 horas

        logger.info("test2_ListarDronesYPilotosPorHoras passed.");
    }

    @Test
    public void test3_GuardarYRepararDron()  throws DronNotFoundException{
        logger.info("Running test3_GuardarYRepararDron...");

        // 1. Guardamos un dron en el almacén
        dm.guardarDronAlmacen("D001");
        Assert.assertEquals(2, dm.listaDronesPorHoras().size()); // Ahora hay 2 drones activos

        // 2. Reparamos el dron del almacén
        Dron dronReparado = dm.repararDronAlmacen();
        Assert.assertNotNull(dronReparado);
        Assert.assertEquals("D001", dronReparado.getId());
        Assert.assertEquals(3, dm.listaDronesPorHoras().size()); // Vuelve a haber 3 drones activos

        logger.info("test3_GuardarYRepararDron passed.");
    }

    @Test
    public void test4_AñadirReservaYListar() throws DronNotFoundException, PilotoNotFoundException, ReservaConflictException{
        logger.info("Running test4_AñadirReservaYListar...");

        // 1. Añadimos una reserva
        dm.añadirReserva("D002", "P002", "10-10-2024 10:00", 2.0, "41.0/2.0", "42.0/3.0");

        // 2. Verificamos que la reserva se ha asignado correctamente
        Assert.assertEquals(1, dm.listaReservasPiloto("P002").size());
        Assert.assertEquals(1, dm.listaReservasDron("D002").size());

        // 3. Intentamos añadir una reserva que se solapa (debe fallar)
        dm.añadirReserva("D003", "P002", "10-10-2024 11:00", 1.0, "41.0/2.0", "42.0/3.0");
        Assert.assertEquals(1, dm.listaReservasPiloto("P002").size()); // Sigue habiendo 1 reserva

        logger.info("test4_AñadirReservaYListar passed.");
    }
}
