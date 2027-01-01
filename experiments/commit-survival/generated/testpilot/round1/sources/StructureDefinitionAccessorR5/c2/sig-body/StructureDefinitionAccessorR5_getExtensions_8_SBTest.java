// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionAccessorR5_getExtensions_8_SBTest {

    @Test
    public void testGetExtensions() {
        // Mock the cache used by the accessor
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // Build a StructureDefinition holding two extensions
        StructureDefinition structureDefinition = new StructureDefinition();

        Extension firstExtension = new Extension();
        firstExtension.setUrl("http://example.org/fhir/StructureDefinition/test-extension-one");

        Extension secondExtension = new Extension();
        secondExtension.setUrl("http://example.org/fhir/StructureDefinition/test-extension-two");

        structureDefinition.addExtension(firstExtension);
        structureDefinition.addExtension(secondExtension);

        // The cache hands out the accessors for the individual components
        IExtensionAccessor firstAccessor = Mockito.mock(IExtensionAccessor.class);
        IExtensionAccessor secondAccessor = Mockito.mock(IExtensionAccessor.class);

        Mockito.when(cache.getAccessor(firstExtension, IExtensionAccessor.class))
                .thenReturn(firstAccessor);
        Mockito.when(cache.getAccessor(secondExtension, IExtensionAccessor.class))
                .thenReturn(secondAccessor);

        StructureDefinitionAccessorR5 accessor =
                new StructureDefinitionAccessorR5(cache, structureDefinition);

        ImmutableList<IExtensionAccessor> extensions = accessor.getExtensions();

        // Every extension of the StructureDefinition is mapped to its accessor,
        // in the original order
        assertNotNull(extensions);
        assertEquals(2, extensions.size());
        assertThat(extensions, Matchers.contains(firstAccessor, secondAccessor));

        // An empty StructureDefinition results in an empty (but never null) list
        StructureDefinition emptyStructureDefinition = new StructureDefinition();
        StructureDefinitionAccessorR5 emptyAccessor =
                new StructureDefinitionAccessorR5(cache, emptyStructureDefinition);

        assertNotNull(emptyAccessor.getExtensions());
        assertTrue(emptyAccessor.getExtensions().isEmpty());
    }
}
