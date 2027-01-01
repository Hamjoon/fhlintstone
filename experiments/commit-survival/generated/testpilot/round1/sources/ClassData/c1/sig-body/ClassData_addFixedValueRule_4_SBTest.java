// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addFixedValueRule(IFixedValueRule rule)
// public void addFixedValueRule(IFixedValueRule rule) {
//         this.fixedValueRuleList.add(rule);
//     }
public class ClassData_addFixedValueRule_4_SBTest {

    @Test
    public void testAddFixedValueRule() throws Exception {
        // given
        ClassData classData = new ClassData();
        IFixedValueRule ruleOne = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule ruleTwo = Mockito.mock(IFixedValueRule.class);

        // when
        classData.addFixedValueRule(ruleOne);
        classData.addFixedValueRule(ruleTwo);

        // then - the rules are stored in the fixedValueRuleList, in insertion order
        Field field = findField(ClassData.class, "fixedValueRuleList");
        assertNotNull("ClassData must provide a 'fixedValueRuleList' field", field);
        field.setAccessible(true);

        Object fieldValue = field.get(classData);
        assertTrue("'fixedValueRuleList' must be a List", fieldValue instanceof List);

        @SuppressWarnings("unchecked")
        List<IFixedValueRule> fixedValueRuleList = (List<IFixedValueRule>) fieldValue;

        assertEquals(2, fixedValueRuleList.size());
        assertSame(ruleOne, fixedValueRuleList.get(0));
        assertSame(ruleTwo, fixedValueRuleList.get(1));
        assertThat(fixedValueRuleList, Matchers.hasItems(ruleOne, ruleTwo));
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchElementException ignored) {
                current = current.getSuperclass();
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
