// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getDescription()
public class ValueSetAccessorR5_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // given - a value set carrying a description
        String expectedDescription = "Codes for the administrative female gender";
        ValueSet valueSet = new ValueSet();
        valueSet.setDescription(expectedDescription);

        // when
        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(valueSet);
        Optional<String> description = accessor.getDescription();

        // then - the description is wrapped in an Optional and passed through unchanged
        assertNotNull("getDescription() must never return null", description);
        assertTrue("the description must be present", description.isPresent());
        assertEquals(expectedDescription, description.get());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));

        // and - a value set without a description yields an empty Optional
        ValueSetAccessorR5 emptyAccessor = new ValueSetAccessorR5(new ValueSet());
        Optional<String> missingDescription = emptyAccessor.getDescription();
        assertNotNull("getDescription() must never return null", missingDescription);
        assertFalse("a value set without description must result in an empty Optional",
                missingDescription.isPresent());
        assertThat(missingDescription, Matchers.equalTo(Optional.empty()));
    }
}
