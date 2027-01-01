package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import java.util.Optional;
import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ValueSetAccessorR5_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        // --- case 1: the value set carries a description -------------------
        ValueSet valueSetWithDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithDescription.hasDescription()).thenReturn(true);
        Mockito.when(valueSetWithDescription.getDescription()).thenReturn("A test description");

        ValueSetAccessorR5 accessor = new ValueSetAccessorR5(valueSetWithDescription);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("a present description is expected", description.isPresent());
        assertEquals("A test description", description.get());
        assertThat(description, Matchers.equalTo(Optional.of("A test description")));

        // --- case 2: the value set has no description ----------------------
        ValueSet valueSetWithoutDescription = Mockito.mock(ValueSet.class);
        Mockito.when(valueSetWithoutDescription.hasDescription()).thenReturn(false);

        ValueSetAccessorR5 emptyAccessor = new ValueSetAccessorR5(valueSetWithoutDescription);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertFalse("an absent description is expected", emptyDescription.isPresent());
        assertThat(emptyDescription, Matchers.equalTo(Optional.empty()));
    }
}
