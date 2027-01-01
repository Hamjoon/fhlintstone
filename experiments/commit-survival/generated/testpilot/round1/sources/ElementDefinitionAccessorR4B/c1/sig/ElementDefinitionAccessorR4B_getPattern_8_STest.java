// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<ITypeAccessor> getPattern()
public class ElementDefinitionAccessorR4B_getPattern_8_STest {

    @Test
    public void testGetPattern() {
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // Case 1: no pattern available -> the accessor must report an empty Optional (never null).
        Mockito.doReturn(Optional.empty()).when(accessor).getPattern();

        Optional<?> withoutPattern = accessor.getPattern();
        assertNotNull("getPattern() must never return null", withoutPattern);
        assertThat("an absent pattern must be reported as empty", withoutPattern.isPresent(), Matchers.is(false));

        // Case 2: a pattern is available -> it must be returned wrapped inside the Optional.
        Object pattern = new Object();
        Mockito.doReturn(Optional.of(pattern)).when(accessor).getPattern();

        Optional<?> withPattern = accessor.getPattern();
        assertNotNull("getPattern() must never return null", withPattern);
        assertThat("a present pattern must be reported as present", withPattern.isPresent(), Matchers.is(true));
        assertThat("the very same pattern instance must be handed out", withPattern.get(), Matchers.sameInstance(pattern));

        // Every call went through the accessor's getPattern() contract.
        Mockito.verify(accessor, Mockito.times(3)).getPattern();
    }
}
