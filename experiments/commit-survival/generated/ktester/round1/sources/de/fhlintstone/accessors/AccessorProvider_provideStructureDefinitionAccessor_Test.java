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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;
import static org.mockito.Mockito.doThrow;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.util.Arrays;

class AccessorProvider_provideStructureDefinitionAccessor_Test {

    /**
     * Shared (immutable during testing) sample resources used by several tests.
     */
    private static org.hl7.fhir.r4.model.StructureDefinition r4StructureDefinition;

    private static org.hl7.fhir.r4b.model.StructureDefinition r4bStructureDefinition;

    private static org.hl7.fhir.r5.model.StructureDefinition r5StructureDefinition;

    @Mock
    IContextProvider contextProvider;

    @Mock
    IPackageRegistry packageRegistry;

    AccessorProvider accessorProvider;

    /**
     * Canonical name of the expected R4 model type (used to build/verify error messages).
     */
    private static final String EXPECTED_TYPE_R4 = "org.hl7.fhir.r4.model.StructureDefinition";

    /**
     * Canonical name of the expected R4B model type.
     */
    private static final String EXPECTED_TYPE_R4B = "org.hl7.fhir.r4b.model.StructureDefinition";

    /**
     * Canonical name of the expected R5 model type.
     */
    private static final String EXPECTED_TYPE_R5 = "org.hl7.fhir.r5.model.StructureDefinition";

    /**
     * Mockito session started in {@link #setupBeforeEach()} and finished afterwards.
     */
    private MockitoSession mockitoSession;

    /**
     * Canonical name of the R4 accessor cache implementation.
     */
    private static final String ACCESSOR_CACHE_R4_CLASS_NAME = "de.fhlintstone.accessors.AccessorCacheR4";

    /**
     * User defined sub type used to verify that the {@code instanceof} guard accepts sub classes.
     */
    static class MyStructureDefinition extends org.hl7.fhir.r4.model.StructureDefinition {

        private static final long serialVersionUID = 1L;
    }

    /**
     * User defined sub type used to verify polymorphic handling in the R5 branch.
     */
    static class MyR5StructureDefinition extends org.hl7.fhir.r5.model.StructureDefinition {

        private static final long serialVersionUID = 1L;
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create the (immutable) sample resources once for all test cases.
        r4StructureDefinition = new org.hl7.fhir.r4.model.StructureDefinition();
        r4StructureDefinition.setId("StructureDefinition/sample");
        r4bStructureDefinition = new org.hl7.fhir.r4b.model.StructureDefinition();
        r4bStructureDefinition.setId("StructureDefinition/sample");
        r5StructureDefinition = new org.hl7.fhir.r5.model.StructureDefinition();
        r5StructureDefinition.setId("StructureDefinition/sample");
    }

    @BeforeEach
    void setupBeforeEach() {
        final MockitoSession mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
        // Register the session so that it can be finished afterwards.
        this.mockitoSession = mockito;
        this.accessorProvider = mock(AccessorProvider.class, withSettings().useConstructor(this.contextProvider, this.packageRegistry).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        if (this.mockitoSession != null) {
            this.mockitoSession.finishMocking();
            this.mockitoSession = null;
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        r4StructureDefinition = null;
        r4bStructureDefinition = null;
        r5StructureDefinition = null;
    }

    private void givenFhirVersion(final FhirVersionEnum version) {
        doReturn(Optional.of(version)).when(this.contextProvider).getFhirVersion();
    }

    /**
     * Stubs the context provider with an empty {@link Optional} (no FHIR version resolvable).
     */
    private void givenEmptyFhirVersion() {
        doReturn(Optional.empty()).when(this.contextProvider).getFhirVersion();
    }

    /**
     * Stubs the context provider with a misbehaving {@code null} return value.
     */
    private void givenNullFhirVersionOptional() {
        doReturn(null).when(this.contextProvider).getFhirVersion();
    }

    /**
     * Creates a fresh R4 {@code StructureDefinition} with the given logical id.
     */
    private static org.hl7.fhir.r4.model.StructureDefinition newR4StructureDefinition(final String id) {
        final org.hl7.fhir.r4.model.StructureDefinition result = new org.hl7.fhir.r4.model.StructureDefinition();
        result.setId("StructureDefinition/" + id);
        result.setUrl("http://example.com/StructureDefinition/" + id);
        return result;
    }

    private void writeCacheSupplier(final Supplier<IAccessorCache> supplier) throws ReflectiveOperationException {
        final Field field = AccessorProvider.class.getDeclaredField("cacheSupplier");
        field.setAccessible(true);
        field.set(this.accessorProvider, supplier);
    }

    /**
     * Determines a FHIR version which is <em>not</em> handled by the accessor provider.
     *
     * <p>The concrete constant is derived from the available enum values so that this test does not
     * depend on the exact spelling of the legacy FHIR version constants.
     *
     * @return a FHIR version other than {@code R4}, {@code R4B} or {@code R5}
     */
    private static FhirVersionEnum unsupportedFhirVersion() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4 && version != FhirVersionEnum.R4B && version != FhirVersionEnum.R5).findFirst().orElseThrow(() -> new IllegalStateException("No unsupported FHIR version available for this test."));
    }

    @Test
    void test_provideStructureDefinitionAccessor_R4_Success() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4);
        // when
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition);
        // then
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
    }

    @Test
    void test_provideStructureDefinitionAccessor_R4B_Success() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4B);
        // when
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(r4bStructureDefinition);
        // then
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
    }

    @Test
    void test_provideStructureDefinitionAccessor_R5_Success() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R5);
        // when
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(r5StructureDefinition);
        // then
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
    }

    @Test
    void test_provideStructureDefinitionAccessor_R4_WrongResourceType() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = new org.hl7.fhir.r4.model.Patient();
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(resource)).withMessageContaining("org.hl7.fhir.r4.model.StructureDefinition").withMessageContaining(org.hl7.fhir.r4.model.Patient.class.getCanonicalName());
    }

    @Test
    void test_provideStructureDefinitionAccessor_R4B_WrongResourceType() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4B);
        final IBaseResource resource = new org.hl7.fhir.r4.model.StructureDefinition();
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(resource)).withMessageContaining("org.hl7.fhir.r4b.model.StructureDefinition");
    }

    @Test
    void test_provideStructureDefinitionAccessor_R5_WrongResourceType() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R5);
        final IBaseResource resource = new org.hl7.fhir.r4b.model.StructureDefinition();
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(resource)).withMessageContaining("org.hl7.fhir.r5.model.StructureDefinition");
    }

    @Test
    void test_provideStructureDefinitionAccessor_UnsupportedFhirVersion() {
        // given
        this.givenFhirVersion(unsupportedFhirVersion());
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition));
    }

    @Test
    void test_provideStructureDefinitionAccessor_MissingFhirVersion() {
        // given
        doReturn(Optional.empty()).when(this.contextProvider).getFhirVersion();
        // when / then
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition));
    }

    @SuppressWarnings("unchecked")
    private Supplier<IAccessorCache> readCacheSupplier() throws ReflectiveOperationException {
        final Field field = AccessorProvider.class.getDeclaredField("cacheSupplier");
        field.setAccessible(true);
        return (Supplier<IAccessorCache>) field.get(this.accessorProvider);
    }

    /**
     * Test case group: <em>"R4 FHIR version - provideStructureDefinitionAccessor"</em>.
     *
     * <p>Covers: happy path, rejection of a foreign R4 resource type, rejection of an R4B
     * StructureDefinition while the context reports R4, the documented {@code null} behaviour and
     * the caching (identity) behaviour for repeated lookups of the same resource.
     */
    @Test
    void test_provideStructureDefinitionAccessor_R4() {
        // --- Scenario 1: happy path - a valid R4 StructureDefinition is resolved via AccessorCacheR4
        this.givenFhirVersion(FhirVersionEnum.R4);
        final org.hl7.fhir.r4.model.StructureDefinition structureDefinition = newR4StructureDefinition("example");
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(structureDefinition);
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
        // --- Scenario 2: negative path - a completely different R4 resource type is rejected
        final IBaseResource codeSystem = new org.hl7.fhir.r4.model.CodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(codeSystem)).withMessage(String.format("Expected type %s, actual type %s", EXPECTED_TYPE_R4, org.hl7.fhir.r4.model.CodeSystem.class.getCanonicalName()));
        // --- Scenario 3: version/model mismatch - an R4B StructureDefinition while context says R4
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4bStructureDefinition)).withMessage(String.format("Expected type %s, actual type %s", EXPECTED_TYPE_R4, EXPECTED_TYPE_R4B));
        // --- Scenario 4: documented edge case - a null resource fails the instanceof guard and the
        //                 error message construction dereferences the null reference -> NPE
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor((IBaseResource) null));
        // --- Scenario 5: caching - the very same resource instance is served from the cache
        final IStructureDefinitionAccessor first = this.accessorProvider.provideStructureDefinitionAccessor(structureDefinition);
        final IStructureDefinitionAccessor second = this.accessorProvider.provideStructureDefinitionAccessor(structureDefinition);
        assertThat(first).isNotNull().isSameAs(second);
    }

    /**
     * Test case group: <em>"R4B FHIR version - provideStructureDefinitionAccessor"</em>.
     *
     * <p>Covers: happy path, rejection of an R4 StructureDefinition in an R4B context, rejection of
     * another R4B resource type and the documented {@code null} behaviour.
     */
    @Test
    void test_provideStructureDefinitionAccessor_R4B() {
        // --- Scenario 1: happy path - a valid R4B StructureDefinition is resolved via AccessorCacheR4B
        this.givenFhirVersion(FhirVersionEnum.R4B);
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(r4bStructureDefinition);
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
        // --- Scenario 2: negative path - an R4 StructureDefinition must not be accepted in R4B context
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition)).withMessage(String.format("Expected type %s, actual type %s", EXPECTED_TYPE_R4B, EXPECTED_TYPE_R4));
        // --- Scenario 3: negative path - a different R4B resource type reports its canonical name
        final IBaseResource valueSet = new org.hl7.fhir.r4b.model.ValueSet();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(valueSet)).withMessageContaining("Expected type " + EXPECTED_TYPE_R4B).withMessageContaining(org.hl7.fhir.r4b.model.ValueSet.class.getCanonicalName());
        // --- Scenario 4: documented edge case - null resource triggers an NPE while formatting the message
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor((IBaseResource) null));
    }

    /**
     * Test case group: <em>"R5 FHIR version - provideStructureDefinitionAccessor"</em>.
     *
     * <p>Covers: happy path, rejection of a non-StructureDefinition R5 resource, cross-version
     * rejection of an R4 StructureDefinition and the documented {@code null} behaviour.
     */
    @Test
    void test_provideStructureDefinitionAccessor_R5() {
        // --- Scenario 1: happy path - a valid R5 StructureDefinition is resolved via AccessorCacheR5
        this.givenFhirVersion(FhirVersionEnum.R5);
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(r5StructureDefinition);
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
        // --- Scenario 2: negative path - a different R5 resource type is rejected
        final IBaseResource codeSystem = new org.hl7.fhir.r5.model.CodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(codeSystem)).withMessage(String.format("Expected type %s, actual type %s", EXPECTED_TYPE_R5, org.hl7.fhir.r5.model.CodeSystem.class.getCanonicalName()));
        // --- Scenario 3: cross-version rejection - an R4 StructureDefinition in an R5 context
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition)).withMessage(String.format("Expected type %s, actual type %s", EXPECTED_TYPE_R5, EXPECTED_TYPE_R4));
        // --- Scenario 4: documented edge case - null resource triggers an NPE while formatting the message
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor((IBaseResource) null));
    }

    /**
     * Test case group: <em>"Unsupported / absent FHIR version"</em> - default branch of the switch.
     *
     * <p>Every FHIR version other than R4/R4B/R5 must lead to an {@link UnsupportedFHIRVersionException},
     * independent of the supplied resource.
     */
    @ParameterizedTest(name = "[{index}] unsupported FHIR version {0}")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = { "R4", "R4B", "R5" })
    void test_provideStructureDefinitionAccessor_unsupportedFhirVersion(final FhirVersionEnum fhirVersion) {
        // given
        this.givenFhirVersion(fhirVersion);
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition));
    }

    /**
     * Test case group: <em>"Unsupported / absent FHIR version"</em> - guard coverage.
     *
     * <p>An empty {@link Optional} fails fast with a {@link NoSuchElementException} before the switch
     * is evaluated; a misbehaving provider returning {@code null} results in a {@link NullPointerException}.
     */
    @Test
    void test_provideStructureDefinitionAccessor_missingFhirVersion() {
        // --- Scenario 1: no FHIR version available -> Optional.orElseThrow() fails fast
        this.givenEmptyFhirVersion();
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition));
        // --- Scenario 2: defensive edge case - the provider returns null instead of an Optional
        this.givenNullFhirVersionOptional();
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition));
    }

    /**
     * Test case group: <em>"Cache supplier initialization interaction"</em> - memoization semantics.
     *
     * <p>The accessor cache is built lazily on first use and never rebuilt afterwards, even if the
     * reported FHIR version changes later on ({@code Suppliers.memoize} evaluates exactly once).
     */
    @Test
    void test_provideStructureDefinitionAccessor_cacheSupplierIsMemoized() throws Exception {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4);
        // when - the first invocation lazily creates and memoizes the R4 accessor cache
        this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition);
        final Supplier<IAccessorCache> cacheSupplier = this.readCacheSupplier();
        final IAccessorCache firstCache = cacheSupplier.get();
        final IAccessorCache secondCache = cacheSupplier.get();
        // then - the same (already created) cache instance is handed out every time
        assertThat(firstCache).isNotNull().isSameAs(secondCache);
        assertThat(firstCache.getClass().getName()).isEqualTo(ACCESSOR_CACHE_R4_CLASS_NAME);
        // and - changing the reported FHIR version afterwards does not rebuild the cache
        this.givenFhirVersion(FhirVersionEnum.R5);
        assertThat(cacheSupplier.get()).isSameAs(firstCache);
    }

    /**
     * Test case group: <em>"Cache supplier initialization interaction"</em> - failure propagation.
     *
     * <p>Exceptions raised while resolving the accessor from the cache are propagated to the caller
     * and are not swallowed; the memoized supplier keeps holding the very same cache instance.
     */
    @Test
    void test_provideStructureDefinitionAccessor_cacheLookupFailureIsPropagated() throws Exception {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4);
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        doThrow(new IllegalStateException("accessor cache failure")).when(failingCache).getAccessor(Mockito.any(), Mockito.any());
        final AtomicInteger supplierInvocations = new AtomicInteger();
        this.writeCacheSupplier(Suppliers.memoize(() -> {
            supplierInvocations.incrementAndGet();
            return failingCache;
        }));
        // when / then - the cache exception escapes the method under test
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition)).withMessage("accessor cache failure");
        // a second call still uses the already memoized cache instance (supplier evaluated once)
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(r4StructureDefinition)).withMessage("accessor cache failure");
        assertThat(supplierInvocations).hasValue(1);
    }

    /**
     * Test case group: <em>"Polymorphic / subclass resource handling"</em> - R4 branch.
     *
     * <p>The {@code instanceof}-based type guard must accept user defined sub classes of
     * {@code org.hl7.fhir.r4.model.StructureDefinition}.
     */
    @Test
    void test_provideStructureDefinitionAccessor_R4_acceptsSubclass() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4);
        final MyStructureDefinition mine = new MyStructureDefinition();
        mine.setId("StructureDefinition/mine");
        mine.setUrl("http://example.com/StructureDefinition/mine");
        // when
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(mine);
        // then
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
    }

    /**
     * Test case group: <em>"Polymorphic / subclass resource handling"</em> - R5 branch.
     *
     * <p>Mirrors the R4 polymorphism case for the R5 model hierarchy.
     */
    @Test
    void test_provideStructureDefinitionAccessor_R5_acceptsSubclass() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R5);
        final MyR5StructureDefinition mine = new MyR5StructureDefinition();
        mine.setId("StructureDefinition/mine");
        // when
        final IStructureDefinitionAccessor result = this.accessorProvider.provideStructureDefinitionAccessor(mine);
        // then
        assertThat(result).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
    }

    /**
     * Test case group: <em>"Polymorphic / subclass resource handling"</em> - cache keying.
     *
     * <p>Two <em>different</em> resources under the same FHIR version must yield two distinct
     * accessors; the cache is keyed per resource and must not mix up accessors.
     */
    @Test
    void test_provideStructureDefinitionAccessor_differentResourcesYieldDistinctAccessors() {
        // given
        this.givenFhirVersion(FhirVersionEnum.R4);
        final org.hl7.fhir.r4.model.StructureDefinition resourceA = newR4StructureDefinition("a");
        final org.hl7.fhir.r4.model.StructureDefinition resourceB = newR4StructureDefinition("b");
        // when
        final IStructureDefinitionAccessor accessorA = this.accessorProvider.provideStructureDefinitionAccessor(resourceA);
        final IStructureDefinitionAccessor accessorB = this.accessorProvider.provideStructureDefinitionAccessor(resourceB);
        // then
        assertThat(accessorA).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
        assertThat(accessorB).isNotNull().isInstanceOf(IStructureDefinitionAccessor.class);
        assertThat(accessorA).isNotSameAs(accessorB);
    }
}
