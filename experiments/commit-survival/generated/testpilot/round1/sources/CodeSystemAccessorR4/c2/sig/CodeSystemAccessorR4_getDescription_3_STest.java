package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4.model.CodeSystem;

import java.util.Optional;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4
// public Optional<String> getDescription()
public class CodeSystemAccessorR4_getDescription_3_STest {

    @Test
    public void testGetDescription() {
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // a code system that carries a description
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setDescription("This code system describes the test codes.");

        CodeSystemAccessorR4 accessor = new CodeSystemAccessorR4(codeSystem, cache);

        Optional<String> description = accessor.getDescription();

        assertNotNull("getDescription() must never return null", description);
        assertTrue("description must be present", description.isPresent());
        assertThat(description.get(), Matchers.equalTo("This code system describes the test codes."));

        // a code system without a description results in an empty Optional
        CodeSystem emptyCodeSystem = new CodeSystem();
        CodeSystemAccessorR4 emptyAccessor = new CodeSystemAccessorR4(emptyCodeSystem, cache);

        Optional<String> emptyDescription = emptyAccessor.getDescription();

        assertNotNull("getDescription() must never return null", emptyDescription);
        assertThat(emptyDescription, Matchers.equalTo(Optional.<String>empty()));
    }
}
