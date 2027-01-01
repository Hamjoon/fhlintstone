// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.fhir.StructureDefinitionIntrospector;

import com.squareup.javapoet.TypeName;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link StructureDefinitionIntrospector#getClassAnnotationForFrameworkType(TypeName)}.
 */
public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_STest {

    @Test
    public void testGetClassAnnotationForFrameworkType() throws Exception {
        StructureDefinitionIntrospector introspector = newIntrospectorWithMockedCollaborators();

        // Neither "java.lang.String" nor "java.lang.Object" is backed by a FHIR structure
        // definition, therefore the introspector must not fail but simply report that no
        // class annotation could be resolved for the given framework type.
        Optional<?> classAnnotationForString =
                introspector.getClassAnnotationForFrameworkType(TypeName.get(String.class));
        Optional<?> classAnnotationForObject =
                introspector.getClassAnnotationForFrameworkType(TypeName.get(Object.class));

        assertNotNull("getClassAnnotationForFrameworkType() must always return an Optional",
                classAnnotationForString);
        assertNotNull("getClassAnnotationForFrameworkType() must always return an Optional",
                classAnnotationForObject);

        // The lookup is a pure query on the introspector, therefore it has to be stable and
        // must not consume or alter any state.
        assertEquals("repeated lookups for the same framework type must deliver the same result",
                classAnnotationForString,
                introspector.getClassAnnotationForFrameworkType(TypeName.get(String.class)));
        assertEquals("lookups for different framework types must not interfere with each other",
                classAnnotationForObject,
                introspector.getClassAnnotationForFrameworkType(TypeName.get(Object.class)));
    }

    /**
     * Creates the introspector under test with mocked collaborators so that the lookup can be
     * exercised without touching any real FHIR package or structure definition.
     */
    private static StructureDefinitionIntrospector newIntrospectorWithMockedCollaborators() throws Exception {
        RuntimeException lastFailure = null;

        for (Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = mockOrDefaultValue(parameterTypes[i]);
            }

            try {
                return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                lastFailure = new RuntimeException(
                        "Could not instantiate StructureDefinitionIntrospector", failure);
            }
        }

        throw lastFailure != null
                ? lastFailure
                : new IllegalStateException("StructureDefinitionIntrospector exposes no usable constructor");
    }

    private static Object mockOrDefaultValue(final Class<?> parameterType) {
        if (!parameterType.isPrimitive() && !Modifier.isFinal(parameterType.getModifiers())) {
            try {
                return Mockito.mock(parameterType, Mockito.RETURNS_DEEP_STUBS);
            } catch (RuntimeException mockingFailed) {
                // Fall through and use a neutral default value instead.
            }
        }

        if (Boolean.class.equals(parameterType) || boolean.class.equals(parameterType)) {
            return Boolean.FALSE;
        }
        if (Byte.class.equals(parameterType) || byte.class.equals(parameterType)) {
            return (byte) 0;
        }
        if (Short.class.equals(parameterType) || short.class.equals(parameterType)) {
            return (short) 0;
        }
        if (Character.class.equals(parameterType) || char.class.equals(parameterType)) {
            return (char) 0;
        }
        if (Integer.class.equals(parameterType) || int.class.equals(parameterType)) {
            return Integer.valueOf(0);
        }
        if (Long.class.equals(parameterType) || long.class.equals(parameterType)) {
            return Long.valueOf(0L);
        }
        if (Float.class.equals(parameterType) || float.class.equals(parameterType)) {
            return Float.valueOf(0.0f);
        }
        if (Double.class.equals(parameterType) || double.class.equals(parameterType)) {
            return Double.valueOf(0.0d);
        }
        return null;
    }
}
