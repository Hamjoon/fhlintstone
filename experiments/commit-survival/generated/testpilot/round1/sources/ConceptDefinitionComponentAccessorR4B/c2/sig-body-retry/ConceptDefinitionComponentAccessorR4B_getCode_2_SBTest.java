package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.hl7.fhir.r4.model.CodeSystem;
import java.util.Optional;

public class ConceptDefinitionComponentAccessorR4B_getCode_2_SBTest {

    @Test
    public void testGetCode() {
        CodeSystem.ConceptDefinitionComponent conceptWithCode =
                new CodeSystem.ConceptDefinitionComponent();
        conceptWithCode.setCode("12345-6");

        ConceptDefinitionComponentAccessorR4B accessorWithCode =
                new ConceptDefinitionComponentAccessorR4B(conceptWithCode);
        assertThat(accessorWithCode.getCode(), Matchers.equalTo(Optional.of("12345-6")));

        CodeSystem.ConceptDefinitionComponent conceptWithoutCode =
                new CodeSystem.ConceptDefinitionComponent();

        ConceptDefinitionComponentAccessorR4B accessorWithoutCode =
                new ConceptDefinitionComponentAccessorR4B(conceptWithoutCode);
        assertThat(accessorWithoutCode.getCode(), Matchers.equalTo(Optional.empty()));
    }
}
