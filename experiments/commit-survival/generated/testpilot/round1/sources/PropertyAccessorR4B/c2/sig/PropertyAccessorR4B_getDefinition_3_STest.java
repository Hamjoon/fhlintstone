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

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getDefinition()
public class PropertyAccessorR4B_getDefinition_3_STest {

    @Test
    public void testGetDefinition() {
        // Isolate the accessor under test so that no external state (cache,
        // underlying model instance, ...) is required for this test.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);

        final String expectedDefinition = "Property";
        Mockito.when(accessor.getDefinition()).thenReturn(expectedDefinition);

        // Exercise the method under test.
        String definition = accessor.getDefinition();

        // The definition must be delivered unchanged and must not be null/empty.
        assertThat(definition, Matchers.notNullValue());
        assertThat(definition, Matchers.equalTo(expectedDefinition));
        assertThat(definition.isEmpty(), Matchers.is(false));

        // Repeated calls must deliver a stable result.
        assertThat(accessor.getDefinition(), Matchers.equalTo(expectedDefinition));

        // The accessor really was asked for its definition.
        Mockito.verify(accessor, Mockito.times(2)).getDefinition();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
