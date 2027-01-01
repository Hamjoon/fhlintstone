package de.fhlintstone.accessors.model;

import java.util.Optional;

import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CodeSystemAccessorR4_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Arrange: build a R4 CodeSystem carrying a "name" element
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        // Act: wrap it in the accessor under test and read the name
        // The accessor requires an IAccessorCache plus the wrapped resource.
        // getName() only reads the resource itself, so no cache instance is needed here.
        CodeSystemAccessorR4 sut = new CodeSystemAccessorR4(null, codeSystem);
        Optional<String> name = sut.getName();

        // Assert: the accessor exposes the name as a present Optional
        assertThat(name, Matchers.notNullValue());
        assertTrue("Expected a name to be present", name.isPresent());
        assertEquals("LOINC", name.get());
    }
}
