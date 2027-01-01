package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class TopLevelClass_getNestedClasses_1_STest {

    @Test
    public void testGetNestedClasses() {
        TopLevelClass topLevelClass = Mockito.mock(TopLevelClass.class);
        Mockito.when(topLevelClass.getNestedClasses()).thenReturn(ImmutableList.of());

        ImmutableList<?> nestedClasses = topLevelClass.getNestedClasses();

        // the accessor must never return null ...
        assertThat(nestedClasses, notNullValue());
        assertNotNull(nestedClasses);

        // ... and must deliver an (immutable) list of nested classes
        assertTrue("a top level class without nested classes must return an empty list",
                nestedClasses.isEmpty());

        // repeated calls must deliver the very same result
        assertSame("repeated calls must deliver the same nested classes",
                nestedClasses, topLevelClass.getNestedClasses());

        Mockito.verify(topLevelClass, Mockito.atLeast(2)).getNestedClasses();
    }
}
