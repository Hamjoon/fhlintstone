// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import java.util.Optional;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import de.fhlintstone.fhir.StructureDefinitionIntrospector;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionIntrospector_getClassAnnotation_3_SBTest {

    @Test
    public void testGetClassAnnotation() throws Exception {
        // Arrange: the introspector only needs an accessor provider; for the extension
        // specific branches below the framework type locator is never consulted.
        IAccessorProvider accessorProvider = Mockito.mock(IAccessorProvider.class);
        StructureDefinitionIntrospector structureDefinitionIntrospector =
                new StructureDefinitionIntrospector(accessorProvider);

        // Act & assert: a complex extension is generated as a Block (see #171), so it
        // has to carry the BLOCK class annotation.
        IStructureDefinitionAccessor complexExtension = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(complexExtension.getExtensionType()).thenReturn(ExtensionType.COMPLEX);

        Optional<ClassAnnotation> complexExtensionResult =
                structureDefinitionIntrospector.getClassAnnotation(complexExtension);

        assertThat(complexExtensionResult.isPresent(), Matchers.is(true));
        assertThat(complexExtensionResult, Matchers.equalTo(Optional.of(ClassAnnotation.BLOCK)));
        assertEquals(ClassAnnotation.BLOCK, complexExtensionResult.get());

        // Act & assert: no class is generated for a simple extension, therefore no class
        // annotation is required at all.
        IStructureDefinitionAccessor simpleExtension = Mockito.mock(IStructureDefinitionAccessor.class);
        Mockito.when(simpleExtension.getExtensionType()).thenReturn(ExtensionType.SIMPLE);

        Optional<ClassAnnotation> simpleExtensionResult =
                structureDefinitionIntrospector.getClassAnnotation(simpleExtension);

        assertThat(simpleExtensionResult.isPresent(), Matchers.is(false));
        assertThat(simpleExtensionResult, Matchers.equalTo(Optional.empty()));
        assertFalse(simpleExtensionResult.isPresent());
    }
}
