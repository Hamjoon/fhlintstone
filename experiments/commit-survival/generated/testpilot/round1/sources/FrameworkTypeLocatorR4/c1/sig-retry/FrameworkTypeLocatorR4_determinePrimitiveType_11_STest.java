// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name,
// qualify it with the declaring outer class.
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public Optional<TypeName> determinePrimitiveType(TypeName frameworkType)
public class FrameworkTypeLocatorR4_determinePrimitiveType_11_STest {

    @Test
    public void testDeterminePrimitiveType() {
        // The locator needs a context provider to resolve the framework (FHIR R4) types.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // A framework type that is a primitive datatype ("string") has to be detected
        // and has to be reported back as primitive type.
        TypeName primitiveTypeName = new TypeName("string");
        Optional<TypeName> determinedPrimitiveType = typeLocator.determinePrimitiveType(primitiveTypeName);

        assertThat("A primitive framework type must be detected as primitive type.",
                determinedPrimitiveType.isPresent(), Matchers.is(true));
        assertThat("The detected primitive type has to be the given framework type.",
                determinedPrimitiveType.get(), Matchers.equalTo(primitiveTypeName));

        // A framework type that is no primitive datatype (a complex type) must not be
        // reported as primitive type.
        TypeName complexTypeName = new TypeName("Patient");
        Optional<TypeName> determinedComplexType = typeLocator.determinePrimitiveType(complexTypeName);

        assertThat("A complex framework type must not be detected as primitive type.",
                determinedComplexType.isPresent(), Matchers.is(false));
    }
}
