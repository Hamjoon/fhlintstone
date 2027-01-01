// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.assertNotNull;

public class StructureDefinitionIntrospector_getExtensionType_1_STest {

    @Test
    public void testGetExtensionType() throws Exception {
        // given a structure definition accessor that describes an extension
        // (getType()/getName()/getUrl() deliver java.util.Optional<String>)
        IStructureDefinitionAccessor accessor = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(accessor.getType()).thenReturn(Optional.of("Extension"));
        Mockito.when(accessor.getName()).thenReturn(Optional.of("SampleExtension"));
        Mockito.when(accessor.getUrl()).thenReturn(Optional.of("http://example.org/StructureDefinition/sample-extension"));

        // the introspector requires its collaborators (accessor provider, package registry,
        // framework type locator) - they are supplied as mocks so that no real resources are needed
        StructureDefinitionIntrospector introspector = newIntrospector();

        // when the extension type is requested for that structure definition
        // (the concrete result is an ExtensionType, referenced here without an explicit
        //  type binding so that the test only depends on the introspector contract)
        Object extensionType = introspector.getExtensionType(accessor);

        // then a type describing the extension has to be delivered
        assertNotNull("getExtensionType() has to deliver an ExtensionType for a structure definition of type 'Extension'",
                extensionType);
    }

    /**
     * Creates the introspector under test, filling every constructor parameter with a mock
     * so that the collaborator types do not have to be referenced explicitly.
     */
    private static StructureDefinitionIntrospector newIntrospector() throws Exception {
        Constructor<?>[] constructors = StructureDefinitionIntrospector.class.getDeclaredConstructors();
        Constructor<?> constructor = constructors[0];
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i].isPrimitive()) {
                arguments[i] = Mockito.mock(Object.class);
            } else {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            }
        }

        return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
    }
}
