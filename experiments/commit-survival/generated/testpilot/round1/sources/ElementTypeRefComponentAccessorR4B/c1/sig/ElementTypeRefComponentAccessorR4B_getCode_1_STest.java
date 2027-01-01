package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B
// public Optional<String> getCode()
public class ElementTypeRefComponentAccessorR4B_getCode_1_STest {

    private static final String EXPECTED_CODE = "Reference";

    @Test
    public void testGetCode() throws Exception {
        // ElementTypeRefComponentAccessorR4B is a thin, version specific wrapper around the
        // component that carries the code. It is instantiated with a mocked delegate, therefore
        // this test only relies on the contract of the accessor and not on the concrete R4B model.
        Constructor<?> constructor = selectableConstructor();
        constructor.setAccessible(true);

        Object[] arguments = new Object[constructor.getParameterCount()];
        for (int i = 0; i < arguments.length; i++) {
            Class<?> parameterType = constructor.getParameterTypes()[i];
            Object argument = mockOrNull(parameterType);
            Method codeGetter = codeGetter(parameterType);
            if (argument != null && codeGetter != null) {
                Mockito.when(codeGetter.invoke(argument)).thenReturn(EXPECTED_CODE);
            }
            arguments[i] = argument;
        }

        ElementTypeRefComponentAccessorR4B accessor =
                (ElementTypeRefComponentAccessorR4B) constructor.newInstance(arguments);

        Optional<String> code = accessor.getCode();

        assertThat("getCode() has to deliver the code of the wrapped component",
                code, Matchers.equalTo(Optional.of(EXPECTED_CODE)));
    }

    /**
     * Picks the constructor that is fed with the component providing the code.
     */
    private static Constructor<?> selectableConstructor() {
        Constructor<?> selected = null;
        int bestScore = -1;
        for (Constructor<?> candidate : ElementTypeRefComponentAccessorR4B.class.getDeclaredConstructors()) {
            int score = 0;
            boolean usable = true;
            for (Class<?> parameterType : candidate.getParameterTypes()) {
                if (parameterType.isPrimitive()) {
                    usable = false;
                    break;
                }
                if (codeGetter(parameterType) != null) {
                    score++;
                }
            }
            if (usable && score > bestScore) {
                bestScore = score;
                selected = candidate;
            }
        }
        assertNotNull("ElementTypeRefComponentAccessorR4B has no constructor that can be mocked", selected);
        return selected;
    }

    /**
     * @return the public {@code getCode()} method delivering a String compatible value or {@code null}
     */
    private static Method codeGetter(Class<?> type) {
        try {
            Method method = type.getMethod("getCode");
            return method.getReturnType().isAssignableFrom(String.class) ? method : null;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Object mockOrNull(Class<?> type) {
        try {
            return Mockito.mock(type);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
