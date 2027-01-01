// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import static org.junit.Assert.*;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import org.mockito.Mockito;

/**
 * Unit test for {@link FrameworkTypeLocatorR4#isDerivedFromPrimitiveType(TypeName)}.
 *
 * <p>The locator has to distinguish between types that are backed by one of the
 * primitive datatypes of the framework (e.g. {@code string}) and types that are
 * complex types / resources (e.g. {@code Patient}).</p>
 */
public class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_10_STest {

    @Test
    public void testIsDerivedFromPrimitiveType() {
        // given
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        TypeName primitiveTypeName = new TypeName("string");
        TypeName complexTypeName = new TypeName("Patient");

        // when / then
        // a type that is represented by a primitive datatype is reported as primitive
        assertThat(typeLocator.isDerivedFromPrimitiveType(primitiveTypeName), Matchers.is(true));

        // a complex type is not derived from a primitive datatype
        assertThat(typeLocator.isDerivedFromPrimitiveType(complexTypeName), Matchers.is(false));

        // sanity check: the locator stays usable after the queries above
        assertNotNull(typeLocator);
        assertThat(typeLocator.isDerivedFromPrimitiveType(primitiveTypeName), Matchers.is(true));
    }
}
