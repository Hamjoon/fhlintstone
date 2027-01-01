package de.fhlintstone.accessors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class AccessorProvider_provideValueSetAccessor_Test {

    private static final String VALUE_SET_URL = "http://foo.bar/ValueSet/test";

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IPackageRegistry packageRegistry;

    private AccessorProvider accessorProvider;

    /**
     * Specialized sub type of the R4 ValueSet model class.
     */
    static final class SpecializedR4ValueSet extends org.hl7.fhir.r4.model.ValueSet {
    }

    /**
     * Specialized sub type of the R5 ValueSet model class.
     */
    static final class SpecializedR5ValueSet extends org.hl7.fhir.r5.model.ValueSet {
    }

    @BeforeEach
    void setupBeforeEach() {
        // "given" phase: the provider under test is built from the mocked dependencies only.
        this.accessorProvider = new AccessorProvider(this.contextProvider, this.packageRegistry);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test.
        this.accessorProvider = null;
    }

    private void givenFhirVersion(final FhirVersionEnum version) {
        doReturn(Optional.of(version)).when(this.contextProvider).getFhirVersion();
    }

    private void givenMissingFhirVersion() {
        doReturn(Optional.empty()).when(this.contextProvider).getFhirVersion();
    }

    /**
     * Picks an arbitrary FHIR version that is <em>not</em> supported by the implementation
     * (e.g. DSTU2 / DSTU3 / STU3 depending on the HAPI version on the classpath). Using
     * {@code values()} keeps the test independent of the concrete enum constants available.
     */
    private static FhirVersionEnum anyUnsupportedFhirVersion() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4 && version != FhirVersionEnum.R4B && version != FhirVersionEnum.R5).findFirst().orElseThrow(() -> new IllegalStateException("no unsupported FHIR version available for testing"));
    }

    private static Stream<FhirVersionEnum> unsupportedFhirVersions() {
        return Arrays.stream(FhirVersionEnum.values()).filter(version -> version != FhirVersionEnum.R4 && version != FhirVersionEnum.R4B && version != FhirVersionEnum.R5);
    }

    /**
     * Builds a minimal but usable ValueSet for the given FHIR version.
     */
    private static IBaseResource valueSetFor(final FhirVersionEnum version) {
        switch(version) {
            case R4:
                return r4ValueSet(VALUE_SET_URL);
            case R4B:
                return r4bValueSet(VALUE_SET_URL);
            case R5:
                return r5ValueSet(VALUE_SET_URL);
            default:
                throw new IllegalArgumentException("unsupported test version " + version);
        }
    }

    private static org.hl7.fhir.r4.model.ValueSet r4ValueSet(final String url) {
        final org.hl7.fhir.r4.model.ValueSet valueSet = new org.hl7.fhir.r4.model.ValueSet();
        valueSet.setUrl(url);
        return valueSet;
    }

    private static org.hl7.fhir.r4b.model.ValueSet r4bValueSet(final String url) {
        final org.hl7.fhir.r4b.model.ValueSet valueSet = new org.hl7.fhir.r4b.model.ValueSet();
        valueSet.setUrl(url);
        return valueSet;
    }

    private static org.hl7.fhir.r5.model.ValueSet r5ValueSet(final String url) {
        final org.hl7.fhir.r5.model.ValueSet valueSet = new org.hl7.fhir.r5.model.ValueSet();
        valueSet.setUrl(url);
        return valueSet;
    }

    private static Object getCacheSupplier(final AccessorProvider provider) {
        try {
            final Field field = AccessorProvider.class.getDeclaredField("cacheSupplier");
            field.setAccessible(true);
            return field.get(provider);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("unable to read the 'cacheSupplier' field", e);
        }
    }

    /**
     * Reads the (possibly still unset) memoized value out of a Guava {@code Suppliers.memoize} supplier.
     */
    private static Object extractMemoizedValue(final Object supplier) {
        for (final Field field : supplier.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            try {
                if (AtomicReference.class.isAssignableFrom(field.getType())) {
                    return ((AtomicReference<?>) field.get(supplier)).get();
                }
                if (Object.class.equals(field.getType()) && "value".equals(field.getName())) {
                    return field.get(supplier);
                }
            } catch (IllegalAccessException e) {
                throw new AssertionError("unable to inspect the memoized value", e);
            }
        }
        throw new AssertionError("unable to inspect the memoized value of " + supplier.getClass());
    }

    /**
     * @return the accessor cache currently held by the memoized supplier or {@code null} if not evaluated yet.
     */
    private Object currentMemoizedCache() {
        return extractMemoizedValue(getCacheSupplier(this.accessorProvider));
    }

    /**
     * Replaces the memoized supplier so that the behaviour of the downstream cache can be simulated.
     */
    private void replaceCacheSupplier(final Supplier<IAccessorCache> replacement) {
        try {
            final Field field = AccessorProvider.class.getDeclaredField("cacheSupplier");
            field.setAccessible(true);
            field.set(this.accessorProvider, replacement);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("unable to replace the 'cacheSupplier' field", e);
        }
    }

    /**
     * Covers the {@code else} branch of every supported version, including the cross version
     * mismatches, and verifies the exact error message template.
     */
    static Stream<Arguments> wrongResourceTypeScenarios() {
        return Stream.of(Arguments.of(FhirVersionEnum.R4, (Supplier<IBaseResource>) org.hl7.fhir.r4.model.CodeSystem::new, "Expected type org.hl7.fhir.r4.model.ValueSet, actual type org.hl7.fhir.r4.model.CodeSystem"), Arguments.of(FhirVersionEnum.R4, (Supplier<IBaseResource>) org.hl7.fhir.r4b.model.ValueSet::new, "Expected type org.hl7.fhir.r4.model.ValueSet, actual type org.hl7.fhir.r4b.model.ValueSet"), Arguments.of(FhirVersionEnum.R4B, (Supplier<IBaseResource>) org.hl7.fhir.r4b.model.CodeSystem::new, "Expected type org.hl7.fhir.r4b.model.ValueSet, actual type org.hl7.fhir.r4b.model.CodeSystem"), Arguments.of(FhirVersionEnum.R4B, (Supplier<IBaseResource>) org.hl7.fhir.r5.model.ValueSet::new, "Expected type org.hl7.fhir.r4b.model.ValueSet, actual type org.hl7.fhir.r5.model.ValueSet"), Arguments.of(FhirVersionEnum.R5, (Supplier<IBaseResource>) org.hl7.fhir.r5.model.CodeSystem::new, "Expected type org.hl7.fhir.r5.model.ValueSet, actual type org.hl7.fhir.r5.model.CodeSystem"), Arguments.of(FhirVersionEnum.R5, (Supplier<IBaseResource>) org.hl7.fhir.r4.model.ValueSet::new, "Expected type org.hl7.fhir.r5.model.ValueSet, actual type org.hl7.fhir.r4.model.ValueSet"));
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) returns an accessor for an R4 ValueSet")
    void test_provideValueSetAccessorByResource_R4_Success() {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final org.hl7.fhir.r4.model.ValueSet resource = new org.hl7.fhir.r4.model.ValueSet();
        resource.setUrl(VALUE_SET_URL);
        // when
        final IValueSetAccessor result = this.accessorProvider.provideValueSetAccessor(resource);
        // then
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) returns an accessor for an R4B ValueSet")
    void test_provideValueSetAccessorByResource_R4B_Success() {
        // given
        givenFhirVersion(FhirVersionEnum.R4B);
        final org.hl7.fhir.r4b.model.ValueSet resource = new org.hl7.fhir.r4b.model.ValueSet();
        resource.setUrl(VALUE_SET_URL);
        // when
        final IValueSetAccessor result = this.accessorProvider.provideValueSetAccessor(resource);
        // then
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) returns an accessor for an R5 ValueSet")
    void test_provideValueSetAccessorByResource_R5_Success() {
        // given
        givenFhirVersion(FhirVersionEnum.R5);
        final org.hl7.fhir.r5.model.ValueSet resource = new org.hl7.fhir.r5.model.ValueSet();
        resource.setUrl(VALUE_SET_URL);
        // when
        final IValueSetAccessor result = this.accessorProvider.provideValueSetAccessor(resource);
        // then
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) fails for a non R4 ValueSet resource")
    void test_provideValueSetAccessorByResource_R4_WrongResourceType() {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessageContaining("org.hl7.fhir.r4.model.ValueSet");
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) fails for a non R4B ValueSet resource")
    void test_provideValueSetAccessorByResource_R4B_WrongResourceType() {
        // given
        givenFhirVersion(FhirVersionEnum.R4B);
        final IBaseResource resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessageContaining("org.hl7.fhir.r4b.model.ValueSet");
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) fails for a non R5 ValueSet resource")
    void test_provideValueSetAccessorByResource_R5_WrongResourceType() {
        // given
        givenFhirVersion(FhirVersionEnum.R5);
        final IBaseResource resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessageContaining("org.hl7.fhir.r5.model.ValueSet");
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) fails if the FHIR version is unsupported")
    void test_provideValueSetAccessorByResource_UnsupportedFhirVersion() {
        // given
        givenFhirVersion(FhirVersionEnum.DSTU2);
        final IBaseResource resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource));
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) fails if no FHIR version is available")
    void test_provideValueSetAccessorByResource_MissingFhirVersion() {
        // given
        givenMissingFhirVersion();
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when / then: guard clause before the switch
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource));
        // and: the version was requested exactly once and no cache has been created
        verify(this.contextProvider).getFhirVersion();
        assertThat(currentMemoizedCache()).isNull();
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) accepts an otherwise empty (minimal) R4 ValueSet")
    void test_provideValueSetAccessorByResource_R4_MinimalValueSet() {
        // given: a ValueSet without id, url or name - the method performs a pure type check only
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when
        final IValueSetAccessor result = this.accessorProvider.provideValueSetAccessor(resource);
        // then: no content validation takes place
        assertThat(result).isNotNull();
    }

    @ParameterizedTest(name = "[{index}] {0} rejects a resource of type: {2}")
    @MethodSource("wrongResourceTypeScenarios")
    @DisplayName("provideValueSetAccessor(IBaseResource) reports expected and actual type on a type mismatch")
    void test_provideValueSetAccessorByResource_WrongResourceType_Parameterized(final FhirVersionEnum version, final Supplier<IBaseResource> resourceFactory, final String expectedMessage) {
        // given
        givenFhirVersion(version);
        final IBaseResource resource = resourceFactory.get();
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessage(expectedMessage);
        // and: the type gate aborts before the accessor cache is touched
        assertThat(currentMemoizedCache()).isNull();
    }

    @ParameterizedTest(name = "[{index}] null resource under {0}")
    @EnumSource(value = FhirVersionEnum.class, names = { "R4", "R4B", "R5" })
    @DisplayName("provideValueSetAccessor(IBaseResource) documents the NPE defect for a null resource")
    void test_provideValueSetAccessorByResource_NullResource(final FhirVersionEnum version) {
        // given
        givenFhirVersion(version);
        // when / then: 'null instanceof ValueSet' is false, therefore the else branch dereferences
        // the null reference while formatting the error message -> NullPointerException
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor((IBaseResource) null));
        // and: no accessor cache is instantiated
        assertThat(currentMemoizedCache()).isNull();
    }

    @ParameterizedTest(name = "[{index}] unsupported FHIR version {0}")
    @MethodSource("unsupportedFhirVersions")
    @DisplayName("provideValueSetAccessor(IBaseResource) covers the 'default' branch for every unsupported version")
    void test_provideValueSetAccessorByResource_UnsupportedFhirVersion_Parameterized(final FhirVersionEnum version) {
        // given
        givenFhirVersion(version);
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource));
        // and: the cache supplier is never evaluated
        assertThat(currentMemoizedCache()).isNull();
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) fails with NPE if the context provider returns a null Optional")
    void test_provideValueSetAccessorByResource_NullOptionalFromContextProvider() {
        // given: the provider misbehaves by returning a null reference instead of an Optional
        doReturn(null).when(this.contextProvider).getFhirVersion();
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource));
        // and: no accessor is returned and the cache supplier is never evaluated
        assertThat(currentMemoizedCache()).isNull();
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) propagates an IllegalStateException of the context provider verbatim")
    void test_provideValueSetAccessorByResource_ContextProviderThrowsIllegalState() {
        // given
        doThrow(new IllegalStateException("no FHIR context bound")).when(this.contextProvider).getFhirVersion();
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when / then: no wrapping, no conversion
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessage("no FHIR context bound");
        // and: no cache side effects
        assertThat(currentMemoizedCache()).isNull();
    }

    @Test
    @DisplayName("provideValueSetAccessor(IBaseResource) propagates an UnsupportedOperationException of the context provider verbatim")
    void test_provideValueSetAccessorByResource_ContextProviderThrowsUnsupportedOperation() {
        // given
        doThrow(new UnsupportedOperationException("provider not initialized")).when(this.contextProvider).getFhirVersion();
        final IBaseResource resource = new org.hl7.fhir.r4b.model.ValueSet();
        // when / then: neither the R4B type check nor the R4B cache is touched
        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessage("provider not initialized");
        assertThat(currentMemoizedCache()).isNull();
    }

    @Test
    @DisplayName("the unsupported version guard wins over the documented null resource NPE defect")
    void test_provideValueSetAccessorByResource_UnsupportedVersionPrecedesNullResource() {
        // given
        givenFhirVersion(anyUnsupportedFhirVersion());
        // when / then: the default branch aborts before resource.getClass() is dereferenced
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor((IBaseResource) null));
    }

    @Test
    @DisplayName("the unsupported version exception wins over the wrong resource type exception")
    void test_provideValueSetAccessorByResource_UnsupportedVersionPrecedesWrongResourceType() {
        // given
        givenFhirVersion(anyUnsupportedFhirVersion());
        final IBaseResource resource = new org.hl7.fhir.r4.model.CodeSystem();
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource));
    }

    @ParameterizedTest(name = "[{index}] lazy cache selection for {0}")
    @EnumSource(value = FhirVersionEnum.class, names = { "R4", "R4B", "R5" })
    @DisplayName("the memoized cache supplier is evaluated exactly once and selects the version specific cache")
    void test_provideValueSetAccessor_CacheIsCreatedExactlyOnce(final FhirVersionEnum version) {
        // given
        givenFhirVersion(version);
        final IBaseResource resource = valueSetFor(version);
        // sanity check: the supplier has not been evaluated before the first call
        assertThat(currentMemoizedCache()).isNull();
        // when
        final IValueSetAccessor firstResult = this.accessorProvider.provideValueSetAccessor(resource);
        final Object cacheAfterFirstCall = currentMemoizedCache();
        // then: exactly one cache instance exists and it matches the reported FHIR version
        assertThat(firstResult).isNotNull();
        assertThat(cacheAfterFirstCall).isNotNull();
        if (version == FhirVersionEnum.R4) {
            assertThat(cacheAfterFirstCall).isInstanceOf(AccessorCacheR4.class);
        } else if (version == FhirVersionEnum.R4B) {
            assertThat(cacheAfterFirstCall).isInstanceOf(AccessorCacheR4B.class);
        } else {
            assertThat(cacheAfterFirstCall).isInstanceOf(AccessorCacheR5.class);
        }
        // when: a second invocation reuses the already created cache
        this.accessorProvider.provideValueSetAccessor(resource);
        // then
        assertThat(currentMemoizedCache()).isSameAs(cacheAfterFirstCall);
    }

    @Test
    @DisplayName("repeated calls with the same resource return the identical cached accessor")
    void test_provideValueSetAccessor_SameResource_ReturnsIdenticalAccessor() {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = r4ValueSet(VALUE_SET_URL);
        // when
        final IValueSetAccessor first = this.accessorProvider.provideValueSetAccessor(resource);
        final IValueSetAccessor second = this.accessorProvider.provideValueSetAccessor(resource);
        // then
        assertThat(first).isNotNull();
        assertThat(second).isSameAs(first);
    }

    @Test
    @DisplayName("distinct resources yield distinct accessors served by the same shared cache")
    void test_provideValueSetAccessor_DifferentResources_ReturnsDistinctAccessors() {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource firstResource = r4ValueSet("http://foo.bar/ValueSet/one");
        final IBaseResource secondResource = r4ValueSet("http://foo.bar/ValueSet/two");
        // when
        final IValueSetAccessor first = this.accessorProvider.provideValueSetAccessor(firstResource);
        final Object sharedCache = currentMemoizedCache();
        final IValueSetAccessor second = this.accessorProvider.provideValueSetAccessor(secondResource);
        // then
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(second).isNotSameAs(first);
        assertThat(currentMemoizedCache()).isSameAs(sharedCache);
    }

    @Test
    @DisplayName("an exception raised by the accessor cache is propagated unchanged")
    void test_provideValueSetAccessor_CacheFailure_IsPropagated() {
        // given: a cache that always fails
        givenFhirVersion(FhirVersionEnum.R4);
        final IAccessorCache failingCache = mock(IAccessorCache.class, invocation -> {
            throw new IllegalArgumentException("cannot build accessor");
        });
        replaceCacheSupplier(() -> failingCache);
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when / then: no fallback or defensive value is produced
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessage("cannot build accessor");
    }

    @Test
    @DisplayName("a failed supplier evaluation is not memoized - recovery on the next call is possible")
    void test_provideValueSetAccessor_FailedEvaluationIsNotMemoized() {
        // given: a memoizing supplier that fails on its very first evaluation
        givenFhirVersion(FhirVersionEnum.R4);
        final IValueSetAccessor expectedAccessor = mock(IValueSetAccessor.class);
        final IAccessorCache workingCache = mock(IAccessorCache.class, invocation -> expectedAccessor);
        final AtomicInteger evaluations = new AtomicInteger();
        replaceCacheSupplier(Suppliers.memoize(() -> {
            if (evaluations.incrementAndGet() == 1) {
                throw new IllegalStateException("cache creation failed");
            }
            return workingCache;
        }));
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when: the first call fails ...
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessage("cache creation failed");
        // ... and the second call re-evaluates the supplier successfully
        final IValueSetAccessor result = this.accessorProvider.provideValueSetAccessor(resource);
        // then
        assertThat(result).isSameAs(expectedAccessor);
        assertThat(evaluations).hasValue(2);
    }

    @Test
    @DisplayName("a null accessor returned by the cache silently escapes to the caller")
    void test_provideValueSetAccessor_CacheReturnsNull_ForwardedToCaller() {
        // given: a cache that answers with null
        givenFhirVersion(FhirVersionEnum.R4);
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class, invocation -> null);
        replaceCacheSupplier(() -> nullReturningCache);
        final IBaseResource resource = new org.hl7.fhir.r4.model.ValueSet();
        // when
        final IValueSetAccessor result = this.accessorProvider.provideValueSetAccessor(resource);
        // then: no null check and no Optional wrapping is performed
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("the R4 error message renders 'null' for a resource without canonical name")
    void test_provideValueSetAccessorByResource_ResourceWithoutCanonicalName_R4() {
        // given: an anonymous class has no canonical name (JLS 15.3.1)
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = new org.hl7.fhir.r4.model.Bundle() {
        };
        assertThat(resource.getClass().getCanonicalName()).isNull();
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessage("Expected type org.hl7.fhir.r4.model.ValueSet, actual type null");
    }

    @Test
    @DisplayName("the R5 error message renders 'null' for a resource without canonical name")
    void test_provideValueSetAccessorByResource_ResourceWithoutCanonicalName_R5() {
        // given
        givenFhirVersion(FhirVersionEnum.R5);
        final IBaseResource resource = new org.hl7.fhir.r5.model.Bundle() {
        };
        assertThat(resource.getClass().getCanonicalName()).isNull();
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(resource)).withMessage("Expected type org.hl7.fhir.r5.model.ValueSet, actual type null");
        // and: the R5 accessor cache is never instantiated
        assertThat(currentMemoizedCache()).isNull();
    }

    @Test
    @DisplayName("the R4 type gate accepts sub types of org.hl7.fhir.r4.model.ValueSet")
    void test_provideValueSetAccessorByResource_SubTypeOfR4ValueSet_IsAccepted() {
        // given: the gate is based on assignability, not on exact class equality
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource subType = new SpecializedR4ValueSet();
        // when
        final Throwable failure = catchThrowable(() -> this.accessorProvider.provideValueSetAccessor(subType));
        // then: no type mismatch error may be raised for a derived ValueSet type
        assertThat(IllegalArgumentException.class.isInstance(failure)).as("a sub type of org.hl7.fhir.r4.model.ValueSet must pass the R4 instanceof gate").isFalse();
    }

    @Test
    @DisplayName("the R4 branch rejects a sub type of org.hl7.fhir.r5.model.ValueSet")
    void test_provideValueSetAccessorByResource_SubTypeOfR5ValueSet_IsRejected() {
        // given
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource subType = new SpecializedR5ValueSet();
        final String expectedMessage = String.format("Expected type org.hl7.fhir.r4.model.ValueSet, actual type %s", subType.getClass().getCanonicalName());
        // when / then: the concrete sub type name is reported as the actual type
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(subType)).withMessage(expectedMessage);
    }

    @Test
    @DisplayName("concurrent invocations share exactly one memoized accessor cache (R4B)")
    void test_provideValueSetAccessor_ConcurrentInvocations_ShareSingleCache() throws Exception {
        // given
        givenFhirVersion(FhirVersionEnum.R4B);
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Callable<IValueSetAccessor>> tasks = Arrays.asList(() -> {
            startSignal.await();
            return this.accessorProvider.provideValueSetAccessor(r4bValueSet("http://foo.bar/ValueSet/one"));
        }, () -> {
            startSignal.await();
            return this.accessorProvider.provideValueSetAccessor(r4bValueSet("http://foo.bar/ValueSet/two"));
        });
        final ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        try {
            // when both threads race into the lazy cache supplier
            final Future<IValueSetAccessor> first = executor.submit(tasks.get(0));
            final Future<IValueSetAccessor> second = executor.submit(tasks.get(1));
            startSignal.countDown();
            // then both threads receive a non-null accessor and no reentrancy error occurs
            assertThat(first.get(30, TimeUnit.SECONDS)).isNotNull();
            assertThat(second.get(30, TimeUnit.SECONDS)).isNotNull();
            // and exactly one R4B cache instance backs both results
            assertThat(currentMemoizedCache()).isInstanceOf(AccessorCacheR4B.class);
        } finally {
            executor.shutdownNow();
        }
    }
}
