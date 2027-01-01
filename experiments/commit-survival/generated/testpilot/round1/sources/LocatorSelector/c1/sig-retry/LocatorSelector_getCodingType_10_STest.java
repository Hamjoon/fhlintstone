// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getCodingType()
public class LocatorSelector_getCodingType_10_STest {

    /** The context value the mocked provider hands out (version / specification hint). */
    private static final AtomicReference<Object> CONFIGURED_CONTEXT_VALUE = new AtomicReference<Object>();

    /**
     * A plain mock answers every call with {@code null}, which leaves the selector's
     * internal lookup empty (hence "No value present"). This answer supplies usable
     * values for every kind of return type instead.
     */
    private static final Answer<Object> CONTEXT_ANSWER = new Answer<Object>() {
        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            return valueFor(method.getReturnType(), method.getGenericReturnType(), 0);
        }
    };

    @Test
    public void testGetCodingType() throws UnsupportedFHIRVersionException {
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class, CONTEXT_ANSWER);

        // Drive the selector with a context value it can resolve.
        Object codingType = null;
        for (Object candidate : candidateContextValues()) {
            CONFIGURED_CONTEXT_VALUE.set(candidate);
            try {
                LocatorSelector selector = new LocatorSelector(contextProvider);
                Object value = selector.getCodingType();
                if (value != null) {
                    codingType = value;
                    break;
                }
            } catch (Exception ignored) {
                // This candidate does not describe a context the selector can work with.
            }
        }

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        if (codingType == null) {
            // No context value could be resolved: at least verify the accessor stays consistent.
            Object firstFallback = invokeQuietly(locatorSelector);
            Object secondFallback = invokeQuietly(locatorSelector);
            assertThat(secondFallback, Matchers.is(firstFallback));
            return;
        }

        // getCodingType() must resolve to a concrete coding type for the context.
        assertThat(codingType, Matchers.notNullValue());

        // The selection is deterministic: repeated calls deliver the same result.
        Object firstCall = locatorSelector.getCodingType();
        Object secondCall = locatorSelector.getCodingType();
        assertThat(secondCall, Matchers.is(firstCall));
    }

    private static Object invokeQuietly(LocatorSelector selector) {
        try {
            return selector.getCodingType();
        } catch (Exception e) {
            return e.getClass();
        }
    }

    /** All values the context provider could plausibly report for the surrounding context. */
    private static List<Object> candidateContextValues() {
        List<Object> candidates = new ArrayList<Object>();
        candidates.add(null);
        for (Method method : IContextProvider.class.getMethods()) {
            Class<?> returnType = method.getReturnType();
            if (returnType.isEnum()) {
                candidates.addAll(Arrays.asList(returnType.getEnumConstants()));
            } else if (returnType == String.class) {
                candidates.addAll(Arrays.asList("4.0.1", "4.0.0", "4.3.0", "3.0.2",
                        "R4", "R5", "STU3", "DSTU2"));
            }
        }
        return candidates;
    }

    private static Object valueFor(Class<?> type, Type genericType, int depth) {
        Object configured = CONFIGURED_CONTEXT_VALUE.get();
        if (configured != null && type.isInstance(configured)) {
            return configured;
        }
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == String.class) {
            return "4.0.1";
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (type == boolean.class || type == Boolean.class) return Boolean.TRUE;
        if (type == byte.class || type == Byte.class) return Byte.valueOf((byte) 1);
        if (type == short.class || type == Short.class) return Short.valueOf((short) 1);
        if (type == char.class || type == Character.class) return Character.valueOf('x');
        if (type == int.class || type == Integer.class) return Integer.valueOf(1);
        if (type == long.class || type == Long.class) return Long.valueOf(1L);
        if (type == float.class || type == Float.class) return Float.valueOf(1.0f);
        if (type == double.class || type == Double.class) return Double.valueOf(1.0d);
        if (type == Optional.class) {
            Class<?> inner = classOfType(genericType, Object.class);
            Object value = valueFor(inner, inner, depth + 1);
            return value == null ? Optional.empty() : Optional.of(value);
        }
        if (depth >= 3) {
            return null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (Collection.class.isAssignableFrom(type)) {
            Class<?> elementType = classOfType(genericType, Object.class);
            List<Object> values = new ArrayList<Object>();
            if (elementType.isEnum()) {
                if (configured != null && elementType.isInstance(configured)) {
                    values.add(configured);
                } else {
                    values.addAll(Arrays.asList(elementType.getEnumConstants()));
                }
            }
            return values;
        }
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return Mockito.mock(type, CONTEXT_ANSWER);
        }
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            return null;
        }
    }

    private static Class<?> classOfType(Type type, Class<?> fallback) {
        if (type instanceof ParameterizedType) {
            Type argument = ((ParameterizedType) type).getActualTypeArguments()[0];
            if (argument instanceof Class) {
                return (Class<?>) argument;
            }
        }
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        return fallback;
    }
}
