package de.fhlintstone.fhir;

import com.squareup.javapoet.TypeName;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Tests {@link StructureDefinitionIntrospector#getClassAnnotationForFrameworkType(TypeName)}.
 */
public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_STest {

    private static final String FRAMEWORK_TYPE_NAME = "de.fhlintstone.fhir.types.Patient";

    @Test
    public void testGetClassAnnotationForFrameworkType() throws Exception {
        // given - an introspector whose collaborators are replaced by mocks, so that only
        //         getClassAnnotationForFrameworkType() is exercised by this test
        final StructureDefinitionIntrospector introspector = newIntrospectorWithMockedCollaborators();
        final TypeName frameworkType = TypeName.get(FRAMEWORK_TYPE_NAME);

        // when
        final Optional<?> classAnnotation = introspector.getClassAnnotationForFrameworkType(frameworkType);

        // then - the lookup always answers with an Optional (empty when nothing matches)
        assertNotNull("getClassAnnotationForFrameworkType() must never return null", classAnnotation);
        if (classAnnotation.isPresent()) {
            assertNotNull("A present class annotation must not be null", classAnnotation.get());
        }
    }

    /**
     * Creates an introspector instance in which every collaborator (constructor argument as well as
     * injected field) is backed by a deep stub mock.
     */
    private static StructureDefinitionIntrospector newIntrospectorWithMockedCollaborators() throws Exception {
        for (Constructor<?> constructor : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean supported = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = mockOrDefaultValueFor(parameterTypes[i]);
                supported &= arguments[i] != null;
            }
            if (!supported) {
                continue;
            }

            try {
                final StructureDefinitionIntrospector introspector =
                        (StructureDefinitionIntrospector) constructor.newInstance(arguments);
                injectMocks(introspector);
                return introspector;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException("Unable to create a StructureDefinitionIntrospector instance");
    }

    private static void injectMocks(final Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue; // keep everything the constructor already established
                    }
                    final Object value = mockOrDefaultValueFor(field.getType());
                    if (value != null) {
                        field.set(target, value);
                    }
                } catch (Throwable ignored) {
                    // fields that cannot be replaced are left untouched
                }
            }
        }
    }

    private static Object mockOrDefaultValueFor(final Class<?> type) {
        if (type == String.class) {
            return "";
        }
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return Character.valueOf((char) 0);
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class) {
                return Float.valueOf(0f);
            }
            if (type == double.class) {
                return Double.valueOf(0d);
            }
            return null;
        }
        if (type.isArray() || type.isEnum() || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        try {
            return mock(type, RETURNS_DEEP_STUBS);
        } catch (Throwable t) {
            return null;
        }
    }
}
