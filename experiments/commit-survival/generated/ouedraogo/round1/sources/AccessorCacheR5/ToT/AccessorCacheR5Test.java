/*
 * Unit tests for de.fhlintstone.accessors.AccessorCacheR5
 */
package de.fhlintstone.accessors;

import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.BackboneType;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.CanonicalResource;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.CodeableConcept;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.Resource;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;
import org.mockito.Mockito;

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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link AccessorCacheR5}.
 *
 * <p>{@code AccessorCacheR5} does exactly one thing: it installs a cache loader that maps a
 * FHIR R5 model object onto the most specific {@code IAccessor} implementation of R5.
 * The tests therefore concentrate on the dispatch table (one assertion per switch branch),
 * on the wiring of that loader into the inherited {@code AccessorCache} API and on the
 * failure mode for objects that are not part of the FHIR model.</p>
 *
 * <p>Note: the accessor implementations form an inheritance chain
 * (e.g. {@code ValueSetAccessorR5 -> MetadataResourceAccessorR5 -> CanonicalResourceAccessorR5}),
 * therefore the dispatch is always verified with {@code getClass()} equality and never with
 * {@code instanceof} alone.</p>
 */
public class AccessorCacheR5Test {

    /**
     * Resolves the accessor for the given model object through the loader that
     * {@code AccessorCacheR5.provideCacheLoader()} installs.
     */
    private static IAccessor load(final Object modelObject) throws Exception {
        return new AccessorCacheR5().provideCacheLoader().load(modelObject);
    }

    // ------------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------------

    @Test
    public void constructorCreatesAccessorCacheR5() {
        final AccessorCacheR5 cache = new AccessorCacheR5();

        assertNotNull(cache);
        assertTrue(cache instanceof AccessorCache);
        assertTrue(cache instanceof IAccessorCache);
    }

    @Test
    public void constructorCreatesIndependentInstances() {
        assertNotNull(new AccessorCacheR5());
        assertNotNull(new AccessorCacheR5());
        assertNotSame(new AccessorCacheR5(), new AccessorCacheR5());
    }

    // ------------------------------------------------------------------------
    // provideCacheLoader()
    // ------------------------------------------------------------------------

    @Test
    public void provideCacheLoaderReturnsCacheLoader() {
        final AccessorCacheR5 cache = new AccessorCacheR5();

        assertNotNull(cache.provideCacheLoader());
        // a fresh (anonymous) loader is created per call - only its presence is guaranteed
        assertNotNull(cache.provideCacheLoader());
    }

    // ------------------------------------------------------------------------
    // dispatch: resources
    // ------------------------------------------------------------------------

    @Test
    public void loadReturnsCodeSystemAccessorForCodeSystem() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("LocalTestCodeSystem");

        final IAccessor accessor = load(codeSystem);

        assertEquals(CodeSystemAccessorR5.class, accessor.getClass());
        assertThat(accessor, instanceOf(CodeSystemAccessorR5.class));

        final var name = ((CodeSystemAccessorR5) accessor).getName();
        assertTrue(name.isPresent());
        assertEquals("LocalTestCodeSystem", name.get());
    }

    @Test
    public void loadReturnsStructureDefinitionAccessorForStructureDefinition() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("LocalTestStructureDefinition");

        final IAccessor accessor = load(structureDefinition);

        assertEquals(StructureDefinitionAccessorR5.class, accessor.getClass());

        final var name = ((StructureDefinitionAccessorR5) accessor).getName();
        assertTrue(name.isPresent());
        assertEquals("LocalTestStructureDefinition", name.get());
    }

    @Test
    public void loadReturnsValueSetAccessorForValueSet() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("LocalTestValueSet");

        final IAccessor accessor = load(valueSet);

        // most specific branch wins, although ValueSet is a MetadataResource/CanonicalResource as well
        assertEquals(ValueSetAccessorR5.class, accessor.getClass());

        final var name = ((ValueSetAccessorR5) accessor).getName();
        assertTrue(name.isPresent());
        assertEquals("LocalTestValueSet", name.get());
    }

    // ------------------------------------------------------------------------
    // dispatch: components / backbones
    // ------------------------------------------------------------------------

    @Test
    public void loadReturnsAccessorsForCodeSystemConceptComponents() throws Exception {
        assertEquals(ConceptDefinitionComponentAccessorR5.class,
                load(new ConceptDefinitionComponent()).getClass());
        assertEquals(ConceptPropertyComponentAccessorR5.class,
                load(new ConceptPropertyComponent()).getClass());
    }

    @Test
    public void loadReturnsAccessorsForValueSetComponents() throws Exception {
        assertEquals(ValueSetComposeComponentAccessorR5.class,
                load(new ValueSetComposeComponent()).getClass());
        assertEquals(ConceptSetComponentAccessorR5.class,
                load(new ConceptSetComponent()).getClass());
        assertEquals(ConceptSetFilterComponentAccessorR5.class,
                load(new ConceptSetFilterComponent()).getClass());
        assertEquals(ConceptReferenceComponentAccessorR5.class,
                load(new ConceptReferenceComponent()).getClass());
    }

    @Test
    public void loadReturnsAccessorsForStructureDefinitionComponents() throws Exception {
        assertEquals(StructureDefinitionDifferentialComponentAccessorR5.class,
                load(new StructureDefinitionDifferentialComponent()).getClass());
        assertEquals(StructureDefinitionSnapshotComponentAccessorR5.class,
                load(new StructureDefinitionSnapshotComponent()).getClass());
    }

    @Test
    public void loadReturnsAccessorsForElementDefinitionAndItsComponents() throws Exception {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("ElementDefinition.id");

        final IAccessor accessor = load(elementDefinition);
        assertEquals(ElementDefinitionAccessorR5.class, accessor.getClass());

        final var id = ((ElementDefinitionAccessorR5) accessor).getId();
        assertTrue(id.isPresent());
        assertEquals("ElementDefinition.id", id.get());

        // ElementDefinition is a BackboneType - the more specific branch must win
        assertEquals(ElementDefinitionBindingComponentAccessorR5.class,
                load(new ElementDefinitionBindingComponent()).getClass());
        assertEquals(ElementTypeRefComponentAccessorR5.class,
                load(new TypeRefComponent()).getClass());
    }

    // ------------------------------------------------------------------------
    // dispatch: data types
    // ------------------------------------------------------------------------

    @Test
    public void loadReturnsExtensionAccessorForExtension() throws Exception {
        final Extension extension = new Extension();
        extension.setUrl("http://example.org/StructureDefinition/test-extension");

        final IAccessor accessor = load(extension);

        assertEquals(ExtensionAccessorR5.class, accessor.getClass());
        assertThat(accessor, instanceOf(ExtensionAccessorR5.class));
    }

    @Test
    public void loadReturnsMostSpecificTypeAccessorForPrimitiveTypes() throws Exception {
        // CanonicalType extends UriType extends PrimitiveType<String>
        final CanonicalType canonicalType = new CanonicalType("http://example.org/StructureDefinition/patient");

        final IAccessor canonicalAccessor = load(canonicalType);
        assertEquals(CanonicalTypeAccessorR5.class, canonicalAccessor.getClass());
        final var canonicalValue = ((CanonicalTypeAccessorR5) canonicalAccessor).getValue();
        assertTrue(canonicalValue.isPresent());
        assertEquals("http://example.org/StructureDefinition/patient", canonicalValue.get());

        assertEquals(UriTypeAccessorR5.class, load(new UriType("http://example.org")).getClass());
        assertEquals(PrimitiveTypeAccessorR5.class, load(new StringType("plain string")).getClass());
    }

    @Test
    public void loadReturnsTypeAccessorForComplexDataType() throws Exception {
        final IAccessor accessor = load(new CodeableConcept());

        assertEquals(TypeAccessorR5.class, accessor.getClass());
        assertThat(accessor, instanceOf(TypeAccessorR5.class));
    }

    // ------------------------------------------------------------------------
    // dispatch: HAPI base types that cannot be instantiated (abstract / interface)
    // ------------------------------------------------------------------------

    @Test
    public void loadReturnsAccessorsForAbstractResourceTypes() throws Exception {
        assertEquals(MetadataResourceAccessorR5.class, load(Mockito.mock(MetadataResource.class)).getClass());
        assertEquals(CanonicalResourceAccessorR5.class, load(Mockito.mock(CanonicalResource.class)).getClass());
        assertEquals(DomainResourceAccessorR5.class, load(Mockito.mock(DomainResource.class)).getClass());
        assertEquals(ResourceAccessorR5.class, load(Mockito.mock(Resource.class)).getClass());
    }

    @Test
    public void loadReturnsAccessorsForAbstractElementTypes() throws Exception {
        assertEquals(PropertyAccessorR5.class, load(Mockito.mock(Property.class)).getClass());
        assertEquals(BackboneElementAccessorR5.class, load(Mockito.mock(BackboneElement.class)).getClass());
        assertEquals(BackboneTypeAccessorR5.class, load(Mockito.mock(BackboneType.class)).getClass());
        assertEquals(ElementAccessorR5.class, load(Mockito.mock(Element.class)).getClass());
        assertEquals(BaseAccessorR5.class, load(Mockito.mock(Base.class)).getClass());
    }

    // ------------------------------------------------------------------------
    // dispatch: error scenarios
    // ------------------------------------------------------------------------

    @Test
    public void loadThrowsUnsupportedTypeExceptionForNonFhirObjects() {
        final Object[] unsupportedKeys = {new Object(), "not-a-fhir-object", Integer.valueOf(42)};

        for (final Object unsupportedKey : unsupportedKeys) {
            try {
                load(unsupportedKey);
                fail("Expected an UnsupportedTypeException for " + unsupportedKey);
            } catch (final UnsupportedTypeException expected) {
                // expected: the key is not part of the FHIR model
            } catch (final Exception unexpected) {
                fail("Expected an UnsupportedTypeException but got "
                        + unexpected.getClass().getName());
            }
        }
    }

    // ------------------------------------------------------------------------
    // AccessorCache#getAccessor(Object)
    // ------------------------------------------------------------------------

    @Test
    public void getAccessorReturnsAccessorForModelObject() {
        final AccessorCacheR5 cache = new AccessorCacheR5();
        final CodeSystem codeSystem = new CodeSystem();

        final IAccessor accessor = cache.getAccessor(codeSystem);

        assertNotNull(accessor);
        assertEquals(CodeSystemAccessorR5.class, accessor.getClass());
        assertThat(accessor, instanceOf(CodeSystemAccessorR5.class));
    }

    @Test
    public void getAccessorReturnsSameAccessorForSameModelObject() {
        final AccessorCacheR5 cache = new AccessorCacheR5();
        final StructureDefinition structureDefinition = new StructureDefinition();

        final IAccessor first = cache.getAccessor(structureDefinition);
        final IAccessor second = cache.getAccessor(structureDefinition);

        assertNotNull(first);
        assertSame(first, second);
    }

    @Test
    public void getAccessorReturnsDifferentAccessorsForDifferentModelObjects() {
        final AccessorCacheR5 cache = new AccessorCacheR5();

        final IAccessor codeSystemAccessor = cache.getAccessor(new CodeSystem());
        final IAccessor valueSetAccessor = cache.getAccessor(new ValueSet());

        assertNotSame(codeSystemAccessor, valueSetAccessor);
        assertEquals(CodeSystemAccessorR5.class, codeSystemAccessor.getClass());
        assertEquals(ValueSetAccessorR5.class, valueSetAccessor.getClass());
    }

    @Test
    public void getAccessorFailsForUnsupportedModelObject() {
        final AccessorCacheR5 cache = new AccessorCacheR5();

        try {
            cache.getAccessor(new Object());
            fail("Expected an exception for an object that is not part of the FHIR model");
        } catch (final Exception expected) {
            assertNotNull(expected);
        }
    }

    // ------------------------------------------------------------------------
    // AccessorCache#getAccessor(Object, Class)
    // ------------------------------------------------------------------------

    @Test
    public void getAccessorWithRequestedTypeReturnsTypedAccessor() {
        final AccessorCacheR5 cache = new AccessorCacheR5();
        final ValueSet valueSet = new ValueSet();

        final ValueSetAccessorR5 accessor = cache.getAccessor(valueSet, ValueSetAccessorR5.class);

        assertNotNull(accessor);
        assertEquals(ValueSetAccessorR5.class, accessor.getClass());
    }

    @Test
    public void getAccessorWithRequestedConcreteTypeReturnsThatType() {
        final AccessorCacheR5 cache = new AccessorCacheR5();

        final CodeSystemAccessorR5 accessor =
                cache.getAccessor(new CodeSystem(), CodeSystemAccessorR5.class);

        assertNotNull(accessor);
        assertEquals(CodeSystemAccessorR5.class, accessor.getClass());
    }

    @Test
    public void getAccessorWithRequestedTypeIsConsistentWithUntypedLookup() {
        final AccessorCacheR5 cache = new AccessorCacheR5();
        final StructureDefinition structureDefinition = new StructureDefinition();

        final IAccessor untyped = cache.getAccessor(structureDefinition);
        final StructureDefinitionAccessorR5 typed =
                cache.getAccessor(structureDefinition, StructureDefinitionAccessorR5.class);

        assertEquals(untyped.getClass(), typed.getClass());
    }
}
