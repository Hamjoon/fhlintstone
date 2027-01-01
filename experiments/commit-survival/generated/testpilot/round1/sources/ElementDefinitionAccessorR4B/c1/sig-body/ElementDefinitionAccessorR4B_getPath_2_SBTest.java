// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ElementDefinition;

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getPath()
// @Override
//     public Optional<String> getPath() {
//         if (this.elementDefinition.hasPath()) {
//             return Optional.of(this.elementDefinition.getPath());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getPath_2_SBTest {

    @Test
    public void testGetPath() {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // Case 1: the wrapped ElementDefinition does have a path -> Optional.of(path)
        ElementDefinition elementDefinitionWithPath = new ElementDefinition();
        elementDefinitionWithPath.setPath("Patient.name");

        ElementDefinitionAccessorR4B accessorWithPath =
                new ElementDefinitionAccessorR4B(elementDefinitionWithPath, accessorCache);

        Optional<String> path = accessorWithPath.getPath();

        assertNotNull("getPath() must never return null", path);
        assertTrue("path should be present when the element definition has a path", path.isPresent());
        assertEquals("Patient.name", path.get());
        assertThat(path, Matchers.is(Optional.of("Patient.name")));

        // Case 2: the wrapped ElementDefinition has no path -> Optional.empty()
        ElementDefinition elementDefinitionWithoutPath = new ElementDefinition();

        ElementDefinitionAccessorR4B accessorWithoutPath =
                new ElementDefinitionAccessorR4B(elementDefinitionWithoutPath, accessorCache);

        Optional<String> emptyPath = accessorWithoutPath.getPath();

        assertNotNull("getPath() must never return null", emptyPath);
        assertFalse("path should be empty when the element definition has no path", emptyPath.isPresent());
        assertThat(emptyPath, Matchers.is(Optional.empty()));
    }
}
