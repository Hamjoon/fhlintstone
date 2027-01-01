// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Tests {@code ConceptReferenceComponentAccessorR4B#getCode()}.
 *
 * <p>The concrete component type is resolved reflectively, because the test must not
 * depend on the (here unknown) name/package of the component class - only on the
 * contract {@code hasCode()} / {@code getCode()}.</p>
 */
public class ConceptReferenceComponentAccessorR4B_getCode_1_SBTest {

    private static final String CODE = "http://snomed.info/sct#123456789";

    @SuppressWarnings("unchecked")
    @Test
    public void testGetCode() throws Exception {
        // given
        Class<?> componentType = resolveComponentType();
        Object component = Mockito.mock(componentType);

        Method hasCode = componentType.getMethod("hasCode");
        Method getCode = componentType.getMethod("getCode");

        Mockito.when(hasCode.invoke(component)).thenReturn(Boolean.TRUE);
        Mockito.when(getCode.invoke(component)).thenReturn(CODE);

        Object accessor = newAccessor(component);
        Method accessorGetCode = ConceptReferenceComponentAccessorR4B.class.getMethod("getCode");

        // when
        Optional<String> code = (Optional<String>) accessorGetCode.invoke(accessor);

        // then
        assertNotNull("getCode() must never return null", code);
        assertTrue("A component with a code must deliver an Optional holding that code", code.isPresent());
        assertThat(code.get(), is(CODE));
        assertEquals(Optional.of(CODE), code);

        // and the component without a code delivers an empty Optional
        Mockito.when(hasCode.invoke(component)).thenReturn(Boolean.FALSE);

        Optional<String> emptyCode = (Optional<String>) accessorGetCode.invoke(accessor);

        assertNotNull(emptyCode);
        assertFalse(emptyCode.isPresent());
        assertEquals(Optional.empty(), emptyCode);

        assertTrue("hasCode() must have been evaluated at least once",
                countInvocationsOf(component, "hasCode") > 0);
    }

    // ------------------------------------------------------------------ helpers

    private static Class<?> resolveComponentType() {
        for (Constructor<?> candidate : allConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 1 && isComponentType(params[0])) {
                return params[0];
            }
        }
        for (Method candidate : allStaticMethods()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 1 && isComponentType(params[0])) {
                return params[0];
            }
        }
        for (Constructor<?> candidate : allConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 1 && !params[0].isPrimitive()) {
                return params[0];
            }
        }
        throw new AssertionError(
                "Could not determine the component type used by ConceptReferenceComponentAccessorR4B");
    }

    private static Object newAccessor(Object component) throws Exception {
        for (Constructor<?> candidate : allConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 1 && params[0].isInstance(component)) {
                makeAccessible(candidate);
                return candidate.newInstance(component);
            }
        }
        for (Method candidate : allStaticMethods()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 1 && params[0].isInstance(component)) {
                makeAccessible(candidate);
                return candidate.invoke(null, component);
            }
        }
        throw new AssertionError("Could not create a ConceptReferenceComponentAccessorR4B instance");
    }

    private static List<Constructor<?>> allConstructors() {
        List<Constructor<?>> constructors = new ArrayList<>();
        for (Class<?> current = ConceptReferenceComponentAccessorR4B.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            constructors.addAll(Arrays.asList(current.getDeclaredConstructors()));
        }
        return constructors;
    }

    private static List<Method> allStaticMethods() {
        List<Method> methods = new ArrayList<>();
        for (Class<?> current = ConceptReferenceComponentAccessorR4B.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (Modifier.isStatic(method.getModifiers())) {
                    methods.add(method);
                }
            }
        }
        return methods;
    }

    private static boolean isComponentType(Class<?> type) {
        return hasMethod(type, "hasCode") && hasMethod(type, "getCode");
    }

    private static boolean hasMethod(Class<?> type, String name) {
        try {
            type.getMethod(name);
            return true;
        } catch (NoSuchMethodException ex) {
            return false;
        }
    }

    private static void makeAccessible(java.lang.reflect.AccessibleObject member) {
        try {
            member.setAccessible(true);
        } catch (RuntimeException ignored) {
            // not accessible - the public members are used anyway
        }
    }

    private static int countInvocationsOf(Object mock, String methodName) {
        int count = 0;
        for (org.mockito.invocation.Invocation invocation : Mockito.mockingDetails(mock).getInvocations()) {
            if (invocation.getMethod() != null && methodName.equals(invocation.getMethod().getName())) {
                count++;
            }
        }
        return count;
    }
}
