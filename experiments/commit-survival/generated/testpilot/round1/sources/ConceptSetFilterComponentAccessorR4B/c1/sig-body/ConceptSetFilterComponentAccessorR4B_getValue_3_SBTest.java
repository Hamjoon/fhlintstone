// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.model;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.IAccessorCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

// de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B
// public Optional<String> getValue()
// @Override
//     public Optional<String> getValue() {
//         if (this.filter.hasValue()) {
//             return Optional.of(this.filter.getValue());
//         } else {
//             return Optional.empty();
//         }
//     }
public class ConceptSetFilterComponentAccessorR4B_getValue_3_SBTest {

    private static final String FILTER_VALUE = "urn:oid:1.2.276.0.76#example-concept";

    @Test
    public void testGetValue() throws Exception {
        ConceptSetFilterComponentAccessorR4B accessor = newAccessor();

        Field filterField = ConceptSetFilterComponentAccessorR4B.class.getDeclaredField("filter");
        filterField.setAccessible(true);
        Class<?> filterType = filterField.getType();

        Object filter = Mockito.mock(filterType);
        Method hasValueMethod = filterType.getMethod("hasValue");
        Method readValueMethod = filterType.getMethod("getValue");

        // the underlying filter carries a value -> the accessor must expose it
        Mockito.when(hasValueMethod.invoke(filter)).thenReturn(Boolean.TRUE);
        Mockito.when(readValueMethod.invoke(filter)).thenReturn(FILTER_VALUE);
        filterField.set(accessor, filter);

        Optional<String> result = accessor.getValue();

        assertNotNull("getValue() must never return null", result);
        assertTrue("a filter holding a value must be reported", result.isPresent());
        assertEquals(FILTER_VALUE, result.get());
        assertThat(result, Matchers.equalTo(Optional.of(FILTER_VALUE)));

        // the underlying filter holds no value -> the accessor must report an empty Optional
        Mockito.when(hasValueMethod.invoke(filter)).thenReturn(Boolean.FALSE);

        Optional<String> emptyResult = accessor.getValue();

        assertNotNull("getValue() must never return null", emptyResult);
        assertFalse("a filter without a value must lead to an empty Optional", emptyResult.isPresent());
        assertThat(emptyResult, Matchers.equalTo(Optional.<String>empty()));
    }

    /**
     * Creates an accessor instance without depending on a concrete constructor signature.
     */
    private static ConceptSetFilterComponentAccessorR4B newAccessor() throws Exception {
        for (Constructor<?> constructor : ConceptSetFilterComponentAccessorR4B.class.getDeclaredConstructors()) {
            constructor.setAccessible(true);
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = mockOrDefaultValue(parameterTypes[i]);
            }
            try {
                return (ConceptSetFilterComponentAccessorR4B) constructor.newInstance(arguments);
            } catch (Exception ignored) {
                // this constructor cannot be used - try the next one
            }
        }
        // last resort: instantiate without running any constructor and use the real implementation
        return Mockito.mock(ConceptSetFilterComponentAccessorR4B.class, Mockito.CALLS_REAL_METHODS);
    }

    private static Object mockOrDefaultValue(Class<?> type) {
        if (type == boolean.class) {
            return Boolean.FALSE;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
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
        if (type == char.class) {
            return (char) 0;
        }
        if (type.isPrimitive()) {
            return null;
        }
        try {
            return Mockito.mock(type);
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
