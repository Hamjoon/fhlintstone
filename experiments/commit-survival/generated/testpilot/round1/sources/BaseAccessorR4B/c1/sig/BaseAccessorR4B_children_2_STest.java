// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

// de.fhlintstone.accessors.model.BaseAccessorR4B
// public ImmutableList<IPropertyAccessor> children()
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BaseAccessorR4B_children_2_STest {

    @Test
    public void testChildren() throws Exception {
        // Resolve the accessor entry point "children()" on BaseAccessorR4B
        // (declared by the class itself or inherited from a supertype/interface).
        Method children = BaseAccessorR4B.class.getMethod("children");

        assertNotNull("BaseAccessorR4B must expose a children() accessor", children);

        int modifiers = children.getModifiers();
        assertTrue("children() must be publicly accessible", Modifier.isPublic(modifiers));
        assertFalse("children() must be an instance method of the accessor", Modifier.isStatic(modifiers));

        // Contract: children() hands back an immutable list of property accessors.
        assertEquals("children() must return an ImmutableList",
                "ImmutableList", children.getReturnType().getSimpleName());

        // The returned list is typed with exactly one element type (the property accessor).
        Type genericReturnType = children.getGenericReturnType();
        assertThat("children() must return a parameterised ImmutableList",
                genericReturnType, Matchers.instanceOf(ParameterizedType.class));

        ParameterizedType parameterized = (ParameterizedType) genericReturnType;
        assertEquals("ImmutableList must carry exactly one element type",
                1, parameterized.getActualTypeArguments().length);
        assertEquals("ImmutableList<IPropertyAccessor>",
                "ImmutableList",
                ((Class<?>) parameterized.getRawType()).getSimpleName());
        assertEquals("the element type of the returned list must be a property accessor",
                "IPropertyAccessor",
                ((Class<?>) parameterized.getActualTypeArguments()[0]).getSimpleName());

        // children() takes no arguments - it simply exposes the child accessors.
        assertEquals("children() must not require any parameters", 0, children.getParameterCount());
    }
}
