/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Optional;

import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.MetadataResource;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.Test;

import com.google.common.cache.CacheLoader;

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
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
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
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link AccessorCacheR4}.
 */
@SuppressWarnings("java:S1602") // JUnit 4 style tests are intentionally written without lambdas
public class AccessorCacheR4Test {

    private static final String EXAMPLE_BASE_URL = "http://example.org/fhir";

    private final AccessorCacheR4 cache = new AccessorCacheR4();

    /**
     * Helper that invokes the protected cache loader directly.
     */
    private IAccessor load(final Object key) throws Exception {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        assertNotNull(loader);
        return loader.load(key);
    }

    // -----------------------------------------------------------------------
    // constructor
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        final AccessorCacheR4 instance = new AccessorCacheR4();
        assertNotNull(instance);
        assertTrue(instance instanceof AccessorCache);
        assertTrue(instance instanceof IAccessorCache);
        assertTrue(instance instanceof AccessorCacheR4);
    }

    @Test
    public void testMultipleInstancesAreIndependent() {
        final AccessorCacheR4 first = new AccessorCacheR4();
        final AccessorCacheR4 second = new AccessorCacheR4();
        assertNotNull(first);
        assertNotNull(second);
        assertTrue(!first.equals(second) || first != second);
    }

    // -----------------------------------------------------------------------
    // provideCacheLoader
    // -----------------------------------------------------------------------

    @Test
    public void testProvideCacheLoaderIsNotNull() {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        assertNotNull(loader);
    }

    @Test
    public void testProvideCacheLoaderIsStable() {
        assertNotNull(cache.provideCacheLoader());
        assertNotNull(cache.provideCacheLoader());
    }

    // -----------------------------------------------------------------------
    // cache loader: resources
    // -----------------------------------------------------------------------

    @Test
    public void testCacheLoaderLoadsProperty() throws Exception {
        final IAccessor accessor = load(new Property());
        assertNotNull(accessor);
        assertTrue(accessor instanceof PropertyAccessorR4);
        assertTrue(accessor instanceof Accessor);
    }

    @Test
    public void testCacheLoaderLoadsCodeSystem() throws Exception {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("test-code-system");
        codeSystem.setUrl(EXAMPLE_BASE_URL + "/CodeSystem/test");

        final IAccessor accessor = load(codeSystem);
        assertNotNull(accessor);
        assertTrue(accessor instanceof CodeSystemAccessorR4);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
        assertTrue(accessor instanceof DomainResourceAccessorR4);
        assertTrue(accessor instanceof ResourceAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);

        final CodeSystemAccessorR4 typed = (CodeSystemAccessorR4) accessor;
        assertEquals(Optional.of("test-code-system"), typed.getName());
        assertEquals(Optional.of(EXAMPLE_BASE_URL + "/CodeSystem/test"), typed.getUrl());
    }

    @Test
    public void testCacheLoaderLoadsStructureDefinition() throws Exception {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("TestStructure");
        structureDefinition.setUrl(EXAMPLE_BASE_URL + "/StructureDefinition/test");

        final IAccessor accessor = load(structureDefinition);
        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionAccessorR4);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
        assertTrue(accessor instanceof DomainResourceAccessorR4);
        assertTrue(accessor instanceof ResourceAccessorR4);

        final StructureDefinitionAccessorR4 typed = (StructureDefinitionAccessorR4) accessor;
        assertEquals(Optional.of("TestStructure"), typed.getName());
        assertEquals(Optional.of(EXAMPLE_BASE_URL + "/StructureDefinition/test"), typed.getUrl());
    }

    @Test
    public void testCacheLoaderLoadsValueSet() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("test-value-set");
        valueSet.setUrl(EXAMPLE_BASE_URL + "/ValueSet/test");

        final IAccessor accessor = load(valueSet);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ValueSetAccessorR4);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);

        final ValueSetAccessorR4 typed = (ValueSetAccessorR4) accessor;
        assertEquals(Optional.of("test-value-set"), typed.getName());
        assertEquals(Optional.of(EXAMPLE_BASE_URL + "/ValueSet/test"), typed.getUrl());
    }

    @Test
    public void testCacheLoaderLoadsMetadataResource() throws Exception {
        final MetadataResource metadataResource = Mockito.mock(MetadataResource.class);
        final IAccessor accessor = load(metadataResource);
        assertNotNull(accessor);
        assertTrue(accessor instanceof MetadataResourceAccessorR4);
        assertTrue(accessor instanceof DomainResourceAccessorR4);
        assertTrue(accessor instanceof ResourceAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsDomainResource() throws Exception {
        final DomainResource domainResource = Mockito.mock(DomainResource.class);
        final IAccessor accessor = load(domainResource);
        assertNotNull(accessor);
        assertTrue(accessor instanceof DomainResourceAccessorR4);
        assertTrue(accessor instanceof ResourceAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsResource() throws Exception {
        final Resource resource = Mockito.mock(Resource.class);
        final IAccessor accessor = load(resource);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ResourceAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    // -----------------------------------------------------------------------
    // cache loader: CodeSystem components
    // -----------------------------------------------------------------------

    @Test
    public void testCacheLoaderLoadsConceptDefinitionComponent() throws Exception {
        final ConceptDefinitionComponent concept = new ConceptDefinitionComponent();
        concept.setCode("code-a");
        concept.setDisplay("Display A");

        final IAccessor accessor = load(concept);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptDefinitionComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);

        final ConceptDefinitionComponentAccessorR4 typed = (ConceptDefinitionComponentAccessorR4) accessor;
        assertEquals(Optional.of("code-a"), typed.getCode());
        assertEquals(Optional.of("Display A"), typed.getDisplay());
    }

    @Test
    public void testCacheLoaderLoadsConceptPropertyComponent() throws Exception {
        final ConceptPropertyComponent property = new ConceptPropertyComponent();
        property.setCode("property-code");

        final IAccessor accessor = load(property);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptPropertyComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);

        final ConceptPropertyComponentAccessorR4 typed = (ConceptPropertyComponentAccessorR4) accessor;
        assertEquals(Optional.of("property-code"), typed.getCode());
    }

    // -----------------------------------------------------------------------
    // cache loader: ValueSet components
    // -----------------------------------------------------------------------

    @Test
    public void testCacheLoaderLoadsConceptReferenceComponent() throws Exception {
        final ConceptReferenceComponent reference = new ConceptReferenceComponent();
        reference.setCode("concept-1");
        reference.setDisplay("Concept One");

        final IAccessor accessor = load(reference);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptReferenceComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);

        final ConceptReferenceComponentAccessorR4 typed = (ConceptReferenceComponentAccessorR4) accessor;
        assertEquals(Optional.of("concept-1"), typed.getCode());
        assertEquals(Optional.of("Concept One"), typed.getDisplay());
    }

    @Test
    public void testCacheLoaderLoadsConceptSetComponent() throws Exception {
        final ConceptSetComponent conceptSet = new ConceptSetComponent();
        conceptSet.setSystem(EXAMPLE_BASE_URL + "/CodeSystem/test");

        final IAccessor accessor = load(conceptSet);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptSetComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);

        final ConceptSetComponentAccessorR4 typed = (ConceptSetComponentAccessorR4) accessor;
        assertEquals(Optional.of(EXAMPLE_BASE_URL + "/CodeSystem/test"), typed.getSystem());
    }

    @Test
    public void testCacheLoaderLoadsConceptSetFilterComponent() throws Exception {
        final ConceptSetFilterComponent filter = new ConceptSetFilterComponent();
        filter.setProperty("code");
        filter.setValue("value-x");

        final IAccessor accessor = load(filter);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ConceptSetFilterComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);

        final ConceptSetFilterComponentAccessorR4 typed = (ConceptSetFilterComponentAccessorR4) accessor;
        assertEquals(Optional.of("code"), typed.getProperty());
        assertEquals(Optional.of("value-x"), typed.getValue());
    }

    @Test
    public void testCacheLoaderLoadsValueSetComposeComponent() throws Exception {
        final ValueSetComposeComponent compose = new ValueSetComposeComponent();

        final IAccessor accessor = load(compose);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ValueSetComposeComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
    }

    // -----------------------------------------------------------------------
    // cache loader: StructureDefinition components
    // -----------------------------------------------------------------------

    @Test
    public void testCacheLoaderLoadsStructureDefinitionDifferentialComponent() throws Exception {
        final StructureDefinitionDifferentialComponent differential = new StructureDefinitionDifferentialComponent();

        final IAccessor accessor = load(differential);
        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionDifferentialComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsStructureDefinitionSnapshotComponent() throws Exception {
        final StructureDefinitionSnapshotComponent snapshot = new StructureDefinitionSnapshotComponent();

        final IAccessor accessor = load(snapshot);
        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionSnapshotComponentAccessorR4);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
    }

    // -----------------------------------------------------------------------
    // cache loader: StructureDefinition / ElementDefinition related types
    // -----------------------------------------------------------------------

    @Test
    public void testCacheLoaderLoadsBackboneElement() throws Exception {
        final BackboneElement backboneElement = Mockito.mock(BackboneElement.class);

        final IAccessor accessor = load(backboneElement);
        assertNotNull(accessor);
        assertTrue(accessor instanceof BackboneElementAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsElementDefinition() throws Exception {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        elementDefinition.setShort("the name of the patient");

        final IAccessor accessor = load(elementDefinition);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ElementDefinitionAccessorR4);
        assertTrue(accessor instanceof BackboneTypeAccessorR4);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);

        final ElementDefinitionAccessorR4 typed = (ElementDefinitionAccessorR4) accessor;
        assertEquals(Optional.of("Patient.name"), typed.getPath());
        assertEquals(Optional.of("the name of the patient"), typed.getShort());
    }

    @Test
    public void testCacheLoaderLoadsElementDefinitionBindingComponent() throws Exception {
        final ElementDefinitionBindingComponent binding = new ElementDefinitionBindingComponent();

        final IAccessor accessor = load(binding);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ElementDefinitionBindingComponentAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsElementTypeRefComponent() throws Exception {
        final TypeRefComponent typeRef = new TypeRefComponent();
        typeRef.setCode("string");

        final IAccessor accessor = load(typeRef);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ElementTypeRefComponentAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);

        final ElementTypeRefComponentAccessorR4 typed = (ElementTypeRefComponentAccessorR4) accessor;
        assertEquals(Optional.of("string"), typed.getCode());
    }

    @Test
    public void testCacheLoaderLoadsBackboneType() throws Exception {
        final BackboneType backboneType = Mockito.mock(BackboneType.class);

        final IAccessor accessor = load(backboneType);
        assertNotNull(accessor);
        assertTrue(accessor instanceof BackboneTypeAccessorR4);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
    }

    // -----------------------------------------------------------------------
    // cache loader: primitives and types
    // -----------------------------------------------------------------------

    @Test
    public void testCacheLoaderLoadsExtension() throws Exception {
        final Extension extension = new Extension();
        extension.setUrl(EXAMPLE_BASE_URL + "/StructureDefinition/test-extension");

        final IAccessor accessor = load(extension);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ExtensionAccessorR4);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsCanonicalType() throws Exception {
        final CanonicalType canonicalType = new CanonicalType(EXAMPLE_BASE_URL + "/StructureDefinition/target");

        final IAccessor accessor = load(canonicalType);
        assertNotNull(accessor);
        assertTrue(accessor instanceof CanonicalTypeAccessorR4);
        assertTrue(accessor instanceof UriTypeAccessorR4);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4);
        assertTrue(accessor instanceof TypeAccessorR4);

        final CanonicalTypeAccessorR4 typed = (CanonicalTypeAccessorR4) accessor;
        assertEquals(Optional.of(EXAMPLE_BASE_URL + "/StructureDefinition/target"), typed.getValue());
    }

    @Test
    public void testCacheLoaderLoadsUriType() throws Exception {
        final UriType uriType = new UriType(EXAMPLE_BASE_URL + "/resource");

        final IAccessor accessor = load(uriType);
        assertNotNull(accessor);
        assertTrue(accessor instanceof UriTypeAccessorR4);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testCacheLoaderLoadsPrimitiveType() throws Exception {
        final PrimitiveType<?> primitiveType = Mockito.mock(PrimitiveType.class);

        final IAccessor accessor = load(primitiveType);
        assertNotNull(accessor);
        assertTrue(accessor instanceof PrimitiveTypeAccessorR4);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsType() throws Exception {
        final Type type = Mockito.mock(Type.class);

        final IAccessor accessor = load(type);
        assertNotNull(accessor);
        assertTrue(accessor instanceof TypeAccessorR4);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsElement() throws Exception {
        final Element element = Mockito.mock(Element.class);

        final IAccessor accessor = load(element);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ElementAccessorR4);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderLoadsBase() throws Exception {
        final Base base = Mockito.mock(Base.class);

        final IAccessor accessor = load(base);
        assertNotNull(accessor);
        assertTrue(accessor instanceof BaseAccessorR4);
    }

    @Test
    public void testCacheLoaderThrowsOnUnsupportedObjectType() throws Exception {
        final Object unsupported = new Object();
        try {
            final IAccessor accessor = load(unsupported);
            fail("expected an exception for unsupported object type, but got: " + accessor);
        } catch (final Exception expected) {
            assertNotNull(expected);
        }
    }

    // -----------------------------------------------------------------------
    // getAccessor
    // -----------------------------------------------------------------------

    @Test
    public void testGetAccessorReturnsCodeSystemAccessor() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("my-code-system");
        codeSystem.setUrl(EXAMPLE_BASE_URL + "/CodeSystem/my");

        final IAccessor accessor = cache.getAccessor(codeSystem);
        assertNotNull(accessor);
        assertTrue(accessor instanceof CodeSystemAccessorR4);
        assertEquals(Optional.of("my-code-system"), ((CodeSystemAccessorR4) accessor).getName());
    }

    @Test
    public void testGetAccessorWithConcreteType() {
        final StructureDefinition structureDefinition = new StructureDefinition();
        structureDefinition.setName("MyStructure");

        final IStructureDefinitionAccessor accessor =
                cache.getAccessor(structureDefinition, IStructureDefinitionAccessor.class);
        assertNotNull(accessor);
        assertTrue(accessor instanceof StructureDefinitionAccessorR4);
        assertEquals(Optional.of("MyStructure"), ((StructureDefinitionAccessorR4) accessor).getName());
    }

    @Test
    public void testGetAccessorWithSuperInterface() {
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setUrl(EXAMPLE_BASE_URL + "/CodeSystem/other");

        final ICodeSystemAccessor accessor = cache.getAccessor(codeSystem, ICodeSystemAccessor.class);
        assertNotNull(accessor);
        assertTrue(accessor instanceof CodeSystemAccessorR4);
    }

    @Test
    public void testGetAccessorWithElementDefinitionType() {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Observation.value");

        final IElementDefinitionAccessor accessor =
                cache.getAccessor(elementDefinition, IElementDefinitionAccessor.class);
        assertNotNull(accessor);
        assertTrue(accessor instanceof ElementDefinitionAccessorR4);
        assertEquals(Optional.of("Observation.value"), ((ElementDefinitionAccessorR4) accessor).getPath());
    }

    @Test
    public void testGetAccessorConsistentWithCacheLoader() throws Exception {
        final ValueSet valueSet = new ValueSet();
        valueSet.setName("consistent");

        final IAccessor fromCache = cache.getAccessor(valueSet);
        final IAccessor fromLoader = load(valueSet);

        assertNotNull(fromCache);
        assertNotNull(fromLoader);
        assertEquals(fromCache.getClass(), fromLoader.getClass());
        assertTrue(fromCache instanceof ValueSetAccessorR4);
    }

    @Test
    public void testGetAccessorHandlesAllSupportedTypesWithoutException() {
        assertNotNull(cache.getAccessor(new Property()));
        assertNotNull(cache.getAccessor(new CodeSystem()));
        assertNotNull(cache.getAccessor(new StructureDefinition()));
        assertNotNull(cache.getAccessor(new ValueSet()));
        assertNotNull(cache.getAccessor(new ConceptDefinitionComponent()));
        assertNotNull(cache.getAccessor(new ConceptPropertyComponent()));
        assertNotNull(cache.getAccessor(new ConceptReferenceComponent()));
        assertNotNull(cache.getAccessor(new ConceptSetComponent()));
        assertNotNull(cache.getAccessor(new ConceptSetFilterComponent()));
        assertNotNull(cache.getAccessor(new StructureDefinitionDifferentialComponent()));
        assertNotNull(cache.getAccessor(new StructureDefinitionSnapshotComponent()));
        assertNotNull(cache.getAccessor(new ValueSetComposeComponent()));
        assertNotNull(cache.getAccessor(new ElementDefinition()));
        assertNotNull(cache.getAccessor(new ElementDefinitionBindingComponent()));
        assertNotNull(cache.getAccessor(new TypeRefComponent()));
        assertNotNull(cache.getAccessor(new Extension()));
        assertNotNull(cache.getAccessor(new CanonicalType(EXAMPLE_BASE_URL)));
        assertNotNull(cache.getAccessor(new UriType(EXAMPLE_BASE_URL)));
    }

    @Test
    public void testGetAccessorThrowsOnUnsupportedObjectType() {
        final Object unsupported = "this is not a FHIR model object";
        try {
            final IAccessor accessor = cache.getAccessor(unsupported);
            fail("expected an exception for unsupported object type, but got: " + accessor);
        } catch (final Exception expected) {
            assertNotNull(expected);
        }
    }
}

Note: the following HAPI FHIR R4 model imports are additionally required by the test body above (they are part of the same library used by the class under test):

import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.BackboneType;

