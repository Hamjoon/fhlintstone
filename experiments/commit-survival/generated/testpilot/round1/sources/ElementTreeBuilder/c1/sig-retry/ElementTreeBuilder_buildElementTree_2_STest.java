// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir.elements;

import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;

/**
 * Tests {@link ElementTreeBuilder#buildElementTree(
 * de.fhlintstone.accessors.model.IStructureDefinitionAccessor,
 * de.fhlintstone.accessors.model.IStructureDefinitionAccessor)}.
 */
public class ElementTreeBuilder_buildElementTree_2_STest {

    /**
     * Tests {@link ElementTreeBuilder#buildElementTree(de.fhlintstone.accessors.model.IStructureDefinitionAccessor, de.fhlintstone.accessors.model.IStructureDefinitionAccessor)}.
     *
     * <p>The builder is fed two (mocked) structure definitions - one describing the structure itself and one
     * describing its base structure. Building the tree must not fail and must always deliver a usable
     * (non null) element tree, even if the supplied structure definitions carry no further information.</p>
     */
    @Test
    public void testBuildElementTree() throws Exception {
        // arrange - two mocked structure definitions, the first one is the derived, the second one the base structure
        IStructureDefinitionAccessor structureDefinition =
                Mockito.mock(IStructureDefinitionAccessor.class, Mockito.RETURNS_SMART_NULLS);
        IStructureDefinitionAccessor baseStructure =
                Mockito.mock(IStructureDefinitionAccessor.class, Mockito.RETURNS_SMART_NULLS);

        // the builder needs its technical collaborators (e.g. an accessor provider and a framework type locator),
        // therefore it is created through its declared constructor using mocked dependencies
        ElementTreeBuilder builder = createBuilder();

        // act
        IElementTree elementTree = builder.buildElementTree(structureDefinition, baseStructure);

        // assert - a tree is built and handed back to the caller
        assertNotNull("buildElementTree() must never return null.", elementTree);

        // sanity check that the supplied structure definitions really are the mocked instances used above
        assertTrue("structureDefinition must be a mock.",
                Mockito.mockingDetails(structureDefinition).isMock());
        assertTrue("baseStructure must be a mock.",
                Mockito.mockingDetails(baseStructure).isMock());
    }

    /**
     * Creates an {@link ElementTreeBuilder} instance by resolving its constructor dynamically and supplying
     * mocked arguments for every declared parameter. This keeps the test independent of the exact
     * collaborator types (and their packages) the builder depends on.
     */
    private ElementTreeBuilder createBuilder() throws Exception {
        Constructor<?> constructor = resolveConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = Mockito.mock(parameterTypes[i], Mockito.RETURNS_SMART_NULLS);
        }
        constructor.setAccessible(true);
        return (ElementTreeBuilder) constructor.newInstance(arguments);
    }

    private Constructor<?> resolveConstructor() {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : ElementTreeBuilder.class.getConstructors()) {
            if (chosen == null || candidate.getParameterCount() > chosen.getParameterCount()) {
                chosen = candidate;
            }
        }
        if (chosen == null) {
            throw new IllegalStateException(
                    "ElementTreeBuilder does not expose a usable public constructor.");
        }
        return chosen;
    }
}
