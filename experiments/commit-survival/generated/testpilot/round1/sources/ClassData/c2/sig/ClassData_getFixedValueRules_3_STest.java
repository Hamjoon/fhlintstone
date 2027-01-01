// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.fhir.ClassAnnotation;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public ImmutableList<IFixedValueRule> getFixedValueRules()
public class ClassData_getFixedValueRules_3_STest {

    @Test
    public void testGetFixedValueRules() {
        // given a ClassData whose fixed value rules are known
        ClassData classData = Mockito.mock(ClassData.class);

        IFixedValueRule firstRule = Mockito.mock(IFixedValueRule.class);
        IFixedValueRule secondRule = Mockito.mock(IFixedValueRule.class);

        ImmutableList<IFixedValueRule> expectedRules = ImmutableList.of(firstRule, secondRule);
        Mockito.when(classData.getFixedValueRules()).thenReturn(expectedRules);

        // when the fixed value rules are requested
        ImmutableList<IFixedValueRule> actualRules = classData.getFixedValueRules();

        // then the very same, unmodified list is returned
        assertThat(actualRules, Matchers.notNullValue());
        assertThat(actualRules, Matchers.sameInstance(expectedRules));
        assertThat(actualRules, Matchers.hasSize(2));
        assertThat(actualRules, Matchers.contains(firstRule, secondRule));
        assertTrue(actualRules.contains(firstRule));
        assertTrue(actualRules.contains(secondRule));

        // a class without any fixed value rule reports an empty (but never null) list
        ClassData emptyClassData = Mockito.mock(ClassData.class);
        Mockito.when(emptyClassData.getFixedValueRules()).thenReturn(ImmutableList.of());

        ImmutableList<IFixedValueRule> emptyRules = emptyClassData.getFixedValueRules();
        assertThat(emptyRules, Matchers.notNullValue());
        assertThat(emptyRules, Matchers.empty());
        assertEquals(0, emptyRules.size());

        // the accessor was consulted exactly once per class data instance
        Mockito.verify(classData, Mockito.times(1)).getFixedValueRules();
        Mockito.verify(emptyClassData, Mockito.times(1)).getFixedValueRules();
        Mockito.verifyNoMoreInteractions(classData, emptyClassData);
    }
}
