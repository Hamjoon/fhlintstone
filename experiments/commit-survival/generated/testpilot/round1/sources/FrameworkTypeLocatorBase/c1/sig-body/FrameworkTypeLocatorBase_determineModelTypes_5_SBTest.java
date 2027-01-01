// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class FrameworkTypeLocatorBase_determineModelTypes_5_SBTest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // FrameworkTypeLocatorBase is an abstract base class - create a mock that delegates
        // to the real implementation so that determineModelTypes(...) is actually executed.
        final FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // An element definition that carries no type information at all. According to the
        // quoted FHIR specification the type of an element may be left blank (e.g. in a
        // differential constraint), in which case the locator cannot contribute any mapped
        // types and simply returns an empty collection.
        final IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);
        Mockito.doReturn(Optional.empty()).when(element).getId();
        Mockito.doReturn(Collections.emptyList()).when(element).getType();

        // The preferred type mapper is irrelevant here - it is never consulted because the
        // element has no types to resolve. The lambda is passed untyped so that no external
        // type names have to be referenced.
        final var result = locator.determineModelTypes(element, uri -> Optional.empty());

        assertNotNull("determineModelTypes must never return null", result);
        assertTrue("An element without type information must yield no mapped types", result.isEmpty());
        assertEquals("An element without type information must yield no mapped types", 0, result.size());

        // Sanity check: the element really was inspected for its types.
        Mockito.verify(element).getType();
    }
}
