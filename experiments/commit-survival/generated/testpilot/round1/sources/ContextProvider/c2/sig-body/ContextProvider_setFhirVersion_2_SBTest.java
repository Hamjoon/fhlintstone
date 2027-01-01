// Use this package and copy the imports your test needs.
package de.fhlintstone.process;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

// de.fhlintstone.process.ContextProvider
// public void setFhirVersion(FhirVersionEnum fhirVersion) throws IllegalStateException
public class ContextProvider_setFhirVersion_2_SBTest {

    @Test
    public void testSetFhirVersion() throws Exception {
        // locate the method under test (its parameter is the FHIR version enum)
        Method setFhirVersion = findSetFhirVersion();
        assertNotNull("ContextProvider must declare setFhirVersion(FhirVersionEnum)", setFhirVersion);

        Class<?> versionType = setFhirVersion.getParameterTypes()[0];
        assertTrue("setFhirVersion must take an enum as its only parameter", versionType.isEnum());
        Object[] versions = versionType.getEnumConstants();
        assertTrue("the version enum must define at least one constant", versions.length > 0);

        Object provider = newContextProvider();
        assertTrue("a ContextProvider instance is required", provider instanceof ContextProvider);

        Field fhirVersion = findField(provider.getClass(), "fhirVersion");
        Field fhirContext = findField(provider.getClass(), "fhirContext");
        assertNotNull("ContextProvider must keep track of the current FHIR version", fhirVersion);
        assertNotNull("ContextProvider must keep track of the current FHIR context", fhirContext);
        fhirVersion.setAccessible(true);
        fhirContext.setAccessible(true);

        // 1) no context has been instantiated yet, therefore the version can be assigned
        fhirContext.set(provider, Optional.empty());
        fhirVersion.set(provider, Optional.empty());

        setFhirVersion.invoke(provider, versions[0]);
        assertEquals(Optional.of(versions[0]), fhirVersion.get(provider));

        // 2) assigning the very same version again is still allowed
        setFhirVersion.invoke(provider, versions[0]);
        assertEquals(Optional.of(versions[0]), fhirVersion.get(provider));

        // 3) as soon as a context exists the FHIR version is frozen
        Object context = createContextInstance(fhirContext);
        if (context != null && versions.length > 1) {
            fhirContext.set(provider, Optional.of(context));

            try {
                setFhirVersion.invoke(provider, versions[1]);
                fail("changing the FHIR version after context instantiation must be rejected");
            } catch (InvocationTargetException expected) {
                Throwable cause = expected.getCause();
                assertTrue("expected an IllegalStateException but got " + cause,
                        cause instanceof IllegalStateException);
                assertTrue("unexpected message: " + cause.getMessage(),
                        String.valueOf(cause.getMessage()).contains("FHIR version"));
            }

            // the version which is already in place is still accepted
            setFhirVersion.invoke(provider, versions[0]);
            assertEquals(Optional.of(versions[0]), fhirVersion.get(provider));
        }
    }

    private static Method findSetFhirVersion() {
        for (Class<?> current = ContextProvider.class;
             current != null && current != Object.class;
             current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (matchesSetFhirVersion(method)) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        for (Method method : ContextProvider.class.getMethods()) {
            if (matchesSetFhirVersion(method)) {
                method.setAccessible(true);
                return method;
            }
        }
        return null;
    }

    private static boolean matchesSetFhirVersion(Method method) {
        return "setFhirVersion".equals(method.getName())
                && method.getParameterCount() == 1
                && method.getParameterTypes()[0].isEnum();
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // keep looking in the super classes
            }
        }
        return null;
    }

    private static Object newContextProvider() throws Exception {
        List<Constructor<?>> constructors = new ArrayList<>();
        for (Constructor<?> constructor : ContextProvider.class.getDeclaredConstructors()) {
            constructors.add(constructor);
        }
        Collections.sort(constructors, new Comparator<Constructor<?>>() {
            @Override
            public int compare(Constructor<?> left, Constructor<?> right) {
                return Integer.compare(left.getParameterCount(), right.getParameterCount());
            }
        });

        for (Constructor<?> constructor : constructors) {
            constructor.setAccessible(true);
            try {
                return constructor.newInstance(defaultArguments(constructor.getParameterTypes()));
            } catch (Throwable ignored) {
                // try the next constructor
            }
        }
        return Mockito.mock(ContextProvider.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object[] defaultArguments(Class<?>[] parameterTypes) {
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = defaultValue(parameterTypes[i]);
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return Byte.valueOf((byte) 0);
        }
        if (type == short.class) {
            return Short.valueOf((short) 0);
        }
        if (type == char.class) {
            return Character.valueOf((char) 0);
        }
        if (type == int.class) {
            return Integer.valueOf(0);
        }
        if (type == long.class) {
            return Long.valueOf(0L);
        }
        if (type == float.class) {
            return Float.valueOf(0F);
        }
        if (type == double.class) {
            return Double.valueOf(0D);
        }
        return null;
    }

    /**
     * Creates a placeholder for the FHIR context so that the "context already instantiated"
     * branch of setFhirVersion can be exercised. Returns {@code null} if no placeholder can
     * be created.
     */
    private static Object createContextInstance(Field fhirContextField) {
        Type genericType = fhirContextField.getGenericType();
        if (!(genericType instanceof ParameterizedType)) {
            return null;
        }
        Type elementType = ((ParameterizedType) genericType).getActualTypeArguments()[0];
        if (!(elementType instanceof Class)) {
            return null;
        }
        try {
            return Mockito.mock((Class<?>) elementType);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
