// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

// The accessor lives in this very package, therefore no import is required for it.
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4
// public Optional<String> getDisplay()
public class ConceptDefinitionComponentAccessorR4_getDisplay_1_STest {

    private static final String DISPLAY = "Example concept display";

    @Test
    public void testGetDisplay() throws Exception {
        // given a component that carries a display value
        final ConceptDefinitionComponentAccessorR4 accessor = newAccessor(DISPLAY);

        // when the display is requested
        final Optional<String> display = accessor.getDisplay();

        // then the display is wrapped in an Optional and passed through unchanged
        assertThat(display, Matchers.notNullValue());
        assertThat(display.isPresent(), Matchers.is(true));
        assertThat(display.get(), Matchers.is(DISPLAY));
        assertThat(display, Matchers.is(Optional.of(DISPLAY)));

        // and a component without a display results in an empty Optional
        final ConceptDefinitionComponentAccessorR4 emptyAccessor = newAccessor(null);

        final Optional<String> emptyDisplay = emptyAccessor.getDisplay();

        assertThat(emptyDisplay, Matchers.notNullValue());
        assertThat(emptyDisplay.isPresent(), Matchers.is(false));
        assertThat(emptyDisplay, Matchers.is(Optional.empty()));
    }

    /**
     * Builds an accessor for a freshly created component. The concrete component type is taken from the
     * accessor's own constructor signature, so the test does not depend on the (possibly nested) type name.
     *
     * @param display the value to set on the component, or {@code null} to leave it unset
     */
    private static ConceptDefinitionComponentAccessorR4 newAccessor(final String display) throws Exception {
        final Constructor<?> constructor = accessorConstructor();
        final Class<?> componentType = constructor.getParameterTypes()[0];
        final Object component = newComponent(componentType, display);

        return (ConceptDefinitionComponentAccessorR4) constructor.newInstance(component,
                Mockito.mock(IAccessorCache.class));
    }

    private static Constructor<?> accessorConstructor() {
        final Constructor<?>[] candidates = ConceptDefinitionComponentAccessorR4.class.getDeclaredConstructors();
        Constructor<?> fallback = null;

        for (final Constructor<?> candidate : candidates) {
            final Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 2 && IAccessorCache.class.isAssignableFrom(parameters[1])) {
                candidate.setAccessible(true);
                return candidate;
            }
            if (fallback == null && parameters.length == 2) {
                fallback = candidate;
            }
        }

        if (fallback == null) {
            throw new IllegalStateException("ConceptDefinitionComponentAccessorR4 exposes no usable constructor");
        }

        fallback.setAccessible(true);
        return fallback;
    }

    private static Object newComponent(final Class<?> componentType, final String display) throws Exception {
        final Constructor<?> constructor = componentType.getDeclaredConstructor();
        constructor.setAccessible(true);

        final Object component = constructor.newInstance();

        if (display != null) {
            displaySetter(componentType).invoke(component, display);
        }

        return component;
    }

    private static Method displaySetter(final Class<?> componentType) {
        for (final Method method : componentType.getMethods()) {
            if ("setDisplay".equals(method.getName())
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isInstance(DISPLAY)) {
                method.setAccessible(true);
                return method;
            }
        }

        throw new IllegalStateException("No setDisplay method found on " + componentType.getName());
    }
}
