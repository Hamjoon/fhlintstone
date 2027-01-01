package de.fhlintstone.accessors;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;


import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import org.junit.Test;

import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.BackboneType;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.CanonicalResource;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.ValueSet;

import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR5;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR5;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.model.DomainResourceAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.model.ExtensionAccessorR5;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR5;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import de.fhlintstone.accessors.model.TypeAccessorR5;
import de.fhlintstone.accessors.model.UriTypeAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;

/**
 * Test cases for {@link AccessorCacheR5}.
 */
public class AccessorCacheR5Test {

    private final AccessorCacheR5 cache = new AccessorCacheR5();

    @Test
    public void testNewInstance() {
        assertNotNull(new AccessorCacheR5());
        assertNotNull(cache);
    }

    @Test
    public void testGetAccessorForProperty() {
        final Property property = new Property();
        final IAccessor accessor = cache.getAccessor(property);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(PropertyAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(IAccessor.class));
    }

    @Test
    public void testGetAccessorForResourceHierarchy() {
        final CodeSystem codeSystem = new CodeSystem();
        final IAccessor accessor = cache.getAccessor(codeSystem);
        assertThat(accessor, Matchers.instanceOf(CodeSystemAccessorR5.class));
        // the most specialized matching case wins
        assertThat(accessor, Matchers.instanceOf(CanonicalResourceAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(MetadataResourceAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(DomainResourceAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(ResourceAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(ElementAccessorR5.class));
        assertThat(accessor, Matchers.instanceOf(BaseAccessorR5.class));

        final StructureDefinition structureDefinition = new StructureDefinition();
        final IAccessor sdAccessor = cache.getAccessor(structureDefinition);
        assertThat(sdAccessor, Matchers.instanceOf(StructureDefinitionAccessorR5.class));
        assertThat(sdAccessor, Matchers.instanceOf(CanonicalResourceAccessorR5.class));

        final ValueSet valueSet = new ValueSet();
        final IAccessor vsAccessor = cache.getAccessor(valueSet);
        assertThat(vsAccessor, Matchers.instanceOf(ValueSetAccessorR5.class));
        assertThat(vsAccessor, Matchers.instanceOf(MetadataResourceAccessorR5.class));

        final MetadataResource metadataResource = new MetadataResource();
        assertThat(cache.getAccessor(metadataResource), Matchers.instanceOf(MetadataResourceAccessorR5.class));

        final CanonicalResource canonicalResource = new CanonicalResource();
        assertThat(cache.getAccessor(canonicalResource), Matchers.instanceOf(CanonicalResourceAccessorR5.class));

        final DomainResource domainResource = new DomainResource();
        assertThat(cache.getAccessor(domainResource), Matchers.instanceOf(DomainResourceAccessorR5.class));
    }

    @Test
    public void testGetAccessorForCodeSystemComponents() {
        final IAccessor conceptDefinition =
                cache.getAccessor(new CodeSystem.ConceptDefinitionComponent());
        assertThat(conceptDefinition, Matchers.instanceOf(ConceptDefinitionComponentAccessorR5.class));
        assertThat(conceptDefinition, Matchers.instanceOf(BackboneElementAccessorR5.class));

        final IAccessor conceptProperty =
                cache.getAccessor(new CodeSystem.ConceptPropertyComponent());
        assertThat(conceptProperty, Matchers.instanceOf(ConceptPropertyComponentAccessorR5.class));
        assertThat(conceptProperty, Matchers.instanceOf(BackboneElementAccessorR5.class));
    }

    @Test
    public void testGetAccessorForValueSetComponents() {
        final IAccessor compose =
                cache.getAccessor(new ValueSet.ValueSetComposeComponent());
        assertThat(compose, Matchers.instanceOf(ValueSetComposeComponentAccessorR5.class));
        assertThat(compose, Matchers.instanceOf(BackboneElementAccessorR5.class));

        final IAccessor conceptSet =
                cache.getAccessor(new ValueSet.ConceptSetComponent());
        assertThat(conceptSet, Matchers.instanceOf(ConceptSetComponentAccessorR5.class));

        final IAccessor conceptReference =
                cache.getAccessor(new ValueSet.ConceptReferenceComponent());
        assertThat(conceptReference, Matchers.instanceOf(ConceptReferenceComponentAccessorR5.class));

        final IAccessor conceptSetFilter =
                cache.getAccessor(new ValueSet.ConceptSetFilterComponent());
        assertThat(conceptSetFilter, Matchers.instanceOf(ConceptSetFilterComponentAccessorR5.class));
    }

    @Test
    public void testGetAccessorForStructureDefinitionComponents() {
        final IAccessor differential =
                cache.getAccessor(new StructureDefinition.StructureDefinitionDifferentialComponent());
        assertThat(differential, Matchers.instanceOf(StructureDefinitionDifferentialComponentAccessorR5.class));
        assertThat(differential, Matchers.instanceOf(BackboneElementAccessorR5.class));

        final IAccessor snapshot =
                cache.getAccessor(new StructureDefinition.StructureDefinitionSnapshotComponent());
        assertThat(snapshot, Matchers.instanceOf(StructureDefinitionSnapshotComponentAccessorR5.class));
        assertThat(snapshot, Matchers.instanceOf(BackboneElementAccessorR5.class));
    }

    @Test
    public void testGetAccessorForBackboneElementsAndTypes() {
        final BackboneElement backboneElement = new BackboneElement();
        final IAccessor elementAccessor = cache.getAccessor(backboneElement);
        assertThat(elementAccessor, Matchers.instanceOf(BackboneElementAccessorR5.class));
        assertThat(elementAccessor, Matchers.instanceOf(ElementAccessorR5.class));

        final BackboneType backboneType = new BackboneType();
        final IAccessor typeAccessor = cache.getAccessor(backboneType);
        assertThat(typeAccessor, Matchers.instanceOf(BackboneTypeAccessorR5.class));
        assertThat(typeAccessor, Matchers.instanceOf(TypeAccessorR5.class));
        assertThat(typeAccessor, Matchers.instanceOf(ElementAccessorR5.class));
    }

    @Test
    public void testGetAccessorForElementDefinitionComponents() {
        final IAccessor elementDefinition =
                cache.getAccessor(new ElementDefinition());
        assertThat(elementDefinition, Matchers.instanceOf(ElementDefinitionAccessorR5.class));
        assertThat(elementDefinition, Matchers.instanceOf(BackboneTypeAccessorR5.class));

        final IAccessor binding =
                cache.getAccessor(new ElementDefinition.ElementDefinitionBindingComponent());
        assertThat(binding, Matchers.instanceOf(ElementDefinitionBindingComponentAccessorR5.class));
        assertThat(binding, Matchers.instanceOf(ElementAccessorR5.class));

        final IAccessor typeRef =
                cache.getAccessor(new ElementDefinition.TypeRefComponent());
        assertThat(typeRef, Matchers.instanceOf(ElementTypeRefComponentAccessorR5.class));
        assertThat(typeRef, Matchers.instanceOf(ElementAccessorR5.class));
    }

    @Test
    public void testGetAccessorForDataTypes() {
        final Extension extension = new Extension();
        final IAccessor extensionAccessor = cache.getAccessor(extension);
        assertThat(extensionAccessor, Matchers.instanceOf(ExtensionAccessorR5.class));
        assertThat(extensionAccessor, Matchers.instanceOf(TypeAccessorR5.class));

        final DataType dataType = new DataType();
        final IAccessor typeAccessor = cache.getAccessor(dataType);
        assertThat(typeAccessor, Matchers.instanceOf(TypeAccessorR5.class));
        assertThat(typeAccessor, Matchers.instanceOf(ElementAccessorR5.class));
    }

    @Test
    public void testGetAccessorForPrimitiveTypes() {
        final CanonicalType canonicalType = new CanonicalType();
        final IAccessor canonicalAccessor = cache.getAccessor(canonicalType);
        assertThat(canonicalAccessor, Matchers.instanceOf(CanonicalTypeAccessorR5.class));
        assertThat(canonicalAccessor, Matchers.instanceOf(UriTypeAccessorR5.class));
        assertThat(canonicalAccessor, Matchers.instanceOf(PrimitiveTypeAccessorR5.class));

        final UriType uriType = new UriType();
        final IAccessor uriAccessor = cache.getAccessor(uriType);
        assertThat(uriAccessor, Matchers.instanceOf(UriTypeAccessorR5.class));
        assertThat(uriAccessor, Matchers.instanceOf(PrimitiveTypeAccessorR5.class));

        final StringType stringType = new StringType("some value");
        final IAccessor primitiveAccessor = cache.getAccessor(stringType);
        assertThat(primitiveAccessor, Matchers.instanceOf(PrimitiveTypeAccessorR5.class));
        assertThat(primitiveAccessor, Matchers.instanceOf(TypeAccessorR5.class));
    }

    @Test
    public void testGetAccessorForElementAndBase() {
        final Element element = new Element();
        final IAccessor elementAccessor = cache.getAccessor(element);
        assertThat(elementAccessor, Matchers.instanceOf(ElementAccessorR5.class));
        assertThat(elementAccessor, Matchers.instanceOf(BaseAccessorR5.class));

        final Base base = new Base();
        final IAccessor baseAccessor = cache.getAccessor(base);
        assertThat(baseAccessor, Matchers.instanceOf(BaseAccessorR5.class));
    }

    @Test
    public void testGetAccessorWithExplicitType() {
        final ValueSet valueSet = new ValueSet();
        final IValueSetAccessor accessor = cache.getAccessor(valueSet, IValueSetAccessor.class);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ValueSetAccessorR5.class));

        final Property property = new Property();
        final IPropertyAccessor propertyAccessor = cache.getAccessor(property, IPropertyAccessor.class);
        assertNotNull(propertyAccessor);
        assertThat(propertyAccessor, Matchers.instanceOf(PropertyAccessorR5.class));

        final Element element = new Element();
        final IElementAccessor elementAccessor = cache.getAccessor(element, IElementAccessor.class);
        assertNotNull(elementAccessor);
        assertThat(elementAccessor, Matchers.instanceOf(ElementAccessorR5.class));

        final Base base = new Base();
        final IBaseAccessor baseAccessor = cache.getAccessor(base, IBaseAccessor.class);
        assertNotNull(baseAccessor);
        assertThat(baseAccessor, Matchers.instanceOf(BaseAccessorR5.class));

        final CanonicalType canonicalType = new CanonicalType();
        final ICanonicalTypeAccessor canonicalAccessor =
                cache.getAccessor(canonicalType, ICanonicalTypeAccessor.class);
        assertNotNull(canonicalAccessor);
        assertThat(canonicalAccessor, Matchers.instanceOf(CanonicalTypeAccessorR5.class));
    }

    @Test
    public void testGetAccessorIsRepeatable() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        final IAccessor first = cache.getAccessor(elementDefinition);
        final IAccessor second = cache.getAccessor(elementDefinition);
        assertNotNull(first);
        assertNotNull(second);
        assertThat(first, Matchers.instanceOf(ElementDefinitionAccessorR5.class));
        assertThat(second, Matchers.instanceOf(ElementDefinitionAccessorR5.class));
    }

    @Test
    public void testGetAccessorForUnsupportedObject() {
        final Object unsupported = new Object();
        try {
            final IAccessor accessor = cache.getAccessor(unsupported);
            fail("Expected an exception for unsupported object type, but got: " + accessor);
        } catch (final Exception expected) {
            assertNotNull(expected);
            assertTrue("Unexpected exception type: " + expected,
                    expected instanceof UnsupportedTypeException
                            || expected.getMessage() == null
                            || expected.toString().contains(UnsupportedTypeException.class.getSimpleName()));
        }
    }

    @Test
    public void testAllSupportedModelObjectsYieldNonNullAccessors() {
        final Object[] modelObjects = new Object[] {
                new Property(),
                new CodeSystem(),
                new StructureDefinition(),
                new ValueSet(),
                new MetadataResource(),
                new CanonicalResource(),
                new DomainResource(),
                new CodeSystem.ConceptDefinitionComponent(),
                new CodeSystem.ConceptPropertyComponent(),
                new ValueSet.ConceptReferenceComponent(),
                new ValueSet.ConceptSetComponent(),
                new ValueSet.ConceptSetFilterComponent(),
                new ValueSet.ValueSetComposeComponent(),
                new StructureDefinition.StructureDefinitionDifferentialComponent(),
                new StructureDefinition.StructureDefinitionSnapshotComponent(),
                new BackboneElement(),
                new ElementDefinition(),
                new ElementDefinition.ElementDefinitionBindingComponent(),
                new ElementDefinition.TypeRefComponent(),
                new BackboneType(),
                new Extension(),
                new CanonicalType(),
                new UriType(),
                new StringType(),
                new DataType(),
                new Element(),
                new Base()
        };

        for (final Object modelObject : modelObjects) {
            final IAccessor accessor = cache.getAccessor(modelObject);
            assertNotNull("No accessor for " + modelObject.getClass().getName(), accessor);
            assertTrue(accessor instanceof IAccessor);
        }
    }
}
