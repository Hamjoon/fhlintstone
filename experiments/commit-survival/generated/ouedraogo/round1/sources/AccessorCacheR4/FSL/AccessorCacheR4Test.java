package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.Before;
import org.junit.Test;

import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.model.ExtensionAccessorR4;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import de.fhlintstone.accessors.model.TypeAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;

/**
 * Tests for {@link AccessorCacheR4}.
 */
public class AccessorCacheR4Test {

    private AccessorCacheR4 cache;

    @Before
    public void setUp() {
        this.cache = new AccessorCacheR4();
    }

    @Test
    public void testConstructor() {
        final AccessorCacheR4 underTest = new AccessorCacheR4();
        assertThat(underTest, is(notNullValue()));
        assertThat(underTest, instanceOf(AccessorCache.class));
        assertThat(underTest, instanceOf(IAccessorCache.class));
    }

    @Test
    public void testGetAccessorForProperty() {
        final Property modelObject = new Property();
        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(PropertyAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForCodeSystem() {
        final CodeSystem modelObject = new CodeSystem();
        modelObject.setUrl("http://example.com/fhir/CodeSystem/test");

        final IAccessor result = cache.getAccessor(modelObject);

        // the most specific accessor wins
        assertThat(result, is(instanceOf(CodeSystemAccessorR4.class)));
        // and the complete chain of super types is respected
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        final StructureDefinition modelObject = new StructureDefinition();
        modelObject.setType("Patient");

        final IAccessor result = cache.getAccessor(modelObject);

        assertThat(result, is(instanceOf(StructureDefinitionAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));

        final StructureDefinitionAccessorR4 accessor = cache.getAccessor(modelObject, StructureDefinitionAccessorR4.class);
        assertThat(accessor.getType().orElse(null), is("Patient"));
    }

    @Test
    public void testGetAccessorForValueSet() {
        final ValueSet modelObject = new ValueSet();
        modelObject.setName("TestValueSet");

        final IAccessor result = cache.getAccessor(modelObject);

        assertThat(result, is(instanceOf(ValueSetAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForDomainResource() {
        final Patient patient = new Patient();
        assertThat(cache.getAccessor(patient), is(instanceOf(DomainResourceAccessorR4.class)));

        final Bundle bundle = new Bundle();
        assertThat(cache.getAccessor(bundle), is(instanceOf(DomainResourceAccessorR4.class)));

        // domain resources are resources as well
        assertThat(cache.getAccessor(patient), is(instanceOf(ResourceAccessorR4.class)));
        assertThat(cache.getAccessor(bundle), is(instanceOf(ResourceAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForConceptDefinitionComponent() {
        final ConceptDefinitionComponent modelObject = new ConceptDefinitionComponent();
        modelObject.setCode("code-a");
        modelObject.setDisplay("Code A");

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ConceptDefinitionComponentAccessorR4.class)));

        final ConceptDefinitionComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ConceptDefinitionComponentAccessorR4.class);
        assertThat(accessor.getCode().orElse(null), is("code-a"));
        assertThat(accessor.getDisplay().orElse(null), is("Code A"));
        assertThat(accessor.getChildConcept(), hasSize(0));
    }

    @Test
    public void testGetAccessorForConceptPropertyComponent() {
        final ConceptPropertyComponent modelObject = new ConceptPropertyComponent();
        modelObject.setCode("active");
        modelObject.setValue(new StringType("true"));

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ConceptPropertyComponentAccessorR4.class)));

        final ConceptPropertyComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ConceptPropertyComponentAccessorR4.class);
        assertThat(accessor.getCode().orElse(null), is("active"));
        assertThat(accessor.getValue().isPresent(), is(true));
        assertThat(accessor.getValue().get(), is(instanceOf(TypeAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForConceptReferenceComponent() {
        final ConceptReferenceComponent modelObject = new ConceptReferenceComponent();
        modelObject.setCode("code-b");

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ConceptReferenceComponentAccessorR4.class)));

        final ConceptReferenceComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ConceptReferenceComponentAccessorR4.class);
        assertThat(accessor.getCode().orElse(null), is("code-b"));
    }

    @Test
    public void testGetAccessorForConceptSetComponent() {
        final ConceptSetComponent modelObject = new ConceptSetComponent();
        modelObject.setSystem("http://example.com/fhir/CodeSystem/test");

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ConceptSetComponentAccessorR4.class)));

        final ConceptSetComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ConceptSetComponentAccessorR4.class);
        assertThat(accessor.getSystem().orElse(null), is("http://example.com/fhir/CodeSystem/test"));
        assertThat(accessor.getConcept(), hasSize(0));
        assertThat(accessor.getFilter(), hasSize(0));
        assertThat(accessor.getValueSet(), hasSize(0));
    }

    @Test
    public void testGetAccessorForConceptSetFilterComponent() {
        final ConceptSetFilterComponent modelObject = new ConceptSetFilterComponent();
        modelObject.setProperty("concept.code");
        modelObject.setValue("code-c");

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ConceptSetFilterComponentAccessorR4.class)));

        final ConceptSetFilterComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ConceptSetFilterComponentAccessorR4.class);
        assertThat(accessor.getProperty().orElse(null), is("concept.code"));
        assertThat(accessor.getValue().orElse(null), is("code-c"));
    }

    @Test
    public void testGetAccessorForStructureDefinitionDifferentialComponent() {
        final StructureDefinitionDifferentialComponent modelObject =
                new StructureDefinition.StructureDefinitionDifferentialComponent();

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(StructureDefinitionDifferentialComponentAccessorR4.class)));

        final StructureDefinitionDifferentialComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, StructureDefinitionDifferentialComponentAccessorR4.class);
        assertThat(accessor.getElement(), hasSize(0));
    }

    @Test
    public void testGetAccessorForStructureDefinitionSnapshotComponent() {
        final StructureDefinitionSnapshotComponent modelObject =
                new StructureDefinition.StructureDefinitionSnapshotComponent();

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(StructureDefinitionSnapshotComponentAccessorR4.class)));

        final StructureDefinitionSnapshotComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, StructureDefinitionSnapshotComponentAccessorR4.class);
        assertThat(accessor.getElement(), hasSize(0));
    }

    @Test
    public void testGetAccessorForValueSetComposeComponent() {
        final ValueSetComposeComponent modelObject = new ValueSet.ValueSetComposeComponent();

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ValueSetComposeComponentAccessorR4.class)));

        final ValueSetComposeComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ValueSetComposeComponentAccessorR4.class);
        assertThat(accessor.getInclude(), hasSize(0));
        assertThat(accessor.getExclude(), hasSize(0));
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        final ElementDefinition modelObject = new ElementDefinition();
        modelObject.setId("Patient.name");
        modelObject.setMin(0);
        modelObject.setMax("1");

        final IAccessor result = cache.getAccessor(modelObject);

        // ElementDefinition is more specific than BackboneType and Type
        assertThat(result, is(instanceOf(ElementDefinitionAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));

        final ElementDefinitionAccessorR4 accessor = cache.getAccessor(modelObject, ElementDefinitionAccessorR4.class);
        assertThat(accessor.getId().orElse(null), is("Patient.name"));
        assertThat(accessor.getMin().orElse(null), is(Integer.valueOf(0)));
        assertThat(accessor.getMax().orElse(null), is("1"));
        assertThat(accessor.getType(), hasSize(0));
    }

    @Test
    public void testGetAccessorForElementDefinitionBindingComponent() {
        final ElementDefinitionBindingComponent modelObject = new ElementDefinition.ElementDefinitionBindingComponent();
        modelObject.setValueSet("http://example.com/fhir/ValueSet/name-forms");

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ElementDefinitionBindingComponentAccessorR4.class)));

        final ElementDefinitionBindingComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ElementDefinitionBindingComponentAccessorR4.class);
        assertThat(accessor.getValueSet().orElse(null), is("http://example.com/fhir/ValueSet/name-forms"));
    }

    @Test
    public void testGetAccessorForElementTypeRefComponent() {
        final TypeRefComponent modelObject = new ElementDefinition.TypeRefComponent();
        modelObject.setCode("uri");

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ElementTypeRefComponentAccessorR4.class)));

        final ElementTypeRefComponentAccessorR4 accessor =
                cache.getAccessor(modelObject, ElementTypeRefComponentAccessorR4.class);
        assertThat(accessor.getCode().orElse(null), is("uri"));
        assertThat(accessor.getProfile(), hasSize(0));
    }

    @Test
    public void testGetAccessorForExtension() {
        final Extension modelObject = new Extension("http://example.com/fhir/StructureDefinition/ext", new StringType("value"));

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ExtensionAccessorR4.class)));
        assertThat(result, is(instanceOf(TypeAccessorR4.class)));
        assertThat(result, is(instanceOf(ElementAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForCanonicalType() {
        final CanonicalType modelObject = new CanonicalType("http://example.com/fhir/StructureDefinition/Patient");

        final IAccessor result = cache.getAccessor(modelObject);

        // CanonicalType is more specific than UriType and PrimitiveType
        assertThat(result, is(instanceOf(CanonicalTypeAccessorR4.class)));
        assertThat(result, is(instanceOf(UriTypeAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));

        final CanonicalTypeAccessorR4 accessor = cache.getAccessor(modelObject, CanonicalTypeAccessorR4.class);
        assertThat(accessor.getValue().orElse(null), is("http://example.com/fhir/StructureDefinition/Patient"));
    }

    @Test
    public void testGetAccessorForUriType() {
        final UriType modelObject = new UriType("http://example.com/fhir/CodeSystem/test");

        final IAccessor result = cache.getAccessor(modelObject);

        assertThat(result, is(instanceOf(UriTypeAccessorR4.class)));
        assertThat(result, is(instanceOf(PrimitiveTypeAccessorR4.class)));
        assertThat(result, is(instanceOf(TypeAccessorR4.class)));
        assertThat(result, is(instanceOf(ElementAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForPrimitiveType() {
        final PrimitiveType<String> modelObject = new StringType("some string");

        final IAccessor result = cache.getAccessor(modelObject);

        // plain primitive types are not uri nor canonical types
        assertThat(result, is(instanceOf(PrimitiveTypeAccessorR4.class)));
        assertThat(result, is(instanceOf(TypeAccessorR4.class)));
        assertThat(result, is(instanceOf(ElementAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));
    }

    @Test
    public void testGetAccessorForElement() {
        final Meta modelObject = new Meta();
        modelObject.setLastUpdated("2025-01-01T00:00:00Z");

        final IAccessor result = cache.getAccessor(modelObject);
        assertThat(result, is(instanceOf(ElementAccessorR4.class)));
        assertThat(result, is(instanceOf(BaseAccessorR4.class)));
    }

    @Test
    public void testTypedGetAccessorReturnsRequestedType() {
        final CodeSystem modelObject = new CodeSystem();

        final CodeSystemAccessorR4 accessor = cache.getAccessor(modelObject, CodeSystemAccessorR4.class);
        assertThat(accessor, is(instanceOf(CodeSystemAccessorR4.class)));

        final ValueSet valueSet = new ValueSet();
        assertThat(cache.getAccessor(valueSet, ValueSetAccessorR4.class), is(instanceOf(ValueSetAccessorR4.class)));

        final Patient patient = new Patient();
        assertThat(cache.getAccessor(patient, DomainResourceAccessorR4.class), is(instanceOf(DomainResourceAccessorR4.class)));
    }

    @Test
    public void testRepeatedCallsDeliverUsableAccessors() {
        final CodeSystem modelObject = new CodeSystem();
        modelObject.setUrl("http://example.com/fhir/CodeSystem/test");

        final IAccessor first = cache.getAccessor(modelObject);
        final IAccessor second = cache.getAccessor(modelObject);

        assertThat(first, is(notNullValue()));
        assertThat(second, is(notNullValue()));
        assertTrue(first instanceof CodeSystemAccessorR4);
        assertTrue(second instanceof CodeSystemAccessorR4);
    }

    @Test
    public void testDifferentModelObjectsAreHandledIndependently() {
        final CodeSystem codeSystem = new CodeSystem();
        final ValueSet valueSet = new ValueSet();
        final StructureDefinition structureDefinition = new StructureDefinition();
        final Patient patient = new Patient();

        assertThat(cache.getAccessor(codeSystem), is(instanceOf(CodeSystemAccessorR4.class)));
        assertThat(cache.getAccessor(valueSet), is(instanceOf(ValueSetAccessorR4.class)));
        assertThat(cache.getAccessor(structureDefinition), is(instanceOf(StructureDefinitionAccessorR4.class)));
        assertThat(cache.getAccessor(patient), is(instanceOf(DomainResourceAccessorR4.class)));
    }

    @Test
    public void testGetAccessorWithUnsupportedObjectType() {
        final Object unsupported = new Object();
        try {
            final IAccessor result = cache.getAccessor(unsupported);
            fail("Expected an exception for unsupported object type " + unsupported.getClass() + " but got " + result);
        } catch (final Exception e) {
            assertThat(e, is(notNullValue()));
        }
    }

    @Test
    public void testGetAccessorWithUnsupportedStringType() {
        try {
            final IAccessor result = cache.getAccessor("not a fhir object");
            fail("Expected an exception for unsupported object type String but got " + result);
        } catch (final Exception e) {
            assertThat(e, is(notNullValue()));
        }
    }

    @Test
    public void testCacheIsIndependentPerInstance() {
        final AccessorCacheR4 otherCache = new AccessorCacheR4();
        final CodeSystem modelObject = new CodeSystem();

        final IAccessor first = cache.getAccessor(modelObject);
        final IAccessor second = otherCache.getAccessor(modelObject);

        assertThat(first, is(instanceOf(CodeSystemAccessorR4.class)));
        assertThat(second, is(instanceOf(CodeSystemAccessorR4.class)));
    }
}
