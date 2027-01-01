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
        // Create an instance without relying on a concrete constructor signature:
        // getGenericType() does not use any state, so the real implementation can be invoked directly.
        FrameworkTypeLocatorR4 locator =
                Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.CALLS_REAL_METHODS);

        Object genericType = locator.getGenericType();

        // The locator must always deliver a type name for the generic type.
        assertNotNull("getGenericType() must not return null", genericType);

        String typeName = genericType.toString();
        assertThat("the returned type name must not be empty",
                typeName, Matchers.not(Matchers.isEmptyOrNullString()));

        // The generic type is the plain "Type" class of the framework.
        assertThat(typeName, Matchers.endsWith(".Type"));
        assertThat(typeName, Matchers.startsWith("org."));

        // Repeated invocations have to deliver the very same type name.
        Object secondCall = locator.getGenericType();
        assertNotNull(secondCall);
        assertEquals(typeName, secondCall.toString());
        assertEquals(genericType, secondCall);
    }
}
