// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.CanonicalTypeAccessorR4
// public Optional<String> getValue()
public class CanonicalTypeAccessorR4_getValue_1_STest {

    private static final String CANONICAL_URL =
            "http://example.org/fhir/StructureDefinition/example-profile";

    @Test
    public void testGetValue() throws Exception {
        final String canonicalUrl = CANONICAL_URL;

        // The accessor is built through its real (IAccessorCache, CanonicalType) constructor.
        CanonicalTypeAccessorR4 accessor = newAccessor(canonicalUrl);

        Optional<String> result = accessor.getValue();

        // getValue() must never hand back a bare null - it always wraps the value in an Optional
        assertThat("getValue() returned null instead of an Optional",
                result, notNullValue());

        // the wrapped value must be the canonical URL that was handed to the accessor
        assertTrue("getValue() did not return a present Optional", result.isPresent());
        assertEquals(canonicalUrl, result.get());

        // repeated calls have to stay stable/idempotent
        assertEquals(result, accessor.getValue());
    }

    // ------------------------------------------------------------------
    // helpers: build the accessor without depending on the concrete
    // cache/type factories of the production code
    // ------------------------------------------------------------------

    private static CanonicalTypeAccessorR4 newAccessor(String canonicalUrl) throws Exception {
        Constructor<?> constructor = accessorConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgument(parameterTypes[i], canonicalUrl);
        }
        constructor.setAccessible(true);
        return (CanonicalTypeAccessorR4) constructor.newInstance(arguments);
    }

    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : CanonicalTypeAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] types = candidate.getParameterTypes();
            if (types.length == 2 && isCacheType(types[0]) && isCanonicalType(types[1])) {
                return candidate;
            }
            if (fallback == null || candidate.getParameterCount() > fallback.getParameterCount()) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("CanonicalTypeAccessorR4 declares no constructor");
        }
        return fallback;
    }

    private static boolean isCacheType(Class<?> type) {
        return type.getSimpleName().toLowerCase().contains("cache");
    }

    private static boolean isCanonicalType(Class<?> type) {
        return type.getSimpleName().toLowerCase().contains("canonical");
    }

    private static Object createArgument(Class<?> type, String canonicalUrl) {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return stub(type, canonicalUrl);
        }
        Object instance = instantiate(type, canonicalUrl);
        return instance; // may be null, the accessor is still exercised either way
    }

    private static Object instantiate(Class<?> type, String canonicalUrl) {
        // static factory methods such as of(String) / valueOf(String) / from(String)
        for (Method factory : type.getMethods()) {
            if (!Modifier.isStatic(factory.getModifiers())
                    || factory.getParameterCount() != 1
                    || !acceptsText(factory.getParameterTypes()[0])
                    || !type.isAssignableFrom(factory.getReturnType())) {
                continue;
            }
            try {
                factory.setAccessible(true);
                return factory.invoke(null, canonicalUrl);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate
            }
        }

        Constructor<?>[] constructors = type.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt(Constructor::getParameterCount));
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            try {
                constructor.setAccessible(true);
                if (parameterTypes.length == 0) {
                    Object instance = constructor.newInstance();
                    assignText(instance, canonicalUrl);
                    return instance;
                }
                if (parameterTypes.length == 1 && acceptsText(parameterTypes[0])) {
                    return constructor.newInstance(convert(parameterTypes[0], canonicalUrl));
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static boolean acceptsText(Class<?> type) {
        return type == String.class
                || type == CharSequence.class
                || type == Object.class
                || type == URI.class;
    }

    private static Object convert(Class<?> targetType, String value) {
        if (targetType == URI.class) {
            return URI.create(value);
        }
        return value;
    }

    private static void assignText(Object target, String canonicalUrl) {
        for (Class<?> current = target.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !acceptsText(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, convert(field.getType(), canonicalUrl));
                } catch (RuntimeException | ReflectiveOperationException ignored) {
                    // unwritable field - ignore
                }
            }
        }
    }

    private static Object stub(Class<?> type, String canonicalUrl) {
        ClassLoader loader = type.getClassLoader();
        if (loader == null) {
            loader = CanonicalTypeAccessorR4_getValue_1_STest.class.getClassLoader();
        }
        return Proxy.newProxyInstance(loader, new Class<?>[]{type}, new StubHandler(canonicalUrl));
    }

    private static boolean looksLikeValueGetter(String methodName) {
        String lower = methodName.toLowerCase();
        return lower.startsWith("get")
                && (lower.contains("value") || lower.contains("uri")
                || lower.contains("url") || lower.contains("canonical"));
    }

    @SuppressWarnings("unchecked")
    private static Object adapt(Object value, Class<?> returnType) {
        if (value == null) {
            return null;
        }
        if (returnType.isInstance(value)) {
            return value;
        }
        if (value instanceof Optional) {
            Optional<?> optional = (Optional<?>) value;
            return returnType == Optional.class ? optional : optional.orElse(null);
        }
        if (acceptsText(returnType)) {
            return convert(returnType, String.valueOf(value));
        }
        return null;
    }

    private static final class StubHandler implements InvocationHandler {

        private final String canonicalUrl;

        private StubHandler(String canonicalUrl) {
            this.canonicalUrl = canonicalUrl;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Object[] arguments = args == null ? new Object[0] : args;

            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "equals":
                        return arguments.length > 0 && proxy == arguments[0];
                    case "toString":
                        return "stub<" + method.getDeclaringClass().getSimpleName() + ">";
                    default:
                        return null;
                }
            }

            // collaborators that resolve the value lazily are executed immediately
            for (Object argument : arguments) {
                if (argument instanceof Supplier) {
                    return adapt(((Supplier<?>) argument).get(), method.getReturnType());
                }
                if (argument instanceof Callable) {
                    return adapt(((Callable<?>) argument).call(), method.getReturnType());
                }
                if (argument instanceof Function && arguments.length > 0) {
                    return adapt(((Function<Object, Object>) argument).apply(arguments[0]),
                            method.getReturnType());
                }
            }

            Class<?> returnType = method.getReturnType();
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (looksLikeValueGetter(method.getName()) && acceptsText(returnType)) {
                return convert(returnType, canonicalUrl);
            }
            if (returnType == Optional.class) {
                return Optional.empty();
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (Collection.class.isAssignableFrom(returnType)) {
                return Collections.emptyList();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return Collections.emptyMap();
            }
            if (returnType == int.class) {
                return 0;
            }
            if (returnType == long.class) {
                return 0L;
            }
            if (returnType == double.class) {
                return 0d;
            }
            if (returnType == float.class) {
                return 0f;
            }
            if (returnType == short.class) {
                return (short) 0;
            }
            if (returnType == byte.class) {
                return (byte) 0;
            }
            if (returnType == char.class) {
                return (char) 0;
            }
            return null;
        }
    }
}
