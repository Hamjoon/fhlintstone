// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public boolean isDerivedFromPrimitiveType(TypeName typeName)
public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_SBTest {

    @Test
    public void testIsDerivedFromPrimitiveType() {
        // Arrange
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        final FrameworkTypeLocatorR4 frameworkTypeLocatorR4 = new FrameworkTypeLocatorR4(contextProvider);

        // A PrimitiveDatatype is a TypeName, but it is not a ClassName, therefore the
        // implementation cannot resolve a canonical class name and must report "false".
        final PrimitiveDatatype typeName = Mockito.mock(PrimitiveDatatype.class);

        // Act
        final boolean derivedFromPrimitiveType =
                frameworkTypeLocatorR4.isDerivedFromPrimitiveType(typeName);

        // Assert
        assertFalse("A TypeName that is not a ClassName must not be treated as a primitive type.",
                derivedFromPrimitiveType);

        // The supplied type name must not be modified/consumed by the locator.
        Mockito.verifyNoMoreInteractions(contextProvider);
    }
}
