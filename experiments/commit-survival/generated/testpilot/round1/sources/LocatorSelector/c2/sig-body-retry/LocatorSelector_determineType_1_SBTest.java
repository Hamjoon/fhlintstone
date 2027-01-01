package de.fhlintstone.accessors.implementations;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

public class LocatorSelector_determineType_1_SBTest {

    private static final String DETERMINE_TYPE = "determineType";

    @Test
    public void testDetermineType() throws Exception {
        final URI resourceURI = URI.create("Patient/123/_history/1");

        // --- the field that provides the locator doing the real work -------------------
        Field locatorSupplierField = findLocatorSupplierField();
        assertNotNull("LocatorSelector has to hold a locator supplier.", locatorSupplierField);
        locatorSupplierField.setAccessible(true);
        final Class<?> supplierType = locatorSupplierField.getType();

        // --- which locator does that supplier hand out? --------------------------------
        // The plain return type of get() is useless here: generics are erased, so
        // Supplier<Locator>.get() reports java.lang.Object.  Only the *generic* signature
        // still knows about the locator, therefore that one is evaluated.
        Method accessor = null;
        Class<?> locatorType = null;

        for (Method candidate : supplierType.getMethods()) {
            if (candidate.getParameterCount() != 0) {
                continue;
            }
            if (candidate.getDeclaringClass() == Object.class || candidate.isSynthetic()) {
                continue;
            }
            Class<?> returnType = resolveClass(candidate.getGenericReturnType(), 0);
            if (returnType == null || findDetermineType(returnType) == null) {
                continue;
            }
            accessor = candidate;
            locatorType = returnType;
            break;
        }

        if (accessor == null) {
            // fall back on the declared generic type of the field itself
            Class<?> fieldType = resolveClass(locatorSupplierField.getGenericType(), 0);
            if (fieldType != null && findDetermineType(fieldType) != null) {
                locatorType = fieldType;
                accessor = preferredAccessor(supplierType);
            }
        }

        assertNotNull("Could not determine the type of the supplied locator.", locatorType);
        assertNotNull("The locator supplier needs a no-arg accessor method.", accessor);
        quietlyMakeAccessible(accessor);

        // --- the method the locator offers ---------------------------------------------
        final Method determineTypeMethod = findDetermineType(locatorType);
        assertNotNull("The supplied locator has to offer a determineType(..) method.", determineTypeMethod);
        quietlyMakeAccessible(determineTypeMethod);

        // --- a stubbed locator answering with a fixed (optional) type name -------------
        final Object locator = Mockito.mock(locatorType);

        final Object[] arguments = argumentsFor(determineTypeMethod, resourceURI);
        final Object typeName = new Object();               // placeholder for the returned type name
        final Optional<?> expected = Optional.of(typeName);
        Mockito.when(determineTypeMethod.invoke(locator, arguments)).thenReturn(expected);

        // --- the supplier handing that locator out -------------------------------------
        final Object supplier = Mockito.mock(supplierType);
        Mockito.when(accessor.invoke(supplier)).thenReturn(locator);

        // --- the object under test ------------------------------------------------------
        LocatorSelector selector = null;
        for (Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(supplier)) {
                try {
                    constructor.setAccessible(true);
                    selector = (LocatorSelector) constructor.newInstance(supplier);
                    break;
                } catch (ReflectiveOperationException ignored) {
                    // fall through to the mock based variant below
                }
            }
        }
        if (selector == null) {
            selector = Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);
        }
        locatorSupplierField.set(selector, supplier);

        // --- exercise -------------------------------------------------------------------
        final Optional<?> result = selector.determineType(resourceURI);

        assertNotNull("determineType(..) must not return null.", result);
        assertEquals("The result of the supplied locator has to be passed through unchanged.", expected, result);
        assertSame(typeName, result.get());
    }

    // ------------------------------------------------------------------ helpers -------

    private static Field findLocatorSupplierField() {
        Field named = null;
        Field other = null;
        for (Class<?> type = LocatorSelector.class; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (DETERMINATE_TYPE.equals(field.getName()) || "locatorSupplier".equals(field.getName())) {
                    named = field;
                } else if (other == null && isSupplierLike(field.getType())) {
                    other = field;
                }
            }
        }
        return named != null ? named : other;
    }

    private static boolean isSupplierLike(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (method.getParameterCount() == 0 && !method.isSynthetic()
                    && method.getDeclaringClass() != Object.class) {
                return true;
            }
        }
        return false;
    }

    private static Method preferredAccessor(Class<?> supplierType) {
        Method fallback = null;
        for (String name : new String[]{"get", "apply", "call"}) {
            try {
                Method method = supplierType.getMethod(name);
                if (method.getParameterCount() == 0) {
                    return method;
                }
            } catch (NoSuchMethodException ignored) {
                // try the next well known name
            }
        }
        for (Method method : supplierType.getMethods()) {
            if (method.getParameterCount() == 0 && !method.isSynthetic()
                    && method.getDeclaringClass() != Object.class) {
                fallback = method;
                break;
            }
        }
        return fallback;
    }

    private static Method findDetermineType(Class<?> type) {
        Method fallback = null;
        for (Method method : type.getMethods()) {
            if (!DETERMINE_TYPE.equals(method.getName()) || method.isSynthetic()) {
                continue;
            }
            if (Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            if (method.getParameterCount() == 1) {
                return method;
            }
            if (fallback == null) {
                fallback = method;
            }
        }
        return fallback;
    }

    /**
     * Resolves a (possibly generic) type into a usable class.  A depth limit guards
     * against self referencing type variables such as {@code T extends Class<T>}.
     */
    private static Class<?> resolveClass(Type type, int depth) {
        if (type == null || depth > 4) {
            return null;
        }
        if (type instanceof Class) {
            Class<?> candidate = (Class<?>) type;
            return (candidate == Object.class || candidate.isPrimitive()) ? null : candidate;
        }
        if (type instanceof ParameterizedType) {
            for (Type argument : ((ParameterizedType) type).getActualTypeArguments()) {
                Class<?> resolved = resolveClass(argument, depth + 1);
                if (resolved != null) {
                    return resolved;
                }
            }
            return null;
        }
        if (type instanceof WildcardType) {
            for (Type bound : ((WildcardType) type).getUpperBounds()) {
                Class<?> resolved = resolveClass(bound, depth + 1);
                if (resolved != null) {
                    return resolved;
                }
            }
            return null;
        }
        if (type instanceof GenericArrayType) {
            return resolveClass(((GenericArrayType) type).getGenericComponentType(), depth + 1);
        }
        if (type instanceof TypeVariable) {
            for (Type bound : ((TypeVariable<?>) type).getBounds()) {
                Class<?> resolved = resolveClass(bound, depth + 1);
                if (resolved != null) {
                    return resolved;
                }
            }
        }
        return null;
    }

    private static Object[] argumentsFor(Method method, URI resourceURI) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            Class<?> parameterType = parameterTypes[i];
            if (parameterType.isInstance(resourceURI)) {
                arguments[i] = resourceURI;
            } else if (parameterType == String.class || parameterType == CharSequence.class) {
                arguments[i] = resourceURI.toString();
            } else if (parameterType.isPrimitive()) {
                arguments[i] = defaultValue(parameterType);
            } else {
                arguments[i] = null;
            }
        }
        return arguments;
    }

    private static Object defaultValue(Class<?> parameterType) {
        if (parameterType == boolean.class) {
            return Boolean.FALSE;
        }
        if (parameterType == byte.class) {
            return (byte) 0;
        }
        if (parameterType == short.class) {
            return (short) 0;
        }
        if (parameterType == int.class) {
            return 0;
        }
        if (parameterType == long.class) {
            return 0L;
        }
        if (parameterType == float.class) {
            return 0.0f;
        }
        if (parameterType == double.class) {
            return 0.0d;
        }
        if (parameterType == char.class) {
            return (char) 0;
        }
        return null;
    }

    private static void quietlyMakeAccessible(Method method) {
        try {
            method.setAccessible(true);
        } catch (RuntimeException ignored) {
            // not every method can be opened up - the test does not depend on it
        }
    }
}
