package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Test class for {@link LocatorSelector#getPrimitiveType(PrimitiveDatatype)}.
 */
public class LocatorSelector_getPrimitiveType_4_STest {

    @Test
    public void testGetPrimitiveType() throws UnsupportedFHIRVersionException {
        // Provide the selector with a mocked context provider.
        IContextProvider contextProvider = mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // A primitive datatype handed over to the selector.
        PrimitiveDatatype primitiveDatatype = mock(PrimitiveDatatype.class, RETURNS_DEEP_STUBS);

        // Execute the tested method.
        Object primitiveType = locatorSelector.getPrimitiveType(primitiveDatatype);

        // The selector has to resolve a type for the given primitive datatype ...
        assertNotNull("LocatorSelector must return a type for a primitive datatype", primitiveType);

        // ... and the resolution must be stable for the same datatype.
        assertEquals("getPrimitiveType must deliver the same type for the same primitive datatype",
                primitiveType, locatorSelector.getPrimitiveType(primitiveDatatype));
    }
}
