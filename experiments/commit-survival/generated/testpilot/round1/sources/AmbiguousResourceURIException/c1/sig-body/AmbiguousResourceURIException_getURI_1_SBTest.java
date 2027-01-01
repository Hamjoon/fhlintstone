// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import java.lang.reflect.Constructor;
import java.net.URI;

// de.fhlintstone.packages.AmbiguousResourceURIException
import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.AmbiguousResourceURIException
// public URI getURI()
// public URI getURI() {
//         return this.uri;
//     }
public class AmbiguousResourceURIException_getURI_1_SBTest {

    @Test
    public void testGetURI() throws Exception {
        final URI uri = new URI("https://example.com/resources/ambiguous");

        // Look for a constructor that receives the URI itself.
        Constructor<?> constructor = null;
        boolean uriPassedDirectly = false;
        for (Constructor<?> candidate : AmbiguousResourceURIException.class.getDeclaredConstructors()) {
            for (Class<?> type : candidate.getParameterTypes()) {
                if (URI.class.equals(type)) {
                    constructor = candidate;
                    uriPassedDirectly = true;
                    break;
                }
            }
            if (constructor != null) {
                break;
            }
        }

        // Fallback: a constructor that can be filled with a textual URI / a cause.
        if (constructor == null) {
            for (Constructor<?> candidate : AmbiguousResourceURIException.class.getDeclaredConstructors()) {
                Class<?>[] types = candidate.getParameterTypes();
                boolean usable = types.length > 0;
                for (Class<?> type : types) {
                    if (!String.class.equals(type) && !Throwable.class.equals(type)) {
                        usable = false;
                        break;
                    }
                }
                if (usable) {
                    constructor = candidate;
                    break;
                }
            }
        }

        assertNotNull("AmbiguousResourceURIException must offer a usable constructor", constructor);
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> type = parameterTypes[i];
            if (uriPassedDirectly && URI.class.equals(type)) {
                arguments[i] = uri;
            } else if (String.class.equals(type)) {
                arguments[i] = uri.toString();
            } else if (Throwable.class.equals(type)) {
                arguments[i] = new IllegalStateException("ambiguous resource URI");
            } else {
                arguments[i] = null;
            }
        }

        AmbiguousResourceURIException exception =
                (AmbiguousResourceURIException) constructor.newInstance(arguments);

        URI actual = exception.getURI();

        assertThat("getURI() must not return null", actual, Matchers.notNullValue());
        if (uriPassedDirectly) {
            assertThat("getURI() must return the URI the exception was created with",
                    actual, Matchers.is(uri));
        }
    }
}
