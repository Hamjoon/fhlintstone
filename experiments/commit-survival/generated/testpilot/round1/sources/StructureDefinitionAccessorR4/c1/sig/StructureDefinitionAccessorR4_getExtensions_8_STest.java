// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.util.List;

import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.StructureDefinitionAccessorR4
// public ImmutableList<IExtensionAccessor> getExtensions()
public class StructureDefinitionAccessorR4_getExtensions_8_STest {

    private static final String FMM_EXTENSION_URL =
            "http://hl7.org/fhir/StructureDefinition/structuredefinition-fmm";
    private static final String CUSTOM_EXTENSION_URL =
            "http://example.org/fhir/StructureDefinition/custom-metadata";

    @Test
    public void testGetExtensions() {
        final IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        // --- case 1: a structure definition without extensions -> empty, but never null ----
        final StructureDefinition withoutExtensions = new StructureDefinition();
        withoutExtensions.setId("StructureDefinitionWithoutExtensions");

        final StructureDefinitionAccessorR4 emptyAccessor =
                new StructureDefinitionAccessorR4(withoutExtensions, accessorCache);

        final List<IExtensionAccessor> noExtensions = emptyAccessor.getExtensions();
        assertNotNull("getExtensions() must never return null", noExtensions);
        assertThat(noExtensions, hasSize(0));

        // --- case 2: a structure definition with extensions -> one accessor per extension --
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setId("MyPatient");
        structureDefinition.setName("MyPatient");
        structureDefinition.setUrl("http://example.org/fhir/StructureDefinition/my-patient");
        structureDefinition.addExtension(new Extension(FMM_EXTENSION_URL, new StringType("1")));
        structureDefinition.addExtension(new Extension(CUSTOM_EXTENSION_URL, new StringType("custom value")));

        final StructureDefinitionAccessorR4 accessor =
                new StructureDefinitionAccessorR4(structureDefinition, accessorCache);

        final List<IExtensionAccessor> extensions = accessor.getExtensions();

        assertNotNull("getExtensions() must never return null", extensions);
        assertThat("one accessor per declared extension is expected", extensions, hasSize(2));

        final StringBuilder foundUrls = new StringBuilder();
        for (final IExtensionAccessor extension : extensions) {
            assertNotNull("no extension accessor may be null", extension);
            foundUrls.append(extension.getUrl()).append('|');
        }

        assertThat(foundUrls.toString(), containsString(FMM_EXTENSION_URL));
        assertThat(foundUrls.toString(), containsString(CUSTOM_EXTENSION_URL));

        // --- case 3: the result is stable and immutable ------------------------------------
        assertThat("repeated calls must deliver the same extensions",
                accessor.getExtensions(), is(equalTo(extensions)));

        try {
            extensions.add(null);
            fail("getExtensions() must return an immutable list");
        } catch (final UnsupportedOperationException expected) {
            // the returned ImmutableList rejects modifications - as expected
        }
    }
}
