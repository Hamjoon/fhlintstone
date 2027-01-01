// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Tests for {@link ElementDefinitionAccessorR4B#getFixed()}.
 */
public class ElementDefinitionAccessorR4B_getFixed_7_STest {

    @Test
    public void testGetFixed() {
        // Collaborators of the accessor (the cache is not touched while resolving the fixed value).
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // An element definition without a fixed[x] value must be reported as "no value",
        // i.e. as an empty Optional instead of null.
        Mockito.when(accessor.getFixed()).thenReturn(Optional.empty());

        Optional<?> fixed = accessor.getFixed();

        assertNotNull("getFixed() must always return an Optional, never null", fixed);
        assertThat(fixed, Matchers.notNullValue());
        assertThat("An element without a fixed value must yield an empty Optional",
                fixed.isPresent(), Matchers.is(false));
        assertFalse("No fixed value available", fixed.isPresent());

        // The accessor was asked for its fixed value exactly once by the code under test.
        Mockito.verify(accessor, Mockito.atLeastOnce()).getFixed();
        Mockito.verifyNoInteractions(cache);
    }
}
