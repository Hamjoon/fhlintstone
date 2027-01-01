package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;

import de.fhlintstone.accessors.IAccessorCache;

/**
 * Tests {@code ConceptDefinitionComponentAccessorR5#getDisplay()}.
 *
 * <p>The originally used type {@code org.hl7.fhir.r5.model.ConceptDefinitionComponent}
 * does not exist on the class path, therefore the wrapped component type is taken
 * directly from the accessor's constructor instead of being hard coded.</p>
 */
public class ConceptDefinitionComponentAccessorR5_getDisplay_1_SBUTest {

    private static final String EXPECTED_DISPLAY = "White (#FFFFFFFF)";

    @Test
    public void testGetDisplay() throws Exception {
        Constructor<?> constructor = findConstructor();
        Class<?>[] parameterTypes = constructor.getParameterTypes();
        int componentIndex = componentIndex(parameterTypes);
        Class<?> componentType = parameterTypes[componentIndex];

        Method hasDisplay = findNoArgMethod(componentType, "hasDisplay");
        Method getDisplay = findNoArgMethod(componentType, "getDisplay");
        assertNotNull("the wrapped component must provide a no-arg hasDisplay()", hasDisplay);
        assertNotNull("the wrapped component must provide a no-arg getDisplay()", getDisplay);

        // --- case 1: the wrapped component carries a display -------------------
        Object conceptWithDisplay = Mockito.mock(componentType);
        Mockito.when(call(hasDisplay, conceptWithDisplay)).thenReturn(Boolean.TRUE);
        Mockito.when(call(getDisplay, conceptWithDisplay)).thenReturn(EXPECTED_DISPLAY);

        Object accessorWithDisplay =
                instantiate(constructor, parameterTypes, componentIndex, conceptWithDisplay);

        Optional<String> display = readDisplay(accessorWithDisplay);

        assertNotNull("getDisplay() must never return null", display);
        assertTrue("a present display must be wrapped in an Optional", display.isPresent());
        assertEquals("White (#FFFFFFFF)", display.get());
        assertThat(display, Matchers.equalTo(Optional.of("White (#FFFFFFFF)")));

        // --- case 2: the wrapped component has no display ----------------------
        Object conceptWithoutDisplay = Mockito.mock(componentType);
        Mockito.when(call(hasDisplay, conceptWithoutDisplay)).thenReturn(Boolean.FALSE);

        Object accessorWithoutDisplay =
                instantiate(constructor, parameterTypes, componentIndex, conceptWithoutDisplay);

        Optional<String> emptyDisplay = readDisplay(accessorWithoutDisplay);

        assertNotNull("getDisplay() must never return null", emptyDisplay);
        assertFalse("an absent display must result in an empty Optional", emptyDisplay.isPresent());
        assertThat(emptyDisplay, Matchers.is(Optional.empty()));

        // the accessor must simply delegate to the wrapped component
        assertTrue("hasDisplay() must be delegated to the wrapped component",
                wasCalled(conceptWithDisplay, "hasDisplay"));
        assertTrue("getDisplay() must be delegated while a display is present",
                wasCalled(conceptWithDisplay, "getDisplay"));
        assertTrue("hasDisplay() must be delegated to the wrapped component",
                wasCalled(conceptWithoutDisplay, "hasDisplay"));
        assertFalse("getDisplay() must not be called when there is no display",
                wasCalled(conceptWithoutDisplay, "getDisplay"));
    }

    // ------------------------------------------------------------------ helpers

    /** Finds the accessor constructor that takes the wrapped component (plus optionally a cache). */
    private static Constructor<?> findConstructor() {
        Constructor<?> fallback = null;
        for (Constructor<?> candidate : ConceptDefinitionComponentAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 1 && !IAccessorCache.class.isAssignableFrom(params[0])) {
                candidate.setAccessible(true);
                return candidate;
            }
            if (params.length == 2) {
                boolean firstIsCache = IAccessorCache.class.isAssignableFrom(params[0]);
                boolean secondIsCache = IAccessorCache.class.isAssignableFrom(params[1]);
                if (firstIsCache != secondIsCache) {
                    candidate.setAccessible(true);
                    return candidate;
                }
                if (fallback == null) {
                    fallback = candidate;
                }
            }
        }
        if (fallback != null) {
            fallback.setAccessible(true);
            return fallback;
        }
        throw new AssertionError("ConceptDefinitionComponentAccessorR5 exposes no usable constructor");
    }

    private static int componentIndex(Class<?>[] parameterTypes) {
        for (int i = 0; i < parameterTypes.length; i++) {
            if (!IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                return i;
            }
        }
        return 0;
    }

    private static Object instantiate(Constructor<?> constructor, Class<?>[] parameterTypes,
                                      int componentIndex, Object component) throws Exception {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (i == componentIndex) {
                arguments[i] = component;
            } else if (IAccessorCache.class.isAssignableFrom(parameterTypes[i])) {
                arguments[i] = Mockito.mock(IAccessorCache.class);
            } else {
                arguments[i] = Mockito.mock(parameterTypes[i]);
            }
        }
        try {
            return constructor.newInstance(arguments);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new IllegalStateException(cause);
        }
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> readDisplay(Object accessor) throws Exception {
        Method getter = findNoArgMethod(accessor.getClass(), "getDisplay");
        assertNotNull("the accessor must provide a no-arg getDisplay()", getter);
        return (Optional<String>) call(getter, accessor);
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException ignored) {
            // fall through and search the hierarchy
        }
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 0) {
                return method;
            }
        }
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // keep searching in the super class
            }
        }
        return null;
    }

    private static Object call(Method method, Object target) throws Exception {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new IllegalStateException(cause);
        }
    }

    private static boolean wasCalled(Object mock, String methodName) {
        for (Invocation invocation : Mockito.mockingDetails(mock).getInvocations()) {
            if (invocation.getMethod().getName().equals(methodName)) {
                return true;
            }
        }
        return false;
    }
}
