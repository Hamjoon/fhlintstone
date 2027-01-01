// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getDescription()
public class CodeSystemAccessorR5_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        final String expectedDescription = "A complete collection of concepts used by the laboratory domain.";

        // given: a FHIR R5 CodeSystem resource carrying a description
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(expectedDescription);

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // when: the accessor is created for that resource
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(codeSystem, accessorCache);
        Optional<String> description = accessor.getDescription();

        // then: the description of the resource is returned wrapped in an Optional
        assertNotNull("getDescription() must never return null", description);
        assertTrue("getDescription() must be present for a resource with a description", description.isPresent());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));
        assertEquals(expectedDescription, description.get());
    }
}
