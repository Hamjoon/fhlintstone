// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r5.model.ElementDefinition;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR5
// public Optional<String> getPath()
// @Override
//     public Optional<String> getPath() {
//         if (this.elementDefinition.hasPath()) {
//             return Optional.of(this.elementDefinition.getPath());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR5_getPath_2_SBTest {

    @Test
    public void testGetPath() {
        // --- case 1: the wrapped ElementDefinition has a path -> Optional.of(path)
        ElementDefinition elementDefinitionWithPath = new ElementDefinition();
        elementDefinitionWithPath.setPath("Patient.name.family");

        ElementDefinitionAccessorR5 accessorWithPath =
                new ElementDefinitionAccessorR5(elementDefinitionWithPath);

        Optional<String> resultWithPath = accessorWithPath.getPath();

        assertNotNull("getPath() must never return null", resultWithPath);
        assertTrue("a defined path must be wrapped in an Optional", resultWithPath.isPresent());
        assertThat(resultWithPath.get(), Matchers.is("Patient.name.family"));
        assertThat(resultWithPath, Matchers.equalTo(Optional.of("Patient.name.family")));

        // --- case 2: the wrapped ElementDefinition has no path -> Optional.empty()
        ElementDefinition elementDefinitionWithoutPath = new ElementDefinition();
        assertFalse("precondition: no path set", elementDefinitionWithoutPath.hasPath());

        ElementDefinitionAccessorR5 accessorWithoutPath =
                new ElementDefinitionAccessorR5(elementDefinitionWithoutPath);

        Optional<String> resultWithoutPath = accessorWithoutPath.getPath();

        assertNotNull("getPath() must never return null", resultWithoutPath);
        assertFalse("an undefined path must result in an empty Optional", resultWithoutPath.isPresent());
        assertThat(resultWithoutPath, Matchers.equalTo(Optional.empty()));
        assertThat(resultWithoutPath, Matchers.optionalEmpty());
    }
}
