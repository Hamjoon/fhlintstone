// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@code ConceptSetComponentAccessorR4.getSystem()}.
 *
 * <p>The wrapped component type is resolved reflectively from the accessor's own
 * constructor signature, therefore this test does not depend on a compile time
 * reference to the (possibly unavailable) model class.</p>
 */
public class ConceptSetComponentAccessorR4_getSystem_4_SBTest {

    private static final String TEST_SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    @Test
    public void testGetSystem() throws Exception {
        Class<?> componentClass = resolveComponentClass();

        // --- case 1: the wrapped component carries a system -------------------
        Object componentWithSystem = newInstance(componentClass);
        setProperty(componentWithSystem, "setSystem", TEST_SYSTEM);

        ConceptSetComponentAccessorR4 accessorWithSystem = newAccessor(componentWithSystem);

        Optional<String> resultWithSystem = accessorWithSystem.getSystem();

        assertNotNull("getSystem() must never return null", resultWithSystem);
        assertTrue("a component with a system must yield a present Optional",
                resultWithSystem.isPresent());
        assertEquals(TEST_SYSTEM, resultWithSystem.get());
        assertThat(resultWithSystem, Matchers_optionalOf(TEST_SYSTEM));

        // --- case 2: the wrapped component has no system ----------------------
        Object componentWithoutSystem = newInstance(componentClass);

        ConceptSetComponentAccessorR4 accessorWithoutSystem = newAccessor(componentWithoutSystem);

        Optional<String> resultWithoutSystem = accessorWithoutSystem.getSystem();

        assertNotNull("getSystem() must never return null", resultWithoutSystem);
        assertFalse("a component without a system must yield an empty Optional",
                resultWithoutSystem.isPresent());
        assertEquals(Optional.<String>empty(), resultWithoutSystem);
        assertThat(resultWithoutSystem, Matchers_empty());
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static org.hamcrest.Matcher<Optional<String>> Matchers_optionalOf(String value) {
        return equalTo(Optional.of(value));
    }

    private static org.hamcrest.Matcher<Optional<String>> Matchers_empty() {
        return equalTo(Optional.<String>empty());
    }

    /** Determines the type of the component that is wrapped by the accessor. */
    private static Class<?> resolveComponentClass() {
        List<Class<?>> candidates = new ArrayList<Class<?>>();
        for (Class<?> cls = ConceptSetComponentAccessorR4.class;
             cls != null && cls != Object.class;
             cls = cls.getSuperclass()) {
            for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
                for (Class<?> param : ctor.getParameterTypes()) {
                    if (isIgnorable(param) || candidates.contains(param)) {
                        continue;
                    }
                    candidates.add(param);
                }
            }
        }
        for (Class<?> candidate : candidates) {
            if (candidate.getSimpleName().contains("Component")) {
                return candidate;
            }
        }
        if (!candidates.isEmpty()) {
            return candidates.get(0);
        }
        fail("Could not determine the wrapped component type of ConceptSetComponentAccessorR4");
        return null;
    }

    private static boolean isIgnorable(Class<?> type) {
        return type.isPrimitive()
                || type.isArray()
                || type == String.class
                || type == Boolean.class
                || type == Character.class
                || Number.class.isAssignableFrom(type)
                || Collection.class.isAssignableFrom(type)
                || Map.class.isAssignableFrom(type)
                || IAccessorCache.class.isAssignableFrom(type);
    }

    private static Object newInstance(Class<?> componentClass) throws Exception {
        Constructor<?> ctor = componentClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    /** Calls the first single parameter setter {@code name} found on the object. */
    private static void setProperty(Object target, String name, String value) throws Exception {
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != 1) {
                continue;
            }
            Class<?> paramType = method.getParameterTypes()[0];
            Object argument;
            if (paramType.isInstance(value)) {
                argument = value;
            } else {
                try {
                    argument = paramType.getConstructor(String.class).newInstance(value);
                } catch (NoSuchMethodException ex) {
                    try {
                        argument = paramType.getConstructor(Object.class).newInstance(value);
                    } catch (NoSuchMethodException ex2) {
                        continue;
                    }
                }
            }
            method.invoke(target, argument);
            return;
        }
        fail("No usable '" + name + "(...)' method found on " + target.getClass().getName());
    }

    /** Creates the accessor for the given component, filling optional parameters with null. */
    private static ConceptSetComponentAccessorR4 newAccessor(Object component) throws Exception {
        for (Class<?> cls = ConceptSetComponentAccessorR4.class;
             cls != null && cls != Object.class;
             cls = cls.getSuperclass()) {

            for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
                Class<?>[] params = ctor.getParameterTypes();
                Object[] args = new Object[params.length];
                boolean componentFound = false;
                boolean usable = true;

                for (int i = 0; i < params.length; i++) {
                    if (params[i].isInstance(component)) {
                        args[i] = component;
                        componentFound = true;
                    } else if (isIgnorable(params[i])) {
                        args[i] = null;
                    } else {
                        usable = false;
                        break;
                    }
                }

                if (!usable || !componentFound) {
                    continue;
                }

                ctor.setAccessible(true);
                try {
                    return (ConceptSetComponentAccessorR4) ctor.newInstance(args);
                } catch (ReflectiveOperationException ignored) {
                    // try the next constructor
                }
            }
        }
        fail("Could not create a ConceptSetComponentAccessorR4 wrapping "
                + component.getClass().getName());
        return null;
    }
}
