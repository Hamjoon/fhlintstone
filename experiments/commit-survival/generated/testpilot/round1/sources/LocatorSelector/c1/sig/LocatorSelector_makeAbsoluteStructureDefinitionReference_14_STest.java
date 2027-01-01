// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.net.URI;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
public class LocatorSelector_makeAbsoluteStructureDefinitionReference_14_STest {

    /** A relative reference that has to be turned into an absolute one. */
    private static final String RELATIVE_REFERENCE = "StructureDefinition/Patient-example";

    /** The part of the reference that must survive the conversion. */
    private static final String REFERENCE_NAME = "Patient-example";

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        LocatorSelector locatorSelector = createLocatorSelector();

        URI absoluteReference = locatorSelector.makeAbsoluteStructureDefinitionReference(RELATIVE_REFERENCE);

        assertNotNull("makeAbsoluteStructureDefinitionReference(...) must not return null", absoluteReference);
        assertFalse("the returned reference must not be empty",
                absoluteReference.toString().isEmpty());
        assertThat("the absolute reference must still point to the requested structure definition",
                absoluteReference.toString(), Matchers.containsString(REFERENCE_NAME));
    }

    /**
     * Builds a {@link LocatorSelector} instance. The concrete constructor signature of the
     * implementation is not part of the tested contract, therefore the constructor with the
     * fewest parameters is used and every parameter is filled with a stub/mock value.
     */
    private static LocatorSelector createLocatorSelector() throws Exception {
        Constructor<?> constructor = shortestConstructor(LocatorSelector.class);
        if (constructor == null) {
            fail("LocatorSelector does not declare any constructor");
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = stubFor(parameterTypes[i]);
        }

        return (LocatorSelector) constructor.newInstance(arguments);
    }

    private static Constructor<?> shortestConstructor(Class<?> type) {
        Constructor<?> shortest = null;
        for (Constructor<?> candidate : type.getDeclaredConstructors()) {
            if (shortest == null || candidate.getParameterCount() < shortest.getParameterCount()) {
                shortest = candidate;
            }
        }
        return shortest;
    }

    private static Object stubFor(Class<?> parameterType) {
        if (parameterType == String.class) {
            return "http://example.org/fhir";
        }
        if (parameterType == boolean.class || parameterType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == char.class || parameterType == Character.class) {
            return Character.valueOf('\u0000');
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0f);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0d);
        }
        if (parameterType.isEnum()) {
            Object[] constants = parameterType.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        try {
            // Interfaces such as IContextProvider or IElementDefinitionAccessor are mocked.
            return Mockito.mock(parameterType);
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
