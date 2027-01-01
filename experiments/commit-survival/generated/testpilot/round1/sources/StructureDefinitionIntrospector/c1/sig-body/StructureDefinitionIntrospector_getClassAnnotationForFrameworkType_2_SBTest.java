// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.ParameterizedType;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.fhir.StructureDefinitionIntrospector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_SBTest {

    @Test
    public void testGetClassAnnotationForFrameworkType() {
        // Create an instance of the class under test without relying on a specific constructor signature.
        final StructureDefinitionIntrospector introspector;
        try {
            final Constructor<?> constructor = StructureDefinitionIntrospector.class.getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                final Class<?> parameterType = parameterTypes[i];
                if (parameterType == int.class) {
                    arguments[i] = 0;
                } else if (parameterType == long.class) {
                    arguments[i] = 0L;
                } else if (parameterType == boolean.class) {
                    arguments[i] = Boolean.FALSE;
                } else if (parameterType == double.class) {
                    arguments[i] = 0D;
                } else if (parameterType == float.class) {
                    arguments[i] = 0F;
                } else if (parameterType == short.class) {
                    arguments[i] = (short) 0;
                } else if (parameterType == byte.class) {
                    arguments[i] = (byte) 0;
                } else if (parameterType == char.class) {
                    arguments[i] = (char) 0;
                } else {
                    arguments[i] = null;
                }
            }
            introspector = (StructureDefinitionIntrospector) constructor.newInstance(arguments);
        } catch (final Throwable instantiationProblem) {
            // Fall back to a stub delegating to the real implementation.
            introspector = Mockito.mock(StructureDefinitionIntrospector.class, Mockito.CALLS_REAL_METHODS);
        }

        assertNotNull("An introspector instance is required to invoke the method under test.", introspector);

        // Types which are not a ClassName cannot be inspected -> no class annotation present.
        assertEquals(Optional.empty(), introspector.getClassAnnotationForFrameworkType(TypeName.INT));
        assertEquals(Optional.empty(), introspector.getClassAnnotationForFrameworkType(TypeName.VOID));
        assertEquals(Optional.empty(),
                introspector.getClassAnnotationForFrameworkType(ParameterizedType.get(List.class, String.class)));

        // Classes which carry neither @ResourceDef, @DatatypeDef nor @Block -> no class annotation present.
        assertEquals(Optional.empty(), introspector.getClassAnnotationForFrameworkType(ClassName.get(String.class)));
        assertEquals(Optional.empty(), introspector.getClassAnnotationForFrameworkType(ClassName.get(List.class)));

        // Unknown classes trigger a ClassNotFoundException which is swallowed -> no class annotation present.
        final TypeName unknownFrameworkType = ClassName.get("de.fhlintstone.fhir.unknown", "UnknownFrameworkType");
        assertEquals(Optional.empty(), introspector.getClassAnnotationForFrameworkType(unknownFrameworkType));

        // All returned values really are empty optionals.
        assertFalse(introspector.getClassAnnotationForFrameworkType(TypeName.INT).isPresent());
        assertFalse(introspector.getClassAnnotationForFrameworkType(ClassName.get(String.class)).isPresent());
        assertFalse(introspector.getClassAnnotationForFrameworkType(unknownFrameworkType).isPresent());
    }
}
