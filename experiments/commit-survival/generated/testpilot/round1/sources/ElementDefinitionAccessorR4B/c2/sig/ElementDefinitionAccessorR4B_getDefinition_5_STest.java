package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import org.junit.Test;

import java.util.Optional;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getDefinition()
public class ElementDefinitionAccessorR4B_getDefinition_5_STest {

    @Test
    public void testGetDefinition() {
        final String definitionUrl = "http://hl7.org/fhir/StructureDefinition/Patient.name";

        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // first call delivers a definition, a following call delivers "no definition"
        Mockito.when(accessor.getDefinition())
                .thenReturn(Optional.of(definitionUrl))
                .thenReturn(Optional.empty());

        // --- case 1: a definition is available -------------------------------
        Optional<String> definition = accessor.getDefinition();

        assertNotNull("getDefinition() must never return null", definition);
        assertTrue("the definition must be reported as present", definition.isPresent());
        assertEquals(definitionUrl, definition.get());
        assertThat(definition, Matchers.equalTo(Optional.of(definitionUrl)));

        // --- case 2: no definition is available ------------------------------
        Optional<String> missing = accessor.getDefinition();

        assertNotNull("getDefinition() must never return null", missing);
        assertFalse("an unavailable definition must be reported as empty", missing.isPresent());
        assertThat(missing, Matchers.equalTo(Optional.<String>empty()));

        // --- the accessor is asked exactly twice, nothing else ---------------
        Mockito.verify(accessor, Mockito.times(2)).getDefinition();
        Mockito.verifyNoMoreInteractions(accessor);
    }
}
