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

import org.hl7.fhir.r4.model.CodeSystem;

import java.util.Optional;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getDescription()
public class CodeSystemAccessorR4_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        final String expectedDescription = "A code system that describes the test domain.";

        // Arrange: build the wrapped R4 resource and fill the element that is read by the accessor.
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription(expectedDescription);

        // The accessor requires an access cache; provide a stubbed instance.
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Act: wrap the resource in the accessor and read the description.
        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(accessorCache, codeSystem);
        Optional<String> description = accessor.getDescription();

        // Assert: the value is present and identical to the one stored in the resource.
        assertNotNull("getDescription() must never return a null Optional", description);
        assertTrue("getDescription() must be present when a description is set", description.isPresent());
        assertThat(description.get(), Matchers.equalTo(expectedDescription));
    }
}
