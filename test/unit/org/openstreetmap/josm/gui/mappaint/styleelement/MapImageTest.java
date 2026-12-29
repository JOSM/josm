// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.gui.mappaint.styleelement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.gui.mappaint.mapcss.MapCSSStyleSource;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;

/**
 * Unit tests of {@link MapImage} class.
 */
@BasicPreferences
class MapImageTest {
    /**
     * The disabled version of an image has the same size, but is gray.
     */
    @Test
    void testDisabledImage() {
        MapImage image = new MapImage("presets/food/cafe.svg", new MapCSSStyleSource(""));
        BufferedImage disabled = assertInstanceOf(BufferedImage.class, image.getImage(true));
        assertEquals(image.getWidth(), disabled.getWidth());
        assertEquals(image.getHeight(), disabled.getHeight());

        int[] visible = IntStream.of(disabled.getRGB(0, 0, disabled.getWidth(), disabled.getHeight(), null, 0, disabled.getWidth()))
                .filter(argb -> argb >>> 24 == 0xff).toArray();
        assertTrue(visible.length > 0);
        assertTrue(IntStream.of(visible).allMatch(argb -> (argb >> 16 & 0xff) == (argb & 0xff) && (argb >> 8 & 0xff) == (argb & 0xff)));
        assertSame(disabled, image.getImage(true));
    }
}
