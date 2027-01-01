// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;
import org.mockito.stubbing.Answer;

public class ElementTypeRefComponentAccessorR4B_getCode_1_SBTest {

    private static final String METHOD_HAS_CODE = "hasCode";
    private static final String METHOD_GET_CODE = "getCode";

    /**
     * Resolves the type of the wrapped component from the accessor's own
     * constructor, so that the test does not depend on the (here unknown)
     * package/simple name of the component class.
     */
    private static Class<?> componentType() {
        Constructor<?>[] constructors = ElementTypeRefComponentAccessorR4B.class.getDeclaredConstructors();
        for (Constructor<?> constructor : constructors) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1) {
                return parameterTypes[0];
            }
        }
        throw new IllegalStateException(
                "ElementTypeRefComponentAccessorR4B exposes no single-argument constructor");
    }

    /**
     * Lets the compiler infer the concrete component type from the constructor
     * parameter of the accessor (target typing), without naming that type.
     */
    @SuppressWarnings("unchecked")
    private static <T> T asWrappedComponent(Object mock) {
        return (T) mock;
    }

    private static Object newComponentMock(final boolean hasCode, final String code) {
        Answer<Object> answer = new Answer<Object>() {
            @Override
            public Object answer(Invocation invocation) throws Throwable {
                String methodName = invocation.getMethod().getName();
                if (METHOD_HAS_CODE.equals(methodName)) {
                    return Boolean.valueOf(hasCode);
                }
                if (METHOD_GET_CODE.equals(methodName)) {
                    return code;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        };
        return Mockito.mock(componentType(), answer);
    }

    private static long countInvocations(Object mock, String methodName) {
        long count = 0L;
        for (Invocation invocation : Mockito.mockingDetails(mock).getInvocations()) {
            if (invocation.getMethod().getName().equals(methodName)) {
                count++;
            }
        }
        return count;
    }

    @Test
    public void testGetCode() {
        final String expectedCode = "http://hl7.org/fhir/resource-types";

        // --- Case 1: the wrapped component carries a code -------------------
        Object typeRefComponent = newComponentMock(true, expectedCode);

        ElementTypeRefComponentAccessorR4B accessor =
                new ElementTypeRefComponentAccessorR4B(asWrappedComponent(typeRefComponent));

        Optional<String> result = accessor.getCode();

        assertThat("getCode() must never return null", result, Matchers.notNullValue());
        assertTrue("the returned Optional must be present", result.isPresent());
        assertEquals("the returned Optional must contain the component's code",
                expectedCode, result.get());

        assertEquals("hasCode() must be evaluated exactly once",
                1L, countInvocations(typeRefComponent, METHOD_HAS_CODE));
        assertEquals("getCode() must be evaluated exactly once",
                1L, countInvocations(typeRefComponent, METHOD_GET_CODE));

        // --- Case 2: the wrapped component carries no code ------------------
        Object emptyTypeRefComponent = newComponentMock(false, null);

        ElementTypeRefComponentAccessorR4B emptyAccessor =
                new ElementTypeRefComponentAccessorR4B(asWrappedComponent(emptyTypeRefComponent));

        Optional<String> emptyResult = emptyAccessor.getCode();

        assertThat("an absent code must be mapped to an empty Optional",
                emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertFalse("the empty Optional must not report a value", emptyResult.isPresent());

        assertEquals("hasCode() must be evaluated exactly once",
                1L, countInvocations(emptyTypeRefComponent, METHOD_HAS_CODE));
        assertEquals("getCode() must not be evaluated when no code is present",
                0L, countInvocations(emptyTypeRefComponent, METHOD_GET_CODE));
    }
}
