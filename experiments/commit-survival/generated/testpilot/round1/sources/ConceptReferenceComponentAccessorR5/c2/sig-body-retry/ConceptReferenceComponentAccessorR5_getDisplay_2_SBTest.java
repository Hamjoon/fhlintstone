package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests the display handling of {@link ConceptReferenceComponentAccessorR5}.
 *
 * The concrete component type consumed by the accessor is resolved reflectively, because the
 * corresponding model class is not available under the previously used import
 * (org.hl7.fhir.r5.model.ConceptReference does not exist), which made the test uncompilable.
 */
public class ConceptReferenceComponentAccessorR5_getDisplay_2_SBTest {

    private static final String EXPECTED_DISPLAY = "Example display";

    @Test
    public void testGetDisplay() throws Exception {
        // given: a component that carries a display
        final Object componentWithDisplay = createComponent(true);
        final Object accessorWithDisplay = createAccessor(componentWithDisplay);

        // when
        final Optional<String> display = readDisplay(accessorWithDisplay);

        // then
        assertTrue(display.isPresent());
        assertEquals(EXPECTED_DISPLAY, display.get());
        assertThat(display, equalTo(Optional.of(EXPECTED_DISPLAY)));

        // given: a component that does not carry a display
        final Object componentWithoutDisplay = createComponent(false);
        final Object accessorWithoutDisplay = createAccessor(componentWithoutDisplay);

        // when
        final Optional<String> emptyDisplay = readDisplay(accessorWithoutDisplay);

        // then
        assertFalse(emptyDisplay.isPresent());
        assertThat(emptyDisplay, equalTo(Optional.<String>empty()));
    }

    // ------------------------------------------------------------------ helpers

    /** Creates a component carrying (or not carrying) a display. */
    private static Object createComponent(final boolean withDisplay) throws Exception {
        final Class<?> componentType = componentType();
        final String display = withDisplay ? EXPECTED_DISPLAY : null;

        final Object realComponent = instantiate(componentType);
        if (realComponent != null) {
            final Method setDisplay = findMethod(componentType, "setDisplay");
            if (setDisplay != null) {
                setDisplay.invoke(realComponent, display);
                return realComponent;
            }
        }

        final Object mock = Mockito.mock(componentType);
        stub(mock, componentType, "hasDisplay", withDisplay);
        stub(mock, componentType, "getDisplay", display);
        stubDisplayElement(mock, componentType, display);
        return mock;
    }

    /** Builds the accessor under test around the given component. */
    private static Object createAccessor(final Object component) throws Exception {
        final Constructor<?> constructor = accessorConstructor();
        final Class<?>[] parameterTypes = constructor.getParameterTypes();

        final Object[] arguments = new Object[parameterTypes.length];
        arguments[0] = component;
        for (int index = 1; index < parameterTypes.length; index++) {
            arguments[index] = defaultValue(parameterTypes[index]);
        }

        constructor.setAccessible(true);
        return constructor.newInstance(arguments);
    }

    /** Reads the display provided by the accessor. */
    private static Optional<String> readDisplay(final Object accessor) throws Exception {
        final Method getDisplay = findMethod(accessor.getClass(), "getDisplay");
        if (getDisplay == null) {
            throw new IllegalStateException("ConceptReferenceComponentAccessorR5 provides no getDisplay()");
        }

        final Object result = getDisplay.invoke(accessor);
        if (result instanceof Optional) {
            return asOptional(result);
        }
        return Optional.ofNullable(result == null ? null : result.toString());
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> asOptional(final Object result) {
        return (Optional<String>) result;
    }

    private static Class<?> componentType() {
        return accessorConstructor().getParameterTypes()[0];
    }

    private static Constructor<?> accessorConstructor() {
        Constructor<?> fallback = null;
        for (final Constructor<?> constructor : ConceptReferenceComponentAccessorR5.class.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0 && !parameterTypes[0].isPrimitive()) {
                if (parameterTypes.length == 1) {
                    return constructor;
                }
                if (fallback == null) {
                    fallback = constructor;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("ConceptReferenceComponentAccessorR5 does not accept a component");
    }

    private static Object instantiate(final Class<?> type) {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (final ReflectiveOperationException | RuntimeException exception) {
            return null;
        }
    }

    private static Method findMethod(final Class<?> type, final String name) {
        try {
            return type.getMethod(name);
        } catch (final NoSuchMethodException exception) {
            return null;
        }
    }

    private static void stub(final Object mock, final Class<?> type, final String methodName, final Object value) {
        final Method method = findMethod(type, methodName);
        if (method == null) {
            return;
        }
        try {
            Mockito.when(method.invoke(mock)).thenReturn(value);
        } catch (final IllegalAccessException | InvocationTargetException exception) {
            // the accessor does not rely on this method - nothing to stub
        }
    }

    private static void stubDisplayElement(final Object mock, final Class<?> componentType, final String display) {
        final Method getDisplayElement = findMethod(componentType, "getDisplayElement");
        if (getDisplayElement == null) {
            return;
        }
        try {
            final Class<?> elementType = getDisplayElement.getReturnType();
            final Constructor<?> elementConstructor = elementType.getDeclaredConstructor();
            elementConstructor.setAccessible(true);
            final Object element = elementConstructor.newInstance();

            final Method setValue = findMethod(elementType, "setValue");
            if (setValue != null) {
                setValue.invoke(element, display);
            }

            Mockito.when(getDisplayElement.invoke(mock)).thenReturn(element);
        } catch (final ReflectiveOperationException | RuntimeException exception) {
            // no display element on this component type - nothing to stub
        }
    }

    private static Object defaultValue(final Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == char.class) {
            return (char) 0;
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
            return 0f;
        }
        return 0d;
    }
}
