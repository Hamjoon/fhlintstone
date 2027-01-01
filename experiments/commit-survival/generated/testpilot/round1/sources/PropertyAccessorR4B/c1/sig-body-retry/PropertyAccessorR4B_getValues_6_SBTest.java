// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;

import org.mockito.Mockito;
import org.mockito.invocation.Invocation;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.PropertyAccessorR4B
// public ImmutableList<IBaseAccessor> getValues()
public class PropertyAccessorR4B_getValues_6_SBTest {

    @Test
    public void testGetValues() throws Throwable {

        // ------------------------------------------------------------------
        // cache: hands out a fresh (never null) accessor for every value
        // ------------------------------------------------------------------
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Class<?> returnType = invocation.getMethod().getReturnType();
                if (returnType.isPrimitive()) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
                if (returnType == Object.class) {
                    return new Object();
                }
                try {
                    return Mockito.mock(returnType);
                } catch (Throwable t) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
            }
        });

        // ------------------------------------------------------------------
        // the accessor under test - every call falls through to the real
        // implementation, only getCache() is answered with the mock above
        // ------------------------------------------------------------------
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if (method.getParameterCount() == 0 && "getCache".equals(method.getName())) {
                    return cache;
                }
                return Mockito.CALLS_REAL_METHODS.answer(invocation);
            }
        });

        // make the cache reachable even if getCache() merely reads a field
        injectCache(accessor, cache);

        // ------------------------------------------------------------------
        // the wrapped property and the values it reports
        // ------------------------------------------------------------------
        Field propertyField = findField(accessor.getClass(), "property");
        Class<?> propertyType = propertyField.getType();
        Object property = Mockito.mock(propertyType);
        propertyField.set(accessor, property);

        Method getValues = findMethod(propertyType, "getValues");
        Class<?> valueType = elementTypeOf(getValues);
        List<Object> values = new ArrayList<Object>(Arrays.asList(sample(valueType), sample(valueType)));

        Mockito.when(getValues.invoke(property)).thenReturn(values);

        // ------------------------------------------------------------------
        // exercise
        // ------------------------------------------------------------------
        Object result = accessor.getValues();

        assertThat("getValues() must not return null", result, notNullValue());
        assertTrue("getValues() must return a list", result instanceof List);

        List<?> resolvedAccessors = (List<?>) result;
        assertEquals("exactly one accessor per property value", 2, resolvedAccessors.size());
        assertThat("first accessor", resolvedAccessors.get(0), notNullValue());
        assertThat("second accessor", resolvedAccessors.get(1), notNullValue());

        List<Object> requested = new ArrayList<Object>();
        for (Invocation invocation : Mockito.mockingDetails(cache).getInvocations()) {
            if ("getAccessor".equals(invocation.getMethod().getName()) && invocation.getArguments().length > 0) {
                requested.add(invocation.getArguments()[0]);
            }
        }
        assertEquals("every property value has to be resolved through the cache", values, requested);
    }

    // ----------------------------------------------------------------------
    // helpers
    // ----------------------------------------------------------------------

    private static void injectCache(Object target, IAccessorCache cache) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (IAccessorCache.class.isAssignableFrom(field.getType())
                        || field.getName().toLowerCase().contains("cache")) {
                    try {
                        field.setAccessible(true);
                        field.set(target, cache);
                    } catch (Throwable ignored) {
                        // not injectable - getCache() is answered by the mock instead
                    }
                }
            }
        }
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current : hierarchy(type)) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // look further up the hierarchy
            }
        }
        throw new IllegalStateException("No field '" + name + "' found in " + type);
    }

    private static Method findMethod(Class<?> type, String name) {
        for (Class<?> current : hierarchy(type)) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // look further up the hierarchy
            }
        }
        throw new IllegalStateException("No method '" + name + "' found in " + type);
    }

    private static List<Class<?>> hierarchy(Class<?> type) {
        List<Class<?>> types = new ArrayList<Class<?>>();
        addHierarchy(type, types);
        return types;
    }

    private static void addHierarchy(Class<?> type, List<Class<?>> types) {
        if (type == null || type == Object.class || types.contains(type)) {
            return;
        }
        types.add(type);
        for (Class<?> implemented : type.getInterfaces()) {
            addHierarchy(implemented, types);
        }
        addHierarchy(type.getSuperclass(), types);
    }

    private static Class<?> elementTypeOf(Method method) {
        Type returnType = method.getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) returnType).getActualTypeArguments();
            if (arguments.length > 0) {
                return rawType(arguments[0]);
            }
        }
        return Object.class;
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0) {
                return rawType(upperBounds[0]);
            }
        }
        return Object.class;
    }

    private static Object sample(Class<?> type) {
        if (type == Object.class) {
            return new Object();
        }
        if (type == String.class) {
            return "value";
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(1);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(1L);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(1D);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isArray()) {
            return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
        }
        if (!type.isPrimitive()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                // fall through
            }
            try {
                return type.getDeclaredConstructor().newInstance();
            } catch (Throwable ignored) {
                // fall through
            }
        }
        return new Object();
    }
}
