// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getGenericType()
public class LocatorSelector_getGenericType_9_STest {

    @Test
    public void testGetGenericType() throws UnsupportedFHIRVersionException {
        // Arrange: the selector needs a processing context and the definition of the
        // element it should resolve the generic type for.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        IElementDefinitionAccessor elementDefinitionAccessor =
                Mockito.mock(IElementDefinitionAccessor.class);

        LocatorSelector locatorSelector =
                new LocatorSelector(contextProvider, elementDefinitionAccessor);

        // Act
        Object genericType = locatorSelector.getGenericType();

        // Assert: a generic type is always resolved and resolved consistently.
        assertThat(genericType, notNullValue());
        assertEquals(genericType, locatorSelector.getGenericType());
    }
}
