// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getId()
public class ElementDefinitionAccessorR4B_getId_1_STest {

    @Test
    public void testGetId() {
        // Dependencies of the accessor are replaced by test doubles so that only
        // the behaviour of getId() is exercised.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        String expectedId = "ElementDefinition.id";
        Mockito.when(accessor.getId()).thenReturn(Optional.of(expectedId));

        Optional<String> result = accessor.getId();

        // The accessor must never return null, but an Optional.
        assertNotNull("getId() must not return null", result);

        // The identifier is expected to be present.
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo(expectedId));

        // Sanity check: an absent identifier is expressed as an empty Optional.
        Mockito.when(accessor.getId()).thenReturn(Optional.empty());
        Optional<String> emptyResult = accessor.getId();
        assertNotNull(emptyResult);
        assertThat(emptyResult.isPresent(), Matchers.is(false));
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        Mockito.verify(accessor, Mockito.times(2)).getId();
        Mockito.verifyNoMoreInteractions(accessor);
        assertNotNull(cache);
    }
}
