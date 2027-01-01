// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5
// public Optional<String> getCode()
public class ConceptDefinitionComponentAccessorR5_getCode_2_STest {

    @Test
    public void testGetCode() {
        // given
        CodeSystem.ConceptDefinitionComponent component = new CodeSystem.ConceptDefinitionComponent();
        component.setCode("8867-4");

        ConceptDefinitionComponentAccessorR5 accessor = new ConceptDefinitionComponentAccessorR5(component);

        // when
        Optional<String> code = accessor.getCode();

        // then
        assertNotNull("getCode() must never return null", code);
        assertTrue("A component with a code must return a present Optional", code.isPresent());
        assertEquals("8867-4", code.get());
        assertThat(accessor.getCode(), Matchers.equalTo(Optional.of("8867-4")));

        // a component without a code results in an empty Optional
        CodeSystem.ConceptDefinitionComponent emptyComponent = new CodeSystem.ConceptDefinitionComponent();
        ConceptDefinitionComponentAccessorR5 emptyAccessor = new ConceptDefinitionComponentAccessorR5(emptyComponent);

        Optional<String> emptyCode = emptyAccessor.getCode();
        assertNotNull("getCode() must never return null", emptyCode);
        assertFalse("A component without a code must return an empty Optional", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.equalTo(Optional.empty()));
    }
}
