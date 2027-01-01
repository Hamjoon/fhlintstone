package de.fhlintstone.accessors.model;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Tests {@link PrimitiveTypeAccessorR4#getStringifiedValue()}.
 *
 * <p>The constructor of {@code PrimitiveTypeAccessorR4} does not accept a plain
 * {@link Integer} but an instance of the accessor's own primitive type parameter, therefore the
 * test value is wrapped reflectively instead of being handed over directly.</p>
 */
public class PrimitiveTypeAccessorR4_getStringifiedValue_2_STest {

    private static final Integer PRIMITIVE_VALUE = Integer.valueOf(42);

    @Test
    public void testGetStringifiedValue() throws Exception {
        // given: the type of the second constructor parameter of the accessor
        Class<?> primitiveTypeClass = primitiveTypeParameter();

        // given: an instance of that type carrying a supported primitive value (an Integer)
        Object primitiveType = createPrimitiveType(primitiveTypeClass, PRIMITIVE_VALUE);
        assertNotNull("Could not create an instance of " + primitiveTypeClass.getName(), primitiveType);

        // given: an accessor for a supported primitive type
        IAccessorCache cache = Mockito.mock(IAccessorCache.class,
                new ValueAnswer(PRIMITIVE_VALUE, primitiveType));
        PrimitiveTypeAccessorR4 accessor = newAccessor(cache, primitiveType);

        // when: the value is stringified
        Optional<?> result = accessor.getStringifiedValue();

        // then: a StringifiedValue is returned and it carries the original value
        assertThat("getStringifiedValue() must never return null", result, Matchers.notNullValue());
        assertTrue("the returned Optional must be present for a supported primitive type",
                result.isPresent());
        assertThat("the StringifiedValue must contain the stringified primitive value",
                textualRepresentation(result.get()), Matchers.containsString("42"));
    }

    // ------------------------------------------------------------------ helpers

    /**
     * @return the type of the value parameter of the {@code (IAccessorCache, ...)} constructor.
     */
    private static Class<?> primitiveTypeParameter() {
        for (Constructor<?> constructor : constructorsOf(PrimitiveTypeAccessorR4.class)) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 2 && IAccessorCache.class.isAssignableFrom(parameters[0])) {
                return parameters[1];
            }
        }
        throw new IllegalStateException(
                "PrimitiveTypeAccessorR4 exposes no (IAccessorCache, ...) constructor");
    }

    private static PrimitiveTypeAccessorR4 newAccessor(IAccessorCache cache, Object primitiveType)
            throws Exception {
        for (Constructor<?> constructor : constructorsOf(PrimitiveTypeAccessorR4.class)) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 2
                    && IAccessorCache.class.isAssignableFrom(parameters[0])
                    && accepts(parameters[1], primitiveType)) {
                try {
                    constructor.setAccessible(true);
                    return (PrimitiveTypeAccessorR4) constructor.newInstance(cache, primitiveType);
                } catch (InvocationTargetException e) {
                    throw rethrow(e);
                }
            }
        }
        throw new IllegalStateException("Could not instantiate PrimitiveTypeAccessorR4");
    }

    /** Builds an instance of {@code type} that represents {@code value}. */
    private static Object createPrimitiveType(Class<?> type, Object value) throws Exception {
        Object instance = fromEnumConstant(type, value);
        if (instance != null) {
            return instance;
        }
        instance = fromStaticFactory(type, value);
        if (instance != null) {
            return instance;
        }
        instance = fromConstructor(type, value);
        if (instance != null) {
            return instance;
        }
        return fromImplementationInPackage(type, value);
    }

    private static Object fromEnumConstant(Class<?> type, Object value) {
        if (!type.isEnum()) {
            return null;
        }
        Object[] constants = type.getEnumConstants();
        if (constants == null || constants.length == 0) {
            return null;
        }
        String wanted = value.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        for (Object constant : constants) {
            String name = ((Enum<?>) constant).name().toLowerCase(Locale.ROOT);
            if (name.equals(wanted) || name.contains(wanted) || wanted.contains(name)) {
                return constant;
            }
        }
        return constants[0];
    }

    private static Object fromStaticFactory(Class<?> type, Object value) throws Exception {
        for (Method method : type.getMethods()) {
            if (method.getDeclaringClass() == Object.class
                    || !Modifier.isStatic(method.getModifiers())
                    || !type.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length == 1 && accepts(parameters[0], value)) {
                try {
                    return method.invoke(null, value);
                } catch (InvocationTargetException ignored) {
                    // try the next candidate
                } catch (IllegalAccessException ignored) {
                    // try the next candidate
                }
            }
        }
        return null;
    }

    private static Object fromConstructor(Class<?> type, Object value) throws Exception {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        for (Constructor<?> constructor : constructorsOf(type)) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && accepts(parameters[0], value)) {
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(value);
                } catch (InvocationTargetException ignored) {
                    // try the next candidate
                } catch (IllegalAccessException ignored) {
                    // try the next candidate
                }
            }
        }
        return null;
    }

    private static Object fromImplementationInPackage(Class<?> type, Object value) throws Exception {
        for (Class<?> candidate : implementationsOf(type)) {
            for (Constructor<?> constructor : constructorsOf(candidate)) {
                Class<?>[] parameters = constructor.getParameterTypes();
                if (parameters.length == 1 && accepts(parameters[0], value)) {
                    try {
                        constructor.setAccessible(true);
                        return constructor.newInstance(value);
                    } catch (InvocationTargetException ignored) {
                        // try the next candidate
                    } catch (IllegalAccessException ignored) {
                        // try the next candidate
                    }
                }
            }
        }
        return null;
    }

    private static List<Class<?>> implementationsOf(Class<?> type) {
        List<Class<?>> result = new ArrayList<Class<?>>();
        Package packaze = type.getPackage();
        if (packaze == null) {
            return result;
        }
        String packageName = packaze.getName();
        try {
            ClassLoader loader = type.getClassLoader();
            if (loader == null) {
                loader = ClassLoader.getSystemClassLoader();
            }
            Enumeration<URL> resources = loader.getResources(packageName.replace('.', '/'));
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                if (!"file".equalsIgnoreCase(url.getProtocol())) {
                    continue;
                }
                File[] files = new File(url.toURI()).listFiles();
                if (files == null) {
                    continue;
                }
                for (File file : files) {
                    String fileName = file.getName();
                    if (!fileName.endsWith(".class")) {
                        continue;
                    }
                    String className = packageName + "."
                            + fileName.substring(0, fileName.length() - ".class".length());
                    try {
                        Class<?> clazz = Class.forName(className, false, loader);
                        if (type.isAssignableFrom(clazz) && !type.equals(clazz)
                                && !clazz.isInterface()
                                && !Modifier.isAbstract(clazz.getModifiers())) {
                            result.add(clazz);
                        }
                    } catch (Throwable ignored) {
                        // not loadable, skip it
                    }
                }
            }
        } catch (Exception ignored) {
            // scanning is best effort
        }
        return result;
    }

    private static List<Constructor<?>> constructorsOf(Class<?> type) {
        Set<Constructor<?>> constructors = new LinkedHashSet<Constructor<?>>();
        Collections.addAll(constructors, type.getDeclaredConstructors());
        Collections.addAll(constructors, type.getConstructors());
        return new ArrayList<Constructor<?>>(constructors);
    }

    private static boolean accepts(Class<?> parameterType, Object value) {
        if (parameterType.isInstance(value)) {
            return true;
        }
        if (parameterType == int.class) {
            return value instanceof Integer;
        }
        if (parameterType == long.class) {
            return value instanceof Long;
        }
        if (parameterType == double.class) {
            return value instanceof Double;
        }
        if (parameterType == float.class) {
            return value instanceof Float;
        }
        if (parameterType == boolean.class) {
            return value instanceof Boolean;
        }
        if (parameterType == short.class) {
            return value instanceof Short;
        }
        if (parameterType == byte.class) {
            return value instanceof Byte;
        }
        return parameterType == char.class && value instanceof Character;
    }

    private static Exception rethrow(InvocationTargetException e) {
        Throwable cause = e.getCause();
        if (cause instanceof Exception) {
            return (Exception) cause;
        }
        return new RuntimeException(cause == null ? e : cause);
    }

    /**
     * Textual representation of the returned {@code StringifiedValue}; falls back to a no-arg
     * accessor method if the class does not override {@link Object#toString()}.
     */
    private static String textualRepresentation(Object value) {
        String representation = String.valueOf(value);
        if (representation.contains("42") || representation.indexOf('@') < 0) {
            return representation;
        }
        for (Method method : value.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0
                    || method.getReturnType() == void.class
                    || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            String name = method.getName().toLowerCase(Locale.ROOT);
            if (!name.contains("value") && !name.contains("string") && !name.contains("text")) {
                continue;
            }
            try {
                Object carried = method.invoke(value);
                if (carried != null) {
                    return String.valueOf(carried);
                }
            } catch (Exception ignored) {
                // try the next candidate
            }
        }
        return representation;
    }

    /** Cache mock that hands the tested value back whenever the accessor asks for it. */
    private static final class ValueAnswer implements Answer<Object> {

        private final Object value;
        private final Object primitiveType;

        private ValueAnswer(Object value, Object primitiveType) {
            this.value = value;
            this.primitiveType = primitiveType;
        }

        @Override
        public Object answer(InvocationOnMock invocation) {
            Class<?> returnType = invocation.getMethod().getReturnType();
            if (returnType == void.class) {
                return null;
            }
            if (returnType == Optional.class) {
                return Optional.of(value);
            }
            if (returnType == boolean.class || returnType == Boolean.class) {
                return Boolean.FALSE;
            }
            if (returnType == String.class) {
                return String.valueOf(value);
            }
            if (returnType == int.class || returnType == Integer.class) {
                return value instanceof Integer ? value : Integer.valueOf(0);
            }
            if (returnType == long.class || returnType == Long.class) {
                return value instanceof Long ? value : Long.valueOf(0L);
            }
            if (returnType == double.class || returnType == Double.class) {
                return value instanceof Double ? value : Double.valueOf(0D);
            }
            if (primitiveType != null && returnType.isInstance(primitiveType)) {
                return primitiveType;
            }
            if (returnType.isInstance(value)) {
                return value;
            }
            return null;
        }
    }
}
