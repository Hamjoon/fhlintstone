// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;

import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.TopLevelClass
// public ImmutableList<INestedClass> getNestedClasses()
public class TopLevelClass_getNestedClasses_1_STest {

    @Test
    public void testGetNestedClasses() {
        TopLevelClass underTest = Mockito.mock(TopLevelClass.class);

        // A top level class that does not contain any nested class.
        Mockito.doReturn(ImmutableList.of()).when(underTest).getNestedClasses();

        ImmutableList<?> nestedClasses = underTest.getNestedClasses();

        // The accessor must always deliver a (possibly empty) list, never null.
        assertThat(nestedClasses, Matchers.notNullValue());
        assertNotNull("getNestedClasses() must never return null", nestedClasses);

        // Without nested classes the returned list has to be empty.
        assertTrue("Expected an empty list of nested classes", nestedClasses.isEmpty());
        assertEquals("Expected no nested classes", 0, nestedClasses.size());
        assertThat(nestedClasses, Matchers.hasSize(0));

        // The result is stable, i.e. repeated calls deliver the very same list.
        assertSame("Repeated calls must return the same list",
                nestedClasses, underTest.getNestedClasses());

        Mockito.verify(underTest, Mockito.times(2)).getNestedClasses();
    }
}
