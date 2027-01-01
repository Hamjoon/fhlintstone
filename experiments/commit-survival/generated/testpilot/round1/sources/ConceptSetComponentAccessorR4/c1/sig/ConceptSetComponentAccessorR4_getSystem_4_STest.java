// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public Optional<String> getSystem()
public class ConceptSetComponentAccessorR4_getSystem_4_STest {

    @Test
    public void testGetSystem() {
        // given: a ConceptSet.Component (nested type of the R4 ConceptSet model) carrying a system
        org.hl7.fhir.r4.model.ConceptSet.Component component = new org.hl7.fhir.r4.model.ConceptSet.Component();
        component.setSystem("http://terminology.hl7.org/CodeSystem/v3-ActCode");

        ConceptSetComponentAccessorR4 accessor = new ConceptSetComponentAccessorR4(component);

        // when / then: the configured system is exposed wrapped in an Optional
        Optional<String> system = accessor.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("getSystem() must return a present Optional", system.isPresent());
        assertThat(system.get(), Matchers.is("http://terminology.hl7.org/CodeSystem/v3-ActCode"));
        assertThat(system, Matchers.equalTo(Optional.of("http://terminology.hl7.org/CodeSystem/v3-ActCode")));

        // and: a component without a system yields an empty Optional instead of null / an exception
        org.hl7.fhir.r4.model.ConceptSet.Component componentWithoutSystem = new org.hl7.fhir.r4.model.ConceptSet.Component();
        ConceptSetComponentAccessorR4 accessorWithoutSystem = new ConceptSetComponentAccessorR4(componentWithoutSystem);

        Optional<String> emptySystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", emptySystem);
        assertThat(emptySystem, Matchers.is(Optional.empty()));
        assertFalse(emptySystem.isPresent());
    }
}
