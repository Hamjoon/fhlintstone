// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public boolean isDerivedFromPrimitiveType(TypeName type)
public class LocatorSelector_isDerivedFromPrimitiveType_12_STest {

    /**
     * Locates {@code LocatorSelector#isDerivedFromPrimitiveType(TypeName)} reflectively, so that the
     * test does not depend on the (here statically unknown) declaration site of the {@code TypeName}
     * type - only on the signature of the method under test.
     */
    private static Method locateIsDerivedFromPrimitiveType() {
        List<Method> candidates = new ArrayList<>();
        collectCandidates(candidates, LocatorSelector.class.getMethods());
        collectCandidates(candidates, LocatorSelector.class.getDeclaredMethods());

        for (Method candidate : candidates) {
            if ("isDerivedFromPrimitiveType".equals(candidate.getName())
                    && candidate.getParameterCount() == 1
                    && !candidate.getParameterTypes()[0].isPrimitive()) {
                try {
                    candidate.setAccessible(true);
                } catch (RuntimeException ignored) {
                    // accessibility is best effort only
                }
                return candidate;
            }
        }
        throw new AssertionError("LocatorSelector#isDerivedFromPrimitiveType(TypeName) not found.");
    }

    private static void collectCandidates(List<Method> target, Method[] methods) {
        for (Method method : methods) {
            if ("isDerivedFromPrimitiveType".equals(method.getName())
                    && method.getParameterCount() == 1) {
                target.add(method);
            }
        }
    }

    /**
     * Creates a type name instance that cannot be resolved to a primitive datatype definition.
     */
    private static Object createUnresolvableTypeName(Class<?> typeNameType) {
        if (typeNameType.isEnum()) {
            Object[] constants = typeNameType.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }

        if (typeNameType.isInterface()) {
            return Mockito.mock(typeNameType);
        }

        if (!Modifier.isFinal(typeNameType.getModifiers())) {
            try {
                return Mockito.mock(typeNameType);
            } catch (Throwable ignored) {
                // fall back to real instantiation below
            }
        }

        for (Constructor<?> constructor : typeNameType.getDeclaredConstructors()) {
            try {
                constructor.setAccessible(true);
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] arguments = new Object[parameterTypes.length];
                for (int i = 0; i < parameterTypes.length; i++) {
                    arguments[i] = defaultValueOf(parameterTypes[i]);
                }
                return constructor.newInstance(arguments);
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }

        throw new AssertionError("Unable to create an instance of " + typeNameType.getName());
    }

    private static Object defaultValueOf(Class<?> type) {
        if (!type.isPrimitive()) {
            if (type == String.class) {
                return "";
            }
            if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                return (constants != null && constants.length > 0) ? constants[0] : null;
            }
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

    private static boolean invokeMethod(LocatorSelector selector, Method method, Object argument)
            throws UnsupportedFHIRVersionException {
        try {
            return (Boolean) method.invoke(selector, argument);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof UnsupportedFHIRVersionException) {
                throw (UnsupportedFHIRVersionException) cause;
            }
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new IllegalStateException("Unexpected exception thrown by " + method, cause);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Method " + method + " is not accessible.", e);
        }
    }

    @Test
    public void testIsDerivedFromPrimitiveType() throws UnsupportedFHIRVersionException {
        // The selector is built on top of a (mocked) context provider, so no real
        // FHIR structure definitions are available inside this unit test.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector selector = new LocatorSelector(contextProvider);

        // A type name that cannot be resolved to a primitive datatype definition.
        Method method = locateIsDerivedFromPrimitiveType();
        Object unresolvedTypeName = createUnresolvableTypeName(method.getParameterTypes()[0]);

        boolean derivedFromPrimitiveType = invokeMethod(selector, method, unresolvedTypeName);

        assertThat("A type name that does not resolve to a primitive datatype "
                        + "definition must not be reported as derived from a primitive type.",
                derivedFromPrimitiveType, Matchers.is(false));

        // The evaluation must be deterministic for the very same type name.
        assertThat("The evaluation of a type name must be stable for repeated calls.",
                invokeMethod(selector, method, unresolvedTypeName),
                Matchers.is(derivedFromPrimitiveType));
    }
}
