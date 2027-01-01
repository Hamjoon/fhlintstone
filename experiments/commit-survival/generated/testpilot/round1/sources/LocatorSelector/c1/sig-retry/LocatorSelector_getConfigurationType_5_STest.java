package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.hamcrest.MatcherAssert.assertThat;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getConfigurationType()
public class LocatorSelector_getConfigurationType_5_STest {

    @Test
    public void testGetConfigurationType() throws Exception {
        // Arrange: the selector needs a context provider to determine its configuration.
        //
        // A plain Mockito mock answers every Optional returning method of the context
        // provider with Optional.empty() (Mockito's default for Optional). LocatorSelector
        // unwraps that optional while resolving its configuration type, therefore the
        // plain mock made the call fail with
        // "java.util.NoSuchElementException: No value present".
        //
        // The mock is hence equipped with an answer that always delivers a present,
        // stable value instead of an empty optional.
        IContextProvider contextProvider =
                Mockito.mock(IContextProvider.class, new PresentValueAnswer());

        LocatorSelector locatorSelector = new LocatorSelector(contextProvider);

        // Act
        Object configurationType = locatorSelector.getConfigurationType();

        // Assert: a concrete configuration type must be reported (never null) and
        // must be reported consistently on repeated invocations.
        assertThat("LocatorSelector must expose a configuration type",
                configurationType, Matchers.notNullValue());
        assertThat("The configuration type must be reported consistently",
                locatorSelector.getConfigurationType(), Matchers.equalTo(configurationType));
    }

    /**
     * Default answer that never hands out empty optionals: every {@link Optional}
     * result is filled with a (cached, therefore stable/equal) instance, everything
     * else keeps Mockito's ordinary default behaviour.
     */
    private static final class PresentValueAnswer implements Answer<Object> {

        private final Map<Type, Object> delivered = new ConcurrentHashMap<>();

        @Override
        public Object answer(InvocationOnMock invocation) {
            Method method = invocation.getMethod();
            if (Optional.class.isAssignableFrom(method.getReturnType())) {
                Object value = resolve(method.getGenericReturnType());
                return value == null ? Optional.empty() : Optional.of(value);
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        private Object resolve(Type type) {
            Object known = delivered.get(type);
            if (known != null) {
                // same instance on every call => repeated invocations stay equal
                return known;
            }
            Object value = create(type);
            if (value != null) {
                delivered.put(type, value);
            }
            return value;
        }

        private Object create(Type type) {
            if (type instanceof ParameterizedType) {
                return create(((ParameterizedType) type).getRawType());
            }
            if (type instanceof GenericArrayType) {
                return null;
            }
            if (type instanceof WildcardType) {
                Type[] upperBounds = ((WildcardType) type).getUpperBounds();
                return upperBounds.length > 0 ? create(upperBounds[0]) : new Object();
            }
            if (type instanceof TypeVariable) {
                Type[] bounds = ((TypeVariable<?>) type).getBounds();
                return bounds.length > 0 ? create(bounds[0]) : new Object();
            }
            if (type instanceof Class) {
                return instantiate((Class<?>) type);
            }
            return null;
        }

        private Object instantiate(Class<?> type) {
            if (type == Object.class) {
                return new Object();
            }
            if (type == String.class) {
                return "";
            }
            if (type == Class.class) {
                return Object.class;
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
            if (type == char.class) {
                return Character.valueOf('\0');
            }
            if (type.isArray()) {
                return Array.newInstance(type.getComponentType(), 0);
            }
            if (Modifier.isAbstract(type.getModifiers()) || type.isInterface()) {
                return mock(type);
            }
            if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                return constants != null && constants.length > 0 ? constants[0] : mock(type);
            }
            try {
                Constructor<?> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Exception ignored) {
                // no usable no-arg constructor -> fall back to a mock
            }
            return mock(type);
        }

        private Object mock(Class<?> type) {
            try {
                return Mockito.mock(type, this);
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
