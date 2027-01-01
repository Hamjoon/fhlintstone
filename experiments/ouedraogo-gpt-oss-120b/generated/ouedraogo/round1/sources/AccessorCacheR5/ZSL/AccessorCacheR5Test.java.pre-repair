package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
import com.google.common.cache.CacheLoader;
import org.hl7.fhir.r5.model.*;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AccessorCacheR5Test {

    /**
     * Helper subclass to expose the protected {@code provideCacheLoader} method.
     */
    private static class TestableAccessorCacheR5 extends AccessorCacheR5 {
        @Override
        public CacheLoader<Object, IAccessor> provideCacheLoader() {
            return super.provideCacheLoader();
        }
    }

    private final TestableAccessorCacheR5 cache = new TestableAccessorCacheR5();

    /**
     * Verify that {@code getAccessor(Object)} returns the correct accessor implementation for a
     * {@link Property}.
     */
    @Test
    public void testPropertyAccessor() {
        Property prop = new Property("test", new StringType("value"));
        IAccessor accessor = cache.getAccessor(prop);
        assertThat(accessor, instanceOf(PropertyAccessorR5.class));
        // typed version
        PropertyAccessorR5 typed = cache.getAccessor(prop, PropertyAccessorR5.class);
        assertSame(accessor, typed);
    }

    @Test
    public void testCodeSystemAccessor() {
        CodeSystem cs = new CodeSystem();
        cs.setUrl("http://example.org/codesystem");
        cs.setName("ExampleCS");
        cs.setDescription("A test code system");
        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR5.class));

        CodeSystemAccessorR5 typed = cache.getAccessor(cs, CodeSystemAccessorR5.class);
        assertSame(accessor, typed);
    }

    @Test
    public void testStructureDefinitionAccessor() {
        StructureDefinition sd = new StructureDefinition();
        sd.setUrl("http://example.org/StructureDefinition");
        sd.setName("ExampleSD");
        IAccessor accessor = cache.getAccessor(sd);
        assertThat(accessor, instanceOf(StructureDefinitionAccessorR5.class));

        StructureDefinitionAccessorR5 typed = cache.getAccessor(sd, StructureDefinitionAccessorR5.class);
        assertSame(accessor, typed);
    }

    @Test
    public void testValueSetAccessor() {
        ValueSet vs = new ValueSet();
        vs.setUrl("http://example.org/ValueSet");
        vs.setName("ExampleVS");
        IAccessor accessor = cache.getAccessor(vs);
        assertThat(accessor, instanceOf(ValueSetAccessorR5.class));

        ValueSetAccessorR5 typed = cache.getAccessor(vs, ValueSetAccessorR5.class);
        assertSame(accessor, typed);
    }

    @Test
    public void testMetadataResourceAccessor() {
        // ValueSet also implements MetadataResource, but we already tested it.
        // Use a different concrete subclass: CodeSystem (already tested) – we can reuse.
        // The purpose is just to hit the MetadataResource case explicitly.
        CodeSystem cs = new CodeSystem();
        IAccessor accessor = cache.getAccessor((MetadataResource) cs);
        assertThat(accessor, instanceOf(MetadataResourceAccessorR5.class));
    }

    @Test
    public void testCanonicalResourceAccessor() {
        // CanonicalResource is abstract, but CodeSystem is a concrete subclass.
        // The loader will match the more specific CodeSystem case first,
        // so we use a subclass that is not covered elsewhere: StructureDefinition.
        StructureDefinition sd = new StructureDefinition();
        IAccessor accessor = cache.getAccessor((CanonicalResource) sd);
        assertThat(accessor, instanceOf(CanonicalResourceAccessorR5.class));
    }

    @Test
    public void testDomainResourceAccessor() {
        Observation obs = new Observation(); // Observation extends DomainResource
        IAccessor accessor = cache.getAccessor(obs);
        assertThat(accessor, instanceOf(DomainResourceAccessorR5.class));
    }

    @Test
    public void testResourceAccessor() {
        // Use a Resource that is not a DomainResource (e.g., Bundle)
        Bundle bundle = new Bundle();
        IAccessor accessor = cache.getAccessor(bundle);
        assertThat(accessor, instanceOf(ResourceAccessorR5.class));
    }

    @Test
    public void testConceptDefinitionComponentAccessor() {
        CodeSystem cs = new CodeSystem();
        ConceptDefinitionComponent comp = cs.addConcept()
                .setCode("test")
                .setDisplay("Test Concept");
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptDefinitionComponentAccessorR5.class));
    }

    @Test
    public void testConceptPropertyComponentAccessor() {
        CodeSystem cs = new CodeSystem();
        ConceptDefinitionComponent comp = cs.addConcept().setCode("c1");
        ConceptPropertyComponent prop = comp.addProperty()
                .setCode("prop1")
                .setValue(new StringType("value"));
        IAccessor accessor = cache.getAccessor(prop);
        assertThat(accessor, instanceOf(ConceptPropertyComponentAccessorR5.class));
    }

    @Test
    public void testConceptReferenceComponentAccessor() {
        ValueSet vs = new ValueSet();
        ConceptReferenceComponent crc = vs.getCompose()
                .addInclude()
                .addConcept()
                .setCode("code1")
                .setDisplay("display1");
        IAccessor accessor = cache.getAccessor(crc);
        assertThat(accessor, instanceOf(ConceptReferenceComponentAccessorR5.class));
    }

    @Test
    public void testConceptSetComponentAccessor() {
        ValueSet vs = new ValueSet();
        ConceptSetComponent csc = vs.getCompose()
                .addInclude()
                .setSystem("http://example.org/system");
        IAccessor accessor = cache.getAccessor(csc);
        assertThat(accessor, instanceOf(ConceptSetComponentAccessorR5.class));
    }

    @Test
    public void testConceptSetFilterComponentAccessor() {
        ValueSet vs = new ValueSet();
        ConceptSetFilterComponent filter = vs.getCompose()
                .addInclude()
                .addFilter()
                .setOp(ConceptSetFilterComponent.FilterOperator.EQUAL)
                .setProperty("prop")
                .setValue("val");
        IAccessor accessor = cache.getAccessor(filter);
        assertThat(accessor, instanceOf(ConceptSetFilterComponentAccessorR5.class));
    }

    @Test
    public void testStructureDefinitionDifferentialComponentAccessor() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionDifferentialComponent diff = sd.getDifferential();
        IAccessor accessor = cache.getAccessor(diff);
        assertThat(accessor, instanceOf(StructureDefinitionDifferentialComponentAccessorR5.class));
    }

    @Test
    public void testStructureDefinitionSnapshotComponentAccessor() {
        StructureDefinition sd = new StructureDefinition();
        StructureDefinitionSnapshotComponent snap = sd.getSnapshot();
        IAccessor accessor = cache.getAccessor(snap);
        assertThat(accessor, instanceOf(StructureDefinitionSnapshotComponentAccessorR5.class));
    }

    @Test
    public void testValueSetComposeComponentAccessor() {
        ValueSet vs = new ValueSet();
        ValueSetComposeComponent compose = vs.getCompose();
        IAccessor accessor = cache.getAccessor(compose);
        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR5.class));
    }

    @Test
    public void testBackboneElementAccessor() {
        BackboneElement be = new BackboneElement();
        IAccessor accessor = cache.getAccessor(be);
        assertThat(accessor, instanceOf(BackboneElementAccessorR5.class));
    }

    @Test
    public void testElementDefinitionAccessor() {
        ElementDefinition ed = new ElementDefinition();
        IAccessor accessor = cache.getAccessor(ed);
        assertThat(accessor, instanceOf(ElementDefinitionAccessorR5.class));
    }

    @Test
    public void testElementDefinitionBindingComponentAccessor() {
        ElementDefinition ed = new ElementDefinition();
        ElementDefinitionBindingComponent binding = ed.addBinding()
                .setStrength(ElementDefinitionBindingComponent.BindingStrength.REQUIRED);
        IAccessor accessor = cache.getAccessor(binding);
        assertThat(accessor, instanceOf(ElementDefinitionBindingComponentAccessorR5.class));
    }

    @Test
    public void testElementTypeRefComponentAccessor() {
        ElementDefinition ed = new ElementDefinition();
        TypeRefComponent trc = ed.addType()
                .setCode("Reference");
        IAccessor accessor = cache.getAccessor(trc);
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR5.class));
    }

    @Test
    public void testBackboneTypeAccessor() {
        BackboneType bt = new BackboneType();
        IAccessor accessor = cache.getAccessor(bt);
        assertThat(accessor, instanceOf(BackboneTypeAccessorR5.class));
    }

    @Test
    public void testExtensionAccessor() {
        Extension ext = new Extension("http://example.org/ext", new StringType("value"));
        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR5.class));
    }

    @Test
    public void testCanonicalTypeAccessor() {
        CanonicalType ct = new CanonicalType("http://example.org/canonical");
        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR5.class));
    }

    @Test
    public void testUriTypeAccessor() {
        UriType uri = new UriType("http://example.org/uri");
        IAccessor accessor = cache.getAccessor(uri);
        assertThat(accessor, instanceOf(UriTypeAccessorR5.class));
    }

    @Test
    public void testPrimitiveTypeAccessor() {
        StringType str = new StringType("hello");
        IAccessor accessor = cache.getAccessor(str);
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR5.class));
    }

    @Test
    public void testDataTypeAccessor() {
        // DataType is a superclass of PrimitiveType; using StringType again works.
        StringType dt = new StringType("dt");
        IAccessor accessor = cache.getAccessor((DataType) dt);
        assertThat(accessor, instanceOf(TypeAccessorR5.class));
    }

    @Test
    public void testElementAccessor() {
        Element element = new Element();
        IAccessor accessor = cache.getAccessor(element);
        assertThat(accessor, instanceOf(ElementAccessorR5.class));
    }

    @Test
    public void testBaseAccessor() {
        Base base = new Base();
        IAccessor accessor = cache.getAccessor(base);
        assertThat(accessor, instanceOf(BaseAccessorR5.class));
    }

    @Test
    public void testUnsupportedTypeThrows() {
        CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        Object unsupported = new Object();
        try {
            loader.load(unsupported);
            fail("Expected UnsupportedTypeException to be thrown");
        } catch (Exception e) {
            // The loader wraps the exception with logger.throwing, which returns the original.
            assertThat(e, instanceOf(UnsupportedTypeException.class));
        }
    }
}
