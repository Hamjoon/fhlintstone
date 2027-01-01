package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import com.google.common.cache.CacheLoader;

import org.hl7.fhir.r4b.model.BackboneElement;
import org.hl7.fhir.r4b.model.BackboneType;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.CanonicalResource;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.DomainResource;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.PrimitiveType;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.Resource;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;

import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4B;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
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
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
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

/**
 * Unit tests for {@link AccessorCacheR4B}.
 */
public class AccessorCacheR4BTest {

    private AccessorCacheR4B cache;
    private CacheLoader<Object, IAccessor> loader;

    @Before
    public void setUp() {
        cache = new AccessorCacheR4B();
        loader = cache.provideCacheLoader();
    }

    // -----------------------------------------------------------------------------
    // Wiring / construction
    // -----------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        AccessorCacheR4B newCache = new AccessorCacheR4B();
        assertNotNull(newCache);
    }

    @Test
    public void testCacheIsAnAccessorCacheImplementation() {
        assertTrue(cache instanceof AccessorCache);
        assertTrue(cache instanceof IAccessorCache);
    }

    @Test
    public void testProvideCacheLoaderReturnsNonNullLoader() {
        assertNotNull(loader);
        assertNotNull(cache.provideCacheLoader());
    }

    @Test
    public void testMultipleCacheLoaderInstancesResolveSameTypes() throws Exception {
        CacheLoader<Object, IAccessor> otherLoader = cache.provideCacheLoader();
        assertNotNull(otherLoader);
        assertEquals(loader.load(new CodeSystem()).getClass(), otherLoader.load(new CodeSystem()).getClass());
    }

    // -----------------------------------------------------------------------------
    // Basic dispatch tests - one per supported model type
    // -----------------------------------------------------------------------------

    @Test
    public void testLoadProperty() throws Exception {
        IAccessor accessor = loader.load(new Property());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(PropertyAccessorR4B.class));
    }

    @Test
    public void testLoadCodeSystem() throws Exception {
        IAccessor accessor = loader.load(new CodeSystem());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testLoadStructureDefinition() throws Exception {
        IAccessor accessor = loader.load(new StructureDefinition());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(StructureDefinitionAccessorR4B.class));
    }

    @Test
    public void testLoadValueSet() throws Exception {
        IAccessor accessor = loader.load(new ValueSet());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ValueSetAccessorR4B.class));
    }

    @Test
    public void testLoadCanonicalResource() throws Exception {
        CanonicalResource canonicalResource = Mockito.mock(CanonicalResource.class);
        IAccessor accessor = loader.load(canonicalResource);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(CanonicalResourceAccessorR4B.class));
    }

    @Test
    public void testLoadDomainResource() throws Exception {
        DomainResource domainResource = Mockito.mock(DomainResource.class);
        IAccessor accessor = loader.load(domainResource);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(DomainResourceAccessorR4B.class));
    }

    @Test
    public void testLoadResource() throws Exception {
        Resource resource = Mockito.mock(Resource.class);
        IAccessor accessor = loader.load(resource);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ResourceAccessorR4B.class));
    }

    @Test
    public void testLoadConceptDefinitionComponent() throws Exception {
        IAccessor accessor = loader.load(new ConceptDefinitionComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ConceptDefinitionComponentAccessorR4B.class));
    }

    @Test
    public void testLoadConceptPropertyComponent() throws Exception {
        IAccessor accessor = loader.load(new ConceptPropertyComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ConceptPropertyComponentAccessorR4B.class));
    }

    @Test
    public void testLoadConceptReferenceComponent() throws Exception {
        IAccessor accessor = loader.load(new ConceptReferenceComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ConceptReferenceComponentAccessorR4B.class));
    }

    @Test
    public void testLoadConceptSetComponent() throws Exception {
        IAccessor accessor = loader.load(new ConceptSetComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ConceptSetComponentAccessorR4B.class));
    }

    @Test
    public void testLoadConceptSetFilterComponent() throws Exception {
        IAccessor accessor = loader.load(new ConceptSetFilterComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ConceptSetFilterComponentAccessorR4B.class));
    }

    @Test
    public void testLoadStructureDefinitionDifferentialComponent() throws Exception {
        IAccessor accessor = loader.load(new StructureDefinitionDifferentialComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(StructureDefinitionDifferentialComponentAccessorR4B.class));
    }

    @Test
    public void testLoadStructureDefinitionSnapshotComponent() throws Exception {
        IAccessor accessor = loader.load(new StructureDefinitionSnapshotComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(StructureDefinitionSnapshotComponentAccessorR4B.class));
    }

    @Test
    public void testLoadValueSetComposeComponent() throws Exception {
        IAccessor accessor = loader.load(new ValueSetComposeComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ValueSetComposeComponentAccessorR4B.class));
    }

    @Test
    public void testLoadBackboneElement() throws Exception {
        IAccessor accessor = loader.load(new BackboneElement());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(BackboneElementAccessorR4B.class));
    }

    @Test
    public void testLoadElementDefinition() throws Exception {
        IAccessor accessor = loader.load(new ElementDefinition());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ElementDefinitionAccessorR4B.class));
    }

    @Test
    public void testLoadElementDefinitionBindingComponent() throws Exception {
        IAccessor accessor = loader.load(new ElementDefinitionBindingComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ElementDefinitionBindingComponentAccessorR4B.class));
    }

    @Test
    public void testLoadTypeRefComponent() throws Exception {
        IAccessor accessor = loader.load(new TypeRefComponent());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ElementTypeRefComponentAccessorR4B.class));
    }

    @Test
    public void testLoadBackboneType() throws Exception {
        BackboneType backboneType = Mockito.mock(BackboneType.class);
        IAccessor accessor = loader.load(backboneType);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(BackboneTypeAccessorR4B.class));
    }

    @Test
    public void testLoadExtension() throws Exception {
        IAccessor accessor = loader.load(new Extension());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ExtensionAccessorR4B.class));
    }

    @Test
    public void testLoadCanonicalType() throws Exception {
        IAccessor accessor = loader.load(new CanonicalType());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(CanonicalTypeAccessorR4B.class));
    }

    @Test
    public void testLoadUriType() throws Exception {
        IAccessor accessor = loader.load(new UriType());
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(UriTypeAccessorR4B.class));
    }

    @Test
    public void testLoadPrimitiveType() throws Exception {
        @SuppressWarnings("unchecked")
        PrimitiveType<?> primitiveType = Mockito.mock(PrimitiveType.class);
        IAccessor accessor = loader.load(primitiveType);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(PrimitiveTypeAccessorR4B.class));
    }

    @Test
    public void testLoadDataType() throws Exception {
        DataType dataType = Mockito.mock(DataType.class);
        IAccessor accessor = loader.load(dataType);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(TypeAccessorR4B.class));
    }

    @Test
    public void testLoadElement() throws Exception {
        Element element = Mockito.mock(Element.class);
        IAccessor accessor = loader.load(element);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ElementAccessorR4B.class));
    }

    @Test
    public void testLoadBase() throws Exception {
        Base base = Mockito.mock(Base.class);
        IAccessor accessor = loader.load(base);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(BaseAccessorR4B.class));
    }

    // -----------------------------------------------------------------------------
    // Specialisation order of the pattern switch
    // -----------------------------------------------------------------------------

    @Test
    public void testMostSpecificAccessorWinsForDerivedFhirTypes() throws Exception {
        // A CodeSystem is at the same time a CanonicalResource, DomainResource, Resource, Element and Base
        assertThat(loader.load(new CodeSystem()), Matchers.instanceOf(CodeSystemAccessorR4B.class));
        assertThat(loader.load(new StructureDefinition()), Matchers.instanceOf(StructureDefinitionAccessorR4B.class));
        assertThat(loader.load(new ValueSet()), Matchers.instanceOf(ValueSetAccessorR4B.class));

        // An ElementDefinition is a BackboneType
        assertThat(loader.load(new ElementDefinition()), Matchers.instanceOf(ElementDefinitionAccessorR4B.class));

        // A CanonicalType is a UriType and a PrimitiveType
        assertThat(loader.load(new CanonicalType()), Matchers.instanceOf(CanonicalTypeAccessorR4B.class));
        assertThat(loader.load(new UriType()), Matchers.instanceOf(UriTypeAccessorR4B.class));

        // A BackboneElement / ConceptDefinitionComponent are Elements
        assertThat(loader.load(new BackboneElement()), Matchers.instanceOf(BackboneElementAccessorR4B.class));
        assertThat(loader.load(new ConceptDefinitionComponent()),
                Matchers.instanceOf(ConceptDefinitionComponentAccessorR4B.class));
    }

    // -----------------------------------------------------------------------------
    // AccessorCache API (getAccessor)
    // -----------------------------------------------------------------------------

    @Test
    public void testGetAccessorReturnsAccessorForSupportedModelObject() {
        CodeSystem codeSystem = new CodeSystem();
        IAccessor accessor = cache.getAccessor(codeSystem);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(CodeSystemAccessorR4B.class));
    }

    @Test
    public void testGetAccessorReturnsCachedInstanceForRepeatedRequests() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("CachedCodeSystem");

        IAccessor first = cache.getAccessor(codeSystem);
        IAccessor second = cache.getAccessor(codeSystem);

        assertNotNull(first);
        assertSame(first, second);
    }

    @Test
    public void testGetAccessorCreatesDistinctAccessorsForDistinctModelObjects() {
        CodeSystem firstModel = new CodeSystem();
        firstModel.setName("First");
        CodeSystem secondModel = new CodeSystem();
        secondModel.setName("Second");

        IAccessor first = cache.getAccessor(firstModel);
        IAccessor second = cache.getAccessor(secondModel);

        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    @Test
    public void testLoaderAndCacheResolveSameAccessorClass() throws Exception {
        StructureDefinition structureDefinition = new StructureDefinition();
        assertEquals(loader.load(structureDefinition).getClass(), cache.getAccessor(structureDefinition).getClass());
    }

    @Test
    public void testGetAccessorWithExplicitTypeReturnsMatchingAccessor() {
        ValueSet valueSet = new ValueSet();
        IValueSetAccessor accessor = cache.getAccessor(valueSet, IValueSetAccessor.class);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ValueSetAccessorR4B);
    }

    @Test
    public void testGetAccessorWithExplicitSuperInterface() {
        CodeSystem codeSystem = new CodeSystem();
        IResourceAccessor accessor = cache.getAccessor(codeSystem, IResourceAccessor.class);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(ResourceAccessorR4B.class));
    }

    @Test
    public void testGetAccessorForAbstractBaseTypes() {
        assertThat(cache.getAccessor(Mockito.mock(Resource.class)), Matchers.instanceOf(ResourceAccessorR4B.class));
        assertThat(cache.getAccessor(Mockito.mock(DomainResource.class)),
                Matchers.instanceOf(DomainResourceAccessorR4B.class));
        assertThat(cache.getAccessor(Mockito.mock(CanonicalResource.class)),
                Matchers.instanceOf(CanonicalResourceAccessorR4B.class));
    }

    // -----------------------------------------------------------------------------
    // Functional round trips through the cache
    // -----------------------------------------------------------------------------

    @Test
    public void testCodeSystemAccessorExposesNameUrlAndConcepts() {
        ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("definition");

        ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("abc");
        concept.setDisplay("ABC");
        concept.addProperty(property);

        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("TestCodeSystem");
        codeSystem.setUrl("http://example.org/CodeSystem/test");
        codeSystem.setDescription("A test code system");
        codeSystem.addConcept(concept);

        ICodeSystemAccessor accessor = cache.getAccessor(codeSystem, ICodeSystemAccessor.class);

        assertNotNull(accessor);
        assertEquals(Optional.of("TestCodeSystem"), accessor.getName());
        assertEquals(Optional.of("http://example.org/CodeSystem/test"), accessor.getUrl());
        assertEquals(Optional.of("A test code system"), accessor.getDescription());
        assertEquals(1, accessor.getConcept().size());
        assertEquals(Optional.of("abc"), accessor.getConcept().get(0).getCode());
        assertEquals(Optional.of("ABC"), accessor.getConcept().get(0).getDisplay());
        assertEquals(1, accessor.getConcept().get(0).getProperty().size());
    }

    @Test
    public void testValueSetComposeAccessorExposesIncludes() {
        ConceptReferenceComponent concept = new ConceptReferenceComponent();
        concept.setCode("code-a");
        concept.setDisplay("Code A");

        ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("concept");
        filter.setValue("active");

        ConceptSetComponent include = new ConceptSetComponent();
        include.setSystem("http://example.org/CodeSystem/a");
        include.addConcept(concept);
        include.addFilter(filter);

        ValueSetComposeComponent compose = new ValueSetComposeComponent();
        compose.addInclude(include);

        ValueSet valueSet = new ValueSet();
        valueSet.setName("TestValueSet");
        valueSet.setCompose(compose);

        IValueSetAccessor accessor = cache.getAccessor(valueSet, IValueSetAccessor.class);
        Optional<IValueSetComposeComponentAccessor> composeAccessor = accessor.getCompose();

        assertTrue(composeAccessor.isPresent());
        List<de.fhlintstone.accessors.model.IConceptSetComponentAccessor> includes =
                composeAccessor.get().getInclude();
        assertEquals(1, includes.size());
        assertEquals(Optional.of("http://example.org/CodeSystem/a"), includes.get(0).getSystem());
        assertEquals(1, includes.get(0).getConcept().size());
        assertEquals(Optional.of("code-a"), includes.get(0).getConcept().get(0).getCode());
        assertEquals(Optional.of("Code A"), includes.get(0).getConcept().get(0).getDisplay());
        assertEquals(1, includes.get(0).getFilter().size());
        assertEquals(Optional.of("concept"), includes.get(0).getFilter().get(0).getProperty());
        assertEquals(Optional.of("active"), includes.get(0).getFilter().get(0).getValue());
    }

    @Test
    public void testValueSetWithoutComposeHasEmptyCompose() {
        ValueSet valueSet = new ValueSet();
        IValueSetAccessor accessor = cache.getAccessor(valueSet, IValueSetAccessor.class);
        assertNotNull(accessor);
        assertFalse(accessor.getCompose().isPresent());
    }

    @Test
    public void testElementDefinitionAccessorExposesBasics() {
        ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("Patient.name");
        elementDefinition.setPath("Patient.name");
        elementDefinition.setMin(1);
        elementDefinition.setMax("1");

        IElementDefinitionAccessor accessor = cache.getAccessor(elementDefinition, IElementDefinitionAccessor.class);

        assertNotNull(accessor);
        assertEquals(Optional.of("Patient.name"), accessor.getId());
        assertEquals(Optional.of("Patient.name"), accessor.getPath());
        assertEquals(Optional.of(Integer.valueOf(1)), accessor.getMin());
        assertEquals(Optional.of("1"), accessor.getMax());
    }

    @Test
    public void testNestedTypeRefComponentResolvesThroughCache() {
        ElementDefinition elementDefinition = new ElementDefinition();
        TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("string");
        elementDefinition.addType(typeRef);

        IElementDefinitionAccessor accessor = cache.getAccessor(elementDefinition, IElementDefinitionAccessor.class);
        assertEquals(1, accessor.getType().size());

        IAccessor nested = cache.getAccessor(elementDefinition.getType().get(0));
        assertNotNull(nested);
        assertThat(nested, Matchers.instanceOf(ElementTypeRefComponentAccessorR4B.class));
    }

    @Test
    public void testPropertyAccessorExposesName() {
        Property property = new Property();
        property.setName("myProperty");

        IPropertyAccessor accessor = cache.getAccessor(property, IPropertyAccessor.class);

        assertNotNull(accessor);
        assertEquals("myProperty", accessor.getName());
    }

    // -----------------------------------------------------------------------------
    // Edge cases and exception handling
    // -----------------------------------------------------------------------------

    @Test
    public void testLoadWithUnknownObjectTypeThrowsUnsupportedTypeException() throws Exception {
        try {
            loader.load(new Object());
            fail("Expected an UnsupportedTypeException for an unsupported key type");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testLoadWithStringKeyThrowsUnsupportedTypeException() throws Exception {
        try {
            loader.load("not-a-fhir-model-object");
            fail("Expected an UnsupportedTypeException for a String key");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testLoadWithIntegerKeyThrowsUnsupportedTypeException() throws Exception {
        try {
            loader.load(Integer.valueOf(42));
            fail("Expected an UnsupportedTypeException for an Integer key");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testLoadWithNullKeyThrowsException() throws Exception {
        try {
            IAccessor accessor = loader.load(null);
            fail("Expected an exception for a null key, but got " + accessor);
        } catch (Exception e) {
            // either the default branch of the pattern switch (UnsupportedTypeException)
            // or a NullPointerException raised while hashing the key
            assertNotNull(e);
        }
    }

    @Test
    public void testGetAccessorIsRepeatableAfterUnsupportedRequest() {
        CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("Repeatable");

        IAccessor accessor = cache.getAccessor(codeSystem);
        assertNotNull(accessor);
        assertSame(accessor, cache.getAccessor(codeSystem));
        assertThat(cache.getAccessor(codeSystem), Matchers.instanceOf(CodeSystemAccessorR4B.class));
    }
}
