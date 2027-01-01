// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.Optional;

public class ResourceUtilities_parseResourceURI_3_SBTest {

    @Test
    public void testParseResourceURI() throws Exception {
        final ResourceUtilities utilities = new ResourceUtilities();

        // --- plain resource URI without any version suffix ---------------------
        final ResourceUtilities.ResourceURIContents plain = utilities.parseResourceURI("Patient/123");
        assertNotNull("parseResourceURI() must always return a result", plain);
        assertEquals(Optional.of(new URI("Patient/123")), optionalValue(plain, "uri"));
        assertEquals(Optional.empty(), optionalValue(plain, "version"));

        // --- resource URI carrying a version behind the pipe -------------------
        final ResourceUtilities.ResourceURIContents versioned =
                utilities.parseResourceURI("Patient/123/_history/2|4.0.1");
        assertNotNull(versioned);
        assertEquals(Optional.of(new URI("Patient/123/_history/2")), optionalValue(versioned, "uri"));
        assertEquals(Optional.of("4.0.1"), optionalValue(versioned, "version"));

        // --- only a version suffix: the URI part stays empty -------------------
        final ResourceUtilities.ResourceURIContents versionOnly = utilities.parseResourceURI("|STU3");
        assertNotNull(versionOnly);
        assertEquals(Optional.empty(), optionalValue(versionOnly, "uri"));
        assertEquals(Optional.of("STU3"), optionalValue(versionOnly, "version"));

        // --- a malformed URI is rejected ---------------------------------------
        try {
            utilities.parseResourceURI("Patient/12 3|4.0.1");
            fail("A malformed resource URI must lead to an IllegalArgumentException");
        } catch (final IllegalArgumentException expected) {
            // expected behaviour
        }
    }

    /**
     * Reads the {@link Optional} exposed by the {@link ResourceUtilities.ResourceURIContents}
     * accessor whose name contains the given part. The accessor is resolved reflectively so that
     * the test does not depend on the naming convention (record component or bean style getter)
     * of the value class.
     */
    private static Optional<?> optionalValue(final ResourceUtilities.ResourceURIContents contents,
                                             final String namePart)
            throws Exception {
        for (final Method method : contents.getClass().getMethods()) {
            if (method.getParameterCount() == 0
                    && Optional.class.isAssignableFrom(method.getReturnType())
                    && method.getName().toLowerCase().contains(namePart)) {
                return (Optional<?>) method.invoke(contents);
            }
        }
        fail("ResourceURIContents exposes no accessor containing '" + namePart + "'");
        return null;
    }
}
