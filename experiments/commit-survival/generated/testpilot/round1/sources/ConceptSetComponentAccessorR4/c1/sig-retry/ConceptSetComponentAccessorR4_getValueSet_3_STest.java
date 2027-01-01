// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ConceptSet;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4
// public ImmutableList<ICanonicalTypeAccessor> getValueSet()
public class ConceptSetComponentAccessorR4_getValueSet_3_STest {

    @Test
    public void testGetValueSet() {
        // given a R4 ConceptSetComponent that carries exactly one value set
        ConceptSet.ConceptSetComponent conceptSetComponent = new ConceptSet.ConceptSetComponent();
        conceptSetComponent.setCode(new CodeableConcept()
                .addCoding(new Coding("http://terminology.hl7.org/CodeSystem/contract-resource-types",
                        "Coverage",
                        "Coverage")));

        ConceptSetComponentAccessorR4 accessor =
                new ConceptSetComponentAccessorR4(conceptSetComponent);

        // when the value sets are read through the accessor
        ImmutableList<ICanonicalTypeAccessor> valueSet = accessor.getValueSet();

        // then a (never null) immutable list with one accessor per value set is returned
        assertNotNull("getValueSet() must never return null", valueSet);
        assertThat("every value set of the component must be mapped",
                valueSet, Matchers.hasSize(1));
        assertThat("the mapped value set accessor must not be null",
                valueSet.get(0), Matchers.notNullValue());
    }
}
