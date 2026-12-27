// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.tools;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.awt.Dimension;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openstreetmap.josm.testutils.annotations.BasicPreferences;

/**
 * Unit tests of {@link ImageOverlay} class.
 */
@BasicPreferences
class ImageOverlayTest {
    private static final int SIZE = 48;
    private static final int HALF = SIZE / 2;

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
     * The base image has its final size already, so an overlay with relative size must not be scaled once more.
     * @param density the GUI scale
     * @param highResolution whether the high resolution variant of the icon is created
     */
    @ParameterizedTest
    @CsvSource({"1, false", "1, true", "1.75, false", "1.75, true", "3, false", "3, true"})
    void testTicket19703(float density, boolean highResolution) {
        GuiSizesHelper.setPixelDensity(density);
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        new ImageOverlay(new ImageProvider("warning-small"), 0.5, 0.0, 1.0, 0.5).process(image, highResolution);
        new ImageOverlay(new ImageProvider("warning-small"), 0.5, 0.5, 1.0, 1.0).process(image, highResolution);

        assertArrayEquals(new int[HALF * SIZE], image.getRGB(0, 0, HALF, SIZE, null, 0, HALF), "left half must stay empty");
        BufferedImage warning = (BufferedImage) new ImageProvider("warning-small").getResource()
                .getImageIconAlreadyScaled(new Dimension(HALF, HALF), false, false, null).getImage();
        int[] expected = warning.getRGB(0, 0, HALF, HALF, null, 0, HALF);
        assertArrayEquals(expected, image.getRGB(HALF, 0, HALF, HALF, null, 0, HALF), "upper triangle");
        assertArrayEquals(expected, image.getRGB(HALF, HALF, HALF, HALF, null, 0, HALF), "lower triangle");
    }
}
