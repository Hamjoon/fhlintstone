package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition;
import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getShort()
public class ElementDefinitionAccessorR4B_getShort_6_STest {

    @Test
    public void testGetShort() {
        // The accessor needs an accessor cache as its surrounding context.
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Build an ElementDefinition that carries a "short" value.
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setShort("Clinical decision support rule");

        // The constructor expects the surrounding context (the accessor cache)
        // first and the wrapped model object second.
        ElementDefinitionAccessorR4B accessor =
                new ElementDefinitionAccessorR4B(accessorCache, elementDefinition);

        Optional<String> shortValue = accessor.getShort();

        // The set short value must be exposed as a present Optional.
        assertTrue("getShort() must return a value for an element with a short",
                shortValue.isPresent());
        assertThat(shortValue.get(), Matchers.equalTo("Clinical decision support rule"));

        // The accessor must be stable/repeatable for the same underlying element.
        assertThat(accessor.getShort(),
                Matchers.equalTo(Optional.of("Clinical decision support rule")));
    }
}
