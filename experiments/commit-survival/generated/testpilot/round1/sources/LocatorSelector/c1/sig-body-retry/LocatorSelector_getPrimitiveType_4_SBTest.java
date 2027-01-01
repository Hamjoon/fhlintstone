// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;

import static org.junit.Assert.*;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public TypeName getPrimitiveType(PrimitiveDatatype type)
// @Override
//     public TypeName getPrimitiveType(PrimitiveDatatype type) {
//         return this.locatorSupplier.get().getPrimitiveType(type);
//     }
public class LocatorSelector_getPrimitiveType_4_SBTest {

    @Test
    public void testGetPrimitiveType() throws Exception {
        // Instance of the class under test that does not run any constructor,
        // so that the injected locator supplier can be observed.
        LocatorSelector selector = Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        // getPrimitiveType() delegates to the locator provided by the locatorSupplier.
        Field supplierField = findField("locatorSupplier");
        supplierField.setAccessible(true);
        Class<?> supplierType = supplierField.getType();
        Class<?> locatorType = suppliedClass(supplierField.getGenericType());

        PrimitiveDatatype datatype = (PrimitiveDatatype) instanceOf(PrimitiveDatatype.class);
        Method getPrimitiveType = locatorType.getMethod("getPrimitiveType", PrimitiveDatatype.class);
        Object expected = instanceOf(getPrimitiveType.getReturnType());

        Object locator = Mockito.mock(locatorType);
        Object supplier = Mockito.mock(supplierType);

        // locatorSupplier.get() -> locator
        Mockito.doReturn(locator).when(supplier);
        supplierType.getMethod("get").invoke(supplier);

        // locator.getPrimitiveType(datatype) -> expected
        Mockito.doReturn(expected).when(locator);
        getPrimitiveType.invoke(locator, datatype);

        // The supplier is normally injected by the constructor, which is not
        // executed for the mock, therefore it has to be injected explicitly.
        supplierField.set(selector, supplier);

        Object actual = selector.getPrimitiveType(datatype);

        assertNotNull("The type of the supplied locator must be returned", actual);
        assertSame("getPrimitiveType must return the type delivered by the locator of the locatorSupplier",
                expected, actual);
    }

    private static Field findField(String name) throws NoSuchFieldException {
        for (Class<?> type = LocatorSelector.class; type != null; type = type.getSuperclass()) {
            try {
                return type.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Class<?> suppliedClass(Type genericSupplierType) {
        if (genericSupplierType instanceof ParameterizedType) {
            Type supplied = ((ParameterizedType) genericSupplierType).getActualTypeArguments()[0];
            if (supplied instanceof Class) {
                return (Class<?>) supplied;
            }
            if (supplied instanceof ParameterizedType) {
                return (Class<?>) ((ParameterizedType) supplied).getRawType();
            }
        }
        throw new IllegalStateException("Unexpected locatorSupplier type: " + genericSupplierType);
    }

    private static Object instanceOf(Class<?> type) {
        if (type.isEnum()) {
            return ((Object[]) type.getEnumConstants())[0];
        }
        if (type.isInterface()) {
            return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                    (proxy, method, arguments) -> null);
        }
        return Mockito.mock(type);
    }
}
