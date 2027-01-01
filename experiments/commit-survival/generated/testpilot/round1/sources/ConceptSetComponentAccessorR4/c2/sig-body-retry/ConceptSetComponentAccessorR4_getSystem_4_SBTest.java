// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptSetComponent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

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

    private static final String SYSTEM_URL = "http://snomed.info/sct";

    @Test
    public void testGetSystem() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // --- case 1: the wrapped component does carry a system -------------------
        final ConceptSetComponent componentWithSystem = Mockito.mock(ConceptSetComponent.class);
        Mockito.when(componentWithSystem.hasSystem()).thenReturn(Boolean.TRUE);
        Mockito.when(componentWithSystem.getSystem()).thenReturn(SYSTEM_URL);

        final ConceptSetComponentAccessorR4 accessorWithSystem =
                new ConceptSetComponentAccessorR4(componentWithSystem, cache);

        final Optional<String> system = accessorWithSystem.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("a component with a system must yield a present Optional", system.isPresent());
        assertEquals(SYSTEM_URL, system.get());
        assertThat(system, Matchers.equalTo(Optional.of(SYSTEM_URL)));

        Mockito.verify(componentWithSystem).hasSystem();
        Mockito.verify(componentWithSystem).getSystem();

        // --- case 2: the wrapped component does not carry a system ---------------
        final ConceptSetComponent componentWithoutSystem = Mockito.mock(ConceptSetComponent.class);
        Mockito.when(componentWithoutSystem.hasSystem()).thenReturn(Boolean.FALSE);

        final ConceptSetComponentAccessorR4 accessorWithoutSystem =
                new ConceptSetComponentAccessorR4(componentWithoutSystem, cache);

        final Optional<String> noSystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", noSystem);
        assertFalse("a component without a system must yield an empty Optional", noSystem.isPresent());
        assertThat(noSystem, Matchers.equalTo(Optional.empty()));

        Mockito.verify(componentWithoutSystem).hasSystem();
        Mockito.verify(componentWithoutSystem, Mockito.never()).getSystem();
    }
}
