// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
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
    public void testGetFixedValueRules() throws Exception {
        // Real implementation is executed, but the instance is created without
        // invoking a constructor so that the internal state can be prepared.
        ClassData classData = Mockito.mock(ClassData.class, Mockito.CALLS_REAL_METHODS);

        Field fixedValueRuleListField = ClassData.class.getDeclaredField("fixedValueRuleList");
        fixedValueRuleListField.setAccessible(true);

        // --- no fixed value rules configured ---------------------------------
        fixedValueRuleListField.set(classData, ImmutableList.of());

        List<?> emptyRules = classData.getFixedValueRules();
        assertNotNull("getFixedValueRules() must never return null", emptyRules);
        assertTrue("an unconfigured ClassData must return an empty list", emptyRules.isEmpty());
        assertTrue("getFixedValueRules() must return an ImmutableList",
                emptyRules instanceof ImmutableList);

        // --- fixed value rules configured ------------------------------------
        List<Object> backingList = new ArrayList<Object>();
        backingList.add("rule-1");
        backingList.add("rule-2");
        fixedValueRuleListField.set(classData, backingList);

        @SuppressWarnings("unchecked")
        List<Object> rules = (List<Object>) (List<?>) classData.getFixedValueRules();

        assertNotNull("getFixedValueRules() must never return null", rules);
        assertEquals("every configured fixed value rule must be returned", 2, rules.size());
        assertThat(rules, Matchers.<Object>contains("rule-1", "rule-2"));
        assertTrue("getFixedValueRules() must return an ImmutableList", rules instanceof ImmutableList);

        // repeated calls deliver the very same content
        assertEquals(rules, classData.getFixedValueRules());

        // the returned list is a defensive copy of the internal state
        backingList.clear();
        assertEquals("the returned list must not change with the backing list", 2, rules.size());
        assertThat(rules, Matchers.<Object>contains("rule-1", "rule-2"));

        // ... and the returned list itself cannot be modified
        try {
            rules.add("rule-3");
            fail("the returned list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour of an ImmutableList
        }
        assertEquals(2, rules.size());
    }
}
