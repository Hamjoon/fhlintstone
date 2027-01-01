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
import java.lang.reflect.Method;
import java.util.List;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public void addFixedValueRule(IFixedValueRule rule)
// public void addFixedValueRule(IFixedValueRule rule) {
//         this.fixedValueRuleList.add(rule);
//     }
public class ClassData_addFixedValueRule_4_SBTest {

    @Test
    public void testAddFixedValueRule() throws Exception {
        ClassData classData = new ClassData();

        IFixedValueRule firstRule = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule secondRule = Mockito.mock(IFixedValueRule.class);

        List<IFixedValueRule> rulesBeforeAdding = readFixedValueRules(classData);
        assertThat("a fresh ClassData must not contain any fixed value rule",
                rulesBeforeAdding, Matchers.<IFixedValueRule>empty());

        classData.addFixedValueRule(firstRule);

        List<IFixedValueRule> rulesAfterFirstAdd = readFixedValueRules(classData);
        assertThat("the added rule must be stored", rulesAfterFirstAdd, Matchers.hasSize(1));
        assertThat(rulesAfterFirstAdd, Matchers.contains(firstRule));

        classData.addFixedValueRule(secondRule);

        List<IFixedValueRule> rulesAfterSecondAdd = readFixedValueRules(classData);
        assertThat("both added rules must be stored", rulesAfterSecondAdd, Matchers.hasSize(2));
        assertThat("the rules must be kept in insertion order",
                rulesAfterSecondAdd, Matchers.contains(firstRule, secondRule));
        assertTrue(rulesAfterSecondAdd.contains(firstRule));
        assertTrue(rulesAfterSecondAdd.contains(secondRule));
    }

    /**
     * Reads the internal fixed value rule list of the given {@link ClassData}, either through a
     * public getter or - as fallback - through the underlying field.
     */
    @SuppressWarnings("unchecked")
    private static List<IFixedValueRule> readFixedValueRules(ClassData classData) throws Exception {
        String[] candidateGetters = new String[] {"getFixedValueRuleList", "getFixedValueRules"};
        for (String getterName : candidateGetters) {
            try {
                Method getter = ClassData.class.getMethod(getterName);
                Object result = getter.invoke(classData);
                if (result instanceof List) {
                    return (List<IFixedValueRule>) result;
                }
            } catch (NoSuchMethodException expected) {
                // try the next candidate name
            }
        }

        for (Class<?> currentClass = ClassData.class; currentClass != null;
                currentClass = currentClass.getSuperclass()) {
            try {
                Field field = currentClass.getDeclaredField("fixedValueRuleList");
                field.setAccessible(true);
                Object result = field.get(classData);
                if (result instanceof List) {
                    return (List<IFixedValueRule>) result;
                }
            } catch (NoSuchFieldException expected) {
                // continue with the super class
            }
        }

        throw new AssertionError("Could not determine the fixed value rule list of "
                + ClassData.class.getName());
    }
}
