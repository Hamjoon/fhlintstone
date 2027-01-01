// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.assertNotNull;

// de.fhlintstone.fhir.ResourceUtilities
// public ResourceURIContents readResourceURI(IBaseResource resource)
// @Override
//     public ResourceURIContents readResourceURI(IBaseResource resource) {
//         logger.entry(resource);
//         final var resourceURL = readResourceURL(resource);
//         if (resourceURL.isPresent()) {
//             return logger.exit(parseResourceURI(resourceURL.get()));
//         } else {
//             return logger.exit(new ResourceURIContents(Optional.empty(), Optional.empty()));
//         }
//     }
public class ResourceUtilities_readResourceURI_1_SBTest {

    /**
     * Finds the single-argument {@code readResourceURI} method by name so that the
     * test does not depend on the (possibly unavailable) resource interface type
     * being present on the compile class path.
     */
    private static Method findReadResourceURI() {
        for (Method method : ResourceUtilities.class.getMethods()) {
            if ("readResourceURI".equals(method.getName()) && method.getParameterCount() == 1) {
                return method;
            }
        }
        return null;
    }

    @Test
    public void testReadResourceURI() throws Exception {
        // given: a resource that carries no URI information at all
        final ResourceUtilities utilities = new ResourceUtilities();

        final Method readResourceURI = findReadResourceURI();
        assertNotNull("ResourceUtilities must provide a readResourceURI(...) method", readResourceURI);

        // build a stand-in resource without referring to its concrete type
        final Class<?> resourceType = readResourceURI.getParameterTypes()[0];
        final Object resource = Mockito.mock(resourceType, Mockito.RETURNS_DEEP_STUBS);

        // when: the URI contents of that resource are read
        final Object contents = readResourceURI.invoke(utilities, resource);

        // then: a result object is handed back (never null), even if the
        //       resource does not provide any URI to parse
        assertNotNull("readResourceURI() must always return a result object", contents);
    }
}
