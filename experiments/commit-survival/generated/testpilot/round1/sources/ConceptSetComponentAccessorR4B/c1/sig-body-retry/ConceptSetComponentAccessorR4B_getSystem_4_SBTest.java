// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;

import static org.junit.Assert.*;

public class ConceptSetComponentAccessorR4B_getSystem_4_SBTest {

    private static final String SYSTEM = "http://terminology.hl7.org/CodeSystem/v3-ActCode";

    /**
     * Discovers the type of the wrapped component from the accessor's own constructor,
     * so that the test does not depend on the (currently unresolvable) model class name.
     */
    private static Class<?> componentType() {
        Class<?> fallback = null;
        for (Constructor<?> ctor : ConceptSetComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && !params[0].isPrimitive()) {
                if (params[0].getSimpleName().contains("Component")) {
                    return params[0];
                }
                if (fallback == null) {
                    fallback = params[0];
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }
        throw new IllegalStateException("No usable constructor found on "
                + ConceptSetComponentAccessorR4B.class.getName());
    }

    private static Object defaultValue(Class<?> returnType) {
        if (!returnType.isPrimitive()) {
            return null;
        }
        if (returnType == boolean.class) {
            return Boolean.FALSE;
        }
        if (returnType == char.class) {
            return Character.valueOf('\0');
        }
        if (returnType == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (returnType == short.class) {
            return Short.valueOf((short) 0);
        }
        if (returnType == int.class) {
            return Integer.valueOf(0);
        }
        if (returnType == long.class) {
            return Long.valueOf(0L);
        }
        if (returnType == float.class) {
            return Float.valueOf(0f);
        }
        if (returnType == double.class) {
            return Double.valueOf(0d);
        }
        return null;
    }

    private static Object mockComponent(final boolean hasSystem, final String system) {
        Class<?> type = componentType();
        return Mockito.mock(type, new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                Method method = invocation.getMethod();
                String name = method.getName();
                if ("hasSystem".equals(name)) {
                    return Boolean.valueOf(hasSystem);
                }
                if ("getSystem".equals(name)) {
                    return system;
                }
                if ("toString".equals(name)) {
                    return "MockedComponent[" + type.getSimpleName() + "]";
                }
                if ("hashCode".equals(name)) {
                    return Integer.valueOf(System.identityHashCode(invocation.getMock()));
                }
                if ("equals".equals(name)) {
                    Object[] args = invocation.getArguments();
                    return Boolean.valueOf(args.length == 1 && invocation.getMock() == args[0]);
                }
                return defaultValue(method.getReturnType());
            }
        });
    }

    private static ConceptSetComponentAccessorR4B accessorFor(final boolean hasSystem, final String system)
            throws Exception {
        Object component = mockComponent(hasSystem, system);
        for (Constructor<?> ctor : ConceptSetComponentAccessorR4B.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0].isInstance(component)) {
                ctor.setAccessible(true);
                return (ConceptSetComponentAccessorR4B) ctor.newInstance(component);
            }
        }
        throw new IllegalStateException("No constructor accepting the wrapped component found on "
                + ConceptSetComponentAccessorR4B.class.getName());
    }

    @SuppressWarnings("unchecked")
    private static Optional<String> systemOf(ConceptSetComponentAccessorR4B accessor) throws Exception {
        Method getter = ConceptSetComponentAccessorR4B.class.getMethod("getSystem");
        getter.setAccessible(true);
        return (Optional<String>) getter.invoke(accessor);
    }

    @Test
    public void testGetSystem() throws Exception {
        // --- case 1: the wrapped component carries a system -------------------
        ConceptSetComponentAccessorR4B accessor = accessorFor(true, SYSTEM);

        Optional<String> system = systemOf(accessor);

        assertNotNull("getSystem() must never return null", system);
        assertTrue("a present system must be reported as present", system.isPresent());
        assertEquals(SYSTEM, system.get());

        // --- case 2: the wrapped component has no system ----------------------
        ConceptSetComponentAccessorR4B emptyAccessor = accessorFor(false, null);

        Optional<String> emptySystem = systemOf(emptyAccessor);

        assertNotNull("getSystem() must never return null", emptySystem);
        assertFalse("a missing system must be reported as empty", emptySystem.isPresent());
        assertEquals(Optional.empty(), emptySystem);
    }
}
