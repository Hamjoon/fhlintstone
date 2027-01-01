// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ConceptSet;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public Optional<String> getSystem()
public class ConceptSetComponentAccessorR4B_getSystem_4_STest {

    @Test
    public void testGetSystem() {
        final String system = "http://terminology.hl7.org/CodeSystem/system-xyz";

        // a component that carries a system
        final ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        component.setSystem(system);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final ConceptSetComponentAccessorR4B accessor =
                new ConceptSetComponentAccessorR4B(component, cache);

        final Optional<String> result = accessor.getSystem();

        assertNotNull("getSystem() must never return null", result);
        assertTrue("getSystem() must return a present value", result.isPresent());
        assertThat(result, Matchers.equalTo(Optional.of(system)));
        assertThat(result.get(), Matchers.equalTo(system));

        // a component without a system must result in an empty Optional
        final ConceptSet.ConceptSetComponent emptyComponent = new ConceptSet.ConceptSetComponent();
        final ConceptSetComponentAccessorR4B emptyAccessor =
                new ConceptSetComponentAccessorR4B(emptyComponent, cache);

        final Optional<String> emptyResult = emptyAccessor.getSystem();

        assertNotNull("getSystem() must never return null", emptyResult);
        assertFalse("getSystem() must be empty if no system is set", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }
}
