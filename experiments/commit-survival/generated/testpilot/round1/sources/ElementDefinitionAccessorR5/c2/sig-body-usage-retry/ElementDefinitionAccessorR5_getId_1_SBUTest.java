// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ElementDefinitionAccessorR5_getId_1_SBUTest {

    /**
     * Builds the accessor under test. The production constructor requires an
     * {@code IAccessorCache} as first argument, so the cache is created
     * reflectively (a no-op proxy for an interface, a default instance for a
     * class) to keep this test independent of the concrete cache type.
     */
    private static ElementDefinitionAccessorR5 accessorFor(ElementDefinition elementDefinition) {
        try {
            Constructor<?> constructor = null;
            for (Constructor<?> candidate : ElementDefinitionAccessorR5.class.getConstructors()) {
                Class<?>[] parameterTypes = candidate.getParameterTypes();
                if (parameterTypes.length == 2
                        && ElementDefinition.class.isAssignableFrom(parameterTypes[1])) {
                    constructor = candidate;
                    break;
                }
            }
            if (constructor == null) {
                throw new IllegalStateException("No (cache, ElementDefinition) constructor found on "
                        + ElementDefinitionAccessorR5.class.getName());
            }
            constructor.setAccessible(true);
            return (ElementDefinitionAccessorR5) constructor.newInstance(
                    cacheInstance(constructor.getParameterTypes()[0]), elementDefinition);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not create ElementDefinitionAccessorR5", e);
        }
    }

    private static Object cacheInstance(Class<?> cacheType) {
        if (cacheType == null || cacheType.isPrimitive() || cacheType == void.class) {
            return null;
        }
        if (cacheType.isInterface()) {
            ClassLoader loader = cacheType.getClassLoader();
            if (loader == null) {
                loader = ElementDefinitionAccessorR5_getId_1_SBUTest.class.getClassLoader();
            }
            return Proxy.newProxyInstance(loader, new Class<?>[]{cacheType}, new NoOpCache());
        }
        try {
            Constructor<?> defaultConstructor = cacheType.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            return defaultConstructor.newInstance();
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static final class NoOpCache implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            Class<?> returnType = method.getReturnType();
            if (returnType == void.class) {
                return null;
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
            if (returnType == char.class) {
                return (char) 0;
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
            return null;
        }
    }

    @Test
    public void testGetId() {
        // given - an element definition that carries an id
        final ElementDefinition elementDefinitionWithId = new ElementDefinition();
        elementDefinitionWithId.setId("Patient.name.given");

        final ElementDefinitionAccessorR5 accessorWithId = accessorFor(elementDefinitionWithId);

        // when
        final Optional<String> id = accessorWithId.getId();

        // then
        assertThat(id, Matchers.is(Matchers.<Optional<String>>equalTo(
                Optional.of("Patient.name.given"))));
        assertTrue(id.isPresent());
        assertEquals("Patient.name.given", id.get());

        // given - an element definition without any id
        final ElementDefinition elementDefinitionWithoutId = new ElementDefinition();
        assertFalse(elementDefinitionWithoutId.hasId());

        final ElementDefinitionAccessorR5 accessorWithoutId = accessorFor(elementDefinitionWithoutId);

        // when
        final Optional<String> emptyId = accessorWithoutId.getId();

        // then
        assertThat(emptyId, Matchers.is(Matchers.<Optional<String>>equalTo(
                Optional.<String>empty())));
        assertFalse(emptyId.isPresent());
    }
}
