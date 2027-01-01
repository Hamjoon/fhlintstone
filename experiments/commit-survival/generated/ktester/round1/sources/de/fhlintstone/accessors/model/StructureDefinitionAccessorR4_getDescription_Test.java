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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionAccessorR4_getDescription_Test {

    /**
     * Shared (immutable) fixture data used by all test cases.
     */
    private static final String DESCRIPTION_VALUE = "Lorem ipsum dolor sit amet";

    /**
     * The mocked FHIR resource wrapped by the accessor under test.
     */
    private StructureDefinition wrapped;

    /**
     * The mocked accessor cache / factory passed into the constructor.
     */
    private IAccessorCache cache;

    /**
     * The object under test.
     */
    private StructureDefinitionAccessorR4 accessor;

    @BeforeEach
    void setupBeforeEach() {
        // given: a wrapped StructureDefinition and a mocked accessor cache
        this.wrapped = mock(StructureDefinition.class);
        this.cache = mock(IAccessorCache.class);
        this.accessor = new StructureDefinitionAccessorR4(this.cache, this.wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        this.accessor = null;
        this.cache = null;
        this.wrapped = null;
    }

    private void verifyNoInteractionsOnCache() {
        org.mockito.Mockito.verifyNoMoreInteractions(this.cache);
    }

    /**
     * Payloads that all live in the "element present" branch.
     */
    static Stream<String> presentDescriptionValues() {
        return // realistic description of a test profile
        Stream.// realistic description of a test profile
        of(// large payload with newlines, tabs, umlauts and quotes
        "A structured definition used for testing purposes", // boundary: shortest conceivable value
        longSpecialCharacterDescription(), // element present but carrying an empty value
        "x", // element present but carrying whitespace only
        "", "   ");
    }

    /**
     * Builds a fresh accessor around the given delegate using a throw away cache mock.
     * Used whenever the {@code @BeforeEach} fixture does not fit the scenario.
     */
    private static StructureDefinitionAccessorR4 accessorOver(final StructureDefinition delegate) {
        return new StructureDefinitionAccessorR4(mock(IAccessorCache.class), delegate);
    }

    /**
     * Creates a {@link StructureDefinition} that carries no description element, one per scenario.
     */
//     private static StructureDefinition resourceWithoutDescription(final AbsentScenario scenario) {
//         final StructureDefinition resource = new StructureDefinition();
//         resource.setUrl("http://hl7.org/fhir/StructureDefinition/test");
//         resource.setName("TestSD");
//         resource.setType("StructureDefinition");
//         switch(scenario) {
//             case FRESH_RESOURCE:
//                 // nothing else is set at all
//                 break;
//             case ONLY_OTHER_METADATA:
//                 resource.setTitle("Test Structure Definition");
//                 resource.setVersion("1.0.0");
//                 resource.setFhirVersion("4.0.1");
//                 resource.setAbstract(false);
//                 break;
//             case DESERIALIZED_MINIMAL_JSON:
//                 // Mirrors {"resourceType":"StructureDefinition","url":"...","name":"TestSD",
//                 //         "type":"StructureDefinition"} - a JSON payload without a "description"
//                 // property deserializes into exactly this object state (element stays null).
//                 break;
//             case CLEARED_DESCRIPTION:
//                 resource.setDescription("temporary description");
//                 // clears the element again
//                 resource.setDescription((String) null);
//                 break;
//             default:
//                 throw new IllegalArgumentException("Unknown scenario: " + scenario);
//         }
//         return resource;
//     }

    /**
     * ~5000 characters including newlines, tabs, umlauts and quotes.
     */
    private static String longSpecialCharacterDescription() {
        final String chunk = "Lorem ipsum dolor sit amet \u2013 \u00e4\u00f6\u00fc\u00c4\u00d6\u00dc\u00df " + "\"quoted\" 'single' \\ backslash\n\t";
        final StringBuilder builder = new StringBuilder();
        while (builder.length() < 5000) {
            builder.append(chunk);
        }
        return builder.toString();
    }

    @Test
    void test_GetDescription_WithoutValue() {
        // given
        when(wrapped.hasDescription()).thenReturn(false);
        // when
        final Optional<String> result = accessor.getDescription();
        // then
        assertThat(result).isEmpty();
        verify(wrapped, never()).getDescription();
    }

    @Test
    void test_GetDescription_WithValue() {
        // given
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn(DESCRIPTION_VALUE);
        // when
        final Optional<String> result = accessor.getDescription();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains(DESCRIPTION_VALUE);
        assertThat(result.get()).isEqualTo(DESCRIPTION_VALUE);
    }

    @Test
    void test_GetDescription_WithEmptyStringValue() {
        // given: the element exists but carries no textual content
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn("");
        // when
        final Optional<String> result = accessor.getDescription();
        // then
        assertThat(result).isPresent();
        assertThat(result).contains("");
    }

    @Test
    void test_GetDescription_DoesNotTouchTheAccessorCache() {
        // given
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn(DESCRIPTION_VALUE);
        // when
        accessor.getDescription();
        // then: the cache is only used for nested components, not for plain strings
        verify(cache, never()).getAccessor(org.hl7.fhir.r4.model.Element.class, IAccessorCache.class);
        verifyNoInteractionsOnCache();
    }

    /**
     * Covers the TRUE branch of {@code if (this.structureDefinition.hasDescription())}.
     * The delegate double pins the exact contract ({@code hasDescription() == true}), so every
     * flavour of payload can be verified independently of HAPI internals: normal text, the
     * shortest possible value, a large/special character payload, an empty value and a
     * whitespace-only value. In all cases the value must be passed through byte-for-byte.
     */
    @ParameterizedTest(name = "case [{index}]")
    @MethodSource("presentDescriptionValues")
    @DisplayName("Group 1: description element present -> present Optional holding the raw value")
    void test_GetDescription_WhenDescriptionElementIsPresent(final String descriptionValue) {
        // given: the delegate reports that the element exists and hands out the stored value
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn(descriptionValue);
        // when
        final Optional<String> result = accessor.getDescription();
        // then: the TRUE branch wraps the value verbatim (no trimming, filtering or length checks)
        assertThat(result).isPresent();
        assertThat(result).contains(descriptionValue);
        assertThat(result.get()).isEqualTo(descriptionValue);
        // the branch decision relies on hasDescription() and the value is read exactly once
        verify(wrapped).hasDescription();
        verify(wrapped).getDescription();
    }

    /**
     * Covers the FALSE (else) branch. Instead of doubles, real (non mocked) HAPI resources are
     * used here, so the natural {@code hasDescription()} semantics of the FHIR model are
     * exercised as well: a missing/null description element must yield an empty Optional and
     * never {@code null} nor an exception.
     */
//     @ParameterizedTest(name = "case [{index}] {0}")
//     @EnumSource(AbsentScenario.class)
//     @DisplayName("Group 2: description element absent -> Optional.empty()")
//     void test_GetDescription_WhenDescriptionElementIsAbsent(final AbsentScenario scenario) {
//         // given: a real StructureDefinition whose description element stays null
//         final StructureDefinition resource = resourceWithoutDescription(scenario);
//         final StructureDefinitionAccessorR4 subject = accessorOver(resource);
//         // sanity check of the fixture itself
//         assertThat(resource.hasDescription()).isFalse();
//         // when
//         final Optional<String> result = subject.getDescription();
//         // then: the ELSE branch is executed
//         assertThat(result).isEmpty();
//         assertThat(result).isEqualTo(Optional.empty());
//     }

    /**
     * Proves that the focal method is idempotent and side effect free:
     * <ul>
     *   <li>two consecutive calls return equal results (both branches),</li>
     *   <li>the delegate is neither mutated nor cached in a stale form,</li>
     *   <li>{@code hasDescription()} drives the branch and {@code getDescription()} is only
     *       touched when it returned true (short circuiting contract),</li>
     *   <li>no shared/static state exists between accessor instances,</li>
     *   <li>the accessor cache is not consulted for a plain string property.</li>
     * </ul>
     */
    @Test
    @DisplayName("Group 3: getDescription() is repeatable, pure and interacts predictably")
    void test_GetDescription_IsRepeatablePureAndPredictable() {
        // --- case 1: two consecutive calls on one accessor (value present) ----------------------
        final StructureDefinition present = mock(StructureDefinition.class);
        when(present.hasDescription()).thenReturn(true);
        when(present.getDescription()).thenReturn(DESCRIPTION_VALUE);
        final StructureDefinitionAccessorR4 presentAccessor = accessorOver(present);
        final Optional<String> firstCall = presentAccessor.getDescription();
        final Optional<String> secondCall = presentAccessor.getDescription();
        assertThat(firstCall).contains(DESCRIPTION_VALUE);
        assertThat(secondCall).isEqualTo(firstCall);
        verify(present, times(2)).hasDescription();
        verify(present, times(2)).getDescription();
        // --- case 2: two consecutive calls on one accessor (value absent) ----------------------
        final StructureDefinition absent = mock(StructureDefinition.class);
        when(absent.hasDescription()).thenReturn(false);
        final StructureDefinitionAccessorR4 absentAccessor = accessorOver(absent);
        assertThat(absentAccessor.getDescription()).isEmpty();
        assertThat(absentAccessor.getDescription()).isEqualTo(Optional.empty());
        verify(absent, times(2)).hasDescription();
        // the element is never read when hasDescription() reported false
        verify(absent, never()).getDescription();
        // --- case 3: the delegate is not mutated and no stale value is cached ------------------
        final StructureDefinition real = new StructureDefinition();
        real.setUrl("http://hl7.org/fhir/StructureDefinition/original");
        real.setDescription("Original text");
        final StructureDefinitionAccessorR4 realAccessor = accessorOver(real);
        assertThat(realAccessor.getDescription()).contains("Original text");
        assertThat(real.hasDescription()).isTrue();
        assertThat(real.getDescription()).isEqualTo("Original text");
        // a further call still resolves the very same value
        assertThat(realAccessor.getDescription()).contains("Original text");
        // --- case 4: no shared/static state between two accessor instances --------------------
        final StructureDefinition withDescription = new StructureDefinition();
        withDescription.setDescription("Present desc");
        final StructureDefinition withoutDescription = new StructureDefinition();
        final Optional<String> firstResult = accessorOver(withDescription).getDescription();
        final Optional<String> secondResult = accessorOver(withoutDescription).getDescription();
        assertThat(firstResult).contains("Present desc");
        assertThat(secondResult).isEmpty();
        assertThat(firstResult).isNotEqualTo(secondResult);
        // --- case 5: the accessor cache is not involved in resolving a plain string ------------
        when(wrapped.hasDescription()).thenReturn(true);
        when(wrapped.getDescription()).thenReturn(DESCRIPTION_VALUE);
        clearInvocations(cache);
        accessor.getDescription();
        verifyNoInteractions(cache);
    }

    /**
     * Documents that the implementation guards against a <em>missing element</em> but NOT against
     * a broken delegate reference or a present-but-valueless element:
     * <ul>
     *   <li>a null delegate is rejected during construction (or fails on first access),</li>
     *   <li>{@code hasDescription() == true} together with {@code getDescription() == null}
     *       leads to {@code Optional.of(null)} and therefore a NullPointerException,</li>
     *   <li>forcibly nulling the private final delegate field via reflection raises an NPE
     *       instead of degrading gracefully to {@code Optional.empty()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Group 4: invalid delegate state raises NullPointerException")
    void test_GetDescription_WithInvalidDelegateState() throws Exception {
        // --- case 1: null delegate handed to the constructor -----------------------------------
        final AtomicReference<StructureDefinitionAccessorR4> constructed = new AtomicReference<>();
        final Throwable constructionFailure = catchThrowable(() -> constructed.set(new StructureDefinitionAccessorR4(mock(IAccessorCache.class), null)));
        if (constructed.get() != null) {
            // the constructor tolerated null: the unconditional dereference happens in the method
            assertThatThrownBy(constructed.get()::getDescription).isInstanceOf(NullPointerException.class);
        } else {
            // the precondition is enforced upfront, getDescription() is never reached
            assertThat(constructionFailure).isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
        }
        // --- case 2: element present but value null -> Optional.of(null) -----------------------
        final StructureDefinition valueless = mock(StructureDefinition.class);
        when(valueless.hasDescription()).thenReturn(true);
        when(valueless.getDescription()).thenReturn(null);
        final StructureDefinitionAccessorR4 valuelessAccessor = accessorOver(valueless);
        assertThatThrownBy(valuelessAccessor::getDescription).isInstanceOf(NullPointerException.class);
        // the TRUE branch was taken and the (null) value was read exactly once before failing
        verify(valueless).hasDescription();
        verify(valueless).getDescription();
        // --- case 3: private final delegate reference nulled out via reflection ----------------
        final StructureDefinition valid = mock(StructureDefinition.class);
        when(valid.hasDescription()).thenReturn(true);
        when(valid.getDescription()).thenReturn(DESCRIPTION_VALUE);
        final StructureDefinitionAccessorR4 injected = accessorOver(valid);
        assertThat(injected.getDescription()).contains(DESCRIPTION_VALUE);
        final Field delegateField = StructureDefinitionAccessorR4.class.getDeclaredField("structureDefinition");
        delegateField.setAccessible(true);
        delegateField.set(injected, null);
        // no null-guard around the delegate: the method does not degrade to Optional.empty()
        assertThatThrownBy(injected::getDescription).isInstanceOf(NullPointerException.class);
    }
}