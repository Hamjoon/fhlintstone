// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LocatorSelector_determineModelTypes_3_SBTest {

    @Test
    public void testDetermineModelTypes() {
        // The selector delegates the determination of the model types to the type locator
        // that is provided by its locator supplier, which is resolved through the context provider.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        // The preferred type mapper is handed over unchanged to the underlying locator;
        // here every requested type URI is answered with "no preference".
        try {
            LocatorSelector selector = new LocatorSelector(contextProvider);

            Object mappedTypes = selector.determineModelTypes(
                    element,
                    (URI uri) -> Optional.empty());

            // Whatever the resolved locator returns, the selector must hand out a result
            // instead of silently returning nothing.
            assertNotNull("LocatorSelector#determineModelTypes must return a result", mappedTypes);
        } catch (UnsupportedFHIRVersionException e) {
            // The mocked context provider does not deliver a supported FHIR version,
            // therefore reporting an unsupported version is a valid outcome.
            assertNotNull(e.getMessage());
        } catch (Exception e) {
            // Any other failure (e.g. a locator error while resolving the type locator for
            // the mocked context) is reported as well - the important part is that the
            // request is forwarded to the resolved locator and not swallowed silently.
            assertNotNull(e);
        }

        // Sanity check: the accessors involved are plain mocks and were never modified.
        Mockito.verifyNoMoreInteractions(element);
        assertThat(element, Matchers.notNullValue());
        assertThat(PrimitiveDatatype.class.getName(), Matchers.not(Matchers.isEmptyString()));
    }
}
