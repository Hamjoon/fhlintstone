package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// /**
//      * Adds a nested class to the class.
//      *
//      * @param nestedClass the nestedClass to add
//      */
// de.fhlintstone.generator.structuredefinition.code.TopLevelClass
// public void addNestedClass(INestedClass nestedClass)
public class TopLevelClass_addNestedClass_2_SDTest {

    @Test
    public void testAddNestedClass() {
        // given
        TopLevelClass underTest = TopLevelClass.builder().build();
        INestedClass nestedClass = Mockito.mock(INestedClass.class);

        // when
        underTest.addNestedClass(nestedClass);

        // then
        assertThat(underTest.getNestedClasses(), Matchers.hasItem(nestedClass));
        assertThat(underTest.getNestedClasses(), Matchers.hasSize(1));
    }
}
