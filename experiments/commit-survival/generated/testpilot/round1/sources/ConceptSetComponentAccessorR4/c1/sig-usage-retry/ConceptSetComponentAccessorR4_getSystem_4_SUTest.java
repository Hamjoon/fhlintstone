package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptSetComponentAccessorR4_getSystem_4_SUTest {

    private static final String EXPECTED_SYSTEM =
            "http://terminology.hl7.org/CodeSystem/concept-reference-status";

    private enum AssignmentStrategy {
        STRING_SETTER,
        SYSTEM_SETTER,
        WRAPPER_SETTER,
        DIRECT_FIELD
    }

    @Test
    public void testGetSystem() {
        // arrange: a component carrying a system (created in a way that matches the accessor's expectation)
        Object component = createComponentCarryingSystem(EXPECTED_SYSTEM);

        // act
        ConceptSetComponentAccessorR4 accessor = createAccessor(component);
        Optional<String> actualSystem = accessor.getSystem();

        // assert
        assertNotNull("The accessor must be created", accessor);
        assertNotNull("getSystem() must never return null", actualSystem);
        assertTrue("getSystem() must report a value when the component has a system", actualSystem.isPresent());
        assertThat(actualSystem, Matchers.equalTo(Optional.of(EXPECTED_SYSTEM)));
        assertThat(actualSystem.get(), Matchers.is(EXPECTED_SYSTEM));
    }

    /**
     * Creates the wrapped component the accessor under test expects and fills its system with {@code system}.
     */
    private static Object createComponentCarryingSystem(final String system) {
        final Class<?> componentType = findComponentType();
        final Object realComponent = instantiateQuietly(componentType);

        if (realComponent != null) {
            for (AssignmentStrategy strategy : AssignmentStrategy.values()) {
                apply(realComponent, strategy, system);
                if (system.equals(readSystem(realComponent))) {
                    return realComponent;
                }
            }
            return realComponent;
        }

        final Object mock = Mockito.mock(componentType);
        stubSystem(mock, system);
        return mock;
    }

    /**
     * Determines the type of the wrapped FHIR component from the declared constructors of the accessor.
     */
    private static Class<?> findComponentType() {
        final Set<Class<?>> parameterTypes = new LinkedHashSet<>();
        for (Constructor<?> constructor : ConceptSetComponentAccessorR4.class.getDeclaredConstructors()) {
            parameterTypes.addAll(Arrays.asList(constructor.getParameterTypes()));
        }

        Class<?> fallback = null;
        for (Class<?> candidate : parameterTypes) {
            if (candidate.isPrimitive() || candidate.isInterface() || candidate.isArray()) {
                continue;
            }
            if (isInfrastructureType(candidate)) {
                continue;
            }
            if (fallback == null) {
                fallback = candidate;
            }
            if (looksLikeSystemCarrier(candidate)) {
                return candidate;
            }
        }

        if (fallback != null) {
            return fallback;
        }

        throw new AssertionError("Unable to determine the wrapped component type of "
                + ConceptSetComponentAccessorR4.class.getName());
    }

    private static boolean isInfrastructureType(final Class<?> type) {
        final String name = type.getName();
        if (name.startsWith("java.") || name.startsWith("javax.") || name.startsWith("kotlin.")) {
            return true;
        }
        final String simpleName = type.getSimpleName();
        return simpleName.contains("Cache")
                || simpleName.contains("Context")
                || simpleName.contains("Registry")
                || simpleName.contains("Store")
                || simpleName.contains("Provider")
                || simpleName.contains("Factory");
    }

    private static boolean looksLikeSystemCarrier(final Class<?> type) {
        for (Method method : type.getMethods()) {
            if (method.getName().toLowerCase().contains("system")) {
                return true;
            }
        }
        for (Field field : type.getFields()) {
            if (field.getName().toLowerCase().contains("system")) {
                return true;
            }
        }
        return false;
    }

    private static void apply(final Object component, final AssignmentStrategy strategy, final String system) {
        final Class<?> type = component.getClass();

        switch (strategy) {
            case STRING_SETTER:
                for (Method method : type.getMethods()) {
                    if ("setSystem".equals(method.getName()) && hasSingleStringParameter(method)) {
                        invoke(method, component, system);
                    }
                }
                break;
            case SYSTEM_SETTER:
                for (Method method : type.getMethods()) {
                    if (hasSingleStringParameter(method) && method.getName().toLowerCase().contains("system")) {
                        invoke(method, component, system);
                    }
                }
                break;
            case WRAPPER_SETTER:
                if (!hasStringSetter(type, "setSystem")) {
                    for (Method method : type.getMethods()) {
                        final Class<?>[] parameters = method.getParameterTypes();
                        if ("setSystem".equals(method.getName()) && parameters.length == 1
                                && !parameters[0].isPrimitive() && parameters[0] != String.class) {
                            final Object wrapper = createWrapper(parameters[0], system);
                            if (wrapper != null) {
                                invoke(method, component, wrapper);
                            }
                        }
                    }
                }
                break;
            case DIRECT_FIELD:
                if (!hasStringSetter(type, "setSystem")) {
                    assignField(component, system);
                }
                break;
            default:
                break;
        }
    }

    private static boolean hasStringSetter(final Class<?> type, final String methodName) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(methodName) && hasSingleStringParameter(method)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasSingleStringParameter(final Method method) {
        return method.getParameterCount() == 1 && method.getParameterTypes()[0] == String.class;
    }

    private static void assignField(final Object component, final String system) {
        for (Class<?> current = component.getClass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (!field.getName().toLowerCase().contains("system")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (field.getType() == String.class) {
                        field.set(component, system);
                    } else {
                        final Object wrapper = createWrapper(field.getType(), system);
                        if (wrapper != null) {
                            field.set(component, wrapper);
                        }
                    }
                } catch (RuntimeException | IllegalAccessException e) {
                    // ignore this field and continue with the next one
                }
            }
        }
    }

    private static Object createWrapper(final Class<?> wrapperType, final String value) {
        final Object wrapper = instantiateQuietly(wrapperType);
        if (wrapper == null) {
            return null;
        }

        for (Method method : wrapperType.getMethods()) {
            if (hasSingleStringParameter(method) && method.getName().toLowerCase().startsWith("set")) {
                invoke(method, wrapper, value);
                return wrapper;
            }
        }

        for (Class<?> current = wrapperType; current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.getType() == String.class && !Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        field.set(wrapper, value);
                        return wrapper;
                    } catch (RuntimeException | IllegalAccessException e) {
                        // ignore and continue
                    }
                }
            }
        }

        return wrapper;
    }

    private static String readSystem(final Object component) {
        try {
            final Method getter = component.getClass().getMethod("getSystem");
            final Object value = getter.invoke(component);
            if (value == null) {
                return null;
            }
            if (value instanceof String) {
                return (String) value;
            }
            final Method valueGetter = value.getClass().getMethod("getValue");
            final Object inner = valueGetter.invoke(value);
            return inner == null ? null : String.valueOf(inner);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static void stubSystem(final Object mock, final String system) {
        for (String name : new String[]{"getSystem", "getValue"}) {
            try {
                final Method method = mock.getClass().getMethod(name);
                if (!String.class.equals(method.getReturnType())) {
                    continue;
                }
                Mockito.doReturn(system).when(mock);
                method.invoke(mock);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // ignore and continue with the next candidate
            }
        }
    }

    private static void invoke(final Method method, final Object target, final Object argument) {
        try {
            method.setAccessible(true);
            method.invoke(target, argument);
        } catch (ReflectiveOperationException | RuntimeException e) {
            // ignore and continue with the next candidate
        }
    }

    private static Object instantiateQuietly(final Class<?> type) {
        if (type == null || type.isInterface() || type.isArray() || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static Object mockQuietly(final Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Creates the accessor under test for the given component, independent of the
     * exact constructor signature (the wrapped element alone or together with an accessor cache).
     */
    private static ConceptSetComponentAccessorR4 createAccessor(final Object component) {
        List<Constructor<?>> constructors =
                new ArrayList<>(Arrays.asList(ConceptSetComponentAccessorR4.class.getDeclaredConstructors()));
        constructors.sort((first, second) -> Integer.compare(first.getParameterCount(), second.getParameterCount()));

        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];

                if (parameterType.isPrimitive()) {
                    usable = false;
                    break;
                } else if (parameterType.isInstance(component)) {
                    arguments[i] = component;
                } else if (parameterType.isInterface()) {
                    arguments[i] = mockQuietly(parameterType);
                } else {
                    Object instance = instantiateQuietly(parameterType);
                    arguments[i] = instance != null ? instance : mockQuietly(parameterType);
                }
            }

            if (!usable) {
                continue;
            }

            try {
                constructor.setAccessible(true);
                return (ConceptSetComponentAccessorR4) constructor.newInstance(arguments);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // try the next candidate constructor
            }
        }

        throw new AssertionError("Unable to instantiate " + ConceptSetComponentAccessorR4.class.getName());
    }
}
