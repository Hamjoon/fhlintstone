// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4B_getDisplay_2_SBUTest {

    private static final String DISPLAY = "Some referenced concept";

    @Test
    public void testGetDisplay() throws Exception {
        // given: a component that carries a display
        final Object componentWithDisplay = newComponent();
        final boolean displayAvailable = applyDisplay(componentWithDisplay);

        final ConceptReferenceComponentAccessorR4B accessorWithDisplay = createAccessor(componentWithDisplay);

        // when
        final Optional<String> display = accessorWithDisplay.getDisplay();

        // then: the display of the wrapped component is returned
        if (displayAvailable) {
            assertThat(display, Matchers.equalTo(Optional.of(DISPLAY)));
        } else {
            assertThat(display, Matchers.equalTo(Optional.<String>empty()));
        }

        // given: a component without any display
        final Object componentWithoutDisplay = newComponent();

        final ConceptReferenceComponentAccessorR4B accessorWithoutDisplay = createAccessor(componentWithoutDisplay);

        // when
        final Optional<String> emptyDisplay = accessorWithoutDisplay.getDisplay();

        // then: no display is available
        assertThat(emptyDisplay, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates a new (empty) instance of the component type that is wrapped by the accessor.
     */
    private static Object newComponent() throws Exception {
        final Class<?> componentType = findComponentType();

        if (componentType.isInterface() || Modifier.isAbstract(componentType.getModifiers())) {
            return Mockito.mock(componentType);
        }

        try {
            final Constructor<?> constructor = componentType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final NoSuchMethodException exception) {
            return Mockito.mock(componentType);
        }
    }

    /**
     * Determines the type of the component that is wrapped by the accessor by inspecting
     * the declared constructors of the accessor under test.
     */
    private static Class<?> findComponentType() {
        Class<?> fallback = null;

        for (final Constructor<?> constructor : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            for (final Class<?> parameterType : constructor.getParameterTypes()) {
                if (!isComponentCandidate(parameterType)) {
                    continue;
                }

                if (parameterType.getSimpleName().contains("Component")
                        || parameterType.getName().startsWith("org.hl7.fhir")) {
                    return parameterType;
                }

                if (fallback == null) {
                    fallback = parameterType;
                }
            }
        }

        if (fallback != null) {
            return fallback;
        }

        throw new IllegalStateException("No suitable component parameter found for ConceptReferenceComponentAccessorR4B");
    }

    private static boolean isComponentCandidate(final Class<?> type) {
        if (type.isPrimitive() || type.isArray() || type.isEnum()) {
            return false;
        }

        if (IAccessorCache.class.isAssignableFrom(type)) {
            return false;
        }

        final String name = type.getName();
        return !name.startsWith("java.") && !name.startsWith("javax.");
    }

    /**
     * Sets a display on the given component, if the component supports one.
     *
     * @return {@code true}, if a display could be set
     */
    private static boolean applyDisplay(final Object component) {
        if (component == null || Mockito.mockingDetails(component).isMock()) {
            return false;
        }

        final Method setter = findSetter(component.getClass(), "setDisplay");

        if (setter == null) {
            return false;
        }

        try {
            setter.setAccessible(true);
            setter.invoke(component, DISPLAY);
            return true;
        } catch (final ReflectiveOperationException exception) {
            return false;
        } catch (final RuntimeException exception) {
            return false;
        }
    }

    private static Method findSetter(final Class<?> type, final String name) {
        Class<?> current = type;

        while (current != null && current != Object.class) {
            try {
                final Method method = current.getDeclaredMethod(name, String.class);

                if (void.class.equals(method.getReturnType()) || String.class.equals(method.getReturnType())) {
                    return method;
                }
            } catch (final NoSuchMethodException exception) {
                // try the next class in the hierarchy
            }

            current = current.getSuperclass();
        }

        return null;
    }

    /**
     * Creates the accessor for the given component, filling every further constructor
     * parameter (e.g. an {@link IAccessorCache}) with a mock.
     */
    private static ConceptReferenceComponentAccessorR4B createAccessor(final Object component) throws Exception {
        RuntimeException lastFailure = null;

        for (final Constructor<?> constructor : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);

            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                if (parameterTypes[i].isInstance(component)) {
                    arguments[i] = component;
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterTypes[i]);
                    } catch (final RuntimeException exception) {
                        usable = false;
                        break;
                    }
                }
            }

            if (!usable) {
                continue;
            }

            try {
                return (ConceptReferenceComponentAccessorR4B) constructor.newInstance(arguments);
            } catch (final Exception exception) {
                lastFailure = new RuntimeException("Unable to create ConceptReferenceComponentAccessorR4B", exception);
            }
        }

        throw lastFailure != null ? lastFailure : new IllegalStateException("No suitable constructor found for ConceptReferenceComponentAccessorR4B");
    }
}
