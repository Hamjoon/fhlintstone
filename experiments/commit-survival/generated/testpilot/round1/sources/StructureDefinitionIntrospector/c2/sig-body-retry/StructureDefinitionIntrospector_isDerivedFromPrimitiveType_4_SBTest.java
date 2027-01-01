// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

@RunWith(MockitoJUnitRunner.class)
public class StructureDefinitionIntrospector_isDerivedFromPrimitiveType_4_SBTest {

    /** Type code of a FHIR primitive type ("string"). */
    private static final String PRIMITIVE_TYPE_CODE = "string";

    /** Canonical structure definition reference of the FHIR primitive type "string". */
    private static final URI PRIMITIVE_TYPE_REFERENCE =
            URI.create("http://hl7.org/fhir/StructureDefinition/string");

    @Mock
    private IAccessorProvider accessorProvider;

    @Mock
    private IFrameworkTypeLocator frameworkTypeLocator;

    @Mock
    private IPackageRegistry packageRegistry;

    @InjectMocks
    private StructureDefinitionIntrospector introspector;

    @Test
    public void testIsDerivedFromPrimitiveType() throws Exception {
        // --- given an element definition with exactly one type code ("string") ---
        final IElementTypeRefComponentAccessor typeComponent =
                Mockito.mock(IElementTypeRefComponentAccessor.class);
        Mockito.lenient().when(typeComponent.getCode())
                .thenReturn(Optional.of(PRIMITIVE_TYPE_CODE));

        final IElementDefinitionAccessor elementDefinition =
                Mockito.mock(IElementDefinitionAccessor.class);
        // getType() returns an ImmutableList, therefore the stubbing is done with
        // doReturn(..) to avoid the generic type mismatch of thenReturn(..).
        Mockito.lenient().doReturn(List.of(typeComponent))
                .when(elementDefinition).getType();

        // The type locator resolves the type code to the canonical structure definition
        // reference of the primitive type and maps it onto java.lang.String, which is a
        // primitive type, therefore the element is derived from a primitive type.
        Mockito.lenient().doAnswer(invocation -> {
            final Object reference = URI.class.equals(invocation.getMethod().getReturnType())
                    ? PRIMITIVE_TYPE_REFERENCE
                    : PRIMITIVE_TYPE_REFERENCE.toString();
            return reference;
        }).when(frameworkTypeLocator).makeAbsoluteStructureDefinitionReference(Mockito.any());
        Mockito.lenient().doReturn(Optional.of(String.class))
                .when(frameworkTypeLocator).determineType(Mockito.any());
        Mockito.lenient().doReturn(true)
                .when(frameworkTypeLocator).isDerivedFromPrimitiveType(Mockito.any());

        // --- when the element is checked for being derived from a primitive type ---
        final boolean derivedFromPrimitiveType =
                introspector.isDerivedFromPrimitiveType(elementDefinition);

        // --- then the element is reported as being derived from a primitive type ---
        assertTrue(derivedFromPrimitiveType);
        assertThat(derivedFromPrimitiveType, Matchers.is(true));

        // The primitive type could be resolved directly, no structure definition had to be loaded.
        Mockito.verify(frameworkTypeLocator).isDerivedFromPrimitiveType(Mockito.any());
        Mockito.verify(accessorProvider, Mockito.never())
                .provideStructureDefinitionAccessor(Mockito.<URI>any());
    }
}
