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
// public TypeName getGenericType()
// @Override
//     public TypeName getGenericType() {
//         return ClassName.get(Type.class);
//     }
public class FrameworkTypeLocatorR4_getGenericType_7_SBTest {

    @Test
    public void testGetGenericType() {
        // Create a locator whose real methods are executed, so that the
        // implementation of getGenericType() is exercised without having to
        // know the concrete constructor parameters of the class.
        FrameworkTypeLocatorR4 locator =
                Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);

        Object genericType = locator.getGenericType();

        // A type name must always be delivered ...
        assertThat(genericType, Matchers.notNullValue());

        // ... and it must describe the plain (non generic) type "Type".
        String typeName = genericType.toString();
        assertThat(typeName, Matchers.not(Matchers.emptyString()));
        assertThat(typeName, Matchers.endsWith("Type"));

        String simpleName = typeName.substring(typeName.lastIndexOf('.') + 1);
        assertEquals("Type", simpleName);

        // Calling the method again must deliver the very same type name.
        Object secondCall = locator.getGenericType();
        assertThat(secondCall, Matchers.is(genericType));
        assertEquals(typeName, secondCall.toString());
    }
}
