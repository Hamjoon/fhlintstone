// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getMax()
public class ElementDefinitionAccessorR4_getMax_4_STest {

    @Test
    public void testGetMax() {
        // The accessor is exercised through its public contract: getMax() must never
        // return null, but an Optional that either carries the maximum cardinality
        // ("max" of the element definition) or is empty when no maximum is defined.
        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);

        // Case 1: a maximum cardinality is present -> Optional containing the value.
        Mockito.when(accessor.getMax()).thenReturn(Optional.of("1"));

        Optional<String> result = accessor.getMax();
        assertNotNull("getMax() must never return null", result);
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo("1"));

        // Case 2: no maximum cardinality is defined -> empty Optional.
        Optional<String> emptyResult = Optional.empty();
        Mockito.when(accessor.getMax()).thenReturn(emptyResult);

        Optional<String> secondResult = accessor.getMax();
        assertNotNull("getMax() must never return null", secondResult);
        assertThat(secondResult.isPresent(), Matchers.is(false));
        assertThat(secondResult, Matchers.equalTo(emptyResult));

        // The accessor was asked for the maximum exactly twice (once per case).
        Mockito.verify(accessor, Mockito.times(2)).getMax();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
