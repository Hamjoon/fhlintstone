// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public ImmutableList<IExtensionAccessor> getExtensions()
public class StructureDefinitionAccessorR4_getExtensions_8_STest {

    @Test
    public void testGetExtensions() {
        // Cache used by the accessor - mocked so that no external state is required.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, Mockito.RETURNS_SMART_NULLS);

        // A StructureDefinition carrying exactly one extension.
        StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.addExtension(
                new Extension("http://example.org/fhir/StructureDefinition/test-extension"));

        StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(structureDefinition, cache);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // The accessor must never hand out a null container ...
        assertThat(extensions, Matchers.notNullValue());

        // ... and it must expose one accessor per extension of the underlying resource.
        assertThat(extensions, Matchers.hasSize(1));
        assertThat(extensions, Matchers.hasSize(structureDefinition.getExtension().size()));

        // Calling the accessor again must deliver the same extensions (no side effects).
        assertThat(accessor.getExtensions(), Matchers.equalTo(extensions));
    }
}
