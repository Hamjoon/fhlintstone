// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;

import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

// de.fhlintstone.accessors.model.ValueSetAccessorR4
// public Optional<IValueSetComposeComponentAccessor> getCompose()
public class ValueSetAccessorR4_getCompose_4_STest {

    @Test
    public void testGetCompose() {
        // given: a value set that carries a compose element
        ValueSet valueSet = new ValueSet();
        valueSet.setCompose(new ValueSet.ComposeComponent());

        ValueSetAccessorR4 accessor = createAccessor(valueSet);

        // when
        Optional<IValueSetComposeComponentAccessor> compose = accessor.getCompose();

        // then: the compose element is wrapped into an accessor
        assertNotNull("getCompose() must never return null", compose);
        assertTrue("getCompose() must return a value for a value set with a compose element",
                compose.isPresent());
        assertNotNull("the compose accessor must not be null", compose.get());

        // and: a value set without a compose element results in an empty optional
        ValueSet valueSetWithoutCompose = new ValueSet();
        Optional<IValueSetComposeComponentAccessor> emptyCompose =
                createAccessor(valueSetWithoutCompose).getCompose();

        assertNotNull("getCompose() must never return null", emptyCompose);
        assertFalse("getCompose() must be empty when the value set has no compose element",
                emptyCompose.isPresent());
    }

    /**
     * Builds a {@link ValueSetAccessorR4} instance. The constructor of the accessor requires an
     * accessor cache next to the value set, therefore the constructor is resolved reflectively and
     * a harmless stand-in is provided for every additional parameter.
     */
    private static ValueSetAccessorR4 createAccessor(final ValueSet valueSet) {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : ValueSetAccessorR4.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length > 0
                    && parameterTypes[parameterTypes.length - 1] == ValueSet.class
                    && (candidate == null
                        || parameterTypes.length < candidate.getParameterTypes().length)) {
                candidate = constructor;
            }
        }
        assertNotNull("ValueSetAccessorR4 must provide a constructor accepting a ValueSet", candidate);

        Class<?>[] parameterTypes = candidate.getParameterTypes();
        Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = (parameterTypes[i] == ValueSet.class) ? valueSet : createDummy(parameterTypes[i]);
        }

        try {
            candidate.setAccessible(true);
            return (ValueSetAccessorR4) candidate.newInstance(arguments);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Could not instantiate ValueSetAccessorR4", e);
        }
    }

    private static Object createDummy(final Class<?> type) {
        if (type.isInterface()) {
            return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, new DummyHandler());
        }
        return defaultValue(type);
    }

    private static Object defaultValue(final Class<?> type) {
        if (type == void.class || type == Void.class) {
            return null;
        }
        if (type == boolean.class || type == Boolean.class) {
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
            return Float.valueOf(0.0F);
        }
        if (type == double.class) {
            return Double.valueOf(0.0D);
        }
        if (type == char.class) {
            return Character.valueOf('\0');
        }
        if (type == String.class) {
            return "";
        }
        if (type == Optional.class) {
            return Optional.empty();
        }
        if (type == Object.class) {
            return null;
        }
        if (type.isArray()) {
            return Array.newInstance(type.getComponentType(), 0);
        }
        if (type.isInterface()) {
            return createDummy(type);
        }
        if (Collection.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Set.class.isAssignableFrom(type)) {
            return new HashSet<Object>();
        }
        if (List.class.isAssignableFrom(type)) {
            return new ArrayList<Object>();
        }
        if (Map.class.isAssignableFrom(type)) {
            return new HashMap<Object, Object>();
        }
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Invocation handler that answers every call with a neutral default value. If a supplier is
     * handed over (lazy creation of a wrapped element) the supplier is executed so that the real
     * result is used.
     */
    private static final class DummyHandler implements InvocationHandler {

        @Override
        public Object invoke(final Object proxy, final Method method, final Object[] args) {
            final String name = method.getName();
            if ("equals".equals(name)) {
                return proxy == (args != null && args.length > 0 ? args[0] : null);
            }
            if ("hashCode".equals(name)) {
                return Integer.valueOf(System.identityHashCode(proxy));
            }
            if ("toString".equals(name)) {
                return "DummyAccessorCache";
            }
            if (args != null) {
                for (Object arg : args) {
                    if (arg instanceof Supplier) {
                        Object supplied = ((Supplier<?>) arg).get();
                        if (supplied != null) {
                            return supplied;
                        }
                    }
                }
            }
            return defaultValue(method.getReturnType());
        }
    }
}
