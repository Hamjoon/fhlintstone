package de.fhlintstone.generator.structuredefinition.intermediate;

import com.squareup.javapoet.TypeName;
import de.fhlintstone.generator.structuredefinition.intermediate.TypeInformation;
import org.hl7.fhir.r4.model.IBaseResource;
import org.junit.Test;

import java.net.URI;
import java.util.Optional;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TypeInformation_addNestedType_6_SDTest {

    @Test
    public void testAddNestedType() {
        // given
        URI uri = URI.create("http://example.org/StructureDefinition/Test");
        IBaseResource baseResource = Mockito.mock(IBaseResource.class);
        TypeName typeName = TypeName.get(String.class);

        TypeInformation typeInformation = new TypeInformation(
                uri,
                baseResource,
                Optional.of("Test"),
                false,
                typeName,
                "Test",
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        ITypeInformation nestedType = Mockito.mock(ITypeInformation.class);

        // when
        typeInformation.addNestedType(nestedType);

        // then
        assertThat(typeInformation.getNestedTypes(), Matchers.hasItem(nestedType));
        assertEquals(1, typeInformation.getNestedTypes().size());
        assertSame(nestedType, typeInformation.getNestedTypes().get(0));
    }
}
