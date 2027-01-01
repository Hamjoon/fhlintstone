// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.TopLevelClass
// public ImmutableList<INestedClass> getNestedClasses()
// @Override
//     public ImmutableList<INestedClass> getNestedClasses() {
//         return ImmutableList.copyOf(this.nestedClassList);
//     }
public class TopLevelClass_getNestedClasses_1_SBTest {

    @Test
    public void testGetNestedClasses() throws Exception {
        // Real implementation is executed, no constructor side effects are triggered.
        TopLevelClass target = Mockito.mock(TopLevelClass.class, Mockito.CALLS_REAL_METHODS);

        INestedClass firstNestedClass = Mockito.mock(INestedClass.class);
        INestedClass secondNestedClass = Mockito.mock(INestedClass.class);

        List<INestedClass> nestedClassList = new ArrayList<>();
        nestedClassList.add(firstNestedClass);
        nestedClassList.add(secondNestedClass);

        Field nestedClassListField = TopLevelClass.class.getDeclaredField("nestedClassList");
        nestedClassListField.setAccessible(true);
        nestedClassListField.set(target, nestedClassList);

        ImmutableList<INestedClass> result = target.getNestedClasses();

        // All nested classes are returned, in their original order.
        assertNotNull(result);
        assertThat(result, Matchers.contains(firstNestedClass, secondNestedClass));

        // A defensive copy is handed out, not the internal list itself.
        assertNotSame(nestedClassList, result);

        // Changes of the internal list do not leak into the returned list.
        nestedClassList.clear();
        assertThat(result, Matchers.contains(firstNestedClass, secondNestedClass));

        // The returned list is immutable.
        try {
            result.add(Mockito.mock(INestedClass.class));
            fail("Expected an UnsupportedOperationException for an immutable list");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
