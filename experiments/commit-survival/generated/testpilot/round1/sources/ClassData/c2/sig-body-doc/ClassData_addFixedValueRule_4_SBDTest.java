package de.fhlintstone.generator.structuredefinition.code;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassData_addFixedValueRule_4_SBDTest {

    @Test
    public void testAddFixedValueRule() throws Exception {
        // two distinct fixed value rules
        IFixedValueRule firstRule = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule secondRule = Mockito.mock(IFixedValueRule.class);

        // create a ClassData instance without invoking its constructor and let
        // the real implementation of addFixedValueRule be executed
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);

        // provide the internal storage the real method writes into
        Field fixedValueRuleListField = ClassData.class.getDeclaredField("fixedValueRuleList");
        fixedValueRuleListField.setAccessible(true);
        fixedValueRuleListField.set(classData, new ArrayList<IFixedValueRule>());

        // when
        classData.addFixedValueRule(firstRule);
        classData.addFixedValueRule(secondRule);

        // then both rules are stored, in insertion order
        Object storedRules = fixedValueRuleListField.get(classData);
        assertThat(storedRules, Matchers.instanceOf(List.class));

        List<?> rules = (List<?>) storedRules;
        assertThat(rules, Matchers.hasSize(2));
        assertThat(rules, Matchers.contains(firstRule, secondRule));
        assertSame(firstRule, rules.get(0));
        assertSame(secondRule, rules.get(1));
    }
}
