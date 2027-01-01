package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.valueSet.hasDescription()) {
//             return Optional.of(this.valueSet.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR5_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        // --- case 1: the value set carries a description -------------------
        ValueSet valueSetWithDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithDescription.hasDescription()).thenReturn(true);
        Mockito.when(valueSetWithDescription.getDescription()).thenReturn("A short value set description");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(valueSetWithDescription);

        Optional<String> description = accessor.getDescription();

        assertTrue("description should be present", description.isPresent());
        assertEquals("A short value set description", description.get());
        assertThat(description, is(equalTo(Optional.of("A short value set description"))));

        // --- case 2: the value set has no description ----------------------
        ValueSet valueSetWithoutDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithoutDescription.hasDescription()).thenReturn(false);

        ValueSetAccessorR5 emptyAccessor = new ValueSetAccessorR5(valueSetWithoutDescription);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertFalse("description should be absent", emptyDescription.isPresent());
        assertThat(emptyDescription, is(equalTo(Optional.<String>empty())));

        // the accessor must never read the description itself when none exists
        Mockito.verify(valueSetWithoutDescription, Mockito.never()).getDescription();
    }
}
