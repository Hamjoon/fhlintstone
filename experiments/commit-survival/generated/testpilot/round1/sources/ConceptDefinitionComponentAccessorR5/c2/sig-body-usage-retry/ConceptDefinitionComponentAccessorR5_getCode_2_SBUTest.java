// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.Coding;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConceptDefinitionComponentAccessorR5_getCode_2_SBUTest {

    @Test
    public void testGetCode() {
        // --- case 1: a code (coding) is present -> the code value is returned
        final CodeSystem.ConceptDefinitionComponent componentWithCode = new CodeSystem.ConceptDefinitionComponent();
        componentWithCode.addCoding(new Coding(
                "http://terminology.hl7.org/CodeSystem/test-cs",
                "test-code",
                "A test code"));

        final ConceptDefinitionComponentAccessorR5 accessorWithCode =
                new ConceptDefinitionComponentAccessorR5(componentWithCode);

        final Optional<String> code = accessorWithCode.getCode();

        assertTrue("Expected a code to be present", code.isPresent());
        assertEquals("test-code", code.get());

        // --- case 2: no code at all -> an empty optional is returned
        final CodeSystem.ConceptDefinitionComponent componentWithoutCode = new CodeSystem.ConceptDefinitionComponent();

        final ConceptDefinitionComponentAccessorR5 accessorWithoutCode =
                new ConceptDefinitionComponentAccessorR5(componentWithoutCode);

        final Optional<String> emptyCode = accessorWithoutCode.getCode();

        assertFalse("Expected no code to be present", emptyCode.isPresent());
    }
}
