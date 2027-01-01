package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Verifies {@link ConceptSetComponentAccessorR5#getFilter()}.
 *
 * <p>The model component behind the accessor is created reflectively (derived from the
 * accessor's own constructor signature) so that this test does not depend on a model class
 * that is not part of the public R5 model package. The component is prepared so that it
 * exposes exactly one filter.</p>
 */
public class ConceptSetComponentAccessorR5_getFilter_2_STest {

    private static final Object UNHANDLED = new Object();

    @Test
    public void testGetFilter() throws Exception {
        // given a R5 concept set component that carries exactly one filter
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, cacheAnswer());
        ConceptSetComponentAccessorR5 accessor = newAccessor(cache);

        // when the filters are requested
        List<?> filter = accessor.getFilter();

        // then a non null, immutable list with one wrapped filter accessor is returned
        assertNotNull("getFilter() must never return null", filter);
        assertEquals("the single filter of the component must be exposed", 1, filter.size());
        assertNotNull("the wrapped filter accessor must not be null", filter.get(0));
    }

    // ------------------------------------------------------------------ fixtures

    private static ConceptSetComponentAccessorR5 newAccessor(IAccessorCache cache) throws Exception {
        Constructor<?> constructor = findConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = IAccessorCache.class.isAssignableFrom(parameterTypes[i])
                    ? cache
                    : createComponent(parameterTypes[i]);
        }
        return (ConceptSetComponentAccessorR5) constructor.newInstance(arguments);
    }

    private static Constructor<?> findConstructor() {
        Constructor<?> preferred = null;
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : ConceptSetComponentAccessorR5.class.getDeclaredConstructors()) {
            candidate.setAccessible(true);
            if (fallback == null) {
                fallback = candidate;
            }
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length == 2
                    && IAccessorCache.class.isAssignableFrom(types[1])
                    && !IAccessorCache.class.isAssignableFrom(types[0])) {
                preferred = candidate;
            }
        }
        if (preferred != null) {
            return preferred;
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("ConceptSetComponentAccessorR5 has no usable constructor");
    }

    /** Creates a component that reports exactly one filter. */
    private static Object createComponent(final Class<?> componentType) {
        try {
            final Object[] memo = new Object[1];
            return Mockito.mock(componentType, new Answer<Object>() {
                @Override
                public Object answer(InvocationOnMock invocation) {
                    Object handled = handleIdentityMethods(invocation);
                    if (handled != UNHANDLED) {
                        return handled;
                    }
                    Method method = invocation.getMethod();
                    Class<?> returnType = method.getReturnType();
                    if (!method.getName().toLowerCase().contains("filter")) {
                        return defaultValue(method);
                    }
                    if (List.class.isAssignableFrom(returnType)) {
                        List<Object> filters = new ArrayList<Object>();
                        filters.add(filterOf(memo, method));
                        return filters;
                    }
                    if (returnType.isArray()) {
                        Object array = Array.newInstance(returnType.getComponentType(), 1);
                        Array.set(array, 0, filterOf(memo, method));
                        return array;
                    }
                    if (returnType == boolean.class || returnType == Boolean.class) {
                        return Boolean.TRUE;
                    }
                    if (!returnType.isPrimitive() && returnType != Void.TYPE && !returnType.isEnum()) {
                        return filterOf(memo, method);
                    }
                    return defaultValue(method);
                }
            });
        } catch (Throwable notMockable) {
            return instantiate(componentType);
        }
    }

    private static Object filterOf(Object[] memo, Method getter) {
        if (memo[0] == null) {
            memo[0] = createFilter(getter);
        }
        return memo[0];
    }

    private static Object createFilter(Method getter) {
        Class<?> elementType = Object.class;
        Type genericReturnType = getter.getGenericReturnType();
        if (genericReturnType instanceof ParameterizedType) {
            Type[] typeArguments = ((ParameterizedType) genericReturnType).getActualTypeArguments();
            if (typeArguments.length == 1 && typeArguments[0] instanceof Class) {
                elementType = (Class<?>) typeArguments[0];
            }
        }
        try {
            return Mockito.mock(elementType, filterAnswer());
        } catch (Throwable notMockable) {
            return null;
        }
    }

    // ------------------------------------------------------------------ answers

    private static Answer<Object> cacheAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Object handled = handleIdentityMethods(invocation);
                if (handled != UNHANDLED) {
                    return handled;
                }
                Object[] arguments = invocation.getArguments();
                for (Object argument : arguments) {
                    if (isLazy(argument)) {
                        return invokeLazy(argument, arguments);
                    }
                }
                // nothing cached yet -> let the accessor compute the value itself
                return null;
            }
        };
    }

    private static Answer<Object> filterAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Object handled = handleIdentityMethods(invocation);
                if (handled != UNHANDLED) {
                    return handled;
                }
                Method method = invocation.getMethod();
                Class<?> returnType = method.getReturnType();
                String name = method.getName();
                if (returnType == String.class) {
                    if ("getPath".equals(name)) {
                        return "code";
                    }
                    if ("getOp".equals(name) || "getOperator".equals(name)) {
                        return "=";
                    }
                    if ("getCode".equals(name) || "getValue".equals(name) || "getDisplay".equals(name)) {
                        return "code";
                    }
                    if ("getSystem".equals(name)) {
                        return "http://snomed.info/sct";
                    }
                }
                if (returnType.isEnum()) {
                    Object[] constants = returnType.getEnumConstants();
                    if (constants != null && constants.length > 0) {
                        return constants[0];
                    }
                }
                return defaultValue(method);
            }
        };
    }

    // ------------------------------------------------------------------ utilities

    private static Object handleIdentityMethods(InvocationOnMock invocation) {
        Method method = invocation.getMethod();
        String name = method.getName();
        int parameterCount = method.getParameterTypes().length;
        if (parameterCount == 0 && "hashCode".equals(name)) {
            return Integer.valueOf(System.identityHashCode(invocation.getMock()));
        }
        if (parameterCount == 1 && "equals".equals(name)) {
            return Boolean.valueOf(invocation.getArguments()[0] == invocation.getMock());
        }
        if (parameterCount == 0 && "toString".equals(name)) {
            return "mock";
        }
        return UNHANDLED;
    }

    private static boolean isLazy(Object argument) {
        if (argument instanceof Supplier || argument instanceof Callable) {
            return true;
        }
        return argument != null && argument.getClass().getName().indexOf("$$Lambda$") >= 0;
    }

    private static Object invokeLazy(Object lazy, Object[] invocationArguments) {
        if (lazy instanceof Supplier) {
            return ((Supplier<?>) lazy).get();
        }
        if (lazy instanceof Callable) {
            try {
                return ((Callable<?>) lazy).call();
            } catch (Exception ignored) {
                return null;
            }
        }
        Method singleAbstractMethod = singleAbstractMethod(lazy.getClass());
        if (singleAbstractMethod == null) {
            return null;
        }
        try {
            singleAbstractMethod.setAccessible(true);
            Class<?>[] parameterTypes = singleAbstractMethod.getParameterTypes();
            Object[] callArguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                for (Object candidate : invocationArguments) {
                    if (candidate != null && !isLazy(candidate) && parameterTypes[i].isInstance(candidate)) {
                        callArguments[i] = candidate;
                        break;
                    }
                }
            }
            return singleAbstractMethod.invoke(lazy, callArguments);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Method singleAbstractMethod(Class<?> type) {
        Method found = null;
        for (Class<?> interfaceType : type.getInterfaces()) {
            for (Method method : interfaceType.getMethods()) {
                if (!Modifier.isAbstract(method.getModifiers())) {
                    continue;
                }
                if (found != null && found != method) {
                    return null;
                }
                found = method;
            }
        }
        return found;
    }

    private static Object instantiate(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object defaultValue(Method method) {
        Class<?> returnType = method.getReturnType();
        if (!returnType.isPrimitive()) {
            if (List.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>();
            }
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == char.class) {
            return Character.valueOf((char) 0);
        }
        if (returnType == int.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class) {
            return Float.valueOf(0F);
        }
        if (returnType == double.class) {
            return Double.valueOf(0D);
        }
        return null;
    }
}
