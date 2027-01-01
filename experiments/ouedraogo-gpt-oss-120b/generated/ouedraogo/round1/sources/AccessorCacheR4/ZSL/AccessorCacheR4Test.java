package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4;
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
import de.fhlintstone.accessors.model.MetadataResourceAccessorR4;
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
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import de.fhlintstone.accessors.UnsupportedTypeException;

import org.hl7.fhir.r4.model.*;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Optional;

/**
 * JUnit‑4 test suite for {@link AccessorCacheR4}.
 *
 * The tests focus on the {@code provideCacheLoader()} logic – i.e. that the
 * correct {@link IAccessor} implementation is returned for each supported FHIR
 * model class and that an {@link UnsupportedTypeException} is thrown for
 * unknown types.
 *
 * No mocking frameworks are used; real FHIR model objects are instantiated
 * directly.
 */
public class AccessorCacheR4Test {

    private final AccessorCacheR4 cache = new AccessorCacheR4();

    /** Helper that asserts the accessor type and returns the casted instance. */
    private <T extends IAccessor> T assertAccessorType(Object model, Class<T> expectedClass) {
        IAccessor accessor = cache.getAccessor(model);
        assertNotNull("Accessor should not be null", accessor);
        assertTrue("Accessor should be instance of " + expectedClass.getSimpleName(),
                expectedClass.isInstance(accessor));
        return expectedClass.cast(accessor);
    }

    @Test
    public void testPropertyAccessorReturned() {
        Property property = new Property("myName", "String", "A test property", 0, 1);
        PropertyAccessorR4 accessor = assertAccessorType(property, PropertyAccessorR4.class);
        assertEquals("myName", accessor.getName());
        assertEquals("String", accessor.getTypeCode());
        assertEquals("A test property", accessor.getDefinition());
        assertEquals(0, accessor.getMinCardinality());
        assertEquals(1, accessor.getMaxCardinality());
        // The accessor should be cache‑consistent
        PropertyAccessorR4 same = cache.getAccessor(property, PropertyAccessorR4.class);
        assertSame(accessor, same);
    }

    @Test
    public void testCodeSystemAccessorReturnedAndFields() {
        CodeSystem cs = new CodeSystem();
        cs.setName("TestCS");
        cs.setUrl("http://example.org/cs");
        cs.setDescription("A test code system");

        CodeSystemAccessorR4 accessor = assertAccessorType(cs, CodeSystemAccessorR4.class);
        assertEquals(Optional.of("TestCS"), accessor.getName());
        assertEquals(Optional.of("http://example.org/cs"), accessor.getUrl());
        assertEquals(Optional.of("A test code system"), accessor.getDescription());

        // empty concept list initially
        assertTrue(accessor.getConcept().isEmpty());
    }

    @Test
    public void testStructureDefinitionAccessorReturned() {
        StructureDefinition sd = new StructureDefinition();
        sd.setName("MySD");
        sd.setUrl("http://example.org/sd");
        sd.setDescription("Desc");
        sd.setType("Patient");
        sd.setBaseDefinition("http://hl7.org/fhir/StructureDefinition/DomainResource");

        StructureDefinitionAccessorR4 accessor = assertAccessorType(sd, StructureDefinitionAccessorR4.class);
        assertEquals(Optional.of("MySD"), accessor.getName());
        assertEquals(Optional.of("http://example.org/sd"), accessor.getUrl());
        assertEquals(Optional.of("Desc"), accessor.getDescription());
        assertEquals(Optional.of("Patient"), accessor.getType());
        assertEquals(Optional.of("http://hl7.org/fhir/StructureDefinition/DomainResource"),
                accessor.getBaseDefinition());
    }

    @Test
    public void testValueSetAccessorReturned() {
        ValueSet vs = new ValueSet();
        vs.setName("MyVS");
        vs.setUrl("http://example.org/vs");
        vs.setDescription("ValueSet description");

        ValueSetAccessorR4 accessor = assertAccessorType(vs, ValueSetAccessorR4.class);
        assertEquals(Optional.of("MyVS"), accessor.getName());
        assertEquals(Optional.of("http://example.org/vs"), accessor.getUrl());
        assertEquals(Optional.of("ValueSet description"), accessor.getDescription());
        assertFalse(accessor.getCompose().isPresent());
    }

    @Test
    public void testDomainResourceAccessorReturned() {
        // Patient is a concrete subclass of DomainResource
        Patient patient = new Patient();
        patient.setId("patient-1");
        DomainResourceAccessorR4 accessor = assertAccessorType(patient, DomainResourceAccessorR4.class);
        assertEquals(Optional.of("patient-1"), accessor.getId());
    }

    @Test
    public void testResourceAccessorReturned() {
        // Medication is a concrete subclass of Resource (and also a DomainResource)
        Medication med = new Medication();
        med.setId("med-1");
        ResourceAccessorR4 accessor = assertAccessorType(med, ResourceAccessorR4.class);
        assertEquals(Optional.of("med-1"), accessor.getId());
    }

    @Test
    public void testBackboneElementAccessorReturned() {
        // ConceptDefinitionComponent extends BackboneElement
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent();
        comp.setCode("code1");
        comp.setDisplay("display1");

        ConceptDefinitionComponentAccessorR4 accessor =
                assertAccessorType(comp, ConceptDefinitionComponentAccessorR4.class);
        assertEquals(Optional.of("code1"), accessor.getCode());
        assertEquals(Optional.of("display1"), accessor.getDisplay());
        // verify that it also implements the BackboneElement accessor marker interface
        assertTrue(accessor instanceof IBackboneElementAccessor);
    }

    @Test
    public void testBackboneTypeAccessorReturned() {
        // ElementDefinition extends BackboneType
        ElementDefinition ed = new ElementDefinition();
        ed.setId("ed1");
        ElementDefinitionAccessorR4 accessor = assertAccessorType(ed, ElementDefinitionAccessorR4.class);
        assertEquals(Optional.of("ed1"), accessor.getId());
        assertTrue(accessor instanceof IBackboneTypeAccessor);
    }

    @Test
    public void testElementAccessorReturned() {
        Element element = new Element();
        element.setId("elem1");
        ElementAccessorR4 accessor = assertAccessorType(element, ElementAccessorR4.class);
        assertEquals(Optional.of("elem1"), accessor.getId());
        assertTrue(accessor instanceof IElementAccessor);
    }

    @Test
    public void testBaseAccessorReturned() {
        // Base is abstract – we use a concrete subclass (Patient)
        Patient patient = new Patient();
        patient.setId("base-patient");
        BaseAccessorR4 accessor = assertAccessorType(patient, BaseAccessorR4.class);
        assertEquals(Optional.of("base-patient"), accessor.getId());
        assertTrue(accessor instanceof IBaseAccessor);
    }

    @Test
    public void testCanonicalTypeAccessorReturned() {
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        CanonicalTypeAccessorR4 accessor = assertAccessorType(ct, CanonicalTypeAccessorR4.class);
        assertEquals(Optional.of("http://example.org/canonical"), accessor.getValue());
    }

    @Test
    public void testUriTypeAccessorReturned() {
        UriType uri = new UriType("http://example.org/uri");
        UriTypeAccessorR4 accessor = assertAccessorType(uri, UriTypeAccessorR4.class);
        assertEquals(Optional.of("http://example.org/uri"), accessor.getValue());
    }

    @Test
    public void testPrimitiveTypeAccessorReturned() {
        StringType str = new StringType("hello");
        PrimitiveTypeAccessorR4<String> accessor = assertAccessorType(str, PrimitiveTypeAccessorR4.class);
        // The accessor is a PrimitiveTypeAccessor, we only verify that it is present
        assertNotNull(accessor);
    }

    @Test
    public void testExtensionAccessorReturned() {
        Extension ext = new Extension("http://example.org/ext", new StringType("value"));
        ExtensionAccessorR4 accessor = assertAccessorType(ext, ExtensionAccessorR4.class);
        assertEquals(Optional.of("http://example.org/ext"), accessor.getUrl());
    }

    @Test
    public void testConceptPropertyComponentAccessorReturned() {
        ConceptPropertyComponent prop = new ConceptPropertyComponent();
        prop.setCode("propCode");
        prop.setValue(new StringType("propValue"));
        ConceptPropertyComponentAccessorR4 accessor =
                assertAccessorType(prop, ConceptPropertyComponentAccessorR4.class);
        assertEquals(Optional.of("propCode"), accessor.getCode());
        assertTrue(accessor.getValue().isPresent());
    }

    @Test
    public void testConceptReferenceComponentAccessorReturned() {
        ConceptReferenceComponent cref = new ConceptReferenceComponent();
        cref.setCode("refCode");
        cref.setDisplay("refDisplay");
        ConceptReferenceComponentAccessorR4 accessor =
                assertAccessorType(cref, ConceptReferenceComponentAccessorR4.class);
        assertEquals(Optional.of("refCode"), accessor.getCode());
        assertEquals(Optional.of("refDisplay"), accessor.getDisplay());
    }

    @Test
    public void testConceptSetComponentAccessorReturned() {
        ConceptSetComponent cset = new ConceptSetComponent();
        cset.setSystem("http://example.org/system");
        ConceptSetComponentAccessorR4 accessor =
                assertAccessorType(cset, ConceptSetComponentAccessorR4.class);
        assertEquals(Optional.of("http://example.org/system"), accessor.getSystem());
        assertTrue(accessor.getConcept().isEmpty());
        assertTrue(accessor.getFilter().isEmpty());
        assertTrue(accessor.getValueSet().isEmpty());
    }

    @Test
    public void testConceptSetFilterComponentAccessorReturned() {
        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setOp(ConceptSetFilterComponent.FilterOperator.EQUAL);
        filter.setProperty("prop");
        filter.setValue("val");
        ConceptSetFilterComponentAccessorR4 accessor =
                assertAccessorType(filter, ConceptSetFilterComponentAccessorR4.class);
        assertEquals(Optional.of(FilterOperator.EQUAL), accessor.getOp());
        assertEquals(Optional.of("prop"), accessor.getProperty());
        assertEquals(Optional.of("val"), accessor.getValue());
    }

    @Test
    public void testStructureDefinitionDifferentialComponentAccessorReturned() {
        StructureDefinitionDifferentialComponent diff = new StructureDefinitionDifferentialComponent();
        StructureDefinitionDifferentialComponentAccessorR4 accessor =
                assertAccessorType(diff, StructureDefinitionDifferentialComponentAccessorR4.class);
        assertTrue(accessor.getElement().isEmpty());
    }

    @Test
    public void testStructureDefinitionSnapshotComponentAccessorReturned() {
        StructureDefinitionSnapshotComponent snap = new StructureDefinitionSnapshotComponent();
        StructureDefinitionSnapshotComponentAccessorR4 accessor =
                assertAccessorType(snap, StructureDefinitionSnapshotComponentAccessorR4.class);
        assertTrue(accessor.getElement().isEmpty());
    }

    @Test
    public void testValueSetComposeComponentAccessorReturned() {
        ValueSetComposeComponent compose = new ValueSetComposeComponent();
        ValueSetComposeComponentAccessorR4 accessor =
                assertAccessorType(compose, ValueSetComposeComponentAccessorR4.class);
        assertTrue(accessor.getInclude().isEmpty());
        assertTrue(accessor.getExclude().isEmpty());
    }

    @Test
    public void testElementDefinitionBindingComponentAccessorReturned() {
        ElementDefinition.ElementDefinitionBindingComponent binding = new ElementDefinition.ElementDefinitionBindingComponent();
        binding.setStrength(ElementDefinition.BindingStrength.REQUIRED);
        binding.setValueSet("http://example.org/valueset");
        ElementDefinitionBindingComponentAccessorR4 accessor =
                assertAccessorType(binding, ElementDefinitionBindingComponentAccessorR4.class);
        assertEquals(Optional.of(true), accessor.isRequired()); // REQUIRED => required = true
        assertEquals(Optional.of(BindingStrength.REQUIRED), accessor.getStrength());
        assertEquals(Optional.of("http://example.org/valueset"), accessor.getValueSet());
    }

    @Test
    public void testUnsupportedTypeThrowsException() {
        Object unsupported = new Object();
        try {
            cache.getAccessor(unsupported);
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (UnsupportedTypeException e) {
            assertTrue(e.getMessage().contains("Object"));
        }
    }
}
