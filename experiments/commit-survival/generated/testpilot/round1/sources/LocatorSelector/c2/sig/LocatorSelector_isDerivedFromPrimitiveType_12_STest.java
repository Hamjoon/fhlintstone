package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public boolean isDerivedFromPrimitiveType(TypeName type)
public class LocatorSelector_isDerivedFromPrimitiveType_12_STest {

    @Test
    public void testIsDerivedFromPrimitiveType() throws UnsupportedFHIRVersionException {
        // given
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        TypeName primitiveTypeName = new TypeName("string");
        TypeName complexTypeName = new TypeName("Patient");

        // when / then
        assertTrue("A primitive type must be reported as derived from a primitive type.",
                locatorSelector.isDerivedFromPrimitiveType(primitiveTypeName));

        assertFalse("A complex (non primitive) type must not be reported as derived from a primitive type.",
                locatorSelector.isDerivedFromPrimitiveType(complexTypeName));
    }
}
