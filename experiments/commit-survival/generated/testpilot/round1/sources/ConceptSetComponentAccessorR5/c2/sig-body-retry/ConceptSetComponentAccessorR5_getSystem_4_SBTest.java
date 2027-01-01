package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

public class ConceptSetComponentAccessorR5_getSystem_4_SBTest {

    private static final String EXPECTED_SYSTEM =
            "http://terminology.hl7.org/CodeSystem/administrative-gender";

    @Test
    public void testGetSystem() throws Exception {
        Constructor<?> constructor = findComponentConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        int componentIndex = indexOfComponentParameter(parameterTypes);
        Class<?> componentType = parameterTypes[componentIndex];

        Object component;
        boolean mockedComponent;
        try {
            Constructor<?> defaultConstructor = componentType.getDeclaredConstructor();
            defaultConstructor.setAccessible(true);
            component = defaultConstructor.newInstance();
            mockedComponent = false;
        } catch (Exception e) {
            component = Mockito.mock(componentType);
            mockedComponent = true;
        }

        ConceptSetComponentAccessorR5 accessor = (ConceptSetComponentAccessorR5) constructor
                .newInstance(buildArguments(parameterTypes, componentIndex, component));

        Method hasSystem = componentType.getMethod("hasSystem");
        Method modelGetSystem = componentType.getMethod("getSystem");

        // Case 1: no system present on the wrapped component -> Optional.empty()
        assertFalse("wrapped component must not carry a system",
                asBoolean(hasSystem.invoke(component)));
        assertNull(modelGetSystem.invoke(component));

        Optional<String> emptyResult = accessor.getSystem();
        assertNotNull(emptyResult);
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse(emptyResult.isPresent());

        // Case 2: system present on the wrapped component -> Optional.of(system)
        provideSystem(component, componentType, mockedComponent, hasSystem, modelGetSystem);

        assertTrue("wrapped component must carry a system now",
                asBoolean(hasSystem.invoke(component)));
        Object rawSystem = modelGetSystem.invoke(component);
        assertNotNull(rawSystem);
        if (rawSystem instanceof String) {
            assertThat((String) rawSystem, Matchers.is(EXPECTED_SYSTEM));
        }

        Optional<String> result = accessor.getSystem();
        assertNotNull(result);
        assertTrue(result.isPresent());
        assertThat(result.get(), Matchers.is(EXPECTED_SYSTEM));
        assertThat(result, Matchers.equalTo(Optional.of(EXPECTED_SYSTEM)));
    }

    private static boolean asBoolean(Object value) {
        assertNotNull("expected a boolean value", value);
        return ((Boolean) value).booleanValue();
    }

    private static void provideSystem(Object component, Class<?> componentType,
                                      boolean mockedComponent, Method hasSystem,
                                      Method modelGetSystem) throws Exception {
        if (mockedComponent) {
            Mockito.when(asBoolean(hasSystem.invoke(component))).thenReturn(Boolean.TRUE);
            Object current = modelGetSystem.invoke(component);
            if (current instanceof String) {
                Mockito.when((String) current).thenReturn(EXPECTED_SYSTEM);
            }
            return;
        }
        Method setter = findSingleParameterMethod(componentType, "setSystem");
        setter.invoke(component, buildArgument(setter.getParameterTypes()[0]));
    }

    private static Method findSingleParameterMethod(Class<?> type, String name) {
        Method fallback = null;
        for (Method method : type.getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != 1) {
                continue;
            }
            if (String.class.equals(method.getParameterTypes()[0])) {
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException("No '" + name + "' method found on "
                    + type.getName());
        }
        return fallback;
    }

    private static Object buildArgument(Class<?> parameterType) throws Exception {
        if (parameterType.isInstance(EXPECTED_SYSTEM)) {
            return EXPECTED_SYSTEM;
        }
        if (parameterType.isEnum()) {
            for (Object constant : parameterType.getEnumConstants()) {
                if (EXPECTED_SYSTEM.equals(String.valueOf(constant))) {
                    return constant;
                }
            }
        }
        try {
            Constructor<?> stringConstructor = parameterType.getConstructor(String.class);
            return stringConstructor.newInstance((Object) EXPECTED_SYSTEM);
        } catch (NoSuchMethodException ignored) {
            // fall through to static factories
        }
        for (Method factory : parameterType.getMethods()) {
            if (!Modifier.isStatic(factory.getModifiers())
                    || factory.getParameterCount() != 1
                    || !String.class.equals(factory.getParameterTypes()[0])
                    || !parameterType.isAssignableFrom(factory.getReturnType())) {
                continue;
            }
            return factory.invoke(null, EXPECTED_SYSTEM);
        }
        throw new IllegalStateException("Unable to create a value of type "
                + parameterType.getName() + " for the wrapped component.");
    }

    private static Object[] buildArguments(Class<?>[] parameterTypes, int componentIndex,
                                           Object component) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = (i == componentIndex) ? component : defaultValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0f);
        }
        if (type == double.class) {
            return Double.valueOf(0d);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        return null;
    }

    private static int indexOfComponentParameter(Class<?>[] parameterTypes) {
        for (int i = 0; i < parameterTypes.length; i++) {
            if (isWrappedComponentType(parameterTypes[i])) {
                return i;
            }
        }
        throw new IllegalStateException("No wrapped component parameter found on "
                + ConceptSetComponentAccessorR5.class.getName());
    }

    private static Constructor<?> findComponentConstructor() {
        Constructor<?> chosen = null;
        int chosenScore = Integer.MAX_VALUE;
        Class<?> current = ConceptSetComponentAccessorR5.class;
        while (current != null && current != Object.class) {
            for (Constructor<?> candidate : current.getDeclaredConstructors()) {
                candidate.setAccessible(true);
                Class<?>[] parameterTypes = candidate.getParameterTypes();
                int index = -1;
                for (int i = 0; i < parameterTypes.length; i++) {
                    if (isWrappedComponentType(parameterTypes[i])) {
                        index = i;
                        break;
                    }
                }
                if (index < 0) {
                    continue;
                }
                int score = parameterTypes.length * 2
                        + (Modifier.isAbstract(parameterTypes[index].getModifiers())
                           || parameterTypes[index].isInterface() ? 1 : 0);
                if (score < chosenScore) {
                    chosenScore = score;
                    chosen = candidate;
                }
            }
            current = current.getSuperclass();
        }
        assertNotNull("ConceptSetComponentAccessorR5 must accept the wrapped component", chosen);
        return chosen;
    }

    private static boolean isWrappedComponentType(Class<?> type) {
        if (type.isPrimitive() || type.isArray() || Class.class.equals(type)) {
            return false;
        }
        if (CharSequence.class.isAssignableFrom(type)
                || Number.class.isAssignableFrom(type)
                || Boolean.class.equals(type)
                || Character.class.equals(type)
                || Collection.class.isAssignableFrom(type)
                || Map.class.isAssignableFrom(type)
                || Optional.class.isAssignableFrom(type)
                || IAccessorCache.class.isAssignableFrom(type)) {
            return false;
        }
        return true;
    }
}
