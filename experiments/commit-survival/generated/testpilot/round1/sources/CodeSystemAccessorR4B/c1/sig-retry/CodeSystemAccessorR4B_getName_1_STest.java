// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.Optional;

import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import org.hl7.fhir.r4b.model.CodeSystem;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getName()
public class CodeSystemAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() {
        // given a R4B CodeSystem carrying a name
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(accessorCache, codeSystem);

        // when the name is requested
        Optional<String> name = accessor.getName();

        // then it is delivered as a present Optional holding the resource name
        assertNotNull("getName() must never return null", name);
        assertTrue("getName() must be present for a named CodeSystem", name.isPresent());
        assertEquals("LOINC", name.get());
        assertThat(name, Matchers.<Optional<String>>equalTo(Optional.of("LOINC")));

        // and a CodeSystem without a name yields an empty Optional instead of null
        CodeSystem unnamedCodeSystem = new CodeSystem();
        IAccessorCache unnamedAccessorCache = Mockito.mock(IAccessorCache.class);
        Optional<String> unnamedName = new CodeSystemAccessorR4B(unnamedAccessorCache, unnamedCodeSystem).getName();

        assertNotNull("getName() must never return null", unnamedName);
        assertFalse("getName() must be empty for an unnamed CodeSystem", unnamedName.isPresent());
        assertThat(unnamedName, Matchers.<Optional<String>>equalTo(Optional.empty()));
    }
}
