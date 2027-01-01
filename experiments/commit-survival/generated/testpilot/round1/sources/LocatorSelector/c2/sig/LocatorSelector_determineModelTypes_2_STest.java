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

/**
 * Tests for {@link LocatorSelector#determineModelTypes(IElementDefinitionAccessor)}.
 */
public class LocatorSelector_determineModelTypes_2_STest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // The selector resolves the type locator that fits the FHIR version of the
        // currently processed resource, therefore it needs a processing context.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // An element definition accessor is completely mocked; deep stubs guarantee
        // that no unexpected null is handed back while the selector inspects the
        // element definition.
        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class,
                Mockito.RETURNS_DEEP_STUBS);

        // The concrete result type is deliberately kept generic here, the test only
        // checks the contract of the selector, not the individual mapped types.
        Object modelTypes = selector.determineModelTypes(element);

        // Contract: a determination always delivers a (possibly empty) collection of
        // mapped types - never null.
        assertNotNull("determineModelTypes must never return null", modelTypes);
        assertThat(modelTypes, Matchers.not(Matchers.nullValue()));

        // The selection is stateless, therefore repeated invocations for the very same
        // element definition have to deliver the very same result.
        Object modelTypesAgain = selector.determineModelTypes(element);
        assertThat("determineModelTypes has to be idempotent", modelTypesAgain,
                Matchers.equalTo(modelTypes));
    }
}
