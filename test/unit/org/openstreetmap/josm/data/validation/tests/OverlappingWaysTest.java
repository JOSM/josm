// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.data.validation.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openstreetmap.josm.TestUtils;
import org.openstreetmap.josm.data.coor.LatLon;
import org.openstreetmap.josm.data.osm.DataSet;
import org.openstreetmap.josm.data.osm.Node;
import org.openstreetmap.josm.data.osm.Way;
import org.openstreetmap.josm.gui.progress.NullProgressMonitor;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;

/**
 * Unit test of {@link OverlappingWays}.
 */
@BasicPreferences
class OverlappingWaysTest {
    /**
     * Each kind of way sharing a segment with another linear way has its own error code.
     * @param tags tags of the first way
     * @param code expected error code
     */
    @ParameterizedTest
    @CsvSource({
        "highway=residential, " + OverlappingWays.OVERLAPPING_HIGHWAY_LINEAR_WAY,
        "railway=rail, " + OverlappingWays.OVERLAPPING_RAILWAY_LINEAR_WAY,
        "waterway=river, " + OverlappingWays.OVERLAPPING_WATERWAY_LINEAR_WAY
    })
    void testSharedSegmentWithLinearWay(String tags, int code) {
        Node n1 = new Node(new LatLon(0, 0));
        Node n2 = new Node(new LatLon(0, 0.001));
        Way way = TestUtils.newWay(tags, n1, n2);
        Way powerLine = TestUtils.newWay("power=line", n1, n2);
        DataSet ds = new DataSet();
        ds.addPrimitiveRecursive(way);
        ds.addPrimitive(powerLine);

        OverlappingWays test = new OverlappingWays();
        test.startTest(NullProgressMonitor.INSTANCE);
        test.visit(ds.allPrimitives());
        test.endTest();

        assertEquals(1, test.getErrors().size());
        assertEquals(code, test.getErrors().get(0).getCode());
    }
}
