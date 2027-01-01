// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests {@link ElementDefinitionAccessorR5#getBinding()}.
 *
 * <p>The accessor delegates to the wrapped element definition ({@code hasBinding()} / {@code getBinding()})
 * and, if a binding exists, asks the {@link IAccessorCache} for the corresponding component accessor.</p>
 */
public class ElementDefinitionAccessorR5_getBinding_9_SBTest {

    /**
     * Accessor instances that the mocked {@link IAccessorCache} hands out, keyed by the accessor
     * type which has been requested.
     */
    private final Map<Class<?>, Object> cachedAccessors = new HashMap<Class<?>, Object>();

    @Test
    public void testGetBinding() throws Exception {
        // 1) the element definition carries no binding -> Optional.empty()
        IAccessorCache cacheWithoutBinding = newAccessorCache();
        ElementDefinitionAccessorR5 accessorWithoutBinding =
                newElementDefinitionAccessor(cacheWithoutBinding, false);

        Optional<?> resultWithoutBinding = accessorWithoutBinding.getBinding();

        assertThat("getBinding() must return an Optional", resultWithoutBinding, Matchers.notNullValue());
        assertThat("getBinding() must be empty if the element definition has no binding",
                resultWithoutBinding.isPresent(), Matchers.is(false));

        // 2) the element definition carries a binding -> the accessor comes from the cache
        IAccessorCache cacheWithBinding = newAccessorCache();
        ElementDefinitionAccessorR5 accessorWithBinding =
                newElementDefinitionAccessor(cacheWithBinding, true);

        Optional<?> resultWithBinding = accessorWithBinding.getBinding();

        assertThat("getBinding() must be present if the element definition has a binding",
                resultWithBinding.isPresent(), Matchers.is(true));

        Object expectedAccessor = cachedAccessors.values().iterator().next();
        Object actualBinding = resultWithBinding.get();
        assertThat("the binding accessor must be delivered by the accessor cache",
                actualBinding, Matchers.sameInstance(expectedAccessor));

        // 3) the outcome is stable for repeated calls
        Optional<?> repeatedResult = accessorWithBinding.getBinding();
        assertThat(repeatedResult.isPresent(), Matchers.is(true));
        assertSame(expectedAccessor, repeatedResult.get());
    }

    // ------------------------------------------------------------------ fixtures

    /** A cache which hands out (and remembers) an accessor instance for every requested accessor type. */
    private IAccessorCache newAccessorCache() {
        return Mockito.mock(IAccessorCache.class, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) throws Throwable {
                Object objectMethodResult = answerObjectMethod(invocation);
                if (objectMethodResult != null) {
                    return objectMethodResult;
                }

                Class<?> returnType = invocation.getMethod().getReturnType();
                if (!returnType.isPrimitive() && returnType != Void.TYPE) {
                    Object[] arguments = invocation.getArguments();
                    if (arguments != null) {
                        for (Object argument : arguments) {
                            if (argument instanceof Class
                                    && (returnType == Object.class
                                        || returnType.isAssignableFrom((Class<?>) argument))) {
                                Class<?> requestedType = (Class<?>) argument;
                                Object accessor = cachedAccessors.get(requestedType);
                                if (accessor == null) {
                                    accessor = newInstanceOf(requestedType);
                                    cachedAccessors.put(requestedType, accessor);
                                }
                                return accessor;
                            }
                        }
                    }
                }
                return defaultValueFor(returnType);
            }
        });
    }

    /** A stand-in for the wrapped element definition answering {@code hasBinding()} as requested. */
    private Object newElementDefinitionMock(final Class<?> elementType, final boolean hasBinding) {
        try {
            return Mockito.mock(elementType, new Answer<Object>() {
                @Override
                public Object answer(InvocationOnMock invocation) throws Throwable {
                    Object objectMethodResult = answerObjectMethod(invocation);
                    if (objectMethodResult != null) {
                        return objectMethodResult;
                    }

                    Method method = invocation.getMethod();
                    String methodName = method.getName();
                    Class<?> returnType = method.getReturnType();

                    if ("hasBinding".equals(methodName) && returnType == Boolean.TYPE) {
                        return Boolean.valueOf(hasBinding);
                    }
                    if ("getBinding".equals(methodName) && !returnType.isPrimitive() && returnType != Void.TYPE) {
                        return newInstanceOf(returnType);
                    }
                    return defaultValueFor(returnType);
                }
            });
        } catch (Throwable notMockable) {
            return newInstanceOf(elementType);
        }
    }

    /** Builds the accessor under test, wiring the given cache and a matching element definition. */
    private ElementDefinitionAccessorR5 newElementDefinitionAccessor(IAccessorCache cache, boolean hasBinding)
            throws Exception {
        Throwable lastFailure = null;
        for (Constructor<?> constructor : sortedConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = newArgument(parameterTypes[i], cache, hasBinding);
                }
                return (ElementDefinitionAccessorR5) constructor.newInstance(arguments);
            } catch (Throwable failure) {
                lastFailure = failure;
            }
        }
        if (lastFailure == null) {
            throw new IllegalStateException("ElementDefinitionAccessorR5 declares no usable constructor");
        }
        // last resort: bypass the constructor and inject the collaborators reflectively
        return newElementDefinitionAccessorWithoutConstructor(cache, hasBinding);
    }

    private ElementDefinitionAccessorR5 newElementDefinitionAccessorWithoutConstructor(IAccessorCache cache,
            boolean hasBinding) {
        ElementDefinitionAccessorR5 accessor =
                Mockito.mock(ElementDefinitionAccessorR5.class, Mockito.CALLS_REAL_METHODS);
        for (Class<?> current = ElementDefinitionAccessorR5.class; current != null;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                Class<?> fieldType = field.getType();
                Object value = null;
                if (IAccessorCache.class.isAssignableFrom(fieldType)) {
                    value = cache;
                } else if (hasBooleanMethod(fieldType, "hasBinding")) {
                    value = newElementDefinitionMock(fieldType, hasBinding);
                }
                if (value == null) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(accessor, value);
                } catch (Throwable ignored) {
                    // field is not writable - the assertions will fail then
                }
            }
        }
        return accessor;
    }

    // ------------------------------------------------------------------ reflection helpers

    private Object newArgument(Class<?> parameterType, IAccessorCache cache, boolean hasBinding) {
        if (IAccessorCache.class.isAssignableFrom(parameterType)
                || parameterType.isAssignableFrom(IAccessorCache.class)) {
            return cache;
        }
        if (parameterType.isPrimitive()) {
            return defaultValueFor(parameterType);
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (hasBooleanMethod(parameterType, "hasBinding")) {
            return newElementDefinitionMock(parameterType, hasBinding);
        }
        return newInstanceOf(parameterType);
    }

    private static List<Constructor<?>> sortedConstructors() {
        List<Constructor<?>> constructors = new ArrayList<Constructor<?>>(
                Arrays.asList(ElementDefinitionAccessorR5.class.getDeclaredConstructors()));
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                int leftPriority = priority(left);
                int rightPriority = priority(right);
                return rightPriority > leftPriority ? 1 : (rightPriority == leftPriority ? 0 : -1);
            }
        });
        return constructors;
    }

    private static int priority(Constructor<?> constructor) {
        int priority = constructor.getParameterTypes().length;
        for (Class<?> parameterType : constructor.getParameterTypes()) {
            if (IAccessorCache.class.isAssignableFrom(parameterType)
                    || parameterType.isAssignableFrom(IAccessorCache.class)) {
                priority += 100;
            }
            if (hasBooleanMethod(parameterType, "hasBinding")) {
                priority += 50;
            }
        }
        return priority;
    }

    private static boolean hasBooleanMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (name.equals(method.getName()) && method.getReturnType() == Boolean.TYPE) {
                    return true;
                }
            }
            for (Class<?> implementedInterface : current.getInterfaces()) {
                if (hasBooleanMethod(implementedInterface, name)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Object newInstanceOf(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable notMockable) {
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static Object answerObjectMethod(InvocationOnMock invocation) {
        String methodName = invocation.getMethod().getName();
        if ("equals".equals(methodName)) {
            Object[] arguments = invocation.getArguments();
            return Boolean.valueOf(arguments != null && arguments.length == 1
                    && arguments[0] == invocation.getMock());
        }
        if ("hashCode".equals(methodName)) {
            return Integer.valueOf(System.identityHashCode(invocation.getMock()));
        }
        if ("toString".equals(methodName)) {
            return "mock<" + System.identityHashCode(invocation.getMock()) + ">";
        }
        return null;
    }

    private static Object defaultValueFor(Class<?> type) {
        if (type == null) {
            return null;
        }
        if (type == Boolean.TYPE) {
            return Boolean.FALSE;
        }
        if (type == Byte.TYPE) {
            return Byte.valueOf((byte) 0);
        }
        if (type == Short.TYPE) {
            return Short.valueOf((short) 0);
        }
        if (type == Character.TYPE) {
            return Character.valueOf('\u0000');
        }
        if (type == Integer.TYPE) {
            return Integer.valueOf(0);
        }
        if (type == Long.TYPE) {
            return Long.valueOf(0L);
        }
        if (type == Float.TYPE) {
            return Float.valueOf(0.0f);
        }
        if (type == Double.TYPE) {
            return Double.valueOf(0.0d);
        }
        return null;
    }
}
