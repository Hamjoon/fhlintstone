// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Function;

/**
 * Tests {@link FrameworkTypeLocatorBase#determineModelTypes(IElementDefinitionAccessor, Function)}.
 */
public class FrameworkTypeLocatorBase_determineModelTypes_5_STest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // FrameworkTypeLocatorBase is an abstract base class, therefore the object
        // under test is created with Mockito while the real implementation of
        // determineModelTypes(...) is executed (CALLS_REAL_METHODS).
        FrameworkTypeLocatorBase locator =
                Mockito.mock(FrameworkTypeLocatorBase.class, Mockito.CALLS_REAL_METHODS);

        // The element definition does not contain any type reference component:
        // every accessor of the mock answers with an empty collection resp. a
        // mock, so there is nothing the locator is able to map.
        IElementDefinitionAccessor element =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_DEEP_STUBS);

        // The preferred type mapper is only consulted for types which are
        // referenced by the element.  Answering with an empty Optional keeps
        // every (unexpected) call safe.
        @SuppressWarnings("rawtypes")
        Function preferredTypeMapper = uri -> Optional.empty();

        Object result = locator.determineModelTypes(element, preferredTypeMapper);

        assertThat("determineModelTypes must always return a result",
                result, Matchers.notNullValue());
        assertTrue("the locator must return a collection of mapped types",
                result instanceof Collection);

        Collection<?> mappedTypes = (Collection<?>) result;
        assertTrue("an element without type references must not be mapped to any type",
                mappedTypes.isEmpty());
    }
}
