// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.ConceptReference;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.component.hasCode()) {
//             return Optional.of(this.component.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR4B_getCode_1_SBTest {

    @Test
    public void testGetCode() {
        final String expectedCode = "http://snomed.info/sct#123456004";

        // --- component carries a code -> Optional.of(code) ---
        ConceptReference.Component componentWithCode = Mockito.mock(ConceptReference.Component.class);
        Mockito.when(componentWithCode.hasCode()).thenReturn(true);
        Mockito.when(componentWithCode.getCode()).thenReturn(expectedCode);

        ConceptReferenceComponentAccessorR4B accessor =
                new ConceptReferenceComponentAccessorR4B(componentWithCode);

        Optional<String> result = accessor.getCode();

        assertNotNull("getCode() must never return null", result);
        assertTrue("getCode() must be present when the component has a code", result.isPresent());
        assertEquals(expectedCode, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(expectedCode)));

        // --- component carries no code -> Optional.empty() ---
        ConceptReference.Component componentWithoutCode = Mockito.mock(ConceptReference.Component.class);
        Mockito.when(componentWithoutCode.hasCode()).thenReturn(false);

        ConceptReferenceComponentAccessorR4B emptyAccessor =
                new ConceptReferenceComponentAccessorR4B(componentWithoutCode);

        Optional<String> emptyResult = emptyAccessor.getCode();

        assertNotNull("getCode() must never return null", emptyResult);
        assertFalse("getCode() must be empty when the component has no code", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));

        // the underlying component was consulted exactly as implemented
        Mockito.verify(componentWithCode).hasCode();
        Mockito.verify(componentWithCode).getCode();
        Mockito.verify(componentWithoutCode).hasCode();
    }
}
