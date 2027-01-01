// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

// de.fhlintstone.fhir.elements.ElementTreeBuilder
// public IElementTree buildElementTree(IStructureDefinitionAccessor structureDefinition)
public class ElementTreeBuilder_buildElementTree_1_SBTest {

    @Test
    public void testBuildElementTree() throws Exception {
        // A fully stubbed out structure definition: every nested accessor call returns
        // another mock instead of null, so the builder can walk the definition safely.
        final IStructureDefinitionAccessor structureDefinition =
                mock(IStructureDefinitionAccessor.class, RETURNS_DEEP_STUBS);

        // ElementTreeBuilder requires its collaborators (IAccessorProvider,
        // IFrameworkTypeLocator) - they are supplied as deep stubbed mocks.
        final ElementTreeBuilder builder = createBuilder();

        final IElementTree elementTree = builder.buildElementTree(structureDefinition);

        // The builder must always hand back a materialised tree ...
        assertNotNull("buildElementTree must not return null", elementTree);

        // ... which is an ElementTree ...
        assertThat(elementTree, instanceOf(ElementTree.class));

        // ... and never null.
        assertThat(elementTree, notNullValue());
    }

    /**
     * Creates the builder under test, filling every constructor parameter with a
     * deeply stubbed mock so that no collaborator can be null while the tree is built.
     */
    private static ElementTreeBuilder createBuilder() throws Exception {
        Constructor<?> target = null;
        for (final Constructor<?> constructor : ElementTreeBuilder.class.getDeclaredConstructors()) {
            if (target == null || constructor.getParameterCount() > target.getParameterCount()) {
                target = constructor;
            }
        }

        assertNotNull("ElementTreeBuilder must provide a constructor", target);
        target.setAccessible(true);

        final Class<?>[] parameterTypes = target.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = mock(parameterTypes[i], RETURNS_DEEP_STUBS);
        }

        return (ElementTreeBuilder) target.newInstance(arguments);
    }
}
