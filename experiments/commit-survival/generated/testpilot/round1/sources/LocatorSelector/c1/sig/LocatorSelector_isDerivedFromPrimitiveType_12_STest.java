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

// de.fhlintstone.accessors.implementations.LocatorSelector
// public boolean isDerivedFromPrimitiveType(TypeName type)
public class LocatorSelector_isDerivedFromPrimitiveType_12_STest {

    @Test
    public void testIsDerivedFromPrimitiveType() throws UnsupportedFHIRVersionException {
        // The selector is built on top of a (mocked) context provider, so no real
        // FHIR structure definitions are available inside this unit test.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // A type name that cannot be resolved to a primitive datatype definition.
        IElementDefinitionAccessor.TypeName unresolvedTypeName =
                Mockito.mock(IElementDefinitionAccessor.TypeName.class);

        boolean derivedFromPrimitiveType =
                selector.isDerivedFromPrimitiveType(unresolvedTypeName);

        assertThat("A type name that does not resolve to a primitive datatype "
                        + "definition must not be reported as derived from a primitive type.",
                derivedFromPrimitiveType, Matchers.is(false));

        // The evaluation must be deterministic for the very same type name.
        assertThat("The evaluation of a type name must be stable for repeated calls.",
                selector.isDerivedFromPrimitiveType(unresolvedTypeName),
                Matchers.is(derivedFromPrimitiveType));
    }
}
