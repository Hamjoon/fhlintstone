// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;

import java.util.Collection;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

/**
 * Tests for {@link FrameworkTypeLocatorBase#determineModelTypes(IElementDefinitionAccessor)}.
 */
public class FrameworkTypeLocatorBase_determineModelTypes_4_STest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // given - an element definition whose collaborators are mocked; because of the deep
        // stubs every traversed component (e.g. the type reference components of the element)
        // delivers no further entries, so the locator has nothing to map.
        IElementDefinitionAccessor element =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        // the object under test - the real implementation of the base class is executed
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // when
        Object modelTypes = locator.determineModelTypes(element);

        // then - the locator always answers with a (possibly empty) collection of mapped types
        assertNotNull("determineModelTypes must never return null", modelTypes);
        assertTrue("the determined model types must be handed out as a collection",
                modelTypes instanceof Collection);
    }
}
