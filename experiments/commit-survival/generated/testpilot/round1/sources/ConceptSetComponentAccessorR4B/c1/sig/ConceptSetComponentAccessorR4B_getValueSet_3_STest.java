// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
public class ConceptSetComponentAccessorR4B_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        // The wrapped component carries no value sets at all, so the accessor
        // has nothing to translate into canonical type accessors.
        ConceptSetComponent component = Mockito.mock(ConceptSetComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(component, cache);

        // The accessor must always hand out a usable (never null) list ...
        assertNotNull("getValueSet() must never return null", accessor.getValueSet());

        // ... and for a component without value sets the resulting list is empty.
        assertThat(accessor.getValueSet(), Matchers.empty());
        assertEquals("An empty component yields an empty value set",
                0, accessor.getValueSet().size());

        // Repeated calls stay consistent (no state corruption through the cache).
        assertThat(accessor.getValueSet(), Matchers.is(Matchers.empty()));
    }
}
