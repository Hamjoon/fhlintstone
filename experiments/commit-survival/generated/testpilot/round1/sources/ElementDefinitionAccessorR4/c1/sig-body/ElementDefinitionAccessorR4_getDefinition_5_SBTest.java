// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getDefinition()
// @Override
//     public Optional<String> getDefinition() {
//         if (this.elementDefinition.hasDefinition()) {
//             return Optional.of(this.elementDefinition.getDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4_getDefinition_5_SBTest {

    @Test
    public void testGetDefinition() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // an element definition that carries a definition
        ElementDefinition definedElement = new ElementDefinition();
        definedElement.setPath("Patient.name");
        definedElement.setDefinition("A name of the patient.");

        // an element definition without any definition
        ElementDefinition undefinedElement = new ElementDefinition();
        undefinedElement.setPath("Patient.gender");

        ElementDefinitionAccessorR4 accessorWithDefinition =
                new ElementDefinitionAccessorR4(cache, definedElement);
        ElementDefinitionAccessorR4 accessorWithoutDefinition =
                new ElementDefinitionAccessorR4(cache, undefinedElement);

        // branch: hasDefinition() == true -> Optional.of(...)
        Optional<String> presentDefinition = accessorWithDefinition.getDefinition();
        assertNotNull("getDefinition() must never return null", presentDefinition);
        assertTrue("getDefinition() must return a present Optional", presentDefinition.isPresent());
        assertEquals("A name of the patient.", presentDefinition.get());
        assertThat(presentDefinition, Matchers.is(Matchers.equalTo(Optional.of("A name of the patient."))));

        // branch: hasDefinition() == false -> Optional.empty()
        Optional<String> absentDefinition = accessorWithoutDefinition.getDefinition();
        assertNotNull("getDefinition() must never return null", absentDefinition);
        assertFalse("getDefinition() must return an empty Optional", absentDefinition.isPresent());
        assertThat(absentDefinition, Matchers.is(Matchers.equalTo(Optional.<String>empty())));
        assertEquals(Optional.empty(), absentDefinition);

        // the accessor must delegate to the wrapped element definition only
        Mockito.verifyNoInteractions(cache);
    }
}
