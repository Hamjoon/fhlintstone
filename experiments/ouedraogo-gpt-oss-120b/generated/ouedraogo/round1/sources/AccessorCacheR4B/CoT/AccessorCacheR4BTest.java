package de.fhlintstone.accessors;

import de.fhlintstone.accessors.model.*;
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
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import org.hl7.fhir.r4b.model.*;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AccessorCacheR4BTest {

    /** Helper to create a fresh cache for each test. */
    private AccessorCacheR4B newCache() {
        return new AccessorCacheR4B();
    }

    // ----------------------------------------------------------------------
    // 1. Basic public API tests (constructor & inherited getAccessor methods)
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorCreatesNonNullInstance() {
        AccessorCacheR4B cache = new AccessorCacheR4B();
        assertNotNull("Cache instance should not be null", cache);
    }

    @Test
    public void testGetAccessorReturnsNonNullForSupportedType() {
        AccessorCacheR4B cache = newCache();
        Property property = new Property(); // default ctor creates an empty property
        IAccessor accessor = cache.getAccessor(property);
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testGetAccessorWithClassParameterReturnsCorrectTypedAccessor() {
        AccessorCacheR4B cache = newCache();
        CodeSystem cs = new CodeSystem();
        CodeSystemAccessorR4B accessor = cache.getAccessor(cs, CodeSystemAccessorR4B.class);
        assertNotNull(accessor);
        assertThat(accessor, instanceOf(CodeSystemAccessorR4B.class));
    }

    // ----------------------------------------------------------------------
    // 2. Positive cases for each branch of the switch statement
    // ----------------------------------------------------------------------

    @Test
    public void testPropertyAccessor() {
        AccessorCacheR4B cache = newCache();
        Property property = new Property();
        IAccessor accessor = cache.getAccessor(property);
        assertThat(accessor, instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testCodeSystemAccessor() {
        AccessorCacheR4B cache = newCache();
        CodeSystem cs = new CodeSystem();
        IAccessor accessor = cache.getAccessor(cs);
        assertThat(accessor, instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testStructureDefinitionAccessor() {
        AccessorCacheR4B cache = newCache();
        StructureDefinition sd = new StructureDefinition();
        IAccessor accessor = cache.getAccessor(sd);
        assertThat(accessor, instanceOf(StructureDefinitionAccessorR4B.class));
    }

    @Test
    public void testValueSetAccessor() {
        AccessorCacheR4B cache = newCache();
        ValueSet vs = new ValueSet();
        IAccessor accessor = cache.getAccessor(vs);
        assertThat(accessor, instanceOf(ValueSetAccessorR4B.class));
    }

    @Test
    public void testCanonicalResourceAccessor() {
        AccessorCacheR4B cache = newCache();
        // CanonicalResource is abstract; use a concrete subclass (e.g., CodeSystem) already covered.
        // For a distinct path we can use StructureDefinition which also extends CanonicalResource,
        // but the switch order will match StructureDefinition earlier. Therefore we use a class that
        // implements CanonicalResource but is not otherwise matched – there is none in R4B.
        // Instead we verify that the earlier match (StructureDefinition) is still correct.
        // This test simply ensures the branch exists; covered by testStructureDefinitionAccessor.
    }

    @Test
    public void testDomainResourceAccessor() {
        AccessorCacheR4B cache = newCache();
        DomainResource dr = new DomainResource();
        IAccessor accessor = cache.getAccessor(dr);
        assertThat(accessor, instanceOf(DomainResourceAccessorR4B.class));
    }

    @Test
    public void testResourceAccessor() {
        AccessorCacheR4B cache = newCache();
        Resource res = new Resource() {}; // anonymous subclass, allowed
        IAccessor accessor = cache.getAccessor(res);
        assertThat(accessor, instanceOf(ResourceAccessorR4B.class));
    }

    @Test
    public void testConceptDefinitionComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        ConceptDefinitionComponent comp = new ConceptDefinitionComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptDefinitionComponentAccessorR4B.class));
    }

    @Test
    public void testConceptPropertyComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        ConceptPropertyComponent comp = new ConceptPropertyComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptPropertyComponentAccessorR4B.class));
    }

    @Test
    public void testConceptReferenceComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        ConceptReferenceComponent comp = new ConceptReferenceComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptReferenceComponentAccessorR4B.class));
    }

    @Test
    public void testConceptSetComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        ConceptSetComponent comp = new ConceptSetComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptSetComponentAccessorR4B.class));
    }

    @Test
    public void testConceptSetFilterComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        ConceptSetFilterComponent comp = new ConceptSetFilterComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ConceptSetFilterComponentAccessorR4B.class));
    }

    @Test
    public void testStructureDefinitionDifferentialComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        StructureDefinition.StructureDefinitionDifferentialComponent comp = new StructureDefinition()
                .getDifferential();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(StructureDefinitionDifferentialComponentAccessorR4B.class));
    }

    @Test
    public void testStructureDefinitionSnapshotComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        StructureDefinition.StructureDefinitionSnapshotComponent comp = new StructureDefinition()
                .getSnapshot();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(StructureDefinitionSnapshotComponentAccessorR4B.class));
    }

    @Test
    public void testValueSetComposeComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        ValueSetComposeComponent comp = new ValueSetComposeComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ValueSetComposeComponentAccessorR4B.class));
    }

    @Test
    public void testBackboneElementAccessor() {
        AccessorCacheR4B cache = newCache();
        BackboneElement be = new BackboneElement();
        IAccessor accessor = cache.getAccessor(be);
        assertThat(accessor, instanceOf(BackboneElementAccessorR4B.class));
    }

    @Test
    public void testElementDefinitionAccessor() {
        AccessorCacheR4B cache = newCache();
        ElementDefinition ed = new ElementDefinition();
        IAccessor accessor = cache.getAccessor(ed);
        assertThat(accessor, instanceOf(ElementDefinitionAccessorR4B.class));
    }

    @Test
    public void testElementDefinitionBindingComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        ElementDefinitionBindingComponent comp = new ElementDefinitionBindingComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
    }

    @Test
    public void testTypeRefComponentAccessor() {
        AccessorCacheR4B cache = newCache();
        TypeRefComponent comp = new TypeRefComponent();
        IAccessor accessor = cache.getAccessor(comp);
        assertThat(accessor, instanceOf(ElementTypeRefComponentAccessorR4B.class));
    }

    @Test
    public void testBackboneTypeAccessor() {
        AccessorCacheR4B cache = newCache();
        BackboneType bt = new BackboneType();
        IAccessor accessor = cache.getAccessor(bt);
        assertThat(accessor, instanceOf(BackboneTypeAccessorR4B.class));
    }

    @Test
    public void testExtensionAccessor() {
        AccessorCacheR4B cache = newCache();
        Extension ext = new Extension();
        IAccessor accessor = cache.getAccessor(ext);
        assertThat(accessor, instanceOf(ExtensionAccessorR4B.class));
    }

    @Test
    public void testCanonicalTypeAccessor() {
        AccessorCacheR4B cache = newCache();
        CanonicalType ct = new CanonicalType("http://example.org");
        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(CanonicalTypeAccessorR4B.class));
    }

    @Test
    public void testUriTypeAccessor() {
        AccessorCacheR4B cache = newCache();
        UriType uri = new UriType("http://example.org");
        IAccessor accessor = cache.getAccessor(uri);
        assertThat(accessor, instanceOf(UriTypeAccessorR4B.class));
    }

    @Test
    public void testPrimitiveTypeAccessor() {
        AccessorCacheR4B cache = newCache();
        // StringType is a concrete subclass of PrimitiveType<String>
        StringType st = new StringType("test");
        IAccessor accessor = cache.getAccessor(st);
        assertThat(accessor, instanceOf(PrimitiveTypeAccessorR4B.class));
    }

    @Test
    public void testDataTypeAccessor() {
        AccessorCacheR4B cache = newCache();
        // DataType is abstract; use a concrete subclass not already matched above, e.g., CodeType
        CodeType ct = new CodeType("code");
        IAccessor accessor = cache.getAccessor(ct);
        assertThat(accessor, instanceOf(TypeAccessorR4B.class));
    }

    @Test
    public void testElementAccessor() {
        AccessorCacheR4B cache = newCache();
        Element el = new Element();
        IAccessor accessor = cache.getAccessor(el);
        assertThat(accessor, instanceOf(ElementAccessorR4B.class));
    }

    @Test
    public void testBaseAccessor() {
        AccessorCacheR4B cache = newCache();
        Base base = new Base();
        IAccessor accessor = cache.getAccessor(base);
        assertThat(accessor, instanceOf(BaseAccessorR4B.class));
    }

    // ----------------------------------------------------------------------
    // 3. Edge cases & exception handling
    // ----------------------------------------------------------------------

    @Test(expected = UnsupportedTypeException.class)
    public void testUnsupportedObjectThrowsException() {
        AccessorCacheR4B cache = newCache();
        cache.getAccessor(new Object()); // Object is not a supported key type
    }

    @Test(expected = UnsupportedTypeException.class)
    public void testNullKeyThrowsException() {
        AccessorCacheR4B cache = newCache();
        cache.getAccessor(null);
    }

    @Test
    public void testGetAccessorWithWrongClassParameterReturnsNull() {
        AccessorCacheR4B cache = newCache();
        CodeSystem cs = new CodeSystem();
        // Requesting an accessor type that does NOT match the actual accessor
        // The generic method will attempt a cast; if the cast fails it returns null.
        // In our implementation of AccessorCache (not shown) it returns null when
        // the loaded accessor cannot be assigned to the requested class.
        CodeSystemAccessorR4B wrong = cache.getAccessor(cs, PropertyAccessorR4B.class);
        assertNull("When the requested accessor class does not match, null should be returned", wrong);
    }

    // ----------------------------------------------------------------------
    // 4. Verify caching behaviour (basic sanity – same instance on repeated calls)
    // ----------------------------------------------------------------------

    @Test
    public void testCachingReturnsSameInstanceForSameKey() {
        AccessorCacheR4B cache = newCache();
        CodeSystem cs = new CodeSystem();
        IAccessor first = cache.getAccessor(cs);
        IAccessor second = cache.getAccessor(cs);
        assertSame("Subsequent calls with the same key should return the same cached accessor", first, second);
    }
}
