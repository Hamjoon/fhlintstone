
/*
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
 */
package de.fhlintstone.accessors;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.junit.Before;
import org.junit.Test;

import com.google.common.cache.CacheLoader;

import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.ConceptMap;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.HumanName;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Property;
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

import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR5;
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
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR5;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import de.fhlintstone.accessors.model.TypeAccessorR5;
import de.fhlintstone.accessors.model.UriTypeAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;

/**
 * Tests for {@link AccessorCacheR5}.
 */
public class AccessorCacheR5Test {

    private static final int MAX_CAUSE_DEPTH = 20;

    private AccessorCacheR5 cache;

    @Before
    public void setUp() {
        cache = new AccessorCacheR5();
    }

    // ---------------------------------------------------------------------------------------------
    // Helper methods
    // ---------------------------------------------------------------------------------------------

    /**
     * Asserts that the cache returns an accessor of the given type for the given model object.
     */
    private <T extends IAccessor> void assertCacheReturns(Class<T> expectedAccessorClass, Object modelObject) {
        final IAccessor accessor = cache.getAccessor(modelObject);
        assertThat(accessor, Matchers.notNullValue());
        assertTrue(message(expectedAccessorClass, modelObject, accessor), expectedAccessorClass.isInstance(accessor));
    }

    /**
     * Asserts that the provided cache loader creates an accessor of the given type for the given model object.
     */
    private <T extends IAccessor> void assertCacheLoaderReturns(Class<T> expectedAccessorClass, Object modelObject)
            throws Exception {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        final IAccessor accessor = loader.load(modelObject);
        assertThat(accessor, Matchers.notNullValue());
        assertTrue(message(expectedAccessorClass, modelObject, accessor), expectedAccessorClass.isInstance(accessor));
    }

    private String message(Class<?> expectedAccessorClass, Object modelObject, IAccessor accessor) {
        return "Expected an accessor of type " + expectedAccessorClass.getName() + " for model object "
                + modelObject.getClass().getName() + " but got "
                + (accessor == null ? "null" : accessor.getClass().getName());
    }

    private boolean isUnsupportedTypeException(Throwable throwable) {
        Throwable current = throwable;
        int depth = 0;
        while (current != null && depth++ < MAX_CAUSE_DEPTH) {
            if (current instanceof UnsupportedTypeException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    // ---------------------------------------------------------------------------------------------
    // Construction / cache loader provision
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstanceOfAccessorCache() {
        final AccessorCacheR5 newCache = new AccessorCacheR5();
        assertThat(newCache, Matchers.notNullValue());
        assertThat(newCache, Matchers.instanceOf(AccessorCache.class));
        assertThat(newCache, Matchers.instanceOf(IAccessorCache.class));
    }

    @Test
    public void testProvideCacheLoaderReturnsCacheLoader() {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        assertThat(loader, Matchers.notNullValue());
    }

    @Test
    public void testProvideCacheLoaderReturnsNewLoaderOnEachInvocation() {
        final CacheLoader<Object, IAccessor> first = cache.provideCacheLoader();
        final CacheLoader<Object, IAccessor> second = cache.provideCacheLoader();
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second);
    }

    // ---------------------------------------------------------------------------------------------
    // Resources
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetAccessorForProperty() {
        assertCacheReturns(PropertyAccessorR5.class, new Property());
    }

    @Test
    public void testGetAccessorForCodeSystem() {
        final IAccessor accessor = cache.getAccessor(new CodeSystem());
        assertCacheReturns(CodeSystemAccessorR5.class, new CodeSystem());
        assertTrue("CodeSystem accessor must be a CanonicalResource accessor",
                accessor instanceof CanonicalResourceAccessorR5);
    }

    @Test
    public void testGetAccessorForStructureDefinition() {
        final IAccessor accessor = cache.getAccessor(new StructureDefinition());
        assertCacheReturns(StructureDefinitionAccessorR5.class, new StructureDefinition());
        assertTrue("StructureDefinition accessor must be a CanonicalResource accessor",
                accessor instanceof CanonicalResourceAccessorR5);
    }

    @Test
    public void testGetAccessorForValueSet() {
        final IAccessor accessor = cache.getAccessor(new ValueSet());
        assertCacheReturns(ValueSetAccessorR5.class, new ValueSet());
        assertTrue("ValueSet accessor must be a MetadataResource accessor",
                accessor instanceof MetadataResourceAccessorR5);
        assertTrue("ValueSet accessor must be a CanonicalResource accessor",
                accessor instanceof CanonicalResourceAccessorR5);
    }

    @Test
    public void testGetAccessorForDomainResource() {
        assertCacheReturns(DomainResourceAccessorR5.class, new Patient());
    }

    @Test
    public void testGetAccessorForCanonicalResource() {
        assertCacheReturns(CanonicalResourceAccessorR5.class, new ConceptMap());
    }

    // ---------------------------------------------------------------------------------------------
    // Elements / backbone elements
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetAccessorForBackboneElement() {
        assertCacheReturns(BackboneElementAccessorR5.class, new BackboneElement());
    }

    @Test
    public void testGetAccessorForElement() {
        final IAccessor accessor = cache.getAccessor(new Element());
        assertCacheReturns(ElementAccessorR5.class, new Element());
        assertTrue("Element accessor must be a Base accessor",
                accessor instanceof de.fhlintstone.accessors.model.BaseAccessorR5);
    }

    @Test
    public void testGetAccessorForElementDefinition() {
        final IAccessor accessor = cache.getAccessor(new ElementDefinition());
        assertCacheReturns(ElementDefinitionAccessorR5.class, new ElementDefinition());
        assertTrue("ElementDefinition accessor must be a BackboneType accessor",
                accessor instanceof BackboneTypeAccessorR5);
    }

    @Test
    public void testGetAccessorForElementDefinitionBindingComponent() {
        assertCacheReturns(ElementDefinitionBindingComponentAccessorR5.class,
                new ElementDefinitionBindingComponent());
    }

    @Test
    public void testGetAccessorForTypeRefComponent() {
        assertCacheReturns(ElementTypeRefComponentAccessorR5.class, new TypeRefComponent());
    }

    // ---------------------------------------------------------------------------------------------
    // Data types
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetAccessorForExtension() {
        final IAccessor accessor = cache.getAccessor(new Extension());
        assertCacheReturns(ExtensionAccessorR5.class, new Extension());
        assertTrue("Extension accessor must be a Type accessor", accessor instanceof TypeAccessorR5);
    }

    @Test
    public void testGetAccessorForCanonicalType() {
        final IAccessor accessor = cache.getAccessor(new CanonicalType());
        assertCacheReturns(CanonicalTypeAccessorR5.class, new CanonicalType());
        assertTrue("CanonicalType accessor must be a UriType accessor",
                accessor instanceof UriTypeAccessorR5);
    }

    @Test
    public void testGetAccessorForUriType() {
        final IAccessor accessor = cache.getAccessor(new UriType());
        assertCacheReturns(UriTypeAccessorR5.class, new UriType());
        assertTrue("UriType accessor must be a PrimitiveType accessor",
                accessor instanceof PrimitiveTypeAccessorR5);
    }

    @Test
    public void testGetAccessorForPrimitiveType() {
        assertCacheReturns(PrimitiveTypeAccessorR5.class, new StringType());
    }

    @Test
    public void testGetAccessorForDataType() {
        final IAccessor accessor = cache.getAccessor(new HumanName());
        assertCacheReturns(TypeAccessorR5.class, new HumanName());
        assertTrue("DataType accessor must be an Element accessor", accessor instanceof ElementAccessorR5);
    }

    // ---------------------------------------------------------------------------------------------
    // Components
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetAccessorForConceptDefinitionComponent() {
        assertCacheReturns(ConceptDefinitionComponentAccessorR5.class, new ConceptDefinitionComponent());
    }

    @Test
    public void testGetAccessorForConceptPropertyComponent() {
        assertCacheReturns(ConceptPropertyComponentAccessorR5.class, new ConceptPropertyComponent());
    }

    @Test
    public void testGetAccessorForConceptReferenceComponent() {
        assertCacheReturns(ConceptReferenceComponentAccessorR5.class, new ConceptReferenceComponent());
    }

    @Test
    public void testGetAccessorForConceptSetComponent() {
        assertCacheReturns(ConceptSetComponentAccessorR5.class, new ConceptSetComponent());
    }

    @Test
    public void testGetAccessorForConceptSetFilterComponent() {
        assertCacheReturns(ConceptSetFilterComponentAccessorR5.class, new ConceptSetFilterComponent());
    }

    @Test
    public void testGetAccessorForValueSetComposeComponent() {
        assertCacheReturns(ValueSetComposeComponentAccessorR5.class, new ValueSetComposeComponent());
    }

    @Test
    public void testGetAccessorForStructureDefinitionDifferentialComponent() {
        assertCacheReturns(StructureDefinitionDifferentialComponentAccessorR5.class,
                new StructureDefinitionDifferentialComponent());
    }

    @Test
    public void testGetAccessorForStructureDefinitionSnapshotComponent() {
        assertCacheReturns(StructureDefinitionSnapshotComponentAccessorR5.class,
                new StructureDefinitionSnapshotComponent());
    }

    // ---------------------------------------------------------------------------------------------
    // The cache loader directly
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testCacheLoaderLoadsAccessorsForAllSupportedModelObjects() throws Exception {
        assertCacheLoaderReturns(PropertyAccessorR5.class, new Property());
        assertCacheLoaderReturns(CodeSystemAccessorR5.class, new CodeSystem());
        assertCacheLoaderReturns(StructureDefinitionAccessorR5.class, new StructureDefinition());
        assertCacheLoaderReturns(ValueSetAccessorR5.class, new ValueSet());
        assertCacheLoaderReturns(DomainResourceAccessorR5.class, new Patient());
        assertCacheLoaderReturns(CanonicalResourceAccessorR5.class, new ConceptMap());
        assertCacheLoaderReturns(BackboneElementAccessorR5.class, new BackboneElement());
        assertCacheLoaderReturns(ElementAccessorR5.class, new Element());
        assertCacheLoaderReturns(ElementDefinitionAccessorR5.class, new ElementDefinition());
        assertCacheLoaderReturns(ElementDefinitionBindingComponentAccessorR5.class,
                new ElementDefinitionBindingComponent());
        assertCacheLoaderReturns(ElementTypeRefComponentAccessorR5.class, new TypeRefComponent());
        assertCacheLoaderReturns(ExtensionAccessorR5.class, new Extension());
        assertCacheLoaderReturns(CanonicalTypeAccessorR5.class, new CanonicalType());
        assertCacheLoaderReturns(UriTypeAccessorR5.class, new UriType());
        assertCacheLoaderReturns(PrimitiveTypeAccessorR5.class, new StringType());
        assertCacheLoaderReturns(TypeAccessorR5.class, new HumanName());
        assertCacheLoaderReturns(ConceptDefinitionComponentAccessorR5.class, new ConceptDefinitionComponent());
        assertCacheLoaderReturns(ConceptPropertyComponentAccessorR5.class, new ConceptPropertyComponent());
        assertCacheLoaderReturns(ConceptReferenceComponentAccessorR5.class, new ConceptReferenceComponent());
        assertCacheLoaderReturns(ConceptSetComponentAccessorR5.class, new ConceptSetComponent());
        assertCacheLoaderReturns(ConceptSetFilterComponentAccessorR5.class, new ConceptSetFilterComponent());
        assertCacheLoaderReturns(ValueSetComposeComponentAccessorR5.class, new ValueSetComposeComponent());
        assertCacheLoaderReturns(StructureDefinitionDifferentialComponentAccessorR5.class,
                new StructureDefinitionDifferentialComponent());
        assertCacheLoaderReturns(StructureDefinitionSnapshotComponentAccessorR5.class,
                new StructureDefinitionSnapshotComponent());
    }

    @Test
    public void testCacheLoaderThrowsUnsupportedTypeExceptionForUnsupportedModelObject() throws Exception {
        final CacheLoader<Object, IAccessor> loader = cache.provideCacheLoader();
        try {
            loader.load(new Object());
            fail("Expected an UnsupportedTypeException for an unsupported model object");
        } catch (UnsupportedTypeException e) {
            assertNotNull(e);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Typed accessor requests and caching behaviour
    // ---------------------------------------------------------------------------------------------

    @Test
    public void testGetAccessorWithConcreteAccessorType() {
        final CodeSystemAccessorR5 accessor = cache.getAccessor(new CodeSystem(), CodeSystemAccessorR5.class);
        assertNotNull(accessor);
        assertThat(accessor, Matchers.instanceOf(CodeSystemAccessorR5.class));
    }

    @Test
    public void testGetAccessorWithAccessorType() {
        final ICodeSystemAccessor accessor = cache.getAccessor(new CodeSystem(), ICodeSystemAccessor.class);
        assertNotNull(accessor);
        assertTrue("Expected a CodeSystemAccessorR5 but got " + accessor.getClass().getName(),
                accessor instanceof CodeSystemAccessorR5);
    }

    @Test
    public void testGetAccessorWithPropertyAccessorType() {
        final IPropertyAccessor accessor = cache.getAccessor(new Property(), IPropertyAccessor.class);
        assertNotNull(accessor);
        assertTrue("Expected a PropertyAccessorR5 but got " + accessor.getClass().getName(),
                accessor instanceof PropertyAccessorR5);
    }

    @Test
    public void testGetAccessorReturnsCachedInstanceForRepeatedRequests() {
        final CodeSystem codeSystem = new CodeSystem();
        final IAccessor first = cache.getAccessor(codeSystem);
        final IAccessor second = cache.getAccessor(codeSystem);
        assertNotNull(first);
        assertSame("The cache must return the very same accessor instance", first, second);
    }

    @Test
    public void testGetAccessorThrowsForUnsupportedModelObject() {
        final Object unsupported = new Object();
        try {
            final IAccessor accessor = cache.getAccessor(unsupported);
            fail("Expected an exception for the unsupported model object " + unsupported.getClass().getName()
                    + " but received " + accessor);
        } catch (Exception e) {
            assertTrue("Expected an UnsupportedTypeException but caught " + e, isUnsupportedTypeException(e));
        }
    }
}

