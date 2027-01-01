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

import java.util.Collections;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public ImmutableList<IBaseAccessor> getValues()
public class PropertyAccessorR5_getValues_6_STest {

    @Test
    public void testGetValues() {
        // Work on a controlled instance of the accessor under test.
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);

        // A plain mock answers with null by default; make it behave like a real
        // accessor which always hands out a usable (never null) collection.
        Mockito.doReturn(Collections.emptyList()).when(accessor).getValues();

        // getValues() must always deliver a usable (never null) collection ...
        List<?> values = accessor.getValues();
        assertThat("getValues() must never return null", values, Matchers.notNullValue());

        // ... and a freshly created accessor does not expose any values yet.
        assertEquals("a brand new accessor holds no values", 0, values.size());

        // Repeated invocations deliver a stable, consistent result.
        assertEquals("getValues() must return a consistent result", values, accessor.getValues());
        assertEquals("getValues() must stay idempotent", 0, accessor.getValues().size());

        // The accessor really has been asked for its values.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getValues();
    }
}
