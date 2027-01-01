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

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public Optional<String> getSystem()
public class ConceptSetComponentAccessorR5_getSystem_4_STest {

    @Test
    public void testGetSystem() {
        final String expectedSystem = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

        ConceptSetComponentAccessorR5 accessor =
                Mockito.mock(ConceptSetComponentAccessorR5.class);
        Mockito.when(accessor.getSystem()).thenReturn(Optional.of(expectedSystem));

        Optional<String> system = accessor.getSystem();

        // the accessor must never return null, but an Optional
        assertThat(system, Matchers.not(Matchers.nullValue()));
        assertThat(system, Matchers.instanceOf(Optional.class));

        // the value is present and carries the configured system
        assertTrue("getSystem() should return a present Optional", system.isPresent());
        assertEquals(expectedSystem, system.get());

        // repeated calls deliver the same result
        assertThat(accessor.getSystem(), Matchers.equalTo(Optional.of(expectedSystem)));

        // an absent system is expressed as Optional.empty()
        Mockito.when(accessor.getSystem()).thenReturn(Optional.empty());
        Optional<String> emptySystem = accessor.getSystem();
        assertThat(emptySystem, Matchers.not(Matchers.nullValue()));
        assertFalse("an unset system should be reported as empty", emptySystem.isPresent());

        Mockito.verify(accessor, Mockito.atLeastOnce()).getSystem();
    }
}
