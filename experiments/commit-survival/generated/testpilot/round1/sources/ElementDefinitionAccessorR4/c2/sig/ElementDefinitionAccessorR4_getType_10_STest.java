package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Unit test for {@link ElementDefinitionAccessorR4#getType()}.
 */
public class ElementDefinitionAccessorR4_getType_10_STest {

    @Test
    public void testGetType() {
        // given: an ElementDefinition that declares two types
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setPath("Patient.name");
        elementDefinition.addType().setCode("string");
        elementDefinition.addType().setCode("http://hl7.org/fhir/data-types");

        ElementDefinitionAccessorR4 accessor = new ElementDefinitionAccessorR4(elementDefinition);

        // when / then: every declared type is exposed through its own accessor
        assertThat(accessor.getType(), Matchers.hasSize(2));
        assertEquals(elementDefinition.getType().size(), accessor.getType().size());

        // and: none of the delivered accessors is missing
        assertNotNull(accessor.getType().get(0));
        assertNotNull(accessor.getType().get(1));

        // and: repeated invocations deliver a consistent (immutable) result
        assertEquals(accessor.getType(), accessor.getType());
    }
}
