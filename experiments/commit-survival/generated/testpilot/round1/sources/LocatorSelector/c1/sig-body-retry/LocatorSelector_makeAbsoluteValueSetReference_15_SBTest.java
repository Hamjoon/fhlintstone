package de.fhlintstone.accessors.implementations;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.Arrays;
import java.util.List;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException
// @Override
//     public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
//         return this.locatorSupplier.get().makeAbsoluteValueSetReference(reference);
//     }
import de.fhlintstone.accessors.implementations.LocatorSelector;

import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LocatorSelector_makeAbsoluteValueSetReference_15_SBTest {

    /** Name of the field that provides the locator inside {@link LocatorSelector}. */
    private static final String SUPPLIER_FIELD_NAME = "locatorSupplier";

    /** The method the selector delegates to. */
    private static final String DELEGATE_METHOD = "makeAbsoluteValueSetReference";

    /** Typical accessor method names of a supplier like type. */
    private static final List<String> SUPPLIER_METHOD_NAMES = Arrays.asList(
            "get", "apply", "call", "supply", "produce", "obtain", "current", "value", "select");

    private static final String REFERENCE = "ValueSet/example-valueset";
    private static final URI ABSOLUTE_REFERENCE = URI.create("http://hl7.org/fhir/ValueSet/example-valueset");

    @Test
    public void testMakeAbsoluteValueSetReference() throws Exception {
        // --- wire up the locator that is handed out by the supplier -------------------
        Field supplierField = findSupplierField();
        Class<?> locatorType = resolveLocatorType(supplierField);
        assertNotNull("could not determine the type supplied by " + SUPPLIER_FIELD_NAME, locatorType);

        Object locator = Mockito.mock(locatorType);
        Method delegate = locatorType.getMethod(DELEGATE_METHOD, String.class);
        delegate.setAccessible(true);
        Mockito.when(delegate.invoke(locator, REFERENCE)).thenReturn(ABSOLUTE_REFERENCE);

        // --- wire up the supplier handing out that locator ----------------------------
        Object supplier = Mockito.mock(supplierField.getType());
        Method supplierMethod = findSupplierMethod(supplierField.getType(), locatorType);
        supplierMethod.setAccessible(true);
        Mockito.when(supplierMethod.invoke(supplier)).thenReturn(locator);

        // --- the selector under test --------------------------------------------------
        LocatorSelector selector = newSelector(supplier, supplierField);

        // --- exercise -----------------------------------------------------------------
        URI result = selector.makeAbsoluteValueSetReference(REFERENCE);

        // the selector must simply forward the reference to the selected locator
        assertThat(result, Matchers.is(ABSOLUTE_REFERENCE));
    }

    // ----------------------------------------------------------------------------------

    private static LocatorSelector newSelector(Object supplier, Field supplierField) throws Exception {
        for (Constructor<?> constructor : LocatorSelector.class.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (parameterTypes.length == 1 && parameterTypes[0].isInstance(supplier)) {
                try {
                    constructor.setAccessible(true);
                    return (LocatorSelector) constructor.newInstance(supplier);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    // fall back to a partially mocked instance below
                }
            }
        }
        LocatorSelector selector = Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);
        supplierField.set(selector, supplier);
        return selector;
    }

    private static Field findSupplierField() {
        Field candidate = null;
        for (Class<?> current = LocatorSelector.class; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (SUPPLIER_FIELD_NAME.equals(field.getName())) {
                    field.setAccessible(true);
                    return field;
                }
                if (candidate == null && resolveLocatorType(field) != null) {
                    candidate = field;
                }
            }
        }
        if (candidate != null) {
            candidate.setAccessible(true);
            return candidate;
        }
        throw new AssertionError("unable to locate the locator supplier of " + LocatorSelector.class.getName());
    }

    private static Class<?> resolveLocatorType(Field field) {
        Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType) {
            for (Type argument : ((ParameterizedType) genericType).getActualTypeArguments()) {
                Class<?> erased = erase(argument);
                if (erased != null && declaresDelegateMethod(erased)) {
                    return erased;
                }
            }
        }
        Class<?> rawType = field.getType();
        return declaresDelegateMethod(rawType) ? rawType : null;
    }

    private static boolean declaresDelegateMethod(Class<?> type) {
        for (Method method : type.getMethods()) {
            if (DELEGATE_METHOD.equals(method.getName())
                    && method.getParameterCount() == 1
                    && String.class.equals(method.getParameterTypes()[0])) {
                return true;
            }
        }
        return false;
    }

    private static Method findSupplierMethod(Class<?> supplierType, Class<?> locatorType) {
        Method preferred = null;
        Method any = null;
        for (Class<?> current = supplierType; current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getParameterCount() != 0 || method.isSynthetic()) {
                    continue;
                }
                Class<?> erased = erase(method.getGenericReturnType());
                if (erased != null && erased.isAssignableFrom(locatorType)) {
                    return method;
                }
                if (preferred == null && SUPPLIER_METHOD_NAMES.contains(method.getName())) {
                    preferred = method;
                }
                if (any == null) {
                    any = method;
                }
            }
        }
        Method result = preferred != null ? preferred : any;
        if (result == null) {
            throw new AssertionError("unable to determine the accessor method of " + supplierType.getName());
        }
        return result;
    }

    /**
     * Reduces a {@link Type} to its erasure (a plain {@code Class}) whenever possible.
     * {@code GenericDeclaration} does not expose a {@code getType()} method, therefore
     * parameterized types are resolved through their raw type instead.
     */
    private static Class<?> erase(Type type) {
        if (type instanceof Class) {
            return (Class<?>) type;
        }
        if (type instanceof ParameterizedType) {
            Type rawType = ((ParameterizedType) type).getRawType();
            if (rawType instanceof Class) {
                return (Class<?>) rawType;
            }
            return erase(rawType);
        }
        return null;
    }
}
