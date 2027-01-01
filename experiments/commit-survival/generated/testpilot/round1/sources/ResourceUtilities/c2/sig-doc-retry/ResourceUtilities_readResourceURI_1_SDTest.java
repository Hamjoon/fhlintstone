// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

/**
 * Verifies that {@link ResourceUtilities#readResourceURI} copes with a resource that carries
 * no explicit URI / version information.
 *
 * <p>The FHIR base resource type used by the production code differs between the supported
 * FHIR versions (e.g. {@code ca.uhn.fhir.model.api.IBaseResource},
 * {@code org.hl7.fhir.instance.model.api.IBaseResource}, {@code org.hl7.fhir.r4.model.Resource}),
 * so the parameter type is resolved reflectively instead of being hard wired to one specific
 * FHIR flavour. This keeps the test independent of the exact structure definition on the
 * class path while still exercising the very same production method.</p>
 */
public class ResourceUtilities_readResourceURI_1_SDTest {

    /**
     * Locates the single argument {@code readResourceURI(...)} overload of the utility class.
     */
    private static Method findReadResourceURIMethod() {
        List<Method> candidates = new ArrayList<Method>();

        for (Method m : ResourceUtilities.class.getMethods()) {
            if ("readResourceURI".equals(m.getName()) && m.getParameterTypes().length == 1) {
                candidates.add(m);
            }
        }
        for (Method m : ResourceUtilities.class.getDeclaredMethods()) {
            if ("readResourceURI".equals(m.getName()) && m.getParameterTypes().length == 1) {
                candidates.add(m);
            }
        }

        Method best = null;
        for (Method m : candidates) {
            String typeName = m.getParameterTypes()[0].getName().toLowerCase();
            if (typeName.contains("resource")) {
                if (best == null) {
                    best = m;
                }
            }
        }
        if (best == null && !candidates.isEmpty()) {
            best = candidates.get(0);
        }
        return best;
    }

    /**
     * Resolves the holder class returned by {@code readResourceURI}.
     */
    private static Class<?> resolveContentsClass() {
        try {
            return Class.forName("de.fhlintstone.fhir.ResourceUtilities$ResourceURIContents");
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    @Test
    public void testReadResourceURI() throws Exception {
        // A resource that carries no explicit URI/version information must still be
        // handled gracefully - the utility is expected to hand back a result object
        // instead of blowing up (or throwing an UnsupportedFHIRVersionException).
        Method method = findReadResourceURIMethod();
        assertNotNull("ResourceUtilities must provide a readResourceURI(...) method", method);
        method.setAccessible(true);

        Class<?> resourceType = method.getParameterTypes()[0];
        Object resource = Mockito.mock(resourceType, Mockito.RETURNS_DEEP_STUBS);

        ResourceUtilities utilities = new ResourceUtilities();

        Object contents;
        try {
            contents = method.invoke(utilities, resource);
        } catch (InvocationTargetException ex) {
            fail("readResourceURI() must handle a resource without URI information gracefully,"
                    + " but threw: " + ex.getCause());
            return;
        }

        // The contract of readResourceURI(...) is to always deliver a
        // ResourceURIContents holder describing the URI/version of the examined resource.
        assertNotNull("readResourceURI() must never return null", contents);
        assertThat(contents, Matchers.notNullValue());

        Class<?> expectedType = resolveContentsClass();
        if (expectedType != null) {
            assertThat(contents, Matchers.instanceOf(expectedType));
        } else {
            assertEquals("ResourceURIContents", contents.getClass().getSimpleName());
        }
    }
}
