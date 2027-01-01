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

import com.google.common.cache.CacheLoader;

import de.fhlintstone.accessors.AccessorCache;
import de.fhlintstone.accessors.AccessorCacheR4B;
import de.fhlintstone.accessors.IAccessor;
import de.fhlintstone.accessors.IAccessorCache;
import de.fhlintstone.accessors.UnsupportedTypeException;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.model.ExtensionAccessorR4B;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;

import org.hl7.fhir.r4b.model.BackboneElement;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.ValueSet;

import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link AccessorCacheR4B}.
 *
 * <p>The class under test only contributes a constructor and the protected
 * {@code provideCacheLoader()} factory; the observable behaviour is therefore
 * tested through the inherited {@code getAccessor(..)} methods as well as
 * through the cache loader itself.</p>
 */
public class AccessorCacheR4BTest {

    private AccessorCacheR4B cacheUnderTest;

    @Before
    public void setUp() {
        cacheUnderTest = new AccessorCacheR4B();
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorCreatesAUsableCache() {
        AccessorCacheR4B cache = new AccessorCacheR4B();

        assertThat(cache, is(notNullValue()));
        assertTrue("The cache must be an AccessorCache", cache instanceof AccessorCache);
        assertTrue("The cache must expose the IAccessorCache contract", cache instanceof IAccessorCache);
        assertThat(cacheUnderTest, is(notNullValue()));
    }

    // ------------------------------------------------------------------
    // provideCacheLoader()
    // ------------------------------------------------------------------

    @Test
    public void provideCacheLoaderReturnsALoaderForTheR4BModel() throws Exception {
        CacheLoader<Object, IAccessor> cacheLoader = cacheUnderTest.provideCacheLoader();

        assertThat("provideCacheLoader() must not return null", cacheLoader, is(notNullValue()));
        assertThat(cacheLoader.load(new CodeSystem()), is(instanceOfAccessor(CodeSystemAccessorR4B.class)));
    }

    @Test
    public void cacheLoaderCreatesAFreshAccessorOnEveryInvocation() throws Exception {
        CacheLoader<Object, IAccessor> cacheLoader = cacheUnderTest.provideCacheLoader();
        CodeSystem codeSystem = new CodeSystem();

        IAccessor first = cacheLoader.load(codeSystem);
        IAccessor second = cacheLoader.load(codeSystem);

        assertNotNull(first);
        assertNotNull(second);
        assertEquals(CodeSystemAccessorR4B.class, first.getClass());
        assertEquals(CodeSystemAccessorR4B.class, second.getClass());
        // the loader itself does no caching - the surrounding cache does
        assertNotSame("The cache loader must create a new accessor per call", first, second);
    }

    // ------------------------------------------------------------------
    // getAccessor(Object) - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void providesAnAccessorForTopLevelResources() {
        assertAccessorFor(new CodeSystem(), CodeSystemAccessorR4B.class);
        assertAccessorFor(new ValueSet(), ValueSetAccessorR4B.class);
        assertAccessorFor(new StructureDefinition(), StructureDefinitionAccessorR4B.class);
    }

    @Test
    public void providesAnAccessorForDomainResources() {
        assertAccessorFor(new Patient(), DomainResourceAccessorR4B.class);
        assertTrue(DomainResourceAccessorR4B.class.isInstance(cacheUnderTest.getAccessor(new Patient())));
    }

    @Test
    public void providesAnAccessorForNestedComponents() {
        assertAccessorFor(new CodeSystem.ConceptDefinitionComponent(),
                ConceptDefinitionComponentAccessorR4B.class);
        assertAccessorFor(new CodeSystem.ConceptPropertyComponent(),
                ConceptPropertyComponentAccessorR4B.class);
        assertAccessorFor(new ValueSet.ConceptReferenceComponent(),
                ConceptReferenceComponentAccessorR4B.class);
        assertAccessorFor(new ValueSet.ConceptSetComponent(), ConceptSetComponentAccessorR4B.class);
        assertAccessorFor(new ValueSet.ConceptSetFilterComponent(), ConceptSetFilterComponentAccessorR4B.class);
        assertAccessorFor(new StructureDefinition.StructureDefinitionDifferentialComponent(),
                StructureDefinitionDifferentialComponentAccessorR4B.class);
        assertAccessorFor(new StructureDefinition.StructureDefinitionSnapshotComponent(),
                StructureDefinitionSnapshotComponentAccessorR4B.class);
        assertAccessorFor(new ValueSet.ValueSetComposeComponent(), ValueSetComposeComponentAccessorR4B.class);
        assertAccessorFor(new ElementDefinition.ElementDefinitionBindingComponent(),
                ElementDefinitionBindingComponentAccessorR4B.class);
        assertAccessorFor(new ElementDefinition.TypeRefComponent(), ElementTypeRefComponentAccessorR4B.class);
    }

    @Test
    public void providesAnAccessorForStructuralElementsAndPrimitiveTypes() {
        assertAccessorFor(new BackboneElement(), BackboneElementAccessorR4B.class);
        assertAccessorFor(new ElementDefinition(), ElementDefinitionAccessorR4B.class);
        assertAccessorFor(new Extension(), ExtensionAccessorR4B.class);
        assertAccessorFor(new CanonicalType(), CanonicalTypeAccessorR4B.class);
        assertAccessorFor(new UriType(), UriTypeAccessorR4B.class);
        assertAccessorFor(new StringType(), PrimitiveTypeAccessorR4B.class);
    }

    /**
     * Every accessor must also honour the interface it advertises - this is the
     * reason why a release specific cache implementation exists at all.
     */
    @Test
    public void everyAccessorImplementsItsMatchingInterface() {
        assertImplements(new CodeSystem(), ICodeSystemAccessor.class);
        assertImplements(new ValueSet(), IValueSetAccessor.class);
        assertImplements(new StructureDefinition(), IStructureDefinitionAccessor.class);
        assertImplements(new Patient(), IDomainResourceAccessor.class);
        assertImplements(new CodeSystem.ConceptDefinitionComponent(), IConceptDefinitionComponentAccessor.class);
        assertImplements(new CodeSystem.ConceptPropertyComponent(), IConceptPropertyComponentAccessor.class);
        assertImplements(new ValueSet.ConceptReferenceComponent(), IConceptReferenceComponentAccessor.class);
        assertImplements(new ValueSet.ConceptSetComponent(), IConceptSetComponentAccessor.class);
        assertImplements(new ValueSet.ConceptSetFilterComponent(), IConceptSetFilterComponentAccessor.class);
        assertImplements(new StructureDefinition.StructureDefinitionDifferentialComponent(),
                IStructureDefinitionDifferentialComponentAccessor.class);
        assertImplements(new StructureDefinition.StructureDefinitionSnapshotComponent(),
                IStructureDefinitionSnapshotComponentAccessor.class);
        assertImplements(new ValueSet.ValueSetComposeComponent(), IValueSetComposeComponentAccessor.class);
        assertImplements(new BackboneElement(), IBackboneElementAccessor.class);
        assertImplements(new ElementDefinition(), IElementDefinitionAccessor.class);
        assertImplements(new ElementDefinition.ElementDefinitionBindingComponent(),
                IElementDefinitionBindingComponentAccessor.class);
        assertImplements(new ElementDefinition.TypeRefComponent(), IElementTypeRefComponentAccessor.class);
        assertImplements(new Extension(), IExtensionAccessor.class);
        assertImplements(new CanonicalType(), ICanonicalTypeAccessor.class);
        assertImplements(new UriType(), IUriTypeAccessor.class);
        assertImplements(new StringType(), IPrimitiveTypeAccessor.class);
    }

    // ------------------------------------------------------------------
    // getAccessor(Object) - edge cases
    // ------------------------------------------------------------------

    /**
     * The switch is ordered: the most specific pattern must win over the
     * patterns of its supertypes.
     */
    @Test
    public void theMostSpecificPatternWinsOverThePatternsOfItsSupertypes() {
        // ConceptDefinitionComponent is a BackboneElement
        assertAccessorFor(new CodeSystem.ConceptDefinitionComponent(),
                ConceptDefinitionComponentAccessorR4B.class);
        // ElementDefinition is a BackboneType / Type / Element
        assertAccessorFor(new ElementDefinition(), ElementDefinitionAccessorR4B.class);
        // ElementDefinitionBindingComponent is an Element
        assertAccessorFor(new ElementDefinition.ElementDefinitionBindingComponent(),
                ElementDefinitionBindingComponentAccessorR4B.class);
        // CanonicalType is a UriType and a PrimitiveType<String>
        assertAccessorFor(new CanonicalType(), CanonicalTypeAccessorR4B.class);
        // UriType is a PrimitiveType<String>
        assertAccessorFor(new UriType(), UriTypeAccessorR4B.class);
    }

    @Test
    public void repeatedLookupsOfTheSameModelObjectReturnTheSameAccessor() {
        CodeSystem codeSystem = new CodeSystem();

        IAccessor first = cacheUnderTest.getAccessor(codeSystem);
        IAccessor second = cacheUnderTest.getAccessor(codeSystem);

        assertNotNull(first);
        assertThat(second, is(sameInstance(first)));
    }

    @Test
    public void differentModelObjectsReceiveDifferentAccessors() {
        CodeSystem codeSystem = new CodeSystem();
        ValueSet valueSet = new ValueSet();

        IAccessor codeSystemAccessor = cacheUnderTest.getAccessor(codeSystem);
        IAccessor valueSetAccessor = cacheUnderTest.getAccessor(valueSet);

        assertEquals(CodeSystemAccessorR4B.class, codeSystemAccessor.getClass());
        assertEquals(ValueSetAccessorR4B.class, valueSetAccessor.getClass());
        assertNotSame("Two different model objects must not share one accessor",
                codeSystemAccessor, valueSetAccessor);
    }

    @Test
    public void cachesAreScopedToTheIndividualCacheInstance() {
        AccessorCacheR4B otherCache = new AccessorCacheR4B();
        ValueSet valueSet = new ValueSet();

        assertNotSame("Each cache instance must maintain its own entries",
                cacheUnderTest.getAccessor(valueSet), otherCache.getAccessor(valueSet));
    }

    // ------------------------------------------------------------------
    // getAccessor(Object, Class)
    // ------------------------------------------------------------------

    @Test
    public void typedLookupReturnsTheVerySameCachedAccessor() {
        ElementDefinition elementDefinition = new ElementDefinition();

        IAccessor untypedAccessor = cacheUnderTest.getAccessor(elementDefinition);
        IAccessor typedAccessor = cacheUnderTest.getAccessor(elementDefinition, IAccessor.class);

        assertNotNull(typedAccessor);
        assertEquals(ElementDefinitionAccessorR4B.class, typedAccessor.getClass());
        assertThat(typedAccessor, is(sameInstance(untypedAccessor)));
    }

    @Test
    public void typedLookupWorksForEverySupportedModelType() {
        assertEquals(CodeSystemAccessorR4B.class,
                cacheUnderTest.getAccessor(new CodeSystem(), IAccessor.class).getClass());
        assertEquals(ConceptSetComponentAccessorR4B.class,
                cacheUnderTest.getAccessor(new ValueSet.ConceptSetComponent(), IAccessor.class).getClass());
        assertEquals(UriTypeAccessorR4B.class,
                cacheUnderTest.getAccessor(new UriType(), IAccessor.class).getClass());
    }

    // ------------------------------------------------------------------
    // error scenarios
    // ------------------------------------------------------------------

    /**
     * Objects outside of the FHIR R4B model hierarchy fall through to the
     * {@code default ->} branch and must be reported as unsupported.
     *
     * <p>The check is performed on the cache loader directly, because the
     * surrounding cache may wrap the throwable thrown out of {@code load(..)}.
     * Therefore the assertion inspects the whole cause chain.</p>
     */
    @Test
    public void loadingAnObjectOutsideOfTheModelHierarchyIsReportedAsUnsupported() throws Exception {
        CacheLoader<Object, IAccessor> cacheLoader = cacheUnderTest.provideCacheLoader();
        Object[] unsupportedKeys = {"a plain string", Integer.valueOf(42), Boolean.TRUE, new Object()};

        for (Object unsupportedKey : unsupportedKeys) {
            boolean failedAsExpected = false;
            try {
                cacheLoader.load(unsupportedKey);
            } catch (Throwable thrown) {
                failedAsExpected = hasUnsupportedTypeExceptionInChain(thrown);
            }
            assertTrue("Loading '" + unsupportedKey + "' must fail with an UnsupportedTypeException",
                    failedAsExpected);
        }
    }

    @Test
    public void theDefaultBranchIsTakenForUnknownSubclassesOfKnownTypes() throws Exception {
        CacheLoader<Object, IAccessor> cacheLoader = cacheUnderTest.provideCacheLoader();

        // an array is neither a FHIR model object nor comparable to any pattern
        boolean failedAsExpected = false;
        try {
            cacheLoader.load(new Object[0]);
        } catch (Throwable thrown) {
            failedAsExpected = hasUnsupportedTypeExceptionInChain(thrown);
        }

        assertTrue("Arrays are not part of the FHIR model hierarchy and must be rejected",
                failedAsExpected);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private void assertAccessorFor(Object modelObject, Class<?> expectedAccessorClass) {
        IAccessor accessor = cacheUnderTest.getAccessor(modelObject);

        assertNotNull("No accessor was created for " + modelObject.getClass().getName(), accessor);
        assertTrue(modelObject.getClass().getName() + " must be handled by " + expectedAccessorClass.getName(),
                expectedAccessorClass.isInstance(accessor));
        assertEquals("Unexpected accessor implementation for " + modelObject.getClass().getName(),
                expectedAccessorClass, accessor.getClass());
    }

    private void assertImplements(Object modelObject, Class<?> expectedInterface) {
        IAccessor accessor = cacheUnderTest.getAccessor(modelObject);

        assertNotNull(accessor);
        assertTrue(modelObject.getClass().getName() + " must yield an " + expectedInterface.getSimpleName(),
                expectedInterface.isInstance(accessor));
    }

    private static boolean hasUnsupportedTypeExceptionInChain(Throwable candidate) {
        Throwable current = candidate;
        int guard = 10;
        while (current != null && guard-- > 0) {
            if (current instanceof UnsupportedTypeException) {
                return true;
            }
            Throwable cause = current.getCause();
            current = (cause == current) ? null : cause;
        }
        return false;
    }

    private static org.hamcrest.Matcher<Object> instanceOfAccessor(final Class<?> expectedType) {
        return new org.hamcrest.BaseMatcher<Object>() {
            @Override
            public boolean matches(Object actual) {
                return actual != null && expectedType.isInstance(actual);
            }

            @Override
            public void describeMismatch(Object actual, org.hamcrest.Description description) {
                description.appendText("was ").appendValue(actual == null ? null : actual.getClass());
            }

            @Override
            public void _dont_implement_Matcher___instead_extend_BaseMatcher_() {
                // no-op
            }
        };
    }
}
