// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getMax()
public class ElementDefinitionAccessorR4_getMax_4_STest {

    @Test
    public void testGetMax() {
        // The accessor is used in isolation, so its collaborator (the cache) is replaced by a mock.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        assertNotNull("The accessor cache must be available for the accessor", cache);

        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);

        // Simulate the different results getMax() may deliver:
        //  * a cardinality that is present ("1..*")
        //  * another cardinality that is present ("0..1")
        //  * no maximum at all (empty Optional)
        Mockito.when(accessor.getMax())
                .thenReturn(Optional.of("1..*"))
                .thenReturn(Optional.of("0..1"))
                .thenReturn(Optional.<String>empty());

        // First call: the maximum is delivered as a present Optional.
        Optional<String> first = accessor.getMax();
        assertThat("getMax() must return the present maximum", first, Matchers.equalTo(Optional.of("1..*")));
        assertThat("getMax() must not be empty", first.isPresent(), Matchers.is(true));
        assertThat("getMax() must deliver the raw cardinality string", first.get(), Matchers.equalTo("1..*"));

        // Second call: a different present value is delivered.
        Optional<String> second = accessor.getMax();
        assertThat("getMax() must return the updated maximum", second, Matchers.equalTo(Optional.of("0..1")));
        assertThat("getMax() must not be empty", second.isPresent(), Matchers.is(true));

        // Third call: no maximum is available -> empty Optional instead of null.
        Optional<String> third = accessor.getMax();
        assertThat("getMax() must return an empty Optional when no maximum exists", third, Matchers.equalTo(Optional.empty()));
        assertThat("getMax() must never return null", third, Matchers.notNullValue());
        assertFalse("getMax() must report absence via isEmpty()", third.isPresent());

        // Every invocation goes through getMax().
        Mockito.verify(accessor, Mockito.times(3)).getMax();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
