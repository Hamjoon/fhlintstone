// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests {@link PropertyAccessorR5#getMinCardinality()}.
 *
 * <p>The implementation under test simply forwards the call to the wrapped
 * property ({@code return this.property.getMinCardinality();}), therefore the
 * test supplies a mocked property that reports a known (non default) minimum
 * cardinality and verifies that the very same value is handed out by the
 * accessor.</p>
 */
public class PropertyAccessorR5_getMinCardinality_4_SBTest {

    /** Minimum cardinality reported by the mocked property. */
    private static final int MIN_CARDINALITY = 3;

    @Test
    public void testGetMinCardinality() throws Exception {
        // The accessor keeps the wrapped property in the field "property".
        Field propertyField = findField(PropertyAccessorR5.class, "property");
        Class<?> propertyType = propertyField.getType();

        // A stand-in for the wrapped property.
        Object property = mock(propertyType);
        Method getMinCardinality = findNoArgMethod(propertyType, "getMinCardinality");

        // Execute the call once on the mock so that it can be stubbed.
        Object defaultValue = getMinCardinality.invoke(property);
        when(defaultValue).thenReturn(MIN_CARDINALITY);

        PropertyAccessorR5 accessor = newAccessorWithProperty(property, propertyField);

        // The accessor must delegate to the wrapped property.
        assertEquals(MIN_CARDINALITY, accessor.getMinCardinality());
    }

    /**
     * Creates an accessor holding the given property: either through a matching
     * constructor or - if no constructor can be used - by instantiating the
     * accessor without calling a constructor and injecting the field.
     */
    private static PropertyAccessorR5 newAccessorWithProperty(Object property, Field propertyField)
            throws Exception {
        for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(property)) {
                try {
                    constructor.setAccessible(true);
                    return (PropertyAccessorR5) constructor.newInstance(property);
                } catch (RuntimeException | Error error) {
                    // fall back to field injection below
                } catch (Exception ignored) {
                    // fall back to field injection below
                }
            }
        }

        PropertyAccessorR5 accessor = mock(PropertyAccessorR5.class, CALLS_REAL_METHODS);
        propertyField.setAccessible(true);
        propertyField.set(accessor, property);
        return accessor;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // look in the next level of the hierarchy
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Method findNoArgMethod(Class<?> type, String name) throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // look in the next level of the hierarchy
            }
        }
        throw new NoSuchMethodException(name);
    }
}
