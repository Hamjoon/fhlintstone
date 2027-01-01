// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR4B
// public Optional<String> getDescription()
public class ValueSetAccessorR4B_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // The accessor needs a cache to resolve/reuse related resources.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the ValueSet carries a description -------------------
        org.hl7.fhir.r4b.model.ValueSet valueSet = new org.hl7.fhir.r4b.model.ValueSet();
        valueSet.setId("test-value-set");
        valueSet.setDescription("Concepts selected from SNOMED CT");

        ValueSetAccessorR4B accessor = new ValueSetAccessorR4B(cache, valueSet);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("description must be present when the element is set", description.isPresent());
        assertThat(description.get(), Matchers.is("Concepts selected from SNOMED CT"));

        // --- case 2: no description is set -> empty Optional --------------
        org.hl7.fhir.r4b.model.ValueSet emptyValueSet = new org.hl7.fhir.r4b.model.ValueSet();
        emptyValueSet.setId("empty-value-set");

        ValueSetAccessorR4B emptyAccessor = new ValueSetAccessorR4B(cache, emptyValueSet);

        Optional<String> missingDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", missingDescription);
        assertFalse("description must be empty when the element is not set",
                missingDescription.isPresent());
        assertThat(missingDescription, Matchers.equalTo(Optional.<String>empty()));
    }
}
