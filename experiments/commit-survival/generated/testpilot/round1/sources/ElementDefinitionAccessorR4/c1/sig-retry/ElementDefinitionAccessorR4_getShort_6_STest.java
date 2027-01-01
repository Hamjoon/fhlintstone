package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ElementDefinitionAccessorR4_getShort_6_STest {

    @Test
    public void testGetShort() throws Exception {
        // given
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.id");
        elementDefinition.setShort("Simple Value One");

        // the accessor requires an IAccessorCache in addition to the ElementDefinition
        ElementDefinitionAccessorR4 accessor = newAccessor(elementDefinition);
        assertNotNull("the accessor must have been created", accessor);

        // when
        Optional<String> shortValue = accessor.getShort();

        // then
        assertNotNull("getShort() must never return null", shortValue);
        assertTrue("getShort() must return a value when the short element is set", shortValue.isPresent());
        assertEquals("Simple Value One", shortValue.get());
    }

    /**
     * Builds the accessor for the given element. The constructor of
     * ElementDefinitionAccessorR4 takes an IAccessorCache as first argument, which is
     * irrelevant for this test - therefore a harmless stand-in is created.
     */
    private static ElementDefinitionAccessorR4 newAccessor(final ElementDefinition elementDefinition) throws Exception {
        for (final Constructor<?> constructor : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();

            if (parameterTypes.length == 1 && ElementDefinition.class.isAssignableFrom(parameterTypes[0])) {
                return (ElementDefinitionAccessorR4) constructor.newInstance(elementDefinition);
            }

            if (parameterTypes.length == 2 && ElementDefinition.class.isAssignableFrom(parameterTypes[1])) {
                return (ElementDefinitionAccessorR4) constructor.newInstance(newCache(parameterTypes[0]), elementDefinition);
            }
        }
        throw new IllegalStateException("No suitable constructor found for ElementDefinitionAccessorR4");
    }

    private static Object newCache(final Class<?> cacheType) {
        if (!cacheType.isInterface()) {
            return null;
        }
        return Proxy.newProxyInstance(cacheType.getClassLoader(), new Class<?>[] { cacheType }, new CacheStub());
    }

    /**
     * Behaves like an empty cache: nothing is cached, therefore every lookup yields
     * "no value" and lazy computations are executed via the given supplier.
     */
    private static final class CacheStub implements InvocationHandler {

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) {
            final String name = method.getName();
            if ("equals".equals(name)) {
                return proxy == (args == null || args.length == 0 ? null : args[0]);
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            if ("toString".equals(name)) {
                return "AccessorCacheStub";
            }

            if (args != null) {
                for (final Object argument : args) {
                    if (argument instanceof Supplier) {
                        return adapt(method.getReturnType(), ((Supplier<?>) argument).get());
                    }
                }
            }
            return empty(method.getReturnType());
        }

        private static Object adapt(final Class<?> returnType, final Object value) {
            if (value == null) {
                return empty(returnType);
            }
            if (returnType.isInstance(value)) {
                return value;
            }
            if (Optional.class.equals(returnType)) {
                return Optional.of(value);
            }
            return value;
        }

        private static Object empty(final Class<?> returnType) {
            if (Optional.class.equals(returnType)) {
                return Optional.empty();
            }
            if (!returnType.isPrimitive()) {
                return null;
            }
            if (boolean.class.equals(returnType)) {
                return Boolean.FALSE;
            }
            if (char.class.equals(returnType)) {
                return (char) 0;
            }
            if (byte.class.equals(returnType)) {
                return (byte) 0;
            }
            if (short.class.equals(returnType)) {
                return (short) 0;
            }
            if (int.class.equals(returnType)) {
                return 0;
            }
            if (long.class.equals(returnType)) {
                return 0L;
            }
            if (float.class.equals(returnType)) {
                return 0f;
            }
            if (double.class.equals(returnType)) {
                return 0d;
            }
            return null;
        }
    }
}
