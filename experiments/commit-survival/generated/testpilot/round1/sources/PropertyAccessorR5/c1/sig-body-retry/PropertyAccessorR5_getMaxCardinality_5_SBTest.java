// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests {@link PropertyAccessorR5#getMaxCardinality()}.
 *
 * <p>The method under test is a pure delegation:
 * <pre>
 *     &#64;Override
 *     public int getMaxCardinality() {
 *         return this.property.getMaxCardinality();
 *     }
 * </pre>
 * Therefore the test supplies a mocked {@code property} collaborator whose
 * {@code getMaxCardinality()} returns a known value and verifies that the very
 * same value is handed out by the accessor.
 */
public class PropertyAccessorR5_getMaxCardinality_5_SBTest {

    /** Value the mocked property reports as its maximum cardinality. */
    private static final int MAX_CARDINALITY = 5;

    @Test
    public void testGetMaxCardinality() throws Exception {
        // The accessor delegates to its 'property' collaborator.
        Class<?> propertyType = propertyType();
        assertNotNull("PropertyAccessorR5 is expected to hold a 'property' collaborator.", propertyType);

        Object property = Mockito.mock(propertyType);
        Method propertyMaxCardinality = propertyType.getMethod("getMaxCardinality");

        // Stub property.getMaxCardinality() so that it reports MAX_CARDINALITY.
        // NOTE: the stubbed method has to be invoked on the 'when(...)' proxy,
        // otherwise nothing is stubbed and the mock returns the default value 0.
        Mockito.doReturn(MAX_CARDINALITY).when(property).getMaxCardinality();
        assertThat((Integer) propertyMaxCardinality.invoke(property), Matchers.is(MAX_CARDINALITY));

        // Build the accessor around the mocked property.
        PropertyAccessorR5 accessor = newAccessorWith(property);
        assertNotNull("Could not create a PropertyAccessorR5 around the property.", accessor);

        // Exercise the method under test.
        int actual = accessor.getMaxCardinality();

        assertThat(actual, Matchers.is(MAX_CARDINALITY));

        // The reported value must really stem from the underlying property.
        propertyMaxCardinality.invoke(Mockito.verify(property, Mockito.atLeast(1)));
    }

    /** Resolves the declared type of the {@code property} field of the class under test. */
    private static Class<?> propertyType() {
        for (Class<?> type = PropertyAccessorR5.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if ("property".equals(field.getName())) {
                    return field.getType();
                }
            }
        }
        return null;
    }

    /** Creates a {@link PropertyAccessorR5} instance that works with the given property. */
    private static PropertyAccessorR5 newAccessorWith(Object property) throws Exception {
        // Preferred: use the public constructor that accepts the property.
        for (Constructor<?> constructor : PropertyAccessorR5.class.getConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isAssignableFrom(property.getClass())) {
                constructor.setAccessible(true);
                return (PropertyAccessorR5) constructor.newInstance(property);
            }
        }

        // Fallback: instantiate without running a constructor and inject the property.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        Field field = declaredField("property");
        field.setAccessible(true);
        field.set(accessor, property);
        return accessor;
    }

    /** Looks up a declared field somewhere in the class hierarchy. */
    private static Field declaredField(String name) {
        for (Class<?> type = PropertyAccessorR5.class; type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // continue with the next level of the hierarchy
            }
        }
        throw new IllegalStateException("PropertyAccessorR5 has no field named '" + name + "'");
    }
}
