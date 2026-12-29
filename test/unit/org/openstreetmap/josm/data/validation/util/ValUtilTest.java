// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.data.validation.util;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.data.coor.LatLon;

import net.trajano.commons.testing.UtilityClassTestUtil;

/**
 * Unit tests for class {@link ValUtil}.
 */
class ValUtilTest {
    /**
     * Tests that {@code ValUtil} satisfies utility class criteria.
     * @throws ReflectiveOperationException if an error occurs
     */
    @Test
    void testUtilityClass() throws ReflectiveOperationException {
        UtilityClassTestUtil.assertUtilityClassWellDefined(ValUtil.class);
    }

    /**
     * Unit test of {@link ValUtil#getSegmentCells} with missing coordinates.
     */
    @Test
    void testGetSegmentCellsNull() {
        assertThrows(IllegalArgumentException.class, () -> ValUtil.getSegmentCells(null, LatLon.ZERO, 1));
        assertThrows(IllegalArgumentException.class, () -> ValUtil.getSegmentCells(LatLon.ZERO, null, 1));
    }
}
