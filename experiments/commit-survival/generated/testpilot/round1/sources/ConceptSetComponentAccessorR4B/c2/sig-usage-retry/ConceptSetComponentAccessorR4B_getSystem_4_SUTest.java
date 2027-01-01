// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.ConceptSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetComponentAccessorR4B_getSystem_4_SUTest {

    /** Code system that the wrapped concept set component declares. */
    private static final String CODE_SYSTEM = "http://terminology.hl7.org/CodeSystem/data-absent-reason";

    @Test
    public void testGetSystem() {
        // Arrange: the accessor is built on top of the wrapped component and the accessor cache.
        ConceptSet.ConceptSetComponent component = Mockito.mock(ConceptSet.ConceptSetComponent.class);
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(component.getSystem()).thenReturn(CODE_SYSTEM);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(component, cache);

        // Act
        Optional<String> system = accessor.getSystem();

        // Assert: the code system of the component is exposed as an Optional.
        assertThat("getSystem() must never return null", system, Matchers.notNullValue());
        assertThat(system.isPresent(), Matchers.is(true));
        assertThat(system.get(), Matchers.equalTo(CODE_SYSTEM));

        // The wrapped component is queried for its code system.
        Mockito.verify(component).getSystem();
    }
}
