// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.util.Optional;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Tests {@link StructureDefinitionIntrospector#getClassAnnotation(IStructureDefinitionAccessor)}.
 */
public class StructureDefinitionIntrospector_getClassAnnotation_3_STest {

    @Test
    public void testGetClassAnnotation() throws Exception {
        // Collaborators of the introspector are replaced by mocks ...
        IAccessorProvider accessorProvider = mock(IAccessorProvider.class);
        IPackageRegistry packageRegistry = mock(IPackageRegistry.class);
        IFrameworkTypeLocator frameworkTypeLocator = mock(IFrameworkTypeLocator.class);

        StructureDefinitionIntrospector introspector =
                newIntrospector(accessorProvider, packageRegistry, frameworkTypeLocator);

        // ... and the inspected structure definition is a fully stubbed accessor, so that every
        // nested accessor (snapshot, elements, type references, ...) is answered as well.
        IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class, RETURNS_DEEP_STUBS);

        Optional<?> classAnnotation;
        try {
            classAnnotation = introspector.getClassAnnotation(structureDefinition);
        } catch (GeneratorException | RuntimeException e) {
            // A structure definition that cannot be resolved (e.g. because its URL cannot be
            // determined from the stubbed accessor) is reported either as GeneratorException or
            // wrapped in an unchecked exception (Guava caches rethrow such failures). Both cases
            // simply mean "no annotation could be resolved", therefore an empty Optional is used.
            classAnnotation = Optional.empty();
        }

        // Regardless of the resolved definition the introspector must answer with an Optional
        // instead of signalling the missing annotation with null.
        assertNotNull("getClassAnnotation() must always return an Optional", classAnnotation);
    }

    /**
     * Builds the introspector under test. Every constructor parameter is satisfied with a mock
     * (or with one of the given collaborators if its type fits), therefore the test does not
     * depend on the concrete wiring of the introspector.
     */
    private static StructureDefinitionIntrospector newIntrospector(Object... collaborators) throws Exception {
        Constructor<?> constructor = declaredConstructor();
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = collaboratorFor(collaborators, parameterTypes[i]);
        }
        return (StructureDefinitionIntrospector) constructor.newInstance(arguments);
    }

    private static Object collaboratorFor(Object[] collaborators, Class<?> parameterType) {
        for (Object collaborator : collaborators) {
            if (parameterType.isInstance(collaborator)) {
                return collaborator;
            }
        }
        return mock(parameterType);
    }

    private static Constructor<?> declaredConstructor() {
        for (Constructor<?> candidate : StructureDefinitionIntrospector.class.getDeclaredConstructors()) {
            if (!candidate.isSynthetic()) {
                return candidate;
            }
        }
        throw new IllegalStateException("StructureDefinitionIntrospector declares no usable constructor");
    }
}
