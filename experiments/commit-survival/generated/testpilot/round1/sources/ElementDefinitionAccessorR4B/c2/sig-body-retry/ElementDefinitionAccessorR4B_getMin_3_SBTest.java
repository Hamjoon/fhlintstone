// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<Integer> getMin()
// @Override
//     public Optional<Integer> getMin() {
//         if (this.elementDefinition.hasMin()) {
//             return Optional.of(this.elementDefinition.getMin());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getMin_3_SBTest {

    @Test
    public void testGetMin() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the underlying ElementDefinition carries a min value ---
        ElementDefinition withMin = new ElementDefinition();
        withMin.setMin(3);

        // NOTE: the constructor expects the cache first and the ElementDefinition second
        ElementDefinitionAccessorR4B accessor = new ElementDefinitionAccessorR4B(cache, withMin);

        Optional<Integer> result = accessor.getMin();

        assertNotNull("getMin() must never return null", result);
        assertTrue("getMin() must be present when the element defines a min", result.isPresent());
        assertEquals(Integer.valueOf(3), result.get());
        assertThat(accessor.getMin(), Matchers.equalTo(Optional.of(3)));

        // --- case 2: the underlying ElementDefinition has no min value ---
        ElementDefinition withoutMin = new ElementDefinition();
        assertFalse("precondition: no min set", withoutMin.hasMin());

        ElementDefinitionAccessorR4B emptyAccessor = new ElementDefinitionAccessorR4B(cache, withoutMin);

        Optional<Integer> emptyResult = emptyAccessor.getMin();

        assertNotNull("getMin() must never return null", emptyResult);
        assertFalse("getMin() must be empty when the element defines no min", emptyResult.isPresent());
        assertThat(emptyAccessor.getMin(), Matchers.equalTo(Optional.<Integer>empty()));
    }
}
