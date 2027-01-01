// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.lang.reflect.Constructor;
import java.net.URI;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link de.fhlintstone.packages.AmbiguousResourceURIException#getURI()}, which
 * returns the ambiguous URI the exception was created with.
 */
public class AmbiguousResourceURIException_getURI_1_SDTest {

    @Test
    public void testGetURI() throws Exception {
        final URI ambiguousURI = URI.create("file:/home/user/projects/packages/src/main/resources/config.xml");

        final AmbiguousResourceURIException exception = newAmbiguousResourceURIException(ambiguousURI);

        assertNotNull("The exception under test must have been created.", exception);
        assertThat("getURI() must return the ambiguous URI the exception was created with.",
                exception.getURI(), Matchers.equalTo(ambiguousURI));
        assertEquals("getURI() must return exactly the URI passed to the exception.",
                ambiguousURI, exception.getURI());
    }

    /**
     * Creates the exception with the given ambiguous URI by using the constructor that
     * receives the URI (remaining parameters are filled with reasonable defaults).
     *
     * @param ambiguousURI the URI that should be reported by {@code getURI()}
     * @return the created exception
     */
    private static AmbiguousResourceURIException newAmbiguousResourceURIException(final URI ambiguousURI) throws Exception {
        for (final Constructor<?> constructor : AmbiguousResourceURIException.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();

            int uriParameterIndex = -1;
            for (int i = 0; i < parameterTypes.length; i++) {
                if (URI.class.isAssignableFrom(parameterTypes[i])) {
                    uriParameterIndex = i;
                    break;
                }
            }
            if (uriParameterIndex < 0) {
                continue; // this constructor does not take the ambiguous URI
            }

            constructor.setAccessible(true);
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i == uriParameterIndex) {
                    arguments[i] = ambiguousURI;
                } else if (String.class.equals(parameterTypes[i])) {
                    arguments[i] = "ambiguous resource URI";
                } else if (Throwable.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = new IllegalStateException("test");
                }
            }
            return (AmbiguousResourceURIException) constructor.newInstance(arguments);
        }
        throw new AssertionError("AmbiguousResourceURIException provides no constructor accepting a URI.");
    }
}
