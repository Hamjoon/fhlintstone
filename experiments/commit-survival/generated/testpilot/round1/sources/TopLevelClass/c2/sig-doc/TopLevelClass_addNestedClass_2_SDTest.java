// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
        INestedClass nestedClass = Mockito.mock(INestedClass.class);
        TopLevelClass topLevelClass = new TopLevelClass("OuterClass");

        // sanity check: nothing has been added yet
        assertThat(topLevelClass.getNestedClasses(), Matchers.empty());

        // when
        topLevelClass.addNestedClass(nestedClass);

        // then
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasItem(nestedClass));
        assertThat(topLevelClass.getNestedClasses(), Matchers.hasSize(1));
        assertSame(nestedClass, topLevelClass.getNestedClasses().get(0));
    }
}
