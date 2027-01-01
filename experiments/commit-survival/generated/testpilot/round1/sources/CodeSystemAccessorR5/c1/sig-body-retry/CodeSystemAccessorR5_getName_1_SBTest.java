// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.codeSystem.hasName()) {
//             return Optional.of(this.codeSystem.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR5_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Case 1: the code system carries a name -> Optional containing that name
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("http://example.org/fhir/CodeSystem/test-cs");

        // The accessor requires an IAccessorCache as first constructor argument.
        // getName() does not rely on the cache, so a null cache is sufficient here.
        CodeSystemAccessorR5 namedAccessor = new CodeSystemAccessorR5(null, namedCodeSystem);

        Optional<String> namedResult = namedAccessor.getName();

        assertNotNull("getName() must never return null", namedResult);
        assertTrue("getName() must be present when the code system has a name", namedResult.isPresent());
        assertEquals("http://example.org/fhir/CodeSystem/test-cs", namedResult.get());
        assertEquals(Optional.of("http://example.org/fhir/CodeSystem/test-cs"), namedResult);

        // Case 2: the code system has no name -> Optional.empty()
        CodeSystem unnamedCodeSystem = new CodeSystem();
        assertFalse("precondition: the code system must not have a name", unnamedCodeSystem.hasName());

        CodeSystemAccessorR5 unnamedAccessor = new CodeSystemAccessorR5(null, unnamedCodeSystem);

        Optional<String> unnamedResult = unnamedAccessor.getName();

        assertNotNull("getName() must never return null", unnamedResult);
        assertFalse("getName() must be empty when the code system has no name", unnamedResult.isPresent());
        assertEquals(Optional.empty(), unnamedResult);
    }
}
