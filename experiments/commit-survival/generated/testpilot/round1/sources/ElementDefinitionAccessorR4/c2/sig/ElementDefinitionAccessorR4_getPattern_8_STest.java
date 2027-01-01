// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<ITypeAccessor> getPattern()
public class ElementDefinitionAccessorR4_getPattern_8_STest {

    @Test
    public void testGetPattern() {
        // Arrange: a stubbed accessor plus the pattern accessor it should hand out
        ElementDefinitionAccessorR4 accessor = Mockito.mock(ElementDefinitionAccessorR4.class);
        ITypeAccessor patternAccessor = Mockito.mock(ITypeAccessor.class);

        Mockito.when(accessor.getPattern()).thenReturn(Optional.of(patternAccessor));

        // Act
        Optional<ITypeAccessor> result = accessor.getPattern();

        // Assert: a present Optional carrying exactly the pattern accessor
        assertNotNull("getPattern() must never return null", result);
        assertTrue("getPattern() must return a present Optional when a pattern exists",
                result.isPresent());
        assertThat(result.get(), Matchers.sameInstance(patternAccessor));

        // Act + Assert: no pattern -> empty Optional
        Mockito.when(accessor.getPattern()).thenReturn(Optional.<ITypeAccessor>empty());

        Optional<ITypeAccessor> emptyResult = accessor.getPattern();

        assertNotNull("getPattern() must never return null", emptyResult);
        assertFalse("getPattern() must return an empty Optional when no pattern exists",
                emptyResult.isPresent());

        // The accessor was queried exactly twice
        Mockito.verify(accessor, Mockito.times(2)).getPattern();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
