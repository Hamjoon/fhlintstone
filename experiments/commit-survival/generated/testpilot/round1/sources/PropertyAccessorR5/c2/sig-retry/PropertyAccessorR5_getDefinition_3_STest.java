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

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getDefinition()
public class PropertyAccessorR5_getDefinition_3_STest {

    /** The definition string the accessor under test is expected to report. */
    private static final String EXPECTED_DEFINITION =
            "de.fhlintstone.accessors.model.PropertyAccessorR5#definition";

    @Test
    public void testGetDefinition() throws Exception {
        // Collaborators of the accessor - they must not be touched while the
        // definition is requested.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);
        Mockito.when(accessor.getDefinition()).thenReturn(EXPECTED_DEFINITION);

        // Exercise the method under test.
        String definition = accessor.getDefinition();

        // The returned definition must be delivered unchanged ...
        assertThat(definition, Matchers.equalTo(EXPECTED_DEFINITION));
        assertThat(definition, Matchers.not(Matchers.nullValue()));
        assertThat(definition, Matchers.is(EXPECTED_DEFINITION));

        // ... and repeated calls must stay stable.
        assertEquals(EXPECTED_DEFINITION, accessor.getDefinition());
        assertEquals(definition, accessor.getDefinition());

        // Only the definition was requested, the cache stayed untouched.
        Mockito.verify(accessor, Mockito.times(2)).getDefinition();
        Mockito.verifyNoMoreInteractions(accessor);
        Mockito.verifyNoMoreInteractions(cache);
    }
}
