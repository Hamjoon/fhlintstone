// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ConceptSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
public class ConceptSetComponentAccessorR4_getConcept_1_SBTest {

    @Test
    public void testGetConcept() {
        // --- given ---------------------------------------------------------
        // Build a concept set component that contains two distinct concepts.
        CodeableConcept firstConcept = new CodeableConcept();
        firstConcept.addCoding(new Coding("http://snomed.info/sct", "22298006", "Myocardial infarction"));

        CodeableConcept secondConcept = new CodeableConcept();
        secondConcept.addCoding(new Coding("http://loinc.org", "8867-4", "Heart rate"));

        ConceptSet.ConceptSetComponent component = new ConceptSet.ConceptSetComponent();
        component.addConcept(firstConcept);
        component.addConcept(secondConcept);

        // The cache hands out the accessors that wrap the single concepts.
        IConceptReferenceComponentAccessor firstAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);
        IConceptReferenceComponentAccessor secondAccessor =
                Mockito.mock(IConceptReferenceComponentAccessor.class);

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        Mockito.when(cache.getAccessor(firstConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondConcept, IConceptReferenceComponentAccessor.class))
                .thenReturn(secondAccessor);

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(component, cache);

        // --- when ----------------------------------------------------------
        ImmutableList<IConceptReferenceComponentAccessor> concepts = accessor.getConcept();

        // --- then ----------------------------------------------------------
        assertNotNull("getConcept() must never return null", concepts);
        assertEquals("Both concepts of the component must be mapped", 2, concepts.size());
        assertSame("The first concept must be mapped to its own accessor",
                firstAccessor, concepts.get(0));
        assertSame("The second concept must be mapped to its own accessor",
                secondAccessor, concepts.get(1));
        assertThat(concepts, Matchers.contains(firstAccessor, secondAccessor));

        Mockito.verify(cache).getAccessor(firstConcept, IConceptReferenceComponentAccessor.class);
        Mockito.verify(cache).getAccessor(secondConcept, IConceptReferenceComponentAccessor.class);
    }
}
