// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

// de.fhlintstone.generator.structuredefinition.code.TopLevelClass
// public void addNestedClass(INestedClass nestedClass)
// public void addNestedClass(INestedClass nestedClass) {
//         this.nestedClassList.add(nestedClass);
//     }
public class TopLevelClass_addNestedClass_2_SBTest {

    @Test
    public void testAddNestedClass() throws Exception {
        final TopLevelClass topLevelClass = new TopLevelClass();
        final INestedClass firstNestedClass = Mockito.mock(INestedClass.class);
        final INestedClass secondNestedClass = Mockito.mock(INestedClass.class);

        // Access the internal collection that addNestedClass(...) writes into.
        final Field nestedClassListField = TopLevelClass.class.getDeclaredField("nestedClassList");
        nestedClassListField.setAccessible(true);
        final Object storedValue = nestedClassListField.get(topLevelClass);
        assertThat(storedValue, Matchers.instanceOf(Collection.class));

        @SuppressWarnings("unchecked")
        final Collection<Object> nestedClasses = (Collection<Object>) storedValue;

        // Nothing has been registered yet.
        assertThat(nestedClasses.size(), Matchers.is(0));

        // Adding a single nested class stores exactly that instance.
        topLevelClass.addNestedClass(firstNestedClass);
        assertThat(nestedClasses.size(), Matchers.is(1));
        assertThat(nestedClasses.contains(firstNestedClass), Matchers.is(true));
        assertSame(firstNestedClass, nestedClasses.iterator().next());

        // Adding a further nested class keeps the previous entry and appends the new one.
        topLevelClass.addNestedClass(secondNestedClass);
        assertThat(nestedClasses.size(), Matchers.is(2));
        assertThat(nestedClasses.contains(firstNestedClass), Matchers.is(true));
        assertThat(nestedClasses.contains(secondNestedClass), Matchers.is(true));

        // The stored elements are the very instances that were handed over.
        int index = 0;
        for (Object element : nestedClasses) {
            if (index == 0) {
                assertSame(firstNestedClass, element);
            } else {
                assertSame(secondNestedClass, element);
            }
            index++;
        }

        // None of the calls touch the mocked nested classes themselves.
        Mockito.verifyNoMoreInteractions(firstNestedClass, secondNestedClass);
    }
}
