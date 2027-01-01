package de.fhlintstone.generator;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;

public class GeneratedTypeNameRegistry_getNestedClassName_4_SBTest {

    private static final URI PARENT_URI = URI.create("http://example.org/StructureDefinition/Organization");
    private static final String ELEMENT_ID = "name";
    private static final String UNKNOWN_ELEMENT_ID = "notRegisteredElement";

    @Test
    public void testGetNestedClassName() throws Exception {
        final GeneratedTypeNameRegistry registry = newRegistry();

        // getNestedClassName() logs its arguments and reads the internal map of class names,
        // therefore both have to be usable on the instance under test.
        initialiseLogger(registry);

        final Field classNamesField = findField(registry.getClass(), "classNames");
        assertNotNull("GeneratedTypeNameRegistry has to keep its class names in a 'classNames' field", classNamesField);
        classNamesField.setAccessible(true);
        if (classNamesField.get(registry) == null) {
            classNamesField.set(registry, new HashMap<URI, Object>());
        }

        @SuppressWarnings("unchecked")
        final Map<URI, Object> classNames = (Map<URI, Object>) classNamesField.get(registry);

        // register a class name for the nested element and use the very same URI the
        // production code builds internally
        final Object className = createNestedClassValue(classNamesField);
        final URI searchURI = buildNestedURI(registry, PARENT_URI, ELEMENT_ID);
        classNames.put(searchURI, className);

        final Optional<?> result = registry.getNestedClassName(PARENT_URI, ELEMENT_ID);

        assertTrue("a registered nested class name has to be returned", result.isPresent());
        assertSame("the registered class name has to be returned unchanged", className, result.get());

        assertFalse("an element without a registered class name has to result in an empty optional",
                registry.getNestedClassName(PARENT_URI, UNKNOWN_ELEMENT_ID).isPresent());
    }

    private static GeneratedTypeNameRegistry newRegistry() {
        final Constructor<?>[] constructors = GeneratedTypeNameRegistry.class.getDeclaredConstructors();
        Arrays.sort(constructors, Comparator.comparingInt((Constructor<?> constructor) -> constructor.getParameterCount()));
        for (final Constructor<?> constructor : constructors) {
            try {
                constructor.setAccessible(true);
                final Class<?>[] parameterTypes = constructor.getParameterTypes();
                final Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = createInstance(parameterTypes[i]);
                }
                return (GeneratedTypeNameRegistry) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next available constructor
            }
        }
        return Mockito.mock(GeneratedTypeNameRegistry.class, Mockito.CALLS_REAL_METHODS);
    }

    private static void initialiseLogger(final Object target) throws Exception {
        final Field loggerField = findField(target.getClass(), "logger");
        if (loggerField == null || Modifier.isStatic(loggerField.getModifiers())) {
            return; // static loggers are initialised together with their class
        }
        loggerField.setAccessible(true);
        if (loggerField.get(target) != null) {
            return;
        }
        loggerField.set(target, Mockito.mock(loggerField.getType(), passthroughAnswer()));
    }

    /**
     * The logging facade hands its (last) argument back to the caller, e.g. {@code logger.exit(value)}.
     */
    private static Answer<Object> passthroughAnswer() {
        return invocation -> {
            final Method method = invocation.getMethod();
            final Class<?> returnType = method.getReturnType();
            if (returnType == void.class || returnType == Void.class) {
                return null;
            }
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "hashCode":
                        return System.identityHashCode(invocation.getMock());
                    case "equals":
                        return invocation.getArguments().length > 0 && invocation.getArguments()[0] == invocation.getMock();
                    default:
                        return "logger";
                }
            }
            final Object[] arguments = invocation.getArguments();
            return arguments.length == 0 ? null : arguments[arguments.length - 1];
        };
    }

    private static URI buildNestedURI(final GeneratedTypeNameRegistry registry, final URI parentURI, final String elementId) throws Exception {
        for (Class<?> current = registry.getClass(); current != null; current = current.getSuperclass()) {
            try {
                final Method method = current.getDeclaredMethod("buildNestedURI", URI.class, String.class);
                method.setAccessible(true);
                return (URI) method.invoke(registry, parentURI, elementId);
            } catch (NoSuchMethodException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        return parentURI.resolve(elementId);
    }

    private static Object createNestedClassValue(final Field classNamesField) {
        Type valueType = Object.class;
        final Type genericType = classNamesField.getGenericType();
        if (genericType instanceof ParameterizedType) {
            final Type[] typeArguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (typeArguments.length > 1 && typeArguments[1] instanceof Class) {
                valueType = typeArguments[1];
            }
        }
        return createInstance(valueType instanceof Class ? (Class<?>) valueType : Object.class);
    }

    private static Object createInstance(final Class<?> type) {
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
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable instantiationFailed) {
            return Mockito.mock(type);
        }
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        return null;
    }
}
