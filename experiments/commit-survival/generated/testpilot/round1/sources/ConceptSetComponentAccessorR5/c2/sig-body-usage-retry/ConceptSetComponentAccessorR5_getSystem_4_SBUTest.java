package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.util.Optional;

public class ConceptSetComponentAccessorR5_getSystem_4_SBUTest {

    private static final String SYSTEM = "http://fhlintstone.de/demo/CodeSystem/NamedColorsBasic";

    @Test
    public void testGetSystem() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // A component that does carry a system must be reported through a present Optional.
        ConceptSetComponent componentWithSystem = new ConceptSetComponent();
        componentWithSystem.setSystem(SYSTEM);

        ConceptSetComponentAccessorR5 accessorWithSystem =
                new ConceptSetComponentAccessorR5(cache, componentWithSystem);

        Optional<String> system = accessorWithSystem.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("getSystem() must return a present Optional when the component has a system",
                system.isPresent());
        assertThat(system.get(), Matchers.equalTo(SYSTEM));
        assertThat(accessorWithSystem.getSystem(), Matchers.equalTo(Optional.of(SYSTEM)));

        // A component without a system must be reported through an empty Optional.
        ConceptSetComponent componentWithoutSystem = new ConceptSetComponent();

        ConceptSetComponentAccessorR5 accessorWithoutSystem =
                new ConceptSetComponentAccessorR5(cache, componentWithoutSystem);

        Optional<String> noSystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", noSystem);
        assertFalse("getSystem() must return an empty Optional when the component has no system",
                noSystem.isPresent());
        assertThat(accessorWithoutSystem.getSystem(), Matchers.equalTo(Optional.empty()));
    }
}
