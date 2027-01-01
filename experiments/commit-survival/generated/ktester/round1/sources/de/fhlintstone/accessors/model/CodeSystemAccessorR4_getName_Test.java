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
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.CodeSystem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CodeSystemAccessorR4_getName_Test {

    /**
     * Dependency of the class under test (accessor factory / cache).
     */
    private static IAccessorCache sharedCache;

    /**
     * Wrapped external resource (HAPI FHIR R4 model).
     */
    private CodeSystem wrapped;

    /**
     * Accessor cache used by the class under test.
     */
    private IAccessorCache cache;

    /**
     * The class under test.
     */
    private CodeSystemAccessorR4 accessor;

    @Mock
    private IAccessorCache mockCache;

    @BeforeAll
    static void setupBeforeAll() {
        // One-time initialization of the shared dependency (the accessor cache is stateless here).
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh mocks for every test so that no stubbing leaks between test cases.
        wrapped = mock(CodeSystem.class);
        cache = (sharedCache != null) ? sharedCache : mock(IAccessorCache.class);
        accessor = new CodeSystemAccessorR4(cache, wrapped);
        assertNotNull(accessor, "The accessor under test must have been created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the stubbings and the reference to the class under test.
        reset(wrapped);
        accessor = null;
        wrapped = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Scenario data for the "name is present" branch: multi word name, shortest possible
     * non-empty name and a name containing unicode / special characters.
     */
    static Stream<Arguments> presentNameProvider() {
        return Stream.of(// Regular, human readable name.
        Arguments.of("LOINC Code System"), // Boundary: shortest possible non-empty name.
        Arguments.of("A"), // Unicode + markup-like characters must be returned verbatim.
        Arguments.of("SNOMED CT \u00e9\u00e8 & <special> characters"));
    }

    /**
     * Scenario data for the "no name" branch: missing element, explicitly assigned empty
     * string and a resource with plenty of other metadata but no name.
     */
    static Stream<Arguments> absentNameProvider() {
        // Other metadata populated, but the name element stays untouched.
        final CodeSystem withOtherMetadata = new CodeSystem();
        withOtherMetadata.setUrl("http://example.org/fhir/CodeSystem/example");
        withOtherMetadata.setVersion("1.0.0");
        withOtherMetadata.setPublisher("Fhlintstone");
        withOtherMetadata.setDescription("A code system without a name");
        withOtherMetadata.setCopyright("CC0-1.0");
        return Stream.of(Arguments.of("no name element set (null)", new CodeSystem()), Arguments.of("name explicitly set to \"\" (empty string)", emptyNamedCodeSystem()), Arguments.of("other metadata populated but no name", withOtherMetadata));
    }

    private static CodeSystem emptyNamedCodeSystem() {
        final CodeSystem codeSystem = new CodeSystem();
        // HAPI treats an empty string element as absent
        codeSystem.setName("");
        return codeSystem;
    }

    @Test
    void test_GetName_WithoutName() {
        // given
        when(wrapped.hasName()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isEmpty();
        verify(wrapped).hasName();
    }

    @Test
    void test_GetName_WithName() {
        // given
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isPresent().contains("Lorem ipsum");
        verify(wrapped).hasName();
        verify(wrapped).getName();
    }

    @Test
    void test_GetName_WithEmptyName() {
        // given
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isPresent().contains("");
    }

    /**
     * Verifies the 'if' branch of {@code getName()}: whenever the wrapped HAPI FHIR R4
     * {@link CodeSystem} reports a name element, that exact value is unwrapped into a
     * present {@link Optional} - without trimming, escaping or any other modification.
     */
    @ParameterizedTest(name = "[{index}] name = \"{0}\"")
    @MethodSource("presentNameProvider")
    void test_GetName_WhenCodeSystemProvidesAName(final String name) {
        // given - a real R4 CodeSystem carrying the name under test
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName(name);
        final CodeSystemAccessorR4 cut = new CodeSystemAccessorR4(cache, codeSystem);
        // when
        final Optional<String> result = cut.getName();
        // then - the raw value is handed out unchanged
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(name);
        // sanity check: the accessor did not touch the delegated resource
        assertThat(codeSystem.getName()).isEqualTo(name);
    }

    /**
     * Edge case: a whitespace-only name is still considered "present" by the delegate
     * (HAPI's {@code hasName()} only rejects {@code null} and truly empty values, not blanks),
     * therefore the true branch is taken and the raw blank value is returned unchanged.
     * The delegate is mocked here to isolate the accessor logic from HAPI's value handling.
     */
    @Test
    void test_GetName_WhitespaceOnlyNameIsStillTreatedAsPresent() {
        // given
        final CodeSystem blankDelegate = mock(CodeSystem.class);
        when(blankDelegate.hasName()).thenReturn(true);
        when(blankDelegate.getName()).thenReturn("   ");
        final CodeSystemAccessorR4 cut = new CodeSystemAccessorR4(cache, blankDelegate);
        // when
        final Optional<String> result = cut.getName();
        // then
        assertThat(result).isPresent().contains("   ");
        verify(blankDelegate).hasName();
        verify(blankDelegate).getName();
    }

    /**
     * Delegation contract of the true branch: {@code hasName()} acts as the guard and is
     * evaluated exactly once, followed by exactly one read of the name value.
     */
    @Test
    void test_GetName_WithPresentName_ReadsTheNameExactlyOnce() {
        // given
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("Delegated Name");
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).contains("Delegated Name");
        verify(wrapped).hasName();
        verify(wrapped).getName();
    }

    /**
     * Verifies the 'else' branch: when the name element is absent (never set, explicitly
     * empty or shadowed by other metadata) an empty {@link Optional} is returned - never
     * {@code null} and no exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("absentNameProvider")
    void test_GetName_WhenNoNameIsProvided(final String scenario, final CodeSystem codeSystem) {
        // given
        final CodeSystemAccessorR4 cut = new CodeSystemAccessorR4(cache, codeSystem);
        // when
        final Optional<String> result = cut.getName();
        // then
        // the Optional itself always exists
        assertThat(result).isNotEmpty();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
    }

    /**
     * Complementary mock based check of the 'else' branch: the guard short-circuits, hence
     * the name value is never read from the delegate.
     */
    @Test
    void test_GetName_WithoutName_NeverReadsTheNameValue() {
        // given
        when(wrapped.hasName()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getName();
        // then
        assertThat(result).isEmpty();
        verify(wrapped).hasName();
        verify(wrapped, never()).getName();
    }

    /**
     * Idempotency / purity: {@code getName()} may be invoked repeatedly with identical
     * results and does not mutate the wrapped resource (named and unnamed systems alike).
     */
    @Test
    void test_GetName_IsIdempotentAndHasNoSideEffects() {
        // given - a named system
        final CodeSystem named = new CodeSystem();
        named.setName("Stable Name");
        final CodeSystemAccessorR4 namedAccessor = new CodeSystemAccessorR4(cache, named);
        // when / then - two consecutive calls deliver equal, present results
        final Optional<String> firstCall = namedAccessor.getName();
        final Optional<String> secondCall = namedAccessor.getName();
        assertThat(firstCall).isEqualTo(secondCall);
        assertThat(firstCall).contains("Stable Name");
        // resource untouched
        assertThat(named.getName()).isEqualTo("Stable Name");
        // given - an unnamed system
        final CodeSystem unnamed = new CodeSystem();
        final CodeSystemAccessorR4 unnamedAccessor = new CodeSystemAccessorR4(cache, unnamed);
        // when / then - repeated calls stay empty and the resource stays untouched
        assertThat(unnamedAccessor.getName()).isEmpty();
        assertThat(unnamedAccessor.getName()).isEmpty();
        assertThat(unnamed.getName()).isNull();
    }

    /**
     * Two accessors wrapping different resources must report their own names: the private
     * final {@code codeSystem} field is used per instance, no shared/static state leaks.
     */
    @Test
    void test_GetName_ResultsAreIndependentBetweenAccessors() {
        // given
        final CodeSystem first = new CodeSystem();
        first.setName("First");
        final CodeSystem second = new CodeSystem();
        second.setName("Second");
        final CodeSystemAccessorR4 accessorA = new CodeSystemAccessorR4(cache, first);
        final CodeSystemAccessorR4 accessorB = new CodeSystemAccessorR4(cache, second);
        // when / then
        assertThat(accessorA.getName()).contains("First");
        assertThat(accessorB.getName()).contains("Second");
        // repeating the calls keeps the results independent
        assertThat(accessorA.getName()).contains("First");
        assertThat(accessorB.getName()).contains("Second");
    }

    /**
     * The accessor holds a live reference to the {@link CodeSystem}: a name assigned AFTER
     * construction is observed immediately (no eager snapshot) and overwriting the name
     * yields only the newest value.
     */
    @Test
    void test_GetName_ObservesNamesAssignedOrOverwrittenAfterConstruction() {
        // given - constructed without any name
        final CodeSystem codeSystem = new CodeSystem();
        final CodeSystemAccessorR4 cut = new CodeSystemAccessorR4(cache, codeSystem);
        // nothing cached at construction time
        assertThat(cut.getName()).isEmpty();
        // when - a name is bound late
        codeSystem.setName("Late Bound Name");
        // then
        assertThat(cut.getName()).isPresent().contains("Late Bound Name");
        // when - the name is overwritten
        codeSystem.setName("First Value");
        codeSystem.setName("Second Value");
        // then - only the newest value is ever returned
        assertThat(cut.getName()).contains("Second Value");
        assertThat(codeSystem.getName()).doesNotContain("First Value");
    }

    /**
     * Clearing a previously present name flips the accessor from the true branch back to the
     * else branch on every call (the decision is re-evaluated, not memoized). Explicitly
     * nulling the name must be handled gracefully by the {@code hasName()} guard - no
     * {@link NullPointerException} and no {@code Optional.of(null)}.
     */
    @Test
    void test_GetName_ObservesClearedOrNullifiedName() {
        // given
        final CodeSystem codeSystem = new CodeSystem();
        codeSystem.setName("Original");
        final CodeSystemAccessorR4 cut = new CodeSystemAccessorR4(cache, codeSystem);
        assertThat(cut.getName()).contains("Original");
        // when - cleared with an empty string
        codeSystem.setName("");
        // then - the else branch is executed again
        assertThat(cut.getName()).isEmpty();
        // when - restored and then explicitly nulled
        codeSystem.setName("Original");
        assertThat(cut.getName()).contains("Original");
        codeSystem.setName(null);
        // then - handled gracefully, no exception escapes getName()
        assertThat(cut.getName()).isEmpty();
    }

    /**
     * Documents the observable contract for a null delegate: the accessor either rejects the
     * null resource eagerly during construction or - if no validation exists - lets
     * {@code this.codeSystem.hasName()} fail with a {@link NullPointerException} inside
     * {@code getName()}. In neither case may a silent {@code Optional.empty()} be produced.
     */
    @Test
    void test_GetName_WithNullWrappedResource_FailsLoudlyInsteadOfReturningEmpty() {
        // given - attempt to build an accessor around a null resource (cast avoids a
        // potentially ambiguous constructor overload resolution)
        final CodeSystemAccessorR4 nullDelegateAccessor;
        try {
            nullDelegateAccessor = new CodeSystemAccessorR4(cache, (CodeSystem) null);
        } catch (final RuntimeException rejectedEagerly) {
            // Acceptable contract: validation happens in the constructor -> nothing left to test.
            return;
        }
        assertNotNull(nullDelegateAccessor, "If construction tolerates null, the accessor must exist.");
        // when / then - the very first statement of getName() dereferences the null field
        assertThrows(NullPointerException.class, () -> nullDelegateAccessor.getName(), "getName() must not silently degrade to Optional.empty() for a missing resource.");
        // the failure is deterministic and reproducible on every invocation
        assertThrows(NullPointerException.class, () -> nullDelegateAccessor.getName());
    }

    /**
     * Keeps the baseline mock based assertions of the original framework intact:
     * the falsy guard returns an empty Optional and the delegate is queried exactly once.
     */
    @Test
    void test_GetName_MockBasedBranchSelection() {
        // given - falsy guard
        when(wrapped.hasName()).thenReturn(false);
        // when
        final Optional<String> withoutName = accessor.getName();
        // then
        assertThat(withoutName).isEmpty();
        // given - truthy guard
        reset(wrapped);
        when(wrapped.hasName()).thenReturn(true);
        when(wrapped.getName()).thenReturn("Lorem ipsum");
        // when
        final Optional<String> withName = accessor.getName();
        // then
        assertThat(withName).isPresent().contains("Lorem ipsum");
        verify(wrapped).hasName();
        verify(wrapped).getName();
    }
}
