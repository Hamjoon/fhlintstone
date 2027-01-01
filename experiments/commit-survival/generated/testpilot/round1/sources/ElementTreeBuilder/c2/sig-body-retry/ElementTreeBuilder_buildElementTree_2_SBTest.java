// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

public class ElementTreeBuilder_buildElementTree_2_SBTest {

    @Test
    public void testBuildElementTree() throws Throwable {
        // Given: a structure definition and its base structure definition.
        // Both accessors are untyped mocks, so every collection returning
        // accessor method delivers an empty collection by default, which means
        // the builder has no element definitions to descend into.
        final IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class);
        final IStructureDefinitionAccessor baseStructure =
                mock(IStructureDefinitionAccessor.class);

        // The builder requires its collaborators (an accessor provider and a
        // framework type locator). They are supplied as mocks as well, so the
        // builder can be instantiated without knowing their concrete types.
        final ElementTreeBuilder builder = newBuilder();

        // When: the element tree is built from the structure definition and the
        // base structure definition.
        final IElementTree tree = builder.buildElementTree(structureDefinition, baseStructure);

        // Then: a (non null) element tree is returned even though neither
        // structure definition provides any element definitions.
        assertNotNull("buildElementTree must never return null", tree);
    }

    /**
     * Creates an {@link ElementTreeBuilder} instance by reflecting over its
     * constructor and supplying mocks for all of its required collaborators.
     */
    private static ElementTreeBuilder newBuilder() throws Throwable {
        Constructor<?> constructor = null;
        for (Constructor<?> candidate : ElementTreeBuilder.class.getConstructors()) {
            if (candidate.getParameterTypes().length > 0) {
                constructor = candidate;
                break;
            }
        }
        if (constructor == null) {
            throw new IllegalStateException(
                    "No suitable constructor found in " + ElementTreeBuilder.class.getName());
        }

        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = mock(parameterTypes[i]);
        }

        try {
            return (ElementTreeBuilder) constructor.newInstance(arguments);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
