// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getCode_1_SBUTest {

    @Test
    public void testGetCode() {
        // given: a shared accessor cache and a component that does carry a code
        final var cache = Mockito.mock(IAccessorCache.class);

        final var codedComponent = Mockito.mock(ConceptReferenceComponent.class);
        Mockito.when(codedComponent.hasCode()).thenReturn(true);
        Mockito.when(codedComponent.getCode()).thenReturn("123456789");

        final var codedAccessor = new ConceptReferenceComponentAccessorR4B(codedComponent, cache);

        // when / then: the code of the component is handed out as optional value
        final var code = codedAccessor.getCode();
        assertThat(code.isPresent(), Matchers.is(true));
        assertThat(code, Matchers.equalTo(Optional.of("123456789")));
        assertThat(code.get(), Matchers.is("123456789"));

        // given: a component that does not carry any code at all
        final var codelessComponent = Mockito.mock(ConceptReferenceComponent.class);
        Mockito.when(codelessComponent.hasCode()).thenReturn(false);

        final var codelessAccessor = new ConceptReferenceComponentAccessorR4B(codelessComponent, cache);

        // when / then: an empty optional is returned instead of a code
        final var missingCode = codelessAccessor.getCode();
        assertThat(missingCode.isPresent(), Matchers.is(false));
        assertThat(missingCode, Matchers.equalTo(Optional.empty()));
    }
}
