// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.hl7.fhir.r4.model.ConceptReference;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.component.hasCode()) {
//             return Optional.of(this.component.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR4_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        final String expectedCode = "urn:oid:1.2.276.0.76.11.1022";

        // given: a component that carries a code
        ConceptReference.ConceptReferenceComponent component = new ConceptReference.ConceptReferenceComponent();
        component.setCode(expectedCode);

        ConceptReferenceComponentAccessorR4 accessor = new ConceptReferenceComponentAccessorR4(component);

        // when
        Optional<String> code = accessor.getCode();

        // then: the code is wrapped into an Optional
        assertTrue("Expected a present Optional<String>", code.isPresent());
        assertEquals(expectedCode, code.get());
        assertThat(code, is(Optional.of(expectedCode)));

        // given: a component without any code
        ConceptReference.ConceptReferenceComponent emptyComponent = new ConceptReference.ConceptReferenceComponent();
        ConceptReferenceComponentAccessorR4 emptyAccessor = new ConceptReferenceComponentAccessorR4(emptyComponent);

        // when
        Optional<String> emptyCode = emptyAccessor.getCode();

        // then: an empty Optional is returned
        assertFalse("Expected an empty Optional<String>", emptyCode.isPresent());
        assertThat(emptyCode, is(Optional.empty()));
    }
}
