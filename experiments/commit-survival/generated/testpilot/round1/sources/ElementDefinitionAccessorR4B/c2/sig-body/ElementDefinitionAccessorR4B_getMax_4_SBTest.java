// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getMax()
// @Override
//     public Optional<String> getMax() {
//         if (this.elementDefinition.hasMax()) {
//             return Optional.of(this.elementDefinition.getMax());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getMax_4_SBTest {

    @Test
    public void testGetMax() {
        // given an element definition without a "max" value and a (mocked) accessor cache
        ElementDefinition elementDefinition = new ElementDefinition();
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(elementDefinition, accessorCache);

        // when no max is defined, an empty Optional is expected
        Optional<String> maxWithoutValue = accessor.getMax();
        assertThat(maxWithoutValue, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(maxWithoutValue.isPresent());

        // given a max cardinality is set on the wrapped element definition
        elementDefinition.setMax("0..*");

        // then the accessor returns the max value of the wrapped element definition
        Optional<String> maxWithValue = accessor.getMax();
        assertThat(maxWithValue, Matchers.equalTo(Optional.of("0..*")));
        assertTrue(maxWithValue.isPresent());
        assertEquals("0..*", maxWithValue.get());

        // and the accessor keeps returning the current value of the wrapped element definition
        elementDefinition.setMax("1..1");
        assertThat(accessor.getMax(), Matchers.equalTo(Optional.of("1..1")));
    }
}
