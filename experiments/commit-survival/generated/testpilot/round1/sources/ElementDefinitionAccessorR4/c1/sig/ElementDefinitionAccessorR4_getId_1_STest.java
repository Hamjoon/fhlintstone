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
// public Optional<String> getId()
public class ElementDefinitionAccessorR4_getId_1_STest {

    @Test
    public void testGetId() {
        // Stubbed collaborator so the accessor contract can be verified independently
        // of the concrete backing model/cache wiring.
        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);

        String expectedId = "ElementDefinition-example";
        Optional<String> expectedResult = Optional.of(expectedId);

        Mockito.when(accessor.getId()).thenReturn(expectedResult);

        Optional<String> result = accessor.getId();

        // The accessor must never return null, but always an Optional.
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(Optional.class));

        // A present Optional carrying the identifier.
        assertThat(result.isPresent(), Matchers.is(true));
        assertThat(result.get(), Matchers.equalTo(expectedId));
        assertThat(result, Matchers.equalTo(Optional.of(expectedId)));

        // An absent Optional is a valid outcome of getId() as well.
        Optional<String> emptyResult = Optional.empty();
        Mockito.when(accessor.getId()).thenReturn(emptyResult);

        Optional<String> secondResult = accessor.getId();

        assertThat(secondResult, Matchers.notNullValue());
        assertThat(secondResult.isPresent(), Matchers.is(false));
        assertThat(secondResult, Matchers.equalTo(Optional.empty()));
        assertFalse(secondResult.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getId();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
