// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.PropertyAccessorR4
// public String getDefinition()
public class PropertyAccessorR4_getDefinition_3_STest {

    @Test
    public void testGetDefinition() {
        // Build the accessor with a mocked cache so that no external state is required.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        PropertyAccessorR4 accessor = new PropertyAccessorR4(cache);

        // Exercise the method under test.
        String definition = accessor.getDefinition();

        // The definition must always be available (never null) ...
        assertThat(definition, Matchers.notNullValue());

        // ... and it must be stable/idempotent for repeated invocations.
        String definitionAgain = accessor.getDefinition();
        assertThat(definitionAgain, Matchers.is(definition));

        // Sanity check on the declared contract: the accessor stays usable afterwards.
        assertNotNull(accessor);
        assertEquals(definition, accessor.getDefinition());
    }
}
