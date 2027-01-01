// Use this package and copy the imports your test needs.
package de.fhlintstone.packages;

import de.fhlintstone.packages.PackageRegistry;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.collect.ImmutableMap;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PackageRegistry_getUnmetPackageDependencies_9_SBTest {

    @Test
    public void testGetUnmetPackageDependencies() throws Exception {
        final PackageRegistry registry = newRegistry();
        initialiseLoggers(registry);

        final Class<?> packageType = packageType();

        // "Alpha.Pkg" 1.0.0 requires "Beta.Pkg" 1.0.0 -> satisfied: package names are compared
        // case insensitively and the surrounding whitespace of the version is ignored.
        final Object alpha = fakePackage(packageType, "Alpha.Pkg", "1.0.0",
                dependencies("Beta.Pkg", " 1.0.0 "));
        // "beta.pkg" 1.0.0 does not require anything.
        final Object beta = fakePackage(packageType, "beta.pkg", "1.0.0", dependencies());
        // "Delta.Pkg" 1.2.3 does not require anything.
        final Object delta = fakePackage(packageType, "Delta.Pkg", "1.2.3", dependencies());
        // "Gamma.Pkg" 2.0.0 requires "alpha.pkg" 3.0.0 (only 1.0.0 is available) and the
        // completely unknown package "No.Such.Pkg" 1.0.0 -> both are unmet.
        final Object gamma = fakePackage(packageType, "Gamma.Pkg", "2.0.0",
                dependencies("alpha.pkg", "3.0.0", "No.Such.Pkg", "1.0.0"));

        setPackages(registry, Arrays.asList(alpha, beta, delta, gamma));

        final List<String> unmet = registry.getUnmetPackageDependencies();

        assertThat(unmet, Matchers.containsInAnyOrder("alpha.pkg#3.0.0", "no.such.pkg#1.0.0"));

        // without any package every dependency would be unmet, so an empty registry yields none
        setPackages(registry, Collections.emptyList());

        assertTrue(registry.getUnmetPackageDependencies().isEmpty());
    }

    /** Creates a registry whose real (non mocked) methods are executed. */
    private static PackageRegistry newRegistry() {
        try {
            return Mockito.mock(PackageRegistry.class, Mockito.CALLS_REAL_METHODS);
        } catch (final Throwable ignored) {
            // the class cannot be mocked, fall back to its constructors
        }
        for (final Constructor<?> constructor : PackageRegistry.class.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                return (PackageRegistry) constructor.newInstance(
                        defaultArguments(constructor.getParameterTypes()));
            } catch (final Throwable ignored) {
                // try the next constructor
            }
        }
        throw new AssertionError("Unable to create an instance of " + PackageRegistry.class.getName());
    }

    private static Object[] defaultArguments(final Class<?>[] parameterTypes) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
                try {
                    return Mockito.mock(type);
                } catch (final Throwable ignored) {
                    // fall through and use null
                }
            }
            return null;
        }
        if (type == boolean.class) return Boolean.FALSE;
        if (type == byte.class) return Byte.valueOf((byte) 0);
        if (type == short.class) return Short.valueOf((short) 0);
        if (type == char.class) return Character.valueOf((char) 0);
        if (type == int.class) return Integer.valueOf(0);
        if (type == long.class) return Long.valueOf(0L);
        if (type == float.class) return Float.valueOf(0f);
        if (type == double.class) return Double.valueOf(0d);
        return null;
    }

    /** Makes sure that the slf4j loggers used by the registry are available. */
    private static void initialiseLoggers(final Object instance) {
        for (Class<?> type = instance.getClass(); type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (!Logger.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(instance) == null) {
                        field.set(instance, LoggerFactory.getLogger(PackageRegistry.class));
                    }
                } catch (final Throwable ignored) {
                    // nothing that can be done here
                }
            }
        }
    }

    /** Builds a stand in for a single package of the registry. */
    private static Object fakePackage(final Class<?> type, final String name, final String version,
                                      final Map<String, String> dependencies) {
        final Answer<Object> answer = invocation -> {
            switch (invocation.getMethod().getName()) {
                case "getName":
                    return name;
                case "getVersion":
                    return version;
                case "getDependencies":
                    // the return value has to match the declared return type of the method,
                    // which is an ImmutableMap (and not a plain LinkedHashMap)
                    return dependenciesOf(invocation.getMethod().getReturnType(), dependencies);
                default:
                    return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock(type, answer);
    }

    /**
     * Returns the given dependencies in a form that is compatible with the declared return
     * type of {@code getDependencies()} (an immutable map if such a type is required).
     */
    private static Object dependenciesOf(final Class<?> returnType, final Map<String, String> dependencies) {
        if (returnType != null && returnType.isAssignableFrom(ImmutableMap.class)) {
            final ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();
            for (final Map.Entry<String, String> entry : dependencies.entrySet()) {
                builder.put(entry.getKey(), entry.getValue());
            }
            return builder.build();
        }
        return new LinkedHashMap<String, String>(dependencies);
    }

    private static Map<String, String> dependencies(final String... nameVersionPairs) {
        final Map<String, String> result = new LinkedHashMap<>();
        for (int i = 0; i + 1 < nameVersionPairs.length; i += 2) {
            result.put(nameVersionPairs[i], nameVersionPairs[i + 1]);
        }
        return result;
    }

    /** Replaces the packages currently held by the registry. */
    private static void setPackages(final Object registry, final List<?> packages) throws Exception {
        for (Class<?> type = registry.getClass(); type != null; type = type.getSuperclass()) {
            final Field field;
            try {
                field = type.getDeclaredField("packages");
            } catch (final NoSuchFieldException e) {
                continue;
            }
            field.setAccessible(true);
            if (field.getType().isArray()) {
                final Object array = Array.newInstance(field.getType().getComponentType(), packages.size());
                for (int i = 0; i < packages.size(); i++) {
                    Array.set(array, i, packages.get(i));
                }
                field.set(registry, array);
            } else {
                field.set(registry, new ArrayList<Object>(packages));
            }
            return;
        }
        throw new AssertionError("Unable to find the 'packages' field of "
                + PackageRegistry.class.getName());
    }

    /** Determines the element type of the {@code packages} field of the registry. */
    private static Class<?> packageType() {
        for (Class<?> type = PackageRegistry.class; type != null; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (!"packages".equals(field.getName())) {
                    continue;
                }
                final Class<?> candidate = elementType(field.getGenericType());
                if (candidate != null) {
                    return candidate;
                }
            }
        }
        throw new AssertionError("Unable to determine the type of the packages of "
                + PackageRegistry.class.getName());
    }

    private static Class<?> elementType(final Type type) {
        if (type instanceof Class) {
            final Class<?> clazz = (Class<?>) type;
            return (clazz == Object.class) ? null : clazz;
        }
        if (type instanceof ParameterizedType) {
            for (final Type argument : ((ParameterizedType) type).getActualTypeArguments()) {
                final Class<?> candidate = elementType(argument);
                if (candidate != null) {
                    return candidate;
                }
            }
            return null;
        }
        if (type instanceof WildcardType) {
            final WildcardType wildcard = (WildcardType) type;
            for (final Type bound : wildcard.getLowerBounds()) {
                final Class<?> candidate = elementType(bound);
                if (candidate != null) {
                    return candidate;
                }
            }
            for (final Type bound : wildcard.getUpperBounds()) {
                final Class<?> candidate = elementType(bound);
                if (candidate != null) {
                    return candidate;
                }
            }
            return null;
        }
        if (type instanceof GenericArrayType) {
            return elementType(((GenericArrayType) type).getGenericComponentType());
        }
        return null;
    }
}
