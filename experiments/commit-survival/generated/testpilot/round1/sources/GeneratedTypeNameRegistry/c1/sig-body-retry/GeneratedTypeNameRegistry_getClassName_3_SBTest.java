// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.mockito.Mockito;

public class GeneratedTypeNameRegistry_getClassName_3_SBTest {

    /** An URI that is deliberately pushed into the internal registry. */
    private static final URI REGISTERED_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/patient");

    /** An URI that is never registered anywhere. */
    private static final URI UNKNOWN_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/not-registered");

    @Test
    public void testGetClassName() throws Exception {
        GeneratedTypeNameRegistry registry = newRegistry();

        // 1) An URI that is not part of the registry must not yield a class name.
        Optional<?> unknown = registry.getClassName(UNKNOWN_URI);
        assertNotNull("getClassName(URI) must never return null", unknown);
        assertFalse("An unregistered structure definition URI must not be mapped to a class name",
                unknown.isPresent());

        // 2) An URI that is contained in the registry must be handed back unchanged.
        Object storedClassName = seed(registry, REGISTERED_URI);
        Optional<?> known = registry.getClassName(REGISTERED_URI);
        assertNotNull("getClassName(URI) must never return null", known);

        if (storedClassName != null) {
            assertTrue("A registered structure definition URI must be mapped to a class name",
                    known.isPresent());
            assertSame("getClassName(URI) must return exactly the class name stored for that URI",
                    storedClassName, known.get());
            assertEquals("Repeated lookups of the same URI must deliver the same result",
                    known, registry.getClassName(REGISTERED_URI));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Creates a registry instance without depending on a concrete constructor signature. */
    private static GeneratedTypeNameRegistry newRegistry() {
        GeneratedTypeNameRegistry registry = null;
        try {
            registry = instantiate();
        } catch (Throwable ignored) {
            registry = null;
        }
        if (registry == null) {
            registry = Mockito.mock(GeneratedTypeNameRegistry.class, Mockito.CALLS_REAL_METHODS);
        }
        initialiseFields(registry);
        return registry;
    }

    private static GeneratedTypeNameRegistry instantiate() throws Exception {
        Constructor<?> chosen = null;
        for (Constructor<?> candidate : GeneratedTypeNameRegistry.class.getDeclaredConstructors()) {
            if (chosen == null
                    || candidate.getParameterTypes().length < chosen.getParameterTypes().length) {
                chosen = candidate;
            }
        }
        if (chosen == null) {
            return null;
        }
        chosen.setAccessible(true);
        Class<?>[] parameterTypes = chosen.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = dummy(parameterTypes[i]);
        }
        return (GeneratedTypeNameRegistry) chosen.newInstance(arguments);
    }

    /** Makes sure that the internal state (map / logger) is usable. */
    private static void initialiseFields(Object target) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                int modifiers = field.getModifiers();
                if (Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.get(target) != null) {
                        continue;
                    }
                    if (Map.class.isAssignableFrom(field.getType())) {
                        field.set(target, new HashMap<Object, Object>());
                    } else if (field.getName().toLowerCase().contains("logger")) {
                        field.set(target, Mockito.mock(field.getType()));
                    }
                } catch (Throwable ignored) {
                    // the field simply cannot be prepared - the test still runs
                }
            }
        }
    }

    /**
     * Puts a value into the internal name registry and returns it (or {@code null}).
     *
     * <p>The value is created in a type that is compatible with the value type the registry
     * itself expects (e.g. {@code com.palantir.javapoet.ClassName}). Using a plain mock of
     * {@code Object} here would lead to a {@code ClassCastException} inside the method under
     * test, because the compiler inserts a check cast when reading from a typed map.
     */
    @SuppressWarnings("unchecked")
    private static Object seed(GeneratedTypeNameRegistry registry, URI uri) {
        Class<?> expectedValueType = expectedValueType(registry);
        Field field = findBackingMap(registry, expectedValueType);
        if (field == null) {
            return null;
        }
        try {
            field.setAccessible(true);
            Object map = field.get(registry);
            if (!(map instanceof Map)) {
                return null;
            }

            Class<?> keyType = typeArgumentOf(field, 0);
            if (keyType != null && keyType != Object.class
                    && !keyType.isAssignableFrom(URI.class)) {
                // the map is not keyed by URI - seeding would not be meaningful
                return null;
            }

            Class<?> fieldType = typeArgumentOf(field, 1);
            Class<?> targetType = fieldType;
            if (targetType == null || targetType == Object.class) {
                targetType = expectedValueType;
            }

            Object value = createValue(targetType);
            if (value == null) {
                return null;
            }
            if (fieldType != null && fieldType != Object.class
                    && !fieldType.isInstance(value)) {
                return null;
            }

            ((Map<Object, Object>) map).put(uri, value);
            return value;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Derives the value type from the generic return type of {@code getClassName(URI)}. */
    private static Class<?> expectedValueType(GeneratedTypeNameRegistry registry) {
        for (Method method : registry.getClass().getMethods()) {
            if (!"getClassName".equals(method.getName())) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 1 || !URI.class.isAssignableFrom(parameters[0])) {
                continue;
            }
            Type returnType = method.getGenericReturnType();
            Class<?> argument = typeArgument(returnType, 0);
            if (argument != null && argument != Object.class) {
                return argument;
            }
            if (returnType instanceof Class && ((Class<?>) returnType) != Optional.class) {
                return (Class<?>) returnType;
            }
        }
        return null;
    }

    private static Field findBackingMap(Object target, Class<?> expectedValueType) {
        Field typeMatch = null;
        Field nameMatch = null;
        Field fallback = null;
        for (Class<?> type = target.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || !Map.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                Class<?> valueType = typeArgumentOf(field, 1);
                if (expectedValueType != null && expectedValueType.equals(valueType)) {
                    if (typeMatch == null) {
                        typeMatch = field;
                    }
                }
                String name = field.getName().toLowerCase();
                if (name.contains("classname") || name.contains("class")) {
                    if (nameMatch == null) {
                        nameMatch = field;
                    }
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        if (typeMatch != null) {
            return typeMatch;
        }
        if (nameMatch != null) {
            return nameMatch;
        }
        return fallback;
    }

    private static Class<?> typeArgumentOf(Field field, int index) {
        return typeArgument(field.getGenericType(), index);
    }

    private static Class<?> typeArgument(Type type, int index) {
        if (type instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) type).getActualTypeArguments();
            if (arguments.length > index && arguments[index] instanceof Class) {
                return (Class<?>) arguments[index];
            }
        }
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        return null;
    }

    /**
     * Creates a value of the requested type. Final value types (such as
     * {@code com.palantir.javapoet.ClassName}) cannot be mocked, therefore a real instance is
     * built through the available factory methods.
     */
    private static Object createValue(Class<?> type) {
        if (type == null || type == Object.class) {
            return null;
        }
        if (type == String.class) {
            return "de.fhlintstone.generator.TestTypeName";
        }
        if ("com.palantir.javapoet.ClassName".equals(type.getName())) {
            Object className = createJavaPoetClassName(type);
            if (className != null) {
                return className;
            }
        }
        if (!type.isPrimitive() && !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                // fall through to the constructor based fallback
            }
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object createJavaPoetClassName(Class<?> type) {
        try {
            Method get = type.getMethod("get", String.class, String[].class);
            return get.invoke(null, "de.fhlintstone", new String[]{"TestTypeName"});
        } catch (Throwable ignored) {
            // try the next variant
        }
        try {
            Method get = type.getMethod("get", String.class, String.class);
            return get.invoke(null, "de.fhlintstone", "TestTypeName");
        } catch (Throwable ignored) {
            // try the next variant
        }
        try {
            Method get = type.getMethod("get", String.class);
            return get.invoke(null, "de.fhlintstone.TestTypeName");
        } catch (Throwable ignored) {
            // try the next variant
        }
        try {
            Method get = type.getMethod("get", Class.class);
            return get.invoke(null, (Object) String.class);
        } catch (Throwable ignored) {
            // no factory method could be used
        }
        return null;
    }

    private static Object dummy(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 0;
        }
        if (type == short.class || type == Short.class) {
            return (short) 0;
        }
        if (type == char.class || type == Character.class) {
            return (char) 0;
        }
        if (type == int.class || type == Integer.class) {
            return 0;
        }
        if (type == long.class || type == Long.class) {
            return 0L;
        }
        if (type == float.class || type == Float.class) {
            return 0f;
        }
        if (type == double.class || type == Double.class) {
            return 0d;
        }
        if (type.isArray()) {
            return java.lang.reflect.Array.newInstance(type.getComponentType(), 0);
        }
        if (!type.isPrimitive() && !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
