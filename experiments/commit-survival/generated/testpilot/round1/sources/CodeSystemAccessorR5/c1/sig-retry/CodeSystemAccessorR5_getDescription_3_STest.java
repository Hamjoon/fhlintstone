package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

// de.fhlintstone.accessors.model.CodeSystemAccessorR5
// public Optional<String> getDescription()
public class CodeSystemAccessorR5_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        // given a code system that carries a description
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("Code system used by the unit tests.");

        // the accessor requires an IAccessorCache as first constructor argument
        CodeSystemAccessorR5 accessor = new CodeSystemAccessorR5(null, codeSystem);

        // when the description is requested
        Optional<String> description = accessor.getDescription();

        // then it is returned wrapped in an Optional
        assertTrue("description should be present", description.isPresent());
        assertEquals("Code system used by the unit tests.", description.get());
        assertThat(description, Matchers.equalTo(Optional.of("Code system used by the unit tests.")));

        // and a code system without a description yields an empty Optional
        CodeSystem codeSystemWithoutDescription = new CodeSystem();
        CodeSystemAccessorR5 accessorWithoutDescription =
                new CodeSystemAccessorR5(null, codeSystemWithoutDescription);

        Optional<String> missingDescription = accessorWithoutDescription.getDescription();
        assertFalse("description should be absent", missingDescription.isPresent());
    }
}
