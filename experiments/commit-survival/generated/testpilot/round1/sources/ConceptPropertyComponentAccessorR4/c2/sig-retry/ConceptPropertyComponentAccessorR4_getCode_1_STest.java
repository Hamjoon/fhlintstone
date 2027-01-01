package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4
// public Optional<String> getCode()
public class ConceptPropertyComponentAccessorR4_getCode_1_STest {

    @Test
    public void testGetCode() {
        final String expectedCode = "urn:test:concept-property#active";

        // build the wrapped FHIR R4 element (CodeSystem.concept.property)
        CodeSystem.ConceptPropertyComponent component = new CodeSystem.ConceptPropertyComponent();
        component.setCode(expectedCode);

        // build the accessor under test, the cache is not needed for this value
        // (the accessor takes the cache as first and the wrapped element as second argument)
        ConceptPropertyComponentAccessorR4 accessor =
                new ConceptPropertyComponentAccessorR4(Mockito.mock(IAccessorCache.class), component);

        Optional<String> code = accessor.getCode();

        // the accessor must never return null, but an Optional
        assertThat("getCode() must return an Optional", code, Matchers.notNullValue());

        // the Optional must carry the code of the wrapped component
        assertThat("getCode() must return the code of the wrapped component",
                code, Matchers.equalTo(Optional.of(expectedCode)));
        assertTrue("the Optional must be present", code.isPresent());
        assertEquals(expectedCode, code.get());
    }
}
