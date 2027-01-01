package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class CodeSystemAccessorR4B_getName_1_SBTest {

    @Test
    public void testGetName() {
        // given: a code system that does carry a name
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("LOINC Code System");

        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(namedCodeSystem);

        // when
        Optional<String> name = accessor.getName();

        // then: the name is wrapped into a present Optional
        assertNotNull("getName() must never return null", name);
        assertTrue("The name should be present", name.isPresent());
        assertEquals("LOINC Code System", name.get());

        // and: a code system without a name results in an empty Optional
        CodeSystem unnamedCodeSystem = new CodeSystem();
        CodeSystemAccessorR4B unnamedAccessor = new CodeSystemAccessorR4B(unnamedCodeSystem);

        Optional<String> emptyName = unnamedAccessor.getName();

        assertNotNull("getName() must never return null", emptyName);
        assertFalse("The name should be absent", emptyName.isPresent());
        assertEquals(Optional.empty(), emptyName);
    }
}
