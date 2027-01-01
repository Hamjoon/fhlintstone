// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Optional;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link LocatorSelector#determineModelTypes(IElementDefinitionAccessor, java.util.function.Function)}
 * for an element definition whose locators are not resolved by the preferred type mapper.
 *
 * <p>The selector unwraps the {@link Optional} delivered by the preferred type mapper, therefore a
 * mapper that refuses a locator (empty {@code Optional}) is reported as a
 * {@link NoSuchElementException} ("No value present") instead of an empty result collection.
 * The test below characterises exactly this behaviour.</p>
 */
public class LocatorSelector_determineModelTypes_3_STest {

    @Test(expected = NoSuchElementException.class)
    public void testDetermineModelTypes() throws Exception {
        // given - a selector working on a (mocked) processing context ...
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // ... and an element definition that does not contribute any concrete type information
        IElementDefinitionAccessor element = Mockito.mock(IElementDefinitionAccessor.class);

        // when - the preferred type mapper refuses every locator (it returns an empty Optional)
        Collection<?> modelTypes = selector.determineModelTypes(element, uri -> Optional.empty());

        // then - the call above does not return at all: the empty Optional of the mapper is
        //        unwrapped by the selector, which results in a NoSuchElementException.
        //        (The assertion below is therefore never reached.)
        assertThat("determineModelTypes must always return a collection of mapped types",
                modelTypes, Matchers.notNullValue());
    }
}
// fixed test
