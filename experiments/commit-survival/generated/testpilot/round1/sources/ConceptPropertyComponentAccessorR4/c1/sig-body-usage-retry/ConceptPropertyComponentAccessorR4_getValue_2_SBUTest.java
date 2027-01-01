// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.junit.Assume;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.function.Predicate;

import static org.junit.Assert.*;

/**
 * Unit test for {@link ConceptPropertyComponentAccessorR4#getValue()}.
 *
 * <p>{@code getValue()} simply forwards to the accessor cache:
 * <pre>
 * if (this.property.hasValue()) {
 *     return Optional.of(getCache().getAccessor(this.property.getValue(), ITypeAccessor.class));
 * } else {
 *     return Optional.empty();
 * }
 * </pre>
 * Therefore both branches are covered: a property without a value yields an empty
 * {@link Optional}, a property with a value yields the accessor delivered by the cache.
 */
public class ConceptPropertyComponentAccessorR4_getValue_2_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // the accessor the cache is supposed to hand out
        final Class<?> typeAccessorClass = loadTypeAccessorClass();
        final Object typeAccessor = Mockito.mock(typeAccessorClass);

        // remembers the element the accessor under test looks up in the cache
        final Object[] requestedElement = new Object[1];

        final Field propertyField = findField(ConceptPropertyComponentAccessorR4.class,
                f -> "property".equals(f.getName()));
        assertNotNull("ConceptPropertyComponentAccessorR4 must hold its property component", propertyField);

        final Field cacheField = findField(ConceptPropertyComponentAccessorR4.class,
                f -> IAccessorCache.class.isAssignableFrom(f.getType()));

        final boolean[] hasValue = {false};
        final Object[] propertyValue = {null};

        // the property component: hasValue()/getValue() are driven by the flags above
        final Object property = Mockito.mock(propertyField.getType(), invocation -> {
            switch (invocation.getMethod().getName()) {
                case "hasValue":
                    return hasValue[0];
                case "getValue":
                    return propertyValue[0];
                default:
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        // resolve the cache type first, so that the compiler does not confuse the call
        // with the varargs variant of Mockito.mock(...)
        final Class<?> cacheType = cacheField == null
                ? IAccessorCache.class
                : cacheField.getType();

        // the cache: every lookup returns the prepared type accessor
        final Object cache = Mockito.mock(cacheType, invocation -> {
            if ("getAccessor".equals(invocation.getMethod().getName())) {
                requestedElement[0] = invocation.getArgument(0);
                return typeAccessor;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        // the system under test - instantiated without running a constructor so that the
        // collaborators above can be injected into the private fields afterwards
        final ConceptPropertyComponentAccessorR4 accessor = Mockito.mock(
                ConceptPropertyComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        propertyField.set(accessor, property);
        if (cacheField != null) {
            cacheField.set(accessor, cache);
        }

        // 1) property without a value -> Optional.empty(), cache untouched
        hasValue[0] = false;
        propertyValue[0] = null;

        final Optional<?> withoutValue = accessor.getValue();
        assertNotNull("getValue() must never return null", withoutValue);
        assertFalse("getValue() must be empty for a property without value", withoutValue.isPresent());
        assertNull("the cache must not be queried without a value", requestedElement[0]);

        // 2) property with a value -> the accessor taken from the cache
        Assume.assumeNotNull("no accessor cache field found", cacheField);

        final Object element = new Object();
        hasValue[0] = true;
        propertyValue[0] = element;

        final Optional<?> withValue = accessor.getValue();
        assertNotNull("getValue() must never return null", withValue);
        assertTrue("getValue() must return the cached accessor", withValue.isPresent());
        assertSame(typeAccessor, withValue.get());
        assertSame("the property value must be looked up in the cache", element, requestedElement[0]);
    }

    /**
     * Searches the given type and all of its super classes for a field matching the filter.
     */
    private static Field findField(final Class<?> type, final Predicate<Field> filter) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (filter.test(field)) {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        return null;
    }

    /**
     * Resolves the {@code ITypeAccessor} type used as the generic type of the returned optional.
     */
    private static Class<?> loadTypeAccessorClass() {
        for (final String name : new String[]{
                "de.fhlintstone.accessors.ITypeAccessor",
                "de.fhlintstone.accessors.model.ITypeAccessor"}) {
            try {
                return Class.forName(name);
            } catch (final ClassNotFoundException ignored) {
                // try the next candidate package
            }
        }
        throw new IllegalStateException("Cannot resolve the ITypeAccessor type");
    }
}
