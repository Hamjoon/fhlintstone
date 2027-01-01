// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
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

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public int getMinCardinality()
// @Override
//     public int getMinCardinality() {
//         return this.property.getMinCardinality();
//     }
public class PropertyAccessorR4B_getMinCardinality_4_SBTest {

    /**
     * Tests that {@link PropertyAccessorR4B#getMinCardinality()} simply forwards the
     * call to the wrapped property and returns its minimum cardinality unchanged.
     */
    @Test
    public void testGetMinCardinality() throws Exception {
        final int expectedMinCardinality = 3;

        // 1) Locate the delegate ("property") that getMinCardinality() forwards to.
        Field propertyField = findField(PropertyAccessorR4B.class, "property");
        assertNotNull("PropertyAccessorR4B is expected to hold a 'property' delegate", propertyField);
        propertyField.setAccessible(true);
        Class<?> propertyType = propertyField.getType();

        // 2) Build a stub of the delegate which reports a known minimum cardinality.
        Object property = Mockito.mock(propertyType);
        Method getMinCardinalityOfProperty = propertyType.getMethod("getMinCardinality");
        Mockito.when(getMinCardinalityOfProperty.invoke(property)).thenReturn(expectedMinCardinality);

        // 3) Create the accessor under test and make sure it delegates to our stub.
        PropertyAccessorR4B accessor = createAccessor(propertyType, property);
        try {
            propertyField.set(accessor, property);
        } catch (RuntimeException | ReflectiveOperationException ignored) {
            // the constructor already injected the delegate - nothing to do
        }

        // 4) Act & act
        int actualMinCardinality = accessor.getMinCardinality();

        // 5) Assert
        assertThat("getMinCardinality() must return the cardinality of the wrapped property",
                actualMinCardinality, Matchers.equalTo(expectedMinCardinality));
        assertEquals(expectedMinCardinality, accessor.getMinCardinality());
    }

    private static PropertyAccessorR4B createAccessor(Class<?> propertyType, Object property) {
        for (Constructor<?> candidate : PropertyAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(propertyType)) {
                try {
                    candidate.setAccessible(true);
                    return (PropertyAccessorR4B) candidate.newInstance(property);
                } catch (ReflectiveOperationException ignored) {
                    // fall back to instantiation without constructor call
                }
            }
        }
        return Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next super class
            }
        }
        return null;
    }
}
