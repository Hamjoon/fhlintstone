// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hl7.fhir.r5.model.CanonicalType;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR5
// public Optional<String> getValue()
public class CanonicalTypeAccessorR5_getValue_1_STest {

    private static final String CANONICAL_URL = "http://example.org/fhir/ValueSet/example";

    @Test
    public void testGetValue() {
        // given: a canonical element carrying a value
        CanonicalType canonicalType = new CanonicalType();
        canonicalType.setValue(CANONICAL_URL);

        CanonicalTypeAccessorR5 accessor = newAccessor(canonicalType);

        // when: the value is requested
        Optional<String> value = accessor.getValue();

        // then: the value is handed out wrapped in an Optional (never null)
        assertNotNull("getValue() must always return an Optional", value);
        assertTrue("the canonical value must be present", value.isPresent());
        assertThat(value, equalTo(Optional.of(CANONICAL_URL)));

        // and: an element without a value yields an empty Optional
        CanonicalTypeAccessorR5 emptyAccessor = newAccessor(new CanonicalType());

        Optional<String> emptyValue = emptyAccessor.getValue();

        assertNotNull("getValue() must always return an Optional", emptyValue);
        assertFalse("an unset canonical element must not deliver a value", emptyValue.isPresent());
    }

    /**
     * The accessor under test is built through its (IAccessorCache, CanonicalType) constructor.
     * The cache is not relevant for reading a plain canonical value, therefore a harmless
     * stand-in is supplied so that the test does not depend on a concrete cache implementation.
     */
    private static CanonicalTypeAccessorR5 newAccessor(CanonicalType type) {
        for (Constructor<?> constructor : CanonicalTypeAccessorR5.class.getConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2 && parameterTypes[1] == CanonicalType.class) {
                Object cache = newCache(parameterTypes[0]);
                try {
                    return (CanonicalTypeAccessorR5) constructor.newInstance(cache, type);
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError("could not instantiate CanonicalTypeAccessorR5", e);
                }
            }
        }
        throw new AssertionError("CanonicalTypeAccessorR5 exposes no (cache, CanonicalType) constructor");
    }

    private static Object newCache(Class<?> cacheType) {
        if (cacheType == null || !cacheType.isInterface()) {
            return null;
        }
        ClassLoader classLoader = cacheType.getClassLoader();
        if (classLoader == null) {
            classLoader = CanonicalTypeAccessorR5_getValue_1_STest.class.getClassLoader();
        }
        return Proxy.newProxyInstance(classLoader, new Class<?>[] { cacheType }, new NoOpCache());
    }

    private static final class NoOpCache implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            Class<?> returnType = method.getReturnType();

            if ("equals".equals(name) && method.getParameterCount() == 1) {
                return proxy == args[0];
            }
            if ("hashCode".equals(name) && method.getParameterCount() == 0) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name) && method.getParameterCount() == 0) {
                return "NoOpCache";
            }

            if (returnType == Optional.class) {
                return Optional.empty();
            }
            if (returnType == boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == byte.class) {
                return (byte) 0;
            }
            if (returnType == short.class) {
                return (short) 0;
            }
            if (returnType == int.class) {
                return 0;
            }
            if (returnType == long.class) {
                return 0L;
            }
            if (returnType == float.class) {
                return 0f;
            }
            if (returnType == double.class) {
                return 0d;
            }
            if (returnType == char.class) {
                return (char) 0;
            }
            if (Set.class.isAssignableFrom(returnType)) {
                return Collections.emptySet();
            }
            if (List.class.isAssignableFrom(returnType)) {
                return Collections.emptyList();
            }
            return null;
        }
    }
}
