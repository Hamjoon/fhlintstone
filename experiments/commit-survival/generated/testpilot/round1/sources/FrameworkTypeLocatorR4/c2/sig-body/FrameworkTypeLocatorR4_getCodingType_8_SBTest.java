// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FrameworkTypeLocatorR4_getCodingType_8_SBTest {

    @Test
    public void testGetCodingType() {
        // Arrange: the locator only needs a context provider, which is not used
        // by getCodingType(), so a plain mock is sufficient.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 fixture = new FrameworkTypeLocatorR4(contextProvider);

        // Act
        TypeName codingType = fixture.getCodingType();

        // Assert: the coding type is resolved to the (class based) Coding type name
        assertNotNull("getCodingType() must not return null", codingType);
        assertThat(codingType, Matchers.instanceOf(ClassName.class));

        ClassName className = (ClassName) codingType;
        assertThat(className.getSimpleName(), Matchers.is("Coding"));
        assertThat(className.toString(), Matchers.endsWith(".Coding"));

        // Calling it again yields the same, stable type name
        assertThat(fixture.getCodingType(), Matchers.equalTo(codingType));
    }
}
