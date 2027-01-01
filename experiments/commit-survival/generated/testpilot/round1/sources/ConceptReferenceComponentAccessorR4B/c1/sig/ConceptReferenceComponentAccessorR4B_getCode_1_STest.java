// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptReferenceComponentAccessorR4B_getCode_1_STest {

    @Test
    public void testGetCode() {
        // mock the cache, the accessor must not rely on cached values for a fresh element
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // build a realistic R4B ConceptReference carrying a coded value
        org.hl7.fhir.r4b.model.Coding coding = new org.hl7.fhir.r4b.model.Coding();
        coding.setSystem("http://snomed.info/sct");
        coding.setCode("12345678");
        coding.setDisplay("Beispielcode");

        org.hl7.fhir.r4b.model.CodeableConcept codeableConcept = new org.hl7.fhir.r4b.model.CodeableConcept();
        codeableConcept.addCoding(coding);
        codeableConcept.setText("12345678");

        org.hl7.fhir.r4b.model.ConceptReference conceptReference = new org.hl7.fhir.r4b.model.ConceptReference();
        conceptReference.setCode(codeableConcept);
        conceptReference.setDisplay("Beispiel");

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(conceptReference, cache);

        Optional<String> actual = accessor.getCode();

        assertNotNull("getCode() must never return null", actual);
        assertTrue("a populated ConceptReference must deliver a code", actual.isPresent());
        assertThat(actual, Matchers.equalTo(Optional.of("12345678")));
    }
}
