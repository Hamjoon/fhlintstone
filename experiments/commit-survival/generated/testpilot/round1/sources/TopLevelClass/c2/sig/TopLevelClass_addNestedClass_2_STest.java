// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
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
