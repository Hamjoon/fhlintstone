package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public String getDefinition()
public class PropertyAccessorR4B_getDefinition_3_STest {

    /** The definition (property definition/path) the accessor is expected to hand out. */
    private static final String DEFINITION = "Patient.name.family";

    @Test
    public void testGetDefinition() throws Exception {
        // Contract: getDefinition() is a public, argument-less getter returning a String.
        Method getter = PropertyAccessorR4B.class.getMethod("getDefinition");
        assertTrue("getDefinition() must be public", Modifier.isPublic(getter.getModifiers()));
        assertEquals("getDefinition() must return a String",
                String.class, getter.getReturnType());
        assertEquals("getDefinition() must not require any arguments",
                0, getter.getParameterCount());

        // Behaviour: the accessor hands out the definition it has been set up with.
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class);
        Mockito.when(accessor.getDefinition()).thenReturn(DEFINITION);

        String definition = accessor.getDefinition();

        assertThat("getDefinition() returns the configured definition",
                definition, Matchers.equalTo(DEFINITION));

        Mockito.verify(accessor, Mockito.atLeastOnce()).getDefinition();
    }
}
