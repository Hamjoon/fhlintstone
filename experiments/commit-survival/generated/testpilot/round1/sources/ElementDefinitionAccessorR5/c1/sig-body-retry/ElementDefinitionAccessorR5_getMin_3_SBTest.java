// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<Integer> getMin()
// @Override
//     public Optional<Integer> getMin() {
//         if (this.elementDefinition.hasMin()) {
//             return Optional.of(this.elementDefinition.getMin());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getMin_3_SBTest {

    @Test
    public void testGetMin() {
        // given
        ElementDefinition elementDefinition = new ElementDefinition();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // FIX: the constructor signature is (IAccessorCache, ElementDefinition),
        // therefore the arguments have to be passed in this order.
        ElementDefinitionAccessorR5 accessor =
                new ElementDefinitionAccessorR5(cache, elementDefinition);

        // when / then: no minimum is set -> Optional.empty()
        assertThat("getMin() must be empty while no minimum is defined",
                accessor.getMin(),
                Matchers.equalTo(Optional.<Integer>empty()));

        // given: a minimum is defined
        elementDefinition.setMin(3);

        // when / then: the defined minimum is returned
        assertThat("getMin() must return the defined minimum",
                accessor.getMin(),
                Matchers.equalTo(Optional.of(3)));
    }
}
