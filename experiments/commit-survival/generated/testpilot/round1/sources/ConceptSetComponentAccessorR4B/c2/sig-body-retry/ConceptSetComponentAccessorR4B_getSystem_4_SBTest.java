package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ConceptSet;
import org.junit.Test;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class ConceptSetComponentAccessorR4B_getSystem_4_SBTest {

    @Test
    public void testGetSystem() {
        // given a component that carries a system
        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        component.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(component);

        // when the system is requested
        Optional<String> system = accessor.getSystem();

        // then the wrapped system value is returned
        assertTrue("expected a present system", system.isPresent());
        assertEquals("http://terminology.hl7.org/CodeSystem/v3-ActCode", system.get());
        assertThat(system, is(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode")));

        // and a component without a system results in an empty optional
        ConceptSet.ConceptSetComponent emptyComponent = new ConceptSet.ConceptSetComponent();
        ConceptSetComponentAccessorR4B emptyAccessor = new ConceptSetComponentAccessorR4B(emptyComponent);

        Optional<String> emptySystem = emptyAccessor.getSystem();

        assertFalse("expected an empty system", emptySystem.isPresent());
        assertThat(emptySystem, is(Optional.empty()));
    }
}
