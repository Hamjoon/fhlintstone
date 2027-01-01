package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import org.hl7.fhir.r5.model.ValueSet;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR5_getDisplay_2_SBUTest {

    private static final String DISPLAY = "Red (#FF0000FF)";

    @Test
    public void testGetDisplay() throws Exception {
        // --- case 1: the wrapped component carries a display -> Optional.of(display) ---
        Object componentWithDisplay = newWrappedComponent();
        setDisplayOn(componentWithDisplay, DISPLAY);

        ConceptReferenceComponentAccessorR5 accessor = newAccessorFor(componentWithDisplay);

        Optional<String> display = readDisplay(accessor);

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("display must be present when the component has a display", display.isPresent());
        assertThat(display.get(), Matchers.equalTo(DISPLAY));
        assertThat(display, Matchers.equalTo(Optional.of(DISPLAY)));

        // --- case 2: the wrapped component has no display -> Optional.empty() ---
        Object componentWithoutDisplay = newWrappedComponent();

        ConceptReferenceComponentAccessorR5 emptyAccessor = newAccessorFor(componentWithoutDisplay);

        Optional<String> emptyDisplay = readDisplay(emptyAccessor);

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("display must be absent when the component has no display", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------
    // helpers: the concrete component type is taken from the accessor's
    // own constructor, so the fixture always matches the SUT's contract
    // ------------------------------------------------------------------

    private static Object newWrappedComponent() throws Exception {
        Class<?> componentType = wrappedComponentType();
        if (!hasDisplaySupport(componentType)) {
            // the accessor works on a generic FHIR element -> use a concrete
            // component that is able to carry a display
            componentType = ValueSet.ConceptReferenceComponent.class;
        }
        Constructor<?> ctor = componentType.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    private static Class<?> wrappedComponentType() {
        for (Constructor<?> ctor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && isHapiModelType(params[0])) {
                return params[0];
            }
        }
        throw new IllegalStateException(
                "ConceptReferenceComponentAccessorR5 does not wrap a single FHIR component");
    }

    private static boolean isHapiModelType(Class<?> type) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            if (current.getName().startsWith("org.hl7.fhir.")) {
                return true;
            }
        }
        return false;
    }

    private static ConceptReferenceComponentAccessorR5 newAccessorFor(Object component) throws Exception {
        for (Constructor<?> ctor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0].isInstance(component)) {
                ctor.setAccessible(true);
                return (ConceptReferenceComponentAccessorR5) ctor.newInstance(component);
            }
        }
        for (Constructor<?> ctor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0].isInstance(component)) {
                ctor.setAccessible(true);
                Object[] args = new Object[params.length];
                args[0] = component;
                for (int i = 1; i < params.length; i++) {
                    args[i] = Mockito.mock(params[i]);
                }
                return (ConceptReferenceComponentAccessorR5) ctor.newInstance(args);
            }
        }
        throw new IllegalStateException("no usable constructor for ConceptReferenceComponentAccessorR5");
    }

    private static void setDisplayOn(Object component, String value) throws Exception {
        Method setter = findMethod(component.getClass(), "setDisplay", String.class);
        setter.setAccessible(true);
        setter.invoke(component, value);
    }

    private static boolean hasDisplaySupport(Class<?> type) {
        try {
            findMethod(type, "setDisplay", String.class);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> readDisplay(ConceptReferenceComponentAccessorR5 accessor) throws Exception {
        Method getter = findMethod(accessor.getClass(), "getDisplay");
        getter.setAccessible(true);
        return (Optional<String>) getter.invoke(accessor);
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(name, parameterTypes);
            } catch (NoSuchMethodException ignore) {
                // continue with the next entry of the hierarchy
            }
        }
        throw new NoSuchMethodException(name);
    }
}
