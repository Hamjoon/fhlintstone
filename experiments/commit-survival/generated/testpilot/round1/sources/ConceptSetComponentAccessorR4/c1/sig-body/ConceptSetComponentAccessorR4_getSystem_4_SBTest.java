// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public Optional<String> getSystem()
// @Override
//     public Optional<String> getSystem() {
//         if (this.component.hasSystem()) {
//             return Optional.of(this.component.getSystem());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetComponentAccessorR4_getSystem_4_SBTest {

    private static final String TEST_SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    @Test
    public void testGetSystem() {
        // --- case 1: the wrapped component carries a system -------------------
        ConceptSet.ConceptSetComponent componentWithSystem = new ConceptSet.ConceptSetComponent();
        componentWithSystem.setSystem(TEST_SYSTEM);

        ConceptSetComponentAccessorR4 accessorWithSystem =
                new ConceptSetComponentAccessorR4(componentWithSystem);

        Optional<String> resultWithSystem = accessorWithSystem.getSystem();

        assertNotNull("getSystem() must never return null", resultWithSystem);
        assertTrue("a component with a system must yield a present Optional",
                resultWithSystem.isPresent());
        assertEquals(TEST_SYSTEM, resultWithSystem.get());
        assertThat(resultWithSystem, Matchers.equalTo(Optional.of(TEST_SYSTEM)));

        // --- case 2: the wrapped component has no system ----------------------
        ConceptSet.ConceptSetComponent componentWithoutSystem = new ConceptSet.ConceptSetComponent();

        ConceptSetComponentAccessorR4 accessorWithoutSystem =
                new ConceptSetComponentAccessorR4(componentWithoutSystem);

        Optional<String> resultWithoutSystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", resultWithoutSystem);
        assertFalse("a component without a system must yield an empty Optional",
                resultWithoutSystem.isPresent());
        assertEquals(Optional.<String>empty(), resultWithoutSystem);
        assertThat(resultWithoutSystem, Matchers.equalTo(Optional.<String>empty()));
    }
}
