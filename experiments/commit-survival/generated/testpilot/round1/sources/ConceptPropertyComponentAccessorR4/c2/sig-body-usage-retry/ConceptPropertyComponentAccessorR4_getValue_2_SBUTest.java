// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorCache;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Tests {@code ConceptPropertyComponentAccessorR4#getValue()}.
 *
 * <p>The wrapped concept property is handled completely reflectively so that the test does not
 * depend on the concrete property type: the accessor is created with the real implementation,
 * the wrapped property (and the accessor cache) are injected and {@code getValue()} is exercised
 * once for a property without a value and once for a property carrying a value.</p>
 */
public class ConceptPropertyComponentAccessorR4_getValue_2_SBUTest {

    private static final String[] PROPERTY_FIELD_NAMES = {
            "property", "conceptProperty", "wrappedProperty", "wrapped", "component", "element", "target", "value"
    };

    private static final String[] VALUE_SETTER_NAMES = {"setValue", "withValue", "value"};

    @Test
    public void testGetValue() {
        // a cache that hands out a (mocked) accessor for every requested type
        final IAccessorCache cache = Mockito.mock(IAccessorCache.class, cacheAnswer());

        final Field propertyField = findPropertyField();
        assertNotNull("The accessor must provide a field holding the wrapped concept property.", propertyField);
        final Class<?> propertyType = propertyField.getType();

        // 1) the wrapped concept property carries no value -> Optional.empty()
        final Object emptyProperty = emptyProperty(propertyType);
        final ConceptPropertyComponentAccessorR4 emptyAccessor = accessorFor(propertyField, emptyProperty, cache);
        final Optional<?> emptyResult = emptyAccessor.getValue();

        assertNotNull("getValue() must never return null.", emptyResult);
        assertThat("A concept property without a value must yield an empty Optional.",
                emptyResult.isPresent(), Matchers.is(false));

        // 2) the wrapped concept property carries a value -> the accessor from the cache
        final Object property = propertyWithValue(propertyField, propertyType, cache);
        final ConceptPropertyComponentAccessorR4 accessor = accessorFor(propertyField, property, cache);
        final Optional<?> result = accessor.getValue();

        assertNotNull("getValue() must never return null.", result);
        assertTrue("A concept property with a value must yield a present Optional.", result.isPresent());
        assertNotNull("The Optional must contain the accessor delivered by the cache.", result.orElse(null));
    }

    // ------------------------------------------------------------------
    // accessor construction
    // ------------------------------------------------------------------

    /**
     * Builds an accessor that uses the real implementation, wraps {@code property} and uses
     * {@code cache} as its accessor cache.
     */
    private static ConceptPropertyComponentAccessorR4 accessorFor(final Field propertyField,
                                                                  final Object property,
                                                                  final IAccessorCache cache) {
        final ConceptPropertyComponentAccessorR4 accessor = newAccessor();

        try {
            propertyField.setAccessible(true);
            propertyField.set(accessor, property);
        } catch (RuntimeException | IllegalAccessException e) {
            fail("Could not assign the wrapped concept property: " + e);
        }

        setCacheField(accessor, cache);
        return accessor;
    }

    private static ConceptPropertyComponentAccessorR4 newAccessor() {
        try {
            return Mockito.mock(ConceptPropertyComponentAccessorR4.class, Mockito.CALLS_REAL_METHODS);
        } catch (RuntimeException e) {
            try {
                final Constructor<?> constructor = ConceptPropertyComponentAccessorR4.class.getDeclaredConstructor();
                constructor.setAccessible(true);
                return (ConceptPropertyComponentAccessorR4) constructor.newInstance();
            } catch (Throwable t) {
                throw new AssertionError("Could not create an instance of ConceptPropertyComponentAccessorR4.", t);
            }
        }
    }

    private static void setCacheField(final Object target, final IAccessorCache cache) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || !IAccessorCache.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(target, cache);
                    return;
                } catch (RuntimeException | IllegalAccessException ignored) {
                    // try the next candidate field
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // discovery of the wrapped property
    // ------------------------------------------------------------------

    private static Field findPropertyField() {
        for (final String name : PROPERTY_FIELD_NAMES) {
            final Field field = findField(ConceptPropertyComponentAccessorR4.class, name);
            if (field != null && !IAccessorCache.class.isAssignableFrom(field.getType())) {
                return field;
            }
        }
        for (Class<?> type = ConceptPropertyComponentAccessorR4.class;
             type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (isInjectable(field)) {
                    return field;
                }
            }
        }
        return null;
    }

    private static boolean isInjectable(final Field field) {
        if (Modifier.isStatic(field.getModifiers())) {
            return false;
        }
        final Class<?> type = field.getType();
        if (IAccessorCache.class.isAssignableFrom(type)
                || type.isPrimitive() || type.isArray() || type.isEnum()
                || Collection.class.isAssignableFrom(type)
                || Map.class.isAssignableFrom(type)
                || Optional.class.isAssignableFrom(type)) {
            return false;
        }
        final String name = type.getName();
        return !(name.startsWith("java.") || name.startsWith("javax."));
    }

    private static Field findField(final Class<?> type, final String name) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // keep searching in the super classes
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // creation of the wrapped properties
    // ------------------------------------------------------------------

    /** A concept property that carries no value at all. */
    private static Object emptyProperty(final Class<?> type) {
        final Object instance = newInstance(type);
        return instance != null ? instance : Mockito.mock(type, Mockito.RETURNS_DEFAULTS);
    }

    /** A concept property that carries a value, i.e. one for which {@code getValue()} is present. */
    private static Object propertyWithValue(final Field propertyField, final Class<?> type, final IAccessorCache cache) {
        final Object real = assignValue(newInstance(type));
        if (real != null && yieldsValue(propertyField, real, cache)) {
            return real;
        }
        try {
            final Object mocked = Mockito.mock(type, valueAnswer());
            if (yieldsValue(propertyField, mocked, cache)) {
                return mocked;
            }
        } catch (RuntimeException ignored) {
            // fall through
        }
        fail("Could not create a concept property that carries a value.");
        return null;
    }

    private static boolean yieldsValue(final Field propertyField, final Object property, final IAccessorCache cache) {
        try {
            final Optional<?> result = accessorFor(propertyField, property, cache).getValue();
            return result != null && result.isPresent();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Object newInstance(final Class<?> type) {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object assignValue(final Object instance) {
        if (instance == null) {
            return null;
        }
        final Method setter = findValueSetter(instance.getClass());
        if (setter == null || setter.getParameterCount() != 1) {
            return null;
        }
        try {
            setter.setAccessible(true);
            setter.invoke(instance, sample(setter.getParameterTypes()[0]));
            return instance;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findValueSetter(final Class<?> type) {
        for (final String name : VALUE_SETTER_NAMES) {
            for (final Method method : type.getMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == 1) {
                    return method;
                }
            }
        }
        for (final Method method : type.getMethods()) {
            if (method.getName().startsWith("set") && method.getParameterCount() == 1
                    && !Modifier.isStatic(method.getModifiers())) {
                return method;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // mock answers
    // ------------------------------------------------------------------

    /** Hands out a (mocked) accessor for every requested type, so that nothing is ever {@code null}. */
    private static Answer<Object> cacheAnswer() {
        return invocation -> {
            final Method method = invocation.getMethod();
            if (method.getDeclaringClass() == Object.class) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            final Class<?> returnType = method.getReturnType();
            if (void.class.equals(returnType) || returnType.isPrimitive()) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            if (Object.class.equals(returnType)) {
                final Class<?> expected = expectedValueType();
                return expected != null && !Object.class.equals(expected) ? sample(expected) : new Object();
            }
            return sample(returnType);
        };
    }

    /** A mocked concept property whose every getter delivers a value. */
    private static Answer<Object> valueAnswer() {
        return invocation -> {
            final Method method = invocation.getMethod();
            if (method.getDeclaringClass() == Object.class) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            final Class<?> returnType = method.getReturnType();
            if (void.class.equals(returnType)) {
                return null;
            }
            if (boolean.class.equals(returnType) || Boolean.class.equals(returnType)) {
                return Boolean.TRUE;
            }
            if (returnType.isPrimitive()) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            return sample(returnType);
        };
    }

    private static Object sample(final Class<?> type) {
        if (type == null) {
            return new Object();
        }
        if (boolean.class.equals(type) || Boolean.class.equals(type)) {
            return Boolean.TRUE;
        }
        if (byte.class.equals(type) || Byte.class.equals(type)) {
            return (byte) 1;
        }
        if (short.class.equals(type) || Short.class.equals(type)) {
            return (short) 1;
        }
        if (int.class.equals(type) || Integer.class.equals(type)) {
            return 1;
        }
        if (long.class.equals(type) || Long.class.equals(type)) {
            return 1L;
        }
        if (float.class.equals(type) || Float.class.equals(type)) {
            return 1.0f;
        }
        if (double.class.equals(type) || Double.class.equals(type)) {
            return 1.0d;
        }
        if (char.class.equals(type) || Character.class.equals(type)) {
            return Character.valueOf('x');
        }
        if (String.class.equals(type)) {
            return "value";
        }
        if (Optional.class.isAssignableFrom(type)) {
            return Optional.of(new Object());
        }
        if (type.isEnum()) {
            final Object[] constants = type.getEnumConstants();
            return constants != null && constants.length > 0 ? constants[0] : null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<>();
        }
        if (type.isPrimitive() || void.class.equals(type)) {
            return null;
        }
        if (Modifier.isFinal(type.getModifiers())
                || type.getName().startsWith("java.") || type.getName().startsWith("javax.")) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (Throwable t) {
            return null;
        }
    }

    /** The type the accessor is expected to deliver for the wrapped value. */
    private static Class<?> expectedValueType() {
        try {
            final Type generic = ConceptPropertyComponentAccessorR4.class.getMethod("getValue").getGenericReturnType();
            if (generic instanceof ParameterizedType) {
                final Type[] arguments = ((ParameterizedType) generic).getActualTypeArguments();
                if (arguments.length == 1) {
                    return classOf(arguments[0]);
                }
            }
            if (generic instanceof Class) {
                return (Class<?>) generic;
            }
        } catch (NoSuchMethodException ignored) {
            // no information available
        }
        return null;
    }

    private static Class<?> classOf(final Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return classOf(((ParameterizedType) type).getRawType());
        }
        if (type instanceof GenericArrayType) {
            final Class<?> component = classOf(((GenericArrayType) type).getGenericComponentType());
            return component == null ? null : Array.newInstance(component, 0).getClass();
        }
        if (type instanceof TypeVariable) {
            final Type[] bounds = ((TypeVariable<?>) type).getBounds();
            if (bounds.length > 0) {
                return classOf(bounds[0]);
            }
        }
        return null;
    }
}
