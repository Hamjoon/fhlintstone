// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.hl7.fhir.r4b.model.ConceptSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public Optional<String> getSystem()
// @Override
//     public Optional<String> getSystem() {
//         if (this.component.hasSystem()) {
//             return Optional.of(this.component.getSystem());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetComponentAccessorR4B_getSystem_4_SBTest {

    @Test
    public void testGetSystem() {
        // --- case 1: the wrapped component carries a system -------------------
        ConceptSet.ConceptSetComponent componentWithSystem =
                Mockito.mock(ConceptSet.ConceptSetComponent.class);
        Mockito.when(componentWithSystem.hasSystem()).thenReturn(true);
        Mockito.when(componentWithSystem.getSystem())
                .thenReturn("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(componentWithSystem);

        Optional<String> system = accessor.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("a present system must be reported as present", system.isPresent());
        assertEquals("http://terminology.hl7.org/CodeSystem/v3-ActCode", system.get());

        // --- case 2: the wrapped component has no system ----------------------
        ConceptSet.ConceptSetComponent componentWithoutSystem =
                Mockito.mock(ConceptSet.ConceptSetComponent.class);
        Mockito.when(componentWithoutSystem.hasSystem()).thenReturn(false);

        ConceptSetComponentAccessorR4B emptyAccessor =
                new ConceptSetComponentAccessorR4B(componentWithoutSystem);

        Optional<String> emptySystem = emptyAccessor.getSystem();

        assertNotNull("getSystem() must never return null", emptySystem);
        assertFalse("a missing system must be reported as empty", emptySystem.isPresent());
        assertEquals(Optional.empty(), emptySystem);
    }
}
