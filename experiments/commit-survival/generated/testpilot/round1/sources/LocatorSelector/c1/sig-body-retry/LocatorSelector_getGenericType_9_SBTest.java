package de.fhlintstone.accessors.implementations;

import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;

/**
 * Verifies that {@link LocatorSelector#getGenericType()} simply forwards the call to the locator
 * that is delivered by the internal locator supplier.
 *
 * <p>The locator (and therefore the returned generic type) is completely determined by the locator
 * that the selector obtains from its supplier, so the test asserts that the value returned by the
 * selector is exactly the value returned by the selected locator and that the locator has been
 * asked for its generic type exactly once.</p>
 */
public class LocatorSelector_getGenericType_9_SBTest {

    /** Everything that is needed to check the delegation of {@code getGenericType()}. */
    private static final class Delegation {
        private final Field supplierField;
        private final Object locator;
        private final Method getGenericType;
        private final Object expected;

        private Delegation(Field supplierField, Object locator, Method getGenericType, Object expected) {
            this.supplierField = supplierField;
            this.locator = locator;
            this.getGenericType = getGenericType;
            this.expected = expected;
        }
    }

    @Test
    public void testGetGenericType() throws Exception {
        // given - a context provider (the selector only needs it to build its locator supplier)
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);

        LocatorSelector selector = new LocatorSelector(contextProvider);
        assertNotNull("LocatorSelector could not be instantiated", selector);

        // and - the locator the selector has to delegate to (its type is the type delivered by the
        // internal locator supplier, which is replaced by a mock here)
        Delegation delegation = prepareDelegation(selector);
        assertNotNull("LocatorSelector is expected to forward getGenericType() to the locator of its supplier",
                delegation);

        // when - the generic type is requested from the selector
        Object genericType = selector.getGenericType();

        // then - nothing is altered: the selector returns exactly what the selected locator returns
        assertThat(genericType, is(delegation.expected));

        // and - the delegation really happened exactly once
        delegation.getGenericType.invoke(Mockito.verify(delegation.locator, Mockito.times(1)));
        Mockito.verifyNoMoreInteractions(delegation.locator);
    }

    /**
     * Replaces the locator held by the selector's internal supplier with a mock and prepares the
     * expected answer of {@code getGenericType()} on that mock.
     */
    private static Delegation prepareDelegation(LocatorSelector selector) throws Exception {
        for (Field field : locatorSupplierFields()) {
            field.setAccessible(true);

            for (Class<?> locatorType : locatorTypeCandidates(field)) {
                Method getGenericType = findNoArgMethod(locatorType, "getGenericType");
                if (getGenericType == null) {
                    continue;
                }

                Object locator = Mockito.mock(locatorType);
                Object expected = sentinelValueOf(getGenericType.getReturnType());
                Mockito.when(getGenericType.invoke(locator)).thenReturn(expected);

                field.set(selector, newLocatorSupplier(field.getType(), locator));

                return new Delegation(field, locator, getGenericType, expected);
            }
        }
        return null;
    }

    /** All instance fields that could deliver a locator (supplier-like fields, locator ones first). */
    private static List<Field> locatorSupplierFields() {
        List<Field> preferred = new ArrayList<>();
        List<Field> others = new ArrayList<>();

        for (Class<?> type = LocatorSelector.class; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                if (!Supplier.class.isAssignableFrom(field.getType()) && !field.getType().isInterface()) {
                    continue;
                }
                if (field.getName().toLowerCase().contains("locator")) {
                    preferred.add(field);
                } else {
                    others.add(field);
                }
            }
        }

        preferred.addAll(others);
        return preferred;
    }

    /** All classes that could be the type delivered by the given supplier field. */
    private static List<Class<?>> locatorTypeCandidates(Field field) {
        List<Class<?>> candidates = new ArrayList<>();
        collectClasses(field.getGenericType(), candidates);
        collectClasses(field.getType(), candidates);
        return candidates;
    }

    private static void collectClasses(Type type, List<Class<?>> target) {
        if (type == null) {
            return;
        }
        if (type instanceof Class) {
            if (!target.contains(type)) {
                target.add((Class<?>) type);
            }
        } else if (type instanceof ParameterizedType) {
            ParameterizedType parameterized = (ParameterizedType) type;
            for (Type argument : parameterized.getActualTypeArguments()) {
                collectClasses(argument, target);
            }
            collectClasses(parameterized.getRawType(), target);
        } else if (type instanceof WildcardType) {
            for (Type bound : ((WildcardType) type).getUpperBounds()) {
                collectClasses(bound, target);
            }
        } else if (type instanceof GenericArrayType) {
            collectClasses(((GenericArrayType) type).getGenericComponentType(), target);
        }
    }

    private static Method findNoArgMethod(Class<?> type, String name) {
        try {
            Method method = type.getMethod(name);
            return method.getParameterCount() == 0 ? method : null;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /** Creates a stand-in object for the value {@code getGenericType()} is supposed to return. */
    private static Object sentinelValueOf(Class<?> returnType) {
        if (returnType == Class.class) {
            return String.class;
        }
        if (returnType == boolean.class || returnType == Boolean.class) {
            return Boolean.TRUE;
        }
        if (returnType == int.class || returnType == Integer.class) {
            return Integer.valueOf(42);
        }
        if (returnType == long.class || returnType == Long.class) {
            return Long.valueOf(42L);
        }
        if (returnType == short.class || returnType == Short.class) {
            return Short.valueOf((short) 42);
        }
        if (returnType == byte.class || returnType == Byte.class) {
            return Byte.valueOf((byte) 42);
        }
        if (returnType == char.class || returnType == Character.class) {
            return Character.valueOf('x');
        }
        if (returnType == float.class || returnType == Float.class) {
            return Float.valueOf(42f);
        }
        if (returnType == double.class || returnType == Double.class) {
            return Double.valueOf(42d);
        }
        if (returnType.isInterface() || !Modifier.isFinal(returnType.getModifiers())) {
            try {
                return Mockito.mock(returnType);
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    /** Builds a supplier-like object that always delivers the given locator. */
    private static Object newLocatorSupplier(final Class<?> supplierType, final Object locator) {
        if (supplierType.isInterface()) {
            return Proxy.newProxyInstance(supplierType.getClassLoader(), new Class<?>[]{supplierType},
                    (proxy, method, args) -> {
                        if (method.getParameterCount() == 0 && "get".equals(method.getName())) {
                            return locator;
                        }
                        if ("hashCode".equals(method.getName()) && args != null && args.length == 1) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(method.getName()) && args != null && args.length == 1) {
                            return Boolean.valueOf(proxy == args[0]);
                        }
                        if ("toString".equals(method.getName())) {
                            return "locator supplier stub";
                        }
                        Class<?> returnType = method.getReturnType();
                        if (returnType == void.class) {
                            return null;
                        }
                        if (returnType == boolean.class) {
                            return Boolean.FALSE;
                        }
                        if (returnType == long.class) {
                            return Long.valueOf(0L);
                        }
                        if (returnType == double.class) {
                            return Double.valueOf(0d);
                        }
                        if (returnType == float.class) {
                            return Float.valueOf(0f);
                        }
                        if (returnType.isPrimitive()) {
                            return Integer.valueOf(0);
                        }
                        return null;
                    });
        }
        if (Supplier.class.isAssignableFrom(supplierType)) {
            return (Supplier<?>) () -> locator;
        }
        throw new IllegalStateException("Cannot create a locator supplier of type " + supplierType);
    }
}
