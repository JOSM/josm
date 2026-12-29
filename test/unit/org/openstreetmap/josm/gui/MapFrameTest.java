// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.JToggleButton;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.actions.mapmode.DeleteAction;
import org.openstreetmap.josm.data.osm.DataSet;
import org.openstreetmap.josm.gui.layer.OsmDataLayer;
import org.openstreetmap.josm.testutils.annotations.Main;
import org.openstreetmap.josm.testutils.annotations.Projection;
import org.openstreetmap.josm.tools.Shortcut;

/**
 * Unit tests of {@link MapFrame} class.
 */
@Main
@Projection
class MapFrameTest {
    /**
     * Non-regression test for <a href="https://josm.openstreetmap.de/ticket/23834">#23834</a>:
     * Tab must toggle the dialogs panel while a side toolbar button has the focus.
     */
    @Test
    void testTicket23834() {
        assertTrue(Shortcut.findShortcut(KeyEvent.VK_TAB, 0).isPresent());
        MainApplication.getLayerManager().addLayer(new OsmDataLayer(new DataSet(), "", null));
        MapFrame map = MainApplication.getMap();
        IconToggleButton pluginMapMode = new IconToggleButton(new DeleteAction());
        map.addMapMode(pluginMapMode);

        for (JToggleButton button : map.allMapModeButtons) {
            assertTabNotConsumed(button);
        }
        assertTabNotConsumed(map.propertiesDialog.getButton());
        assertTabNotConsumed(pluginMapMode);
    }

    private static void assertTabNotConsumed(JToggleButton button) {
        KeyEvent tab = new KeyEvent(button, KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_TAB, '\t');
        for (KeyListener listener : button.getKeyListeners()) {
            listener.keyPressed(tab);
        }
        assertFalse(tab.isConsumed(), () -> button.getToolTipText() + " consumed Tab");
    }
}
