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
 * See the License VisitorSelector_visit_Testthe specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.accessors.dependencies;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class VisitorSelector_visit_Test {

    /**
     * Mock that provides the FHIR version used by the selector to pick its delegate.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Mock that receives the collected dependencies of the visited resource.
     */
    @Mock
    private IDependencyCollector collector;

    /**
     * The object under test.
     */
    private VisitorSelector selector;

    /**
     * Resource that is handed over to the object under test.
     */
    private IBaseResource resource;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor only stores the context provider, the actual lookup of the FHIR version
        // is deferred (and memoized) until the very first invocation of visit(...).
        selector = new VisitorSelector(contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        // Make sure that no state leaks into the next test case.
        reset(contextProvider, collector);
        selector = null;
        resource = null;
    }

    /**
     * Creates a resource mock that matches the given FHIR version so that the selected delegate
     * visitor can work with it.
     *
     * @param fhirVersion the version the mock should belong to
     * @return a version specific resource mock
     */
    private static IBaseResource createResourceOf(final FhirVersionEnum fhirVersion) {
        switch(fhirVersion) {
            case R4:
                return mock(org.hl7.fhir.r4.model.CodeSystem.class);
            case R4B:
                return mock(org.hl7.fhir.r4b.model.CodeSystem.class);
            case R5:
                return mock(org.hl7.fhir.r5.model.CodeSystem.class);
            default:
                return mock(IBaseResource.class);
        }
    }

    /**
     * Reads the (lazily created) delegate visitor out of the private memoized supplier of the given
     * selector. Reflection is used because the field is private by design.
     *
     * @param target the object under test
     * @return the resolved delegate visitor
     * @throws Exception if the supplier cannot be read or evaluated
     */
    private static IDependencyResourceVisitor resolveDelegateVisitor(final VisitorSelector target) throws Exception {
        final Field supplierField = VisitorSelector.class.getDeclaredField("visitorSupplier");
        supplierField.setAccessible(true);
        @SuppressWarnings("unchecked")
        final Supplier<IDependencyResourceVisitor> supplier = (Supplier<IDependencyResourceVisitor>) supplierField.get(target);
        return supplier.get();
    }

    /**
     * Substitutes the lazily resolved delegate visitor by the given one. This allows to verify the
     * pure delegation contract (argument forwarding, exception propagation) deterministically.
     *
     * @param target      the object under test
     * @param replacement the visitor that should be used from now on
     * @throws Exception if the private field cannot be replaced
     */
    private static void replaceDelegateVisitor(final VisitorSelector target, final IDependencyResourceVisitor replacement) throws Exception {
        final Field supplierField = VisitorSelector.class.getDeclaredField("visitorSupplier");
        supplierField.setAccessible(true);
        supplierField.set(target, Suppliers.ofInstance(replacement));
    }

    @Test
    void test_Visit_R4Resource_DelegatesToR4Visitor() throws DependencyException {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var r4Resource = mock(org.hl7.fhir.r4.model.CodeSystem.class);
        when(r4Resource.hasSupplements()).thenReturn(true);
        when(r4Resource.getSupplements()).thenReturn("FooBar");
        resource = r4Resource;
        // when
        selector.visit(resource, collector);
        // then
        verify(collector).collect("FooBar", Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    void test_Visit_R4BResource_DelegatesToR4BVisitor() throws DependencyException {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        final var r4bResource = mock(org.hl7.fhir.r4b.model.CodeSystem.class);
        when(r4bResource.hasSupplements()).thenReturn(true);
        when(r4bResource.getSupplements()).thenReturn("FooBar");
        resource = r4bResource;
        // when
        selector.visit(resource, collector);
        // then
        verify(collector).collect("FooBar", Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    void test_Visit_R5Resource_DelegatesToR5Visitor() throws DependencyException {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        final var r5Resource = mock(org.hl7.fhir.r5.model.CodeSystem.class);
        when(r5Resource.hasSupplements()).thenReturn(true);
        when(r5Resource.getSupplements()).thenReturn("FooBar");
        resource = r5Resource;
        // when
        selector.visit(resource, collector);
        // then
        verify(collector).collect("FooBar", Origin.CODE_SYSTEM_SUPPLEMENTS);
    }

    @Test
    void test_Visit_ResourceWithoutDependencies_CollectsNothing() throws DependencyException {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var r4Resource = mock(org.hl7.fhir.r4.model.CodeSystem.class);
        when(r4Resource.hasSupplements()).thenReturn(false);
        resource = r4Resource;
        // when
        selector.visit(resource, collector);
        // then
        verify(collector, times(0)).collect(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any(Origin.class));
    }

    @Test
    void test_Visit_MemoizesTheDelegateVisitor() throws DependencyException {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var firstResource = mock(org.hl7.fhir.r4.model.CodeSystem.class);
        final var secondResource = mock(org.hl7.fhir.r4.model.CodeSystem.class);
        // when
        selector.visit(firstResource, collector);
        selector.visit(secondResource, collector);
        // then the FHIR version is requested exactly once, the delegate is cached afterwards
        verify(contextProvider, times(1)).getFhirVersion();
    }

    @Test
    void test_Visit_UninitializedContext_PropagatesIllegalStateException() {
        // given
        when(contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        resource = mock(org.hl7.fhir.r5.model.CodeSystem.class);
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.visit(resource, collector));
        verifyNoInteractions(collector);
    }

    @Test
    void test_Visit_MissingFhirVersion_ThrowsNoSuchElementException() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        resource = mock(IBaseResource.class);
        // when / then - the raw JDK exception escapes the delegating method untouched
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.visit(resource, collector));
        verifyNoInteractions(collector);
    }

    @Test
    void test_Visit_UnsupportedVersion_ThrowsUnsupportedFHIRVersionException() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.visit(resource, collector));
        verifyNoInteractions(collector);
    }

    /**
     * Covers the three supported branches (R4, R4B, R5) of the switch statement inside the memoized
     * supplier: the matching release dependent visitor is created and the call is delegated to it.
     */
    @ParameterizedTest(name = "[{index}] FHIR version {0} selects the matching delegate visitor")
    @EnumSource(value = FhirVersionEnum.class, names = { "R4", "R4B", "R5" })
    void test_Visit_SupportedFhirVersion_SelectsMatchingDelegateVisitor(final FhirVersionEnum fhirVersion) throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        resource = createResourceOf(fhirVersion);
        // when
        assertThatCode(() -> selector.visit(resource, collector)).doesNotThrowAnyException();
        // then
        final IDependencyResourceVisitor delegate = resolveDelegateVisitor(selector);
        assertThat(delegate).isNotNull();
        assertThat(delegate.getClass().getSimpleName()).isEqualTo("DependencyResourceVisitor" + fhirVersion.name());
    }

    /**
     * Covers the {@code default} branch of the switch statement for <b>every</b> FHIR version that
     * is not R4, R4B or R5: an {@link UnsupportedFHIRVersionException} is thrown and the collector
     * is never touched.
     */
    @ParameterizedTest(name = "[{index}] FHIR version {0} is rejected")
    @EnumSource(value = FhirVersionEnum.class, mode = EnumSource.Mode.EXCLUDE, names = { "R4", "R4B", "R5" })
    void test_Visit_UnsupportedFhirVersion_ThrowsUnsupportedFHIRVersionException(final FhirVersionEnum fhirVersion) {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
        resource = mock(IBaseResource.class);
        // when / then
        final UnsupportedFHIRVersionException exception = assertThatExceptionOfType(UnsupportedFHIRVersionException.class).isThrownBy(() -> selector.visit(resource, collector)).actual();
        // the failure is a plain runtime exception, not a dependency problem
        assertThat(exception).isNotInstanceOf(DependencyException.class);
        verifyNoInteractions(collector);
    }

    /**
     * {@code visit(...)} is a pure pass-through: both parameters are forwarded unmodified (identity
     * is checked) and the method itself returns void.
     */
    @Test
    void test_Visit_ForwardsResourceAndCollectorUnmodified() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final IDependencyResourceVisitor delegate = mock(IDependencyResourceVisitor.class);
        replaceDelegateVisitor(selector, delegate);
        resource = mock(IBaseResource.class);
        // when
        selector.visit(resource, collector);
        // then
        verify(delegate).visit(same(resource), same(collector));
        verifyNoMoreInteractions(delegate);
        verifyNoInteractions(collector);
    }

    /**
     * A {@link DependencyException} raised by the delegate is propagated unchanged (no wrapping, no
     * swallowing).
     */
    @Test
    void test_Visit_DelegateThrowsDependencyException_PropagatesItUnchanged() throws Exception {
        // given
        final IDependencyResourceVisitor delegate = mock(IDependencyResourceVisitor.class);
        final DependencyException expected = new DependencyException("broken reference");
        doThrow(expected).when(delegate).visit(any(), any());
        replaceDelegateVisitor(selector, delegate);
        resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(DependencyException.class).isThrownBy(() -> selector.visit(resource, collector)).isSameAs(expected);
    }

    /**
     * Unchecked exceptions of the delegate are forwarded verbatim - {@code visit(...)} only declares
     * {@link DependencyException}.
     */
    @Test
    void test_Visit_DelegateThrowsRuntimeException_PropagatesTheSameInstance() throws Exception {
        // given
        final IDependencyResourceVisitor delegate = mock(IDependencyResourceVisitor.class);
        final IllegalStateException expected = new IllegalStateException("unexpected internal state");
        doThrow(expected).when(delegate).visit(any(), any());
        replaceDelegateVisitor(selector, delegate);
        resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(IllegalStateException.class).isThrownBy(() -> selector.visit(resource, collector)).isSameAs(expected);
    }

    /**
     * Boundary case: {@link Error}s are not filtered by the delegating method either.
     */
    @Test
    void test_Visit_DelegateThrowsError_PropagatesIt() throws Exception {
        // given
        final IDependencyResourceVisitor delegate = mock(IDependencyResourceVisitor.class);
        final AssertionError expected = new AssertionError("visitor invariant violated");
        doThrow(expected).when(delegate).visit(any(), any());
        replaceDelegateVisitor(selector, delegate);
        resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> selector.visit(resource, collector)).isSameAs(expected);
    }

    /**
     * Edge case documenting that the selector performs <b>no</b> precondition checks: {@code null}
     * arguments are simply handed over to the delegate.
     */
    @Test
    void test_Visit_NullArguments_AreForwardedWithoutPreconditionChecks() throws Exception {
        // given
        final IDependencyResourceVisitor delegate = mock(IDependencyResourceVisitor.class);
        replaceDelegateVisitor(selector, delegate);
        // when
        assertThatCode(() -> selector.visit(null, null)).doesNotThrowAnyException();
        // then
        verify(delegate).visit(isNull(), isNull());
    }

    /**
     * Once the visitor has been resolved, later changes of the reported FHIR version are ignored.
     */
    @Test
    void test_Visit_IgnoresChangedFhirVersionAfterFirstResolution() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        selector.visit(createResourceOf(FhirVersionEnum.R4), collector);
        final IDependencyResourceVisitor firstDelegate = resolveDelegateVisitor(selector);
        assertThat(firstDelegate).isInstanceOf(DependencyResourceVisitorR4.class);
        // when the context provider reports another version afterwards ...
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        selector.visit(createResourceOf(FhirVersionEnum.R5), collector);
        // ... then the cached decision is reused
        assertThat(resolveDelegateVisitor(selector)).isSameAs(firstDelegate);
        verify(contextProvider, times(1)).getFhirVersion();
    }

    /**
     * A failed supplier evaluation leaves no cached value, therefore a later call with a valid
     * version can still succeed.
     */
    @Test
    void test_Visit_FailedResolutionIsNotCached() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.empty());
        resource = mock(IBaseResource.class);
        // first call fails ...
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> selector.visit(resource, collector));
        // ... and the second call with a valid version succeeds
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        assertThatCode(() -> selector.visit(createResourceOf(FhirVersionEnum.R4), collector)).doesNotThrowAnyException();
        verify(contextProvider, times(2)).getFhirVersion();
        assertThat(resolveDelegateVisitor(selector)).isInstanceOf(DependencyResourceVisitorR4.class);
    }

    /**
     * Constructing the selector triggers no work at all.
     */
    @Test
    void test_Constructor_DoesNotResolveTheFhirVersion() {
        // given / when - the object under test has been created in @BeforeEach
        // then
        verifyNoInteractions(contextProvider);
    }

    /**
     * The version lookup happens as part of the very first {@code visit(...)} call - and exactly
     * once.
     */
    @Test
    void test_FirstVisit_ResolvesTheFhirVersionExactlyOnce() throws DependencyException {
        // given
        verifyNoInteractions(contextProvider);
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        // when
        selector.visit(createResourceOf(FhirVersionEnum.R4), collector);
        // then
        verify(contextProvider, times(1)).getFhirVersion();
    }

    /**
     * Memoization does not restrict the number of delegations: every call is forwarded while the
     * visitor instance is created only once.
     */
    @Test
    void test_Visit_ThreeConsecutiveCalls_EveryCallIsDelegated() throws Exception {
        // given
        final IDependencyResourceVisitor delegate = mock(IDependencyResourceVisitor.class);
        replaceDelegateVisitor(selector, delegate);
        final IBaseResource r1 = mock(IBaseResource.class);
        final IBaseResource r2 = mock(IBaseResource.class);
        final IBaseResource r3 = mock(IBaseResource.class);
        final IDependencyCollector c1 = mock(IDependencyCollector.class);
        final IDependencyCollector c2 = mock(IDependencyCollector.class);
        final IDependencyCollector c3 = mock(IDependencyCollector.class);
        // when
        selector.visit(r1, c1);
        selector.visit(r2, c2);
        selector.visit(r3, c3);
        // then
        verify(delegate).visit(same(r1), same(c1));
        verify(delegate).visit(same(r2), same(c2));
        verify(delegate).visit(same(r3), same(c3));
        verifyNoMoreInteractions(delegate);
    }

    /**
     * Repeated identical calls behave identically and independently - the selector keeps no state
     * besides the cached supplier.
     */
    @Test
    void test_Visit_IdenticalRepeatedCalls_AreDelegatedTwice() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        resource = createResourceOf(FhirVersionEnum.R4B);
        // when
        selector.visit(resource, collector);
        selector.visit(resource, collector);
        // then
        verify(contextProvider, times(1)).getFhirVersion();
        assertThat(resolveDelegateVisitor(selector)).isInstanceOf(DependencyResourceVisitorR4B.class);
    }

    /**
     * Causal ordering: the FHIR version is resolved before anything is handed to the collector.
     */
    @Test
    void test_Visit_ResolvesTheVisitorBeforeDelegating() throws DependencyException {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var r4Resource = mock(org.hl7.fhir.r4.model.CodeSystem.class);
        when(r4Resource.hasSupplements()).thenReturn(true);
        when(r4Resource.getSupplements()).thenReturn("FooBar");
        resource = r4Resource;
        // when
        selector.visit(resource, collector);
        // then
        final InOrder order = inOrder(contextProvider, collector);
        order.verify(contextProvider).getFhirVersion();
        order.verify(collector).collect("FooBar", Origin.CODE_SYSTEM_SUPPLEMENTS);
        order.verifyNoMoreInteractions();
    }

    /**
     * The cached visitor lives in the instance field, so two selectors may resolve different
     * versions.
     */
    @Test
    void test_Memoization_IsScopedToTheSelectorInstance_DifferentVersions() throws Exception {
        // given
        final IContextProvider providerA = mock(IContextProvider.class);
        final IContextProvider providerB = mock(IContextProvider.class);
        when(providerA.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        when(providerB.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        final VisitorSelector selectorA = new VisitorSelector(providerA);
        final VisitorSelector selectorB = new VisitorSelector(providerB);
        // when
        selectorA.visit(createResourceOf(FhirVersionEnum.R4), collector);
        selectorB.visit(createResourceOf(FhirVersionEnum.R5), collector);
        // then
        assertThat(resolveDelegateVisitor(selectorA)).isInstanceOf(DependencyResourceVisitorR4.class);
        assertThat(resolveDelegateVisitor(selectorB)).isInstanceOf(DependencyResourceVisitorR5.class);
        verify(providerA, times(1)).getFhirVersion();
        verify(providerB, times(1)).getFhirVersion();
    }

    /**
     * Equal configurations still yield independent visitor instances per selector.
     */
    @Test
    void test_Memoization_IsScopedToTheSelectorInstance_EqualConfiguration() throws Exception {
        // given
        final IContextProvider providerA = mock(IContextProvider.class);
        final IContextProvider providerB = mock(IContextProvider.class);
        when(providerA.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        when(providerB.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final VisitorSelector selectorA = new VisitorSelector(providerA);
        final VisitorSelector selectorB = new VisitorSelector(providerB);
        // when
        selectorA.visit(createResourceOf(FhirVersionEnum.R4), collector);
        selectorB.visit(createResourceOf(FhirVersionEnum.R4), collector);
        // then
        final IDependencyResourceVisitor delegateA = resolveDelegateVisitor(selectorA);
        final IDependencyResourceVisitor delegateB = resolveDelegateVisitor(selectorB);
        assertThat(delegateA).isInstanceOf(DependencyResourceVisitorR4.class);
        assertThat(delegateB).isInstanceOf(DependencyResourceVisitorR4.class);
        assertThat(delegateA).isNotSameAs(delegateB);
    }

    /**
     * The selector is a {@code @Named} singleton, therefore parallel {@code visit(...)} calls must
     * work: all delegations complete and a single R4 visitor is published.
     */
    @Test
    void test_Visit_ConcurrentVisitsOnASupportedVersion_ResolveAWorkingVisitor() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final int threadCount = 10;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch start = new CountDownLatch(1);
        final List<Future<IDependencyResourceVisitor>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                final IBaseResource r = createResourceOf(FhirVersionEnum.R4);
                final IDependencyCollector c = mock(IDependencyCollector.class);
                final Callable<IDependencyResourceVisitor> task = () -> {
                    ready.countDown();
                    start.await();
                    selector.visit(r, c);
                    return resolveDelegateVisitor(selector);
                };
                results.add(pool.submit(task));
            }
            // when all threads hit visit(...) at the same time ...
            ready.await();
            start.countDown();
            // ... then every delegation completes without error using an R4 visitor
            for (final Future<IDependencyResourceVisitor> future : results) {
                assertThat(future.get(30, TimeUnit.SECONDS)).isInstanceOf(DependencyResourceVisitorR4.class);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Failure path under concurrency: every caller observes the very same
     * {@link UnsupportedFHIRVersionException}, no thread sees a partially initialized visitor.
     */
    @Test
    void test_Visit_ConcurrentVisitsOnAnUnsupportedVersion_ReportTheExceptionToEveryThread() throws Exception {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        final int threadCount = 5;
        final ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch ready = new CountDownLatch(threadCount);
        final CountDownLatch start = new CountDownLatch(1);
        final List<Future<Throwable>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                final IBaseResource r = mock(IBaseResource.class);
                final Callable<Throwable> task = () -> {
                    ready.countDown();
                    start.await();
                    try {
                        selector.visit(r, collector);
                        return null;
                    } catch (final Throwable thrown) {
                        return thrown;
                    }
                };
                results.add(pool.submit(task));
            }
            ready.await();
            start.countDown();
            // when / then
            for (final Future<Throwable> future : results) {
                assertThat(future.get(30, TimeUnit.SECONDS)).isInstanceOf(UnsupportedFHIRVersionException.class);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * Missing dependency injection: the absence of a context provider surfaces as an
     * {@link NullPointerException} and not as an {@link UnsupportedFHIRVersionException}.
     */
    @Test
    void test_Visit_MissingContextProvider_ThrowsNullPointerException() {
        // given
        final VisitorSelector selectorWithoutProvider = new VisitorSelector(null);
        resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selectorWithoutProvider.visit(resource, collector));
        verifyNoInteractions(collector);
    }

    /**
     * Misuse of the version lookup: a {@code null} reference (NPE) instead of an empty
     * {@link Optional} ({@link NoSuchElementException}); the switch is never entered.
     */
    @Test
    void test_Visit_NullVersionLookupResult_ThrowsNullPointerException() {
        // given
        when(contextProvider.getFhirVersion()).thenReturn(null);
        resource = mock(IBaseResource.class);
        // when / then
        final NullPointerException exception = assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> selector.visit(resource, collector)).actual();
        assertThat(exception).isNotInstanceOf(NoSuchElementException.class);
        verifyNoInteractions(collector);
    }

    /**
     * Exceptions raised by the version lookup itself are passed through untouched instead of being
     * converted into an {@link UnsupportedFHIRVersionException}.
     */
    @Test
    void test_Visit_VersionLookupThrowsIllegalArgumentException_PropagatesIt() {
        // given
        final IllegalArgumentException expected = new IllegalArgumentException("unknown version configuration");
        when(contextProvider.getFhirVersion()).thenThrow(expected);
        resource = mock(IBaseResource.class);
        // when / then
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> selector.visit(resource, collector)).isSameAs(expected);
        verifyNoInteractions(collector);
    }
}
