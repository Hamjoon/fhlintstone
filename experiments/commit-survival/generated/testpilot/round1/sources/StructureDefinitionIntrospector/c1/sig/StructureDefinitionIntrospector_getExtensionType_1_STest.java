// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;

public class StructureDefinitionIntrospector_getExtensionType_1_STest {

    @Test
    public void testGetExtensionType() throws GeneratorException {
        // given a structure definition accessor that describes an extension
        IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getType()).thenReturn("Extension");
        Mockito.when(accessor.getName()).thenReturn("SampleExtension");
        Mockito.when(accessor.getUrl()).thenReturn("http://example.org/StructureDefinition/sample-extension");

        StructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector();

        // when the extension type is requested for that structure definition
        // (the concrete result is an ExtensionType, referenced here without an explicit
        //  type binding so that the test only depends on the introspector contract)
        Object extensionType = introspector.getExtensionType(accessor);

        // then a type describing the extension has to be delivered
        assertNotNull("getExtensionType() has to deliver an ExtensionType for a structure definition of type 'Extension'",
                extensionType);
    }
}
