// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.Optional;

public class TypeInformation_addFixedValue_5_SDTest {

    /**
     * Number of parameters of the only available TypeInformation constructor:
     * URI, IBaseResource, Optional&lt;String&gt;, boolean, TypeName, String,
     * Optional&lt;String&gt;, Optional&lt;ClassAnnotation&gt;,
     * Optional&lt;StructureDefinitionClassConfiguration&gt;,
     * Optional&lt;NestedClassConfiguration&gt;, Optional&lt;TypeName&gt;
     */
    private static final int EXPECTED_PARAMETER_COUNT = 11;

    @Test
    public void testAddFixedValue() throws Exception {
        // given
        TypeInformation typeInformation = newTypeInformation();

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        // no fixed values are registered before anything is added
        assertNotNull(typeInformation.getFixedValues());
        assertTrue(typeInformation.getFixedValues().isEmpty());

        // when
        typeInformation.addFixedValue(firstValue);

        // then
        assertThat(typeInformation.getFixedValues(), Matchers.<ITypeFixedValue>contains(firstValue));

        // when a further fixed value is added
        typeInformation.addFixedValue(secondValue);

        // then both values are kept in the order they were added
        assertThat(typeInformation.getFixedValues(),
                Matchers.<ITypeFixedValue>contains(firstValue, secondValue));
        assertEquals(2, typeInformation.getFixedValues().size());

        // the added instances are stored unchanged
        assertTrue(typeInformation.getFixedValues().contains(firstValue));
        assertTrue(typeInformation.getFixedValues().contains(secondValue));
    }

    /**
     * Builds a TypeInformation instance without knowing the exact types of the
     * constructor parameters - the required arguments are derived from the
     * declared constructor signature.
     */
    private static TypeInformation newTypeInformation() throws Exception {
        Constructor<?> constructor = findConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }
        return (TypeInformation) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : TypeInformation.class.getDeclaredConstructors()) {
            if (candidate.getParameterCount() == EXPECTED_PARAMETER_COUNT) {
                open(candidate);
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        assertNotNull("TypeInformation must declare a constructor", fallback);
        open(fallback);
        return fallback;
    }

    private static void open(Constructor<?> constructor) {
        try {
            constructor.setAccessible(true);
        } catch (RuntimeException ignored) {
            // access stays as declared - the constructor is expected to be public
        }
    }

    private static Object createArgument(Class<?> type) {
        if (boolean.class.equals(type)) {
            return Boolean.FALSE;
        }
        if (byte.class.equals(type)) {
            return Byte.valueOf((byte) 0);
        }
        if (short.class.equals(type)) {
            return Short.valueOf((short) 0);
        }
        if (int.class.equals(type)) {
            return Integer.valueOf(0);
        }
        if (long.class.equals(type)) {
            return Long.valueOf(0L);
        }
        if (char.class.equals(type)) {
            return Character.valueOf('\0');
        }
        if (float.class.equals(type)) {
            return Float.valueOf(0f);
        }
        if (double.class.equals(type)) {
            return Double.valueOf(0d);
        }
        if (Optional.class.equals(type)) {
            return Optional.empty();
        }
        if (String.class.equals(type)) {
            return "";
        }
        if (URI.class.equals(type)) {
            return URI.create("http://hl7.org/fhir/StructureDefinition/test");
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable failure) {
            return null;
        }
    }
}
