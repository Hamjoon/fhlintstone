// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors.implementations;

import com.squareup.javapoet.ArrayTypeName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

// de.fhlintstone.accessors.implementations.FrameworkTypeLocatorR4
// public Optional<TypeName> determinePrimitiveType(TypeName frameworkType)
public class FrameworkTypeLocatorR4_determinePrimitiveType_11_SBTest {

    @Test
    public void testDeterminePrimitiveType() {
        FrameworkTypeLocatorR4 locator =
                new FrameworkTypeLocatorR4(Mockito.mock(IContextProvider.class));

        // base64 binary data is represented by a byte array
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.BASE64_BINARY_TYPE),
                Matchers.equalTo(Optional.of(ArrayTypeName.of(TypeName.BYTE))));

        // boolean stays boolean
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.BOOLEAN_TYPE),
                Matchers.equalTo(Optional.of(TypeName.BOOLEAN)));

        // every integer like framework type is mapped to int
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.INTEGER_TYPE),
                Matchers.equalTo(Optional.of(TypeName.INT)));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.POSITIVE_INT_TYPE),
                Matchers.equalTo(Optional.of(TypeName.INT)));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.UNSIGNED_INT_TYPE),
                Matchers.equalTo(Optional.of(TypeName.INT)));

        // decimal is mapped to BigDecimal
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.DECIMAL_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(BigDecimal.class))));

        // all temporal framework types are mapped to java.util.Date
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.DATE_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(Date.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.DATE_TIME_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(Date.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.INSTANT_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(Date.class))));

        // everything else is mapped to String
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.STRING_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.CANONICAL_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.CODE_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.ID_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.MARKDOWN_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.OID_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.TIME_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.URI_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));
        assertThat(locator.determinePrimitiveType(FrameworkTypeLocatorR4.UUID_TYPE),
                Matchers.equalTo(Optional.of(TypeName.get(String.class))));

        // a type which isn't a known framework type has no primitive counterpart
        Optional<TypeName> unknown = locator.determinePrimitiveType(TypeName.get(Object.class));
        assertFalse("unknown framework types must not be mapped", unknown.isPresent());
        assertThat(unknown, Matchers.equalTo(Optional.<TypeName>empty()));
    }
}
