// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B
// public Optional<String> getBaseDefinition()
public class StructureDefinitionAccessorR4B_getBaseDefinition_5_STest {

    @Test
    public void testGetBaseDefinition() {
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, Mockito.RETURNS_DEEP_STUBS);

        // --- case 1: the StructureDefinition declares a base definition ---
        final String expectedBaseDefinition = "http://hl7.org/fhir/StructureDefinition/DomainResource";

        final StructureDefinition resourceWithBase = new StructureDefinition();
        resourceWithBase.setId("test-structure-with-base");
        resourceWithBase.setUrl("http://example.org/StructureDefinition/test-with-base");
        resourceWithBase.setName("TestWithBase");
        resourceWithBase.setBaseDefinition(expectedBaseDefinition);

        final StructureDefinitionAccessorR4B accessorWithBase =
                new StructureDefinitionAccessorR4B(cache, resourceWithBase);

        final Optional<String> resultWithBase = accessorWithBase.getBaseDefinition();

        assertNotNull("getBaseDefinition() must never return null", resultWithBase);
        assertThat(resultWithBase.isPresent(), Matchers.is(true));
        assertThat(resultWithBase.get(), Matchers.equalTo(expectedBaseDefinition));
        assertThat(resultWithBase, Matchers.equalTo(Optional.of(expectedBaseDefinition)));

        // repeated calls must deliver a stable result
        assertThat(accessorWithBase.getBaseDefinition(), Matchers.equalTo(resultWithBase));

        // --- case 2: the StructureDefinition has no base definition ---
        final StructureDefinition resourceWithoutBase = new StructureDefinition();
        resourceWithoutBase.setId("test-structure-without-base");
        resourceWithoutBase.setUrl("http://example.org/StructureDefinition/test-without-base");
        resourceWithoutBase.setName("TestWithoutBase");

        final StructureDefinitionAccessorR4B accessorWithoutBase =
                new StructureDefinitionAccessorR4B(cache, resourceWithoutBase);

        final Optional<String> resultWithoutBase = accessorWithoutBase.getBaseDefinition();

        assertNotNull("getBaseDefinition() must never return null", resultWithoutBase);
        assertThat(resultWithoutBase.isPresent(), Matchers.is(false));
        assertThat(resultWithoutBase, Matchers.equalTo(Optional.empty()));
    }
}
