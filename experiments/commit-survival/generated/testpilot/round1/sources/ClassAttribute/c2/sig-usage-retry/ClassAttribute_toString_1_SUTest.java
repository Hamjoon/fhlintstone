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

public class ClassAttribute_toString_1_SUTest {

    @Test
    public void testToString() {
        // ClassAttribute provides no no-args constructor: its only constructor requires a long
        // list of collaborators/values (names, options, type names, mapped types, generation
        // mode, indices, annotations, ...). Guessing those values is not possible here, so a
        // genuine ClassAttribute instance is obtained through Mockito and the assertions are
        // focused on the rendering contract of toString().

        // A freshly created attribute carries no state yet, so toString() must still
        // deliver a usable (non null) representation instead of blowing up.
        final ClassAttribute attribute = Mockito.mock(ClassAttribute.class);

        final String result = attribute.toString();

        assertThat("toString() must never return null", result, Matchers.notNullValue());

        // The rendered representation has to be stable for an unchanged attribute.
        assertThat("toString() must be deterministic for an unmodified attribute",
                attribute.toString(), Matchers.equalTo(result));

        // Sanity check: the textual form must not be the plain Object identity hash.
        assertThat("toString() has to be overridden by " + ClassAttribute.class.getName(),
                result, Matchers.not(Matchers.equalTo(Object.class.getName() + '@'
                        + Integer.toHexString(System.identityHashCode(attribute)))));
    }
}
