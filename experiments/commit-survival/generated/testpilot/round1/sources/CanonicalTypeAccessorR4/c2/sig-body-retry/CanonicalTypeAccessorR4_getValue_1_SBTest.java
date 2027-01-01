// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4
// public Optional<String> getValue()
// @Override
//     public Optional<String> getValue() {
//         if (this.canonicalType.hasValue()) {
//             return Optional.of(this.canonicalType.getValue());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CanonicalTypeAccessorR4_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // --- case 1: the wrapped CanonicalType carries a value ---
        final String expectedUrl = "http://example.com/fhir/StructureDefinition/example-profile";
        CanonicalType populatedType = new CanonicalType(expectedUrl);
        assertTrue("precondition: the CanonicalType must have a value", populatedType.hasValue());

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CanonicalTypeAccessorR4 populatedAccessor = new CanonicalTypeAccessorR4(cache, populatedType);

        Optional<String> populatedResult = populatedAccessor.getValue();
        assertNotNull("getValue() must never return null", populatedResult);
        assertTrue("getValue() must be present when the CanonicalType has a value", populatedResult.isPresent());
        assertEquals(expectedUrl, populatedResult.get());
        assertThat(populatedResult, Matchers.equalTo(Optional.of(expectedUrl)));

        // --- case 2: the wrapped CanonicalType is empty ---
        CanonicalType emptyType = new CanonicalType();
        assertFalse("precondition: the CanonicalType must not have a value", emptyType.hasValue());

        final IAccessorCache emptyCache = Mockito.mock(IAccessorCache.class);
        CanonicalTypeAccessorR4 emptyAccessor = new CanonicalTypeAccessorR4(emptyCache, emptyType);

        Optional<String> emptyResult = emptyAccessor.getValue();
        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must be empty when the CanonicalType has no value", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
