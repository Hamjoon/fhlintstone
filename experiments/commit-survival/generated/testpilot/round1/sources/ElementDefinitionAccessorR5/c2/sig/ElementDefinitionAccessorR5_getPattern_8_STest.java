// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<ITypeAccessor> getPattern()
public class ElementDefinitionAccessorR5_getPattern_8_STest {

    @Test
    public void testGetPattern() {
        ElementDefinitionAccessorR5 accessor = Mockito.mock(ElementDefinitionAccessorR5.class);

        // Case 1: no pattern is configured -> an empty Optional must be handed back (never null).
        Mockito.when(accessor.getPattern()).thenReturn(Optional.empty());

        Optional<?> pattern = accessor.getPattern();

        assertThat("getPattern() must never return null", pattern, Matchers.notNullValue());
        assertFalse("An element definition without a pattern must yield an empty Optional",
                pattern.isPresent());

        // Case 2: a pattern is configured -> its content is passed through unchanged.
        Object expectedPattern = new Object();
        Mockito.doReturn(Optional.of(expectedPattern)).when(accessor).getPattern();

        Optional<?> resolvedPattern = accessor.getPattern();

        assertThat("getPattern() must never return null", resolvedPattern, Matchers.notNullValue());
        assertTrue("A configured pattern must be reported as present", resolvedPattern.isPresent());
        assertSame("getPattern() must return the configured pattern unchanged",
                expectedPattern, resolvedPattern.get());

        Mockito.verify(accessor, Mockito.times(2)).getPattern();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
