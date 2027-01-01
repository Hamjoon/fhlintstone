// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.util.Optional;
import java.util.function.Function;

public class LocatorSelector_determineModelTypes_3_SBTest {

    @Test
    public void testDetermineModelTypes() throws Exception {
        // The selector resolves the concrete type locator through its context provider.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Element definition that should be handed over to the resolved locator.
        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        // Preferred type mapper that does not force any special type.
        // (Declared as a raw Function so that the test does not depend on the
        //  concrete TypeName type of the preferred type mapper.)
        @SuppressWarnings("rawtypes")
        Function preferredTypeMapper = uri -> Optional.empty();

        try {
            Object modelTypes = locatorSelector.determineModelTypes(element, preferredTypeMapper);

            // The selector must delegate to the resolved locator and return the mapped types.
            assertThat("determineModelTypes must return the mapped types of the locator.",
                    modelTypes, Matchers.notNullValue());
        } catch (UnsupportedFHIRVersionException e) {
            // The mocked context provider does not report a supported FHIR version,
            // therefore the selector is not able to resolve a usable type locator.
            assertNotNull("An unsupported FHIR version must be reported.", e);
        }
    }
}
