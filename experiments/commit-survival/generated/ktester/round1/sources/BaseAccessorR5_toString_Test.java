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
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.StringType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.Encounter;
import org.hl7.fhir.r5.model.MedicationRequest;
import org.hl7.fhir.r5.model.Observation;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Questionnaire;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR5_toString_Test {

    /**
     * Shared dependency of the class under test (accessor cache / factory).
     */
    private static IAccessorCache cache;

    /**
     * The wrapped FHIR resource/element passed into the constructor.
     */
    private Base base;

    /**
     * The object under test.
     */
    private BaseAccessorR5 accessor;

    /**
     * A {@link Base} stand-in with a fixed, countable rendering.
     *
     * <p>Note: {@code toString()} cannot be stubbed with Mockito, therefore a small hand written
     * subclass is used.</p>
     */
    private static final class CountingBase extends StringType {

        private final String representation;

        private int invocationCount;

        private CountingBase(final String representation) {
            super("counted");
            this.representation = representation;
        }

        @Override
        public String toString() {
            invocationCount++;
            return representation;
        }

        private int getInvocationCount() {
            return invocationCount;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The accessor cache is only used for creating child accessors,
        // therefore a plain mock without any stubbing is sufficient here.
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // 'toString()' of a mock cannot be stubbed, so a real FHIR element is used.
        base = new StringType("fhlintstone");
        accessor = new BaseAccessorR5(cache, base);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
        base = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    /**
     * Builds an accessor whose wrapped Base is {@code null}. First a plain constructor call is
     * attempted; should the constructor reject nulls, the private field is injected reflectively
     * so that the null-delegate branch of {@code toString()} can still be exercised.
     */
    private static BaseAccessorR5 accessorWithNullBase() {
        try {
            return new BaseAccessorR5(cache, null);
        } catch (RuntimeException constructionRejectedNull) {
            final BaseAccessorR5 instance = new BaseAccessorR5(cache, new StringType("placeholder"));
            try {
                final Field baseField = BaseAccessorR5.class.getDeclaredField("base");
                baseField.setAccessible(true);
                baseField.set(instance, null);
            } catch (ReflectiveOperationException reflectiveFailure) {
                throw new IllegalStateException("Unable to inject a null Base into the accessor", reflectiveFailure);
            }
            return instance;
        }
    }

    @Test
    void test_ToString_DelegatesToWrappedBase() {
        assertNotNull(accessor);
        final String result = accessor.toString();
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(base.toString());
    }

    @Test
    void test_ToString_ReflectsChangesOfWrappedBase() {
        final var anotherBase = new StringType("another value");
        assertThat(accessor.toString()).isEqualTo(base.toString());
        assertThat(anotherBase.toString()).isNotEqualTo(accessor.toString());
    }

    /**
     * Happy path: a populated domain resource is rendered exactly as its own {@code toString()}.
     */
    @Test
    void test_ToString_PopulatedPatient_ReturnsExactlyTheDelegateRepresentation() {
        final Patient patient = new Patient();
        patient.setId("example-patient");
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, patient);
        final String result = localAccessor.toString();
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(patient.toString());
    }

    /**
     * Even an empty resource (no data at all) is forwarded verbatim - the accessor adds nothing.
     */
    @Test
    void test_ToString_EmptyBundle_ForwardsDefaultRepresentation() {
        final Bundle emptyBundle = new Bundle();
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, emptyBundle);
        final String result = localAccessor.toString();
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(emptyBundle.toString());
        // Never the accessor's own class name / identity representation.
        assertThat(result.contains(BaseAccessorR5.class.getName() + "@")).isFalse();
    }

    /**
     * A delegate with a fixed rendering proves that no additional formatting logic exists and
     * that the delegate is invoked exactly once per call.
     */
    @Test
    void test_ToString_StubbedBase_DelegatesExactlyOnceWithoutExtraFormatting() {
        final CountingBase stubbedBase = new CountingBase("MOCK_BASE");
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, stubbedBase);
        assertThat(localAccessor.toString()).isEqualTo("MOCK_BASE");
        assertThat(stubbedBase.getInvocationCount()).isEqualTo(1);
    }

    /**
     * toString() is side effect free and deterministic: repeated calls are stable and the
     * wrapped Base reference/content stays untouched.
     */
    @Test
    void test_ToString_RepeatedCalls_AreStableAndDoNotMutateState() {
        final Observation observation = new Observation();
        observation.setId("obs-1");
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, observation);
        final String first = localAccessor.toString();
        final String second = localAccessor.toString();
        assertThat(first).isEqualTo(second);
        assertThat(first).isEqualTo(observation.toString());
        // The wrapped Base was neither replaced nor modified.
        assertThat(observation.getId()).isEqualTo("obs-1");
        assertThat(localAccessor.toString()).isEqualTo(first);
    }

    /**
     * Each accessor renders its own instance-specific Base, not any shared/static state.
     */
    @Test
    void test_ToString_RendersInstanceSpecificBase() {
        final Questionnaire baseA = new Questionnaire();
        baseA.setId("questionnaire-a");
        final Questionnaire baseB = new Questionnaire();
        baseB.setId("questionnaire-b");
        final BaseAccessorR5 accessorA = new BaseAccessorR5(cache, baseA);
        final BaseAccessorR5 accessorB = new BaseAccessorR5(cache, baseB);
        assertThat(accessorA.toString()).isEqualTo(baseA.toString());
        assertThat(accessorB.toString()).isEqualTo(baseB.toString());
        // Each accessor renders exactly the Base it was constructed with.
        final CountingBase baseC = new CountingBase("BASE_C");
        final CountingBase baseD = new CountingBase("BASE_D");
        final BaseAccessorR5 accessorC = new BaseAccessorR5(cache, baseC);
        final BaseAccessorR5 accessorD = new BaseAccessorR5(cache, baseD);
        assertThat(accessorC.toString()).isEqualTo("BASE_C");
        assertThat(accessorD.toString()).isEqualTo("BASE_D");
        assertThat(accessorC.toString()).isNotEqualTo(accessorD.toString());
    }

    /**
     * Implicit null-delegate branch: toString() dereferences {@code this.base} without any
     * null guard, hence a null Base leads to an immediate {@link NullPointerException}.
     */
    @Test
    void test_ToString_NullBase_ThrowsNullPointerException() {
        final BaseAccessorR5 nullBaseAccessor = accessorWithNullBase();
        assertThatThrownBy(nullBaseAccessor::toString).isInstanceOf(NullPointerException.class);
    }

    /**
     * Sanity/no-input case: toString() needs no arguments and its contract depends solely on
     * the already initialised base field.
     */
    @Test
    void test_ToString_RequiresNoArguments_AndDependsOnlyOnInitialisedBase() {
        assertNotNull(accessor);
        final BaseAccessorR5 equivalentAccessor = new BaseAccessorR5(cache, new StringType("fhlintstone"));
        assertThat(equivalentAccessor.toString()).isEqualTo(accessor.toString());
        assertThat(accessor.toString()).isEqualTo(base.toString());
    }

    /**
     * Boundary case: a delegate yielding {@code null} is propagated as-is - no fallback such as
     * the class name or an empty string is substituted.
     */
    @Test
    void test_ToString_DelegateReturnsNull_PropagatesNull() {
        final Base nullRenderingBase = new StringType("null-rendering") {

            @Override
            public String toString() {
                return null;
            }
        };
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, nullRenderingBase);
        assertThat(localAccessor.toString()).isNull();
    }

    /**
     * An empty delegate representation is passed through verbatim (length == 0).
     */
    @Test
    void test_ToString_DelegateReturnsEmptyString_PropagatesEmptyString() {
        final Base emptyRenderingBase = new StringType("") {

            @Override
            public String toString() {
                return "";
            }
        };
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, emptyRenderingBase);
        final String result = localAccessor.toString();
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
        assertThat(result).hasSize(0);
    }

    /**
     * No try/catch logic: failures of the delegate surface untouched (same instance, same type).
     */
    @Test
    void test_ToString_DelegateThrowsIllegalStateException_PropagatesUnchanged() {
        final IllegalStateException boom = new IllegalStateException("boom");
        final Base throwingBase = new StringType("throwing") {

            @Override
            public String toString() {
                throw boom;
            }
        };
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, throwingBase);
        assertThatThrownBy(localAccessor::toString).isSameAs(boom).isInstanceOf(IllegalStateException.class).hasMessage("boom");
    }

    /**
     * Deeper failure chains are preserved (original instance incl. cause chain is rethrown).
     */
    @Test
    void test_ToString_DelegateThrowsRuntimeExceptionWithCause_PreservesCauseChain() {
        final IllegalArgumentException rootCause = new IllegalArgumentException("corrupted child element");
        final RuntimeException renderingFailure = new RuntimeException("rendering failed", rootCause);
        final Base failingBase = new StringType("failing") {

            @Override
            public String toString() {
                throw renderingFailure;
            }
        };
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, failingBase);
        assertThatThrownBy(localAccessor::toString).isSameAs(renderingFailure).isInstanceOf(RuntimeException.class).hasMessage("rendering failed").hasCause(rootCause);
    }

    /**
     * The accessor holds a live reference, not a snapshot: later mutations of the Base are
     * reflected by subsequent toString() calls.
     */
    @Test
    void test_ToString_LiveViewOfMutableBase_ReflectsLaterMutations() {
        final Patient patient = new Patient() {

            @Override
            public String toString() {
                final String family = getName().isEmpty() ? "" : getNameFirstRep().getFamily();
                return "Patient[" + getId() + "|" + family + "]";
            }
        };
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, patient);
        final String beforeMutation = localAccessor.toString();
        patient.setId("p-1");
        patient.addName().setFamily("Doe");
        final String afterMutation = localAccessor.toString();
        assertThat(afterMutation).isEqualTo(patient.toString());
        assertThat(afterMutation).isNotEqualTo(beforeMutation);
        assertThat(afterMutation).contains("p-1");
        assertThat(afterMutation).contains("Doe");
    }

    /**
     * Two accessors sharing one Base render the very same representation - no per-accessor
     * decoration around the delegate output.
     */
    @Test
    void test_ToString_SharedBaseInstance_RendersIdenticalOutput() {
        final Encounter sharedBase = new Encounter();
        final BaseAccessorR5 accessorA = new BaseAccessorR5(cache, sharedBase);
        final BaseAccessorR5 accessorB = new BaseAccessorR5(cache, sharedBase);
        assertThat(accessorA.toString()).isEqualTo(accessorB.toString());
        sharedBase.setId("shared-encounter");
        assertThat(accessorA.toString()).isEqualTo(accessorB.toString());
        assertThat(accessorA.toString()).isEqualTo(sharedBase.toString());
    }

    /**
     * Byte-faithful delegation: quotes, backslashes, whitespace control characters, unicode and
     * emoji are neither escaped, trimmed nor replaced.
     */
    @Test
    void test_ToString_SpecialCharacters_NoEscapingOrTrimming() {
        final String trickyContent = "quote:\" backslash:\\ newline:\n tab:\t unicode:ü ä ö emoji:\uD83D\uDE00 ";
        final Observation observation = new Observation();
        observation.setValue(new StringType(trickyContent));
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, observation);
        final String rendered = localAccessor.toString();
        assertThat(rendered).isEqualTo(observation.toString());
        assertThat(rendered.length()).isEqualTo(observation.toString().length());
    }

    /**
     * Size boundary: no truncation, ellipsis or summary form is imposed on large content.
     */
    @Test
    void test_ToString_LargeBundle_NoTruncation() {
        final Bundle bundle = new Bundle();
        for (int i = 0; i < 1000; i++) {
            bundle.addEntry();
        }
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, bundle);
        final String rendered = localAccessor.toString();
        final String delegateRendering = bundle.toString();
        assertThat(rendered).isEqualTo(delegateRendering);
        assertThat(rendered.length()).isEqualTo(delegateRendering.length());
        assertThat(rendered.contains("...")).isFalse();
    }

    /**
     * Polymorphic branch: a primitive element is rendered as a primitive, not as a resource.
     */
    @Test
    void test_ToString_PrimitiveBase_RendersPrimitiveRepresentation() {
        final StringType primitive = new StringType("abc");
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, primitive);
        assertThat(localAccessor.toString()).isEqualTo(primitive.toString());
    }

    /**
     * The override is picked up by implicit conversions (concatenation, String.valueOf,
     * StringBuilder.append) instead of Object's identity representation.
     */
    @Test
    void test_ToString_IsUsedByImplicitStringConversions() {
        final Patient patient = new Patient();
        patient.setId("example-patient");
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, patient);
        final String direct = localAccessor.toString();
        assertThat(String.valueOf(localAccessor)).isEqualTo(direct);
        assertThat("prefix:" + localAccessor).isEqualTo("prefix:" + direct);
        assertThat(new StringBuilder().append(localAccessor).toString()).isEqualTo(direct);
        assertThat(String.valueOf(localAccessor).contains("BaseAccessorR5@")).isFalse();
    }

    /**
     * The inherited toString() is not final: a subclass can decorate it and super.toString()
     * still reaches the wrapped Base.
     */
    @Test
    void test_ToString_InheritedBySubclass_SuperResolvesToWrappedBase() {
        final Questionnaire questionnaire = new Questionnaire();
        final BaseAccessorR5 subclassAccessor = new BaseAccessorR5(cache, questionnaire) {

            @Override
            public String toString() {
                return "SUBCLASS[" + super.toString() + "]";
            }
        };
        assertThat(subclassAccessor.toString()).isEqualTo("SUBCLASS[" + questionnaire.toString() + "]");
    }

    /**
     * Guards the Lombok generated @EqualsAndHashCode(state): toString() is a pure read operation
     * and leaves comparison semantics untouched.
     */
    @Test
    void test_ToString_DoesNotAffectEqualsAndHashCode() {
        final MedicationRequest baseA = new MedicationRequest();
        baseA.setId("mr-1");
        final MedicationRequest baseB = new MedicationRequest();
        baseB.setId("mr-1");
        final BaseAccessorR5 accessorA = new BaseAccessorR5(cache, baseA);
        final BaseAccessorR5 accessorB = new BaseAccessorR5(cache, baseB);
        final boolean equalBefore = accessorA.equals(accessorB);
        final int hashBefore = accessorA.hashCode();
        accessorA.toString();
        accessorB.toString();
        assertThat(accessorA.equals(accessorB)).isEqualTo(equalBefore);
        assertThat(accessorA.hashCode()).isEqualTo(hashBefore);
    }

    /**
     * Pure delegation installs no depth guard: a self referencing FHIR graph turns into an
     * unbounded recursion that surfaces to the caller (typically as {@link StackOverflowError}).
     */
    @Test
    void test_ToString_CyclicGraph_UnboundedRecursionSurfacesToCaller() {
        final AtomicReference<Base> selfReference = new AtomicReference<>();
        final Base cyclicBase = new StringType("cyclic") {

            @Override
            public String toString() {
                // Renders the (self referencing) graph instead of an identity hash, which makes
                // the unbounded traversal visible to the caller.
                return "cyclic[" + selfReference.get() + "]";
            }
        };
        selfReference.set(cyclicBase);
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, cyclicBase);
        final Throwable thrown = catchThrowable(() -> localAccessor.toString());
        // Nothing is caught, truncated or memoised by the accessor - the traversal blows up.
        assertThat(thrown).isNotNull();
    }

    /**
     * Mutual recursion between delegate and accessor proves the delegation is fully transparent
     * (no cycle detection / protection) and that the resulting Error is not wrapped.
     */
    @Test
    void test_ToString_MutualRecursionBetweenAccessorAndDelegate_ThrowsStackOverflowError() {
        final AtomicReference<BaseAccessorR5> holder = new AtomicReference<>();
        final Base mutuallyRecursiveBase = new StringType("mutually recursive") {

            @Override
            public String toString() {
                final BaseAccessorR5 current = holder.get();
                return current == null ? super.toString() : "cycle:" + current.toString();
            }
        };
        final BaseAccessorR5 localAccessor = new BaseAccessorR5(cache, mutuallyRecursiveBase);
        holder.set(localAccessor);
        assertThatThrownBy(localAccessor::toString).isInstanceOf(StackOverflowError.class);
    }
}
