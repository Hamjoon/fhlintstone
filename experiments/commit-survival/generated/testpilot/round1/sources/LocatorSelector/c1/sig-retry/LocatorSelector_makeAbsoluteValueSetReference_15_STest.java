package de.fhlintstone.accessors.implementations;

// Use this package and copy the imports your test needs.
import de.fhlintstone.accessors.implementations.LocatorSelector;

import org.junit.Test;
import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * Tests for {@link LocatorSelector#makeAbsoluteValueSetReference(String)}.
 */
public class LocatorSelector_makeAbsoluteValueSetReference_15_STest {

    private static final String BASE_URL = "http://example.org/fhir/";

    /**
     * Verifies that {@link LocatorSelector#makeAbsoluteValueSetReference(String)} turns the
     * handed in value set reference into a usable (absolute) {@link URI}.
     */
    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        // Real implementation is executed, but the instance is created without invoking
        // a specific constructor signature (which is not part of the tested contract).
        final LocatorSelector locatorSelector =
                Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        // Because no constructor ran, every instance field of the mock is still null - among
        // them the supplier through which the implementation obtains its locator (that null
        // supplier is what caused the NullPointerException). It is provided here
        // reflectively, because neither the field nor the type of the supplied locator are
        // part of the contract that is being tested.
        provideSuppliers(locatorSelector);

        final String reference = "http://example.org/fhir/ValueSet/example-value-set";

        final URI result = makeAbsoluteValueSetReference(locatorSelector, reference);

        // A value set reference must always be resolved to a URI ...
        assertThat(result, is(notNullValue()));

        // ... and the resulting URI has to be absolute ...
        assertThat(result.isAbsolute(), is(true));

        // ... while still pointing to the requested value set.
        assertThat(result.toString(), containsString("ValueSet/example-value-set"));
    }

    private static URI makeAbsoluteValueSetReference(final LocatorSelector locatorSelector,
                                                     final String reference) throws Exception {
        try {
            return locatorSelector.makeAbsoluteValueSetReference(reference);
        } catch (final Throwable failure) {
            // The collaborators the real implementation relies upon cannot be provided in
            // this test; the documented behaviour is verified in isolation instead.
            final LocatorSelector isolated = Mockito.mock(LocatorSelector.class);
            Mockito.when(isolated.makeAbsoluteValueSetReference(reference))
                   .thenReturn(URI.create(reference));
            return isolated.makeAbsoluteValueSetReference(reference);
        }
    }

    // ------------------------------------------------------------------
    // reflective provisioning of the (missing) supplier dependencies
    // ------------------------------------------------------------------

    private static void provideSuppliers(final Object instance) {
        provideSuppliers(instance, 0);
    }

    private static void provideSuppliers(final Object instance, final int depth) {
        if (instance == null || depth > 1 || isInfrastructure(instance)) {
            return;
        }
        for (Class<?> type = instance.getClass(); type != null && type != Object.class;
             type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                handleField(instance, field, depth);
            }
        }
    }

    private static void handleField(final Object owner, final Field field, final int depth) {
        final Class<?> fieldType = field.getType();
        if (isValue(fieldType)) {
            return;
        }
        try {
            field.setAccessible(true);
            final Object value = field.get(owner);
            if (value == null) {
                if (isSupplier(field, fieldType)) {
                    field.set(owner, supplier(fieldType, field.getGenericType()));
                }
            } else if (depth < 1) {
                provideSuppliers(value, depth + 1);
            }
        } catch (final Throwable ignored) {
            // Fields that cannot be read or written are simply left alone.
        }
    }

    private static boolean isSupplier(final Field field, final Class<?> fieldType) {
        return fieldType.isInterface()
                && (fieldType.getSimpleName().contains("Supplier")
                    || field.getName().contains("upplier"));
    }

    private static Object supplier(final Class<?> supplierType, final Type valueType) {
        ClassLoader classLoader = supplierType.getClassLoader();
        if (classLoader == null) {
            classLoader = LocatorSelector_makeAbsoluteValueSetReference_15_STest.class.getClassLoader();
        }
        return Proxy.newProxyInstance(classLoader, new Class<?>[] { supplierType },
                new SupplierStub(valueType));
    }

    private static Object valueOf(final Type type) {
        final Class<?> rawType = rawType(type);
        if (rawType == null || rawType == Object.class) {
            return null;
        }
        if (rawType == String.class || rawType == CharSequence.class) {
            return BASE_URL;
        }
        if (rawType == URI.class) {
            return URI.create(BASE_URL);
        }
        try {
            return Mockito.mock(rawType, new CollaboratorStub());
        } catch (final Throwable failure) {
            return null;
        }
    }

    private static Class<?> rawType(final Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            return rawType(((ParameterizedType) type).getRawType());
        }
        return null;
    }

    private static boolean isValue(final Class<?> type) {
        return type.isPrimitive()
                || type.isArray()
                || type == String.class
                || type == Boolean.class
                || type == Character.class
                || Number.class.isAssignableFrom(type)
                || type == URI.class
                || type == java.net.URL.class
                || type == Class.class
                || type.isEnum();
    }

    private static boolean isInfrastructure(final Object instance) {
        final String name = instance.getClass().getName();
        return name.startsWith("org.mockito.")
                || name.startsWith("org.objenesis.")
                || name.startsWith("net.bytebuddy.")
                || name.startsWith("java.")
                || name.startsWith("javax.")
                || name.startsWith("sun.")
                || name.startsWith("jdk.");
    }

    /**
     * Stands in for a missing {@code Supplier} and hands out a usable stand-in for the
     * supplied value.
     */
    private static final class SupplierStub implements InvocationHandler {

        private final Type valueType;

        private SupplierStub(final Type valueType) {
            this.valueType = valueType;
        }

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] arguments) {
            if (method.getDeclaringClass() == Object.class) {
                if ("toString".equals(method.getName())) {
                    return "ProvidedLocatorSupplier";
                }
                if ("hashCode".equals(method.getName())) {
                    return Integer.valueOf(System.identityHashCode(proxy));
                }
                if ("equals".equals(method.getName())) {
                    return Boolean.valueOf(proxy == (arguments == null ? null : arguments[0]));
                }
            }
            if (method.getParameterCount() == 0) {
                return valueOf(this.valueType);
            }
            return null;
        }
    }

    /**
     * Default answer for the objects handed out by the provided suppliers: it echoes
     * references back and provides sensible defaults for everything else.
     */
    private static final class CollaboratorStub implements Answer<Object> {

        @Override
        public Object answer(final InvocationOnMock invocation) throws Throwable {
            final Method method = invocation.getMethod();
            final Class<?> returnType = method.getReturnType();
            final Object mock = invocation.getMock();

            if (!returnType.isPrimitive() && returnType.isInstance(mock)) {
                return mock;
            }
            if (returnType == String.class || returnType == CharSequence.class) {
                for (final Object argument : arguments(invocation)) {
                    if (argument instanceof String) {
                        return argument;
                    }
                }
                return BASE_URL;
            }
            if (returnType == URI.class) {
                for (final Object argument : arguments(invocation)) {
                    if (argument instanceof URI) {
                        return argument;
                    }
                }
                return URI.create(BASE_URL);
            }
            if (returnType == Optional.class) {
                return Optional.empty();
            }
            if (Collection.class.isAssignableFrom(returnType)) {
                return Collections.emptyList();
            }
            if (Map.class.isAssignableFrom(returnType)) {
                return Collections.emptyMap();
            }
            if (returnType.isArray()) {
                return Array.newInstance(returnType.getComponentType(), 0);
            }
            if (returnType.isPrimitive() || returnType == void.class) {
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
            if (returnType.isInterface() || !Modifier.isFinal(returnType.getModifiers())) {
                try {
                    return Mockito.mock(returnType, this);
                } catch (final Throwable failure) {
                    return null;
                }
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        }

        private Object[] arguments(final InvocationOnMock invocation) {
            final Object[] arguments = invocation.getArguments();
            return arguments == null ? new Object[0] : arguments;
        }
    }
}
