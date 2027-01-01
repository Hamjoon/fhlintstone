// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.hl7.fhir.r4.model.ElementDefinition;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B
// public Optional<String> getDefinition()
// @Override
//     public Optional<String> getDefinition() {
//         if (this.elementDefinition.hasDefinition()) {
//             return Optional.of(this.elementDefinition.getDefinition());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ElementDefinitionAccessorR4B_getDefinition_5_SBTest {

    @Test
    public void testGetDefinition() throws Exception {
        // an element definition that carries a definition
        ElementDefinition withDefinition = new ElementDefinition();
        withDefinition.setPath("Patient.name");
        withDefinition.setDefinition("The name of the patient.");

        // an element definition without any definition
        ElementDefinition withoutDefinition = new ElementDefinition();
        withoutDefinition.setPath("Patient.gender");

        // case 1: hasDefinition() == true -> Optional.of(...)
        ElementDefinitionAccessorR4B accessorWithDefinition = newAccessor(withDefinition);
        Optional<String> definition = accessorWithDefinition.getDefinition();

        assertTrue("getDefinition() must return a present Optional when the element has a definition",
                definition.isPresent());
        assertEquals("The name of the patient.", definition.get());
        assertThat(definition, Matchers.equalTo(Optional.of("The name of the patient.")));

        // case 2: hasDefinition() == false -> Optional.empty()
        ElementDefinitionAccessorR4B accessorWithoutDefinition = newAccessor(withoutDefinition);
        Optional<String> emptyDefinition = accessorWithoutDefinition.getDefinition();

        assertFalse("getDefinition() must return an empty Optional when the element has no definition",
                emptyDefinition.isPresent());
        assertEquals(Optional.empty(), emptyDefinition);
    }

    /**
     * Creates an accessor for the given {@link ElementDefinition}.
     * <p>
     * The instantiation is done as defensively as possible: every declared constructor is tried
     * (simplest signature first), afterwards static factory methods are tried and, as a last
     * resort, an instance is allocated without running any constructor and the model object is
     * injected into the corresponding field(s). This makes the test independent of the exact
     * constructor signature (with or without an {@link IAccessorCache}, additional context
     * parameters, ...) and of the visibility of the constructor.
     */
    private static ElementDefinitionAccessorR4B newAccessor(ElementDefinition elementDefinition) throws Exception {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ElementDefinitionAccessorR4B.class.getDeclaredConstructors()));
        constructors.sort(new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        // 1) try all declared constructors
        for (Constructor<?> constructor : constructors) {
            Object[] arguments = resolveArguments(constructor.getParameterTypes(), elementDefinition);
            try {
                constructor.setAccessible(true);
                return (ElementDefinitionAccessorR4B) constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }

        // 2) try static factory methods
        for (Method method : ElementDefinitionAccessorR4B.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (!ElementDefinitionAccessorR4B.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            Object[] arguments = resolveArguments(method.getParameterTypes(), elementDefinition);
            try {
                method.setAccessible(true);
                return (ElementDefinitionAccessorR4B) method.invoke(null, arguments);
            } catch (Throwable ignored) {
                // try the next candidate factory method
            }
        }

        // 3) last resort: allocate without a constructor and inject the model object
        Object instance = allocateWithoutConstructor(ElementDefinitionAccessorR4B.class);
        injectModel(instance, elementDefinition);
        return (ElementDefinitionAccessorR4B) instance;
    }

    private static Object[] resolveArguments(Class<?>[] parameterTypes, ElementDefinition elementDefinition) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = resolveArgument(parameterTypes[i], elementDefinition);
        }
        return arguments;
    }

    private static Object resolveArgument(Class<?> type, ElementDefinition elementDefinition) {
        try {
            if (type.isAssignableFrom(ElementDefinition.class)) {
                return elementDefinition;
            }
            if (IAccessorCache.class.isAssignableFrom(type)) {
                return Mockito.mock(type);
            }
            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }
            if (type.isPrimitive()) {
                if (type == boolean.class) {
                    return Boolean.FALSE;
                }
                if (type == int.class) {
                    return Integer.valueOf(0);
                }
                if (type == long.class) {
                    return Long.valueOf(0L);
                }
                if (type == double.class) {
                    return Double.valueOf(0d);
                }
                if (type == float.class) {
                    return Float.valueOf(0f);
                }
                if (type == short.class) {
                    return Short.valueOf((short) 0);
                }
                if (type == byte.class) {
                    return Byte.valueOf((byte) 0);
                }
                if (type == char.class) {
                    return Character.valueOf('\0');
                }
                return null;
            }
            if (type == String.class) {
                return "";
            }
            if (type == Class.class) {
                return ElementDefinition.class;
            }
            if (type == Optional.class) {
                return Optional.empty();
            }
            if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                if (constants == null || constants.length == 0) {
                    return null;
                }
                for (Object constant : constants) {
                    String name = String.valueOf(constant);
                    if (name.contains("R4B") || name.contains("R4") || name.contains("4B")) {
                        return constant;
                    }
                }
                return constants[0];
            }
            if (type.isInterface()) {
                return Mockito.mock(type);
            }
            if (List.class.isAssignableFrom(type)) {
                return new ArrayList<Object>();
            }
            if (Set.class.isAssignableFrom(type)) {
                return new HashSet<Object>();
            }
            if (Map.class.isAssignableFrom(type)) {
                return new HashMap<String, Object>();
            }
            if (!Modifier.isAbstract(type.getModifiers()) && !Modifier.isFinal(type.getModifiers())) {
                try {
                    Constructor<?> defaultConstructor = type.getDeclaredConstructor();
                    defaultConstructor.setAccessible(true);
                    return defaultConstructor.newInstance();
                } catch (Throwable ignored) {
                    return Mockito.mock(type);
                }
            }
            return null;
        } catch (Throwable throwable) {
            return null;
        }
    }

    private static Object allocateWithoutConstructor(Class<?> type) throws Exception {
        // preferred: sun.misc.Unsafe (available through the jdk.unsupported module)
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            Object unsafe = theUnsafe.get(null);
            Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
            return allocateInstance.invoke(unsafe, type);
        } catch (Throwable ignored) {
            // fall through to the reflection factory based approach
        }

        // fallback: serialization constructor via sun.reflect.ReflectionFactory
        try {
            Class<?> reflectionFactoryClass = Class.forName("sun.reflect.ReflectionFactory");
            Constructor<?> reflectionFactoryConstructor = reflectionFactoryClass.getDeclaredConstructor();
            reflectionFactoryConstructor.setAccessible(true);
            Object reflectionFactory = reflectionFactoryConstructor.newInstance();
            Method newConstructorForSerialization = reflectionFactoryClass.getMethod(
                    "newConstructorForSerialization", Class.class, Constructor.class);
            Constructor<?> objectConstructor = Object.class.getDeclaredConstructor();
            Constructor<?> constructor = (Constructor<?>) newConstructorForSerialization.invoke(
                    reflectionFactory, type, objectConstructor);
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable throwable) {
            throw new IllegalStateException("Unable to create an ElementDefinitionAccessorR4B instance", throwable);
        }
    }

    private static void injectModel(Object instance, ElementDefinition elementDefinition) {
        for (Class<?> current = instance.getClass(); current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getType().isAssignableFrom(ElementDefinition.class)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(instance, elementDefinition);
                } catch (Throwable ignored) {
                    // ignore fields that cannot be written
                }
            }
        }
    }
}
