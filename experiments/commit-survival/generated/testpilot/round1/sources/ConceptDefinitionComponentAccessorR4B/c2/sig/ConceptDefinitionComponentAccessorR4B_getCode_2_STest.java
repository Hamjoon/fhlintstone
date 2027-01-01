// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.ConceptDefinitionComponent;
import org.junit.Test;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR4B_getCode_2_STest {

    @Test
    public void testGetCode() {
        // given: a concept definition component carrying a code
        final ConceptDefinitionComponent component = new ConceptDefinitionComponent();
        component.setCode("1234-5");

        final ConceptDefinitionComponentAccessorR4B accessor =
                new ConceptDefinitionComponentAccessorR4B(component);

        // when / then: the code is exposed as a present optional
        final Optional<String> code = accessor.getCode();

        assertTrue("getCode() must return a non-null Optional", code.isPresent());
        assertThat(code, Matchers.equalTo(Optional.of("1234-5")));
        assertEquals("1234-5", code.get());

        // and: a component without a code yields an empty optional
        final ConceptDefinitionComponent emptyComponent = new ConceptDefinitionComponent();
        final ConceptDefinitionComponentAccessorR4B emptyAccessor =
                new ConceptDefinitionComponentAccessorR4B(emptyComponent);

        assertThat(emptyAccessor.getCode(), Matchers.equalTo(Optional.<String>empty()));
    }
}
