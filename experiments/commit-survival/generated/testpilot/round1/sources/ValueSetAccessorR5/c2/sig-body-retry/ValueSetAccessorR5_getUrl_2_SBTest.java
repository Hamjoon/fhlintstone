package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;

import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ValueSetAccessorR5
// public Optional<String> getUrl()
// @Override
//     public Optional<String> getUrl() {
//         if (this.valueSet.hasUrl()) {
//             return Optional.of(this.valueSet.getUrl());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ValueSetAccessorR5_getUrl_2_SBTest {

    /**
     * The constructor of {@code ValueSetAccessorR5} expects an {@code IAccessorCache}
     * as first argument. Since the cache is not touched by {@code getUrl()} we simply
     * build a suitable instance (dynamic proxy for the interface, no-arg constructor
     * for a concrete class) instead of hard coding an implementation class name.
     */
    private static Object createCache(final Class<?> cacheType) {
        if (cacheType == null || cacheType == void.class || cacheType == Void.class) {
            return null;
        }

        if (cacheType.isInterface()) {
            return Proxy.newProxyInstance(cacheType.getClassLoader(), new Class<?>[] { cacheType },
                    new DefaultReturnHandler());
        }

        try {
            final Constructor<?> ctor = cacheType.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (final Exception ignored) {
            // no usable no-arg constructor -> fall through
        }

        try {
            // last resort: allocate the instance without running any constructor
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return allocateInstance.invoke(unsafe, cacheType);
        } catch (final Exception ignored) {
            return null;
        }
    }

    private static Constructor<?> findValueSetConstructor() {
        for (final Constructor<?> candidate : ValueSetAccessorR5.class.getConstructors()) {
            final Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && ValueSet.class.isAssignableFrom(parameters[1])) {
                return candidate;
            }
        }
        throw new IllegalStateException("No (IAccessorCache, ValueSet) constructor found on "
                + ValueSetAccessorR5.class.getName());
    }

    private static ValueSetAccessorR5 newAccessor(final ValueSet valueSet) throws Exception {
        final Constructor<?> constructor = findValueSetConstructor();
        final Object cache = createCache(constructor.getParameterTypes()[0]);
        return (ValueSetAccessorR5) constructor.newInstance(cache, valueSet);
    }

    /**
     * Returns the "default value" of every method invocation so that the cache behaves
     * inertly (no side effects, no exceptions).
     */
    private static final class DefaultReturnHandler implements InvocationHandler {

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) {
            final Class<?> returnType = method.getReturnType();

            if (method.getDeclaringClass() == Object.class) {
                if ("equals".equals(method.getName())) {
                    return Boolean.valueOf(proxy == (args == null ? null : args[0]));
                }
                if ("hashCode".equals(method.getName())) {
                    return Integer.valueOf(System.identityHashCode(proxy));
                }
                if ("toString".equals(method.getName())) {
                    return "noop-" + returnType.getSimpleName() + "-cache";
                }
            }

            if (!returnType.isPrimitive()) {
                return null;
            }
            if (boolean.class.equals(returnType)) {
                return Boolean.FALSE;
            }
            if (byte.class.equals(returnType)) {
                return Byte.valueOf((byte) 0);
            }
            if (short.class.equals(returnType)) {
                return Short.valueOf((short) 0);
            }
            if (char.class.equals(returnType)) {
                return Character.valueOf('\0');
            }
            if (int.class.equals(returnType)) {
                return Integer.valueOf(0);
            }
            if (long.class.equals(returnType)) {
                return Long.valueOf(0L);
            }
            if (float.class.equals(returnType)) {
                return Float.valueOf(0f);
            }
            if (double.class.equals(returnType)) {
                return Double.valueOf(0d);
            }
            return null;
        }
    }

    @Test
    public void testGetUrl() throws Exception {
        final String expectedUrl = "https://example.org/fhir/ValueSet/test-value-set";

        // Case 1: the wrapped ValueSet carries a url -> Optional.of(url)
        final ValueSet valueSetWithUrl = new ValueSet();
        valueSetWithUrl.setUrl(expectedUrl);

        final ValueSetAccessorR5 accessorWithUrl = newAccessor(valueSetWithUrl);

        final Optional<String> resultWithUrl = accessorWithUrl.getUrl();

        assertNotNull("getUrl() must never return null", resultWithUrl);
        assertTrue("getUrl() must be present when the value set has a url", resultWithUrl.isPresent());
        assertEquals(expectedUrl, resultWithUrl.get());
        assertThat(resultWithUrl, Matchers.equalTo(Optional.of(expectedUrl)));

        // Case 2: the wrapped ValueSet has no url -> Optional.empty()
        final ValueSet valueSetWithoutUrl = new ValueSet();

        final ValueSetAccessorR5 accessorWithoutUrl = newAccessor(valueSetWithoutUrl);

        final Optional<String> resultWithoutUrl = accessorWithoutUrl.getUrl();

        assertNotNull("getUrl() must never return null", resultWithoutUrl);
        assertFalse("getUrl() must be empty when the value set has no url", resultWithoutUrl.isPresent());
        assertThat(resultWithoutUrl, Matchers.equalTo(Optional.<String>empty()));
    }
}
