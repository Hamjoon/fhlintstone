// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import java.lang.reflect.Constructor;
import java.net.URI;

import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.packages.AmbiguousResourceURIException
// public URI getURI()
public class AmbiguousResourceURIException_getURI_1_STest {

    @Test
    public void testGetURI() throws Exception {
        final URI uri = URI.create("jar:file:/opt/libs/ambiguous.jar!/%2Fcom/example/Resource.class");

        // Locate a constructor of the exception that is able to carry the URI under test.
        Constructor<?> constructor = null;
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : AmbiguousResourceURIException.class.getDeclaredConstructors()) {
            candidate.setAccessible(true);
            boolean takesUri = false;
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (URI.class.equals(parameterType)) {
                    takesUri = true;
                    break;
                }
            }
            if (takesUri) {
                constructor = candidate;
                break;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (constructor == null) {
            constructor = fallback;
        }
        assertNotNull("AmbiguousResourceURIException must provide a usable constructor", constructor);

        // Fill the constructor arguments: the URI itself, the URI as text for String
        // parameters (message, cause description, ...) and null for everything else.
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (URI.class.equals(parameterTypes[i])) {
                arguments[i] = uri;
            } else if (String.class.equals(parameterTypes[i])) {
                arguments[i] = uri.toString();
            } else {
                arguments[i] = null;
            }
        }

        AmbiguousResourceURIException exception =
                (AmbiguousResourceURIException) constructor.newInstance(arguments);

        // getURI() must hand back exactly the URI the exception was created for.
        assertThat(exception.getURI(), Matchers.equalTo(uri));
    }
}
