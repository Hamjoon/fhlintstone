// Use this package and copy the imports your test needs.
package de.fhlintstone.accessors;

import de.fhlintstone.accessors.AccessorCacheR4B;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.model.ExtensionAccessorR4B;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import org.hl7.fhir.r4b.model.BackboneElement;
import org.hl7.fhir.r4b.model.BackboneType;
import org.hl7.fhir.r4b.model.CanonicalResource;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptSetComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.DomainResource;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.BindingComponent;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.Resource;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.DifferentialComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.SnapshotComponent;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ComposeComponent;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class AccessorCacheR4B_provideCacheLoader_1_SBTest {

    @Test
    public void testProvideCacheLoader() throws Exception {
        final AccessorCacheR4B underTest = new AccessorCacheR4B();

        final var cacheLoader = underTest.provideCacheLoader();
        assertNotNull("provideCacheLoader() must deliver a cache loader", cacheLoader);

        // ------------------------------------------------------------------
        // resources
        // ------------------------------------------------------------------
        assertThat(cacheLoader.load(Mockito.mock(CodeSystem.class)),
                Matchers.instanceOf(CodeSystemAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(StructureDefinition.class)),
                Matchers.instanceOf(StructureDefinitionAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(ValueSet.class)),
                Matchers.instanceOf(ValueSetAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(CanonicalResource.class)),
                Matchers.instanceOf(CanonicalResourceAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(DomainResource.class)),
                Matchers.instanceOf(DomainResourceAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(Resource.class)),
                Matchers.instanceOf(ResourceAccessorR4B.class));

        // ------------------------------------------------------------------
        // backbone elements / components
        // ------------------------------------------------------------------
        assertThat(cacheLoader.load(Mockito.mock(Property.class)),
                Matchers.instanceOf(PropertyAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(ConceptDefinitionComponent.class)),
                Matchers.instanceOf(ConceptDefinitionComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(ConceptPropertyComponent.class)),
                Matchers.instanceOf(ConceptPropertyComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(ConceptReferenceComponent.class)),
                Matchers.instanceOf(ConceptReferenceComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(ConceptSetComponent.class)),
                Matchers.instanceOf(ConceptSetComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(ConceptSetFilterComponent.class)),
                Matchers.instanceOf(ConceptSetFilterComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(DifferentialComponent.class)),
                Matchers.instanceOf(StructureDefinitionDifferentialComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(SnapshotComponent.class)),
                Matchers.instanceOf(StructureDefinitionSnapshotComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(ComposeComponent.class)),
                Matchers.instanceOf(ValueSetComposeComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(BackboneElement.class)),
                Matchers.instanceOf(BackboneElementAccessorR4B.class));

        // ------------------------------------------------------------------
        // structure definition internals
        // ------------------------------------------------------------------
        assertThat(cacheLoader.load(Mockito.mock(ElementDefinition.class)),
                Matchers.instanceOf(ElementDefinitionAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(BindingComponent.class)),
                Matchers.instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(TypeRefComponent.class)),
                Matchers.instanceOf(ElementTypeRefComponentAccessorR4B.class));

        // ------------------------------------------------------------------
        // types
        // ------------------------------------------------------------------
        assertThat(cacheLoader.load(Mockito.mock(BackboneType.class)),
                Matchers.instanceOf(BackboneTypeAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(Extension.class)),
                Matchers.instanceOf(ExtensionAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(CanonicalType.class)),
                Matchers.instanceOf(CanonicalTypeAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(UriType.class)),
                Matchers.instanceOf(UriTypeAccessorR4B.class));
        assertThat(cacheLoader.load(Mockito.mock(DataType.class)),
                Matchers.instanceOf(TypeAccessorR4B.class));

        // ------------------------------------------------------------------
        // base model types
        // ------------------------------------------------------------------
        assertThat(cacheLoader.load(Mockito.mock(Element.class)),
                Matchers.instanceOf(ElementAccessorR4B.class));
    }
}
