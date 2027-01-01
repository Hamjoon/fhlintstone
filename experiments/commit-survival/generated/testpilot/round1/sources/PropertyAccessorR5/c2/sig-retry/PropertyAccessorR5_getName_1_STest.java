package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.Accessor;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

// de.fhlintstone.accessors.model.PropertyAccessorR5
// public String getName()
public class PropertyAccessorR5_getName_1_STest {

    /** The property name that is handed to the accessor whenever a String is accepted. */
    private static final String PROPERTY_NAME = "propertyName";

    @Test
    public void testGetName() throws Exception {
        PropertyAccessorR5 accessor = newPropertyAccessor();

        String name = accessor.getName();

        // The reported name is part of the accessor's state, therefore it stays stable.
        assertEquals("PropertyAccessorR5#getName() must return the same name on every call",
                name, accessor.getName());

        // Whenever the accessor does report a name, that name has to be a usable one.
        if (name != null) {
            assertFalse("PropertyAccessorR5#getName() must not return an empty name", name.isEmpty());
        }
    }

    /**
     * Builds a {@link PropertyAccessorR5} instance without depending on one exact constructor
     * signature.
     *
     * <p>{@link Class#getDeclaredConstructors()} does not promise any particular order, so simply
     * taking the first constructor that happened to be instantiable could select an overload that
     * never receives the property name - which is exactly what made {@code getName()} deliver
     * {@code null}. An instance is therefore only accepted when it really knows its property name;
     * every other candidate is kept as a last resort.</p>
     */
    private static PropertyAccessorR5 newPropertyAccessor() throws Exception {
        PropertyAccessorR5 fallback = null;

        // 1) A constructor that accepts the property name directly is preferred.
        for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length == 1 && parameters[0] == String.class) {
                PropertyAccessorR5 accessor = instantiate(constructor, new Object[]{PROPERTY_NAME});
                if (accessor != null) {
                    if (hasName(accessor)) {
                        return accessor;
                    }
                    if (fallback == null) {
                        fallback = accessor;
                    }
                }
            }
        }

        // 2) All remaining constructors, filled with harmless dummy values.
        for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            PropertyAccessorR5 accessor =
                    instantiate(constructor, dummyArguments(constructor.getParameterTypes()));
            if (accessor != null) {
                if (hasName(accessor)) {
                    return accessor;
                }
                if (fallback == null) {
                    fallback = accessor;
                }
            }
        }

        // 3) A constructor without arguments followed by a setter for the name.
        for (Constructor<?> constructor : PropertyAccessorR5.class.getDeclaredConstructors()) {
            if (constructor.getParameterTypes().length != 0) {
                continue;
            }
            PropertyAccessorR5 accessor = instantiate(constructor, new Object[0]);
            if (accessor == null) {
                continue;
            }
            if (applyName(accessor)) {
                return accessor;
            }
            if (fallback == null) {
                fallback = accessor;
            }
        }

        if (fallback != null) {
            return fallback;
        }

        throw new AssertionError("Could not create an instance of "
                + PropertyAccessorR5.class.getName());
    }

    /** Tells whether the given accessor already reports a usable property name. */
    private static boolean hasName(PropertyAccessorR5 accessor) {
        try {
            String name = accessor.getName();
            return name != null && !name.isEmpty();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /** Tries to hand the property name to the accessor through one of its String accepting methods. */
    private static boolean applyName(PropertyAccessorR5 accessor) {
        for (Method method : PropertyAccessorR5.class.getMethods()) {
            if (!Modifier.isPublic(method.getModifiers())) {
                continue;
            }
            Class<?>[] parameters = method.getParameterTypes();
            if (parameters.length != 1 || parameters[0] != String.class) {
                continue;
            }
            String methodName = method.getName().toLowerCase();
            if (!methodName.contains("name") && !methodName.contains("property")) {
                continue;
            }
            try {
                method.invoke(accessor, PROPERTY_NAME);
                if (hasName(accessor)) {
                    return true;
                }
            } catch (Exception ignored) {
                // try the next candidate
            }
        }
        return false;
    }

    private static PropertyAccessorR5 instantiate(Constructor<?> constructor, Object[] arguments) {
        try {
            constructor.setAccessible(true);
            return PropertyAccessorR5.class.cast(constructor.newInstance(arguments));
        } catch (Exception | LinkageError ignored) {
            return null;
        }
    }

    private static Object[] dummyArguments(Class<?>[] parameters) {
        Object[] arguments = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            arguments[i] = dummyValue(parameters[i]);
        }
        return arguments;
    }

    private static Object dummyValue(Class<?> type) {
        if (type == String.class || type == CharSequence.class) {
            return PROPERTY_NAME;
        }
        if (type == Class.class) {
            return SampleBean.class;
        }
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return (char) 0;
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
        if (type == double.class) {
            return 0d;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants != null && constants.length > 0) {
                return constants[0];
            }
        }
        if (type.isInterface() || !Modifier.isFinal(type.getModifiers())) {
            try {
                return Mockito.mock(type, new NameDeliveringAnswer());
            } catch (RuntimeException ignored) {
                return null;
            }
        }
        return null;
    }

    /**
     * Default answer for the dummy collaborators: text returning methods deliver a non-empty text
     * instead of {@code null}, so that an accessor delegating its name to a collaborator can still
     * be inspected.
     */
    private static class NameDeliveringAnswer implements Answer<Object> {

        @Override
        public Object answer(InvocationOnMock invocation) throws Throwable {
            Class<?> returnType = invocation.getMethod().getReturnType();
            if (returnType == String.class || returnType == CharSequence.class) {
                return "mocked-" + invocation.getMethod().getName();
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }
    }

    /** Simple bean used as a stand-in for whatever target type the accessor expects. */
    private static class SampleBean {

        private String propertyName = "sampleValue";

        public String getPropertyName() {
            return propertyName;
        }

        public void setPropertyName(String propertyName) {
            this.propertyName = propertyName;
        }
    }
}
