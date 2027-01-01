// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getPrimitiveType(PrimitiveDatatype type)
public class LocatorSelector_getPrimitiveType_4_STest {

    @Test
    public void testGetPrimitiveType() throws Exception {
        // Arrange: the selector needs a processing context, the datatype under test is a stub.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        PrimitiveDatatype primitiveDatatype = Mockito.mock(PrimitiveDatatype.class);

        // Act: resolve the type name for the given primitive datatype.
        Object resolvedType = selector.getPrimitiveType(primitiveDatatype);

        // Assert: a type name is returned (no unsupported version, no missing mapping) ...
        assertThat("getPrimitiveType() has to deliver a type name for a primitive datatype",
                resolvedType, Matchers.notNullValue());

        // ... and the resolution is stable/deterministic for the same datatype.
        Object resolvedTypeAgain = selector.getPrimitiveType(primitiveDatatype);
        assertThat("getPrimitiveType() has to resolve the same type name repeatedly",
                resolvedTypeAgain, Matchers.equalTo(resolvedType));
    }
}
