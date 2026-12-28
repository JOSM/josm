// License: GPL. For details, see LICENSE file.
package org.openstreetmap.josm.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.openstreetmap.josm.data.Bounds;
import org.openstreetmap.josm.io.ChangesetQuery.ChangesetQueryUrlException;
import org.openstreetmap.josm.io.ChangesetQuery.ChangesetQueryUrlParser;
import org.openstreetmap.josm.tools.Logging;

/**
 * Unit tests of {@link ChangesetQueryUrlParser} class
 */
class ChangesetQueryUrlParserTest {

    /**
     * Basic unit test of {@link ChangesetQueryUrlParser#parse}
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testParseBasic() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();

        // OK
        parser.parse("");

        // should be OK
        ChangesetQuery q = parser.parse(null);
        assertNotNull(q);

        // should be OK
        q = parser.parse("");
        assertNotNull(q);
    }

    private static void shouldFail(String s) {
        try {
            new ChangesetQueryUrlParser().parse(s);
            fail("should throw exception");
        } catch (ChangesetQueryUrlException e) {
            Logging.trace(e);
        }
    }

    /**
     * Parse "uid="
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testUid() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();
        ChangesetQuery q;

        // OK
        q = parser.parse("uid=1234");
        assertNotNull(q);

        shouldFail("uid=0");
        shouldFail("uid=-1");
        shouldFail("uid=abc");
    }

    /**
     * Parse "display_name="
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testDisplayName() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();
        ChangesetQuery q;

        // OK
        q = parser.parse("display_name=abcd");
        assertNotNull(q);
        assertEquals("abcd", q.getUserName());
    }

    /**
     * Parse "open="
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testOpen() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();
        ChangesetQuery q;

        // OK
        q = parser.parse("open=true");
        assertNotNull(q);
        assertTrue(q.getRestrictionToOpen());

        // OK
        q = parser.parse("open=false");
        assertNotNull(q);
        assertFalse(q.getRestrictionToOpen());

        // illegal value for open
        shouldFail("open=abcd");
    }

    /**
     * Parse "closed="
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testClosed() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();
        ChangesetQuery q;

        // OK
        q = parser.parse("closed=true");
        assertNotNull(q);
        assertTrue(q.getRestrictionToClosed());

        // OK
        q = parser.parse("closed=false");
        assertNotNull(q);
        assertFalse(q.getRestrictionToClosed());

        // illegal value for open
        shouldFail("closed=abcd");
    }

    /**
     * Check we can't have both an uid and a display name
     */
    @Test
    void testUidAndDisplayName() {
        shouldFail("uid=1&display_name=abcd");
    }

    /**
     * Parse "time="
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testTime() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();
        ChangesetQuery q;

        // OK
        q = parser.parse("time=2009-12-25T10:00:00Z");
        assertNotNull(q);
        assertNotNull(q.getClosedAfter());
        assertEquals(OffsetDateTime.of(2009, 12, 25, 10, 0, 0, 0, ZoneOffset.UTC).toInstant(), q.getClosedAfter());

        // OK
        q = parser.parse("time=2009-12-25T10:00:00Z,2009-11-25T10:00:00Z");
        assertNotNull(q);
        assertNotNull(q.getClosedAfter());
        assertNotNull(q.getCreatedBefore());

        // should fail
        shouldFail("time=asdf");
    }

    /**
     * Parse "bbox="
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testBbox() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();
        ChangesetQuery q;

        // OK
        q = parser.parse("bbox=-1,-1,1,1");
        assertNotNull(q);
        assertNotNull(q.getBounds());

        // order is min_lon,min_lat,max_lon,max_lat
        q = parser.parse("bbox=120,-20,130,10");
        assertEquals(new Bounds(-20, 120, 10, 130), q.getBounds());
        assertEquals("bbox=120.0,-20.0,130.0,10.0", q.getQueryString());

        // should fail
        shouldFail("bbox=-181,-1,1,1");
        shouldFail("bbox=-1,-91,1,1");
        shouldFail("bbox=-1,-1,181,1");
        shouldFail("bbox=-1,-1,1,91");
        shouldFail("bbox=-1,-1,1");
    }

    /**
     * Parse "changesets="
     * @throws ChangesetQueryUrlException never
     */
    @Test
    void testChangesetIds() throws ChangesetQueryUrlException {
        ChangesetQueryUrlParser parser = new ChangesetQueryUrlParser();
        ChangesetQuery q;

        // OK
        q = parser.parse("changesets=1,2,3");
        assertNotNull(q);
        assertTrue(q.getAdditionalChangesetIds().containsAll(Arrays.asList(1L, 2L, 3L)));
        assertEquals(3, q.getAdditionalChangesetIds().size());

        // OK
        q = parser.parse("changesets=1,2,3,4,1");
        assertNotNull(q);
        assertTrue(q.getAdditionalChangesetIds().containsAll(Arrays.asList(1L, 2L, 3L, 4L)));
        assertEquals(4, q.getAdditionalChangesetIds().size());

        // OK
        q = parser.parse("changesets=");
        assertNotNull(q);
        assertEquals(0, q.getAdditionalChangesetIds().size());

        // should fail
        shouldFail("changesets=foo");
    }
}
