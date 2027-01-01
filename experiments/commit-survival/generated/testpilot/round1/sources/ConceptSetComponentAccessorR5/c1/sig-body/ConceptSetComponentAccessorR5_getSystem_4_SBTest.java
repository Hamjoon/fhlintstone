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

import org.hl7.fhir.r5.model.ConceptSet;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public Optional<String> getSystem()
// @Override
//     public Optional<String> getSystem() {
//         if (this.component.hasSystem()) {
//             return Optional.of(this.component.getSystem());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetComponentAccessorR5_getSystem_4_SBTest {

    @Test
    public void testGetSystem() {
        final String systemValue = "http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation";

        // A freshly created component carries no system -> Optional.empty()
        ConceptSet.Component component = new ConceptSet.Component();
        assertFalse(component.hasSystem());

        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(component);

        Optional<String> resultWithoutSystem = accessor.getSystem();
        assertThat(resultWithoutSystem, Matchers.notNullValue());
        assertThat(resultWithoutSystem.isPresent(), Matchers.is(false));
        assertThat(resultWithoutSystem, Matchers.is(Optional.empty()));
        assertThat(resultWithoutSystem, Matchers.equalTo(Optional.<String>empty()));

        // After setting the system on the wrapped component the value must be returned
        component.setSystem(systemValue);
        assertTrue(component.hasSystem());

        Optional<String> resultWithSystem = accessor.getSystem();
        assertThat(resultWithSystem, Matchers.notNullValue());
        assertThat(resultWithSystem.isPresent(), Matchers.is(true));
        assertThat(resultWithSystem.get(), Matchers.is(systemValue));
        assertThat(resultWithSystem, Matchers.equalTo(Optional.of(systemValue)));

        // Resetting the system makes the accessor fall back to Optional.empty() again
        component.setValue(ElementConstants.NULL);
        assertFalse(component.hasSystem());
        assertThat(accessor.getSystem(), Matchers.is(Optional.<String>empty()));
    }
}
