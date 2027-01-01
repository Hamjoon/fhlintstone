// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

// /**
//      * Adds a component of a complex fixed value to the parent value.
//      *
//      * @param value the value to add
//      */
// de.fhlintstone.generator.structuredefinition.intermediate.TypeFixedValue
// public void addComponentValue(ITypeFixedValue value)
// public void addComponentValue(ITypeFixedValue value) {
//         this.componentValueList.add(value);
//     }
public class TypeFixedValue_addComponentValue_3_SBDTest {

    @Test
    public void testAddComponentValue() throws Exception {
        // given
        TypeFixedValue typeFixedValue = new TypeFixedValue();
        ITypeFixedValue firstComponentValue = Mockito.mock(ITypeFixedValue.class);
        ITypeFixedValue secondComponentValue = Mockito.mock(ITypeFixedValue.class);

        // when
        typeFixedValue.addComponentValue(firstComponentValue);
        typeFixedValue.addComponentValue(secondComponentValue);

        // then
        List<?> componentValueList = readComponentValueList(typeFixedValue);
        assertNotNull("The component value list must exist.", componentValueList);
        assertThat(componentValueList, Matchers.hasSize(2));
        assertThat(componentValueList, Matchers.contains(firstComponentValue, secondComponentValue));
    }

    @SuppressWarnings("unchecked")
    private static List<?> readComponentValueList(TypeFixedValue typeFixedValue) {
        for (Class<?> currentClass = typeFixedValue.getClass(); currentClass != null; currentClass = currentClass.getSuperclass()) {
            try {
                Field componentValueListField = currentClass.getDeclaredField("componentValueList");
                componentValueListField.setAccessible(true);
                return (List<?>) componentValueListField.get(typeFixedValue);
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Could not read the component value list.", e);
            }
        }
        return null;
    }
}
