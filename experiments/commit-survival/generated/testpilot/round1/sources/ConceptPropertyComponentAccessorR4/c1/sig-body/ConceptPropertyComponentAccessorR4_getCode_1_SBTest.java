// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.property.hasCode()) {
//             return Optional.of(this.property.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptPropertyComponentAccessorR4_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // A property that carries a code (a Coding with a system, code and display).
        org.hl7.fhir.r4.model.Coding coding = new org.hl7.fhir.r4.model.Coding(
                "http://terminology.hl7.org/CodeSystem/v2-0001",
                "D",
                "Duplicate");

        org.hl7.fhir.r4.model.Concept.Property propertyWithCode = new org.hl7.fhir.r4.model.Concept.Property();
        propertyWithCode.addCoding(coding);

        ConceptPropertyComponentAccessorR4 accessorWithCode =
                new ConceptPropertyComponentAccessorR4(propertyWithCode, cache);

        Optional<String> code = accessorWithCode.getCode();

        assertThat(code, Matchers.not(Matchers.nullValue()));
        assertTrue("getCode() must return a value when the property has a code", code.isPresent());
        assertEquals("use-codes", code.get());
        assertEquals("D", code.get());

        // A property without any code must result in an empty Optional.
        org.hl7.fhir.r4.model.Concept.Property propertyWithoutCode = new org.hl7.fhir.r4.model.Concept.Property();

        ConceptPropertyComponentAccessorR4 accessorWithoutCode =
                new ConceptPropertyComponentAccessorR4(propertyWithoutCode, cache);

        Optional<String> emptyCode = accessorWithoutCode.getCode();

        assertThat(emptyCode, Matchers.not(Matchers.nullValue()));
        assertFalse("getCode() must return an empty Optional when the property has no code",
                emptyCode.isPresent());
    }
}
