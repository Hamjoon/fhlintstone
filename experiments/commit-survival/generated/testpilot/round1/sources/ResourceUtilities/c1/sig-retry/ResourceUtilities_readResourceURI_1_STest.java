// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.ResourceUtilities;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;
import org.mockito.Mockito;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

// de.fhlintstone.fhir.ResourceUtilities
// public ResourceURIContents readResourceURI(IBaseResource resource)
public class ResourceUtilities_readResourceURI_1_STest {

    /** Name of the method under test. */
    private static final String METHOD_UNDER_TEST = "readResourceURI";

    /**
     * Verifies that {@link ResourceUtilities#readResourceURI(IBaseResource)} reads the
     * URI information of a handed over resource and delivers the corresponding
     * {@code ResourceURIContents} instead of failing silently.
     *
     * <p>The concrete FHIR model version (and therefore the concrete {@code IBaseResource}
     * flavour) is not resolvable at compile time in this test, so the resource mock is
     * created from the parameter type that {@code readResourceURI} declares and the call
     * is performed reflectively. Behaviour stays identical to a directly typed call.</p>
     */
    @Test
    public void testReadResourceURI() throws Throwable {
        // Arrange -------------------------------------------------------------
        final ResourceUtilities utilities = new ResourceUtilities();

        final Method readResourceURI = findReadResourceURI();
        assertNotNull("ResourceUtilities must declare a " + METHOD_UNDER_TEST + "(...) method",
                readResourceURI);

        final Class<?> resourceType = readResourceURI.getParameterTypes()[0];
        final Object resource = createResourceMock(resourceType);

        // Act -----------------------------------------------------------------
        final Object contents = invokeReadResourceURI(readResourceURI, utilities, resource);

        // Assert --------------------------------------------------------------
        assertThat("readResourceURI() must return the parsed URI contents of the given resource",
                contents, Matchers.notNullValue());

        // The resource handed over to the utility must not be altered/read away.
        Mockito.verify(resource, Mockito.atLeastOnce()).toString();
    }

    /**
     * Locates the single argument variant of {@code readResourceURI} on the utility class.
     */
    private static Method findReadResourceURI() {
        for (final Method candidate : ResourceUtilities.class.getMethods()) {
            if (METHOD_UNDER_TEST.equals(candidate.getName())
                    && candidate.getParameterTypes().length == 1) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Builds a mock of the resource type that {@code readResourceURI} expects.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static Object createResourceMock(final Class<?> resourceType) {
        return Mockito.mock((Class) resourceType);
    }

    /**
     * Invokes the method under test and unwraps reflective exceptions again, so that a
     * failure of the production code surfaces as the original exception.
     */
    private static Object invokeReadResourceURI(final Method method,
                                                final Object target,
                                                final Object argument) throws Throwable {
        try {
            return method.invoke(target, argument);
        } catch (final InvocationTargetException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw e;
        }
    }
}
