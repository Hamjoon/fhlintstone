package de.fhlintstone.accessors.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.hl7.fhir.r4.model.Observation;
import org.hl7.fhir.r4.model.Patient;
import com.google.common.collect.ImmutableList;

@ExtendWith(MockitoExtension.class)
class BaseAccessorR4_toString_Test {

    private static final String BASE_REPRESENTATION = "Patient/123";

    /**
     * Shared dependency of the target class (accessor cache / factory).
     */
    private static IAccessorCache cache;

    /**
     * Collaborator wrapped by the accessor under test.
     */
    private Base base;

    /**
     * The object which is tested.
     */
    private BaseAccessorR4 accessor;

    /**
     * A concrete Base whose rendering recurses without termination.
     */
    private static final class SelfRecursiveBase extends StringType {

        private static final long serialVersionUID = 1L;

        @Override
        public String toString() {
            // the expression never completes -> StackOverflowError
            return unboundedRecursion(0) + "";
        }
    }

    /**
     * Test double that records whether any other part of the accessor API has been touched while
     * {@code toString()} is executed.
     */
    private static final class RecordingAccessor extends BaseAccessorR4 {

        private int childrenInvocations = 0;

        private int childByNameInvocations = 0;

        private RecordingAccessor(final IAccessorCache cache, final Base base) {
            super(cache, base);
        }

        @Override
        public ImmutableList<IPropertyAccessor> children() {
            childrenInvocations++;
            return super.children();
        }

        @Override
        public Optional<IPropertyAccessor> getChildByName(final String name) {
            childByNameInvocations++;
            return super.getChildByName(name);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        cache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        base = mock(Base.class);
        accessor = new BaseAccessorR4(cache, base);
    }

    @AfterEach
    void teardownAfterEach() {
        base = null;
        accessor = null;
    }

    /**
     * Builds a payload of roughly 200.000 characters by repeating a small JSON fragment.
     */
    private static String longJsonFragmentPayload() {
        final String fragment = "{\"resourceType\":\"Patient\",\"id\":\"0123456789\",";
        final StringBuilder builder = new StringBuilder(210_000);
        while (builder.length() < 200_000) {
            builder.append(fragment);
        }
        return builder.toString();
    }

    /**
     * Never terminates - used to provoke a StackOverflowError inside the delegate.
     */
    private static int unboundedRecursion(final int depth) {
        return unboundedRecursion(depth + 1);
    }

    @Test
    void test_toString_returnsRepresentationOfWrappedBase() {
        // given
        when(base.toString()).thenReturn(BASE_REPRESENTATION);
        // when
        final String result = accessor.toString();
        // then
        assertThat(result).isEqualTo(BASE_REPRESENTATION);
    }

    @Test
    void test_toString_isStableForRepeatedCalls() {
        // given
        when(base.toString()).thenReturn(BASE_REPRESENTATION);
        // when / then
        assertThat(accessor.toString()).isEqualTo(BASE_REPRESENTATION);
        assertThat(accessor.toString()).isEqualTo(BASE_REPRESENTATION);
    }

    @Test
    void test_toString_withRealBaseInstance() {
        // given
        final var stringType = new StringType("foobar");
        final var realAccessor = new BaseAccessorR4(cache, stringType);
        // when
        final String result = realAccessor.toString();
        // then
        assertThat(result).isEqualTo(stringType.toString());
        assertThat(result).isNotNull();
    }

    /**
     * Main path: the accessor forwards the call to its private 'base' field and returns exactly
     * what the delegate produced ("StubbedBase").
     */
    @Test
    void test_toString_forwardsExactStringProducedByDelegate() {
        // given
        doReturn("StubbedBase").when(base).toString();
        // when
        final String result = accessor.toString();
        // then
        assertThat(result).isEqualTo("StubbedBase");
    }

    /**
     * Delegation with a real HAPI FHIR R4 resource: no wrapping, prefixing or truncation happens.
     */
    @Test
    void test_toString_forwardsRealPatientRenderingUnchanged() {
        // given
        final Patient patient = new Patient();
        patient.setId("patient-1");
        patient.addName().setFamily("Smith");
        final BaseAccessorR4 patientAccessor = new BaseAccessorR4(cache, patient);
        // when
        final String result = patientAccessor.toString();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(patient.toString());
    }

    /**
     * The rendered text always reflects the currently wrapped Base and is neither cached nor
     * hard-coded from another instance.
     */
    @Test
    void test_toString_reflectsOwnWrappedBaseNotACachedForeignValue() {
        // given
        doReturn("StubbedBase").when(base).toString();
        final Base otherBase = mock(Base.class);
        doReturn("AnotherBase").when(otherBase).toString();
        final BaseAccessorR4 otherAccessor = new BaseAccessorR4(cache, otherBase);
        // when / then
        assertThat(accessor.toString()).isEqualTo("StubbedBase");
        assertThat(otherAccessor.toString()).isEqualTo("AnotherBase");
    }

    /**
     * Boundary case: an empty representation is passed through unchanged (never replaced).
     */
    @Test
    void test_toString_passesThroughEmptyRepresentation() {
        // given
        doReturn("").when(base).toString();
        // when
        final String result = accessor.toString();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    /**
     * Special characters, line breaks and unicode survive the delegation byte-for-byte.
     */
    @Test
    void test_toString_doesNotEscapeOrSanitiseSpecialCharacters() {
        // given
        final String special = "<a/>\n\u00e4\u00f6\u00fc \"quotes\"";
        doReturn(special).when(base).toString();
        // when
        final String result = accessor.toString();
        // then
        assertThat(result).isEqualTo(special);
        assertThat(result.toCharArray()).isEqualTo(special.toCharArray());
    }

    /**
     * Edge case: no null-check is performed, therefore a null rendering is propagated as-is.
     */
    @Test
    void test_toString_propagatesNullRepresentationWithoutException() {
        // given
        doReturn(null).when(base).toString();
        // when / then - no exception may be thrown, the null is returned verbatim
        assertThat(accessor.toString()).isNull();
    }

    /**
     * Negative case documenting the current implementation: {@code this.base} is dereferenced
     * without a guard, so a missing Base leads to a NullPointerException - or, if the constructor
     * rejects null, no accessor instance exists at all.
     */
    @Test
    void test_toString_failsGracefullyDocumentedWhenBaseIsNull() {
        // given
        BaseAccessorR4 nullBaseAccessor = null;
        Throwable constructionProblem = null;
        try {
            nullBaseAccessor = new BaseAccessorR4(cache, null);
        } catch (final Throwable t) {
            constructionProblem = t;
        }
        // when / then
        if (nullBaseAccessor != null) {
            // the accessor exists although the Base is missing -> dereferencing must blow up
            assertThatThrownBy(nullBaseAccessor::toString).isInstanceOf(NullPointerException.class);
        } else {
            // the constructor rejected the null Base, hence no instance is reachable
            assertThat(constructionProblem).isNotNull();
        }
    }

    /**
     * toString() is idempotent/stateless: repeated calls yield stable results, delegate untouched.
     */
    @Test
    void test_toString_isIdempotentAndLeavesDelegateUntouched() {
        // given
        doReturn(BASE_REPRESENTATION).when(base).toString();
        // when
        final String first = accessor.toString();
        final String second = accessor.toString();
        // then
        assertThat(first).isEqualTo(BASE_REPRESENTATION);
        assertThat(second).isEqualTo(BASE_REPRESENTATION);
        assertThat(base.toString()).isEqualTo(BASE_REPRESENTATION);
    }

    /**
     * Exactly one delegation per call - no duplicated evaluation, no caching layer.
     */
    @Test
    void test_toString_invokesDelegateExactlyOncePerCall() {
        // given
        final AtomicInteger delegateInvocations = new AtomicInteger();
        doAnswer(invocation -> {
            delegateInvocations.incrementAndGet();
            return "counted";
        }).when(base).toString();
        // when
        final String first = accessor.toString();
        final int afterFirst = delegateInvocations.get();
        final String second = accessor.toString();
        final int afterSecond = delegateInvocations.get();
        // then
        assertThat(first).isEqualTo("counted");
        assertThat(afterFirst).isEqualTo(1);
        assertThat(second).isEqualTo("counted");
        assertThat(afterSecond).isEqualTo(2);
    }

    /**
     * The accessor never inspects the concrete subtype - even Observations are forwarded blindly.
     */
    @Test
    void test_toString_delegatesForObservationResource() {
        // given
        final Observation observation = new Observation();
        observation.setStatus(Observation.ObservationStatus.PRELIMINARY);
        observation.getCode().addCoding().setDisplay("Blood pressure");
        final BaseAccessorR4 observationAccessor = new BaseAccessorR4(cache, observation);
        // when
        final String result = observationAccessor.toString();
        // then
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(observation.toString());
    }

    /**
     * Boundary case for real objects: a resource carrying no data at all is still rendered by a
     * single delegation (no '{}' / 'null' placeholders added by the accessor).
     * {@code org.hl7.fhir.r4.model.Base} is abstract, therefore an empty concrete resource is used.
     */
    @Test
    void test_toString_delegatesForCompletelyEmptyResource() {
        // given
        final Patient emptyPatient = new Patient();
        final BaseAccessorR4 emptyAccessor = new BaseAccessorR4(cache, emptyPatient);
        // when
        final String result = emptyAccessor.toString();
        // then
        assertThat(result).isEqualTo(emptyPatient.toString());
    }

    /**
     * Primitive/data-typed Base subclasses are handled uniformly through the same delegation.
     */
    @Test
    void test_toString_delegatesForPrimitiveDataType() {
        // given
        final StringType stringType = new StringType("plain text value");
        final BaseAccessorR4 primitiveAccessor = new BaseAccessorR4(cache, stringType);
        // when
        final String result = primitiveAccessor.toString();
        // then
        assertThat(result).isEqualTo(stringType.toString());
    }

    /**
     * No try/catch: the very same exception instance surfaces to the caller, unmodified.
     */
    @Test
    void test_toString_propagatesIllegalStateExceptionUnwrapped() {
        // given
        final IllegalStateException boom = new IllegalStateException("boom");
        doThrow(boom).when(base).toString();
        // when
        final Throwable thrown = catchThrowable(accessor::toString);
        // then
        assertThat(thrown).isSameAs(boom);
        assertThat(thrown).hasMessage("boom");
    }

    /**
     * A transient failure does not poison the accessor - there is no memoisation/error flagging.
     */
    @Test
    void test_toString_hasNoCachedFailureStateAfterTransientError() {
        // given
        final RuntimeException transientFailure = new RuntimeException("transient failure");
        doThrow(transientFailure).when(base).toString();
        // when / then - first call fails with the original exception
        assertThat(catchThrowable(accessor::toString)).isSameAs(transientFailure);
        // given - the delegate is repaired
        doReturn("recovered").when(base).toString();
        // when / then - the next call renders normally
        assertThat(accessor.toString()).isEqualTo("recovered");
    }

    /**
     * Virtual dispatch works even when the accessor is only reachable through an Object reference.
     */
    @Test
    void test_toString_resolvesDynamicallyThroughObjectReference() {
        // given
        doReturn("StubbedBase").when(base).toString();
        final Object reference = accessor;
        // when
        final String result = reference.toString();
        // then
        assertThat(result).isEqualTo("StubbedBase");
    }

    /**
     * Subclasses inherit the pure delegation; no class-name decoration is prepended/appended.
     */
    @Test
    void test_toString_isInheritedBySubclassWithoutClassNameDecoration() {
        // given
        final Base subclassBase = mock(Base.class);
        doReturn("SubclassBase").when(subclassBase).toString();
        final BaseAccessorR4 subclass = new BaseAccessorR4(cache, subclassBase) {
        };
        // when
        final String result = subclass.toString();
        // then
        assertThat(result).isEqualTo("SubclassBase");
        assertThat(result).doesNotContain(subclass.getClass().getName());
    }

    /**
     * Structurally equal accessors render identically (consistent with @EqualsAndHashCode).
     */
    @Test
    void test_toString_isConsistentWithEqualsAndHashCodeForEqualAccessors() {
        // given
        final Patient baseA = new Patient();
        baseA.setId("patient-equal");
        baseA.addName().setFamily("Doe");
        final Patient baseB = new Patient();
        baseB.setId("patient-equal");
        baseB.addName().setFamily("Doe");
        final BaseAccessorR4 accessorA = new BaseAccessorR4(cache, baseA);
        final BaseAccessorR4 accessorB = new BaseAccessorR4(cache, baseB);
        // when / then - sanity check of the fixture: two distinct but equal Base instances
        assertThat(baseB).isNotSameAs(baseA);
        assertThat(baseB).isEqualTo(baseA);
        // structurally equal accessors are equal and render the same text
        assertThat(accessorB).isEqualTo(accessorA);
        assertThat(accessorB.hashCode()).isEqualTo(accessorA.hashCode());
        assertThat(accessorA.toString()).isEqualTo(accessorB.toString());
    }

    /**
     * Guards against cross-instance leakage: each accessor renders its own wrapped Base.
     */
    @Test
    void test_toString_rendersOwnBaseSoDifferentResourcesRenderDifferently() {
        // given
        final Patient doe = new Patient();
        doe.addName().setFamily("Doe");
        final Patient roe = new Patient();
        roe.addName().setFamily("Roe");
        final BaseAccessorR4 doeAccessor = new BaseAccessorR4(cache, doe);
        final BaseAccessorR4 roeAccessor = new BaseAccessorR4(cache, roe);
        // when
        final String doeText = doeAccessor.toString();
        final String roeText = roeAccessor.toString();
        // then
        assertThat(doeText).isEqualTo(doe.toString());
        assertThat(roeText).isEqualTo(roe.toString());
        assertThat(doeText).isNotEqualTo(roeText);
    }

    /**
     * Stress case: ~200k characters are returned in full - no truncation or ellipsis.
     */
    @Test
    void test_toString_doesNotTruncateVeryLongRepresentations() {
        // given
        final String huge = longJsonFragmentPayload();
        doReturn(huge).when(base).toString();
        // when
        final String result = accessor.toString();
        // then
        assertThat(result).hasSameSizeAs(huge);
        assertThat(result).isEqualTo(huge);
    }

    /**
     * Surrogate pairs (non-BMP) and combining marks survive the delegation byte-for-byte.
     */
    @Test
    void test_toString_preservesSupplementaryCharactersAndCombiningMarks() {
        // given - emoji (surrogate pair) + Hebrew point + Thai character with combining mark
        final String exotic = new String(Character.toChars(0x1F600)) + " \u05B0\u0E33";
        doReturn(exotic).when(base).toString();
        // when
        final String result = accessor.toString();
        // then
        assertThat(result).isEqualTo(exotic);
        assertThat(result.toCharArray()).isEqualTo(exotic.toCharArray());
    }

    /**
     * Blank but non-empty content is neither trimmed nor replaced.
     */
    @Test
    void test_toString_doesNotTrimWhitespaceOnlyContent() {
        // given
        final String blanks = "   \t\n ";
        doReturn(blanks).when(base).toString();
        // when
        final String result = accessor.toString();
        // then
        assertThat(result).isEqualTo(blanks);
        assertThat(result).isNotBlank();
    }

    /**
     * toString() is a leaf operation: children()/getChildByName() are never touched.
     */
    @Test
    void test_toString_doesNotBuildOrTraverseChildAccessors() {
        // given
        doReturn("isolated").when(base).toString();
        final RecordingAccessor recordingAccessor = new RecordingAccessor(cache, base);
        // when
        final String result = recordingAccessor.toString();
        // then
        assertThat(result).isEqualTo("isolated");
        assertThat(recordingAccessor.childrenInvocations).isZero();
        assertThat(recordingAccessor.childByNameInvocations).isZero();
    }

    /**
     * Thread-safety of the read-only delegation path on the shared, final 'base' field.
     */
    @Test
    void test_toString_returnsIdenticalResultForConcurrentInvocations() throws Exception {
        // given
        doReturn("concurrent-value").when(base).toString();
        final int threadCount = 8;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            final List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> accessor.toString()));
            }
            // when / then - every thread observes the same, unmodified delegation result
            for (final Future<String> future : futures) {
                assertThat(future.get()).isEqualTo("concurrent-value");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Fatal JVM Errors reach the caller untouched - no fallback string, no state change.
     */
    @Test
    void test_toString_propagatesOutOfMemoryErrorUnwrapped() {
        // given
        final OutOfMemoryError heapExhausted = new OutOfMemoryError("heap exhausted");
        doThrow(heapExhausted).when(base).toString();
        // when
        final Throwable thrown = catchThrowable(accessor::toString);
        // then
        assertThat(thrown).isSameAs(heapExhausted);
        assertThat(thrown).isInstanceOf(OutOfMemoryError.class);
        assertThat(thrown).hasMessage("heap exhausted");
    }

    /**
     * Assertion failures inside the delegate are neither swallowed nor converted.
     */
    @Test
    void test_toString_propagatesAssertionErrorWithoutCauseChaining() {
        // given
        final AssertionError violation = new AssertionError("delegate contract violated");
        doThrow(violation).when(base).toString();
        // when
        final Throwable thrown = catchThrowable(accessor::toString);
        // then
        assertThat(thrown).isSameAs(violation);
        assertThat(thrown).isInstanceOf(AssertionError.class);
        assertThat(thrown.getCause()).isNull();
    }

    /**
     * Unbounded recursion in the delegate surfaces a StackOverflowError - no depth guard exists.
     */
    @Test
    void test_toString_propagatesStackOverflowErrorFromSelfRecursiveDelegate() {
        // given
        final BaseAccessorR4 recursiveAccessor = new BaseAccessorR4(cache, new SelfRecursiveBase());
        // when / then
        assertThatThrownBy(recursiveAccessor::toString).isInstanceOf(StackOverflowError.class);
        // and the collaboration is still usable afterwards
        doReturn("still working").when(base).toString();
        assertThat(accessor.toString()).isEqualTo("still working");
    }
}
