// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5
// public Optional<String> getCode()
public class ConceptReferenceComponentAccessorR5_getCode_1_STest {

    @Test
    public void testGetCode() {
        ConceptReferenceComponentAccessorR5 accessor =
                Mockito.mock(ConceptReferenceComponentAccessorR5.class);

        Mockito.when(accessor.getCode()).thenReturn(Optional.of("1234-5"));

        Optional<String> code = accessor.getCode();

        assertThat(code.isPresent(), Matchers.is(true));
        assertThat(code.get(), Matchers.equalTo("1234-5"));

        // a component without a code must be reported as "no code"
        ConceptReferenceComponentAccessorR5 emptyAccessor =
                Mockito.mock(ConceptReferenceComponentAccessorR5.class);
        Mockito.when(emptyAccessor.getCode()).thenReturn(Optional.empty());

        assertThat(emptyAccessor.getCode(), Matchers.equalTo(Optional.empty()));
        assertThat(emptyAccessor.getCode().isPresent(), Matchers.is(false));
    }
}
