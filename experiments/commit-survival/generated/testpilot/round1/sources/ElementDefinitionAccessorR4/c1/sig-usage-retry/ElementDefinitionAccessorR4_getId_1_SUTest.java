// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4
// public Optional<String> getId()
public class ElementDefinitionAccessorR4_getId_1_SUTest {

    @Test
    public void testGetId() throws Exception {
        // given an element definition that carries an id
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.id");

        final ElementDefinitionAccessorR4 sut = newAccessor(elementDefinition);

        // when/then the accessor exposes the id as a present Optional
        assertThat(sut.getId(), Matchers.equalTo(Optional.of("ElementDefinition.id")));

        // given an element definition without an id
        final ElementDefinition emptyElementDefinition = new ElementDefinition();

        final ElementDefinitionAccessorR4 emptySut = newAccessor(emptyElementDefinition);

        // when/then the accessor signals the missing id with an empty Optional
        assertThat(emptySut.getId(), Matchers.equalTo(Optional.<String>empty()));

        // removing the id afterwards is reflected by the accessor as well
        elementDefinition.setId(null);
        assertThat(sut.getId(), Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Builds the system under test. The accessor requires an {@code IAccessorCache}
     * next to the wrapped element, therefore a harmless cache instance is created
     * for the very first constructor parameter.
     */
    private static ElementDefinitionAccessorR4 newAccessor(final ElementDefinition elementDefinition)
            throws Exception {

        final Constructor<?> constructor = findAccessorConstructor();
        constructor.setAccessible(true);

        final Object cache = createCache(constructor.getParameterTypes()[0]);

        try {
            return (ElementDefinitionAccessorR4) constructor.newInstance(cache, elementDefinition);
        } catch (final InvocationTargetException exception) {
            final Throwable cause = exception.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw exception;
        }
    }

    private static Constructor<?> findAccessorConstructor() {
        for (final Constructor<?> candidate : ElementDefinitionAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = candidate.getParameterTypes();
            if (parameterTypes.length == 2 && ElementDefinition.class.equals(parameterTypes[1])) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "No constructor of ElementDefinitionAccessorR4 accepting an ElementDefinition was found");
    }

    private static Object createCache(final Class<?> cacheType) throws Exception {
        if (cacheType.isInterface()) {
            return Proxy.newProxyInstance(
                    cacheType.getClassLoader() == null
                            ? ElementDefinitionAccessorR4.class.getClassLoader()
                            : cacheType.getClassLoader(),
                    new Class<?>[] { cacheType },
                    new CacheStub());
        }

        try {
            final Constructor<?> defaultConstructor = cacheType.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (final Exception ignored) {
            return null;
        }
    }

    /**
     * A neutral stand-in for the accessor cache: callbacks handed to the cache are
     * executed, everything else is answered with an empty/default value.
     */
    private static final class CacheStub implements InvocationHandler {

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
            final Object[] arguments = (args == null) ? new Object[0] : args;

            for (int index = 0; index < arguments.length; index++) {
                final Object argument = arguments[index];
                if (argument instanceof Supplier) {
                    return ((Supplier<?>) argument).get();
                }
                if (argument instanceof Function) {
                    return ((Function<?, ?>) argument).apply(index > 0 ? arguments[index - 1] : null);
                }
            }

            final String name = method.getName();
            if ("toString".equals(name)) {
                return "AccessorCacheStub";
            }
            if ("hashCode".equals(name)) {
                return System.identityHashCode(proxy);
            }
            if ("equals".equals(name)) {
                return proxy == (arguments.length > 0 ? arguments[0] : null);
            }

            final Class<?> returnType = method.getReturnType();
            if (returnType == void.class) {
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
                return Character.valueOf('\0');
            }
            if (returnType == int.class) {
                return Integer.valueOf(0);
            }
            if (returnType == long.class) {
                return Long.valueOf(0L);
            }
            if (returnType == float.class) {
                return Float.valueOf(0.0f);
            }
            if (returnType == double.class) {
                return Double.valueOf(0.0d);
            }
            if (Optional.class.isAssignableFrom(returnType)) {
                return Optional.empty();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return new LinkedHashMap<Object, Object>();
            }
            if (Collection.class.isAssignableFrom(returnType)) {
                return new ArrayList<Object>();
            }
            return null;
        }
    }
}
