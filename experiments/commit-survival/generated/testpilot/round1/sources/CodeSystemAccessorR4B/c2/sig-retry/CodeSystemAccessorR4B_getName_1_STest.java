// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

import org.hl7.fhir.r4b.model.CodeSystem;

// de.fhlintstone.accessors.model.CodeSystemAccessorR4B
// public Optional<String> getName()
public class CodeSystemAccessorR4B_getName_1_STest {

    @Test
    public void testGetName() {
        // given: a R4B CodeSystem resource carrying a display name
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LOINC");

        IAccessorCache cache = Mockito.mock(IAccessorCache.class);
        CodeSystemAccessorR4B accessor = new CodeSystemAccessorR4B(cache, codeSystem);

        // when: the name is read through the accessor
        Optional<String> name = accessor.getName();

        // then: the accessor reports the name of the wrapped resource
        assertNotNull("getName() must never return null", name);
        assertTrue("the name of the wrapped resource must be present", name.isPresent());
        assertThat(name.get(), Matchers.equalTo("LOINC"));

        // and: a resource without a name yields an empty Optional instead of null
        CodeSystem unnamedCodeSystem = new CodeSystem();
        IAccessorCache unnamedCache = Mockito.mock(IAccessorCache.class);
        Optional<String> unnamed = new CodeSystemAccessorR4B(unnamedCache, unnamedCodeSystem).getName();

        assertNotNull("getName() must never return null", unnamed);
        assertFalse("a missing name must be represented as an empty Optional", unnamed.isPresent());
    }
}
