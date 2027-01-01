// Use this package and copy the imports your test needs.
package de.fhlintstone.fhir;

import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;

import java.util.List;
import java.util.Optional;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.UnresolvableURIException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_2_SBTest {

    @Test
    public void testGetClassAnnotationForFrameworkType() {
        // The method under test only inspects the given TypeName via reflection,
        // therefore a real-method mock is sufficient and independent of the
        // constructor requirements of the introspector.
        final StructureDefinitionIntrospector introspector =
                Mockito.mock(StructureDefinitionIntrospector.class, Mockito.CALLS_REAL_METHODS);

        // 1) A loadable class that carries none of the FHIR annotations
        //    (@ResourceDef, @DatatypeDef, @Block) results in an empty Optional.
        final Optional<ClassAnnotation> plainClassAnnotation =
                introspector.getClassAnnotationForFrameworkType(ClassName.get(String.class));
        assertNotNull("The returned value must never be null", plainClassAnnotation);
        assertEquals("A plain Java class must not be annotated", Optional.empty(), plainClassAnnotation);
        assertFalse("A plain Java class must not be annotated", plainClassAnnotation.isPresent());

        // 2) A class name that cannot be resolved (ClassNotFoundException) is
        //    treated as "no annotation present" instead of throwing.
        final Optional<ClassAnnotation> unknownClassAnnotation =
                introspector.getClassAnnotationForFrameworkType(
                        ClassName.get("de.fhlintstone.this.class.does.not.exist", "NoSuchFrameworkType"));
        assertNotNull("The returned value must never be null", unknownClassAnnotation);
        assertEquals("An unloadable class must yield an empty Optional",
                Optional.empty(), unknownClassAnnotation);

        // 3) Any TypeName that is not a ClassName cannot be inspected and is
        //    reported as unannotated as well.
        final TypeName parameterizedType = ClassName.get(List.class).parameterizedBy(String.class);
        assertFalse("The fixture type must not be a plain ClassName",
                parameterizedType instanceof ClassName);
        final Optional<ClassAnnotation> parameterizedAnnotation =
                introspector.getClassAnnotationForFrameworkType(parameterizedType);
        assertNotNull("The returned value must never be null", parameterizedAnnotation);
        assertEquals("Non ClassName types must yield an empty Optional",
                Optional.empty(), parameterizedAnnotation);

        // 4) Primitive types are not ClassNames either.
        final Optional<ClassAnnotation> primitiveAnnotation =
                introspector.getClassAnnotationForFrameworkType(TypeName.INT);
        assertThat(primitiveAnnotation, Matchers.equalTo(Optional.empty()));
    }
}
