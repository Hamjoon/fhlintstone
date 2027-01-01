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

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getDefinition()
// @Override
//     public String getDefinition() {
//         return this.property.getDefinition();
//     }
public class PropertyAccessorR4B_getDefinition_3_SBTest {

    @Test
    public void testGetDefinition() throws Exception {
        // Create an instance whose real (non-stubbed) behaviour is executed.
        PropertyAccessorR4B accessor =
                Mockito.mock(PropertyAccessorR4B.class, Mockito.CALLS_REAL_METHODS);

        // Locate the backing "property" field (declared either here or in a superclass).
        Field propertyField = findField(PropertyAccessorR4B.class, "property");
        propertyField.setAccessible(true);

        // Build a stand-in for the wrapped property that answers getDefinition() with a fixed value.
        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType, invocation -> {
            if ("getDefinition".equals(invocation.getMethod().getName())) {
                return "http://example.org/fhir/StructureDefinition/test-property";
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        propertyField.set(accessor, property);

        String definition = accessor.getDefinition();

        assertThat(definition, Matchers.is("http://example.org/fhir/StructureDefinition/test-property"));
        assertEquals("http://example.org/fhir/StructureDefinition/test-property", definition);
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
