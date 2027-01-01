package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PropertyAccessorR4B_getValues_6_SBTest {

    @Test
    public void testGetValues() throws Exception {
        // the values the wrapped property reports
        final List<Object> propertyValues = Arrays.asList(new Object(), new Object());

        // the accessors the cache is supposed to hand out for those values
        final Class<?> baseAccessorClass = baseAccessorClass();
        final List<Object> cachedAccessors = new ArrayList<Object>();
        for (int i = 0; i < propertyValues.size(); i++) {
            cachedAccessors.add(Mockito.mock(baseAccessorClass));
        }

        // cache: every lookup answers with the accessor registered for that value
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Object value = invocation.getArguments()[0];
                return cachedAccessors.get(propertyValues.indexOf(value));
            }
        });

        // the wrapped property hands out the two values
        final Object property = Mockito.mock(propertyClass(), new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                if ("getValues".equals(invocation.getMethod().getName())) {
                    return propertyValues;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });

        PropertyAccessorR4B accessor = newAccessor(property, cache);

        // exercise
        List<?> values = accessor.getValues();

        assertThat(values, Matchers.<Object>hasSize(2));
        assertSame(cachedAccessors.get(0), values.get(0));
        assertSame(cachedAccessors.get(1), values.get(1));
    }

    /** Builds the accessor under test: real behaviour, mocked collaborators. */
    private static PropertyAccessorR4B newAccessor(final Object property, final IAccessorCache cache) throws Exception {
        PropertyAccessorR4B accessor = Mockito.mock(PropertyAccessorR4B.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Method method = invocation.getMethod();
                if ("getCache".equals(method.getName()) && method.getParameterCount() == 0) {
                    return cache;
                }
                if (method.getDeclaringClass() == Object.class) {
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
                }
                return Mockito.CALLS_REAL_METHODS.answer(invocation);
            }
        });

        Field propertyField = propertyField();
        propertyField.setAccessible(true);
        propertyField.set(accessor, property);

        injectCache(accessor, cache);
        return accessor;
    }

    /** Makes sure the cache is reachable, even if getCache() cannot be overridden. */
    private static void injectCache(PropertyAccessorR4B accessor, IAccessorCache cache) {
        for (Class<?> type = PropertyAccessorR4B.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getType().isInstance(cache)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(accessor, cache);
                } catch (RuntimeException | IllegalAccessException ignored) {
                    // the accessor is stubbed anyway
                }
            }
        }
    }

    /** The field holding the wrapped property (the one exposing getValues()). */
    private static Field propertyField() throws Exception {
        Field fallback = null;
        for (Class<?> type = PropertyAccessorR4B.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers()) || !hasGetValues(field.getType())) {
                    continue;
                }
                if ("property".equals(field.getName())) {
                    return field;
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("PropertyAccessorR4B exposes no property holding a value list");
    }

    private static Class<?> propertyClass() throws Exception {
        return propertyField().getType();
    }

    private static boolean hasGetValues(Class<?> type) {
        for (Method method : type.getMethods()) {
            if ("getValues".equals(method.getName()) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }

    /** The element type of the returned list (IBaseAccessor). */
    private static Class<?> baseAccessorClass() throws Exception {
        Type returnType = PropertyAccessorR4B.class.getMethod("getValues").getGenericReturnType();
        if (returnType instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) returnType).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                return (Class<?>) typeArguments[0];
            }
        }
        for (Class<?> iface : PropertyAccessorR4B.class.getInterfaces()) {
            if ("IBaseAccessor".equals(iface.getSimpleName())) {
                return iface;
            }
        }
        throw new IllegalStateException("cannot resolve the element type of getValues()");
    }
}
