// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.function.Supplier;

import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CanonicalTypeAccessorR5_getValue_1_SUTest {

    @Test
    public void testGetValue() throws Exception {
        final String canonicalUrl = "http://example.com/fhir/StructureDefinition/example-profile";

        // given a CanonicalType carrying a value ...
        final CanonicalType canonicalType = new CanonicalType(canonicalUrl);
        final CanonicalTypeAccessorR5 accessor = newAccessor(canonicalType);

        // when the value is requested ...
        final Optional<String> value = accessor.getValue();

        // then it is handed out as a present Optional holding the canonical URL
        assertNotNull("getValue() must never return null", value);
        assertTrue("getValue() must be present for a populated CanonicalType", value.isPresent());
        assertThat(value.get(), Matchers.equalTo(canonicalUrl));

        // and a CanonicalType without any value results in an empty Optional
        final CanonicalTypeAccessorR5 emptyAccessor = newAccessor(new CanonicalType());

        final Optional<String> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyValue);
        assertThat(emptyValue, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Builds the accessor under test.  The accessor's constructor additionally demands an
     * {@code IAccessorCache} collaborator which plays no role for {@code getValue()}; an inert
     * stand-in is supplied so that this test does not depend on any concrete cache implementation.
     */
    private static CanonicalTypeAccessorR5 newAccessor(final CanonicalType type) throws Exception {
        final Constructor<?> constructor = accessorConstructor();
        final Object cache = newCache(constructor.getParameterTypes()[0]);
        return (CanonicalTypeAccessorR5) constructor.newInstance(cache, type);
    }

    private static Constructor<?> accessorConstructor() {
        for (final Constructor<?> constructor : CanonicalTypeAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2 && CanonicalType.class.equals(parameterTypes[1])) {
                constructor.setAccessible(true);
                return constructor;
            }
        }
        throw new IllegalStateException(
                "CanonicalTypeAccessorR5 does not expose a (cache, CanonicalType) constructor");
    }

    private static Object newCache(final Class<?> cacheType) throws Exception {
        if (cacheType == null || cacheType == Object.class || cacheType == void.class) {
            return null;
        }
        if (cacheType.isInterface()) {
            ClassLoader loader = cacheType.getClassLoader();
            if (loader == null) {
                loader = Thread.currentThread().getContextClassLoader();
            }
            if (loader == null) {
                loader = InertCache.class.getClassLoader();
            }
            return Proxy.newProxyInstance(loader, new Class<?>[] { cacheType }, new InertCache());
        }
        try {
            final Constructor<?> constructor = cacheType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException e) {
            return null;
        }
    }

    /** A cache stand-in that never caches anything and simply hands out neutral defaults. */
    private static final class InertCache implements InvocationHandler {

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) {
            final String name = method.getName();
            final Class<?> returnType = method.getReturnType();

            if ("hashCode".equals(name) && noArgs(args)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("equals".equals(name) && args != null && args.length == 1) {
                return Boolean.valueOf(proxy == args[0]);
            }
            if ("toString".equals(name) && noArgs(args)) {
                return "InertCache";
            }
            if (args != null) {
                for (final Object arg : args) {
                    if (arg instanceof Supplier) {
                        final Object supplied = ((Supplier<?>) arg).get();
                        if (supplied != null && returnType.isInstance(supplied)) {
                            return supplied;
                        }
                    }
                }
            }
            return defaultValue(returnType);
        }

        private static boolean noArgs(final Object[] args) {
            return args == null || args.length == 0;
        }

        private static Object defaultValue(final Class<?> type) {
            if (!type.isPrimitive()) {
                return Optional.class.isAssignableFrom(type) ? Optional.empty() : null;
            }
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return Character.valueOf('\0');
            }
            if (type == byte.class) {
                return Byte.valueOf((byte) 0);
            }
            if (type == short.class) {
                return Short.valueOf((short) 0);
            }
            if (type == int.class) {
                return Integer.valueOf(0);
            }
            if (type == long.class) {
                return Long.valueOf(0L);
            }
            if (type == float.class) {
                return Float.valueOf(0f);
            }
            if (type == double.class) {
                return Double.valueOf(0d);
            }
            return null;
        }
    }
}
