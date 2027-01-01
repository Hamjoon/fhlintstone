package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import org.hl7.fhir.r5.model.CodeSystem;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CodeSystemAccessorR5_getName_1_SBUTest {

    @Test
    public void testGetName() {
        final String expectedName = "http://fhlintstone.de/fhir/CodeSystem/test";

        // --- case 1: the wrapped CodeSystem carries a name -------------------
        CodeSystem namedCodeSystem = new CodeSystem();
        namedCodeSystem.setName(expectedName);

        // the accessor requires an IAccessorCache plus the wrapped CodeSystem
        CodeSystemAccessorR5 namedAccessor = new CodeSystemAccessorR5(null, namedCodeSystem);

        Optional<String> name = namedAccessor.getName();

        assertThat(name, Matchers.notNullValue());
        assertTrue("getName() should return a present Optional for a named CodeSystem", name.isPresent());
        assertThat(name, Matchers.equalTo(Optional.of(expectedName)));
        assertEquals(expectedName, name.get());

        // --- case 2: the wrapped CodeSystem has no name ----------------------
        CodeSystem unnamedCodeSystem = new CodeSystem();
        assertFalse("precondition: the CodeSystem must not have a name", unnamedCodeSystem.hasName());

        CodeSystemAccessorR5 unnamedAccessor = new CodeSystemAccessorR5(null, unnamedCodeSystem);

        Optional<String> emptyName = unnamedAccessor.getName();

        assertThat(emptyName, Matchers.notNullValue());
        assertFalse("getName() should return an empty Optional for an unnamed CodeSystem", emptyName.isPresent());
        assertThat(emptyName, Matchers.equalTo(Optional.<String>empty()));
    }
}
