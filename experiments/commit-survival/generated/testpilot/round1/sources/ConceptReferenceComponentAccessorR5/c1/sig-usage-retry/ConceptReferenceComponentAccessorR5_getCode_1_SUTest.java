// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.ConceptReference.ConceptReferenceComponent;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConceptReferenceComponentAccessorR5#getCode()}.
 */
public class ConceptReferenceComponentAccessorR5_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // given a concept reference component that carries a code
        final ConceptReferenceComponent component = new ConceptReferenceComponent();
        component.setCode("http://terminology.example.com/code-system#12345");

        final ConceptReferenceComponentAccessorR5 accessor =
                new ConceptReferenceComponentAccessorR5(component);

        // then the code is exposed as a present Optional<String>
        assertThat(
                "The code of the wrapped component is returned as an Optional.",
                accessor.getCode(),
                Matchers.equalTo(Optional.of("http://terminology.example.com/code-system#12345")));

        // and given a component without any code ...
        final ConceptReferenceComponent emptyComponent = new ConceptReferenceComponent();
        final ConceptReferenceComponentAccessorR5 emptyAccessor =
                new ConceptReferenceComponentAccessorR5(emptyComponent);

        // ... the accessor signals the missing value with an empty Optional.
        assertThat(
                "Without a code the accessor returns an empty Optional.",
                emptyAccessor.getCode(),
                Matchers.equalTo(Optional.<String>empty()));
    }
}
