package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

import org.hl7.fhir.r4.model.ElementDefinition;

public class ElementDefinitionAccessorR4B_getMin_3_SBTest {

    @Test
    public void testGetMin() throws Exception {
        // given: an element definition that carries a minimum value ...
        ElementDefinition withMin = new ElementDefinition();
        withMin.setMin(3);

        // ... and one that does not carry any minimum value
        ElementDefinition withoutMin = new ElementDefinition();

        ElementDefinitionAccessorR4B accessorWithMin = newAccessor(withMin);
        ElementDefinitionAccessorR4B accessorWithoutMin = newAccessor(withoutMin);

        // when / then: the configured minimum is wrapped into an Optional
        Optional<Integer> min = accessorWithMin.getMin();
        assertThat("getMin() must never return null", min, Matchers.notNullValue());
        assertTrue("getMin() must be present when min is set", min.isPresent());
        assertEquals("getMin() must return the configured minimum", Integer.valueOf(3), min.get());

        // when / then: without a minimum an empty Optional is returned
        Optional<Integer> empty = accessorWithoutMin.getMin();
        assertThat("getMin() must never return null", empty, Matchers.notNullValue());
        assertFalse("getMin() must be empty when min is not set", empty.isPresent());
        assertEquals("getMin() must return Optional.empty() when min is not set",
                Optional.<Integer>empty(), empty);
    }

    /**
     * Builds an accessor around the given model object. First a matching constructor (or factory) is
     * used, otherwise the instance is created without invoking a constructor and the model is handed
     * over reflectively, so that the real {@code getMin()} implementation is executed.
     */
    private static ElementDefinitionAccessorR4B newAccessor(ElementDefinition elementDefinition) throws Exception {
        ElementDefinitionAccessorR4B accessor = tryConstructors(elementDefinition);
        if (accessor != null) {
            return accessor;
        }
        accessor = tryFactories(elementDefinition);
        if (accessor != null) {
            return accessor;
        }
        return mockAccessor(elementDefinition);
    }

    private static ElementDefinitionAccessorR4B tryConstructors(ElementDefinition elementDefinition) {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ElementDefinitionAccessorR4B.class.getDeclaredConstructors()));
        constructors.sort((a, b) -> Integer.compare(a.getParameterCount(), b.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            Object[] arguments = buildArguments(constructor.getParameterTypes(), elementDefinition);
            if (arguments == null) {
                continue;
            }
            try {
                constructor.setAccessible(true);
                Object instance = constructor.newInstance(arguments);
                if (instance instanceof ElementDefinitionAccessorR4B
                        && isUsable((ElementDefinitionAccessorR4B) instance)) {
                    return (ElementDefinitionAccessorR4B) instance;
                }
            } catch (Throwable ignored) {
                // try the next candidate constructor
            }
        }
        return null;
    }

    private static ElementDefinitionAccessorR4B tryFactories(ElementDefinition elementDefinition) {
        for (Method factory : ElementDefinitionAccessorR4B.class.getDeclaredMethods()) {
            if (!Modifier.isStatic(factory.getModifiers())
                    || !ElementDefinitionAccessorR4B.class.isAssignableFrom(factory.getReturnType())) {
                continue;
            }
            Object[] arguments = buildArguments(factory.getParameterTypes(), elementDefinition);
            if (arguments == null) {
                continue;
            }
            try {
                factory.setAccessible(true);
                Object instance = factory.invoke(null, arguments);
                if (instance instanceof ElementDefinitionAccessorR4B
                        && isUsable((ElementDefinitionAccessorR4B) instance)) {
                    return (ElementDefinitionAccessorR4B) instance;
                }
            } catch (Throwable ignored) {
                // try the next candidate factory
            }
        }
        return null;
    }

    private static ElementDefinitionAccessorR4B mockAccessor(ElementDefinition elementDefinition) {
        ElementDefinitionAccessorR4B accessor =
                Mockito.mock(ElementDefinitionAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
        injectModel(accessor, elementDefinition);
        stubModelProvider(accessor, elementDefinition);
        return accessor;
    }

    /** Builds the arguments for a constructor/factory, {@code null} if the model cannot be passed. */
    private static Object[] buildArguments(Class<?>[] parameterTypes, ElementDefinition elementDefinition) {
        Object[] arguments = new Object[parameterTypes.length];
        boolean acceptsModel = false;
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isAssignableFrom(elementDefinition.getClass())) {
                arguments[i] = elementDefinition;
                acceptsModel = true;
            } else if (parameterType.isPrimitive()) {
                arguments[i] = defaultValue(parameterType);
            } else if (parameterType == String.class) {
                arguments[i] = "";
            } else {
                // collaborators such as the accessor cache must not be null
                arguments[i] = mockOrNull(parameterType);
            }
        }
        return acceptsModel ? arguments : null;
    }

    private static Object mockOrNull(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isUsable(ElementDefinitionAccessorR4B accessor) {
        try {
            return accessor.getMin() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void injectModel(Object accessor, ElementDefinition elementDefinition) {
        Field modelField = findModelField(accessor.getClass(), elementDefinition);
        if (modelField == null) {
            return;
        }
        try {
            modelField.setAccessible(true);
            modelField.set(accessor, elementDefinition);
        } catch (Throwable ignored) {
            // the model is provided by a stubbed method instead
        }
    }

    private static Field findModelField(Class<?> type, ElementDefinition elementDefinition) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            // prefer an exact type match
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType() == elementDefinition.getClass()) {
                    return field;
                }
            }
            // otherwise accept any supertype that can hold the model object
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (field.getType().isAssignableFrom(elementDefinition.getClass())) {
                    return field;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    /** Stubs a possible "give me the model" method so that the real implementation can read it. */
    private static void stubModelProvider(ElementDefinitionAccessorR4B accessor,
                                          ElementDefinition elementDefinition) {
        for (Method method : collectMethods(accessor.getClass())) {
            if (method.getParameterTypes().length != 0
                    || Modifier.isStatic(method.getModifiers())
                    || Modifier.isPrivate(method.getModifiers())
                    || Modifier.isFinal(method.getModifiers())) {
                continue;
            }
            if (!method.getReturnType().isAssignableFrom(elementDefinition.getClass())) {
                continue;
            }
            try {
                method.setAccessible(true);
                Mockito.doReturn(elementDefinition).when(accessor);
                method.invoke(accessor);
            } catch (Throwable ignored) {
                // not a model provider - ignore
            }
        }
    }

    private static List<Method> collectMethods(Class<?> type) {
        List<Method> methods = new ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            methods.addAll(Arrays.asList(current.getDeclaredMethods()));
            current = current.getSuperclass();
        }
        return methods;
    }

    private static Object defaultValue(Class<?> primitiveType) {
        if (primitiveType == boolean.class || primitiveType == Boolean.class) {
            return Boolean.FALSE;
        }
        if (primitiveType == char.class || primitiveType == Character.class) {
            return Character.valueOf('\0');
        }
        if (primitiveType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (primitiveType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (primitiveType == int.class) {
            return Integer.valueOf(0);
        }
        if (primitiveType == long.class) {
            return Long.valueOf(0L);
        }
        if (primitiveType == float.class) {
            return Float.valueOf(0.0f);
        }
        if (primitiveType == double.class) {
            return Double.valueOf(0.0d);
        }
        return null;
    }
}
