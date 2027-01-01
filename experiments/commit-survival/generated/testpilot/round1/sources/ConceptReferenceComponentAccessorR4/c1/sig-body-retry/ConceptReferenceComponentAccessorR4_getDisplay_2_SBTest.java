// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.mockito.Mockito;

public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBTest {

    private static final String DISPLAY_VALUE = "Example display";

    @Test
    public void testGetDisplay() throws Exception {
        // The component is created reflectively so that the test does not depend on the
        // exact model type/name of the wrapped component (which is not resolvable at
        // compile time in every setup).
        Object component = createComponent();
        ConceptReferenceComponentAccessorR4 accessor = createAccessor(component);

        Class<?> componentType = component.getClass();
        Method hasDisplay = componentType.getMethod("hasDisplay");
        Method setDisplay = componentType.getMethod("setDisplay", String.class);

        // A component without a display must lead to an empty optional.
        assertFalse("Expected the component to carry no display initially.",
                (Boolean) hasDisplay.invoke(component));
        Optional<?> displayWithoutText = asOptional(accessor.getDisplay());
        assertFalse("Expected an empty optional when no display is set.", displayWithoutText.isPresent());

        // A component with a display must return exactly that display.
        setDisplay.invoke(component, DISPLAY_VALUE);
        assertTrue("Expected the component to carry a display after setting it.",
                (Boolean) hasDisplay.invoke(component));
        Optional<?> display = asOptional(accessor.getDisplay());
        assertTrue("Expected a present optional when a display is set.", display.isPresent());
        assertEquals(DISPLAY_VALUE, display.get());
    }

    /**
     * Creates the component that is handed to the accessor under test. The component type is
     * derived from the constructor of {@link ConceptReferenceComponentAccessorR4}: the first
     * parameter that is neither a collaborator (such as an {@link IAccessorCache}) nor an
     * interface/abstract type is instantiated through its no-arg constructor.
     */
    private static Object createComponent() throws Exception {
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                if (isCollaborator(parameterType)) {
                    continue;
                }
                Constructor<?> componentConstructor = parameterType.getDeclaredConstructor();
                componentConstructor.setAccessible(true);
                return componentConstructor.newInstance();
            }
        }
        throw new IllegalStateException(
                "No suitable component found for ConceptReferenceComponentAccessorR4");
    }

    /**
     * Instantiates the accessor under test. The instantiation happens reflectively so that the
     * test does not depend on the exact constructor signature (component only or component
     * together with an {@link IAccessorCache}); missing collaborators are replaced by mocks.
     */
    private static ConceptReferenceComponentAccessorR4 createAccessor(final Object component) throws Exception {
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            boolean usable = true;

            for (int i = 0; i < parameterTypes.length; i++) {
                Class<?> parameterType = parameterTypes[i];
                if (parameterType.isInstance(component)) {
                    arguments[i] = component;
                } else {
                    try {
                        arguments[i] = Mockito.mock(parameterType);
                    } catch (Throwable throwable) {
                        usable = false;
                        break;
                    }
                }
            }

            if (!usable) {
                continue;
            }

            constructor.setAccessible(true);
            try {
                return (ConceptReferenceComponentAccessorR4) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // try the next candidate constructor
            }
        }
        throw new IllegalStateException(
                "No suitable constructor found for ConceptReferenceComponentAccessorR4");
    }

    private static boolean isCollaborator(final Class<?> type) {
        return IAccessorCache.class.isAssignableFrom(type)
                || type.isInterface()
                || Modifier.isAbstract(type.getModifiers());
    }

    private static Optional<?> asOptional(final Object value) {
        if (!(value instanceof Optional)) {
            fail("Expected the accessor to return an Optional but got: " + value);
        }
        return (Optional<?>) value;
    }
}
