// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Answers;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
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
        // ClassData is abstract -> create an instance via a mock that executes the real methods
        ClassData classData = Mockito.mock(
                ClassData.class,
                Mockito.withSettings().defaultAnswer(Answers.CALLS_REAL_METHODS));

        IFixedValueRule ruleOne = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule ruleTwo = Mockito.mock(IFixedValueRule.class);

        // the mock is created without running a constructor, so make sure the backing list exists
        Field field = findField(ClassData.class, "fixedValueRuleList");
        assertNotNull("ClassData must provide a 'fixedValueRuleList' field", field);
        field.setAccessible(true);
        if (field.get(classData) == null) {
            field.set(classData, new ArrayList<IFixedValueRule>());
        }

        // when
        classData.addFixedValueRule(ruleOne);
        classData.addFixedValueRule(ruleTwo);

        // then - the rules are stored in the fixedValueRuleList, in insertion order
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
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
