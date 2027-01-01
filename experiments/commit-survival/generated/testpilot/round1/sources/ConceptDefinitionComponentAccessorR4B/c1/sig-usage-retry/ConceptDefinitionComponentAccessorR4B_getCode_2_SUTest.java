// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class ConceptDefinitionComponentAccessorR4B_getCode_2_SUTest {

    @Test
    public void testGetCode() {
        // given
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        final String expectedCode = "http://hl7.org/fhir/questionnaire-item-enable-behavior#all";

        // ConceptDefinitionComponent is a nested type of CodeSystem in the R4 model
        final CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setCode(expectedCode);

        final ConceptDefinitionComponentAccessorR4B sut =
                new ConceptDefinitionComponentAccessorR4B(cache, component);

        // when
        final Optional<String> code = sut.getCode();

        // then
        assertThat(code.isPresent(), is(true));
        assertThat(code, is(equalTo(Optional.of(expectedCode))));
        assertEquals(expectedCode, code.get());

        // and: a component without a code yields an empty optional
        final CodeSystem.ConceptDefinitionComponent emptyComponent = new CodeSystem.ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4B emptySut =
                new ConceptDefinitionComponentAccessorR4B(cache, emptyComponent);

        assertThat(emptySut.getCode(), is(equalTo(Optional.<String>empty())));
    }
}
