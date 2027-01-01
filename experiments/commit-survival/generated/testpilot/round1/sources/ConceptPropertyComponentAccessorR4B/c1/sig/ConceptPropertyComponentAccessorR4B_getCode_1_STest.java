package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4b.model.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.CodeableConcept;
import org.hl7.fhir.r4b.model.Coding;
import java.util.Optional;

public class ConceptPropertyComponentAccessorR4B_getCode_1_STest {

    @Test
    public void testGetCode() {
        ConceptPropertyComponent component = new ConceptPropertyComponent();
        CodeableConcept code = new CodeableConcept();
        Coding coding = new Coding();
        coding.setCode("test-code");
        code.addCoding(coding);
        component.setCode(code);

        ConceptPropertyComponentAccessorR4B accessor =
                new ConceptPropertyComponentAccessorR4B(component);

        Optional<String> result = accessor.getCode();

        assertTrue(result.isPresent());
        assertEquals("test-code", result.get());
    }
}
