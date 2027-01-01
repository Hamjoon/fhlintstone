package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getDescription()
public class StructureDefinitionAccessorR4B_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        final String expectedDescription = "Logical model of a human patient, as used in numerous examples.";

        StructureDefinitionAccessorR4B accessor = Mockito.mock(StructureDefinitionAccessorR4B.class);

        // a structure definition that carries a description
        Mockito.when(accessor.getDescription()).thenReturn(Optional.of(expectedDescription));

        Optional<String> result = accessor.getDescription();

        // the accessor must never return null, but always an Optional
        assertThat(result, Matchers.notNullValue());
        assertThat(result, Matchers.instanceOf(Optional.class));

        // the returned value must be the description of the structure definition
        assertTrue("description should be present", result.isPresent());
        assertEquals(expectedDescription, result.get());
        assertThat(result.get(), Matchers.equalTo(expectedDescription));

        // the first call has been made exactly once
        Mockito.verify(accessor, Mockito.times(1)).getDescription();

        // a structure definition without a description yields an empty Optional
        Mockito.reset(accessor);
        Mockito.when(accessor.getDescription()).thenReturn(Optional.empty());

        Optional<String> emptyResult = accessor.getDescription();

        assertThat(emptyResult, Matchers.notNullValue());
        assertFalse("no description available", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.empty()));

        // after the reset only the second call is counted
        Mockito.verify(accessor, Mockito.times(1)).getDescription();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
