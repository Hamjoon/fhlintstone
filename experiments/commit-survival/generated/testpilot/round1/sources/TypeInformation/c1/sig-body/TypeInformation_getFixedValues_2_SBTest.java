// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation
// public ImmutableList<ITypeFixedValue> getFixedValues()
// @Override
//     public ImmutableList<ITypeFixedValue> getFixedValues() {
//         return ImmutableList.copyOf(this.fixedValueList);
//     }
public class TypeInformation_getFixedValues_2_SBTest {

    @Test
    public void testGetFixedValues() throws Exception {
        // Create an instance without invoking a (unknown) constructor and let the real
        // implementation of getFixedValues() be executed.
        TypeInformation typeInformation =
                Mockito.mock(TypeInformation.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull(typeInformation);

        Object firstFixedValue = new Object();
        Object secondFixedValue = new Object();

        List<Object> fixedValues = new ArrayList<>();
        fixedValues.add(firstFixedValue);
        fixedValues.add(secondFixedValue);

        Field fixedValueListField = findField(TypeInformation.class, "fixedValueList");
        assertNotNull("TypeInformation is expected to keep its fixed values in a 'fixedValueList' field",
                fixedValueListField);
        fixedValueListField.setAccessible(true);

        Class<?> declaredFieldType = fixedValueListField.getType();
        boolean backingListIsMutable = declaredFieldType.isAssignableFrom(fixedValues.getClass());
        Object backingList = backingListIsMutable ? fixedValues : ImmutableList.copyOf(fixedValues);
        fixedValueListField.set(typeInformation, backingList);

        List<?> result = typeInformation.getFixedValues();

        // the fixed values are returned in their original order
        assertNotNull("getFixedValues() must never return null", result);
        assertThat(result, Matchers.contains(firstFixedValue, secondFixedValue));

        // the returned list is a copy: later changes of the internal list do not show up
        if (backingListIsMutable) {
            fixedValues.add(new Object());
            fixedValues.remove(0);
            assertThat(result, Matchers.contains(firstFixedValue, secondFixedValue));
        }

        // the returned list itself is immutable
        try {
            ((List<Object>) result).add(new Object());
            fail("getFixedValues() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }
        assertThat(result, Matchers.contains(firstFixedValue, secondFixedValue));
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null && current != Object.class;
             current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // look in the next class of the hierarchy
            }
        }
        return null;
    }
}
