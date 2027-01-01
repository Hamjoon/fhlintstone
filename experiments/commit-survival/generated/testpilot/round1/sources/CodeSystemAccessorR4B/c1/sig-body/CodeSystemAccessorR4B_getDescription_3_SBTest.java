// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.codeSystem.hasDescription()) {
//             return Optional.of(this.codeSystem.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR4B_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- Case 1: the wrapped CodeSystem carries a description ---
        final CodeSystem describedCodeSystem = new CodeSystem();
        describedCodeSystem.setDescription("A code system used for testing purposes.");

        final CodeSystemAccessorR4B describedAccessor =
                new CodeSystemAccessorR4B(cache, describedCodeSystem);

        final Optional<String> describedResult = describedAccessor.getDescription();

        assertNotNull("getDescription() must never return null", describedResult);
        assertTrue("A description must be present", describedResult.isPresent());
        assertEquals("A code system used for testing purposes.", describedResult.get());
        assertThat(describedResult, Matchers.equalTo(Optional.of("A code system used for testing purposes.")));

        // --- Case 2: the wrapped CodeSystem has no description at all ---
        final CodeSystem undescribedCodeSystem = new CodeSystem();

        final CodeSystemAccessorR4B undescribedAccessor =
                new CodeSystemAccessorR4B(cache, undescribedCodeSystem);

        final Optional<String> undescribedResult = undescribedAccessor.getDescription();

        assertNotNull("getDescription() must never return null", undescribedResult);
        assertFalse("No description must result in an empty Optional", undescribedResult.isPresent());
        assertThat(undescribedResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
