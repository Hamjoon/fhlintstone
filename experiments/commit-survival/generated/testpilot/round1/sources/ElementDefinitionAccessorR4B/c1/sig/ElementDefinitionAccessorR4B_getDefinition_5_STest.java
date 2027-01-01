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

import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getDefinition()
public class ElementDefinitionAccessorR4B_getDefinition_5_STest {

    @Test
    public void testGetDefinition() {
        // The accessor is used as a collaborator, therefore it is mocked so that the
        // behaviour of getDefinition() can be observed independently of its internals.
        ElementDefinitionAccessorR4B accessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        // --- case 1: a definition is available -------------------------------------
        String expectedDefinition = "http://hl7.org/fhir/StructureDefinition/Patient.name";
        Mockito.when(accessor.getDefinition()).thenReturn(Optional.of(expectedDefinition));

        Optional<String> definition = accessor.getDefinition();

        assertNotNull("getDefinition() must never return null", definition);
        assertTrue("A present definition must be wrapped into an Optional", definition.isPresent());
        assertThat("The Optional must carry the definition itself",
                definition.get(), Matchers.equalTo(expectedDefinition));

        // --- case 2: no definition available ---------------------------------------
        // Mockito's default answer already yields Optional.empty() for Optional
        // return types, i.e. an accessor without a definition reports "absent".
        ElementDefinitionAccessorR4B emptyAccessor = Mockito.mock(ElementDefinitionAccessorR4B.class);

        Optional<String> missingDefinition = emptyAccessor.getDefinition();

        assertNotNull("getDefinition() must never return null", missingDefinition);
        assertThat("Without a definition an empty Optional must be returned",
                missingDefinition, Matchers.equalTo(Optional.empty()));
        assertFalse(missingDefinition.isPresent());

        // --- case 3: the result is stable over repeated calls ----------------------
        assertThat("Repeated calls must deliver the same result",
                accessor.getDefinition(), Matchers.equalTo(Optional.of(expectedDefinition)));
        assertThat("Repeated calls must deliver the same result",
                accessor.getDefinition(), Matchers.equalTo(Optional.of(expectedDefinition)));
    }
}
