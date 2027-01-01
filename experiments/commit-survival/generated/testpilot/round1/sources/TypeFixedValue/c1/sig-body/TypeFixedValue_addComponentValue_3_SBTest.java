// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public void addComponentValue(ITypeFixedValue value)
// public void addComponentValue(ITypeFixedValue value) {
//         this.componentValueList.add(value);
//     }
public class TypeFixedValue_addComponentValue_3_SBTest {

    @Test
    public void testAddComponentValue() throws Exception {
        // Create a partially mocked instance so that the real implementation of
        // addComponentValue(ITypeFixedValue) is executed without relying on a
        // concrete constructor signature.
        TypeFixedValue typeFixedValue =
                Mockito.mock(TypeFixedValue.class, Mockito.CALLS_REAL_METHODS);

        // Locate the internal storage of the component values ("componentValueList").
        Field componentValueListField = null;
        for (Class<?> current = typeFixedValue.getClass();
             current != null && componentValueListField == null;
             current = current.getSuperclass()) {
            try {
                componentValueListField = current.getDeclaredField("componentValueList");
            } catch (NoSuchFieldException ignored) {
                // look in the next class of the hierarchy
            }
        }
        assertNotNull("TypeFixedValue is expected to store its component values in 'componentValueList'.",
                componentValueListField);
        componentValueListField.setAccessible(true);

        // A mocked instance is created without running the constructor, therefore the
        // list has to be initialised explicitly before the real method is used.
        if (componentValueListField.get(typeFixedValue) == null) {
            Class<?> fieldType = componentValueListField.getType();
            Object replacementList;
            if (List.class.isAssignableFrom(fieldType)) {
                replacementList = new ArrayList<ITypeFixedValue>();
            } else {
                replacementList = fieldType.newInstance();
            }
            componentValueListField.set(typeFixedValue, replacementList);
        }

        ITypeFixedValue firstValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondValue = Mockito.mock(ITypeFixedValue.class);

        // Exercise
        typeFixedValue.addComponentValue(firstValue);
        typeFixedValue.addComponentValue(secondValue);

        // Assert that both values have been appended in the given order
        @SuppressWarnings("unchecked")
        List<ITypeFixedValue> storedValues =
                (List<ITypeFixedValue>) componentValueListField.get(typeFixedValue);

        assertNotNull("addComponentValue must store the values internally.", storedValues);
        assertEquals("Both component values have to be kept.", 2, storedValues.size());
        assertTrue("The first added value must be part of the stored values.",
                storedValues.contains(firstValue));
        assertTrue("The second added value must be part of the stored values.",
                storedValues.contains(secondValue));
        assertThat(storedValues, Matchers.contains(Matchers.sameInstance(firstValue),
                Matchers.sameInstance(secondValue)));
    }
}
