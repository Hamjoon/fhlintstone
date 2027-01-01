// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getGenericType()
// @Override
//     public TypeName getGenericType() {
//         return this.locatorSupplier.get().getGenericType();
//     }
public class LocatorSelector_getGenericType_9_SBTest {

    @Test
    public void testGetGenericType() {
        // Arrange: a locator that is handed out by the locator supplier of the selector.
        IElementDefinitionAccessor locator = Mockito.mock(IElementDefinitionAccessor.class);
        LocatorSelector locatorSelector = new LocatorSelector(() -> locator);

        // Act: the result is kept in an Object so that no concrete type name is required here.
        Object genericType = locatorSelector.getGenericType();

        // Assert: the selector does not compute anything itself, it simply forwards the
        // call to the locator delivered by its supplier (the mock returns null by default).
        assertNull(genericType);
        assertThat(genericType, Matchers.nullValue());
        Mockito.verify(locator).getGenericType();
        Mockito.verifyNoMoreInteractions(locator);
    }
}
