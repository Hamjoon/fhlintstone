// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ValueSet;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<IConceptReferenceComponentAccessor> getConcept()
public class ConceptSetComponentAccessorR4_getConcept_1_STest {

    @Test
    public void testGetConcept() {
        // given a concept set component that contains exactly one concept
        // (in HAPI FHIR R4 the concept set component is a nested class of ValueSet)
        ValueSet.ConceptSetComponent component = new ValueSet.ConceptSetComponent();
        component.addConcept(new CodeableConcept()
                .addCoding(new Coding("http://snomed.info/sct", "160244008", "Nasal cannula")));

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(component, cache);

        // when the concepts are requested through the accessor
        Object concepts = accessor.getConcept();

        // then a (never null) list with exactly one accessor per concept is returned
        assertNotNull("getConcept() must never return null", concepts);
        assertEquals(1, accessor.getConcept().size());
        assertNotNull("the concept accessor must not be null", accessor.getConcept().get(0));
    }
}
