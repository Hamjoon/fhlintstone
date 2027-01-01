// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<Boolean> isRequired()
public class ElementDefinitionBindingComponentAccessorR4_isRequired_1_STest {

    @Test
    public void testIsRequired() {
        // given: an (empty) binding component of an ElementDefinition together with a stubbed accessor cache
        ElementDefinition.BindingComponent bindingComponent = new ElementDefinition.BindingComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // when: the accessor is created and the queried property is read
        ElementDefinitionBindingComponentAccessorR4 accessor =
                new ElementDefinitionBindingComponentAccessorR4(bindingComponent, cache);

        Optional<Boolean> isRequired = accessor.isRequired();

        // then: the accessor always delivers an Optional result (never null) ...
        assertNotNull("isRequired() must return an Optional, even if no information is available", isRequired);
        assertThat(isRequired, Matchers.instanceOf(Optional.class));

        // ... and repeated evaluations stay consistent (the cached value is not corrupted)
        Optional<Boolean> isRequiredAgain = accessor.isRequired();
        assertEquals("isRequired() must return a stable result", isRequired, isRequiredAgain);

        // any delivered value has to be a plain Boolean statement
        if (isRequired.isPresent()) {
            assertTrue(isRequired.get() instanceof Boolean);
        }
    }
}
