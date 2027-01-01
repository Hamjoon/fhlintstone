// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.TypeName;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public TypeName getBackboneElementType()
public class FrameworkTypeLocatorR4_getBackboneElementType_4_STest {

    @Test
    public void testGetBackboneElementType() {
        // The locator needs a context provider to resolve the framework types.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // when
        TypeName backboneElementType = typeLocator.getBackboneElementType();

        // then: the locator must hand out a usable R4 type name for backbone elements
        assertThat(backboneElementType, Matchers.notNullValue());
        assertThat(backboneElementType, Matchers.instanceOf(TypeName.class));

        // the lookup is deterministic: repeated calls deliver the very same type
        assertThat(typeLocator.getBackboneElementType(), Matchers.equalTo(backboneElementType));
    }
}
