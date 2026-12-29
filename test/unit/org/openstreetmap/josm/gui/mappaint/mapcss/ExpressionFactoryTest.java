// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.gui.mappaint.mapcss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.trajano.commons.testing.UtilityClassTestUtil;

/**
 * Unit tests of {@link ExpressionFactory}.
 */
class ExpressionFactoryTest {
    /**
     * Tests that {@code Functions} satisfies utility class criteria.
     * @throws ReflectiveOperationException if an error occurs
     */
    @Test
    void testUtilityClass() throws ReflectiveOperationException {
        UtilityClassTestUtil.assertUtilityClassWellDefined(Functions.class);
    }

    /**
     * Tests the {@code abs} function.
     */
    @Test
    void testAbs() {
        assertEquals(2.5, ExpressionFactory.FACTORY_MAP.get("abs").createExpression(List.of(new LiteralExpression(-2.5))).evaluate(null));
        assertEquals(0.5, ExpressionFactory.FACTORY_MAP.get("abs").createExpression(List.of(new LiteralExpression(0.5))).evaluate(null));
    }

    /**
     * Tests that all functions have been registered to {@link ExpressionFactory#FACTORY_MAP}
     *
     * For instance to register {@link Functions#osm_id}, {@code FACTORY_MAP.put("osm_id", Factory.ofEnv(Functions::osm_id))}
     */
    @Test
    void testNoUnregisteredFunctions() {
        for (Method m : Functions.class.getDeclaredMethods()) {
            if (!Modifier.isPrivate(m.getModifiers()) && !ExpressionFactory.FACTORY_MAP.containsKey(m.getName())) {
                throw new AssertionError(m + " has not registered in ExpressionFactory.FACTORY_MAP");
            }
        }
    }
}
