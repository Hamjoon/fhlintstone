// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.TopLevelClass
// public void addNestedClass(INestedClass nestedClass)
public class TopLevelClass_addNestedClass_2_STest {

    @Test
    public void testAddNestedClass() {
        // given
        TopLevelClass topLevelClass = new TopLevelClass();
        INestedClass nestedClass = Mockito.mock(INestedClass.class);

        // when
        topLevelClass.addNestedClass(nestedClass);

        // then
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasItem(nestedClass));
        assertTrue(topLevelClass.getNestedClasses().contains(nestedClass));
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasSize(1));
    }
}
