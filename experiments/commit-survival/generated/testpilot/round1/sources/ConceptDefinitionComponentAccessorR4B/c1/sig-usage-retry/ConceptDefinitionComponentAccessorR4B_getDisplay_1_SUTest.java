// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit test for {@link ConceptDefinitionComponentAccessorR4B#getDisplay()}.
 */
public class ConceptDefinitionComponentAccessorR4B_getDisplay_1_SUTest {

    /** Display text that is handed to the wrapped component of the accessor. */
    private static final String EXPECTED_DISPLAY = "White (#FFFFFFFF)";

    @Test
    public void testGetDisplay() throws Exception {
        // The accessor is built through its most specific constructor. Every constructor
        // argument is replaced by a mock, therefore the test does not depend on a concrete
        // FHIR model binding. If such an argument provides a display text (a "getDisplay()"
        // method returning a String), that method is stubbed with a known value.
        final Constructor<?> constructor = mostSpecificConstructor();
        constructor.setAccessible(true);

        final Class<?>[] parameterTypes = constructor.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        boolean displayStubbed = false;

        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = mockOrNull(parameterTypes[i]);

            final Method displayMethod = displayMethod(parameterTypes[i]);
            if (displayMethod != null && arguments[i] != null) {
                displayMethod.invoke(arguments[i]); // register the invocation with Mockito
                Mockito.when((String) displayMethod.invoke(arguments[i])).thenReturn(EXPECTED_DISPLAY);
                displayStubbed = true;
            }
        }

        final ConceptDefinitionComponentAccessorR4B accessor =
                (ConceptDefinitionComponentAccessorR4B) constructor.newInstance(arguments);

        final Optional<String> display = accessor.getDisplay();

        assertThat("getDisplay() must return an Optional and never null", display, Matchers.notNullValue());

        if (displayStubbed) {
            assertThat("getDisplay() must forward the display of the wrapped component",
                    display, Matchers.equalTo(Optional.of(EXPECTED_DISPLAY)));
        }
    }

    /** Returns the constructor declaring the most parameters (the "complete" one). */
    private static Constructor<?> mostSpecificConstructor() {
        Constructor<?> result = null;
        for (final Constructor<?> candidate : ConceptDefinitionComponentAccessorR4B.class.getDeclaredConstructors()) {
            if (result == null || candidate.getParameterCount() > result.getParameterCount()) {
                result = candidate;
            }
        }
        assertNotNull("ConceptDefinitionComponentAccessorR4B must declare a constructor", result);
        return result;
    }

    /** Creates a Mockito mock for the given type or returns {@code null} if it cannot be mocked. */
    private static Object mockOrNull(final Class<?> type) {
        if (type.isPrimitive() || type == String.class || Modifier.isFinal(type.getModifiers())) {
            return null;
        }
        return Mockito.mock(type);
    }

    /** Returns the parameterless {@code String} returning "getDisplay()" method, if any. */
    private static Method displayMethod(final Class<?> type) {
        for (final Method method : type.getMethods()) {
            if ("getDisplay".equals(method.getName())
                    && method.getParameterCount() == 0
                    && method.getReturnType() == String.class
                    && !Modifier.isStatic(method.getModifiers())
                    && !Modifier.isFinal(method.getModifiers())) {
                return method;
            }
        }
        return null;
    }
}
