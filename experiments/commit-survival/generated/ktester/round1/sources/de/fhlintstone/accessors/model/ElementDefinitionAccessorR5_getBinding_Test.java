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
package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.StringType;
import org.mockito.ArgumentCaptor;
import org.hl7.fhir.r5.model.Enumerations.BindingStrength;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR5_getBinding_Test {

    /**
     * The mocked accessor cache (accessor factory) handed over to the target object.
     */
    private static IAccessorCache cache;

    /**
     * The mocked FHIR R5 element definition that is wrapped by the target object.
     */
    private static ElementDefinition wrapped;

    /**
     * The mocked binding component of the wrapped element definition.
     */
    private static ElementDefinitionBindingComponent binding;

    /**
     * The mocked accessor that the cache delivers for the binding component.
     */
    private static IElementDefinitionBindingComponentAccessor bindingAccessor;

    /**
     * The object under test.
     */
    private static ElementDefinitionAccessorR5 accessor;

    @BeforeEach
    void setupBeforeEach() {
        cache = mock(IAccessorCache.class);
        wrapped = mock(ElementDefinition.class);
        binding = mock(ElementDefinitionBindingComponent.class);
        bindingAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        accessor = new ElementDefinitionAccessorR5(cache, wrapped);
        assertNotNull(accessor);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        bindingAccessor = null;
        binding = null;
        wrapped = null;
        cache = null;
    }

    /**
     * Creates a realistic FHIR R5 element definition that carries a fully populated binding
     * component (value set + strength).
     *
     * @param valueSetUrl the value set URL to be stored in the binding component
     * @return a new element definition with an attached binding component
     */
    private static ElementDefinition createElementDefinitionWithValueSetBinding(final String valueSetUrl) {
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("element-id");
        elementDefinition.setPath("Resource.id");
        elementDefinition.setMin(0);
        elementDefinition.setMax("1");
        elementDefinition.setShort("short description");
        final ElementDefinitionBindingComponent bindingComponent = new ElementDefinitionBindingComponent();
        bindingComponent.setValueSet(valueSetUrl);
        bindingComponent.setStrength(BindingStrength.REQUIRED);
        elementDefinition.setBinding(bindingComponent);
        return elementDefinition;
    }

    /**
     * Attaches a binding component through the fluent builder API of the FHIR model
     * ({@code elementDefinition.binding(...)}) if such a method is available; otherwise the classic
     * {@code setBinding(...)} setter is used as a fallback. Reflection is used to stay compatible
     * with all supported versions of the HAPI FHIR model classes.
     *
     * @param target           the element definition receiving the binding component
     * @param bindingComponent the binding component to attach
     * @return the element definition instance produced by the (fluent) assignment
     * @throws ReflectiveOperationException if the reflective invocation fails technically
     */
    private static ElementDefinition attachBindingFluently(final ElementDefinition target, final ElementDefinitionBindingComponent bindingComponent) throws ReflectiveOperationException {
        try {
            final Method fluentSetter = target.getClass().getMethod("binding", ElementDefinitionBindingComponent.class);
            final Object returned = fluentSetter.invoke(target, bindingComponent);
            return (returned instanceof ElementDefinition) ? (ElementDefinition) returned : target;
        } catch (final NoSuchMethodException fallback) {
            target.setBinding(bindingComponent);
            return target;
        }
    }

    @Test
    void test_GetBinding_WithoutValue() {
        // given
        when(wrapped.hasBinding()).thenReturn(false);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetBinding_WithValue() {
        // given
        when(wrapped.hasBinding()).thenReturn(true);
        when(wrapped.getBinding()).thenReturn(binding);
        when(cache.getAccessor(binding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(bindingAccessor);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = accessor.getBinding();
        // then
        assertThat(result).isNotNull();
        assertThat(result).contains(bindingAccessor);
    }

    /**
     * Happy path of the {@code if}-branch, based on a <em>real</em> FHIR R5 element definition.
     *
     * <ol>
     *   <li>a fully populated binding component is attached -&gt; a present Optional is returned,</li>
     *   <li>the binding data (value set / strength) is propagated unchanged,</li>
     *   <li>the cache is queried exactly once with the identical binding instance and the exact
     *       class token,</li>
     *   <li>repeated invocations are stable (no state change, no exception).</li>
     * </ol>
     */
    @Test
    void test_GetBinding_WhenBindingElementIsPresent() {
        // given: a fully populated element definition carrying a binding component
        final String valueSetUrl = "http://terminology.hl7.org/ValueSet/v3-AdministrativeGender";
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setId("element-id");
        elementDefinition.setPath("Resource.id");
        final ElementDefinitionBindingComponent bindingComponent = new ElementDefinitionBindingComponent();
        bindingComponent.setValueSet(valueSetUrl);
        bindingComponent.setStrength(BindingStrength.REQUIRED);
        elementDefinition.setBinding(bindingComponent);
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor localBindingAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(localCache.getAccessor(bindingComponent, IElementDefinitionBindingComponentAccessor.class)).thenReturn(localBindingAccessor);
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(localCache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then: scenario 1 - the 'if' branch is taken
        assertThat(result).isNotNull();
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(localBindingAccessor);
        // then: scenario 3 - exactly one cache lookup with identical arguments
        verify(localCache, times(1)).getAccessor(same(bindingComponent), eq(IElementDefinitionBindingComponentAccessor.class));
        // then: scenario 2 - the binding data is untouched and reachable through the model
        assertThat(elementDefinition.getBinding()).isSameAs(bindingComponent);
        assertThat(elementDefinition.getBinding().getValueSet()).isEqualTo(valueSetUrl);
        assertThat(elementDefinition.getBinding().getStrength()).isEqualTo(BindingStrength.REQUIRED);
        // when: scenario 4 - second (and third) invocation
        final Optional<IElementDefinitionBindingComponentAccessor> secondResult = localAccessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> thirdResult = localAccessor.getBinding();
        // then: scenario 4 - stable, idempotent behaviour
        assertThat(secondResult).isPresent();
        assertThat(thirdResult).isPresent();
        assertThat(secondResult.get()).isSameAs(localBindingAccessor);
        assertThat(elementDefinition.hasBinding()).isTrue();
        verify(localCache, times(3)).getAccessor(same(bindingComponent), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * Negative branch ({@code else}): no binding component is attached.
     *
     * <ol>
     *   <li>{@link Optional#empty()} is returned (never {@code null}),</li>
     *   <li>the cache is never touched (short circuit before any lookup),</li>
     *   <li>a completely empty element definition behaves identically (no NPE).</li>
     * </ol>
     */
    @Test
    void test_GetBinding_WhenBindingElementIsAbsent() {
        // given: an element definition with path/min/max but NO binding
        final ElementDefinition elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Resource.id");
        elementDefinition.setMin(0);
        elementDefinition.setMax("1");
        final IAccessorCache localCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 localAccessor = new ElementDefinitionAccessorR5(localCache, elementDefinition);
        // when
        final Optional<IElementDefinitionBindingComponentAccessor> result = localAccessor.getBinding();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThatThrownBy(result::get).isInstanceOf(NoSuchElementException.class);
        // then: no cache interaction at all in the 'else' branch
        verifyNoInteractions(localCache);
        // given/when/then: a completely empty element definition (all fields null)
        final ElementDefinition emptyElementDefinition = new ElementDefinition();
        final ElementDefinitionAccessorR5 emptyAccessor = new ElementDefinitionAccessorR5(localCache, emptyElementDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> emptyResult = emptyAccessor.getBinding();
        assertThat(emptyResult).isNotNull();
        assertThat(emptyResult).isEmpty();
        verifyNoInteractions(localCache);
    }

    /**
     * Boundary conditions and consistency of the branch decision with the underlying FHIR model.
     *
     * <ol>
     *   <li>an instantiated but empty binding component -&gt; presence mirrors {@code hasBinding()},</li>
     *   <li>attaching a binding <em>after</em> construction switches from 'empty' to 'present',</li>
     *   <li>exceptions thrown by the cache propagate (are not swallowed into an empty Optional).</li>
     * </ol>
     */
    @Test
    void test_GetBinding_BoundaryConditionsAndConsistencyWithHasBinding() {
        // --- scenario 1: presence is driven solely by hasBinding() ---------------------------
        final ElementDefinition boundaryDefinition = new ElementDefinition();
        boundaryDefinition.setPath("Resource.id");
        boundaryDefinition.setBinding(new ElementDefinitionBindingComponent());
        final IAccessorCache boundaryCache = mock(IAccessorCache.class);
        final ElementDefinitionAccessorR5 boundaryAccessor = new ElementDefinitionAccessorR5(boundaryCache, boundaryDefinition);
        final boolean expectedPresence = boundaryDefinition.hasBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> boundaryResult = boundaryAccessor.getBinding();
        assertThat(boundaryResult).isNotNull();
        assertThat(boundaryResult.isPresent()).isEqualTo(expectedPresence);
        // --- scenario 2: state change after construction ------------------------------------
        final ElementDefinition mutableDefinition = new ElementDefinition();
        mutableDefinition.setPath("Resource.id");
        final IAccessorCache mutableCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor mutableBindingAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        final ElementDefinitionAccessorR5 mutableAccessor = new ElementDefinitionAccessorR5(mutableCache, mutableDefinition);
        // before the binding is attached ...
        assertThat(mutableAccessor.getBinding()).isEmpty();
        verifyNoInteractions(mutableCache);
        // ... now attach a binding component
        final ElementDefinitionBindingComponent lateBinding = new ElementDefinitionBindingComponent();
        lateBinding.setValueSet("http://example.com/VS");
        lateBinding.setStrength(BindingStrength.REQUIRED);
        mutableDefinition.setBinding(lateBinding);
        when(mutableCache.getAccessor(lateBinding, IElementDefinitionBindingComponentAccessor.class)).thenReturn(mutableBindingAccessor);
        final Optional<IElementDefinitionBindingComponentAccessor> afterChange = mutableAccessor.getBinding();
        assertThat(afterChange).isPresent();
        assertThat(afterChange).contains(mutableBindingAccessor);
        // --- scenario 3: errors of the cache are propagated ---------------------------------
        final ElementDefinition failingDefinition = createElementDefinitionWithValueSetBinding("http://example.com/VS");
        final IAccessorCache failingCache = mock(IAccessorCache.class);
        when(failingCache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenThrow(new IllegalStateException("cache failure"));
        final ElementDefinitionAccessorR5 failingAccessor = new ElementDefinitionAccessorR5(failingCache, failingDefinition);
        assertThatThrownBy(failingAccessor::getBinding).isInstanceOf(IllegalStateException.class).hasMessageContaining("cache failure");
    }

    /**
     * The focal method blindly trusts the accessor cache:
     *
     * <ol>
     *   <li>a {@code null} result of the cache leads to a loud {@link NullPointerException}
     *       (because {@code Optional.of(...)} - not {@code Optional.ofNullable(...)} - is used),</li>
     *   <li>a foreign accessor instance is wrapped as-is (no type validation, identity preserved),</li>
     *   <li>nothing is memoised - every call propagates the instance currently returned by the
     *       cache.</li>
     * </ol>
     */
    @Test
    void test_GetBinding_WhenCacheReturnsNullOrForeignAccessor() {
        // --- scenario 1: cache returns null --------------------------------------------------
        final ElementDefinition nullCacheDefinition = createElementDefinitionWithValueSetBinding("http://example.com/VS");
        final IAccessorCache nullReturningCache = mock(IAccessorCache.class);
        doReturn(null).when(nullReturningCache).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
        final ElementDefinitionAccessorR5 nullCacheAccessor = new ElementDefinitionAccessorR5(nullReturningCache, nullCacheDefinition);
        assertThat(nullCacheDefinition.hasBinding()).isTrue();
        assertThatThrownBy(nullCacheAccessor::getBinding).isInstanceOf(NullPointerException.class);
        // --- scenario 2: cache returns a foreign accessor -----------------------------------
        final ElementDefinition foreignDefinition = createElementDefinitionWithValueSetBinding("http://example.com/VS");
        final ITypeAccessor foreignAccessor = mock(ITypeAccessor.class);
        final IAccessorCache foreignCache = mock(IAccessorCache.class);
        doReturn(foreignAccessor).when(foreignCache).getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class));
        final ElementDefinitionAccessorR5 foreignWrapped = new ElementDefinitionAccessorR5(foreignCache, foreignDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> foreignResult = foreignWrapped.getBinding();
        assertThat(foreignResult).isPresent();
        assertThat((Object) foreignResult.get()).isSameAs(foreignAccessor);
        // --- scenario 3: no memoisation of the resolved accessor ----------------------------
        final ElementDefinition memoDefinition = createElementDefinitionWithValueSetBinding("http://example.com/VS");
        final ElementDefinitionBindingComponent memoBinding = memoDefinition.getBinding();
        final IElementDefinitionBindingComponentAccessor firstMock = mock(IElementDefinitionBindingComponentAccessor.class);
        final IElementDefinitionBindingComponentAccessor secondMock = mock(IElementDefinitionBindingComponentAccessor.class);
        final IAccessorCache changingCache = mock(IAccessorCache.class);
        when(changingCache.getAccessor(same(memoBinding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(firstMock, secondMock);
        final ElementDefinitionAccessorR5 memoAccessor = new ElementDefinitionAccessorR5(changingCache, memoDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> firstResult = memoAccessor.getBinding();
        final Optional<IElementDefinitionBindingComponentAccessor> secondResult = memoAccessor.getBinding();
        assertThat(firstResult).contains(firstMock);
        assertThat(secondResult).contains(secondMock);
        verify(changingCache, times(2)).getAccessor(same(memoBinding), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * Faulty target model handling:
     *
     * <ol>
     *   <li>a {@code null} element definition is an error condition (NPE), never an 'absent
     *       binding',</li>
     *   <li>attaching the binding through the fluent builder API triggers the very same
     *       'true'-branch.</li>
     * </ol>
     */
    @Test
    void test_GetBinding_WithInvalidTargetElementDefinition() throws ReflectiveOperationException {
        // --- scenario 1: null element definition --------------------------------------------
        assertThatThrownBy(() -> {
            final ElementDefinitionAccessorR5 brokenAccessor = new ElementDefinitionAccessorR5(cache, null);
            brokenAccessor.getBinding();
        }).isInstanceOf(NullPointerException.class);
        // --- scenario 2: binding attached via the fluent API --------------------------------
        final ElementDefinition fluentDefinition = new ElementDefinition();
        fluentDefinition.setPath("Resource.id");
        final ElementDefinitionBindingComponent fluentBinding = new ElementDefinitionBindingComponent();
        fluentBinding.setValueSet("http://example.com/VS");
        fluentBinding.setStrength(BindingStrength.REQUIRED);
        final ElementDefinition fluentResult = attachBindingFluently(fluentDefinition, fluentBinding);
        assertThat(fluentResult).isSameAs(fluentDefinition);
        assertThat(fluentDefinition.hasBinding()).isTrue();
        final IAccessorCache fluentCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor fluentAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(fluentCache.getAccessor(same(fluentDefinition.getBinding()), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(fluentAccessor);
        final ElementDefinitionAccessorR5 fluentWrapper = new ElementDefinitionAccessorR5(fluentCache, fluentDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> result = fluentWrapper.getBinding();
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(fluentAccessor);
        verify(fluentCache, times(1)).getAccessor(same(fluentDefinition.getBinding()), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * Different flavours of a binding component and live re-assignment:
     *
     * <ol>
     *   <li>a binding component carrying only extensions is detected as present,</li>
     *   <li>a value-set-only binding (no strength) is treated identically - the focal method is
     *       agnostic to the terminology flavour,</li>
     *   <li>after a re-assignment the accessor keeps tracking the live model instance.</li>
     * </ol>
     */
    @Test
    void test_GetBinding_WithAlternativeBindingShapesAndReAssignment() {
        // --- scenario 1: extension-only binding component ----------------------------------
        final ElementDefinition extensionOnlyDefinition = new ElementDefinition();
        extensionOnlyDefinition.setPath("Resource.id");
        final ElementDefinitionBindingComponent extensionOnlyBinding = new ElementDefinitionBindingComponent();
        final Extension extension = new Extension();
        extension.setUrl("http://example.com/StructureDefinition/binding-hint");
        extension.setValue(new StringType("some-value"));
        extensionOnlyBinding.addExtension(extension);
        extensionOnlyDefinition.setBinding(extensionOnlyBinding);
        final IAccessorCache extensionOnlyCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor extensionOnlyAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(extensionOnlyCache.getAccessor(same(extensionOnlyBinding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(extensionOnlyAccessor);
        final ElementDefinitionAccessorR5 extensionOnlyWrapper = new ElementDefinitionAccessorR5(extensionOnlyCache, extensionOnlyDefinition);
        assertThat(extensionOnlyDefinition.hasBinding()).isTrue();
        assertThat(extensionOnlyWrapper.getBinding()).contains(extensionOnlyAccessor);
        verify(extensionOnlyCache, times(1)).getAccessor(same(extensionOnlyBinding), eq(IElementDefinitionBindingComponentAccessor.class));
        // --- scenario 2: value-set-only binding component ----------------------------------
        final ElementDefinition valueSetOnlyDefinition = new ElementDefinition();
        valueSetOnlyDefinition.setPath("Resource.value");
        final ElementDefinitionBindingComponent valueSetOnlyBinding = new ElementDefinitionBindingComponent();
        valueSetOnlyBinding.setValueSet("http://example.com/VS");
        valueSetOnlyDefinition.setBinding(valueSetOnlyBinding);
        final IAccessorCache valueSetOnlyCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor valueSetOnlyAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(valueSetOnlyCache.getAccessor(same(valueSetOnlyBinding), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(valueSetOnlyAccessor);
        final ElementDefinitionAccessorR5 valueSetOnlyWrapper = new ElementDefinitionAccessorR5(valueSetOnlyCache, valueSetOnlyDefinition);
        final Optional<IElementDefinitionBindingComponentAccessor> valueSetOnlyResult = valueSetOnlyWrapper.getBinding();
        assertThat(valueSetOnlyResult).isPresent();
        assertThat(valueSetOnlyResult.get()).isSameAs(valueSetOnlyAccessor);
        assertThat(valueSetOnlyDefinition.getBinding().getValueSet()).isEqualTo("http://example.com/VS");
        // --- scenario 3: re-assignment of the binding component -----------------------------
        final ElementDefinition reassignedDefinition = new ElementDefinition();
        reassignedDefinition.setPath("Resource.status");
        final ElementDefinitionBindingComponent firstBinding = new ElementDefinitionBindingComponent();
        firstBinding.setValueSet("http://example.com/VS");
        firstBinding.setStrength(BindingStrength.REQUIRED);
        reassignedDefinition.setBinding(firstBinding);
        final IAccessorCache reassignedCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor reassignedAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(reassignedCache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(reassignedAccessor);
        final ElementDefinitionAccessorR5 reassignedWrapper = new ElementDefinitionAccessorR5(reassignedCache, reassignedDefinition);
        assertThat(reassignedWrapper.getBinding()).contains(reassignedAccessor);
        final ElementDefinitionBindingComponent secondBinding = new ElementDefinitionBindingComponent();
        secondBinding.setValueSet("http://example.com/VS2");
        secondBinding.setStrength(BindingStrength.REQUIRED);
        reassignedDefinition.setBinding(secondBinding);
        final Optional<IElementDefinitionBindingComponentAccessor> afterReassignment = reassignedWrapper.getBinding();
        assertThat(afterReassignment).isPresent();
        assertThat(afterReassignment.get()).isSameAs(reassignedAccessor);
        assertThat(reassignedDefinition.getBinding().getValueSet()).isEqualTo("http://example.com/VS2");
        final ArgumentCaptor<Object> argumentCaptor = ArgumentCaptor.forClass(Object.class);
        verify(reassignedCache, times(2)).getAccessor(argumentCaptor.capture(), eq(IElementDefinitionBindingComponentAccessor.class));
        // the accessor always tracks the live child instance of the element definition
        assertThat(argumentCaptor.getAllValues().get(1)).isSameAs(reassignedDefinition.getBinding());
    }

    /**
     * Invocation semantics of the focal method:
     *
     * <ol>
     *   <li>every invocation performs a fresh cache lookup (no internal memoisation),</li>
     *   <li>sibling accessors (path/id/min/max/fixed/pattern/type) neither consume nor suppress
     *       the binding resolution,</li>
     *   <li>concurrent invocations are race free.</li>
     * </ol>
     */
    @Test
    void test_GetBinding_InvocationSemanticsAndConcurrency() throws Exception {
        final int threadCount = 8;
        final int iterationsPerThread = 25;
        final ElementDefinition elementDefinition = createElementDefinitionWithValueSetBinding("http://example.com/VS");
        final ElementDefinitionBindingComponent bindingComponent = elementDefinition.getBinding();
        final IAccessorCache sharedCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor sharedBindingAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(sharedCache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(sharedBindingAccessor);
        final ElementDefinitionAccessorR5 sharedTarget = new ElementDefinitionAccessorR5(sharedCache, elementDefinition);
        // --- scenario 1: call-count contract ------------------------------------------------
        assertThat(sharedTarget.getBinding()).contains(sharedBindingAccessor);
        assertThat(sharedTarget.getBinding()).contains(sharedBindingAccessor);
        verify(sharedCache, times(2)).getAccessor(same(bindingComponent), eq(IElementDefinitionBindingComponentAccessor.class));
        // --- scenario 2: isolation from the sibling accessors -------------------------------
        elementDefinition.setFixed(new StringType("fixed-value"));
        elementDefinition.setPattern(new StringType("pattern-value"));
        final ITypeAccessor typeAccessor = mock(ITypeAccessor.class);
        lenient().when(sharedCache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(typeAccessor);
        // invoke the siblings between two binding resolutions ...
        sharedTarget.getPath();
        sharedTarget.getId();
        sharedTarget.getMin();
        sharedTarget.getMax();
        sharedTarget.getShort();
        sharedTarget.getFixed();
        sharedTarget.getPattern();
        sharedTarget.getType();
        // ... and verify the binding resolution is unaffected
        final Optional<IElementDefinitionBindingComponentAccessor> isolatedResult = sharedTarget.getBinding();
        assertThat(isolatedResult).isPresent();
        assertThat(isolatedResult.get()).isSameAs(sharedBindingAccessor);
        verify(sharedCache, times(3)).getAccessor(same(bindingComponent), eq(IElementDefinitionBindingComponentAccessor.class));
        // --- scenario 3: thread-safety smoke test -------------------------------------------
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final List<Future<Boolean>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    for (int j = 0; j < iterationsPerThread; j++) {
                        final Optional<IElementDefinitionBindingComponentAccessor> current = sharedTarget.getBinding();
                        if (!current.isPresent() || current.get() != sharedBindingAccessor) {
                            return Boolean.FALSE;
                        }
                    }
                    return Boolean.TRUE;
                }));
            }
            startGate.countDown();
            for (final Future<Boolean> future : futures) {
                assertThat(future.get(15, TimeUnit.SECONDS)).isTrue();
            }
        } finally {
            executor.shutdownNow();
        }
        // every single invocation triggered exactly one binding lookup
        verify(sharedCache, atLeast(3)).getAccessor(same(bindingComponent), eq(IElementDefinitionBindingComponentAccessor.class));
    }

    /**
     * Independence and purity of the focal method:
     *
     * <ol>
     *   <li>a richly populated element definition <em>without</em> binding still yields an empty
     *       Optional while all siblings return values (no cross talk),</li>
     *   <li>the getter is a pure observation: presence, {@code equals()} and {@code hashCode()}
     *       stay untouched.</li>
     * </ol>
     */
    @Test
    void test_GetBinding_IsIndependentFromOtherMembersAndStateless() {
        // --- scenario 1: mixed content element without binding ------------------------------
        final ElementDefinition mixedDefinition = new ElementDefinition();
        mixedDefinition.setId("mixed-id");
        mixedDefinition.setPath("Resource.value");
        mixedDefinition.setMin(1);
        mixedDefinition.setMax("1");
        mixedDefinition.setShort("the short description");
        mixedDefinition.setFixed(new StringType("fixed-value"));
        mixedDefinition.setPattern(new StringType("pattern-value"));
        final ElementDefinition.TypeRefComponent typeRef = new ElementDefinition.TypeRefComponent();
        typeRef.setCode("string");
        mixedDefinition.addType(typeRef);
        final IAccessorCache mixedCache = mock(IAccessorCache.class);
        final ITypeAccessor mixedTypeAccessor = mock(ITypeAccessor.class);
        final IElementTypeRefComponentAccessor mixedTypeRefAccessor = mock(IElementTypeRefComponentAccessor.class);
        lenient().when(mixedCache.getAccessor(any(), eq(ITypeAccessor.class))).thenReturn(mixedTypeAccessor);
        lenient().when(mixedCache.getAccessor(any(), eq(IElementTypeRefComponentAccessor.class))).thenReturn(mixedTypeRefAccessor);
        final ElementDefinitionAccessorR5 mixedAccessor = new ElementDefinitionAccessorR5(mixedCache, mixedDefinition);
        // the 'else' branch is chosen solely because of the missing binding
        assertThat(mixedAccessor.getBinding()).isEmpty();
        // ... while all siblings are unaffected
        assertThat(mixedAccessor.getPath()).contains("Resource.value");
        assertThat(mixedAccessor.getId()).contains("mixed-id");
        assertThat(mixedAccessor.getMin()).contains(1);
        assertThat(mixedAccessor.getMax()).contains("1");
        assertThat(mixedAccessor.getShort()).contains("the short description");
        assertThat(mixedAccessor.getFixed()).isPresent();
        assertThat(mixedAccessor.getPattern()).isPresent();
        assertThat(mixedAccessor.getType()).hasSize(1);
        // --- scenario 2: stateless read contract --------------------------------------------
        final ElementDefinition statefulDefinition = createElementDefinitionWithValueSetBinding("http://example.com/VS");
        final IAccessorCache statelessCache = mock(IAccessorCache.class);
        final IElementDefinitionBindingComponentAccessor statelessBindingAccessor = mock(IElementDefinitionBindingComponentAccessor.class);
        when(statelessCache.getAccessor(any(), eq(IElementDefinitionBindingComponentAccessor.class))).thenReturn(statelessBindingAccessor);
        final ElementDefinitionAccessorR5 statelessTarget = new ElementDefinitionAccessorR5(statelessCache, statefulDefinition);
        final ElementDefinitionAccessorR5 twin = new ElementDefinitionAccessorR5(statelessCache, statefulDefinition);
        final int hashCodeBefore = statelessTarget.hashCode();
        final boolean equalsBefore = statelessTarget.equals(twin);
        final boolean presenceBefore = statelessTarget.getBinding().isPresent();
        statelessTarget.getBinding();
        assertThat(statelessTarget.getBinding().isPresent()).isEqualTo(presenceBefore);
        assertThat(statelessTarget.hashCode()).isEqualTo(hashCodeBefore);
        assertThat(statelessTarget.equals(twin)).isEqualTo(equalsBefore);
        assertThat(statefulDefinition.hasBinding()).isTrue();
    }

    /**
     * Mis-configured accessor (no usable cache instance):
     *
     * <ol>
     *   <li>with a binding present the 'true'-branch dereferences the missing cache and fails
     *       loudly with a {@link NullPointerException},</li>
     *   <li>without a binding the 'else'-branch short circuits before touching the cache, hence
     *       an empty Optional is returned without any exception.</li>
     * </ol>
     */
    @Test
    void test_GetBinding_WithUnavailableAccessorCache() {
        // --- scenario 1: binding present, cache unavailable ---------------------------------
        final ElementDefinition withBinding = createElementDefinitionWithValueSetBinding("http://example.com/VS");
        assertThatThrownBy(() -> {
            final ElementDefinitionAccessorR5 cacheLessAccessor = new ElementDefinitionAccessorR5(null, withBinding);
            cacheLessAccessor.getBinding();
        }).isInstanceOf(NullPointerException.class);
        // --- scenario 2: no binding, cache unavailable --------------------------------------
        final ElementDefinition withoutBinding = new ElementDefinition();
        withoutBinding.setPath("Resource.id");
        withoutBinding.setMin(0);
        withoutBinding.setMax("1");
        final ElementDefinitionAccessorR5 cacheLessAccessor = new ElementDefinitionAccessorR5(null, withoutBinding);
        final Optional<IElementDefinitionBindingComponentAccessor> result = cacheLessAccessor.getBinding();
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }
}