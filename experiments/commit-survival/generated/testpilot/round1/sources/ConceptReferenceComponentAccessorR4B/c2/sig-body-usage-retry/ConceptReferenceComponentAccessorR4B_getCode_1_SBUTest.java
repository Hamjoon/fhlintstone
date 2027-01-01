// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ConceptReference;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

public class ConceptReferenceComponentAccessorR4B_getCode_1_SBUTest {

    @Test
    public void testGetCode() {
        // --- Case 1: the wrapped component carries a code -------------------
        final ConceptReference.Component componentWithCode = new ConceptReference.Component();
        componentWithCode.setCode("LOINC#1234-5");

        final ConceptReferenceComponentAccessorR4B accessorWithCode =
                new ConceptReferenceComponentAccessorR4B(componentWithCode);

        final Optional<String> code = accessorWithCode.getCode();

        assertThat(code, Matchers.notNullValue());
        assertTrue("A present code must be reported.", code.isPresent());
        assertEquals("LOINC#1234-5", code.get());

        // repeated calls must stay stable (no side effects on the component)
        assertThat(accessorWithCode.getCode(), Matchers.is(Optional.of("LOINC#1234-5")));
        assertEquals("LOINC#1234-5", componentWithCode.getCode());

        // --- Case 2: the wrapped component carries no code ------------------
        final ConceptReference.Component componentWithoutCode = new ConceptReference.Component();
        assertFalse("Freshly created component must not have a code.",
                componentWithoutCode.hasCode());

        final ConceptReferenceComponentAccessorR4B accessorWithoutCode =
                new ConceptReferenceComponentAccessorR4B(componentWithoutCode);

        final Optional<String> emptyCode = accessorWithoutCode.getCode();

        assertThat(emptyCode, Matchers.notNullValue());
        assertFalse("Missing code must be mapped to an empty Optional.",
                emptyCode.isPresent());
        assertThat((Optional<?>) emptyCode, Matchers.is(Optional.empty()));
    }
}
