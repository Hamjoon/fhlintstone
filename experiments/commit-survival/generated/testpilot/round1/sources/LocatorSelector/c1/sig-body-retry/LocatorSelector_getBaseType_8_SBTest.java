package de.fhlintstone.accessors.implementations;

import org.junit.Test;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getBaseType()
// @Override
//     public TypeName getBaseType() {
//         return this.locatorSupplier.get().getBaseType();
//     }
public class LocatorSelector_getBaseType_8_SBTest {

    private static final String GET_BASE_TYPE = "getBaseType";

    @Test
    public void testGetBaseType() throws Exception {
        // the type the selector asks its supplier for (resolved from the signature,
        // so the test does not depend on the concrete locator type name)
        Class<?> locatorType = resolveLocatorType();
        assertNotNull("could not determine the type LocatorSelector requests from its supplier", locatorType);

        Method locatorGetBaseType = findGetBaseType(locatorType);
        boolean deepStubs = locatorGetBaseType != null && providesAValue(locatorGetBaseType.getReturnType());

        // a locator whose base type is resolved lazily (deep stubs give us a
        // non null value for whatever type getBaseType() declares)
        Object locator = deepStubs
                ? Mockito.mock(locatorType, Mockito.RETURNS_DEEP_STUBS)
                : Mockito.mock(locatorType);

        Object expected = deepStubs ? locatorGetBaseType.invoke(locator) : null;

        @SuppressWarnings("rawtypes")
        Supplier locatorSupplier = Mockito.mock(Supplier.class);
        Mockito.when(locatorSupplier.get()).thenReturn(locator);

        Object selector = supplierConstructor().newInstance(locatorSupplier);

        // getBaseType() must simply delegate to the locator of the supplier
        Object actual = LocatorSelector.class.getMethod(GET_BASE_TYPE).invoke(selector);
        if (expected != null) {
            assertThat(actual, Matchers.sameInstance(expected));
        }

        // the supplier and the locator really have been consulted
        Mockito.verify(locatorSupplier, Mockito.atLeastOnce()).get();
        assertTrue("LocatorSelector did not delegate to the locator provided by its supplier",
                askedForBaseType(locator));
    }

    private static Method findGetBaseType(Class<?> type) {
        try {
            return type.getMethod(GET_BASE_TYPE);
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static boolean providesAValue(Class<?> returnType) {
        return !returnType.isPrimitive()
                && !returnType.isArray()
                && !Modifier.isFinal(returnType.getModifiers());
    }

    private static boolean askedForBaseType(Object locator) {
        for (Invocation invocation : Mockito.mockingDetails(locator).getInvocations()) {
            if (GET_BASE_TYPE.equals(invocation.getMethod().getName())) {
                return true;
            }
        }
        return false;
    }

    private static Constructor<?> supplierConstructor() {
        for (Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && Supplier.class.isAssignableFrom(parameterTypes[0])) {
                try {
                    constructor.setAccessible(true);
                } catch (RuntimeException ignored) {
                    // keep going, the constructor is normally accessible anyway
                }
                return constructor;
            }
        }
        throw new IllegalStateException("LocatorSelector provides no constructor accepting a Supplier");
    }

    private static Class<?> resolveLocatorType() {
        for (Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
            Class<?> type = supplierArgument(constructor.getGenericParameterTypes());
            if (type != null) {
                return type;
            }
        }
        for (Field field : LocatorSelector.class.getDeclaredFields()) {
            Class<?> type = supplierArgument(new Type[]{field.getGenericType()});
            if (type != null) {
                return type;
            }
        }
        return null;
    }

    private static Class<?> supplierArgument(Type[] types) {
        for (Type type : types) {
            if (type instanceof ParameterizedType) {
                Type rawType = ((ParameterizedType) type).getRawType();
                if (rawType instanceof Class && Supplier.class.isAssignableFrom((Class<?>) rawType)) {
                    return erase(((ParameterizedType) type).getActualTypeArguments()[0]);
                }
            }
        }
        return null;
    }

    private static Class<?> erase(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            Type rawType = ((ParameterizedType) type).getRawType();
            return rawType instanceof Class ? (Class<?>) rawType : null;
        }
        if (type instanceof WildcardType) {
            Type[] lowerBounds = ((WildcardType) type).getLowerBounds();
            if (lowerBounds.length > 0) {
                return erase(lowerBounds[0]);
            }
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            return upperBounds.length > 0 ? erase(upperBounds[0]) : null;
        }
        if (type instanceof TypeVariable) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            return bounds.length > 0 ? erase(bounds[0]) : null;
        }
        if (type instanceof GenericArrayType) {
            Class<?> componentType = erase(((GenericArrayType) type).getGenericComponentType());
            return componentType == null ? null : componentType.arrayType();
        }
        return null;
    }
}
