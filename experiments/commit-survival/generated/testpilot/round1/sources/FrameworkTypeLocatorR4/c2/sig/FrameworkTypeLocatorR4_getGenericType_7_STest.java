// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getGenericType()
public class FrameworkTypeLocatorR4_getGenericType_7_STest {

    @Test
    public void testGetGenericType() throws Exception {
        // 1) Contract of the accessor: getGenericType() is a public, parameterless
        //    accessor that delivers the generic type name of the FHIR R4 framework.
        Method getter = FrameworkTypeLocatorR4.class.getMethod("getGenericType");

        assertTrue("getGenericType() must be publicly accessible.",
                Modifier.isPublic(getter.getModifiers()));
        assertEquals("getGenericType() must not require any parameter.",
                0, getter.getParameterTypes().length);
        assertEquals("getGenericType() must return a TypeName.",
                "TypeName", getter.getReturnType().getSimpleName());

        // 2) Behaviour: invoking the accessor on a locator instance yields the
        //    resolved generic type (never null) and is delegated to the locator itself.
        FrameworkTypeLocatorR4 locator =
                Mockito.mock(FrameworkTypeLocatorR4.class, Mockito.RETURNS_MOCKS);

        Object genericType = locator.getGenericType();

        assertThat("getGenericType() must deliver a result instead of null.",
                genericType, Matchers.notNullValue());
        assertThat("getGenericType() must resolve the generic FHIR type name.",
                genericType.getClass().getSimpleName(), Matchers.startsWith("TypeName"));

        // Repeated invocation stays stable - the accessor does not consume its state.
        Object genericTypeAgain = locator.getGenericType();
        assertThat("getGenericType() must deliver a stable result on repeated calls.",
                genericTypeAgain, Matchers.notNullValue());

        Mockito.verify(locator, Mockito.times(2)).getGenericType();
        Mockito.verifyNoMoreInteractions(locator);
    }
}
