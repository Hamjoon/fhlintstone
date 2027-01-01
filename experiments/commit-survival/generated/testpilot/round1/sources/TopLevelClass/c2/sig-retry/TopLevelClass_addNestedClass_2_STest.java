// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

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
        // TopLevelClass has no no-arg constructor: instances must be created through its builder
        TopLevelClass topLevelClass = TopLevelClass.builder().build();

        INestedClass firstNestedClass = Mockito.mock(INestedClass.class);
        INestedClass secondNestedClass = Mockito.mock(INestedClass.class);

        // when
        topLevelClass.addNestedClass(firstNestedClass);
        topLevelClass.addNestedClass(secondNestedClass);

        // then
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasItem(firstNestedClass));
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasItem(secondNestedClass));
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasSize(2));
    }
}
