// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getDescription()
// @Override
//     public Optional<String> getDescription() {
//         if (this.codeSystem.hasDescription()) {
//             return Optional.of(this.codeSystem.getDescription());
//         } else {
//             return Optional.empty();
//         }
//     }
public class CodeSystemAccessorR4_getDescription_3_SBTest {

    @Test
    public void testGetDescription() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // a code system that carries a description -> the description must be returned
        final CodeSystem describedCodeSystem = new CodeSystem();
        describedCodeSystem.setDescription("A code system that is used for unit testing.");

        final CodeSystemAccessorR4 accessorWithDescription =
                new CodeSystemAccessorR4(cache, describedCodeSystem);

        final Optional<String> resultWithDescription = accessorWithDescription.getDescription();

        assertTrue("A present description was expected.", resultWithDescription.isPresent());
        assertThat(resultWithDescription,
                Matchers.equalTo(Optional.of("A code system that is used for unit testing.")));

        // a code system without any description -> an empty optional must be returned
        final CodeSystem undescribedCodeSystem = new CodeSystem();

        final CodeSystemAccessorR4 accessorWithoutDescription =
                new CodeSystemAccessorR4(cache, undescribedCodeSystem);

        final Optional<String> resultWithoutDescription = accessorWithoutDescription.getDescription();

        assertFalse("An empty optional was expected.", resultWithoutDescription.isPresent());
        assertThat(resultWithoutDescription, Matchers.equalTo(Optional.<String>empty()));
    }
}
