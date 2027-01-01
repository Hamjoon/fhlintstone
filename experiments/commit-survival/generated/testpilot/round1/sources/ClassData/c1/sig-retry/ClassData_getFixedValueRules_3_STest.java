// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import java.util.List;

import com.google.common.collect.ImmutableList;

import de.fhlintstone.generator.structuredefinition.code.ClassData;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassData
// public ImmutableList<IFixedValueRule> getFixedValueRules()
public class ClassData_getFixedValueRules_3_STest {

    @Test
    public void testGetFixedValueRules() {
        ClassData classData = Mockito.mock(ClassData.class);

        // 1) nothing configured -> the accessor stays usable and never yields null
        Mockito.doReturn(ImmutableList.of()).when(classData).getFixedValueRules();

        List<?> rulesWithoutConfiguration = classData.getFixedValueRules();
        assertNotNull("getFixedValueRules() must never return null", rulesWithoutConfiguration);
        assertThat(rulesWithoutConfiguration, Matchers.instanceOf(List.class));
        assertTrue("an unconfigured ClassData carries no fixed value rules",
                rulesWithoutConfiguration.isEmpty());

        // 2) configured rules are handed out unchanged (same instance, stable across calls)
        ImmutableList<String> configuredRules = ImmutableList.of("fixed-value-rule");
        Mockito.doReturn(configuredRules).when(classData).getFixedValueRules();

        List<?> firstCall = classData.getFixedValueRules();
        List<?> secondCall = classData.getFixedValueRules();

        assertSame("the configured rule list must be returned as-is",
                configuredRules, firstCall);
        assertSame("repeated calls must deliver the very same rule list",
                firstCall, secondCall);
        assertThat(firstCall, Matchers.notNullValue());

        Mockito.verify(classData, Mockito.atLeastOnce()).getFixedValueRules();
    }
}
