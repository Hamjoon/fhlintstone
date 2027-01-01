package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.ConceptSet.ConceptSetComponent;

public class ConceptSetComponentAccessorR4B_getSystem_4_SBUTest {

    @Test
    public void testGetSystem() {
        final String expectedSystem = "http://terminology.hl7.org/CodeSystem/data-absent-reason";

        // --- component that carries a system -----------------------------------
        ConceptSetComponent componentWithSystem = Mockito.mock(ConceptSetComponent.class);
        Mockito.when(componentWithSystem.hasSystem()).thenReturn(true);
        Mockito.when(componentWithSystem.getSystem()).thenReturn(expectedSystem);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetComponentAccessorR4B accessorWithSystem =
                new ConceptSetComponentAccessorR4B(componentWithSystem, cache);

        Optional<String> system = accessorWithSystem.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("a component with a system must yield a value", system.isPresent());
        assertThat(system.get(), Matchers.equalTo(expectedSystem));

        // --- component without a system ----------------------------------------
        ConceptSetComponent componentWithoutSystem = Mockito.mock(ConceptSetComponent.class);
        Mockito.when(componentWithoutSystem.hasSystem()).thenReturn(false);

        ConceptSetComponentAccessorR4B accessorWithoutSystem =
                new ConceptSetComponentAccessorR4B(componentWithoutSystem, cache);

        Optional<String> emptySystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", emptySystem);
        assertThat(emptySystem, Matchers.equalTo(Optional.<String>empty()));
    }
}
