// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.CodeSystem;

import java.util.Optional;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getName()
// @Override
//     public Optional<String> getName() {
//         if (this.codeSystem.hasName()) {
//             return Optional.of(this.codeSystem.getName());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR4B_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Case 1: the wrapped CodeSystem does have a name -> Optional containing that name
        IAccessorCache cacheWithName = Mockito.mock(IAccessorCache.class);

        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName("http://example.org/fhir/CodeSystem/test-codes");

        CodeSystemAccessorR4B accessorWithName = new CodeSystemAccessorR4B(cacheWithName, namedCodeSystem);

        Optional<String> resultWithName = accessorWithName.getName();
        assertNotNull("getName() must never return null", resultWithName);
        assertTrue("getName() must return a present Optional when a name exists", resultWithName.isPresent());
        assertThat(resultWithName.get(), Matchers.equalTo("http://example.org/fhir/CodeSystem/test-codes"));
        assertThat(accessorWithName.getName(), Matchers.equalTo(Optional.of("http://example.org/fhir/CodeSystem/test-codes")));

        // Case 2: the wrapped CodeSystem has no name -> empty Optional
        IAccessorCache cacheWithoutName = Mockito.mock(IAccessorCache.class);

        CodeSystem unnamedCodeSystem = new CodeSystem();

        CodeSystemAccessorR4B accessorWithoutName = new CodeSystemAccessorR4B(cacheWithoutName, unnamedCodeSystem);

        Optional<String> resultWithoutName = accessorWithoutName.getName();
        assertNotNull("getName() must never return null", resultWithoutName);
        assertFalse("getName() must return an empty Optional when no name exists", resultWithoutName.isPresent());
        assertThat(accessorWithoutName.getName(), Matchers.equalTo(Optional.<String>empty()));
    }
}
