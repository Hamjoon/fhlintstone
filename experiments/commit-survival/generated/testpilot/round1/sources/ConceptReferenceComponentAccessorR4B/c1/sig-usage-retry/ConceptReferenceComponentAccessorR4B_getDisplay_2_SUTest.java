package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SUTest {

    @Test
    public void testGetDisplay() throws Exception {
        // The accessor only needs the cache as a collaborator, which is mocked here.
        IAccessorCache cache = Mockito.mock(IAccessorCache.class);

        // The component type handled by the accessor is taken from the accessor's own
        // constructor signature, so this test does not depend on the package the
        // underlying model class currently lives in.
        Constructor<?> constructor = accessorConstructor();
        Class<?> componentClass = componentType(constructor);

        // --- case 1: the component carries a display value -------------------
        Object component = newComponent(componentClass);
        setDisplay(componentClass, component, "Test display");

        ConceptReferenceComponentAccessorR4B accessor = newAccessor(constructor, cache, component);

        Optional<String> display = getDisplay(accessor);

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("getDisplay() must be present for a component with a display value",
                display.isPresent());
        assertThat(display, Matchers.equalTo(Optional.of("Test display")));

        // --- case 2: the component has no display value ----------------------
        ConceptReferenceComponentAccessorR4B emptyAccessor =
                newAccessor(constructor, cache, newComponent(componentClass));

        Optional<String> emptyDisplay = getDisplay(emptyAccessor);

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }

    /** The accessor is built from a cache and the component it decorates. */
    private static Constructor<?> accessorConstructor() {
        for (Constructor<?> candidate : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length != 2) {
                continue;
            }
            boolean firstIsCache = IAccessorCache.class.isAssignableFrom(parameters[0]);
            boolean secondIsCache = IAccessorCache.class.isAssignableFrom(parameters[1]);
            if (firstIsCache != secondIsCache) {
                return candidate;
            }
        }
        throw new AssertionError("No (cache, component) constructor found on "
                + ConceptReferenceComponentAccessorR4B.class.getName());
    }

    private static Class<?> componentType(Constructor<?> constructor) {
        Class<?>[] parameters = constructor.getParameterTypes();
        return IAccessorCache.class.isAssignableFrom(parameters[0]) ? parameters[1] : parameters[0];
    }

    private static Object newComponent(Class<?> componentClass) throws Exception {
        Constructor<?> constructor = componentClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static void setDisplay(Class<?> componentClass, Object component, String value) throws Exception {
        Method setter = displaySetter(componentClass);
        setter.setAccessible(true);
        setter.invoke(component, value);
    }

    private static Method displaySetter(Class<?> componentClass) {
        try {
            return componentClass.getMethod("setDisplay", String.class);
        } catch (NoSuchMethodException e) {
            for (Method candidate : componentClass.getMethods()) {
                if ("setDisplay".equals(candidate.getName()) && candidate.getParameterCount() == 1) {
                    return candidate;
                }
            }
            throw new AssertionError("No display setter found on " + componentClass.getName());
        }
    }

    private static ConceptReferenceComponentAccessorR4B newAccessor(Constructor<?> constructor,
                                                                   IAccessorCache cache,
                                                                   Object component) throws Exception {
        constructor.setAccessible(true);
        Object[] arguments = IAccessorCache.class.isAssignableFrom(constructor.getParameterTypes()[0])
                ? new Object[]{cache, component}
                : new Object[]{component, cache};
        return (ConceptReferenceComponentAccessorR4B) constructor.newInstance(arguments);
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> getDisplay(Object accessor) throws Exception {
        Method getter = accessor.getClass().getMethod("getDisplay");
        getter.setAccessible(true);
        return (Optional<String>) getter.invoke(accessor);
    }
}
