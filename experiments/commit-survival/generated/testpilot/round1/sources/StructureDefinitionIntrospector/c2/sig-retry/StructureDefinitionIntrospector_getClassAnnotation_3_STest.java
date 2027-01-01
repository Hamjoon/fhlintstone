// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// de.fhlintstone.fhir.StructureDefinitionIntrospector
// public Optional<ClassAnnotation> getClassAnnotation(IStructureDefinitionAccessor structureDefinition)
//             throws GeneratorException
public class StructureDefinitionIntrospector_getClassAnnotation_3_STest {

    @Test
    public void testGetClassAnnotation() throws Exception {
        // A structure definition of a FHIR resource ("Patient") is used as input.
        IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class, RETURNS_DEEP_STUBS);
        // getType()/getName() return Optional<String>, therefore the stubbed values
        // must be wrapped into an Optional as well.
        when(structureDefinition.getType()).thenReturn(Optional.of("Patient"));
        when(structureDefinition.getName()).thenReturn(Optional.of("Patient"));

        StructureDefinitionIntrospector introspector = createIntrospector();

        // The result type is deliberately left unqualified so that the test does not
        // depend on the (possibly nested) location of the annotation model class.
        Optional<?> classAnnotation = introspector.getClassAnnotation(structureDefinition);

        // getClassAnnotation() signals "no annotation available" with an empty Optional,
        // therefore it must never return null itself.
        assertNotNull("getClassAnnotation() must return an Optional, never null", classAnnotation);
    }

    /**
     * StructureDefinitionIntrospector has no no-arg constructor; it requires an
     * IAccessorProvider, an IPackageRegistry and an IFrameworkTypeLocator. Those types are
     * resolved reflectively (their packages are irrelevant for this test), so that every
     * constructor parameter can be filled with a deep stub mock without depending on the
     * exact location of the collaborating interfaces.
     */
    private static StructureDefinitionIntrospector createIntrospector() throws Exception {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            if (constructor == null
                    || candidate.getParameterTypes().length > constructor.getParameterTypes().length) {
                constructor = candidate;
            }
        }
        if (constructor == null) {
            throw new IllegalStateException("StructureDefinitionIntrospector exposes no constructor");
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = mock(parameterTypes[i], RETURNS_DEEP_STUBS);
        }

        return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
    }
}
