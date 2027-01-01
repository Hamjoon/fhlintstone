// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5
// public Optional<String> getValue()
// @Override
//     public Optional<String> getValue() {
//         if (this.filter.hasValue()) {
//             return Optional.of(this.filter.getValue());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetFilterComponentAccessorR5_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        final String expectedValue = "urn:oid:2.16.840.1.113883.2.4.3.3.6.1";

        // --- case 1: the wrapped filter does carry a value -------------------
        ConceptSetFilterComponent presentFilter = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(presentFilter.hasValue()).thenReturn(true);
        Mockito.when(presentFilter.getValue()).thenReturn(expectedValue);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetFilterComponentAccessorR5 presentAccessor =
                new ConceptSetFilterComponentAccessorR5(presentFilter, cache);

        Optional<String> result = presentAccessor.getValue();

        assertNotNull("getValue() must never return null", result);
        assertTrue("getValue() must be present when the filter has a value", result.isPresent());
        assertEquals(expectedValue, result.get());
        assertThat(result, Matchers.is(Matchers.equalTo(Optional.of(expectedValue))));

        // --- case 2: the wrapped filter carries no value --------------------
        ConceptSetFilterComponent emptyFilter = Mockito.mock(ConceptSetFilterComponent.class);
        Mockito.when(emptyFilter.hasValue()).thenReturn(false);

        ConceptSetFilterComponentAccessorR5 emptyAccessor =
                new ConceptSetFilterComponentAccessorR5(emptyFilter, cache);

        Optional<String> emptyResult = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must be empty when the filter has no value", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.is(Matchers.equalTo(Optional.<String>empty())));
    }
}
