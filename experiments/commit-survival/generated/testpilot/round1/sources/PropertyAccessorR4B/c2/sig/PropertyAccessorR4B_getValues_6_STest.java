// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public ImmutableList<IBaseAccessor> getValues()
public class PropertyAccessorR4B_getValues_6_STest {

    @Test
    public void testGetValues() throws Exception {
        // getValues() is the public entry point through which the accessor exposes
        // the accessors belonging to the individual values of the property.
        Method getValues = PropertyAccessorR4B.class.getMethod("getValues");

        assertTrue("getValues() has to be publicly accessible",
                Modifier.isPublic(getValues.getModifiers()));
        assertEquals("getValues() must not require any arguments",
                0, getValues.getParameterCount());

        // The result is handed out as an immutable list ...
        assertThat("getValues() has to return an ImmutableList",
                getValues.getReturnType().getSimpleName(), Matchers.is("ImmutableList"));
        assertTrue("the returned type has to be a List",
                List.class.isAssignableFrom(getValues.getReturnType()));

        // ... holding exactly the accessors of the values (IBaseAccessor).
        Type genericReturnType = getValues.getGenericReturnType();
        assertTrue("getValues() has to return a parameterised ImmutableList",
                genericReturnType instanceof ParameterizedType);

        Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
        assertEquals("the returned ImmutableList has to hold exactly one kind of accessor",
                1, typeArguments.length);
        assertThat("getValues() has to hand out IBaseAccessor instances",
                ((Class<?>) typeArguments[0]).getSimpleName(), Matchers.is("IBaseAccessor"));
    }
}
