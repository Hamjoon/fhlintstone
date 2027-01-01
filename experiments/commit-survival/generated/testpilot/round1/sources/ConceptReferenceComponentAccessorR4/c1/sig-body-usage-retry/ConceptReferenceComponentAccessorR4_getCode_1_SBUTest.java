package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConceptReferenceComponentAccessorR4_getCode_1_SBUTest {

    @Test
    public void testGetCode() {
        // given: a concept reference component that carries a code
        final ValueSet.ConceptReferenceComponent component = new ValueSet.ConceptReferenceComponent();
        component.setCode("urn:oid:1.2.276.0.76.11.780");
        component.setDisplay("A coded concept");

        // the accessor requires an IAccessorCache as first constructor argument;
        // reading the code does not need any cached data, therefore no cache is used here
        final ConceptReferenceComponentAccessorR4 accessor =
                new ConceptReferenceComponentAccessorR4(null, component);

        // when
        final Optional<String> code = accessor.getCode();

        // then: the code of the wrapped component is returned
        assertTrue("The code should be present.", code.isPresent());
        assertEquals("urn:oid:1.2.276.0.76.11.780", code.get());
        assertEquals(Optional.of("urn:oid:1.2.276.0.76.11.780"), code);

        // and given: a concept reference component without any code
        final ValueSet.ConceptReferenceComponent codelessComponent = new ValueSet.ConceptReferenceComponent();
        codelessComponent.setDisplay("Only a display, no code.");

        final ConceptReferenceComponentAccessorR4 codelessAccessor =
                new ConceptReferenceComponentAccessorR4(null, codelessComponent);

        // when
        final Optional<String> codelessResult = codelessAccessor.getCode();

        // then: an empty optional is returned
        assertFalse("The code should not be present.", codelessResult.isPresent());
        assertEquals(Optional.empty(), codelessResult);
    }
}
