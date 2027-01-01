package de.fhlintstone.accessors.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import de.fhlintstone.accessors.IAccessorCache;
import org.hl7.fhir.r4b.model.ElementDefinition;
import static org.assertj.core.api.Assertions.catchThrowable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class ElementDefinitionAccessorR4B_getId_Test {

    private static IAccessorCache sharedCache;

    @Mock
    private ElementDefinition wrapped;

    @Mock
    private IAccessorCache cache;

    private ElementDefinitionAccessorR4B accessor;

    @BeforeAll
    static void setupBeforeAll() {
        // Shared resources for all test cases of this class.
        sharedCache = mock(IAccessorCache.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // The wrapped FHIR object and the accessor under test are created fresh
        // for every single test case.
        accessor = new ElementDefinitionAccessorR4B(cache, wrapped);
    }

    @AfterEach
    void teardownAfterEach() {
        accessor = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    /**
     * Builds a real HAPI R4B ElementDefinition whose id is set to the given value.
     */
    private static ElementDefinition definitionWithId(String id) {
        ElementDefinition definition = new ElementDefinition();
        definition.setId(id);
        return definition;
    }

    /**
     * Re-binds the accessor to a freshly created (real or mocked) ElementDefinition.
     */
    private ElementDefinitionAccessorR4B accessorFor(ElementDefinition elementDefinition) {
        return new ElementDefinitionAccessorR4B(cache, elementDefinition);
    }

    /**
     * Barrier helper that converts the checked exceptions into unchecked ones.
     */
    private static void await(CyclicBarrier barrier)throws Exception {
        try {
            barrier.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (BrokenBarrierException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void test_GetId_WithoutValue() {
        when(wrapped.hasId()).thenReturn(false);
        final Optional<String> result = accessor.getId();
        assertThat(result).isEmpty();
        verify(wrapped).hasId();
        verify(wrapped, never()).getId();
    }

    @Test
    void test_GetId_WithValue() {
        when(wrapped.hasId()).thenReturn(true);
        when(wrapped.getId()).thenReturn("Lorem ipsum");
        final Optional<String> result = accessor.getId();
        assertThat(result).contains("Lorem ipsum");
        verify(wrapped).hasId();
        verify(wrapped).getId();
    }

    @Test
    void test_GetId_ReturnsPresentOptional_WhenWrappedDefinitionCarriesAnId() {
        // Case 1: typical FHIR R4B element id ('true' branch)
        ElementDefinition typical = definitionWithId("Patient.name");
        Optional<String> typicalResult = accessorFor(typical).getId();
        assertThat(typicalResult).isPresent();
        assertThat(typicalResult.get()).isEqualTo("Patient.name");
        // Case 2: boundary - HAPI's hasId() is a pure null-check, therefore an explicitly set
        //         empty string still takes the 'true' branch and is returned verbatim.
        ElementDefinition emptyId = definitionWithId("");
        Optional<String> emptyIdResult = accessorFor(emptyId).getId();
        assertThat(emptyIdResult).isPresent();
        assertThat(emptyIdResult.get()).isEmpty();
        // Case 3: id containing FHIR specific characters (brackets, colon, slice name)
        String specialId = "Observation.value[x]:valueString";
        assertThat(accessorFor(definitionWithId(specialId)).getId()).contains(specialId);
        // Case 4: repeated invocation is idempotent and does not touch the wrapped model
        ElementDefinition repeatable = definitionWithId("Patient.name");
        ElementDefinitionAccessorR4B repeatableAccessor = accessorFor(repeatable);
        Optional<String> first = repeatableAccessor.getId();
        Optional<String> second = repeatableAccessor.getId();
        assertThat(first).isEqualTo(second);
        assertThat(first).contains("Patient.name");
        assertThat(repeatable.getId()).isEqualTo("Patient.name");
    }

    @Test
    void test_GetId_ReturnsEmptyOptional_WhenWrappedDefinitionHasNoId() {
        // Case 1: freshly created definition, id never set ('else' branch)
        ElementDefinition fresh = new ElementDefinition();
        Optional<String> result = accessorFor(fresh).getId();
        assertThat(result).isEmpty();
        assertThat(result.isPresent()).isFalse();
        assertThat(result.orElse(null)).isNull();
        // Case 2: explicit setId(null) is treated exactly like an unset id
        ElementDefinition explicitNull = new ElementDefinition();
        explicitNull.setId(null);
        assertThat(accessorFor(explicitNull).getId()).isEmpty();
        // Case 3: unrelated properties do not influence the branch selection
        ElementDefinition otherProperties = new ElementDefinition();
        otherProperties.setPath("Patient.name");
        otherProperties.setMax("1");
        otherProperties.setShort("short");
        otherProperties.setDefinition("definition");
        assertThat(accessorFor(otherProperties).getId()).isEmpty();
        // Case 4: repeated invocation stays empty and never throws
        ElementDefinitionAccessorR4B idlessAccessor = accessorFor(new ElementDefinition());
        assertThat(catchThrowable(idlessAccessor::getId)).doesNotThrowAnyException();
        assertThat(idlessAccessor.getId()).isEmpty();
        assertThat(idlessAccessor.getId()).isEmpty();
    }

    @Test
    void test_GetId_NeverReturnsNull_AndReflectsTheCurrentStateOfTheWrappedModel() {
        ElementDefinition definition = definitionWithId("Group.repeat.element");
        ElementDefinitionAccessorR4B contractAccessor = accessorFor(definition);
        // Contract: the wrapper itself is never null and mirrors the raw getter
        Optional<String> result = contractAccessor.getId();
        assertThat(result).isNotNull();
        assertThat(result.get()).isEqualTo(definition.getId());
        // State coupling: the accessor stores a reference, not a copy
        definition.setId("B");
        assertThat(contractAccessor.getId()).contains("B");
    }

    @Test
    void test_GetId_PreservesWhitespaceAndLiteralValuesVerbatim() {
        // Case 1: whitespace-only id is non-null => 'true' branch, no trimming applied
        String whitespace = "   ";
        Optional<String> whitespaceResult = accessorFor(definitionWithId(whitespace)).getId();
        assertThat(whitespaceResult).isPresent();
        assertThat(whitespaceResult.get()).isEqualTo(whitespace);
        assertThat(whitespaceResult.get().trim()).isEmpty();
        // Case 2: leading/trailing blanks around a syntactically valid id survive unchanged
        assertThat(accessorFor(definitionWithId(" Patient.id ")).getId()).contains(" Patient.id ");
        // Case 3: the four character literal 'null' is a legitimate non-null value
        assertThat(accessorFor(definitionWithId("null")).getId()).contains("null");
        // Case 4: embedded control characters are neither stripped nor escaped
        String controlChars = "Patient.name\t\n";
        assertThat(accessorFor(definitionWithId(controlChars)).getId()).contains(controlChars);
    }

    @Test
    void test_GetId_HandlesUnicodeLargePayloadsAndMarkupSensitiveCharacters() {
        // Case 1: non-ASCII / multi-byte characters are passed through without conversion
        String unicode = "Patient.n\u00e4me-\u00fcnic\u00f8de-\u6f22\u5b57";
        Optional<String> unicodeResult = accessorFor(definitionWithId(unicode)).getId();
        assertThat(unicodeResult).contains(unicode);
        assertThat(unicodeResult.get()).isEqualTo(unicode);
        assertThat(unicodeResult.get().length()).isEqualTo(unicode.length());
        assertThat(unicodeResult.get().codePointCount(0, unicodeResult.get().length())).isEqualTo(unicode.codePointCount(0, unicode.length()));
        // Case 2: size boundary - a 100'000 character id is returned intact (no truncation)
        char[] buffer = new char[100_000];
        Arrays.fill(buffer, 'a');
        String hugeId = new String(buffer);
        Optional<String> hugeResult = accessorFor(definitionWithId(hugeId)).getId();
        assertThat(hugeResult).contains(hugeId);
        assertThat(hugeResult.get()).hasSize(100_000);
        // Case 3: markup / serialization sensitive characters are not escaped or filtered
        String reserved = "&<>\"'\\\\";
        assertThat(accessorFor(definitionWithId(reserved)).getId()).contains(reserved);
    }

    @Test
    void test_GetId_FollowsStateTransitionsOfTheSharedElementDefinition() {
        // Case 1: present -> absent transition flips the accessor onto the 'else' branch
        ElementDefinition clearing = definitionWithId("Observation.code");
        ElementDefinitionAccessorR4B clearingAccessor = accessorFor(clearing);
        assertThat(clearingAccessor.getId()).contains("Observation.code");
        clearing.setId(null);
        assertThat(clearingAccessor.getId()).isEmpty();
        // Case 2: replacing a real id with an empty string keeps the 'true' branch
        ElementDefinition toEmpty = definitionWithId("Observation.code");
        ElementDefinitionAccessorR4B toEmptyAccessor = accessorFor(toEmpty);
        assertThat(toEmptyAccessor.getId()).contains("Observation.code");
        toEmpty.setId("");
        Optional<String> emptied = toEmptyAccessor.getId();
        assertThat(emptied).isPresent();
        assertThat(emptied.get()).isEmpty();
        // Case 3: redundant re-assignment with an equal value is observationally neutral
        ElementDefinition same = definitionWithId("Same.value");
        ElementDefinitionAccessorR4B sameAccessor = accessorFor(same);
        Optional<String> before = sameAccessor.getId();
        same.setId("Same.value");
        Optional<String> after = sameAccessor.getId();
        assertThat(before).isEqualTo(after).contains("Same.value");
        // Case 4: a detached/duplicated instance (here: a fresh instance carrying no id) does
        //         not influence the accessor, which stays bound to its original model
        ElementDefinition original = definitionWithId("X.y");
        ElementDefinitionAccessorR4B originalAccessor = accessorFor(original);
        ElementDefinition detached = new ElementDefinition();
        detached.setId(null);
        assertThat(detached.getId()).isNull();
        assertThat(originalAccessor.getId()).contains("X.y");
    }

//     @Test
//     void test_GetId_IsNullSafe_ForMissingOrCorruptedIds() {
//         // Case 1: a mis-constructed accessor (null model) fails fast - either at construction
//         //         time (if the superclass validates) or lazily at the getId() dereference.
//         ElementDefinitionAccessorR4B nullModelAccessor = null;
//         Throwable constructionFailure = catchThrowable(() -> nullModelAccessor = new ElementDefinitionAccessorR4B(cache, null));
//         if (constructionFailure != null) {
//             assertThat(constructionFailure).isInstanceOf(NullPointerException.class);
//         } else {
//             assertThat(catchThrowable(nullModelAccessor::getId)).isInstanceOf(NullPointerException.class);
//         }
//         // Case 2: externally corrupted state - a previously set id is cleared afterwards.
//         //         The hasId() guard prevents Optional.of(null) from ever escaping.
//         ElementDefinition corrupted = definitionWithId("Some.path");
//         corrupted.setId(null);
//         ElementDefinitionAccessorR4B corruptedAccessor = accessorFor(corrupted);
//         assertThat(catchThrowable(corruptedAccessor::getId)).doesNotThrowAnyException();
//         assertThat(corruptedAccessor.getId()).isEmpty();
//         // Case 3: downstream consumers can chain functional operations safely
//         Optional<String> filteredOut = accessorFor(definitionWithId("patient")).getId().map(String::toUpperCase).filter(s -> s.startsWith("P"));
//         assertThat(filteredOut).isEmpty();
//         assertThat(filteredOut.orElse("<none>")).isEqualTo("<none>");
//         String kept = accessorFor(definitionWithId("Patient.name")).getId().map(String::toUpperCase).filter(s -> s.startsWith("P")).orElse("<none>");
//         assertThat(kept).isEqualTo("PATIENT");
//         String idlessChain = accessorFor(new ElementDefinition()).getId().map(String::toUpperCase).filter(s -> s.startsWith("P")).orElse("<none>");
//         assertThat(idlessChain).isEqualTo("<none>");
//     }

    @Test
    void test_GetId_CollaboratesWithTheHapiModelExactlyOnceAndNeverMutatesIt() {
        // Case 1: hasId() -> true, getId() -> value; guard consulted once, no write-back
        ElementDefinition presentMock = mock(ElementDefinition.class);
        when(presentMock.hasId()).thenReturn(true);
        when(presentMock.getId()).thenReturn("Questionnaire.item.text");
        ElementDefinitionAccessorR4B presentAccessor = accessorFor(presentMock);
        assertThat(presentAccessor.getId()).contains("Questionnaire.item.text");
        verify(presentMock).hasId();
        verify(presentMock).getId();
        verify(presentMock, never()).setId(anyString());
        // Case 2: hasId() -> false short-circuits the raw getter completely
        ElementDefinition absentMock = mock(ElementDefinition.class);
        when(absentMock.hasId()).thenReturn(false);
        lenient().when(absentMock.getId()).thenReturn("should-not-be-read");
        ElementDefinitionAccessorR4B absentAccessor = accessorFor(absentMock);
        assertThat(absentAccessor.getId()).isEmpty();
        verify(absentMock).hasId();
        verify(absentMock, never()).getId();
        // Case 3: contract-violating stub (hasId() true but getId() null) documents that the
        //         accessor trusts the model: Optional.of(null) raises a NullPointerException.
        ElementDefinition brokenContract = mock(ElementDefinition.class);
        when(brokenContract.hasId()).thenReturn(true);
        when(brokenContract.getId()).thenReturn(null);
        ElementDefinitionAccessorR4B brokenAccessor = accessorFor(brokenContract);
        assertThat(catchThrowable(brokenAccessor::getId)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void test_GetId_AgreesWithTheValueObjectContractOfTheAccessor() {
        ElementDefinition definitionA = definitionWithId("ElementDefinition.id");
        ElementDefinition definitionB = definitionWithId("ElementDefinition.id");
        ElementDefinitionAccessorR4B accessorA = accessorFor(definitionA);
        ElementDefinitionAccessorR4B accessorB = accessorFor(definitionB);
        // Both views over equivalent definitions agree on the exposed id
        assertThat(accessorA.getId()).contains("ElementDefinition.id");
        assertThat(accessorA.getId()).isEqualTo(accessorB.getId());
        // Reflexivity and a stable hash code are the baseline of the value-object contract
        assertThat(accessorA).isEqualTo(accessorA);
        assertThat(accessorA.hashCode()).isEqualTo(accessorA.hashCode());
        // Differing ids are surfaced faithfully (structural equality itself is delegated to
        // the superclass / HAPI model semantics and is therefore not asserted here)
        ElementDefinitionAccessorR4B accessorC = accessorFor(definitionWithId("A.b"));
        ElementDefinitionAccessorR4B accessorD = accessorFor(definitionWithId("A.c"));
        assertThat(accessorC.getId()).contains("A.b");
        assertThat(accessorD.getId()).contains("A.c");
        assertThat(accessorC.getId()).isNotEqualTo(accessorD.getId());
        // Equality against a foreign type fails cleanly and leaves the accessor untouched
        Object foreign = new Object();
        assertThat(accessorA.equals(foreign)).isFalse();
        assertThat(accessorA.getId()).contains("ElementDefinition.id");
    }

    @Test
    void test_GetId_IsStableUnderConcurrentAccessAndHeavyRepetition() throws Exception {
        // ---------------------------------------------------------------------------
        // Case 1: N parallel readers on one accessor with a fixed id
        // ---------------------------------------------------------------------------
        final ElementDefinition shared = definitionWithId("Concurrent.element");
        final ElementDefinitionAccessorR4B concurrentAccessor = accessorFor(shared);
        final int readerCount = 8;
        final int readsPerReader = 5_000;
        ExecutorService executor = Executors.newFixedThreadPool(readerCount);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<List<Optional<String>>>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < readerCount; i++) {
                futures.add(executor.submit(() -> {
                    startGate.await();
                    List<Optional<String>> observed = new ArrayList<>(readsPerReader);
                    for (int r = 0; r < readsPerReader; r++) {
                        observed.add(concurrentAccessor.getId());
                    }
                    return observed;
                }));
            }
            startGate.countDown();
            for (Future<List<Optional<String>>> future : futures) {
                for (Optional<String> observed : future.get(30, TimeUnit.SECONDS)) {
                    assertThat(observed).contains("Concurrent.element");
                }
            }
        } finally {
            executor.shutdownNow();
        }
        // ---------------------------------------------------------------------------
        // Case 2: shared model whose id is toggled between "Toggling.a" and null.
        //         Barriers schedule the writer outside of the readers' critical section so
        //         the assertions stay deterministic while real threads are exercised.
        // ---------------------------------------------------------------------------
        final ElementDefinition toggling = definitionWithId("Toggling.a");
        final ElementDefinitionAccessorR4B togglingAccessor = accessorFor(toggling);
        final int rounds = 25;
        // one writer + two readers
        final int participants = 3;
        final CyclicBarrier publishBarrier = new CyclicBarrier(participants);
        final CyclicBarrier readDoneBarrier = new CyclicBarrier(participants);
        final CyclicBarrier writeDoneBarrier = new CyclicBarrier(participants);
        final List<Optional<String>> observations = new CopyOnWriteArrayList<>();
        ExecutorService togglingExecutor = Executors.newFixedThreadPool(3);
        try {
            Future<?> writer = togglingExecutor.submit(() -> {
                for (int round = 0; round < rounds; round++) {
                    await(publishBarrier);
                    await(readDoneBarrier);
                    toggling.setId(round % 2 == 0 ? "Toggling.a" : null);
                    await(writeDoneBarrier);
                }
                return null;
            });
            List<Future<?>> readers = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                readers.add(togglingExecutor.submit(() -> {
                    for (int round = 0; round < rounds; round++) {
                        await(publishBarrier);
                        observations.add(togglingAccessor.getId());
                        await(readDoneBarrier);
                        await(writeDoneBarrier);
                    }
                    return null;
                }));
            }
            writer.get(30, TimeUnit.SECONDS);
            for (Future<?> reader : readers) {
                reader.get(30, TimeUnit.SECONDS);
            }
        } finally {
            togglingExecutor.shutdownNow();
        }
        assertThat(observations).isNotEmpty();
        boolean sawPresent = false;
        boolean sawEmpty = false;
        for (Optional<String> observed : observations) {
            if (observed.isEmpty()) {
                sawEmpty = true;
            } else {
                // a present Optional must never carry a null payload nor any other value
                assertThat(observed.get()).isEqualTo("Toggling.a");
                sawPresent = true;
            }
        }
        assertThat(sawPresent).isTrue();
        assertThat(sawEmpty).isTrue();
        // ---------------------------------------------------------------------------
        // Case 3: volume test - one million invocations stay correct and allocation light
        // ---------------------------------------------------------------------------
        final ElementDefinition hot = definitionWithId("Hot.path");
        final ElementDefinitionAccessorR4B hotAccessor = accessorFor(hot);
        for (int i = 0; i < 1_000_000; i++) {
            Optional<String> observed = hotAccessor.getId();
            if (i % 100_000 == 0) {
                assertThat(observed).contains("Hot.path");
            }
        }
    }

    @Test
    void test_GetId_MirrorsWhateverTheHapiParserProduced() {
        // Case 1: differential element carrying "id": "sd-element-id"
        ElementDefinition parsedWithId = new ElementDefinition();
        parsedWithId.setPath("Patient.name");
        // mirrors the state produced by the JSON parser
        parsedWithId.setId("sd-element-id");
        assertThat(accessorFor(parsedWithId).getId()).contains("sd-element-id");
        // Case 2: differential element omitting the "id" property entirely -> model id is null
        ElementDefinition parsedWithoutId = new ElementDefinition();
        parsedWithoutId.setPath("Patient.name");
        assertThat(accessorFor(parsedWithoutId).getId()).isEmpty();
        // Case 3: explicitly empty id retained by the parser -> present Optional, not empty
        ElementDefinition parsedEmptyId = new ElementDefinition();
        parsedEmptyId.setId("");
        Optional<String> emptyFromJson = accessorFor(parsedEmptyId).getId();
        assertThat(emptyFromJson).isPresent();
        assertThat(emptyFromJson.get()).isEmpty();
    }

    @Test
    void test_GetId_PropagatesModelFailuresUnchangedAndNeverWritesBack() {
        // Case 1: the guard itself fails -> the exception bubbles up verbatim (no try/catch)
        ElementDefinition corruptGuard = mock(ElementDefinition.class);
        IllegalStateException guardFailure = new IllegalStateException("corrupted model state");
        doThrow(guardFailure).when(corruptGuard).hasId();
        ElementDefinitionAccessorR4B guardAccessor = accessorFor(corruptGuard);
        assertThat(catchThrowable(guardAccessor::getId)).isSameAs(guardFailure);
        // Case 2: the payload getter fails -> same type/message, no wrapping, no cause chain
        ElementDefinition failingGetter = mock(ElementDefinition.class);
        when(failingGetter.hasId()).thenReturn(true);
        RuntimeException getterFailure = new RuntimeException("id retrieval failed");
        when(failingGetter.getId()).thenThrow(getterFailure);
        ElementDefinitionAccessorR4B getterAccessor = accessorFor(failingGetter);
        Throwable propagated = catchThrowable(getterAccessor::getId);
        assertThat(propagated).isSameAs(getterFailure);
        assertThat(propagated).hasMessage("id retrieval failed");
        assertThat(propagated.getCause()).isNull();
        // Case 3: the 'else' branch never reads the id, so a throwing getter stays invisible
        ElementDefinition shortCircuit = mock(ElementDefinition.class);
        when(shortCircuit.hasId()).thenReturn(false);
        lenient().when(shortCircuit.getId()).thenThrow(new RuntimeException("must never be called"));
        ElementDefinitionAccessorR4B shortCircuitAccessor = accessorFor(shortCircuit);
        assertThat(catchThrowable(shortCircuitAccessor::getId)).doesNotThrowAnyException();
        assertThat(shortCircuitAccessor.getId()).isEmpty();
        verify(shortCircuit).hasId();
        verify(shortCircuit, never()).getId();
        // Case 4: read-only contract - a write-back tripwire (doThrow(...).when(mock).setId(..))
        //         would explode on any mutation; verifying the absence of such a call proves
        //         the read path is side-effect free.
        ElementDefinition readOnly = mock(ElementDefinition.class);
        when(readOnly.hasId()).thenReturn(true);
        when(readOnly.getId()).thenReturn("ReadOnly.path");
        ElementDefinitionAccessorR4B readOnlyAccessor = accessorFor(readOnly);
        assertThat(readOnlyAccessor.getId()).contains("ReadOnly.path");
        verify(readOnly, never()).setId(anyString());
        verify(readOnly, never()).copy();
    }
}