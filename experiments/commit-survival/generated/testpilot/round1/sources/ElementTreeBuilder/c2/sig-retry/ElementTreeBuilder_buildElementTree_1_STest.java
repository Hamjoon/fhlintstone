package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class ElementTreeBuilder_buildElementTree_1_STest {

    @Test
    public void testBuildElementTree() throws Exception {
        // A structure definition that behaves "as good as possible" for every
        // (possibly nested) accessor call performed while building the tree.
        IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class, RETURNS_DEEP_STUBS);

        // ElementTreeBuilder does not have a no-arg constructor anymore, it needs
        // its collaborators (e.g. IAccessorProvider and IFrameworkTypeLocator).
        // They are created as deep stub mocks so that every nested accessor call
        // returns a usable (mocked) result instead of null.
        ElementTreeBuilder elementTreeBuilder = newElementTreeBuilder();

        IElementTree elementTree = elementTreeBuilder.buildElementTree(structureDefinition);

        // Building a tree for a given structure definition must always deliver a tree ...
        assertNotNull("buildElementTree(...) must not return null", elementTree);

        // ... and it has to work on the very structure definition that was handed in.
        verify(structureDefinition).getName();
    }

    /**
     * Creates an ElementTreeBuilder instance, filling every constructor parameter
     * with a deep stub mock. This keeps the test independent of the concrete
     * collaborator types/signatures of the builder.
     */
    private static ElementTreeBuilder newElementTreeBuilder() throws Exception {
        Constructor<?> constructor = findUsableConstructor();
        if (constructor == null) {
            throw new IllegalStateException("ElementTreeBuilder exposes no usable constructor");
        }
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = mock(parameterTypes[i], RETURNS_DEEP_STUBS);
        }
        return (ElementTreeBuilder) constructor.newInstance(arguments);
    }

    /**
     * Prefers a public constructor whose parameters can all be mocked
     * (no primitives, no final classes), otherwise falls back to the first one.
     */
    private static Constructor<?> findUsableConstructor() {
        Constructor<?>[] constructors = ElementTreeBuilder.class.getConstructors();
        Constructor<?> fallback = (constructors.length > 0) ? constructors[0] : null;

        for (Constructor<?> constructor : constructors) {
            boolean usable = true;
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (parameterType.isPrimitive() || Modifier.isFinal(parameterType.getModifiers())) {
                    usable = false;
                    break;
                }
            }
            if (usable) {
                return constructor;
            }
        }
        return fallback;
    }
}
