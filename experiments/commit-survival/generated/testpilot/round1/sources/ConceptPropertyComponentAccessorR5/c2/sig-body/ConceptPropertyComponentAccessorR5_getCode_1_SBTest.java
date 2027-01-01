// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ConceptPropertyComponentAccessorR5_getCode_1_SBTest {

    private static final String CODE = "http://example.org/code-system#4711";

    @Test
    public void testGetCode() throws Exception {
        // given: a property that provides a code
        ConceptPropertyComponentAccessorR5 accessor = newAccessorWith(stubbedProperty(true, CODE));

        // when: the code is requested
        Optional<String> code = accessor.getCode();

        // then: the code of the wrapped property is returned
        assertNotNull("getCode() must never return null", code);
        assertTrue("getCode() must be present if the property has a code", code.isPresent());
        assertEquals(CODE, code.get());

        // given: a property that does not provide a code
        ConceptPropertyComponentAccessorR5 accessorWithoutCode = newAccessorWith(stubbedProperty(false, null));

        // when: the code is requested
        Optional<String> emptyCode = accessorWithoutCode.getCode();

        // then: an empty optional is returned
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("getCode() must be empty if the property has no code", emptyCode.isPresent());
    }

    /**
     * Creates a stub of the wrapped property. The concrete model type is resolved reflectively,
     * therefore this test does not depend on the exact model class behind the accessor.
     */
    private static Object stubbedProperty(boolean hasCode, String code) throws Exception {
        Class<?> propertyType = propertyType();
        Object property = Mockito.mock(propertyType);

        Object recordedHasCode = propertyType.getMethod("hasCode").invoke(property);
        Mockito.when(recordedHasCode).thenReturn(hasCode);

        if (hasCode) {
            Object recordedCode = propertyType.getMethod("getCode").invoke(property);
            Mockito.when(recordedCode).thenReturn(code);
        }
        return property;
    }

    /**
     * Builds an accessor whose wrapped property is the given stub.
     */
    private static ConceptPropertyComponentAccessorR5 newAccessorWith(Object property) throws Exception {
        for (Constructor<?> constructor : ConceptPropertyComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            int matches = 0;
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isPrimitive()) {
                    usable = false;
                    break;
                }
                if (parameterTypes[i].isInstance(property)) {
                    arguments[i] = property;
                    matches++;
                } else {
                    arguments[i] = mockOrNull(parameterTypes[i]);
                }
            }

            if (usable && matches == 1) {
                try {
                    constructor.setAccessible(true);
                    return (ConceptPropertyComponentAccessorR5) constructor.newInstance(arguments);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    // fall back to creating the instance without calling a constructor
                }
            }
        }

        ConceptPropertyComponentAccessorR5 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        Field field = findPropertyField();
        field.setAccessible(true);
        field.set(accessor, property);
        return accessor;
    }

    private static Class<?> propertyType() throws Exception {
        return findPropertyField().getType();
    }

    private static Field findPropertyField() throws NoSuchFieldException {
        for (Class<?> type = ConceptPropertyComponentAccessorR5.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField("property");
            } catch (NoSuchFieldException ignored) {
                // continue with the next level of the class hierarchy
            }
        }
        throw new NoSuchFieldException("field 'property' not found in "
                + ConceptPropertyComponentAccessorR5.class.getName());
    }

    private static Object mockOrNull(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
