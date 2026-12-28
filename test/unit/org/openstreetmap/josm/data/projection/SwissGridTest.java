// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.data.projection;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.data.coor.EastNorth;
import org.openstreetmap.josm.data.coor.LatLon;
import org.openstreetmap.josm.testutils.annotations.ProjectionNadGrids;

/**
 * Unit tests for the Swiss projection grid.
 */
@ProjectionNadGrids
class SwissGridTest {
    private static final String SWISS_EPSG_CODE = "EPSG:21781";
    private final boolean debug = false;

    /**
     * Setup test.
     */
    @BeforeAll
    public static void setUp() {
        ProjectionRegistry.setProjection(Projections.getProjectionByCode(SWISS_EPSG_CODE)); // Swiss grid
    }

    // CHECKSTYLE.OFF: LineLength
    // CHECKSTYLE.OFF: SingleSpaceSeparator

    /**
     * source: https://www.swisstopo.admin.ch/content/swisstopo-internet/en/topics/survey/reference-systems/projections/_jcr_content/contentPar/tabs/items/dokumente_publikatio/tabPar/downloadlist/downloadItems/463_1459341821844.download/refsyse.pdf
     */
    ProjData[] data = {
            new ProjData("Zimmerwald",     d(7, 27, 54.983506), d(46, 52, 37.540562), 947.149, 602030.680, 191775.030, 897.915),
            new ProjData("Chrischona",     d(7, 40, 6.983077), d(47, 34, 1.385301), 504.935,  617306.300, 268507.300, 456.064),
            new ProjData("Pfaender",       d(9, 47, 3.697723), d(47, 30, 55.172797), 1089.372, 776668.105, 265372.681, 1042.624),
            new ProjData("La Givrine",     d(6, 6, 7.326361), d(46, 27, 14.690021), 1258.274,  497313.292, 145625.438, 1207.434),
            new ProjData("Monte Generoso", d(9, 1, 16.389053), d(45, 55, 45.438020), 1685.027, 722758.810, 87649.670, 1636.600) };

    // CHECKSTYLE.ON: SingleSpaceSeparator
    // CHECKSTYLE.ON: LineLength

    private double d(double deg, double min, double sec) {
        return deg + min / 60. + sec / 3600.;
    }

    private static class ProjData {
        public String name;
        public LatLon ll;
        public EastNorth en;

        ProjData(String name, double lon, double lat, double h1, double x, double y, double h2) {
            this.name = name;
            ll = new LatLon(lat, lon);
            en = new EastNorth(x, y);
        }
    }

    private static final double EPSILON_ACCURATE = 0.05;

    private void projReferenceTest(final double epsilon) {
        Projection swiss = Projections.getProjectionByCode("EPSG:21781"); // Swiss grid
        assertAll(Arrays.stream(data).map(pd -> () -> {
            EastNorth en2 = swiss.latlon2eastNorth(pd.ll);
            assertEquals(pd.en.east(), en2.east(), epsilon, pd.name + " east");
            assertEquals(pd.en.north(), en2.north(), epsilon, pd.name + " north");
        }));
    }

    /**
     * Test projection accuracy.
     */
    @Test
    void testProjReferenceTestAccurate() {
        projReferenceTest(EPSILON_ACCURATE);
    }

    /**
     * Unit test A: lat/lon => east/north
     */
    @Test
    void testAlatlon2eastNorth() {
        LatLon ll = new LatLon(46.518, 6.567);
        EastNorth en = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en);
        }
        assertEquals(533112.13, en.east(), 0.1, "Lausanne");
        assertEquals(152227.35, en.north(), 0.1, "Lausanne");

        ll = new LatLon(47.78, 8.58);
        en = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en);
        }
        assertEquals(685542.97, en.east(), 0.1, "Schafouse");
        assertEquals(292783.21, en.north(), 0.1, "Schafouse");

        ll = new LatLon(46.58, 10.48);
        en = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en);
        }
        assertEquals(833066.95, en.east(), 0.1, "Grinson");
        assertEquals(163265.32, en.north(), 0.1, "Grinson");

        ll = new LatLon(46.0 + 57.0 / 60 + 3.89813884505 / 3600, 7.0 + 26.0 / 60 + 19.076595154147 / 3600);
        en = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en);
        }
        assertEquals(600000.0, en.east(), 0.1, "Berne");
        assertEquals(200000.0, en.north(), 0.1, "Berne");

        // http://geodesy.geo.admin.ch/reframe/lv03towgs84?easting=700000&northing=100000
        ll = new LatLon(46.04412093223244, 8.730497366167727);
        en = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en);
        }
        assertEquals(700000.0, en.east(), 0.1, "Ref");
        assertEquals(100000.0, en.north(), 0.1, "Ref");
    }

    /**
     * Unit test B: east/north => lat/lon
     */
    @Test
    void testBeastNorth2latlon() {
        EastNorth en = new EastNorth(533112.13, 152227.35);
        LatLon ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        if (debug) {
            System.out.println(ll);
        }
        assertEquals(46.518, ll.lat(), 0.00001, "Lausanne");
        assertEquals(6.567, ll.lon(), 0.00001, "Lausanne");

        en = new EastNorth(685542.97, 292783.21);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        if (debug) {
            System.out.println(ll);
        }
        assertEquals(47.78, ll.lat(), 0.00001, "Schafouse");
        assertEquals(8.58, ll.lon(), 0.00001, "Schafouse");

        en = new EastNorth(833066.95, 163265.32);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        if (debug) {
            System.out.println(ll);
        }
        assertEquals(46.58, ll.lat(), 0.00001, "Grinson");
        assertEquals(10.48, ll.lon(), 0.00001, "Grinson");

        en = new EastNorth(600000.0, 200000.0);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        if (debug) {
            System.out.println(ll);
        }
        assertEquals(46.0 + 57.0 / 60 + 3.89813884505 / 3600, ll.lat(), 0.00001, "Berne");
        assertEquals(7.0 + 26.0 / 60 + 19.076595154147 / 3600, ll.lon(), 0.00001, "Berne");

        // http://geodesy.geo.admin.ch/reframe/lv03towgs84?easting=700000&northing=100000
        en = new EastNorth(700000.0, 100000.0);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        if (debug) {
            System.out.println(ll);
        }
        assertEquals(46.04412093223244, ll.lat(), 0.00001, "Ref");
        assertEquals(8.730497366167727, ll.lon(), 0.00001, "Ref");
    }

    /**
     * Send and return should have less than 2mm of difference.
     */
    @Test
    void testCsendandreturn() {
        EastNorth en = new EastNorth(533111.69, 152227.85);
        LatLon ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        EastNorth en2 = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en.east() - en2.east());
        }
        if (debug) {
            System.out.println(en.north() - en2.north());
        }
        assertEquals(en.east(), en2.east(), 0.002, "Lausanne");
        assertEquals(en.north(), en2.north(), 0.002, "Lausanne");

        en = new EastNorth(685544.16, 292782.91);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        en2 = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en.east() - en2.east());
        }
        if (debug) {
            System.out.println(en.north() - en2.north());
        }
        assertEquals(en.east(), en2.east(), 0.002, "Schafouse");
        assertEquals(en.north(), en2.north(), 0.002, "Schafouse");

        en = new EastNorth(833068.04, 163265.39);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        en2 = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en.east() - en2.east());
        }
        if (debug) {
            System.out.println(en.north() - en2.north());
        }
        assertEquals(en.east(), en2.east(), 0.002, "Grinson");
        assertEquals(en.north(), en2.north(), 0.002, "Grinson");

        en = new EastNorth(600000.0, 200000.0);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        en2 = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en.east() - en2.east());
        }
        if (debug) {
            System.out.println(en.north() - en2.north());
        }
        assertEquals(en.east(), en2.east(), 0.002, "Berne");
        assertEquals(en.north(), en2.north(), 0.002, "Berne");

        en = new EastNorth(700000.0, 100000.0);
        ll = ProjectionRegistry.getProjection().eastNorth2latlon(en);
        en2 = ProjectionRegistry.getProjection().latlon2eastNorth(ll);
        if (debug) {
            System.out.println(en.east() - en2.east());
        }
        if (debug) {
            System.out.println(en.north() - en2.north());
        }
        assertEquals(en.east(), en2.east(), 0.002, "Ref");
        assertEquals(en.north(), en2.north(), 0.002, "Ref");
    }
}
