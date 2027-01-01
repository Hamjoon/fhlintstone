// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

import org.hl7.fhir.r5.model.ValueSet;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getDescription()
public class ValueSetAccessorR5_getDescription_3_STest {

    private static final Object NO_VALUE = new Object();

    @Test
    public void testGetDescription() {
        // given - a value set carrying a description
        String expectedDescription = "Codes for the administrative female gender";
        ValueSet valueSet = new ValueSet();
        valueSet.setDescription(expectedDescription);

        // when
        ValueSetAccessorR5 accessor = newAccessor(valueSet);
        Optional<String> description = accessor.getDescription();

        // then - the description is wrapped in an Optional and passed through unchanged
        assertNotNull("getDescription() must never return null", description);
        assertTrue("the description must be present", description.isPresent());
        assertEquals(expectedDescription, description.get());
        assertThat(description, Matchers.equalTo(Optional.of(expectedDescription)));

        // and - a value set without a description yields an empty Optional
        ValueSetAccessorR5 emptyAccessor = newAccessor(new ValueSet());
        Optional<String> missingDescription = emptyAccessor.getDescription();
        assertNotNull("getDescription() must never return null", missingDescription);
        assertFalse("a value set without description must result in an empty Optional",
                missingDescription.isPresent());
        assertThat(missingDescription, Matchers.equalTo(Optional.empty()));
    }

    /**
     * Builds the accessor under test. The production constructor demands an accessor cache
     * next to the {@link ValueSet}; the description is a plain pass-through value, therefore a
     * harmless stub cache is used (falling back to {@code null} should no stub be buildable).
     */
    private static ValueSetAccessorR5 newAccessor(ValueSet valueSet) {
        Object cache = newCacheStub();
        if (cache == null) {
            return new ValueSetAccessorR5(null, valueSet);
        }
        return construct(cache, valueSet);
    }

    private static ValueSetAccessorR5 construct(Object cache, ValueSet valueSet) {
        for (Constructor<?> candidate : ValueSetAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && ValueSet.class.isAssignableFrom(parameterTypes[1])) {
                try {
                    candidate.setAccessible(true);
                    return (ValueSetAccessorR5) candidate.newInstance(cache, valueSet);
                } catch (Exception e) {
                    throw new AssertionError("Unable to instantiate ValueSetAccessorR5", e);
                }
            }
        }
        throw new AssertionError("No ValueSetAccessorR5 constructor taking a cache and a ValueSet found");
    }

    private static Object newCacheStub() {
        Class<?> cacheType = cacheTypeOfAccessorConstructor();
        if (cacheType == null || !cacheType.isInterface()) {
            return null;
        }
        List<Class<?>> interfaces = new ArrayList<>();
        collectInterfaces(cacheType, interfaces);
        try {
            return Proxy.newProxyInstance(cacheType.getClassLoader(),
                    interfaces.toArray(new Class<?>[0]), new CacheStub());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Class<?> cacheTypeOfAccessorConstructor() {
        for (Constructor<?> candidate : ValueSetAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && ValueSet.class.isAssignableFrom(parameterTypes[1])) {
                return parameterTypes[0];
            }
        }
        return null;
    }

    private static void collectInterfaces(Class<?> type, List<Class<?>> target) {
        if (type == null || target.contains(type)) {
            return;
        }
        target.add(type);
        for (Class<?> superInterface : type.getInterfaces()) {
            collectInterfaces(superInterface, target);
        }
    }

    /** Minimal, self-contained stand-in for the accessor cache. */
    private static final class CacheStub implements InvocationHandler {

        private final Map<Object, Object> stored = new LinkedHashMap<>();

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("equals".equals(name)) {
                return proxy == (args == null || args.length == 0 ? null : args[0]);
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name)) {
                return "ValueSetAccessorR5 cache stub";
            }

            if (args != null && args.length >= 2 && isWriteMethod(name)) {
                stored.put(args[0], args[1]);
            }
            if (args != null && args.length >= 1) {
                Object cached = stored.get(args[0]);
                if (cached != null) {
                    return adapt(cached, method.getReturnType());
                }
            }
            if (args != null) {
                for (Object argument : args) {
                    Object supplied = supply(argument);
                    if (supplied != NO_VALUE) {
                        return adapt(supplied, method.getReturnType());
                    }
                }
            }
            return defaultValue(method.getReturnType());
        }

        private static boolean isWriteMethod(String name) {
            String lower = name.toLowerCase(Locale.ROOT);
            return lower.startsWith("put") || lower.startsWith("set") || lower.startsWith("add")
                    || lower.startsWith("store") || lower.startsWith("save")
                    || lower.startsWith("register") || lower.startsWith("update")
                    || lower.startsWith("cache");
        }

        private static Object supply(Object argument) {
            if (argument instanceof Supplier) {
                return ((Supplier<?>) argument).get();
            }
            if (argument instanceof Callable) {
                try {
                    return ((Callable<?>) argument).call();
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }
            return NO_VALUE;
        }

        private static Object adapt(Object value, Class<?> returnType) {
            if (value == null) {
                return defaultValue(returnType);
            }
            if (returnType.isInstance(value)) {
                return value;
            }
            if (returnType == Optional.class) {
                return Optional.of(value);
            }
            return defaultValue(returnType);
        }

        private static Object defaultValue(Class<?> returnType) {
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == int.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == double.class) {
                return Double.valueOf(0d);
            }
            if (returnType == float.class) {
                return Float.valueOf(0f);
            }
            if (returnType == short.class) {
                return Short.valueOf((short) 0);
            }
            if (returnType == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (returnType == char.class) {
                return Character.valueOf('\0');
            }
            if (returnType == Optional.class) {
                return Optional.empty();
            }
            return null;
        }
    }
}
// the test above fails with the following error: ... (fixed test)
