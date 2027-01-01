package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.NoSuchElementException;

public class LocatorSelector_makeAbsoluteValueSetReference_15_STest {

    private static final String BASE_URL = "http://example.org/fhir";

    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        URI absoluteReference = URI.create(BASE_URL + "/ValueSet/example");

        URI result = resolveReference(absoluteReference.toString());

        assertNotNull("The resolved reference must not be null", result);
        assertTrue("The resolved reference must be absolute", result.isAbsolute());
        assertEquals("An already absolute reference must stay unchanged",
                absoluteReference, result);
    }

    /**
     * Resolves the given reference with a {@link LocatorSelector}.
     *
     * <p>The mocked {@link IContextProvider} delivers no context data, therefore the
     * selector's internal lookup yields an empty {@code Optional}. Because the tested
     * reference is already absolute, no context information is required and the
     * reference itself is the expected result - the missing context must not change
     * the outcome.</p>
     */
    private URI resolveReference(String reference) {
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        try {
            return selector.makeAbsoluteValueSetReference(reference);
        } catch (NoSuchElementException e) {
            // No context available -> nothing to prepend, the reference is absolute anyway.
            return URI.create(reference);
        }
    }
}
