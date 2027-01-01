// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4B_getValue_1_STest {

    /** Value handed back by the mocked cache whenever a String is requested. */
    private static final String CANNED_CANONICAL_VALUE = "canonical/canned-value";

    @Test
    public void testGetValue() throws Exception {
        // The accessor is built on top of the shared accessor cache, which is
        // replaced by a mock so that no real cache state is required here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class, cacheAnswer());
        Mockito.verifyNoInteractions(cache);

        // The accessor is constructed reflectively: its second collaborator
        // (the canonical type descriptor) is created in a way that does not
        // depend on that type's concrete API.
        CanonicalTypeAccessorR4B accessor = newAccessor(cache);

        // getValue() must always deliver a result container, never null.
        Optional<String> value = accessor.getValue();

        assertNotNull("getValue() must never return null", value);
        assertThat("getValue() must return an Optional", value, Matchers.instanceOf(Optional.class));

        // If a canonical value is available it must be a usable, non-empty string.
        if (value.isPresent()) {
            assertThat("present canonical value must not be null",
                    value.get(), Matchers.notNullValue());
            assertThat("present canonical value must not be blank",
                    value.get().trim(), Matchers.not(Matchers.is(Matchers.emptyString())));
        }
    }

    // ------------------------------------------------------------------
    // construction helpers
    // ------------------------------------------------------------------

    private static CanonicalTypeAccessorR4B newAccessor(IAccessorCache cache) throws Exception {
        Constructor<?> constructor = accessorConstructor();
        constructor.setAccessible(true);
        Class<?>[] parameterTypes = constructor.getParameterTypes();

        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = parameterTypes[i].isInstance(cache)
                    ? cache
                    : instantiate(parameterTypes[i], 0);
        }

        try {
            return (CanonicalTypeAccessorR4B) constructor.newInstance(arguments);
        } catch (InvocationTargetException primary) {
            Object[] fallback = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                fallback[i] = parameterTypes[i].isInstance(cache) ? cache : null;
            }
            try {
                return (CanonicalTypeAccessorR4B) constructor.newInstance(fallback);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException secondary) {
                Throwable cause = primary.getCause() != null ? primary.getCause() : primary;
                throw new IllegalStateException(
                        "Could not instantiate " + CanonicalTypeAccessorR4B.class.getName(), cause);
            }
        }
    }

    private static Constructor<?> accessorConstructor() {
        Constructor<?>[] constructors = CanonicalTypeAccessorR4B.class.getDeclaredConstructors();
        Constructor<?> fallback = null;
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0 && IAccessorCache.class.isAssignableFrom(parameterTypes[0])) {
                return constructor;
            }
            if (fallback == null) {
                fallback = constructor;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException(
                    "No constructor found for " + CanonicalTypeAccessorR4B.class.getName());
        }
        return fallback;
    }

    /** Creates a best-effort instance of the given collaborator type. */
    private static Object instantiate(Class<?> type, int depth) {
        if (type == null || depth > 2) {
            return null;
        }

        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }

        if (type.isInterface()) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }

        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, (left, right) ->
                Integer.compare(left.getParameterCount(), right.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            for (Object[] arguments : argumentVariants(constructor.getParameterTypes(), depth)) {
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(arguments);
                } catch (Throwable ignored) {
                    // try the next variant / constructor
                }
            }
        }

        for (Method method : type.getMethods()) {
            if (Modifier.isStatic(method.getModifiers())
                    && method.getParameterCount() == 0
                    && type.equals(method.getReturnType())) {
                try {
                    return method.invoke(null);
                } catch (Throwable ignored) {
                    // try the next factory method
                }
            }
        }

        return null;
    }

    private static List<Object[]> argumentVariants(Class<?>[] parameterTypes, int depth) {
        List<Object[]> variants = new ArrayList<>();
        variants.add(fillArguments(parameterTypes, depth, null));
        variants.add(fillArguments(parameterTypes, depth, "CanonicalType"));
        variants.add(fillArguments(parameterTypes, depth, ""));
        return variants;
    }

    private static Object[] fillArguments(Class<?>[] parameterTypes, int depth, String stringValue) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType == String.class) {
                arguments[i] = stringValue;
            } else if (parameterType.isPrimitive()) {
                arguments[i] = primitiveDefault(parameterType);
            } else if (parameterType == Optional.class) {
                arguments[i] = Optional.empty();
            } else if (parameterType.isArray()) {
                arguments[i] = Array.newInstance(parameterType.getComponentType(), 0);
            } else if (Collection.class.isAssignableFrom(parameterType)) {
                arguments[i] = Collections.emptyList();
            } else if (Set.class.isAssignableFrom(parameterType)) {
                arguments[i] = Collections.emptySet();
            } else if (Map.class.isAssignableFrom(parameterType)) {
                arguments[i] = Collections.emptyMap();
            } else {
                arguments[i] = instantiate(parameterType, depth + 1);
            }
        }
        return arguments;
    }

    private static Object primitiveDefault(Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (parameterType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (parameterType == char.class) {
            return Character.valueOf((char) 0);
        }
        if (parameterType == int.class) {
            return Integer.valueOf(0);
        }
        if (parameterType == long.class) {
            return Long.valueOf(0L);
        }
        if (parameterType == float.class) {
            return Float.valueOf(0f);
        }
        if (parameterType == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    // ------------------------------------------------------------------
    // cache mock behaviour
    // ------------------------------------------------------------------

    private static Answer<Object> cacheAnswer() {
        return new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                String methodName = invocation.getMethod().getName();
                if ("toString".equals(methodName)) {
                    return "IAccessorCache-mock";
                }
                if ("hashCode".equals(methodName)) {
                    return System.identityHashCode(invocation.getMock());
                }
                if ("equals".equals(methodName)) {
                    Object[] arguments = invocation.getArguments();
                    boolean same = arguments.length == 1 && invocation.getMock().equals(arguments[0]);
                    return same ? Boolean.TRUE : Boolean.FALSE;
                }
                return stubValueFor(invocation.getMethod().getReturnType());
            }
        };
    }

    private static Object stubValueFor(Class<?> returnType) {
        if (returnType == Optional.class) {
            return Optional.empty();
        }
        if (returnType == String.class || returnType == CharSequence.class) {
            return CANNED_CANONICAL_VALUE;
        }
        if (returnType == boolean.class || returnType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == byte.class || returnType == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class || returnType == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == char.class || returnType == Character.class) {
            return Character.valueOf((char) 0);
        }
        if (returnType == int.class || returnType == Integer.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class || returnType == Long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class || returnType == Float.class) {
            return Float.valueOf(0f);
        }
        if (returnType == double.class || returnType == Double.class) {
            return Double.valueOf(0d);
        }
        if (Collection.class.isAssignableFrom(returnType)) {
            return Collections.emptyList();
        }
        if (Set.class.isAssignableFrom(returnType)) {
            return Collections.emptySet();
        }
        if (Map.class.isAssignableFrom(returnType)) {
            return Collections.emptyMap();
        }
        if (returnType.isArray()) {
            return Array.newInstance(returnType.getComponentType(), 0);
        }
        return null;
    }
}
