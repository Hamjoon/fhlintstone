package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Stubber;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertEquals;

/**
 * Tests {@link ConceptReferenceComponentAccessorR4#getDisplay()}.
 *
 * <p>The wrapped component type is resolved dynamically (from the accessor's own
 * constructor / field signature) instead of being addressed through a non existing
 * nested path such as {@code Questionnaire.QuestionnaireItemComponent.ConceptReferenceComponent},
 * which caused the "cannot find symbol" compilation error.</p>
 */
public class ConceptReferenceComponentAccessorR4_getDisplay_2_SBTest {

    private static final String DISPLAY_VALUE = "Some Display Value";

    @Test
    public void testGetDisplay() throws Exception {
        Class<?> componentType = resolveComponentType();
        Method hasDisplayMethod = accessibleMethod(componentType, "hasDisplay");
        Method getDisplayMethod = accessibleMethod(componentType, "getDisplay");

        // --- Case 1: the wrapped component provides a display value ---
        Object componentWithDisplay = Mockito.mock(componentType);
        stub(componentWithDisplay, hasDisplayMethod, Boolean.TRUE);
        stub(componentWithDisplay, getDisplayMethod, DISPLAY_VALUE);

        ConceptReferenceComponentAccessorR4 accessorWithDisplay = newAccessor(componentWithDisplay);

        Optional<String> resultWithDisplay = accessorWithDisplay.getDisplay();

        assertThat(resultWithDisplay, is(notNullValue()));
        assertThat(resultWithDisplay.isPresent(), is(true));
        assertThat(resultWithDisplay.get(), is(equalTo(DISPLAY_VALUE)));

        verifyInvoked(componentWithDisplay, hasDisplayMethod);
        verifyInvoked(componentWithDisplay, getDisplayMethod);

        // --- Case 2: the wrapped component does not provide a display value ---
        Object componentWithoutDisplay = Mockito.mock(componentType);
        stub(componentWithoutDisplay, hasDisplayMethod, Boolean.FALSE);

        ConceptReferenceComponentAccessorR4 accessorWithoutDisplay = newAccessor(componentWithoutDisplay);

        Optional<String> resultWithoutDisplay = accessorWithoutDisplay.getDisplay();

        assertThat(resultWithoutDisplay, is(notNullValue()));
        assertThat(resultWithoutDisplay.isPresent(), is(false));
        assertEquals(Optional.empty(), resultWithoutDisplay);

        verifyInvoked(componentWithoutDisplay, hasDisplayMethod);
        verifyNotInvoked(componentWithoutDisplay, getDisplayMethod);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /** Determines the type of the wrapped component from the accessor itself. */
    private static Class<?> resolveComponentType() {
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && providesHasDisplay(parameterTypes[0])) {
                return parameterTypes[0];
            }
        }
        for (Field field : ConceptReferenceComponentAccessorR4.class.getDeclaredFields()) {
            if (providesHasDisplay(field.getType())) {
                return field.getType();
            }
        }
        throw new IllegalStateException("Unable to determine the type of the wrapped component");
    }

    private static boolean providesHasDisplay(Class<?> type) {
        if (type == null || type.isPrimitive() || type.isArray()) {
            return false;
        }
        try {
            Class<?> returnType = type.getMethod("hasDisplay").getReturnType();
            return returnType == boolean.class || returnType == Boolean.class;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static Method accessibleMethod(Class<?> type, String name) throws NoSuchMethodException {
        Method method = type.getMethod(name);
        method.setAccessible(true);
        return method;
    }

    private static ConceptReferenceComponentAccessorR4 newAccessor(Object component) throws Exception {
        for (Constructor<?> constructor : ConceptReferenceComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(component)) {
                constructor.setAccessible(true);
                return (ConceptReferenceComponentAccessorR4) constructor.newInstance(component);
            }
        }
        throw new IllegalStateException("Unable to instantiate ConceptReferenceComponentAccessorR4");
    }

    private static void stub(Object mock, Method method, Object returnValue) throws Exception {
        Stubber stubber = Mockito.doReturn(returnValue);
        stubber.when(mock);
        method.invoke(mock);
    }

    private static void verifyInvoked(Object mock, Method method) throws Exception {
        Mockito.verify(mock);
        method.invoke(mock);
    }

    private static void verifyNotInvoked(Object mock, Method method) throws Exception {
        Mockito.verify(mock, Mockito.never());
        method.invoke(mock);
    }
}
