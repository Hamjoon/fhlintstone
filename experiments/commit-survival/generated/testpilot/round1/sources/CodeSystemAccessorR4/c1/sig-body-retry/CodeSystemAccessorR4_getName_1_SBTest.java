// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.codeSystem.hasName()) {
//             return Optional.of(this.codeSystem.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR4_getName_1_SBTest {

    @Test
    public void testGetName() {
        // --- case 1: the underlying CodeSystem carries a name ---
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(cache, codeSystem);

        Optional<String> name = accessor.getName();

        assertThat(name, Matchers.notNullValue());
        assertTrue("getName() should return a present Optional when the CodeSystem has a name",
                name.isPresent());
        assertEquals("LOINC", name.get());
        assertEquals(Optional.of("LOINC"), name);

        // --- case 2: the underlying CodeSystem has no name ---
        CodeSystem namelessCodeSystem = new CodeSystem();
        assertFalse("precondition: the CodeSystem must not have a name",
                namelessCodeSystem.hasName());

        IAccessorCache namelessCache = Mockito.mock(IAccessorCache.class);

        CodeSystemAccessorR4 namelessAccessor = new CodeSystemAccessorR4(namelessCache, namelessCodeSystem);

        Optional<String> emptyName = namelessAccessor.getName();

        assertThat(emptyName, Matchers.notNullValue());
        assertFalse("getName() should return an empty Optional when the CodeSystem has no name",
                emptyName.isPresent());
        assertEquals(Optional.empty(), emptyName);
    }
}
