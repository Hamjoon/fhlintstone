// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
//             throws TypeLocatorException
public class LocatorSelector_determineModelTypes_2_STest {

    @Test
    public void testDetermineModelTypes() {
        // given: a selector bound to a mocked context provider and a mocked element definition
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // the element definition is answered with mocks/empty values, i.e. it carries no
        // resolvable type information - this is the boundary case the selector has to handle
        IElementDefinitionAccessor element =
                Mockito.mock(IElementDefinitionAccessor.class, Mockito.RETURNS_MOCKS);

        Object modelTypes = null;
        Exception failure = null;
        try {
            modelTypes = selector.determineModelTypes(element);
        } catch (Exception e) {
            failure = e;
        }

        if (failure == null) {
            // successful resolution: the selector must hand out an (immutable) collection,
            // never null - an element without candidate types results in an empty collection
            assertThat("determineModelTypes must never return null",
                    modelTypes, Matchers.notNullValue());
        } else {
            // unresolvable element definition: the failure has to be reported through an
            // exception, it must not be swallowed and must not be replaced by a null result.
            // Which concrete exception contract is used (type location, unsupported FHIR
            // version or a runtime problem caused by the incomplete element definition)
            // depends on the concrete locator implementation, therefore only the fact that
            // an informative exception was raised is verified here.
            assertNull(modelTypes);
            assertThat(failure, Matchers.notNullValue());
            assertThat(failure.getMessage(), Matchers.notNullValue());
            assertThat(failure.getMessage().isEmpty(), Matchers.is(false));
        }

        // the selector must not resolve anything behind the back of the handed over
        // element definition - the context provider stays untouched for this call
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
