// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import org.hl7.fhir.r4.model.CanonicalType;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * The production class exposes the constructor {@code CanonicalTypeAccessorR4(IAccessorCache, CanonicalType)},
 * therefore the accessor cannot be instantiated with the wrapped model alone.
 *
 * Because the concrete cache type / implementation is not part of this test's contract, the cache
 * collaborator is resolved reflectively: interfaces are stubbed with a small stateful proxy that
 * behaves like a memoising cache (so a lazy supplier handed to the cache is really evaluated),
 * concrete classes are instantiated through their most simple constructor.
 */
public class CanonicalTypeAccessorR4_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // --- Case 1: the wrapped CanonicalType carries a value -------------------
        final String expectedUrl = "http://example.org/fhir/StructureDefinition/example-profile";
        final CanonicalType populatedCanonicalType = new CanonicalType(expectedUrl);

        final CanonicalTypeAccessorR4 populatedAccessor = newAccessor(populatedCanonicalType);

        final Optional<String> populatedResult = populatedAccessor.getValue();

        assertNotNull("getValue() must never return null", populatedResult);
        assertTrue("getValue() must be present for a populated CanonicalType", populatedResult.isPresent());
        assertEquals(expectedUrl, populatedResult.get());
        assertThat(populatedResult.get(), is(equalTo(expectedUrl)));

        // --- Case 2: the wrapped CanonicalType is empty --------------------------
        final CanonicalType emptyCanonicalType = new CanonicalType();
        assertFalse("Sanity check: the fixture must not carry a value", emptyCanonicalType.hasValue());

        final CanonicalTypeAccessorR4 emptyAccessor = newAccessor(emptyCanonicalType);

        final Optional<String> emptyResult = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("getValue() must be empty for an unpopulated CanonicalType", emptyResult.isPresent());
        assertThat(emptyResult, is(Optional.empty()));
    }

    // ------------------------------------------------------------------ helpers --

    /** Builds the SUT using whichever constructor accepts the wrapped {@link CanonicalType}. */
    private static CanonicalTypeAccessorR4 newAccessor(final CanonicalType target) throws Exception {
        Constructor<?> candidate = null;
        for (final Constructor<?> constructor : CanonicalTypeAccessorR4.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2 && CanonicalType.class.isAssignableFrom(parameterTypes[1])) {
                candidate = constructor;
                break;
            }
        }
        if (candidate == null) {
            for (final Constructor<?> constructor : CanonicalTypeAccessorR4.class.getDeclaredConstructors()) {
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                if (parameterTypes.length == 1 && CanonicalType.class.isAssignableFrom(parameterTypes[0])) {
                    candidate = constructor;
                    break;
                }
            }
        }
        assertNotNull("CanonicalTypeAccessorR4 must offer a constructor taking a CanonicalType", candidate);

        candidate.setAccessible(true);
        final Class<?>[] parameterTypes = candidate.getParameterTypes();
        if (parameterTypes.length == 1) {
            return (CanonicalTypeAccessorR4) candidate.newInstance(target);
        }
        final Object cache = createCollaborator(parameterTypes[0], 0);
        return (CanonicalTypeAccessorR4) candidate.newInstance(cache, target);
    }

    /** Creates a usable instance (or stub) for the given collaborator type. */
    private static Object createCollaborator(final Class<?> type, final int depth) {
        if (type == null || depth > 3) {
            return null;
        }
        if (type.isPrimitive()) {
            return defaultValue(type);
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type == String.class) {
            return "";
        }
        if (type.isInterface()) {
            return newStub(type);
        }
        if (Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        try {
            final Constructor<?> noArg = type.getDeclaredConstructor();
            noArg.setAccessible(true);
            return noArg.newInstance();
        } catch (final ReflectiveOperationException ignored) {
            // fall through - try to satisfy the declared parameters instead
        }
        for (final Constructor<?> constructor : type.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean resolvable = true;
            for (int i = 0; i < parameterTypes.length && resolvable; i++) {
                arguments[i] = createCollaborator(parameterTypes[i], depth + 1);
                resolvable = arguments[i] != null;
            }
            if (!resolvable) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (final ReflectiveOperationException ignored) {
                // try the next constructor
            }
        }
        return null;
    }

    private static Object newStub(final Class<?> stubType) {
        ClassLoader loader = stubType.getClassLoader();
        if (loader == null) {
            loader = CanonicalTypeAccessorR4_getValue_1_SBUTest.class.getClassLoader();
        }
        return Proxy.newProxyInstance(loader, new Class<?>[]{stubType}, new CacheStub());
    }

    /** Minimal memoising stand-in for the accessor cache. */
    private static final class CacheStub implements InvocationHandler {

        private final Map<Object, Object> stored = new HashMap<>();

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] arguments) {
            final String name = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                switch (name) {
                    case "equals":
                        return proxy == (arguments == null || arguments.length == 0 ? null : arguments[0]);
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "toString":
                        return "StubAccessorCache";
                    default:
                        return null;
                }
            }

            final Class<?> returnType = method.getReturnType();
            final Object key = (arguments == null || arguments.length == 0) ? null : arguments[0];
            final Supplier<?> supplier = firstSupplier(arguments);
            final Function<Object, Object> function = firstFunction(arguments);

            if (supplier != null || function != null) {
                if (stored.containsKey(key)) {
                    return adapt(stored.get(key), returnType);
                }
                final Object computed = (supplier != null) ? supplier.get() : function.apply(key);
                stored.put(key, computed);
                return adapt(computed, returnType);
            }

            if (stored.containsKey(key)) {
                return adapt(stored.get(key), returnType);
            }

            if (arguments != null && arguments.length >= 2) {
                stored.put(arguments[0], arguments[1]);
            }
            return defaultValue(returnType);
        }

        private static Supplier<?> firstSupplier(final Object[] arguments) {
            if (arguments == null) {
                return null;
            }
            for (final Object argument : arguments) {
                if (argument instanceof Supplier) {
                    return (Supplier<?>) argument;
                }
            }
            return null;
        }

        private static Function<Object, Object> firstFunction(final Object[] arguments) {
            if (arguments == null) {
                return null;
            }
            for (final Object argument : arguments) {
                if (argument instanceof Function) {
                    @SuppressWarnings("unchecked")
                    final Function<Object, Object> function = (Function<Object, Object>) argument;
                    return function;
                }
            }
            return null;
        }

        private static Object adapt(final Object value, final Class<?> returnType) {
            if (returnType == Optional.class) {
                if (value instanceof Optional) {
                    return value;
                }
                return Optional.ofNullable(value);
            }
            if (value instanceof Optional) {
                return ((Optional<?>) value).orElse(null);
            }
            if (returnType.isPrimitive()) {
                if (value == null) {
                    return defaultValue(returnType);
                }
                if (returnType == boolean.class && value instanceof Boolean) {
                    return value;
                }
                if (returnType == char.class && value instanceof Character) {
                    return value;
                }
                if (value instanceof Number) {
                    return value;
                }
                return defaultValue(returnType);
            }
            if (value == null) {
                return defaultValue(returnType);
            }
            return value;
        }
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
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
        if (type == double.class) {
            return 0d;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<>();
        }
        if (Collection.class.isAssignableFrom(type) || Iterable.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        return null;
    }
}
