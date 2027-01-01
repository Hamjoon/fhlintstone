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

public class FrameworkTypeLocatorR4_getExtensionType_5_SBTest {

    @Test
    public void testGetExtensionType() {
        // Arrange: the locator only needs a context provider, which is not used
        // by getExtensionType(), so a plain mock is sufficient here.
        IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        FrameworkTypeLocatorR4 typeLocator = new FrameworkTypeLocatorR4(contextProvider);

        // Act
        TypeName extensionType = typeLocator.getExtensionType();

        // Assert
        assertThat(extensionType, Matchers.notNullValue());
        assertThat(extensionType, Matchers.instanceOf(ClassName.class));

        ClassName extensionClassName = (ClassName) extensionType;

        // The locator resolves the "Extension" annotation/type of the used framework.
        String canonicalName = extensionClassName.toString();
        assertThat(canonicalName, Matchers.endsWith(".Extension"));
        assertFalse("Expected a top level type without nested parts.",
                canonicalName.contains("$"));

        // Calling the method twice must deliver the very same type.
        assertThat(typeLocator.getExtensionType(), Matchers.equalTo(extensionType));
    }
}
