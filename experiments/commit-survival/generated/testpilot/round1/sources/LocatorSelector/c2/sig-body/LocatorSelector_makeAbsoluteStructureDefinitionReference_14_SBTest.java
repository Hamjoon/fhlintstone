// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.LocatorSelector;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;

// de.fhlintstone.accessors.implementations.LocatorSelector
// public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
// @Override
//     public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
//         return this.locatorSupplier.get().makeAbsoluteStructureDefinitionReference(reference);
//     }
public class LocatorSelector_makeAbsoluteStructureDefinitionReference_14_SBTest {

    @Test
    public void testMakeAbsoluteStructureDefinitionReference() throws Exception {
        final String reference = "Patient";
        final URI absoluteReference = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");

        // LocatorSelector only forwards the call to the locator that is delivered by its locatorSupplier.
        // The instance is created without executing a constructor, so the test does not depend on the
        // constructor signature of LocatorSelector - only on the documented delegation behaviour.
        LocatorSelector selector = Mockito.mock(LocatorSelector.class, Mockito.CALLS_REAL_METHODS);

        // Locate the field that holds the locator supplier (declared in the class or a super class).
        Field supplierField = null;
        for (Class<?> type = LocatorSelector.class; type != null && supplierField == null; type = type.getSuperclass()) {
            try {
                supplierField = type.getDeclaredField("locatorSupplier");
            } catch (NoSuchFieldException ignored) {
                // continue with the next super class
            }
        }
        assertNotNull("LocatorSelector is expected to provide a locatorSupplier", supplierField);
        supplierField.setAccessible(true);

        Class<?> supplierType = supplierField.getType();
        Class<?> locatorType = null;
        Type fieldType = supplierField.getGenericType();
        if (fieldType instanceof ParameterizedType) {
            Type supplied = ((ParameterizedType) fieldType).getActualTypeArguments()[0];
            if (supplied instanceof Class) {
                locatorType = (Class<?>) supplied;
            } else if (supplied instanceof ParameterizedType) {
                locatorType = (Class<?>) ((ParameterizedType) supplied).getRawType();
            }
        }
        assertNotNull("The locatorSupplier is expected to supply a locator type", locatorType);

        Object locator = Mockito.mock(locatorType);
        Object supplier = Mockito.mock(supplierType);

        Method get = null;
        for (Method method : supplierType.getMethods()) {
            if ("get".equals(method.getName()) && method.getParameterCount() == 0) {
                get = method;
                break;
            }
        }
        assertNotNull("The locatorSupplier is expected to offer a get() method", get);
        Mockito.when(get.invoke(supplier)).thenReturn(locator);

        Method makeAbsolute = null;
        for (Method method : locatorType.getMethods()) {
            if ("makeAbsoluteStructureDefinitionReference".equals(method.getName())
                    && method.getParameterCount() == 1
                    && String.class.equals(method.getParameterTypes()[0])) {
                makeAbsolute = method;
                break;
            }
        }
        assertNotNull("The selected locator is expected to resolve structure definition references", makeAbsolute);
        // Only the exact reference is stubbed, therefore the test also proves that the very same
        // reference is handed over to the selected locator.
        Mockito.when(makeAbsolute.invoke(locator, reference)).thenReturn(absoluteReference);

        supplierField.set(selector, supplier);

        URI result = selector.makeAbsoluteStructureDefinitionReference(reference);

        assertThat("LocatorSelector must return the absolute reference delivered by its locator",
                result, Matchers.is(absoluteReference));
    }
}
