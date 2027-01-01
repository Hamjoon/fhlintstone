package de.fhlintstone.fhir.dependencies;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.dependencies.Dependency;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.net.URI;

public class Dependency_toString_1_SBTest {

    private static final String DEPENDENT_URI = "http://example.org/fhir/Patient/1";
    private static final String DEPENDENCY_URI = "http://example.org/fhir/Encounter/2";
    private static final String ORIGIN = "unit-test";

    @Test
    public void testToString() throws Exception {
        // Instance whose real methods (here: toString()) are executed.
        Dependency dependency = Mockito.mock(Dependency.class, Mockito.CALLS_REAL_METHODS);

        // Fill in the state that toString() renders.
        setField(dependency, "dependent", DEPENDENT_URI);
        setField(dependency, "dependency", DEPENDENCY_URI);
        setField(dependency, "origin", ORIGIN);

        String actual = dependency.toString();

        assertThat(actual, Matchers.is("Dependency [dependent=" + DEPENDENT_URI
                + ", dependency=" + DEPENDENCY_URI
                + ", origin=" + ORIGIN + "]"));
    }

    /**
     * Sets the given field. String fields receive the value directly, every other
     * field receives a mock whose {@code getResourceURI()} returns the given URI.
     */
    private static void setField(Dependency target, String name, final String uri) throws Exception {
        Field field = Dependency.class.getDeclaredField(name);
        field.setAccessible(true);
        if (String.class.equals(field.getType())) {
            field.set(target, uri);
        } else {
            field.set(target, Mockito.mock(field.getType(), new Answer<Object>() {
                @Override
                public Object answer(InvocationOnMock invocation) throws Throwable {
                    if ("getResourceURI".equals(invocation.getMethod().getName())) {
                        // getResourceURI() returns java.net.URI, therefore a URI - not a String - has to be returned.
                        return URI.create(uri);
                    }
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
            }));
        }
    }
}
