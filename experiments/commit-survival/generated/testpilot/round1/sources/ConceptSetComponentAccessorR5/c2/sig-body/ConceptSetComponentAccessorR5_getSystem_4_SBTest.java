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
        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        ConceptSetComponentAccessorR5 accessor = new ConceptSetComponentAccessorR5(component);

        // Case 1: no system present on the wrapped component -> Optional.empty()
        assertFalse(component.hasSystem());
        assertNull(component.getSystem());

        Optional<String> emptyResult = accessor.getSystem();
        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(emptyResult.isPresent());

        // Case 2: system present on the wrapped component -> Optional.of(system)
        String expectedSystem = "http://terminology.hl7.org/CodeSystem/administrative-gender";
        component.setSystem(expectedSystem);

        assertTrue(component.hasSystem());
        assertThat(component.getSystem(), Matchers.is(expectedSystem));

        Optional<String> result = accessor.getSystem();
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.is(expectedSystem));
        assertThat(result, Matchers.equalTo(Optional.of(expectedSystem)));
    }
}
