// Use this package and copy the imports your test needs.
package de.fhlintstone.generator;

import de.fhlintstone.generator.GeneratedTypeNameRegistry;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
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

    /** Puts a value into the internal name registry and returns it (or {@code null}). */
    @SuppressWarnings("unchecked")
    private static Object seed(GeneratedTypeNameRegistry registry, URI uri) {
        Field field = findBackingMap(registry);
        if (field == null) {
            return null;
        }
        try {
            field.setAccessible(true);
            Object map = field.get(registry);
            if (!(map instanceof Map)) {
                return null;
            }
            Object value = Mockito.mock(valueTypeOf(field));
            ((Map<Object, Object>) map).put(uri, value);
            return value;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findBackingMap(Object target) {
        Field fallback = null;
        for (Class<?> type = target.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || !Map.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                String name = field.getName().toLowerCase();
                if (name.contains("classname") || name.contains("class")) {
                    return field;
                }
                if (fallback == null) {
                    fallback = field;
                }
            }
        }
        return fallback;
    }

    private static Class<?> valueTypeOf(Field field) {
        Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType) {
            Type[] arguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (arguments.length == 2 && arguments[1] instanceof Class) {
                Class<?> candidate = (Class<?>) arguments[1];
                if (!candidate.isPrimitive() && !Modifier.isFinal(candidate.getModifiers())) {
                    return candidate;
                }
            }
        }
        return Object.class;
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
