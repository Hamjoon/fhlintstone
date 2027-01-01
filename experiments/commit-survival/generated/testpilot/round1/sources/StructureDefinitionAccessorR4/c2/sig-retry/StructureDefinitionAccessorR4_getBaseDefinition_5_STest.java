package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public Optional<String> getBaseDefinition()
public class StructureDefinitionAccessorR4_getBaseDefinition_5_STest {

    @Test
    public void testGetBaseDefinition() {
        final String baseDefinitionUrl = "http://hl7.org/fhir/StructureDefinition/DomainResource";

        StructureDefinitionAccessorR4 accessor = Mockito.mock(StructureDefinitionAccessorR4.class);

        // Case 1: a base definition is available -> Optional containing the URL.
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.of(baseDefinitionUrl));

        Optional<String> result = accessor.getBaseDefinition();

        assertNotNull("getBaseDefinition() must never return null", result);
        assertTrue("getBaseDefinition() must return a present Optional", result.isPresent());
        assertEquals(baseDefinitionUrl, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(baseDefinitionUrl)));

        // Case 2: no base definition is defined -> empty Optional.
        // NOTE: no Mockito.reset() here, otherwise the recorded invocations of case 1
        // would be discarded and the verification below would fail.
        Mockito.when(accessor.getBaseDefinition()).thenReturn(Optional.<String>empty());

        Optional<String> emptyResult = accessor.getBaseDefinition();

        assertNotNull("getBaseDefinition() must never return null", emptyResult);
        assertFalse("getBaseDefinition() must return an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));

        Mockito.verify(accessor, Mockito.times(2)).getBaseDefinition();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
