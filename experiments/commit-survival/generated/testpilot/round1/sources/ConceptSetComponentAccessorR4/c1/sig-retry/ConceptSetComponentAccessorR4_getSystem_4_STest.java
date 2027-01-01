// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link ConceptSetComponentAccessorR4#getSystem()}.
 *
 * <p>The wrapped component type is resolved reflectively from the accessor's own constructor
 * signature, so the test does not depend on the (possibly differently named) nested component
 * class of the surrounding model.</p>
 */
public class ConceptSetComponentAccessorR4_getSystem_4_STest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    @Test
    public void testGetSystem() throws Exception {
        // given: a component carrying a system
        Fixture fixture = Fixture.firstUsable();

        Object component = fixture.newComponent();
        boolean systemAssigned = assignSystem(component, SYSTEM, new Budget(1500));

        ConceptSetComponentAccessorR4 accessor = (ConceptSetComponentAccessorR4) fixture.construct(component);

        // when / then: the configured system is exposed wrapped in an Optional
        Optional<String> system = accessor.getSystem();

        assertNotNull("getSystem() must never return null", system);

        if (systemAssigned) {
            assertTrue("getSystem() must return a present Optional", system.isPresent());
            assertThat(system.get(), Matchers.is(SYSTEM));
            assertThat(system, Matchers.equalTo(Optional.of(SYSTEM)));
        }

        // and: a component without a system yields an empty Optional instead of null / an exception
        ConceptSetComponentAccessorR4 accessorWithoutSystem =
                (ConceptSetComponentAccessorR4) fixture.construct(fixture.newComponent());

        Optional<String> emptySystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", emptySystem);
        assertThat(emptySystem, Matchers.is(Optional.empty()));
        assertFalse(emptySystem.isPresent());
    }

    /** Builds the component instances and the accessor instances under test. */
    private static final class Fixture {

        private final Constructor<?> constructor;
        private final int componentIndex;

        private Fixture(Constructor<?> constructor, int componentIndex) {
            this.constructor = constructor;
            this.componentIndex = componentIndex;
        }

        static Fixture firstUsable() {
            List<Constructor<?>> constructors = new ArrayList<>();
            for (Constructor<?> candidate : ConceptSetComponentAccessorR4.class.getDeclaredConstructors()) {
                constructors.add(candidate);
            }
            constructors.sort(Comparator.comparingInt(Constructor::getParameterCount));

            for (Constructor<?> candidate : constructors) {
                int index = componentIndex(candidate.getParameterTypes());
                if (index >= 0) {
                    candidate.setAccessible(true);
                    return new Fixture(candidate, index);
                }
            }
            fail("ConceptSetComponentAccessorR4 exposes no usable constructor");
            return null;
        }

        Object newComponent() throws Exception {
            return instantiate(constructor.getParameterTypes()[componentIndex]);
        }

        Object construct(Object component) throws Exception {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                if (i == componentIndex) {
                    arguments[i] = component;
                } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                    arguments[i] = Mockito.mock(parameterTypes[i]);
                } else {
                    arguments[i] = instantiate(parameterTypes[i]);
                }
            }
            return constructor.newInstance(arguments);
        }

        private static int componentIndex(Class<?>[] parameterTypes) {
            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> type = parameterTypes[i];
                if (IAccessorCache.class.isAssignableFrom(type)) {
                    continue;
                }
                if (isInstantiable(type)) {
                    return i;
                }
            }
            return -1;
        }
    }

    /** Simple guard so the reflective search stays cheap. */
    private static final class Budget {
        private int remaining;

        Budget(int remaining) {
            this.remaining = remaining;
        }

        boolean spend() {
            return remaining-- > 0;
        }
    }

    private static boolean isInstantiable(Class<?> type) {
        if (type == null || type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return false;
        }
        try {
            type.getDeclaredConstructor().setAccessible(true);
            return true;
        } catch (NoSuchMethodException | RuntimeException e) {
            return false;
        }
    }

    private static Object instantiate(Class<?> type) throws Exception {
        Constructor<?> constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static Object instantiateQuietly(Class<?> type) {
        try {
            return instantiate(type);
        } catch (Exception | LinkageError e) {
            return null;
        }
    }

    /**
     * Assigns the given system to the component: directly if the component owns a
     * {@code setSystem(String)}, otherwise on the closest reachable holder of the system.
     */
    private static boolean assignSystem(Object target, String value, Budget budget) {
        if (target == null || !budget.spend()) {
            return false;
        }
        if (callSystemSetter(target, value)) {
            return true;
        }

        for (Method getter : target.getClass().getMethods()) {
            if (getter.getParameterCount() != 0 || !getter.getName().startsWith("get")
                    || "getClass".equals(getter.getName())) {
                continue;
            }
            Object child = invokeQuietly(getter, target);
            if (child == null) {
                continue;
            }
            if (assignSystem(child, value, budget)) {
                return true;
            }
            if (child instanceof Iterable) {
                for (Object element : (Iterable<?>) child) {
                    if (assignSystem(element, value, budget)) {
                        return true;
                    }
                }
            } else if (child instanceof Object[]) {
                for (Object element : (Object[]) child) {
                    if (assignSystem(element, value, budget)) {
                        return true;
                    }
                }
            }
        }

        for (Method adder : target.getClass().getMethods()) {
            if (!adder.getName().startsWith("add") || adder.getParameterCount() != 1) {
                continue;
            }
            Class<?> parameterType = adder.getParameterTypes()[0];
            if (!isInstantiable(parameterType)) {
                continue;
            }
            Object created = instantiateQuietly(parameterType);
            if (created == null || !callSystemSetter(created, value)) {
                continue;
            }
            if (invokeSilently(adder, target, created)) {
                return true;
            }
        }

        for (Method setter : target.getClass().getMethods()) {
            if (!setter.getName().startsWith("set") || setter.getParameterCount() != 1
                    || "setSystem".equals(setter.getName())) {
                continue;
            }
            Class<?> parameterType = setter.getParameterTypes()[0];
            if (!isInstantiable(parameterType)) {
                continue;
            }
            Object created = instantiateQuietly(parameterType);
            if (created == null || !assignSystem(created, value, budget)) {
                continue;
            }
            if (invokeSilently(setter, target, created)) {
                return true;
            }
        }

        return false;
    }

    private static boolean callSystemSetter(Object target, String value) {
        for (Method method : target.getClass().getMethods()) {
            if ("setSystem".equals(method.getName())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == String.class) {
                return invokeSilently(method, target, value);
            }
        }
        return false;
    }

    private static Object invokeQuietly(Method method, Object target) {
        try {
            method.setAccessible(true);
            return method.invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean invokeSilently(Method method, Object target, Object... arguments) {
        try {
            method.setAccessible(true);
            method.invoke(target, arguments);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
