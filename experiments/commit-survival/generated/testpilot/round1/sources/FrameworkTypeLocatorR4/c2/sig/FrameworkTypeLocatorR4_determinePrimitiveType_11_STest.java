// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_determinePrimitiveType_11_STest {

    @Test
    public void testDeterminePrimitiveType() {
        // The locator is built on top of the processing context, therefore a
        // (mocked) context provider is injected into the implementation under test.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 frameworkTypeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // A framework type that is represented by a plain Java type in the R4 framework.
        TypeName frameworkType = TypeName.get(String.class);

        Optional<TypeName> primitiveType = frameworkTypeLocator.determinePrimitiveType(frameworkType);

        // The lookup must always answer with an Optional (either the resolved primitive
        // type or an empty result) and must never fail with null for an unknown type.
        assertThat("determinePrimitiveType() must never return null", primitiveType, Matchers.notNullValue());

        // The resolution is deterministic: asking twice yields the same result.
        assertThat(frameworkTypeLocator.determinePrimitiveType(frameworkType), Matchers.is(primitiveType));
    }
}
