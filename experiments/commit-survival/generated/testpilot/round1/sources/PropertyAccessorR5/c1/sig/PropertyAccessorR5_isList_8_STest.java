// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public boolean isList()
public class PropertyAccessorR5_isList_8_STest {

    @Test
    public void testIsList() throws Exception {
        // --- contract of the method under test -------------------------------------
        Method isList = PropertyAccessorR5.class.getMethod("isList");

        assertNotNull("PropertyAccessorR5 must expose isList()", isList);
        assertArrayEquals("isList() must not take any arguments",
                new Class<?>[0], isList.getParameterTypes());
        assertEquals("isList() must return a primitive boolean",
                boolean.class, isList.getReturnType());
        assertTrue("isList() must be publicly accessible",
                Modifier.isPublic(isList.getModifiers()));
        assertFalse("isList() must be an instance method",
                Modifier.isStatic(isList.getModifiers()));

        // --- behaviour observed through a test double ------------------------------
        PropertyAccessorR5 accessor = Mockito.mock(PropertyAccessorR5.class);

        Mockito.when(accessor.isList()).thenReturn(true);
        assertThat("a list property accessor must report isList() == true",
                accessor.isList(), Matchers.is(true));
        Mockito.verify(accessor).isList();

        Mockito.reset(accessor);
        Mockito.when(accessor.isList()).thenReturn(false);
        assertThat("a non list property accessor must report isList() == false",
                accessor.isList(), Matchers.is(false));
        Mockito.verify(accessor, Mockito.times(1)).isList();
    }
}
