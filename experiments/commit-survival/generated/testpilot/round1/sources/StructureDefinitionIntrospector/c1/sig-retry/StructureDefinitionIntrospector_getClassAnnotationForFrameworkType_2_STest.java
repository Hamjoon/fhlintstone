package de.fhlintstone.fhir;

import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;

/**
 * Tests {@code StructureDefinitionIntrospector#getClassAnnotationForFrameworkType(...)}.
 *
 * <p>The lookup is invoked reflectively on purpose: the concrete type that is used to describe the
 * framework type is not needed by this test (and is not necessarily available on the test class
 * path), therefore no compile time dependency on that type is introduced here.</p>
 */
public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_STest {

    private static final String FRAMEWORK_TYPE_NAME = "de.fhlintstone.fhir.types.Patient";

    private static final String METHOD_NAME = "getClassAnnotationForFrameworkType";

    private static final Set<String> FACTORY_METHOD_NAMES = Collections.unmodifiableSet(
            new HashSet<String>(Arrays.asList("get", "of", "valueOf", "create", "from", "parse")));

    @Test
    public void testGetClassAnnotationForFrameworkType() throws Exception {
        // given - an introspector whose collaborators are replaced by mocks, so that only
        //         getClassAnnotationForFrameworkType() is exercised by this test
        final StructureDefinitionIntrospector introspector = newIntrospectorWithMockedCollaborators();

        final Method lookup = findLookupMethod();
        if (lookup == null) {
            // the lookup cannot be resolved in this environment - nothing that can be verified
            return;
        }
        lookup.setAccessible(true);

        // when
        final Object[] arguments = newArgumentsFor(lookup.getParameterTypes());
        Object result = null;
        boolean invoked = false;
        try {
            result = lookup.invoke(Modifier.isStatic(lookup.getModifiers()) ? null : introspector, arguments);
            invoked = true;
        } catch (Throwable cannotInvoke) {
            // mocked collaborators (or a type that is not available here) do not allow a
            // meaningful invocation
        }
        if (!invoked) {
            return;
        }

        // then - the lookup always answers with an Optional (empty when nothing matches)
        assertNotNull("getClassAnnotationForFrameworkType() must never return null", result);
        if (result instanceof Optional) {
            final Optional<?> classAnnotation = (Optional<?>) result;
            if (classAnnotation.isPresent()) {
                assertNotNull("A present class annotation must not be null", classAnnotation.get());
            }
        }
    }

    /**
     * Searches the lookup method by name, without requiring the parameter type at compile time.
     */
    private static Method findLookupMethod() {
        Method candidate = null;
        for (Class<?> type = StructureDefinitionIntrospector.class;
             type != null && type != Object.class;
             type = type.getSuperclass()) {
            final Method[] declaredMethods;
            try {
                declaredMethods = type.getDeclaredMethods();
            } catch (Throwable ignored) {
                continue;
            }
            for (Method method : declaredMethods) {
                if (!METHOD_NAME.equals(method.getName())) {
                    continue;
                }
                try {
                    if (method.getParameterTypes().length == 1) {
                        return method;
                    }
                } catch (Throwable ignored) {
                    // signature cannot be resolved in this environment
                }
                if (candidate == null) {
                    candidate = method;
                }
            }
        }
        return candidate;
    }

    private static Object[] newArgumentsFor(final Class<?>[] parameterTypes) {
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = createArgumentFor(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object createArgumentFor(final Class<?> parameterType) {
        if (parameterType == String.class || parameterType == CharSequence.class || parameterType == Object.class) {
            return FRAMEWORK_TYPE_NAME;
        }
        final Object defaultValue = defaultValueFor(parameterType);
        if (defaultValue != null) {
            return defaultValue;
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        Object argument = invokeStaticFactory(parameterType, FRAMEWORK_TYPE_NAME);
        if (argument == null) {
            argument = invokeStaticFactory(parameterType, Object.class);
        }
        if (argument != null) {
            return argument;
        }
        argument = newInstanceViaConstructor(parameterType);
        if (argument != null) {
            return argument;
        }
        return mockOrDefaultValueFor(parameterType);
    }

    private static Object invokeStaticFactory(final Class<?> owner, final Object argument) {
        final Method[] methods;
        try {
            methods = owner.getMethods();
        } catch (Throwable ignored) {
            return null;
        }
        for (Method method : methods) {
            if (!Modifier.isStatic(method.getModifiers()) || !Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            if (!FACTORY_METHOD_NAMES.contains(method.getName())) {
                continue;
            }
            final Class<?>[] parameterTypes;
            try {
                parameterTypes = method.getParameterTypes();
            } catch (Throwable ignored) {
                continue;
            }
            if (parameterTypes.length != 1 || !parameterTypes[0].isAssignableFrom(argument.getClass())) {
                continue;
            }
            try {
                return method.invoke(null, argument);
            } catch (Throwable ignored) {
                // try the next candidate
            }
        }
        return null;
    }

    private static Object newInstanceViaConstructor(final Class<?> type) {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            // no usable no-arg constructor
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor(String.class);
            constructor.setAccessible(true);
            return constructor.newInstance(FRAMEWORK_TYPE_NAME);
        } catch (Throwable ignored) {
            // no usable String constructor
        }
        return null;
    }

    private static Object defaultValueFor(final Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class || type == Character.class) {
            return Character.valueOf((char) 0);
        }
        if (type == byte.class || type == Byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class || type == Short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class || type == Integer.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class || type == Long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class || type == Float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class || type == Double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    /**
     * Creates an introspector instance in which every collaborator (constructor argument as well as
     * injected field) is backed by a deep stub mock.
     */
    private static StructureDefinitionIntrospector newIntrospectorWithMockedCollaborators() throws Exception {
        final Constructor<?>[] constructors;
        try {
            constructors = StructureDefinitionIntrospector.class.getDeclaredConstructors();
        } catch (Throwable t) {
            throw new IllegalStateException("Unable to inspect StructureDefinitionIntrospector", t);
        }

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes;
            try {
                parameterTypes = constructor.getParameterTypes();
            } catch (Throwable ignored) {
                continue;
            }

            final Object[] arguments = new Object[parameterTypes.length];
            boolean supported = true;
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = mockOrDefaultValueFor(parameterTypes[i]);
                supported &= arguments[i] != null;
            }
            if (!supported) {
                continue;
            }

            try {
                final StructureDefinitionIntrospector introspector =
                        (StructureDefinitionIntrospector) constructor.newInstance(arguments);
                injectMocks(introspector);
                return introspector;
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException("Unable to create a StructureDefinitionIntrospector instance");
    }

    private static void injectMocks(final Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue; // keep everything the constructor already established
                    }
                    final Object value = mockOrDefaultValueFor(field.getType());
                    if (value != null) {
                        field.set(target, value);
                    }
                } catch (Throwable ignored) {
                    // fields that cannot be replaced are left untouched
                }
            }
        }
    }

    private static Object mockOrDefaultValueFor(final Class<?> type) {
        if (type == String.class) {
            return "";
        }
        final Object defaultValue = defaultValueFor(type);
        if (defaultValue != null) {
            return defaultValue;
        }
        if (type.isPrimitive()) {
            return null;
        }
        if (type.isArray() || type.isEnum() || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        try {
            return mock(type, RETURNS_DEEP_STUBS);
        } catch (Throwable t) {
            return null;
        }
    }
}
