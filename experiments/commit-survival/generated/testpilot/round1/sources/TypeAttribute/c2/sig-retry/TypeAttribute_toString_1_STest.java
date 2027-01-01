// Use this package and copy the imports your test needs.
package de.fhlintstone.generator.structuredefinition.intermediate;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import com.google.common.collect.ImmutableList;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.generator.structuredefinition.intermediate.TypeAttribute
// public String toString()
public class TypeAttribute_toString_1_STest {

    @Test
    public void testToString() {
        // The only available constructor of TypeAttribute needs a complete set of
        // arguments, therefore every parameter has to be supplied explicitly.
        // A mocked accessor is used, so no real accessor implementation (and no
        // configuration file) is needed.
        IElementDefinitionAccessor accessor = Mockito.mock(IElementDefinitionAccessor.class);

        TypeAttribute attribute = new TypeAttribute(
                "myAttribute",   // identifying information of the attribute
                "myAttribute",
                "myAttribute",
                accessor,
                0,
                0,
                null,            // type name (not needed for the representation)
                ImmutableList.<IMappedType>of(),
                false,
                false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        String result = attribute.toString();

        // toString() must always deliver a usable representation ...
        assertNotNull("toString() must not return null", result);
        assertFalse("toString() must not return an empty String", result.isEmpty());

        // ... and it has to contain the identifying information of the attribute.
        assertThat(result, Matchers.containsString("myAttribute"));
    }
}
