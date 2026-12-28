// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.gui.widgets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.data.Bounds;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;

/**
 * Test class for {@link BoundingBoxSelectionPanel}
 */
@BasicPreferences
class BoundingBoxSelectionPanelTest {
    /**
     * Unit test of {@link BoundingBoxSelectionPanel#getBoundingBox}
     */
    @Test
    void testGetBoundingBox() {
        final BoundingBoxSelectionPanel panel = new BoundingBoxSelectionPanel();
        assertNull(panel.getBoundingBox());
        final Bounds bounds = new Bounds(47.1, 19.2, 47.3, 19.4);
        panel.setBoundingBox(bounds);
        assertEquals(bounds, panel.getBoundingBox());
    }
}
