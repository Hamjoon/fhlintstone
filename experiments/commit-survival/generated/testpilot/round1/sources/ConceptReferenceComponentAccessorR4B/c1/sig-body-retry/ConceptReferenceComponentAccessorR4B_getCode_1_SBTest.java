// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B
// public Optional<String> getCode()
// @Override
//     public Optional<String> getCode() {
//         if (this.component.hasCode()) {
//             return Optional.of(this.component.getCode());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptReferenceComponentAccessorR4B_getCode_1_SBTest {

    private static final String EXPECTED_CODE = "http://snomed.info/sct#123456004";

    @Test
    public void testGetCode() {
        // --- component carries a code -> Optional.of(code) ---
        Object componentWithCode = mockComponent(true, EXPECTED_CODE);

        ConceptReferenceComponentAccessorR4B accessor = newAccessor(componentWithCode);

        Optional<String> result = accessor.getCode();

        assertNotNull("getCode() must never return null", result);
        assertTrue("getCode() must be present when the component has a code", result.isPresent());
        assertEquals(EXPECTED_CODE, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(EXPECTED_CODE)));
        assertTrue("hasCode() must have been consulted on the component",
                numberOfCalls(componentWithCode, "hasCode") >= 1);

        // --- component carries no code -> Optional.empty() ---
        Object componentWithoutCode = mockComponent(false, null);

        ConceptReferenceComponentAccessorR4B emptyAccessor = newAccessor(componentWithoutCode);

        Optional<String> emptyResult = emptyAccessor.getCode();

        assertNotNull("getCode() must never return null", emptyResult);
        assertFalse("getCode() must be empty when the component has no code", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
        assertTrue("hasCode() must have been consulted on the component",
                numberOfCalls(componentWithoutCode, "hasCode") >= 1);
    }

    // ------------------------------------------------------------------
    // helpers - the component type is taken from the accessor itself, so
    // the test does not depend on a compile time reference to it.
    // ------------------------------------------------------------------

    private static Class<?> componentClass() {
        for (Constructor<?> candidate : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1) {
                return parameters[0];
            }
        }
        throw new AssertionError("ConceptReferenceComponentAccessorR4B has no single-argument constructor");
    }

    private static ConceptReferenceComponentAccessorR4B newAccessor(Object component) {
        for (Constructor<?> candidate : ConceptReferenceComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length == 1 && parameters[0].isInstance(component)) {
                try {
                    candidate.setAccessible(true);
                    return (ConceptReferenceComponentAccessorR4B) candidate.newInstance(component);
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError("unable to instantiate the accessor", e);
                }
            }
        }
        throw new AssertionError("no suitable constructor found for the component");
    }

    private static Object mockComponent(final boolean hasCode, final String code) {
        Class<?> type = componentClass();
        Object component = Mockito.mock(type);

        Mockito.when(invoke(noArgMethod(type, "hasCode"), component)).thenReturn(hasCode);
        if (hasCode) {
            Mockito.when(invoke(noArgMethod(type, "getCode"), component)).thenReturn(code);
        }
        return component;
    }

    private static Method noArgMethod(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // look in the next level of the hierarchy
            }
        }
        throw new AssertionError("method '" + name + "' not found on " + type.getName());
    }

    private static Object invoke(Method method, Object target) {
        try {
            return method.invoke(target);
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            throw new AssertionError(cause);
        }
    }

    private static int numberOfCalls(Object mock, String methodName) {
        int count = 0;
        for (Invocation invocation : Mockito.mockingDetails(mock).getInvocations()) {
            if (invocation.getMethod() != null && methodName.equals(invocation.getMethod().getName())) {
                count++;
            }
        }
        return count;
    }
}
