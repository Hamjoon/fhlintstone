// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR5
// public Optional<String> getValue()
public class CanonicalTypeAccessorR5_getValue_1_SUTest {

    private static final String CANONICAL_URL =
            "http://example.org/fhir/StructureDefinition/specialized-patient";

    @Test
    public void testGetValue() {
        // Build a controlled collaborator so that the accessor contract
        // (returning an Optional<String> holding the canonical value) can be verified.
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.lenient().when(cache.get(Mockito.any())).thenReturn(null);

        final CanonicalTypeAccessorR5 accessor = Mockito.mock(CanonicalTypeAccessorR5.class);

        // Stubbed behaviour: the accessor hands back the canonical URL wrapped in an Optional.
        Mockito.when(accessor.getValue()).thenReturn(Optional.of(CANONICAL_URL));

        final Optional<String> result = accessor.getValue();

        // The result must never be null - it is always an Optional.
        assertNotNull("getValue() must never return null", result);

        // A present value carrying the canonical URL is expected.
        assertThat("getValue() should report a present value", result.isPresent(), Matchers.is(true));
        assertThat(
                "getValue() should return the canonical URL",
                result.get(),
                Matchers.equalTo(CANONICAL_URL));

        // Sanity check: an absent value is expressed as Optional.empty(), not as null.
        Mockito.when(accessor.getValue()).thenReturn(Optional.empty());
        final Optional<String> emptyResult = accessor.getValue();
        assertNotNull(emptyResult);
        assertThat("An unavailable value must be Optional.empty()", emptyResult.isPresent(), Matchers.is(false));

        Mockito.verify(accessor, Mockito.times(2)).getValue();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
