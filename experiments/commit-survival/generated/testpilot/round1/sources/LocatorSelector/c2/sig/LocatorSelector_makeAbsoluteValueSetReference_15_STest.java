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

public class LocatorSelector_makeAbsoluteValueSetReference_15_STest {

    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        URI absoluteReference = URI.create("http://example.org/fhir/ValueSet/example");
        URI result = selector.makeAbsoluteValueSetReference(absoluteReference.toString());

        assertNotNull(result);
        assertTrue(result.isAbsolute());
        assertEquals(absoluteReference, result);
    }
}
