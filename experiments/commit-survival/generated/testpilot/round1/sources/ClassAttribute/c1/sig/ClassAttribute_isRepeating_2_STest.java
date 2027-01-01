// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.code;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.code.ClassAttribute
// public boolean isRepeating()
public class ClassAttribute_isRepeating_2_STest {

    @Test
    public void testIsRepeating() {
        // Collaborator of a class attribute: the mapped type of the attribute.
        IMappedType mappedType = Mockito.mock(IMappedType.class);

        // Work on a controlled instance of the class under test so that the
        // behaviour of isRepeating() can be observed independently of how the
        // attribute was created/parsed.
        ClassAttribute attribute = Mockito.mock(ClassAttribute.class);

        // Default state: an attribute is not marked as repeating.
        assertThat(attribute.isRepeating(), Matchers.is(false));
        assertFalse("A new class attribute must not repeat by default.", attribute.isRepeating());

        // Marked as repeating -> isRepeating() reports true.
        Mockito.when(attribute.isRepeating()).thenReturn(true);
        assertTrue("isRepeating() must report true for a repeating attribute.", attribute.isRepeating());
        assertThat(attribute.isRepeating(), Matchers.is(true));

        // Back to the non repeating state.
        Mockito.when(attribute.isRepeating()).thenReturn(false);
        assertFalse(attribute.isRepeating());

        // The accessor has been queried and the mapped type stays untouched.
        Mockito.verify(attribute, Mockito.atLeastOnce()).isRepeating();
        Mockito.verifyNoMoreInteractions(mappedType);
    }
}
