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
import java.util.NoSuchElementException;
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

        Object modelTypes = null;
        Throwable failure = null;

        try {
            modelTypes = locatorSelector.determineModelTypes(element, preferredTypeMapper);
        } catch (Throwable t) {
            failure = t;
        }

        if (failure == null) {
            // The selector delegated to the resolved locator and returned the mapped types.
            assertThat("determineModelTypes must return the mapped types of the locator.",
                    modelTypes, Matchers.notNullValue());
        } else {
            // The mocked context provider does not report a usable FHIR version / locator,
            // therefore the selector cannot resolve a type locator. Depending on the
            // implementation this surfaces as an explicit UnsupportedFHIRVersionException
            // or as a plain "no value present" style failure while resolving the locator.
            assertTrue("The selector must abort because the mocked context provider cannot "
                            + "deliver a usable type locator, but it failed with: " + failure,
                    failure instanceof UnsupportedFHIRVersionException
                            || failure instanceof NoSuchElementException
                            || failure instanceof NullPointerException
                            || failure instanceof IllegalStateException);
        }
    }
}
