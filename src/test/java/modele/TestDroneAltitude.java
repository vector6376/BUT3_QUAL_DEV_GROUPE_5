package modele;

import org.junit.Before;
import org.junit.Test;

import static enumerations.EDirection.NORTH;
import static org.junit.Assert.*;

/** Tests de la montée/descente (T18) et du vol stationnaire (T6) du drone. */
public class TestDroneAltitude {

    private Perimetre perimetre;

    @Before
    public void setUp() {
        perimetre = new Perimetre(0, 10, 0, 10, 0, 5);
    }

    @Test
    public void monterEnVolAugmenteLAltitude() {
        Drone drone = new Drone(new Position3D(2, 2, 0), perimetre, NORTH);
        drone.decoller();
        drone.monter(3);
        assertEquals(new Position3D(2, 2, 4), drone.getPosition());
    }

    @Test
    public void descendreEnVolDiminueLAltitude() {
        Drone drone = new Drone(new Position3D(2, 2, 4), perimetre, NORTH);
        drone.descendre(2);
        assertEquals(new Position3D(2, 2, 2), drone.getPosition());
    }

    @Test
    public void monterAuSolNeFaitRien() {
        Drone drone = new Drone(new Position3D(2, 2, 0), perimetre, NORTH);
        drone.monter(1);
        assertEquals(new Position3D(2, 2, 0), drone.getPosition());
        assertFalse(drone.isEnVol());
    }

    @Test
    public void monterAuDelaDuPerimetreNeChangeRien() {
        Drone drone = new Drone(new Position3D(2, 2, 5), perimetre, NORTH);
        drone.monter(1);
        assertEquals(new Position3D(2, 2, 5), drone.getPosition());
    }

    @Test
    public void descendreAuDelaDuPerimetreNeChangeRien() {
        Drone drone = new Drone(new Position3D(2, 2, 1), perimetre, NORTH);
        drone.descendre(5);
        assertEquals(new Position3D(2, 2, 1), drone.getPosition());
    }

    @Test
    public void volStationnaireEnVolNeChangeRien() {
        Drone drone = new Drone(new Position3D(2, 2, 3), perimetre, NORTH);
        drone.volStationnaire();
        assertEquals(new Position3D(2, 2, 3), drone.getPosition());
        assertTrue(drone.isEnVol());
        assertEquals(NORTH, drone.getSens());
    }

    @Test
    public void volStationnaireAuSolNeChangeRien() {
        Drone drone = new Drone(new Position3D(2, 2, 0), perimetre, NORTH);
        drone.volStationnaire();
        assertEquals(new Position3D(2, 2, 0), drone.getPosition());
        assertFalse(drone.isEnVol());
    }
}
