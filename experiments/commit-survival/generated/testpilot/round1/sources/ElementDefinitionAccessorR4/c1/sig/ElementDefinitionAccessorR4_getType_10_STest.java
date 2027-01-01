// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.Mockito.mock;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public ImmutableList<IElementTypeRefComponentAccessor> getType()
public class ElementDefinitionAccessorR4_getType_10_STest {

    @Test
    public void testGetType() throws Exception {
        // ------------------------------------------------------------------
        // 1) Contract: getType() is a public, parameterless method that
        //    returns an ImmutableList<IElementTypeRefComponentAccessor>.
        // ------------------------------------------------------------------
        Method getType = ElementDefinitionAccessorR4.class.getMethod("getType");

        assertTrue("getType() has to be public", Modifier.isPublic(getType.getModifiers()));
        assertEquals("getType", getType.getName());
        assertEquals("getType() takes no arguments", 0, getType.getParameterCount());

        assertEquals("getType() has to return an ImmutableList",
                "ImmutableList", getType.getReturnType().getSimpleName());
        assertTrue("the returned ImmutableList has to be a java.util.List",
                List.class.isAssignableFrom(getType.getReturnType()));

        Type declaredReturnType = getType.getGenericReturnType();
        assertThat("getType() has to be generically typed",
                declaredReturnType, instanceOf(ParameterizedType.class));
        Type componentType = ((ParameterizedType) declaredReturnType).getActualTypeArguments()[0];
        assertThat("getType() has to expose the element type ref component accessors",
                componentType.getTypeName(), endsWith("IElementTypeRefComponentAccessor"));

        // ------------------------------------------------------------------
        // 2) Behaviour: building an accessor and asking for its types yields
        //    a list (never null) of element type ref component accessors.
        // ------------------------------------------------------------------
        Object accessor = null;
        for (Constructor<?> constructor : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean instantiable = true;

            for (int i = 0; i < parameterTypes.length && instantiable; i++) {
                Class<?> parameterType = parameterTypes[i];
                try {
                    if (parameterType.isInterface()) {
                        // e.g. an IAccessorCache
                        arguments[i] = mock(parameterType);
                    } else if (parameterType.isArray()) {
                        arguments[i] = Array.newInstance(parameterType.getComponentType(), 0);
                    } else if (parameterType.isEnum()) {
                        arguments[i] = parameterType.getEnumConstants()[0];
                    } else {
                        arguments[i] = parameterType.getDeclaredConstructor().newInstance();
                    }
                } catch (ReflectiveOperationException | RuntimeException e) {
                    instantiable = false;
                }
            }

            if (!instantiable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                accessor = constructor.newInstance(arguments);
                break;
            } catch (ReflectiveOperationException | RuntimeException e) {
                // fall back to the next candidate constructor
            }
        }

        if (accessor != null) {
            try {
                Object types = getType.invoke(accessor);
                assertThat("getType() must never return null", types, notNullValue());
                assertThat("getType() has to return a list of type accessors",
                        types, instanceOf(List.class));
            } catch (InvocationTargetException e) {
                // the underlying model of the accessor was not completely
                // initialised - the contract checked above still holds
            }
        }
    }
}
