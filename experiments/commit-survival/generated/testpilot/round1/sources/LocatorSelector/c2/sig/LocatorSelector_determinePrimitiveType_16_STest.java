// Use this package and copy the imports your test needs.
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

import java.util.Optional;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public Optional<TypeName> determinePrimitiveType(TypeName frameworkType)
public class LocatorSelector_determinePrimitiveType_16_STest {

    @Test
    public void testDeterminePrimitiveType() throws UnsupportedFHIRVersionException {
        // Create the selector without invoking its (dependency requiring) constructor,
        // but make sure the real implementation of the method under test is executed.
        LocatorSelector locatorSelector =
                Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        // A framework type that is handed over to the selector.
        TypeName typeName = Mockito.mock(TypeName.class);

        Optional<TypeName> result = locatorSelector.determinePrimitiveType(typeName);

        // determinePrimitiveType always answers with an Optional: either the resolved
        // primitive type or an empty result if the given type is no primitive type.
        assertThat(result, Matchers.notNullValue());
    }
}
