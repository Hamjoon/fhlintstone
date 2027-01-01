package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertThrows;

import com.google.common.cache.CacheLoader;

import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;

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
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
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

/**
 * Tests for {@link AccessorCacheR4}.
 *
 * <p>The class under test only adds the R4 specific {@link CacheLoader} to the generic
 * {@link AccessorCache}, therefore the tests focus on</p>
 * <ul>
 *   <li>the construction of the cache,</li>
 *   <li>the cache loader that is provided (including its error path),</li>
 *   <li>the type dispatch performed for every supported R4 model object and</li>
 *   <li>the caching behaviour of {@link AccessorCache#getAccessor(Object)}.</li>
 * </ul>
 */
public class AccessorCacheR4Test {

  private AccessorCacheR4 cache;

  @Before
  public void setUp() {
    cache = new AccessorCacheR4();
  }

  // ------------------------------------------------------------------
  // AccessorCacheR4()
  // ------------------------------------------------------------------

  @Test
  public void testConstructorCreatesCache() {
    final AccessorCacheR4 newCache = new AccessorCacheR4();

    assertThat(newCache, is(notNullValue()));
    assertThat(newCache, is(instanceOf(AccessorCache.class)));
    assertThat(newCache, is(instanceOf(IAccessorCache.class)));
  }

  // ------------------------------------------------------------------
  // provideCacheLoader()
  // ------------------------------------------------------------------

  @Test
  public void testProvideCacheLoaderReturnsCacheLoader() {
    final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();

    assertThat(loader, is(notNullValue()));
  }

  @Test
  public void testProvideCacheLoaderLoadsAccessorForCodeSystem() throws Exception {
    final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
    final CodeSystem codeSystem = new CodeSystem();

    assertThat(loader.load(codeSystem), is(instanceOf(CodeSystemAccessorR4.class)));
  }

  // ------------------------------------------------------------------
  // CacheLoader.load(Object) - error scenarios
  // ------------------------------------------------------------------

  @Test
  public void testCacheLoaderThrowsForUnsupportedObjectType() {
    final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();

    assertThrows(UnsupportedTypeException.class, () -> loader.load(new Object()));
    assertThrows(UnsupportedTypeException.class, () -> loader.load("not-a-fhir-model-object"));
    assertThrows(UnsupportedTypeException.class, () -> loader.load(42));
    assertThrows(UnsupportedTypeException.class, () -> loader.load(AccessorCacheR4Test.class));
  }

  @Test
  public void testGetAccessorWithNullModelObjectThrows() {
    assertThrows(RuntimeException.class, () -> cache.getAccessor(null));
  }

  // ------------------------------------------------------------------
  // getAccessor(Object) / getAccessor(Object, Class) - resources
  // ------------------------------------------------------------------

  @Test
  public void testGetAccessorForProperty() {
    final Property property = new Property();

    assertThat(cache.getAccessor(property), is(instanceOf(PropertyAccessorR4.class)));

    final IPropertyAccessor typedAccessor = cache.getAccessor(property, IPropertyAccessor.class);
    assertThat(typedAccessor, is(instanceOf(PropertyAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForCodeSystem() {
    final CodeSystem codeSystem = new CodeSystem();

    assertThat(cache.getAccessor(codeSystem), is(instanceOf(CodeSystemAccessorR4.class)));

    final ICodeSystemAccessor typedAccessor = cache.getAccessor(codeSystem, ICodeSystemAccessor.class);
    assertThat(typedAccessor, is(instanceOf(CodeSystemAccessorR4.class)));
  }

  @Test
  public void testCodeSystemAccessorIsPartOfTheResourceHierarchy() {
    final IAccessor accessor = cache.getAccessor(new CodeSystem());

    assertThat(accessor, is(instanceOf(CodeSystemAccessorR4.class)));
    assertThat(accessor, is(instanceOf(MetadataResourceAccessorR4.class)));
    assertThat(accessor, is(instanceOf(DomainResourceAccessorR4.class)));
    assertThat(accessor, is(instanceOf(ResourceAccessorR4.class)));
    assertThat(accessor, is(instanceOf(BaseAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForStructureDefinition() {
    final StructureDefinition structureDefinition = new StructureDefinition();

    assertThat(cache.getAccessor(structureDefinition), is(instanceOf(StructureDefinitionAccessorR4.class)));

    final IStructureDefinitionAccessor typedAccessor =
        cache.getAccessor(structureDefinition, IStructureDefinitionAccessor.class);
    assertThat(typedAccessor, is(instanceOf(StructureDefinitionAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForValueSet() {
    final ValueSet valueSet = new ValueSet();

    assertThat(cache.getAccessor(valueSet), is(instanceOf(ValueSetAccessorR4.class)));

    final IValueSetAccessor typedAccessor = cache.getAccessor(valueSet, IValueSetAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ValueSetAccessorR4.class)));
  }

  // ------------------------------------------------------------------
  // getAccessor(Object) - code system components
  // ------------------------------------------------------------------

  @Test
  public void testGetAccessorForConceptDefinitionComponent() {
    final CodeSystem.ConceptDefinitionComponent concept = new CodeSystem.ConceptDefinitionComponent();

    assertThat(cache.getAccessor(concept), is(instanceOf(ConceptDefinitionComponentAccessorR4.class)));
    assertThat(cache.getAccessor(concept), is(instanceOf(BackboneElementAccessorR4.class)));

    final IConceptDefinitionComponentAccessor typedAccessor =
        cache.getAccessor(concept, IConceptDefinitionComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ConceptDefinitionComponentAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForConceptPropertyComponent() {
    final CodeSystem.ConceptPropertyComponent conceptProperty = new CodeSystem.ConceptPropertyComponent();

    assertThat(cache.getAccessor(conceptProperty), is(instanceOf(ConceptPropertyComponentAccessorR4.class)));

    final IConceptPropertyComponentAccessor typedAccessor =
        cache.getAccessor(conceptProperty, IConceptPropertyComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ConceptPropertyComponentAccessorR4.class)));
  }

  // ------------------------------------------------------------------
  // getAccessor(Object) - value set components
  // ------------------------------------------------------------------

  @Test
  public void testGetAccessorForConceptReferenceComponent() {
    final ValueSet.ConceptReferenceComponent conceptReference = new ValueSet.ConceptReferenceComponent();

    assertThat(cache.getAccessor(conceptReference), is(instanceOf(ConceptReferenceComponentAccessorR4.class)));

    final IConceptReferenceComponentAccessor typedAccessor =
        cache.getAccessor(conceptReference, IConceptReferenceComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ConceptReferenceComponentAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForConceptSetComponent() {
    final ValueSet.ConceptSetComponent conceptSet = new ValueSet.ConceptSetComponent();

    assertThat(cache.getAccessor(conceptSet), is(instanceOf(ConceptSetComponentAccessorR4.class)));

    final IConceptSetComponentAccessor typedAccessor =
        cache.getAccessor(conceptSet, IConceptSetComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ConceptSetComponentAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForConceptSetFilterComponent() {
    final ValueSet.ConceptSetFilterComponent conceptSetFilter = new ValueSet.ConceptSetFilterComponent();

    assertThat(cache.getAccessor(conceptSetFilter), is(instanceOf(ConceptSetFilterComponentAccessorR4.class)));

    final IConceptSetFilterComponentAccessor typedAccessor =
        cache.getAccessor(conceptSetFilter, IConceptSetFilterComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ConceptSetFilterComponentAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForValueSetComposeComponent() {
    final ValueSet.ValueSetComposeComponent compose = new ValueSet.ValueSetComposeComponent();

    assertThat(cache.getAccessor(compose), is(instanceOf(ValueSetComposeComponentAccessorR4.class)));

    final IValueSetComposeComponentAccessor typedAccessor =
        cache.getAccessor(compose, IValueSetComposeComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ValueSetComposeComponentAccessorR4.class)));
  }

  // ------------------------------------------------------------------
  // getAccessor(Object) - structure definition components
  // ------------------------------------------------------------------

  @Test
  public void testGetAccessorForStructureDefinitionDifferentialComponent() {
    final StructureDefinition.StructureDefinitionDifferentialComponent differential =
        new StructureDefinition.StructureDefinitionDifferentialComponent();

    assertThat(cache.getAccessor(differential), is(instanceOf(StructureDefinitionDifferentialComponentAccessorR4.class)));

    final IStructureDefinitionDifferentialComponentAccessor typedAccessor =
        cache.getAccessor(differential, IStructureDefinitionDifferentialComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(StructureDefinitionDifferentialComponentAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForStructureDefinitionSnapshotComponent() {
    final StructureDefinition.StructureDefinitionSnapshotComponent snapshot =
        new StructureDefinition.StructureDefinitionSnapshotComponent();

    assertThat(cache.getAccessor(snapshot), is(instanceOf(StructureDefinitionSnapshotComponentAccessorR4.class)));

    final IStructureDefinitionSnapshotComponentAccessor typedAccessor =
        cache.getAccessor(snapshot, IStructureDefinitionSnapshotComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(StructureDefinitionSnapshotComponentAccessorR4.class)));
  }

  // ------------------------------------------------------------------
  // getAccessor(Object) - element definitions
  // ------------------------------------------------------------------

  @Test
  public void testGetAccessorForElementDefinition() {
    final ElementDefinition elementDefinition = new ElementDefinition();

    assertThat(cache.getAccessor(elementDefinition), is(instanceOf(ElementDefinitionAccessorR4.class)));

    final IElementDefinitionAccessor typedAccessor =
        cache.getAccessor(elementDefinition, IElementDefinitionAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ElementDefinitionAccessorR4.class)));
  }

  @Test
  public void testElementDefinitionAccessorIsPartOfTheTypeHierarchy() {
    final IAccessor accessor = cache.getAccessor(new ElementDefinition());

    assertThat(accessor, is(instanceOf(ElementDefinitionAccessorR4.class)));
    assertThat(accessor, is(instanceOf(BackboneTypeAccessorR4.class)));
    assertThat(accessor, is(instanceOf(TypeAccessorR4.class)));
    assertThat(accessor, is(instanceOf(ElementAccessorR4.class)));
    assertThat(accessor, is(instanceOf(BaseAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForElementDefinitionBindingComponent() {
    final ElementDefinition.ElementDefinitionBindingComponent binding =
        new ElementDefinition.ElementDefinitionBindingComponent();

    assertThat(cache.getAccessor(binding), is(instanceOf(ElementDefinitionBindingComponentAccessorR4.class)));
    assertThat(cache.getAccessor(binding), is(instanceOf(ElementAccessorR4.class)));

    final IElementDefinitionBindingComponentAccessor typedAccessor =
        cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ElementDefinitionBindingComponentAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForTypeRefComponent() {
    final ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();

    assertThat(cache.getAccessor(typeRef), is(instanceOf(ElementTypeRefComponentAccessorR4.class)));
    assertThat(cache.getAccessor(typeRef), is(instanceOf(ElementAccessorR4.class)));

    final IElementTypeRefComponentAccessor typedAccessor =
        cache.getAccessor(typeRef, IElementTypeRefComponentAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ElementTypeRefComponentAccessorR4.class)));
  }

  // ------------------------------------------------------------------
  // getAccessor(Object) - types
  // ------------------------------------------------------------------

  @Test
  public void testGetAccessorForExtension() {
    final Extension extension = new Extension();

    assertThat(cache.getAccessor(extension), is(instanceOf(ExtensionAccessorR4.class)));

    final IExtensionAccessor typedAccessor = cache.getAccessor(extension, IExtensionAccessor.class);
    assertThat(typedAccessor, is(instanceOf(ExtensionAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForCanonicalType() {
    final CanonicalType canonicalType = new CanonicalType();

    assertThat(cache.getAccessor(canonicalType), is(instanceOf(CanonicalTypeAccessorR4.class)));

    final ICanonicalTypeAccessor typedAccessor = cache.getAccessor(canonicalType, ICanonicalTypeAccessor.class);
    assertThat(typedAccessor, is(instanceOf(CanonicalTypeAccessorR4.class)));
  }

  @Test
  public void testCanonicalTypeAccessorIsPartOfThePrimitiveTypeHierarchy() {
    final IAccessor accessor = cache.getAccessor(new CanonicalType());

    assertThat(accessor, is(instanceOf(CanonicalTypeAccessorR4.class)));
    assertThat(accessor, is(instanceOf(UriTypeAccessorR4.class)));
    assertThat(accessor, is(instanceOf(PrimitiveTypeAccessorR4.class)));
    assertThat(accessor, is(instanceOf(TypeAccessorR4.class)));
    assertThat(accessor, is(instanceOf(ElementAccessorR4.class)));
    assertThat(accessor, is(instanceOf(BaseAccessorR4.class)));
  }

  @Test
  public void testGetAccessorForUriType() {
    final UriType uriType = new UriType();

    assertThat(cache.getAccessor(uriType), is(instanceOf(UriTypeAccessorR4.class)));

    final IUriTypeAccessor typedAccessor = cache.getAccessor(uriType, IUriTypeAccessor.class);
    assertThat(typedAccessor, is(instanceOf(UriTypeAccessorR4.class)));
  }

  // ------------------------------------------------------------------
  // caching behaviour
  // ------------------------------------------------------------------

  @Test
  public void testGetAccessorReturnsCachedInstanceForSameModelObject() {
    final CodeSystem codeSystem = new CodeSystem();

    final IAccessor firstAccessor = cache.getAccessor(codeSystem);
    final IAccessor secondAccessor = cache.getAccessor(codeSystem);

    assertThat(firstAccessor, is(notNullValue()));
    assertThat(secondAccessor, is(sameInstance(firstAccessor)));
  }
}
