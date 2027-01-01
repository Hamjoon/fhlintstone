// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class ClassData_addFixedValueRule_4_SBDTest {

    @Test
    public void testAddFixedValueRule() throws Exception {
        // Create a ClassData instance without invoking its constructor and let the
        // real implementation of addFixedValueRule run.
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);
        assertNotNull("ClassData instance must be created", classData);

        // Provide the internal rule list that addFixedValueRule writes into.
        Field ruleField = findField(ClassData.class, "fixedValueRuleList");
        assertNotNull("ClassData must declare the field 'fixedValueRuleList'", ruleField);
        ruleField.setAccessible(true);

        List<IFixedValueRule> fixedValueRuleList = new ArrayList<IFixedValueRule>();
        ruleField.set(classData, fixedValueRuleList);

        // The list is empty before the first rule is added.
        assertThat(fixedValueRuleList, Matchers.empty());

        IFixedValueRule firstRule = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule secondRule = Mockito.mock(IFixedValueRule.class);

        // Adding a single rule stores exactly that rule.
        classData.addFixedValueRule(firstRule);
        assertThat(fixedValueRuleList, Matchers.hasSize(1));
        assertThat(fixedValueRuleList, Matchers.contains(firstRule));

        // Adding a second rule appends it, keeping the insertion order.
        classData.addFixedValueRule(secondRule);
        assertThat(fixedValueRuleList, Matchers.hasSize(2));
        assertThat(fixedValueRuleList, Matchers.contains(firstRule, secondRule));
    }

    /**
     * Searches the given type and its super types for a declared field.
     */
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
