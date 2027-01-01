// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class PropertyAccessorR5_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        final String expectedName = "Extension.extension:colorAbsent";

        // Create the accessor without executing its constructor - that way no
        // collaborators have to be supplied - while keeping the real
        // implementation of getName() active.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class, Mockito.CALLS_REAL_METHODS);

        // getName() only forwards to the wrapped property
        // ("return this.property.getName();"), therefore that field has to be
        // populated before the method under test is exercised.
        Field propertyField = null;
        for (Class<?> type = PropertyAccessorR5.class; type != null && propertyField == null; type = type.getSuperclass()) {
            try {
                propertyField = type.getDeclaredField("property");
            } catch (NoSuchFieldException ignored) {
                // continue with the next entry of the class hierarchy
            }
        }
        assertNotNull("PropertyAccessorR5 is expected to provide a 'property'", propertyField);
        propertyField.setAccessible(true);
        propertyField.set(accessor, Mockito.mock(propertyField.getType(), invocation -> expectedName));

        // exercise the method under test
        String name = accessor.getName();

        // the name of the wrapped property has to be returned unchanged
        assertThat(name, Matchers.equalTo(expectedName));
        assertThat("getName() should deliver a stable result", name, Matchers.equalTo(accessor.getName()));
    }
}
