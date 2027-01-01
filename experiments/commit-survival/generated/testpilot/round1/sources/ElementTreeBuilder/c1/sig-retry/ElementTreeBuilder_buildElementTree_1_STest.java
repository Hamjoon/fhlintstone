// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class ElementTreeBuilder_buildElementTree_1_STest {

    @Test
    public void testBuildElementTree() throws Exception {
        // Arrange: a structure definition accessor is the only input of the method under test.
        IStructureDefinitionAccessor structureDefinition = mock(IStructureDefinitionAccessor.class);

        // The builder needs its collaborators (e.g. an accessor provider and a framework type
        // locator) in its constructor - create them dynamically so the test stays independent
        // of their exact location/signature.
        ElementTreeBuilder elementTreeBuilder = createElementTreeBuilder();

        // Act: build the element tree for the given structure definition.
        IElementTree elementTree = elementTreeBuilder.buildElementTree(structureDefinition);

        // Assert: the builder hands back a usable element tree and works with the passed accessor.
        assertNotNull("buildElementTree must return an element tree", elementTree);
        verify(structureDefinition, times(1)).toString();
    }

    /**
     * Creates an {@link ElementTreeBuilder} instance by invoking the first constructor that can
     * be satisfied with mock collaborators.
     */
    private static ElementTreeBuilder createElementTreeBuilder() throws Exception {
        RuntimeException lastError = null;

        for (Constructor<?> constructor : ElementTreeBuilder.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);

                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = mock(parameterTypes[i], RETURNS_DEEP_STUBS);
                }

                return (ElementTreeBuilder) constructor.newInstance(arguments);
            } catch (RuntimeException | InstantiationException | IllegalAccessException
                     | IllegalArgumentException | java.lang.reflect.InvocationTargetException e) {
                lastError = new RuntimeException(e);
            }
        }

        throw new IllegalStateException("Could not instantiate ElementTreeBuilder", lastError);
    }
}
