package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public boolean isDerivedFromPrimitiveType(TypeName type)
public class LocatorSelector_isDerivedFromPrimitiveType_12_STest {

    private static final String[] FACTORY_METHOD_NAMES =
            {"of", "from", "fromName", "forName", "valueOf", "parse", "create", "typeName"};
    private static final String[] SETTER_METHOD_NAMES =
            {"setName", "setValue", "setTypeName", "withName", "withValue"};

    @Test
    public void testIsDerivedFromPrimitiveType() throws Throwable {
        // given
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        Method method = findMethod(LocatorSelector.class, "isDerivedFromPrimitiveType");
        Class<?>[] parameterTypes = method.getParameterTypes();
        if (parameterTypes.length != 1) {
            throw new AssertionError(
                    "isDerivedFromPrimitiveType is expected to take exactly one argument but takes "
                            + parameterTypes.length + ".");
        }
        Class<?> typeNameClass = parameterTypes[0];

        Object primitiveTypeName = createTypeName(typeNameClass, "string");
        Object complexTypeName = createTypeName(typeNameClass, "Patient");

        // when / then
        assertTrue("A primitive type must be reported as derived from a primitive type.",
                invoke(method, locatorSelector, primitiveTypeName));

        assertFalse("A complex (non primitive) type must not be reported as derived from a primitive type.",
                invoke(method, locatorSelector, complexTypeName));
    }

    private static Method findMethod(Class<?> type, String name) {
        Method fallback = null;
        for (Method candidate : type.getMethods()) {
            if (!candidate.getName().equals(name)) {
                continue;
            }
            if (candidate.getParameterTypes().length == 1) {
                return candidate;
            }
            if (fallback == null) {
                fallback = candidate;
            }
        }
        if (fallback == null) {
            throw new AssertionError("No method '" + name + "' found on " + type.getName() + ".");
        }
        return fallback;
    }

    private static boolean invoke(Method method, Object target, Object argument) throws Throwable {
        try {
            Object result = method.invoke(target, argument);
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
            throw new AssertionError("Unexpected result of " + method.getName() + ": " + result);
        } catch (InvocationTargetException e) {
            throw (e.getCause() != null) ? e.getCause() : e;
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Creates an instance of the given type name class that represents the given type name,
     * independent of the package the type name class is located in.
     */
    private static Object createTypeName(Class<?> type, String name) {
        if (type.isEnum()) {
            try {
                return createEnumValue(type, name);
            } catch (RuntimeException ignored) {
                // not a constant of that enum - try the other strategies below
            }
        }

        for (String factoryName : FACTORY_METHOD_NAMES) {
            try {
                Method factory = type.getMethod(factoryName, String.class);
                if (Modifier.isStatic(factory.getModifiers())) {
                    return factory.invoke(null, name);
                }
            } catch (Exception ignored) {
                // try the next candidate
            }
        }

        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == String.class) {
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(name);
                } catch (Exception ignored) {
                    // try the next candidate
                }
            }
        }

        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            Object instance = constructor.newInstance();
            for (String setterName : SETTER_METHOD_NAMES) {
                try {
                    Method setter = type.getMethod(setterName, String.class);
                    setter.invoke(instance, name);
                    break;
                } catch (Exception ignored) {
                    // try the next candidate
                }
            }
            return instance;
        } catch (Exception ignored) {
            // fall through to the stub below
        }

        return createStub(type, name);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object createEnumValue(Class<?> type, String name) {
        return Enum.valueOf((Class) type, name);
    }

    @SuppressWarnings("unchecked")
    private static Object createStub(Class<?> type, final String name) {
        Class<Object> stubbableType = (Class<Object>) type;
        return Mockito.mock(stubbableType, invocation -> {
            Class<?> returnType = invocation.getMethod().getReturnType();
            if (returnType == String.class) {
                return name;
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == int.class || returnType == Integer.class) {
                return 0;
            }
            if (returnType == long.class || returnType == Long.class) {
                return 0L;
            }
            return null;
        });
    }
}
