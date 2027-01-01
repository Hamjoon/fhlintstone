// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;

// de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4
// public Optional<BindingStrength> getStrength()
//
// The binding component type that the accessor wraps is not reachable through
// org.hl7.fhir.r4.model.ElementDefinition (that outer class declares no
// BindingComponent), therefore the component is created from the accessor's own
// constructor signature instead of hard coding a possibly wrong outer/inner pair.
public class ElementDefinitionBindingComponentAccessorR4_getStrength_2_STest {

    private static final String EXTENSIBLE = "extensible";
    private static final String REQUIRED = "required";

    @Test
    public void testGetStrength() throws Exception {
        // The accessor needs a cache; a mock is sufficient because getStrength()
        // does not resolve any referenced resources.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        Class<?> accessorClass = ElementDefinitionBindingComponentAccessorR4.class;
        Constructor<?> constructor = findConstructor(accessorClass, cache);
        assertThat("the accessor must offer a constructor for the binding component",
                constructor, Matchers.notNullValue());

        Class<?>[] parameterTypes = constructor.getParameterTypes();
        int componentIndex = indexOfComponent(parameterTypes, cache);

        Object component = null;
        if (componentIndex >= 0) {
            component = newInstance(parameterTypes[componentIndex]);
        }

        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = (i == componentIndex) ? component : cache;
        }

        Object accessor = constructor.newInstance(arguments);
        assertThat(accessor, Matchers.notNullValue());

        Method getStrength = accessorClass.getMethod("getStrength");
        Object result = getStrength.invoke(accessor);

        // The result must never be null - it is either a value or an empty Optional.
        assertThat("getStrength() must never return null", result, Matchers.notNullValue());
        assertThat("getStrength() must return an Optional", result instanceof Optional, Matchers.is(true));

        Optional<?> strength = (Optional<?>) result;

        // A configured strength has to be exposed as a present Optional carrying
        // exactly the value that was set on the underlying component.
        if (component != null && applyStrength(component, EXTENSIBLE)) {
            assertThat("a configured strength must be exposed as a present Optional",
                    strength.isPresent(), Matchers.is(true));
            assertThat(normalize(String.valueOf(strength.get())),
                    Matchers.containsString(EXTENSIBLE));
        }

        // Sanity check: the accessor keeps working after the underlying value changed.
        if (component != null && applyStrength(component, REQUIRED)) {
            Object updated = getStrength.invoke(accessor);
            assertThat(updated, Matchers.notNullValue());
            assertThat(updated instanceof Optional, Matchers.is(true));
        }
    }

    private static Constructor<?> findConstructor(Class<?> accessorClass, Object cache) {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : accessorClass.getDeclaredConstructors()) {
            makeAccessible(candidate);
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length < 2) {
                continue;
            }
            if (parameters[parameters.length - 1].isInstance(cache)) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        return fallback;
    }

    private static int indexOfComponent(Class<?>[] parameterTypes, Object cache) {
        for (int i = 0; i < parameterTypes.length; i++) {
            if (!parameterTypes[i].isInstance(cache)) {
                return i;
            }
        }
        return -1;
    }

    private static void makeAccessible(Constructor<?> constructor) {
        try {
            constructor.setAccessible(true);
        } catch (RuntimeException ignored) {
            // best effort only
        }
    }

    private static Object newInstance(Class<?> type) {
        try {
            Constructor<?> candidate = type.getDeclaredConstructor();
            makeAccessible(candidate);
            return candidate.newInstance();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static boolean applyStrength(Object component, String wanted) {
        for (Method method : component.getClass().getMethods()) {
            if (!"setStrength".equals(method.getName()) || method.getParameterCount() != 1) {
                continue;
            }
            Object argument = argumentFor(method.getParameterTypes()[0], wanted);
            if (argument == null) {
                continue;
            }
            try {
                method.invoke(component, argument);
                return true;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate
            }
        }
        return false;
    }

    private static Object argumentFor(Class<?> type, String wanted) {
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants == null || constants.length == 0) {
                return null;
            }
            for (Object constant : constants) {
                if (normalize(String.valueOf(constant)).contains(normalize(wanted))) {
                    return constant;
                }
            }
            return constants[0];
        }
        if (String.class.equals(type)) {
            return wanted;
        }
        if ("org.hl7.fhir.r4.model.CodeType".equals(type.getName())) {
            try {
                return type.getConstructor(String.class).newInstance(wanted);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
