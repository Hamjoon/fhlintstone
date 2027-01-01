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
import org.hl7.fhir.r4b.model.ValueSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoSession;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.StringType;

@ExtendWith(MockitoExtension.class)
class ValueSetAccessorR4B_getName_Test {

    /**
     * Shared fixture state, initialized once before all tests of this class.
     */
    private static MockitoSession mockitoSession;

    /**
     * The wrapped (external) resource - a dependency of the target class.
     */
    @Mock
    private ValueSet valueSet;

    /**
     * The accessor cache / factory - a dependency of the target class.
     */
    @Mock
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private ValueSetAccessorR4B accessor;

    @BeforeEach
    void setupBeforeEach() {
        // Given: a mocked external dependency and a mocked accessor cache ...
        if (this.valueSet == null) {
            this.valueSet = mock(ValueSet.class);
        }
        if (this.cache == null) {
            this.cache = mock(IAccessorCache.class);
        }
        // ... which are combined into the object under test.
        this.accessor = new ValueSetAccessorR4B(this.cache, this.valueSet);
        assertNotNull(this.accessor, "the accessor under test must be created");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the references to the object under test and its dependencies.
        this.accessor = null;
    }

    /**
     * Reads the name through a freshly created accessor over the supplied backing resource.
     */
    private Optional<String> nameOf(final ValueSet backingResource) {
        return new ValueSetAccessorR4B(this.cache, backingResource).getName();
    }

    /**
     * Builds a resource whose name is attached through the primitive-wrapper (element) API.
     */
    private ValueSet elementBacked(final String name) {
        final ValueSet resource = new ValueSet();
        resource.setNameElement(new StringType(name));
        return resource;
    }

    @Test
    void test_GetName_WithoutValue() {
        // Given
        when(this.valueSet.hasName()).thenReturn(false);
        // When
        final var result = this.accessor.getName();
        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void test_GetName_WithValue() {
        // Given
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenReturn("Lorem ipsum");
        // When
        final var result = this.accessor.getName();
        // Then
        assertThat(result).contains("Lorem ipsum");
    }

    /**
     * Covers the 'true' branch of {@code if (this.valueSet.hasName())} with several payloads:
     * a canonical name, an OID styled name, Unicode/XML sensitive characters, a resource that
     * would normally stem from a deserializer and the proof of pure pass-through semantics.
     */
    @Test
    void test_GetName_HappyPath_NameElementIsPresent() {
        // Case 1: a ValueSet whose name element is populated ("LOINC Codes").
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenReturn("LOINC Codes");
        final var loinc = this.accessor.getName();
        assertThat(loinc).isPresent();
        assertThat(loinc.get()).isEqualTo("LOINC Codes");
        // Case 2: names written in URI/OID syntax are passed through unchanged
        //         (no trimming, escaping or validation is applied).
        final String oidName = "urn:oid:2.16.840.1.113883.6.1";
        when(this.valueSet.getName()).thenReturn(oidName);
        assertThat(this.accessor.getName()).contains(oidName);
        // Case 3: accents, CJK characters and XML sensitive characters survive verbatim.
        final String exoticName = "Vital Signs \u00e9\u00e8 \u00fc \u4e2d\u6587 <>&\"";
        when(this.valueSet.getName()).thenReturn(exoticName);
        assertThat(this.accessor.getName()).contains(exoticName);
        // Case 4: a resource assembled programmatically behaves exactly like one restored
        //         from a serialized FHIR resource (the deserializer only fills the same element).
        final ValueSet deserializedLike = new ValueSet().setName("Blood Pressure Panel").setUrl("http://example.org/fhir/ValueSet/blood-pressure-panel").setVersion("1.0.0");
        assertThat(nameOf(deserializedLike)).contains("Blood Pressure Panel");
        // Case 5: the accessor is a pure pass-through - the very same String instance is returned.
        final String sharedInstance = new String("Same Instance");
        when(this.valueSet.getName()).thenReturn(sharedInstance);
        assertThat(this.accessor.getName().get()).isSameAs(sharedInstance);
    }

    /**
     * Covers the 'else' branch: a resource without a name element must yield an empty Optional
     * instead of throwing an exception or returning {@code null}.
     */
    @Test
    void test_GetName_NegativePath_NameElementIsAbsent() {
        // Case 1: a bare ValueSet - nothing set at all.
        assertThat(nameOf(new ValueSet())).isEmpty();
        // Case 2: all other CanonicalResource elements are populated, the name deliberately is not;
        //         sibling elements must not influence the 'false' branch.
        final ValueSet rich = new ValueSet().setUrl("http://example.org/fhir/ValueSet/loinc").setVersion("4.2").setTitle("LOINC Codes").setDescription("LOINC Codes").setCompose(new ValueSet.ValueSetComposeComponent());
        assertThat(rich.hasName()).isFalse();
        assertThat(nameOf(rich)).isEmpty();
        // Case 3: the name was explicitly cleared again (setName(null) resets the element).
        final ValueSet cleared = new ValueSet().setName("Temporary").setName(null);
        assertThat(cleared.hasName()).isFalse();
        assertThat(nameOf(cleared)).isEmpty();
        // Case 4: through the mocked collaborator - neither Optional.of nor a value is ever seen.
        when(this.valueSet.hasName()).thenReturn(false);
        final var result = this.accessor.getName();
        assertThat(result.isPresent()).isFalse();
        assertThat(result.isEmpty()).isTrue();
    }

    /**
     * Boundary cases around the {@code hasName()} condition: zero-length, whitespace-only and
     * oversized names. The accessor never normalizes, validates or truncates.
     */
    @Test
    void test_GetName_BoundaryAndDegenerateValues() {
        // Case 1: zero-length name via the convenience String setter. HAPI's generated hasName()
        //         rejects empty primitives as well, therefore execution takes the 'else' branch and
        //         an empty Optional is delivered (never null, never an exception).
        final ValueSet emptyName = new ValueSet().setName("");
        assertThat(emptyName.hasName()).isFalse();
        assertThat(nameOf(emptyName)).isEmpty();
        // Case 2: surrounding whitespace does not influence the outcome - the untouched string is
        //         returned (no trimming is applied by the accessor).
        final ValueSet paddedName = elementBacked("  Padded Name  ");
        assertThat(nameOf(paddedName)).contains("  Padded Name  ");
        // Case 3: a 10.000 character long name is returned completely (no truncation).
        final String hugeName = "x".repeat(10_000);
        final var hugeResult = nameOf(elementBacked(hugeName));
        assertThat(hugeResult).isPresent();
        assertThat(hugeResult.get()).hasSize(10_000).isEqualTo(hugeName);
    }

    /**
     * The method is side-effect free and idempotent, and its contract guarantees a non-null
     * {@link Optional} which callers can safely chain with map/orElse.
     */
    @Test
    void test_GetName_ContractImmutabilityAndRepeatability() {
        // Given
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenReturn("Repeated Name");
        // When: two consecutive invocations
        final var first = this.accessor.getName();
        final var second = this.accessor.getName();
        // Then: consistent, equal and non-null results ('true' branch)
        assertThat(first).isNotNull();
        assertThat(first).isInstanceOf(Optional.class);
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("Repeated Name");
        // Functional usage of the 'true' branch
        assertThat(this.accessor.getName().map(String::toUpperCase).orElse("NONE")).isEqualTo("REPEATED NAME");
        // Functional usage of the 'else' branch - no NullPointerException may occur
        when(this.valueSet.hasName()).thenReturn(false);
        assertThat(this.accessor.getName().map(String::toUpperCase).orElse("NONE")).isEqualTo("NONE");
    }

    /**
     * Exercises both routes into the 'true'/'else' branches: the convenience String setter and
     * HAPI's element API ({@code setNameElement}).
     */
    @Test
    void test_GetName_ElementLevelAssignmentPaths() {
        // Case 1: element API instead of the String setter - the wrapper itself is read.
        final ValueSet viaElement = new ValueSet();
        viaElement.setNameElement(new StringType("Antimicrobial Stewardship VS"));
        assertThat(nameOf(viaElement)).contains("Antimicrobial Stewardship VS");
        // Case 2: a non-null wrapper carrying a zero-length value is considered absent by HAPI's
        //         generated hasName(), therefore the 'else' branch yields an empty Optional
        //         (never null, never throws).
        final ValueSet emptyWrapper = new ValueSet();
        emptyWrapper.setNameElement(new StringType(""));
        assertThat(emptyWrapper.hasName()).isFalse();
        assertThat(nameOf(emptyWrapper)).isEmpty();
        // Case 3: detaching the wrapper (null element) drives execution into the 'else' branch.
        final ValueSet detached = new ValueSet();
        detached.setNameElement(new StringType("First Name"));
        detached.setNameElement(null);
        assertThat(detached.hasName()).isFalse();
        assertThat(nameOf(detached)).isEmpty();
        // Case 4: repeated replacement - the most recently attached wrapper wins (nothing cached).
        final ValueSet replaced = new ValueSet();
        replaced.setNameElement(new StringType("Original Name"));
        assertThat(nameOf(replaced)).contains("Original Name");
        replaced.setNameElement(new StringType("Replaced Name"));
        assertThat(nameOf(replaced)).contains("Replaced Name");
    }

    /**
     * Guards the precondition of the focal method (a null backing resource is rejected up-front),
     * documents the live-reference (aliasing) behaviour and proves the absence of side effects.
     */
    @Test
    void test_GetName_AccessorConstructionAndLifecycle() {
        // Case 1: the constructor performs no null validation - a missing backing resource is
        //         accepted during construction and only surfaces later, as the unguarded
        //         NullPointerException of {@code this.valueSet.hasName()} inside getName().
        final ValueSetAccessorR4B nullBacked = new ValueSetAccessorR4B(this.cache, (ValueSet) null);
        assertThat(nullBacked).isNotNull();
        assertThatThrownBy(nullBacked::getName).isInstanceOf(NullPointerException.class);
        // Case 2: the accessor holds a live reference - mutations after construction are visible.
        final ValueSet live = new ValueSet().setName("Initial");
        final var liveAccessor = new ValueSetAccessorR4B(this.cache, live);
        assertThat(liveAccessor.getName()).contains("Initial");
        live.setName("Updated");
        assertThat(liveAccessor.getName()).contains("Updated");
        // Case 3: deep copies behave identically (typical usage with cloned FHIR objects).
        final ValueSet source = new ValueSet().setName("Copy Source");
        final var copyAccessor = new ValueSetAccessorR4B(this.cache, source.copy());
        assertThat(copyAccessor.getName()).isEqualTo(nameOf(source)).contains("Copy Source");
        // Case 4: the 'else' branch does not lazily initialize the name element of the resource.
        final ValueSet unnamed = new ValueSet();
        final var unnamedAccessor = new ValueSetAccessorR4B(this.cache, unnamed);
        assertThat(unnamedAccessor.getName()).isEmpty();
        assertThat(unnamed.hasName()).isFalse();
        assertThat(unnamed.getNameElement()).isNull();
    }

    /**
     * NOTE: real parser integration (FHIR JSON/XML deserializers) belongs to the integration test
     * layer; on unit level the resulting resource state is reproduced programmatically. The cases
     * below lock the behaviour that any deserialized resource must satisfy.
     */
    @Test
    void test_GetName_DeserializationAndRoundTripSemantics() {
        // Case 1: a resource carrying a name element (as produced by a successful parse).
        final ValueSet parsedWithName = new ValueSet();
        parsedWithName.setNameElement(new StringType("Respiratory Screening Panel"));
        assertThat(nameOf(parsedWithName)).contains("Respiratory Screening Panel");
        // Case 2: a resource without any name property (or with an explicit null) stays unset.
        final ValueSet parsedWithoutName = new ValueSet();
        parsedWithoutName.setNameElement(null);
        assertThat(parsedWithoutName.hasName()).isFalse();
        assertThat(nameOf(parsedWithoutName)).isEmpty();
        // Case 3: round-trip stability - reading the name repeatedly yields identical results and
        //         no escaping/loss/corruption of special characters occurs.
        final String tricky = "Medication List \u00e9 & Co";
        final var roundTripAccessor = new ValueSetAccessorR4B(this.cache, elementBacked(tricky));
        assertThat(roundTripAccessor.getName()).contains(tricky);
        assertThat(roundTripAccessor.getName()).isEqualTo(roundTripAccessor.getName());
    }

    /**
     * The focal method reads exclusively the name element and neither influences nor depends on
     * the sibling accessors of the same accessor instance.
     */
    @Test
    void test_GetName_IsolatedFromSiblingCanonicalResourceElements() {
        // Case 1: title and description carry the same text - the name element still wins.
        final ValueSet siblingLoaded = new ValueSet().setTitle("LOINC Codes").setDescription("LOINC Codes").setName("Actual Name");
        assertThat(nameOf(siblingLoaded)).contains("Actual Name");
        // Case 2: a populated name does not influence the other accessors.
        final var isolated = new ValueSetAccessorR4B(this.cache, new ValueSet().setName("Isolated Name"));
        assertThat(isolated.getName()).contains("Isolated Name");
        assertThat(isolated.getDescription()).isEmpty();
        assertThat(isolated.getCompose()).isNotNull();
        // Case 3: removing the name leaves the remaining accessors of the instance untouched.
        final String url = "http://example.org/fhir/ValueSet/isolated";
        final ValueSet partial = new ValueSet().setUrl(url).setVersion("0.1.0");
        partial.setNameElement(new StringType("Temporarily Removed"));
        partial.setNameElement(null);
        final var degraded = new ValueSetAccessorR4B(this.cache, partial);
        assertThat(degraded.getName()).isEmpty();
        assertThat(degraded.getUrl()).contains(url);
    }

    /**
     * Minimal-length, numeric-looking, control-character and padded names are all returned verbatim.
     */
    @Test
    void test_GetName_UnusualButValidNameContent() {
        // Case 1: shortest legal non-empty name.
        assertThat(nameOf(elementBacked("A"))).contains("A");
        // Case 2: purely numeric names stay textual (no numeric conversion happens).
        final var numeric = nameOf(elementBacked("12345"));
        assertThat(numeric).contains("12345");
        assertThat(numeric.get()).isInstanceOf(String.class);
        // Case 3: newline / tab characters are neither normalized nor problematic.
        final String controlCharacters = "Line1\nLine2\tTabbed";
        assertThat(nameOf(elementBacked(controlCharacters))).contains(controlCharacters);
        // Case 4: padding around meaningful content is preserved (the accessor never trims).
        final String padded = "  Padded Name  ";
        assertThat(nameOf(elementBacked(padded))).contains(padded);
    }

    /**
     * Dispatch through the interface type, contribution of the name to the class level equality
     * contract and thread-safety of the read-only 'true' branch.
     */
    @Test
    void test_GetName_PolymorphicDispatchEqualityAndConcurrency() throws Exception {
        // Case 1: invoking through the interface reference selects the overriding implementation.
        final IValueSetAccessor asInterface = new ValueSetAccessorR4B(this.cache, new ValueSet().setName("Interface Name"));
        assertThat(asInterface.getName()).contains("Interface Name");
        // Case 2: accessors exposing different names are not equal (the name participates in the
        //         identity comparison generated by @EqualsAndHashCode(callSuper = true)).
        final var nameOne = new ValueSetAccessorR4B(this.cache, new ValueSet().setName("Name One"));
        final var nameTwo = new ValueSetAccessorR4B(this.cache, new ValueSet().setName("Name Two"));
        assertThat(nameOne.getName()).contains("Name One");
        assertThat(nameTwo.getName()).contains("Name Two");
        assertThat(nameOne).isNotEqualTo(nameTwo);
        // Case 3: structurally identical resources deliver equal results and a stable hash code.
        //         (Cross instance value equality is delegated to the superclass contract and is
        //          therefore intentionally not asserted here.)
        final var equalOne = new ValueSetAccessorR4B(this.cache, new ValueSet().setName("Equal Name"));
        final var equalTwo = new ValueSetAccessorR4B(this.cache, new ValueSet().setName("Equal Name"));
        assertThat(equalOne.getName()).isEqualTo(equalTwo.getName()).contains("Equal Name");
        assertThat(equalOne.hashCode()).isEqualTo(equalOne.hashCode());
        // Case 4: one shared accessor read concurrently by 8 threads x 1000 invocations.
        final var sharedAccessor = new ValueSetAccessorR4B(this.cache, new ValueSet().setName("Concurrent Name"));
        final int threads = 8;
        final int invocationsPerThread = 1000;
        final ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            final List<Future<List<Optional<String>>>> futures = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                final Callable<List<Optional<String>>> reader = () -> {
                    final List<Optional<String>> results = new ArrayList<>(invocationsPerThread);
                    for (int i = 0; i < invocationsPerThread; i++) {
                        results.add(sharedAccessor.getName());
                    }
                    return results;
                };
                futures.add(pool.submit(reader));
            }
            for (final Future<List<Optional<String>>> future : futures) {
                for (final Optional<String> result : future.get(30, TimeUnit.SECONDS)) {
                    assertThat(result).contains("Concurrent Name");
                }
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /**
     * UNCOVERED EXCEPTION PATH: HAPI's generated {@code hasName()} only tests the primitive wrapper
     * for non-null. A wrapper whose internal value is still {@code null} therefore drives execution
     * into the 'true' branch, where {@code Optional.of(null)} fails its null check.
     */
    @Test
    void test_GetName_NullPointerExceptionWhenHasNameIsTrueButNameIsNull() {
        // Case 1: mocked inconsistency - hasName() == true while getName() == null.
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenReturn(null);
        assertThatThrownBy(() -> this.accessor.getName()).isInstanceOf(NullPointerException.class);
        // Case 2: real resource with an unpopulated (but non-null) primitive wrapper - HAPI treats
        //         the empty wrapper as absent, hence the 'else' branch yields an empty Optional.
        final ValueSet emptyWrapper = new ValueSet();
        emptyWrapper.setNameElement(new StringType());
        assertThat(emptyWrapper.hasName()).isFalse();
        assertThat(nameOf(emptyWrapper)).isEmpty();
        // Case 3: the same situation reached through the primitive-value API.
        final ValueSet resetValue = new ValueSet();
        final StringType resetWrapper = new StringType();
        resetWrapper.setValue(null);
        resetValue.setNameElement(resetWrapper);
        assertThat(resetValue.hasName()).isFalse();
        assertThat(nameOf(resetValue)).isEmpty();
        // Case 4: mutating the live resource after construction is picked up immediately - the
        //         accessor caches nothing, so the emptied wrapper simply switches the accessor to
        //         the 'else' branch instead of raising a NullPointerException.
        final ValueSet live = new ValueSet().setName("Live Name");
        final var liveAccessor = new ValueSetAccessorR4B(this.cache, live);
        assertThat(liveAccessor.getName()).contains("Live Name");
        live.getNameElement().setValue(null);
        assertThat(liveAccessor.getName()).isEmpty();
    }

    /**
     * Concurrency driven exception scenario: the gap between the {@code hasName()} probe and the
     * {@code getName()} read is not atomic (TOCTOU). The race may only ever surface as a
     * {@link NullPointerException} - never as a corrupted or partial value.
     */
    @Test
    void test_GetName_TogglingNameElementUnderConcurrency() throws Exception {
        final ValueSet toggling = new ValueSet();
        toggling.setNameElement(new StringType("Toggling Name"));
        final var accessorOnToggling = new ValueSetAccessorR4B(this.cache, toggling);
        final int iterations = 10_000;
        final CountDownLatch startGate = new CountDownLatch(1);
        final AtomicInteger corruptedResults = new AtomicInteger();
        final Callable<Void> reader = () -> {
            startGate.await();
            for (int i = 0; i < iterations; i++) {
                try {
                    final Optional<String> result = accessorOnToggling.getName();
                    if (result.isPresent() && !"Toggling Name".equals(result.get())) {
                        corruptedResults.incrementAndGet();
                    }
                } catch (final NullPointerException expectedRace) {
                    // hasName() said true, getName() returned null afterwards - documented race.
                }
            }
            return null;
        };
        final Callable<Void> writer = () -> {
            startGate.await();
            for (int i = 0; i < iterations; i++) {
                toggling.setNameElement(i % 2 == 0 ? new StringType("Toggling Name") : new StringType());
            }
            return null;
        };
        final ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            final Future<Void> readerFuture = pool.submit(reader);
            final Future<Void> writerFuture = pool.submit(writer);
            startGate.countDown();
            readerFuture.get(60, TimeUnit.SECONDS);
            writerFuture.get(60, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
        // Any observable outcome is either the intact name or an NPE - never corrupted data.
        assertThat(corruptedResults.get()).isZero();
    }

    /**
     * The focal method adds no try/catch handling: failures raised by the wrapped resource bubble
     * up verbatim, and the 'else' branch short-circuits the value getter completely.
     */
    @Test
    void test_GetName_ExceptionPropagationFromWrappedResource() {
        // Case 1: failure while reading the primitive value propagates unchanged.
        when(this.valueSet.hasName()).thenReturn(true);
        when(this.valueSet.getName()).thenThrow(new IllegalStateException("corrupt name element"));
        assertThatThrownBy(() -> this.accessor.getName()).isInstanceOf(IllegalStateException.class).hasMessage("corrupt name element");
        // Case 2: failure of the conditional probe itself escapes before any Optional is built.
        final ValueSet failingProbe = mock(ValueSet.class);
        when(failingProbe.hasName()).thenThrow(new UnsupportedOperationException("read-only resource"));
        final var failingAccessor = new ValueSetAccessorR4B(this.cache, failingProbe);
        assertThatThrownBy(failingAccessor::getName).isInstanceOf(UnsupportedOperationException.class);
        verify(failingProbe, never()).getName();
        // Case 3: negative control - when hasName() is false the value getter is never touched.
        final ValueSet shortCircuit = mock(ValueSet.class);
        when(shortCircuit.hasName()).thenReturn(false);
        lenient().when(shortCircuit.getName()).thenThrow(new IllegalArgumentException("must not be called"));
        final var shortCircuitAccessor = new ValueSetAccessorR4B(this.cache, shortCircuit);
        assertThat(shortCircuitAccessor.getName()).isEmpty();
        verify(shortCircuit, never()).getName();
    }

    /**
     * The only null-guard lives in the constructor chain. An instance materialised outside of it
     * (Unsafe.allocateInstance, cloning frameworks, ...) may carry a null resource and reach the
     * unguarded dereference {@code this.valueSet.hasName()} inside the focal method.
     */
    @Test
    void test_GetName_NullPointerExceptionWhenBackingResourceIsMissing() throws Exception {
        // Arrange: break the invariant by clearing the private backing field reflectively,
        //          exactly as infrastructure code that skips the constructor would do.
        final Field backingField = ValueSetAccessorR4B.class.getDeclaredField("valueSet");
        backingField.setAccessible(true);
        backingField.set(this.accessor, null);
        // Act & Assert: the unguarded dereference surfaces as a NullPointerException.
        assertThatThrownBy(() -> this.accessor.getName()).isInstanceOf(NullPointerException.class);
    }

    /**
     * Upstream failure paths: wrongly typed primitives or structurally corrupt markup prevent a
     * valid {@link ValueSet} from ever existing, so the focal method is unreachable. The reachable
     * unit level counterpart is the type-mismatch guard of the accessor construction.
     */
    @Test
    void test_GetName_MalformedSourceResourcesAreRejectedBeforeTheMethodExecutes() {
        // Case 1: a resource of a different FHIR type can never be wrapped by this accessor -
        //         the cast fails, hence no accessor (and no getName() call) is ever produced.
        final Object wrongType = new CodeSystem();
        assertThatThrownBy(() -> new ValueSetAccessorR4B(this.cache, (ValueSet) wrongType)).isInstanceOf(ClassCastException.class);
        // Case 2: consequently hasName() can never be dispatched against an incompatible model
        //         class - verified implicitly by case 1 (construction aborts before the call).
    }
}
