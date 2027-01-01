// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4b.model.ElementDefinition;

public class ElementTypeRefComponentAccessorR4B_getCode_1_SUTest {

    @Test
    public void testGetCode() {
        // given
        final var typeRefComponent = new ElementDefinition.TypeRefComponent();
        final var expectedCode = "http://hl7.org/fhir/resource-types";
        typeRefComponent.setCode(expectedCode);

        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final var sut = new ElementTypeRefComponentAccessorR4B(cache, typeRefComponent);

        // when
        final var actualCode = sut.getCode();

        // then
        assertThat(actualCode, Matchers.instanceOf(Optional.class));
        assertThat(actualCode.isPresent(), Matchers.is(true));
        assertThat(actualCode.get(), Matchers.is(expectedCode));
        assertThat(actualCode, Matchers.equalTo(Optional.of(expectedCode)));
    }
}
