// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;

import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;

import org.mockito.Mockito;

/**
 * Tests for {@link StructureDefinitionIntrospector#getExtensionType(IStructureDefinitionAccessor)}.
 */
public class StructureDefinitionIntrospector_getExtensionType_1_STest {

    @Test
    public void testGetExtensionType() throws Exception {
        final StructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector();

        // A completely unconfigured accessor: it carries no identifier, no url, no type and no
        // elements at all, so it cannot describe an extension type.
        final IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);

        Object extensionType = null;
        try {
            extensionType = introspector.getExtensionType(accessor);
        } catch (GeneratorException incompleteDefinition) {
            // Reporting the unusable definition through a GeneratorException is a valid answer,
            // in that case no extension type is delivered at all.
            extensionType = null;
        }

        assertNull("An undefined structure definition must not yield an extension type.", extensionType);
    }
}
