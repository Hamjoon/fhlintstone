package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ElementTreeBuilder_buildElementTree_1_SBTest {

    @Test
    public void testBuildElementTree() throws Exception {
        // Deep stubs guarantee that chained calls on the mocked structure
        // definition never return null (collections are returned empty).
        IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        ElementTreeBuilder builder = createBuilder();
        assertNotNull(builder);

        IElementTree tree = builder.buildElementTree(structureDefinition);

        assertNotNull(tree);
        assertNotNull(tree.getRootNode());
    }

    /**
     * Creates the {@link ElementTreeBuilder} with mocked collaborators.
     * <p>
     * The constructor of {@code ElementTreeBuilder} requires an
     * {@code IAccessorProvider} and an {@code IFrameworkTypeLocator}.  Those
     * dependencies are created dynamically (via reflection) so that this test
     * does not depend on the concrete packages of the injected collaborators.
     */
    private static ElementTreeBuilder createBuilder() throws Exception {
        Constructor<?> constructor = findConstructor();
        assertNotNull("ElementTreeBuilder must provide a constructor", constructor);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createMock(parameterTypes[i]);
        }

        constructor.setAccessible(true);
        return (ElementTreeBuilder) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        Constructor<?>[] constructors = ElementTreeBuilder.class.getDeclaredConstructors();
        Constructor<?> fallback = constructors.length > 0 ? constructors[0] : null;
        for (Constructor<?> constructor : constructors) {
            if (constructor.getParameterTypes().length == 2) {
                return constructor;
            }
        }
        return fallback;
    }

    private static Object createMock(Class<?> type) {
        if (type == null || type.isPrimitive()) {
            return null;
        }
        try {
            return Mockito.mock(type, Mockito.RETURNS_DEEP_STUBS);
        } catch (Throwable t) {
            // Fall back to "no mock" if the type cannot be mocked.
            return null;
        }
    }
}
