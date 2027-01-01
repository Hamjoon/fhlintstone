// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link TopLevelClass#addNestedClass(INestedClass)}.
 */
public class TopLevelClass_addNestedClass_2_SBDTest {

    @Test
    public void testAddNestedClass() throws Exception {
        final TopLevelClass target = new TopLevelClass();
        final INestedClass nestedClass = Mockito.mock(INestedClass.class);

        target.addNestedClass(nestedClass);

        // Read the internal collection that holds the nested classes.
        final Field field = TopLevelClass.class.getDeclaredField("nestedClassList");
        field.setAccessible(true);
        final Object storedValue = field.get(target);

        assertNotNull("The nested class list must be initialised", storedValue);
        assertTrue("The nested class list must be a List", storedValue instanceof List);

        @SuppressWarnings("unchecked")
        final List<INestedClass> nestedClasses = (List<INestedClass>) storedValue;

        assertThat(nestedClasses, Matchers.<INestedClass>contains(nestedClass));
        assertEquals(1, nestedClasses.size());
        assertSame(nestedClass, nestedClasses.get(0));

        // Adding a second nested class appends it behind the first one.
        final INestedClass secondNestedClass = Mockito.mock(INestedClass.class);
        target.addNestedClass(secondNestedClass);

        assertThat(nestedClasses, Matchers.contains(nestedClass, secondNestedClass));
        assertEquals(2, nestedClasses.size());
    }
}
