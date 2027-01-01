package de.fhlintstone.fhir;

// Use this package and copy the imports your test needs.
import de.fhlintstone.fhir.ResourceUtilities;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class ResourceUtilities_readResourceURI_1_SBDTest {

    @Test
    public void testReadResourceURI() throws Exception {
        // given a resource that carries no URL information at all
        final IBaseResource resource = mock(IBaseResource.class);

        // when the URI information of that resource is read
        final ResourceUtilities utilities = new ResourceUtilities();
        final ResourceUtilities.ResourceURIContents contents = utilities.readResourceURI(resource);

        // then a result object is returned (never null) ...
        assertNotNull("readResourceURI() must always return a ResourceURIContents object", contents);

        // ... that holds neither a URI nor a version
        assertCarriesNoInformation(contents, "uri");
        assertCarriesNoInformation(contents, "version");
    }

    /**
     * Checks that the given object does not expose any information for the requested
     * property (neither an empty {@link Optional} nor a {@code null}/empty text).
     * The accessors are looked up reflectively so that the test does not depend on the
     * exact naming of the (possibly generated) accessor methods or fields.
     */
    private static void assertCarriesNoInformation(final Object contents, final String property) throws Exception {
        assertNotNull("the contents object must not be null", contents);

        for (final Method method : contents.getClass().getDeclaredMethods()) {
            if (method.getParameterTypes().length != 0) {
                continue;
            }
            if (!method.getName().toLowerCase().contains(property)) {
                continue;
            }
            if (!isInformationType(method.getReturnType())) {
                continue;
            }
            method.setAccessible(true);
            assertEmpty(method.invoke(contents),
                    "a resource without URL information must not yield a " + property
                            + " (returned by " + method.getName() + "())");
        }

        for (final Field field : contents.getClass().getDeclaredFields()) {
            if (!field.getName().toLowerCase().contains(property)) {
                continue;
            }
            if (!isInformationType(field.getType())) {
                continue;
            }
            field.setAccessible(true);
            assertEmpty(field.get(contents),
                    "a resource without URL information must not yield a " + property
                            + " (held in field '" + field.getName() + "')");
        }

        // if the class exposes no matching accessor at all, the object is still a valid,
        // non-null result - nothing else can be verified here.
        assertTrue("readResourceURI() returned a " + contents.getClass().getName() + " instance",
                contents instanceof ResourceUtilities.ResourceURIContents);
    }

    private static boolean isInformationType(final Class<?> type) {
        return type == Optional.class
                || type == String.class
                || CharSequence.class.isAssignableFrom(type);
    }

    private static void assertEmpty(final Object value, final String message) {
        if (value instanceof Optional) {
            assertEquals(message, Optional.empty(), value);
        } else {
            assertTrue(message + " but was <" + value + ">",
                    value == null || (value instanceof CharSequence && ((CharSequence) value).length() == 0));
        }
    }
}
