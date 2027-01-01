// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * The component type that is handed over to {@link ElementTypeRefComponentAccessorR4} does not live in
 * {@code de.fhlintstone.accessors.model}, therefore it cannot be referenced (nor imported) here without
 * knowing its exact package - that was the reason for the "cannot find symbol" errors.
 *
 * To keep this test compilable (and behaviourally identical to the original one) the component type is
 * resolved from the constructor of the accessor under test and the component is handled reflectively.
 */
public class ElementTypeRefComponentAccessorR4_getCode_1_SBTest {

    @Test
    public void testGetCode() throws Exception {
        IAccessorCache accessorCache = Mockito.mock(IAccessorCache.class);

        Class<?> componentType = componentType();
        Method hasCode = findNoArgMethod(componentType, "hasCode");
        Method componentGetCode = findNoArgMethod(componentType, "getCode");
        Method accessorGetCode = findNoArgMethod(ElementTypeRefComponentAccessorR4.class, "getCode");

        // --- given a type ref component that carries a code -------------------
        Object codedComponent = Mockito.mock(componentType);
        Mockito.when(invoke(hasCode, codedComponent)).thenReturn(true);
        Mockito.when(invoke(componentGetCode, codedComponent)).thenReturn("Patient");

        Object accessor = newAccessor(codedComponent, accessorCache);

        // --- when the code is requested ---------------------------------------
        Optional<String> code = readCode(accessorGetCode, accessor);

        // --- then the code of the component is returned ------------------------
        assertTrue("A code should be returned when the component has one.", code.isPresent());
        assertEquals("Patient", code.get());
        assertThat(code, Matchers.is(Optional.of("Patient")));

        Mockito.verify(codedComponent);
        invoke(componentGetCode, codedComponent);

        // --- given a type ref component without a code -------------------------
        Object emptyComponent = Mockito.mock(componentType);
        Mockito.when(invoke(hasCode, emptyComponent)).thenReturn(false);

        Object emptyAccessor = newAccessor(emptyComponent, accessorCache);

        // --- when the code is requested ----------------------------------------
        Optional<String> emptyCode = readCode(accessorGetCode, emptyAccessor);

        // --- then an empty optional is returned --------------------------------
        assertFalse("No code should be returned when the component has none.", emptyCode.isPresent());
        assertThat(emptyCode, Matchers.is(Optional.<String>empty()));

        Mockito.verify(emptyComponent, Mockito.never());
        invoke(componentGetCode, emptyComponent);
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> readCode(Method accessorGetCode, Object accessor) throws Exception {
        return (Optional<String>) invoke(accessorGetCode, accessor);
    }

    /** Resolves the type of the type-ref-component from the constructor of the accessor. */
    private static Class<?> componentType() {
        for (Constructor<?> constructor : ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && !IAccessorCache.class.isAssignableFrom(parameterTypes[0])
                    && IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                return parameterTypes[0];
            }
        }
        throw new IllegalStateException("Could not determine the component type of "
                + ElementTypeRefComponentAccessorR4.class.getName());
    }

    private static Object newAccessor(Object component, IAccessorCache cache) throws Exception {
        for (Constructor<?> constructor : ElementTypeRefComponentAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 2
                    && parameterTypes[0].isInstance(component)
                    && IAccessorCache.class.isAssignableFrom(parameterTypes[1])) {
                constructor.setAccessible(true);
                return constructor.newInstance(component, cache);
            }
        }
        throw new IllegalStateException("Could not instantiate " + ElementTypeRefComponentAccessorR4.class.getName());
    }

    private static Method findNoArgMethod(Class<?> type, String name) throws NoSuchMethodException {
        Deque<Class<?>> pending = new ArrayDeque<>();
        Set<Class<?>> visited = new HashSet<>();
        pending.add(type);
        while (!pending.isEmpty()) {
            Class<?> current = pending.remove();
            if (!visited.add(current)) {
                continue;
            }
            try {
                Method method = current.getDeclaredMethod(name);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                // keep searching the type hierarchy
            }
            Collections.addAll(pending, current.getInterfaces());
            if (current.getSuperclass() != null) {
                pending.add(current.getSuperclass());
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + name + "()");
    }

    private static Object invoke(Method method, Object target) throws Exception {
        try {
            return method.invoke(target);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw e;
        }
    }
}
