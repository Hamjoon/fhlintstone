package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ElementDefinition;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Unit test for {@link ElementDefinitionAccessorR4#getType()}.
 */
public class ElementDefinitionAccessorR4_getType_10_STest {

    @Test
    public void testGetType() throws Exception {
        // given: an ElementDefinition that declares two types
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setPath("Patient.name");
        elementDefinition.addType().setCode("string");
        elementDefinition.addType().setCode("http://hl7.org/fhir/data-types");

        ElementDefinitionAccessorR4 accessor = newAccessor(elementDefinition);

        // when / then: every declared type is exposed through its own accessor
        assertThat(accessor.getType(), Matchers.hasSize(2));
        assertEquals(elementDefinition.getType().size(), accessor.getType().size());

        // and: none of the delivered accessors is missing
        assertNotNull(accessor.getType().get(0));
        assertNotNull(accessor.getType().get(1));

        // and: repeated invocations deliver a consistent (immutable) result
        assertEquals(accessor.getType(), accessor.getType());
    }

    /**
     * The accessor is built from an {@code IAccessorCache} plus the wrapped element.
     * The cache is created reflectively so that this test does not depend on the
     * concrete cache implementation (nor on its package).
     */
    private static ElementDefinitionAccessorR4 newAccessor(ElementDefinition elementDefinition) throws Exception {
        Constructor<?> constructor = Arrays.stream(ElementDefinitionAccessorR4.class.getDeclaredConstructors())
                .filter(c -> c.getParameterCount() == 2
                        && ElementDefinition.class.isAssignableFrom(c.getParameterTypes()[1]))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "ElementDefinitionAccessorR4 has no (IAccessorCache, ElementDefinition) constructor"));
        constructor.setAccessible(true);
        return (ElementDefinitionAccessorR4) constructor.newInstance(
                newCache(constructor.getParameterTypes()[0]), elementDefinition);
    }

    private static Object newCache(Class<?> cacheType) {
        if (!cacheType.isInterface()) {
            try {
                Constructor<?> defaultConstructor = cacheType.getDeclaredConstructor();
                defaultConstructor.setAccessible(true);
                return defaultConstructor.newInstance();
            } catch (ReflectiveOperationException ignored) {
                // no usable default constructor -> fall back to a dynamic proxy
            }
        }
        return Proxy.newProxyInstance(cacheType.getClassLoader(),
                new Class<?>[]{cacheType}, new CacheStub());
    }

    /** Minimal, stateful stand-in for the accessor cache. */
    private static final class CacheStub implements InvocationHandler {

        private final Map<Object, Object> entries = new HashMap<>();

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "equals":
                        return proxy == (args == null ? null : args[0]);
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "AccessorCacheStub";
                    default:
                        return null;
                }
            }

            String name = method.getName();
            Class<?> returnType = method.getReturnType();

            // put-like methods simply remember the value
            if (args != null && args.length == 2 && (name.startsWith("put") || name.startsWith("add")
                    || name.startsWith("set") || name.startsWith("store")
                    || name.startsWith("register") || name.startsWith("cache"))) {
                entries.put(args[0], args[1]);
                return defaultValue(returnType);
            }

            // compute-like methods delegate to the supplied supplier / function
            if (args != null && args.length >= 1) {
                Object last = args[args.length - 1];
                if (last instanceof Supplier) {
                    Object value = ((Supplier<?>) last).get();
                    entries.put(args[0], value);
                    return value;
                }
                if (last instanceof Function) {
                    Object value = ((Function<?, ?>) last).apply(args[0]);
                    entries.put(args[0], value);
                    return value;
                }
            }

            // get-like methods read from the local store
            if (args != null && args.length == 1) {
                String lowerCaseName = name.toLowerCase(Locale.ROOT);
                if (lowerCaseName.startsWith("get") || lowerCaseName.startsWith("find")
                        || lowerCaseName.startsWith("contains") || lowerCaseName.startsWith("load")) {
                    return entries.get(args[0]);
                }
            }

            return defaultValue(returnType);
        }

        private Object defaultValue(Class<?> type) {
            if (!type.isPrimitive() || type == void.class) {
                return null;
            }
            if (type == boolean.class) {
                return false;
            }
            if (type == char.class) {
                return (char) 0;
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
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
            return 0d;
        }
    }
}
