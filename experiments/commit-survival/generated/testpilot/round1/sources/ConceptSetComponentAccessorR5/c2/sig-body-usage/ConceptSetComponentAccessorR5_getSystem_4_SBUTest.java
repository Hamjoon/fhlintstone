// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;

public class ConceptSetComponentAccessorR5_getSystem_4_SBUTest {

    @Test
    public void testGetSystem() {
        // A component that does carry a system must be reported through an present Optional.
        CodeSystem.ConceptDefinitionComponent componentWithSystem = new CodeSystem.ConceptDefinitionComponent();
        componentWithSystem.setCode("White");
        componentWithSystem.setDisplay("White (#FFFFFFFF)");
        componentWithSystem.setSystem("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic");

        ConceptSetComponentAccessorR5 accessorWithSystem = new ConceptSetComponentAccessorR5(componentWithSystem);

        Optional<String> system = accessorWithSystem.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("getSystem() must return a present Optional when the component has a system", system.isPresent());
        assertThat(system.get(), Matchers.equalTo("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic"));
        assertThat(accessorWithSystem.getSystem(), Matchers.equalTo(Optional.of("http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic")));

        // A component without a system must be reported through an empty Optional.
        CodeSystem.ConceptDefinitionComponent componentWithoutSystem = new CodeSystem.ConceptDefinitionComponent();
        componentWithoutSystem.setCode("Yellow");
        componentWithoutSystem.setDisplay("Yellow (#FFFF00FF)");

        ConceptSetComponentAccessorR5 accessorWithoutSystem = new ConceptSetComponentAccessorR5(componentWithoutSystem);

        Optional<String> noSystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", noSystem);
        assertFalse("getSystem() must return an empty Optional when the component has no system", noSystem.isPresent());
        assertThat(accessorWithoutSystem.getSystem(), Matchers.equalTo(Optional.empty()));
    }
}
