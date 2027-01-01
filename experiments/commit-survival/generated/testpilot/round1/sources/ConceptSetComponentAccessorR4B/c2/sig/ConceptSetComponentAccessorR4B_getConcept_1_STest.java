// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4b.model.ConceptSet;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
public class ConceptSetComponentAccessorR4B_getConcept_1_STest {

    @Test
    public void testGetConcept() {
        // Arrange: a concept set component that carries no <concept> entries at all.
        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetComponentAccessorR4B accessor = new ConceptSetComponentAccessorR4B(component, cache);

        // Act
        List<?> concepts = accessor.getConcept();

        // Assert: the accessor must always hand out a list (never null) ...
        assertNotNull("getConcept() must never return null", concepts);
        assertThat(concepts, Matchers.instanceOf(List.class));

        // ... which is empty as long as the wrapped component has no concept references ...
        assertTrue("an empty component must yield no concept accessors", concepts.isEmpty());

        // ... and repeated calls deliver the very same, stable result.
        assertEquals(concepts, accessor.getConcept());
    }
}
