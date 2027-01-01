package de.fhlintstone.fhir;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.generator.GeneratorException;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;

public class StructureDefinitionIntrospector_isDerivedFromPrimitiveType_4_STest {

    @Test
    public void testIsDerivedFromPrimitiveType() throws Exception {
        // given
        final IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        final StructureDefinitionIntrospector introspector = new StructureDefinitionIntrospector(accessorProvider);

        final IElementDefinitionAccessor elementDefinition = Mockito.mock(IElementDefinitionAccessor.class);
        final IElementTypeRefComponentAccessor typeRef = Mockito.mock(IElementTypeRefComponentAccessor.class);

        // the element refers to the FHIR primitive type "string"
        Mockito.when(elementDefinition.getTypeRef()).thenReturn(typeRef);
        Mockito.when(typeRef.getCode()).thenReturn("string");

        // when
        final boolean derivedFromPrimitiveType = introspector.isDerivedFromPrimitiveType(elementDefinition);

        // then
        assertThat(derivedFromPrimitiveType, Matchers.is(true));
        Mockito.verify(elementDefinition).getTypeRef();
    }
}
