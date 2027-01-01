// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5
// public Optional<String> getSystem()
// @Override
//     public Optional<String> getSystem() {
//         if (this.component.hasSystem()) {
//             return Optional.of(this.component.getSystem());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetComponentAccessorR5_getSystem_4_SBTest {

    private static final String SYSTEM_VALUE =
            "http://terminology.hl7.org/CodeSystem/v3-ObservationInterpretation";

    @Test
    public void testGetSystem() throws Exception {
        Fixture fixture = Fixture.create();

        // A component without a system -> Optional.empty()
        fixture.componentWithoutSystem();

        Optional<String> resultWithoutSystem = fixture.accessor().getSystem();
        assertThat(resultWithoutSystem, Matchers.notNullValue());
        assertFalse(resultWithoutSystem.isPresent());
        assertThat(resultWithoutSystem, Matchers.is(Optional.<String>empty()));
        assertThat(resultWithoutSystem, Matchers.equalTo(Optional.<String>empty()));

        // After setting the system on the wrapped component the value must be returned
        fixture.componentWithSystem(SYSTEM_VALUE);

        Optional<String> resultWithSystem = fixture.accessor().getSystem();
        assertThat(resultWithSystem, Matchers.notNullValue());
        assertTrue(resultWithSystem.isPresent());
        assertThat(resultWithSystem.get(), Matchers.is(SYSTEM_VALUE));
        assertThat(resultWithSystem, Matchers.equalTo(Optional.of(SYSTEM_VALUE)));

        // Resetting the system makes the accessor fall back to Optional.empty() again
        fixture.componentWithoutSystem();
        assertThat(fixture.accessor().getSystem(), Matchers.is(Optional.<String>empty()));
    }

    /**
     * Creates the accessor under test together with a mocked wrapped component.
     * The concrete model class is resolved through the constructor of the accessor,
     * therefore no compile time dependency on a (version specific) model class is needed.
     */
    private static final class Fixture {

        private final ConceptSetComponentAccessorR5 accessor;
        private final Object component;
        private final Method hasSystem;
        private final Method getSystem;

        private Fixture(ConceptSetComponentAccessorR5 accessor, Object component,
                        Method hasSystem, Method getSystem) {
            this.accessor = accessor;
            this.component = component;
            this.hasSystem = hasSystem;
            this.getSystem = getSystem;
        }

        static Fixture create() throws Exception {
            Constructor<?> constructor = pickConstructor();
            constructor.setAccessible(true);

            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            int componentIndex = -1;

            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = simpleValue(parameterTypes[i]);
                if (componentIndex < 0 && isComponent(parameterTypes[i])) {
                    componentIndex = i;
                }
            }

            if (componentIndex < 0) {
                throw new IllegalStateException(
                        "Could not determine the wrapped component of ConceptSetComponentAccessorR5");
            }

            arguments[componentIndex] = Mockito.mock(parameterTypes[componentIndex]);

            ConceptSetComponentAccessorR5 accessor =
                    (ConceptSetComponentAccessorR5) constructor.newInstance(arguments);

            Class<?> componentType = parameterTypes[componentIndex];
            return new Fixture(accessor, arguments[componentIndex],
                    findMethod(componentType, "hasSystem"),
                    findMethod(componentType, "getSystem"));
        }

        ConceptSetComponentAccessorR5 accessor() {
            return accessor;
        }

        void componentWithoutSystem() throws Exception {
            Mockito.when(((Boolean) hasSystem.invoke(component))).thenReturn(false);
            Mockito.when(((String) getSystem.invoke(component))).thenReturn(null);
        }

        void componentWithSystem(String system) throws Exception {
            Mockito.when(((Boolean) hasSystem.invoke(component))).thenReturn(true);
            Mockito.when(((String) getSystem.invoke(component))).thenReturn(system);
        }
    }

    private static Constructor<?> pickConstructor() {
        Constructor<?>[] constructors = ConceptSetComponentAccessorR5.class.getDeclaredConstructors();
        Constructor<?> best = null;
        int bestScore = Integer.MIN_VALUE;

        for (Constructor<?> candidate : constructors) {
            Class<?>[] types = candidate.getParameterTypes();
            int score = -types.length;
            for (Class<?> type : types) {
                if (isComponent(type)) {
                    score += 10;
                }
            }
            if (Modifier.isPublic(candidate.getModifiers())) {
                score += 1;
            }
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }

        if (best == null) {
            throw new IllegalStateException("ConceptSetComponentAccessorR5 has no constructor");
        }
        return best;
    }

    private static boolean isComponent(Class<?> type) {
        if (type == null || type.isPrimitive() || type.isArray()
                || type == String.class || type.isEnum()) {
            return false;
        }
        return hasNoArgMethod(type, "hasSystem") && hasNoArgMethod(type, "getSystem");
    }

    private static boolean hasNoArgMethod(Class<?> type, String name) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return true;
            }
        }
        return false;
    }

    private static Object simpleValue(Class<?> type) {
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
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        if (type == char.class) {
            return (char) 0;
        }
        if (type == String.class) {
            return "";
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name) throws NoSuchMethodException {
        try {
            Method method = type.getMethod(name);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException ignored) {
            // look through the super types below
        }

        for (Class<?> current = type.getSuperclass();
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            Method method = findDeclaredMethod(current, name);
            if (method != null) {
                return method;
            }
        }

        for (Class<?> iface : type.getInterfaces()) {
            Method method = findMethod(iface, name);
            if (method != null) {
                return method;
            }
        }

        throw new NoSuchMethodException(name + "() is not declared on " + type.getName());
    }

    private static Method findDeclaredMethod(Class<?> type, String name) {
        try {
            Method method = type.getDeclaredMethod(name);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}
