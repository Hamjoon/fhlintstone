// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConceptDefinitionComponentAccessorR4_getProperty_3_SUTest {

    @Test
    public void testGetProperty() throws Exception {
        // given: a freshly created accessor around a concept definition component
        ConceptDefinitionComponentAccessorR4 sut = createSut();

        // when: all property accessors of the component are requested
        List<?> properties = sut.getProperty();

        // then: a list of property accessors is delivered (never null)
        assertThat("getProperty() must never return null", properties, Matchers.notNullValue());

        // and: the invocation is side effect free, therefore repeated calls are stable
        List<?> propertiesOnSecondCall = sut.getProperty();
        assertThat("getProperty() must always deliver a list", propertiesOnSecondCall, Matchers.notNullValue());
        assertEquals("getProperty() must be side effect free", properties.size(), propertiesOnSecondCall.size());

        // and: the declared contract is an immutable list, so modifications are rejected
        @SuppressWarnings("unchecked")
        List<Object> rawProperties = (List<Object>) (List<?>) properties;
        try {
            rawProperties.add(new Object());
            fail("getProperty() must return an immutable list of property accessors");
        } catch (UnsupportedOperationException expected) {
            // expected - the returned list must not be modifiable
        }
    }

    /**
     * Builds the system under test.
     * <p>
     * The accessor is constructed through its two argument constructor
     * (cache, wrapped component). Both collaborators are created generically so that the
     * test does not depend on a concrete cache implementation or on the exact package of
     * the cache abstraction - only on the accessor itself.
     */
    private static ConceptDefinitionComponentAccessorR4 createSut() throws Exception {
        Constructor<?> constructor = findRequiredConstructor();
        constructor.setAccessible(true);

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i]);
        }

        return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(arguments);
    }

    private static Constructor<?> findRequiredConstructor() {
        for (Constructor<?> constructor : ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 2) {
                return constructor;
            }
        }
        throw new IllegalStateException(
                "ConceptDefinitionComponentAccessorR4 does not expose a two argument constructor");
    }

    private static Object createArgument(Class<?> type) {
        if (type.isInterface()) {
            return Proxy.newProxyInstance(
                    type.getClassLoader(),
                    new Class<?>[]{type},
                    new StubInvocationHandler());
        }

        try {
            Constructor<?> defaultConstructor = type.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }

    /**
     * Neutral stand-in for the accessor cache: every call returns a harmless default value.
     */
    private static final class StubInvocationHandler implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            if ("equals".equals(name)) {
                return proxy == (args == null || args.length == 0 ? null : args[0]);
            }
            if ("toString".equals(name)) {
                return "accessor cache stub";
            }
            return defaultValue(method.getReturnType());
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        return null; // void
    }
}
