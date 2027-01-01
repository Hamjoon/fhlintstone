// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests {@link TypeInformation#addFixedValue(ITypeFixedValue)}.
 */
public class TypeInformation_addFixedValue_5_SBDTest {

    /** Name of the internal list which stores the added fixed values. */
    private static final String FIXED_VALUE_LIST_FIELD = "fixedValueList";

    @Test
    public void testAddFixedValue() throws Exception {
        TypeInformation typeInformation = newTypeInformation();

        // Make sure the internal storage is available and starts out empty.
        List<ITypeFixedValue> fixedValues = fixedValues(typeInformation);
        assertNotNull("the fixed value list must exist", fixedValues);
        assertTrue("the fixed value list must be empty initially", fixedValues.isEmpty());

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        // Adding a single fixed value stores exactly that value.
        typeInformation.addFixedValue(firstValue);
        assertThat(fixedValues, Matchers.contains(firstValue));
        assertThat(fixedValues, Matchers.hasSize(1));

        // Adding a second fixed value appends it, keeping the previous entries.
        typeInformation.addFixedValue(secondValue);
        assertThat(fixedValues, Matchers.contains(firstValue, secondValue));
        assertThat(fixedValues, Matchers.hasSize(2));

        // The very same instance must be stored - no copying or wrapping happens.
        assertThat(fixedValues.get(0), Matchers.sameInstance(firstValue));
        assertThat(fixedValues.get(1), Matchers.sameInstance(secondValue));

        // The list is still the one managed by the type information itself.
        assertThat(fixedValues(typeInformation), Matchers.sameInstance(fixedValues));
    }

    /**
     * Creates a {@link TypeInformation} instance without depending on a concrete constructor
     * signature; the real (non stubbed) methods are used, so {@code addFixedValue} is executed
     * for real.
     */
    private static TypeInformation newTypeInformation() {
        return Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
    }

    /**
     * Returns the internal list of fixed values, creating it lazily if it has not been
     * initialised yet (instances created without a constructor have no initialised fields).
     */
    @SuppressWarnings("unchecked")
    private static List<ITypeFixedValue> fixedValues(TypeInformation typeInformation) throws Exception {
        Field field = fixedValueListField(TypeInformation.class);
        field.setAccessible(true);

        Object value = field.get(typeInformation);
        if (value == null) {
            List<ITypeFixedValue> fixedValueList = new ArrayList<ITypeFixedValue>();
            field.set(typeInformation, fixedValueList);
            return fixedValueList;
        }
        return (List<ITypeFixedValue>) value;
    }

    /**
     * Searches the whole class hierarchy for the field holding the fixed values.
     */
    private static Field fixedValueListField(Class<?> type) throws NoSuchFieldException {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(FIXED_VALUE_LIST_FIELD);
            } catch (NoSuchFieldException ignored) {
                // look in the next (super) class
            }
        }
        throw new NoSuchFieldException(
                "Field '" + FIXED_VALUE_LIST_FIELD + "' not found on " + type.getName());
    }
}
