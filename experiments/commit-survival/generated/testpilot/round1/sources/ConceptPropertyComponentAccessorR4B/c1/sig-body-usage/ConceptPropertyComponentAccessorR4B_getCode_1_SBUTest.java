// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;

// usage-independent imports of the surrounding project
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests {@link ConceptPropertyComponentAccessorR4B#getCode()}.
 *
 * <p>{@code getCode()} maps the code of the wrapped property onto an {@link Optional}:
 * a property that carries a code results in {@code Optional.of(code)}, a property without
 * a code results in {@code Optional.empty()}.</p>
 */
public class ConceptPropertyComponentAccessorR4B_getCode_1_SBUTest {

    private static final String CODE = "http://example.org/fhir/CodeSystem/test#test-code-1";

    @Test
    public void testGetCode() throws Exception {
        // given: an accessor wrapping a property that carries a code
        final ConceptPropertyComponentAccessorR4B accessor = newAccessor(newProperty(CODE));

        // when/then: the code is returned as a present optional
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of(CODE)));
        assertEquals(Optional.of(CODE), accessor.getCode());
        assertTrue(accessor.getCode().isPresent());
        assertEquals(CODE, accessor.getCode().get());

        // given: an accessor wrapping a property without any code
        final ConceptPropertyComponentAccessorR4B accessorWithoutCode = newAccessor(newProperty(null));

        // when/then: no code leads to an empty optional
        assertThat(accessorWithoutCode.getCode(), Matchers.equalTo(Optional.<String>empty()));
        assertEquals(Optional.empty(), accessorWithoutCode.getCode());
        assertFalse(accessorWithoutCode.getCode().isPresent());
    }

    /**
     * Creates an accessor for the given wrapped property. The constructor is looked up reflectively
     * so that this test stays independent of the exact constructor signature of the accessor.
     */
    private static ConceptPropertyComponentAccessorR4B newAccessor(final Object property) throws Exception {
        for (final Constructor<?> constructor : ConceptPropertyComponentAccessorR4B.class.getConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 0
                    || !parameterTypes[0].isInstance(property)
                    || Arrays.stream(parameterTypes, 1, parameterTypes.length).anyMatch(Class::isPrimitive)) {
                continue;
            }
            final Object[] arguments = new Object[parameterTypes.length];
            arguments[0] = property;
            return (ConceptPropertyComponentAccessorR4B) constructor.newInstance(arguments);
        }

        // Fallback: build the accessor without invoking a constructor and inject the property.
        final ConceptPropertyComponentAccessorR4B accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        setPropertyField(accessor, property);
        return accessor;
    }

    /**
     * Creates a new instance of the wrapped property type and sets its code (if a code is given).
     */
    private static Object newProperty(final String code) throws Exception {
        final Class<?> propertyType = findPropertyType();
        final Object property = propertyType.getDeclaredConstructor().newInstance();
        if (code != null) {
            setCode(property, propertyType, code);
        }
        return property;
    }

    private static void setCode(final Object property, final Class<?> propertyType, final String code)
            throws Exception {
        for (final Method method : propertyType.getMethods()) {
            if ("setCode".equals(method.getName())
                    && method.getParameterCount() == 1
                    && String.class.equals(method.getParameterTypes()[0])) {
                method.invoke(property, code);
                return;
            }
        }
        throw new IllegalStateException("No setter 'setCode(String)' found on " + propertyType.getName());
    }

    private static Class<?> findPropertyType() {
        for (Class<?> type = ConceptPropertyComponentAccessorR4B.class; type != null; type = type.getSuperclass()) {
            final Field field = declaredField(type, "property");
            if (field != null) {
                return field.getType();
            }
        }
        throw new IllegalStateException(
                "No field 'property' found in " + ConceptPropertyComponentAccessorR4B.class.getName());
    }

    private static void setPropertyField(final Object target, final Object property) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            final Field field = declaredField(type, "property");
            if (field != null) {
                field.setAccessible(true);
                field.set(target, property);
                return;
            }
        }
        throw new IllegalStateException("No field 'property' found to inject the tested property");
    }

    private static Field declaredField(final Class<?> type, final String name) {
        try {
            return type.getDeclaredField(name);
        } catch (final NoSuchFieldException e) {
            return null;
        }
    }
}
