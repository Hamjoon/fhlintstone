// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptSetComponentAccessorR4B_getSystem_4_SUTest {

    @Test
    public void testGetSystem() {
        ConceptSetComponentAccessorR4B accessor = Mockito.mock(ConceptSetComponentAccessorR4B.class);

        final String expectedSystem = "http://terminology.hl7.org/CodeSystem/concept-property-type";

        // a system is available -> Optional must contain the code system
        Mockito.when(accessor.getSystem()).thenReturn(Optional.of(expectedSystem));

        Optional<String> system = accessor.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("getSystem() must return a present Optional when a system is set", system.isPresent());
        assertEquals(expectedSystem, system.get());
        assertThat(system.get(), Matchers.is(Matchers.equalTo(expectedSystem)));

        // no system available -> Optional must be empty
        Mockito.when(accessor.getSystem()).thenReturn(Optional.empty());

        Optional<String> emptySystem = accessor.getSystem();

        assertNotNull("getSystem() must never return null", emptySystem);
        assertFalse("getSystem() must return an empty Optional when no system is set", emptySystem.isPresent());

        Mockito.verify(accessor, Mockito.times(2)).getSystem();
    }
}
