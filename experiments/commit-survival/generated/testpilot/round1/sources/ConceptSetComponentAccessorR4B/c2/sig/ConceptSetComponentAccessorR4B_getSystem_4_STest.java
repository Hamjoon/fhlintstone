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

import org.hl7.fhir.r4b.model.ConceptSet;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public Optional<String> getSystem()
public class ConceptSetComponentAccessorR4B_getSystem_4_STest {

    @Test
    public void testGetSystem() {
        final String expectedSystem = "http://terminology.hl7.org/CodeSystem/consentdataset";

        // the wrapped FHIR R4B model element
        final ConceptSet.Component component = new ConceptSet.Component();
        component.setSystem(expectedSystem);

        // the accessor cache is not needed for this simple property, so a mock is sufficient
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        final ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(component, accessorCache);

        final Optional<String> system = accessor.getSystem();

        assertNotNull("getSystem() must never return null", system);
        assertTrue("getSystem() must return a present value", system.isPresent());
        assertEquals(expectedSystem, system.get());
        assertThat(accessor.getSystem(), Matchers.equalTo(Optional.of(expectedSystem)));
    }
}
