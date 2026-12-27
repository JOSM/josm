// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Image;
import java.awt.image.MultiResolutionImage;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;
import org.openstreetmap.josm.tools.GuiSizesHelper;

/**
 * Unit tests of {@link MainFrame} class.
 */
@BasicPreferences
class MainFrameTest {
    private float pixelDensity;

    @BeforeEach
    void setUp() {
        pixelDensity = GuiSizesHelper.getPixelDensity();
    }

    @AfterEach
    void tearDown() {
        GuiSizesHelper.setPixelDensity(pixelDensity);
    }

    /**
     * Non-regression test for ticket <a href="https://josm.openstreetmap.de/ticket/19703">#19703</a>.
     * <p>
     * The logo must be available in the exact size of the title bar and task bar icons, independent of the GUI scale of JOSM.
     * @param density the GUI scale
     */
    @ParameterizedTest
    @ValueSource(floats = {1f, 1.75f, 3f})
    void testTicket19703(float density) {
        GuiSizesHelper.setPixelDensity(density);
        List<Image> icons = MainFrame.createWindowIcons();
        assertEquals(List.of(16, 16, 32, 32, 48, 48, 256), icons.stream().map(icon -> icon.getWidth(null)).collect(Collectors.toList()));
        for (double screenScale : new double[] {1, 1.25, 1.5, 1.75, 2, 2.25, 2.5, 3, 3.5, 4, 5}) {
            assertIconAvailable(icons, (int) (16 * screenScale));
            assertIconAvailable(icons, (int) (32 * screenScale));
        }
    }

    private static void assertIconAvailable(List<Image> icons, int size) {
        assertTrue(icons.stream()
                .map(icon -> icon instanceof MultiResolutionImage mrImage ? mrImage.getResolutionVariant(size, size) : icon)
                .anyMatch(icon -> icon.getWidth(null) == size && icon.getHeight(null) == size), () -> "no icon with " + size + " px");
    }
}
