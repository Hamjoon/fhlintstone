// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.ConceptProperty;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class ConceptPropertyComponentAccessorR4_getValue_2_SBUTest {

    @Test
    public void testGetValue() {
        // a cache that hands out a (mocked) accessor for every requested type
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, mockFactoryAnswer());

        // 1) the wrapped concept property carries no value -> Optional.empty()
        final ConceptProperty emptyProperty = new ConceptProperty();
        final ConceptPropertyComponentAccessorR4 emptyAccessor = accessorFor(emptyProperty, cache);

        assertThat("A concept property without a value must yield an empty Optional.",
                emptyAccessor.getValue().isPresent(), Matchers.is(false));

        // 2) the wrapped concept property carries a value -> the accessor from the cache
        final ConceptProperty property = new ConceptProperty();
        final CodeableConcept value = new CodeableConcept();
        property.setValue(value);

        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(property, cache);
        final Optional<?> result = accessor.getValue();

        assertNotNull("getValue() must never return null.", result);
        assertTrue("A concept property with a value must yield a present Optional.", result.isPresent());
        assertNotNull("The Optional must contain the accessor delivered by the cache.", result.orElse(null));
    }

    /**
     * Builds an accessor whose wrapped {@code property} is {@code property} and whose
     * accessor cache is {@code cache}, so that {@code getValue()} can be exercised.
     */
    private static ConceptPropertyComponentAccessorR4 accessorFor(
            final ConceptProperty property, final IAccessorCache cache) {
        final ConceptPropertyComponentAccessorR4 accessor =
                Mockito.mock(ConceptPropertyComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        setField(accessor, "property", property);
        setCacheField(accessor, cache);
        return accessor;
    }

    private static void setField(final Object target, final String name, final Object value) {
        final Field field = findField(target.getClass(), name);
        assertNotNull("The accessor must provide a field named '" + name + "'.", field);
        try {
            field.set(target, value);
        } catch (IllegalArgumentException | IllegalAccessException e) {
            fail("Could not assign the field '" + name + "': " + e);
        }
    }

    private static void setCacheField(final Object target, final IAccessorCache cache) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (!IAccessorCache.class.isAssignableFrom(field.getType())
                        || Modifier.isStatic(field.getModifiers())
                        || Modifier.isFinal(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, cache);
                    return;
                } catch (RuntimeException | IllegalAccessException ignored) {
                    // try the next candidate field
                }
            }
        }
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super classes
            }
        }
        return null;
    }

    /**
     * Default answer returning a mock for every referenced return type, so that
     * {@code IAccessorCache#getAccessor(..)} never delivers {@code null}.
     */
    private static Answer<Object> mockFactoryAnswer() {
        return invocation -> {
            final Method method = invocation.getMethod();
            final Class<?> returnType = method.getReturnType();
            if (method.getDeclaringClass() == Object.class
                    || returnType.isPrimitive()
                    || void.class.equals(returnType)) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            if (Object.class.equals(returnType)) {
                return new Object();
            }
            return Mockito.mock(returnType);
        };
    }
}
