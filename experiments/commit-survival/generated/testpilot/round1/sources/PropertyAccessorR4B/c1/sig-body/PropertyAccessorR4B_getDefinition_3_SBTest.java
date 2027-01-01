// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getDefinition()
// @Override
//     public String getDefinition() {
//         return this.property.getDefinition();
//     }
public class PropertyAccessorR4B_getDefinition_3_SBTest {

    private static final String EXPECTED_DEFINITION = "Definition of the tested property.";

    @Test
    public void testGetDefinition() throws Exception {
        // Create an instance without running a constructor so that the internal
        // state ("property") can be filled with a controlled test double.
        PropertyAccessorR4B accessor =
                Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // Locate the internal field that holds the wrapped property.
        Field propertyField = findField(PropertyAccessorR4B.class, "property");
        propertyField.setAccessible(true);

        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);

        // Stub the delegated call: property.getDefinition() -> EXPECTED_DEFINITION
        Method propertyGetDefinition = propertyType.getMethod("getDefinition");
        Mockito.when(propertyGetDefinition.invoke(property)).thenReturn(EXPECTED_DEFINITION);

        propertyField.set(accessor, property);

        // Exercise the method under test.
        String definition = accessor.getDefinition();

        // The accessor must simply forward the definition of its wrapped property.
        assertNotNull("getDefinition() must not return null", definition);
        assertThat(definition, Matchers.equalTo(EXPECTED_DEFINITION));
        assertEquals(EXPECTED_DEFINITION, definition);
    }

    /**
     * Searches the given field in the class itself and in all of its super classes.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next super class
            }
        }
        throw new NoSuchFieldException("No field '" + name + "' found in " + type.getName());
    }
}
