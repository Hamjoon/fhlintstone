// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertNotNull;

/**
 * Tests {@link ElementTreeBuilder#buildElementTree(IStructureDefinitionAccessor, IStructureDefinitionAccessor)}.
 */
public class ElementTreeBuilder_buildElementTree_2_STest {

    @Test
    public void testBuildElementTree() throws Exception {
        // Both structure definitions are plain mocks: accessor methods returning objects yield
        // null and methods returning collections yield empty collections, so the builder is fed
        // an "empty" structure definition hierarchy together with its (equally empty) base.
        IStructureDefinitionAccessor structureDefinition = Mockito.mock(IStructureDefinitionAccessor.class);
        IStructureDefinitionAccessor baseStructure = Mockito.mock(IStructureDefinitionAccessor.class);

        // ElementTreeBuilder requires collaborators (an accessor provider and a framework type
        // locator). They are created as mocks so that the test only depends on the structure
        // definitions that are actually passed into buildElementTree(...).
        ElementTreeBuilder builder = createBuilder();

        // The result is intentionally handled as Object so that this test only relies on the
        // documented contract of buildElementTree(...) and not on the concrete tree implementation.
        Object elementTree = builder.buildElementTree(structureDefinition, baseStructure);

        assertNotNull("buildElementTree() must return an element tree", elementTree);
    }

    /**
     * Creates an {@link ElementTreeBuilder} instance by using its two-argument constructor and
     * supplying mocks for the required collaborators. The collaborator types are resolved
     * reflectively so that this test does not depend on their (internal) package locations.
     */
    private static ElementTreeBuilder createBuilder() throws Exception {
        Constructor<?> fallback = null;

        for (Constructor<?> constructor : ElementTreeBuilder.class.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length != 2) {
                continue;
            }
            if (Modifier.isPublic(constructor.getModifiers())) {
                return (ElementTreeBuilder) instantiate(constructor);
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }

        if (fallback == null) {
            throw new IllegalStateException(
                    "ElementTreeBuilder does not provide a constructor with two parameters");
        }

        return (ElementTreeBuilder) instantiate(fallback);
    }

    private static Object instantiate(Constructor<?> constructor) throws Exception {
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i]);
        }

        return constructor.newInstance(arguments);
    }
}
