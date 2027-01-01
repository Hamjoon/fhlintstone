// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public ImmutableList<IFixedValueRule> getFixedValueRules()
// @Override
//     public ImmutableList<IFixedValueRule> getFixedValueRules() {
//         return ImmutableList.copyOf(this.fixedValueRuleList);
//     }
public class ClassData_getFixedValueRules_3_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetFixedValueRules() throws Exception {
        // Instantiate without running the constructor and delegate to the real implementation.
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);

        // Locate the list that backs getFixedValueRules().
        Field fixedValueRuleList = null;
        for (Class<?> type = ClassData.class; type != null; type = type.getSuperclass()) {
            try {
                fixedValueRuleList = type.getDeclaredField("fixedValueRuleList");
                break;
            } catch (NoSuchFieldException ignored) {
                // continue with the next class of the hierarchy
            }
        }
        assertNotNull("ClassData#fixedValueRuleList was not found", fixedValueRuleList);
        fixedValueRuleList.setAccessible(true);

        // 1) no rules configured -> an empty, but never null, list is returned
        fixedValueRuleList.set(classData, new ArrayList<Object>());
        ImmutableList<?> emptyResult = classData.getFixedValueRules();
        assertNotNull("getFixedValueRules() must not return null", emptyResult);
        assertTrue("expected an empty list", emptyResult.isEmpty());
        assertTrue("expected an ImmutableList", emptyResult instanceof ImmutableList);

        // 2) configured rules are returned in their original order
        Object firstRule = new Object();
        Object secondRule = new Object();
        List<Object> rules = new ArrayList<Object>();
        rules.add(firstRule);
        rules.add(secondRule);
        fixedValueRuleList.set(classData, rules);

        List<?> result = classData.getFixedValueRules();
        assertThat((List<Object>) result, Matchers.contains(firstRule, secondRule));
        assertEquals(2, result.size());
        assertSame(firstRule, result.get(0));
        assertSame(secondRule, result.get(1));

        // 3) the returned list is a defensive copy of the internal list:
        //    changing the internal state afterwards must not influence the already returned list.
        rules.clear();
        assertEquals("the returned list must not change with the internal one",
                2, result.size());
        assertThat((List<Object>) result, Matchers.contains(firstRule, secondRule));

        //    swapping out the internal list must not influence the already returned list either
        List<Object> replacement = new ArrayList<Object>();
        replacement.add(new Object());
        fixedValueRuleList.set(classData, replacement);
        assertEquals("the returned list must not change with the internal one",
                2, result.size());
        assertThat((List<Object>) result, Matchers.contains(firstRule, secondRule));

        // 4) the returned list is unmodifiable
        boolean unmodifiable = false;
        try {
            ((List<Object>) result).add(firstRule);
        } catch (UnsupportedOperationException expected) {
            unmodifiable = true;
        }
        assertTrue("getFixedValueRules() should return an unmodifiable list", unmodifiable);
    }
}
