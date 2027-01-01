// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

// de.fhlintstone.generator.structuredefinition.code.TopLevelClass
// public ImmutableList<INestedClass> getNestedClasses()
// @Override
//     public ImmutableList<INestedClass> getNestedClasses() {
//         return ImmutableList.copyOf(this.nestedClassList);
//     }
public class TopLevelClass_getNestedClasses_1_SBTest {

    @Test
    public void testGetNestedClasses() throws Exception {
        INestedClass firstNestedClass = Mockito.mock(INestedClass.class);
        INestedClass secondNestedClass = Mockito.mock(INestedClass.class);

        TopLevelClass tested = Mockito.mock(TopLevelClass.class, Mockito.CALLS_REAL_METHODS);

        Field nestedClassListField = null;
        for (Class<?> currentClass = TopLevelClass.class;
             currentClass != null && nestedClassListField == null;
             currentClass = currentClass.getSuperclass()) {
            try {
                nestedClassListField = currentClass.getDeclaredField("nestedClassList");
            } catch (NoSuchFieldException ignored) {
                // look for the field in the next entry of the class hierarchy
            }
        }
        assertNotNull("TopLevelClass is expected to hold its nested classes in a 'nestedClassList' field",
                nestedClassListField);
        nestedClassListField.setAccessible(true);
        nestedClassListField.set(tested, ImmutableList.of(firstNestedClass, secondNestedClass));

        ImmutableList<INestedClass> nestedClasses = tested.getNestedClasses();

        assertThat(nestedClasses, Matchers.notNullValue());
        assertThat(nestedClasses, Matchers.contains(firstNestedClass, secondNestedClass));
        assertThat(nestedClasses.size(), Matchers.equalTo(2));

        try {
            nestedClasses.add(firstNestedClass);
            fail("getNestedClasses() must return an immutable list");
        } catch (UnsupportedOperationException expected) {
            // the returned list is a copy and therefore immutable
        }
    }
}
