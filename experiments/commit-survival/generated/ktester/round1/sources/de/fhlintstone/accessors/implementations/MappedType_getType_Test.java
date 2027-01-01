package de.fhlintstone.accessors.implementations;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import com.palantir.javapoet.ParameterizedTypeName;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MappedType_getType_Test {

    /**
     * Test fixture under test (created per test case in setupBeforeEach).
     */
    private static MappedType mappedTypeFixture;

    /**
     * Sample type names used as values inside the Optional fields.
     */
    private static TypeName preferredTypeName;

    private static TypeName frameworkTypeName;

    @BeforeAll
    static void setupBeforeAll() {
        // Prepare reusable, immutable sample data shared by all test cases.
        preferredTypeName = TypeName.get(String.class);
        frameworkTypeName = TypeName.get(Integer.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // No external resources / collaborators are required by MappedType,
        // therefore only the plain object under test is created here.
        mappedTypeFixture = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference to the object under test.
        mappedTypeFixture = null;
    }

    static Stream<Arguments> preferredTypeResolutionProvider() {
        return Stream.of(// Case 1: both slots filled -> preferred wins
        Arguments.of(Optional.of(TypeName.get(int.class)), Optional.of(TypeName.get(Object.class)), TypeName.get(int.class)), // Case 2: only the preferred type supplied, framework keeps its builder default
        Arguments.of(Optional.of(TypeName.get(List.class)), Optional.empty(), TypeName.get(List.class)), // Case 3: unrelated framework type must be ignored completely
        Arguments.of(Optional.of(TypeName.get(CharSequence.class)), Optional.of(TypeName.get(String.class)), TypeName.get(CharSequence.class)));
    }

    static Stream<Arguments> frameworkTypeFallbackProvider() {
        return Stream.of(// Case 1: preferred unset (builder default), framework present
        Arguments.of(Optional.empty(), Optional.of(TypeName.get(boolean.class)), Optional.of(TypeName.get(boolean.class))), // Case 2: preferred explicitly set to Optional.empty() -> behaves like "unset"
        Arguments.of(Optional.empty(), Optional.of(TypeName.get(char[].class)), Optional.of(TypeName.get(char[].class))), // Case 3: both explicitly empty -> empty Optional, no exception
        Arguments.of(Optional.empty(), Optional.empty(), Optional.empty()));
    }

    static Stream<Arguments> nullSafetyProvider() {
        return Stream.of(// Case 1: corrupted preferred slot -> fails fast
        Arguments.of(null, Optional.of(TypeName.get(String.class)), true), // Case 2: corrupted framework slot but preferred present -> short circuit saves us
        Arguments.of(Optional.of(TypeName.get(int.class)), null, false), // Case 3: both slots corrupted -> exception stems from the presence check itself
        Arguments.of(null, null, true));
    }

//     static Stream<Arguments> typeNameFidelityProvider() {
//         ParameterizedTypeName listOfString = ParameterizedTypeName.get(TypeName.get(List.class), TypeName.get(String.class));
//         return Stream.of(// Case 1: generics carrying TypeName must survive unchanged
//         Arguments.of(Optional.of(listOfString), Optional.of(TypeName.get(Collection.class)), listOfString, TypeName.get(List.class)), // Case 2: primitive int must not be normalised to boxed java.lang.Integer
//         Arguments.of(Optional.of(TypeName.get(int.class)), Optional.of(TypeName.get(Integer.class)), TypeName.get(int.class), TypeName.get(Integer.class)), // Case 3: equivalent values in both slots -> outcome is indistinguishable
//         Arguments.of(Optional.of(TypeName.get(int.class)), Optional.of(TypeName.get(int.class)), TypeName.get(int.class), null));
//     }

    @Test
    @DisplayName("getType() returns the preferred type when it is present")
    void testGetTypeReturnsPreferredTypeWhenPresent() {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(Optional.of(preferredTypeName)).withFrameworkType(Optional.of(frameworkTypeName)).build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then
        assertTrue(actual.isPresent(), "Expected an existing type");
        assertEquals(preferredTypeName, actual.get());
        assertNotEquals(frameworkTypeName, actual.get());
    }

    @Test
    @DisplayName("getType() falls back to the framework type when no preferred type exists")
    void testGetTypeFallsBackToFrameworkTypeWhenPreferredTypeAbsent() {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(Optional.empty()).withFrameworkType(Optional.of(frameworkTypeName)).build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then
        assertTrue(actual.isPresent(), "Expected an existing type");
        assertEquals(frameworkTypeName, actual.get());
    }

    @Test
    @DisplayName("getType() returns an empty Optional when neither type is defined")
    void testGetTypeReturnsEmptyWhenNoTypesDefined() {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(Optional.empty()).withFrameworkType(Optional.empty()).build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then
        assertNotNull(actual, "getType() must never return null");
        assertFalse(actual.isPresent(), "Expected an empty type");
        assertEquals(Optional.empty(), actual);
    }

    @Test
    @DisplayName("getType() relies on the defaults of the builder when nothing is configured")
    void testGetTypeUsesBuilderDefaults() {
        // given
        mappedTypeFixture = MappedType.builder().build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then
        assertNotNull(actual, "getType() must never return null");
        assertFalse(actual.isPresent(), "Defaults are empty Optionals");
    }

    @Test
    @DisplayName("getType() repeatedly returns the same, stable value")
    void testGetTypeIsStableAcrossInvocations() {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(Optional.of(preferredTypeName)).withFrameworkType(Optional.of(frameworkTypeName)).build();
        // when
        Optional<TypeName> first = mappedTypeFixture.getType();
        Optional<TypeName> second = mappedTypeFixture.getType();
        // then
        assertEquals(first, second);
        assertEquals(Optional.of(preferredTypeName), first);
    }

    @ParameterizedTest(name = "[{index}] preferred={0}, framework={1} -> {2}")
    @DisplayName("Group 1 - getType(): the preferred type always wins over the framework type")
    @MethodSource("preferredTypeResolutionProvider")
    void testPreferredTypeWinsOverFrameworkType(Optional<TypeName> preferredType, Optional<TypeName> frameworkType, TypeName expectedType) {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(preferredType).withFrameworkType(frameworkType).build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then - the 'true' branch of the ternary operator is taken
        assertTrue(actual.isPresent(), "Expected an existing type");
        assertEquals(expectedType, actual.get());
        // no wrapping/copying happens: the stored Optional instance is handed back verbatim
        assertSame(preferredType, actual, "The original preferredType reference must be returned");
    }

    @ParameterizedTest(name = "[{index}] preferred={0}, framework={1} -> {2}")
    @DisplayName("Group 2 - getType(): falls back to the framework type when the preferred type is absent")
    @MethodSource("frameworkTypeFallbackProvider")
    void testFallbackToFrameworkType(Optional<TypeName> preferredType, Optional<TypeName> frameworkType, Optional<TypeName> expectedResult) {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(preferredType).withFrameworkType(frameworkType).build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then - the 'false' branch is driven solely by isPresent()
        assertNotNull(actual, "getType() must never return null for well formed instances");
        assertEquals(expectedResult, actual);
        if (frameworkType.isPresent()) {
            assertTrue(actual.isPresent());
            assertEquals(frameworkType.get(), actual.get());
        } else {
            assertFalse(actual.isPresent(), "Both slots empty -> graceful degradation");
        }
    }

    @Test
    @DisplayName("Group 2 - getType(): a fully default instance yields an empty Optional without throwing")
    void testFullyDefaultInstanceYieldsEmptyOptional() {
        // given - nothing configured at all
        mappedTypeFixture = MappedType.builder().build();
        // when / then - the 'false' branch returns the empty frameworkType Optional
        Optional<TypeName> actual = assertDoesNotThrow(() -> {
            return mappedTypeFixture.getType();
        });
        assertNotNull(actual, "getType() must never return null");
        assertFalse(actual.isPresent());
    }

    @Test
    @DisplayName("Group 3 - getType(): repeated invocations are deterministic and side-effect free")
    void testRepeatedInvocationIsDeterministicAndSideEffectFree() {
        // given
        Optional<TypeName> preferred = Optional.of(TypeName.get(long.class));
        Optional<TypeName> framework = Optional.of(TypeName.get(short.class));
        mappedTypeFixture = MappedType.builder().withPreferredType(preferred).withFrameworkType(framework).build();
        // when
        Optional<TypeName> first = mappedTypeFixture.getType();
        Optional<TypeName> second = mappedTypeFixture.getType();
        // then - same result, object state untouched
        assertEquals(first, second);
        assertEquals(Optional.of(TypeName.get(long.class)), first);
        assertSame(preferred, mappedTypeFixture.getPreferredType());
        assertSame(framework, mappedTypeFixture.getFrameworkType());
    }

    @Test
    @DisplayName("Group 3 - getType(): the branch is selected per instance")
    void testBranchSelectionHappensPerInstance() {
        // given - two instances differing only in the presence of a preferred type
        MappedType instanceA = MappedType.builder().withPreferredType(Optional.of(TypeName.get(byte.class))).withFrameworkType(Optional.of(TypeName.get(double.class))).build();
        MappedType instanceB = MappedType.builder().withPreferredType(Optional.empty()).withFrameworkType(Optional.of(TypeName.get(double.class))).build();
        // when
        Optional<TypeName> resolvedA = instanceA.getType();
        Optional<TypeName> resolvedB = instanceB.getType();
        // then
        assertEquals(Optional.of(TypeName.get(byte.class)), resolvedA);
        assertEquals(Optional.of(TypeName.get(double.class)), resolvedB);
        assertNotEquals(instanceA, instanceB, "The underlying type data differs");
    }

    @ParameterizedTest(name = "[{index}] preferred={0}, framework={1}, expectNpe={2}")
    @DisplayName("Group 4 - getType(): behaviour when nulls are injected through the builder")
    @MethodSource("nullSafetyProvider")
    void testNullSafetyBoundaries(Optional<TypeName> preferredType, Optional<TypeName> frameworkType, boolean expectNullPointerException) {
        // given - Lombok performs no null validation, so malformed instances are reachable
        mappedTypeFixture = MappedType.builder().withPreferredType(preferredType).withFrameworkType(frameworkType).build();
        if (expectNullPointerException) {
            // then - the presence check dereferences the null preferredType field
            assertThrows(NullPointerException.class, () -> {
                mappedTypeFixture.getType();
            }, "getType() dereferences preferredType before any presence check");
        } else {
            // then - short-circuit evaluation: the null frameworkType is never touched
            Optional<TypeName> actual = mappedTypeFixture.getType();
            assertEquals(preferredType, actual);
        }
    }

    @Test
    @DisplayName("Group 4 - getType(): the generated getter exposes an injected null verbatim")
    void testGetterExposesInjectedNullVerbatim() {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(null).withFrameworkType(Optional.of(TypeName.get(String.class))).build();
        // then - the getter does not normalise null to Optional.empty(), isolating the defect to getType()
        assertNull(mappedTypeFixture.getPreferredType(), "Raw field value is exposed unchanged");
        assertThrows(NullPointerException.class, () -> {
            mappedTypeFixture.getType();
        });
    }

    @Test
    @DisplayName("Group 5 - getType(): the fallback branch returns the stored Optional reference untouched")
    void testFallbackBranchReturnsStoredReference() {
        // given
        Optional<TypeName> framework = Optional.of(TypeName.get(double[].class));
        TypeName containedTypeName = framework.get();
        mappedTypeFixture = MappedType.builder().withPreferredType(Optional.empty()).withFrameworkType(framework).build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then - no wrapper Optional is created on the 'false' branch either
        assertSame(framework, actual);
        assertSame(mappedTypeFixture.getFrameworkType(), actual);
        assertSame(containedTypeName, actual.get(), "The contained TypeName instance is reused");
    }

    @Test
    @DisplayName("Group 5 - getType(): even in the fully empty state the pre-existing Optional is reused")
    void testEmptyStateReusesExistingOptionalInstance() {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(Optional.empty()).withFrameworkType(Optional.empty()).build();
        // when
        Optional<TypeName> first = mappedTypeFixture.getType();
        Optional<TypeName> second = mappedTypeFixture.getType();
        // then - no allocation per invocation
        assertSame(mappedTypeFixture.getFrameworkType(), first);
        assertSame(first, second, "Repeated calls hand out the very same reference");
        assertFalse(first.isPresent());
    }

    @ParameterizedTest(name = "[{index}] preferred={0}, framework={1} -> {2}")
    @DisplayName("Group 6 - getType(): complex/primitive TypeNames survive the resolution intact")
    @MethodSource("typeNameFidelityProvider")
    void testTypeNameFidelity(Optional<TypeName> preferredType, Optional<TypeName> frameworkType, TypeName expectedType, TypeName unexpectedType) {
        // given
        mappedTypeFixture = MappedType.builder().withPreferredType(preferredType).withFrameworkType(frameworkType).build();
        // when
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then - value is passed through without erasure, substitution or boxing
        assertTrue(actual.isPresent());
        assertEquals(expectedType, actual.get());
        assertSame(preferredType, actual);
        if (unexpectedType != null) {
            assertNotEquals(unexpectedType, actual.get());
        }
        if (expectedType instanceof ParameterizedTypeName) {
            assertTrue(actual.get().toString().contains("String"), "The type argument must not be erased");
        }
    }

    @Test
    @DisplayName("Group 7 - getType(): the individual accessors stay mutually consistent")
    void testAccessorsRemainConsistentAfterResolution() {
        // given
        Optional<TypeName> preferred = Optional.of(TypeName.get(CharSequence.class));
        Optional<TypeName> framework = Optional.of(TypeName.get(Object.class));
        mappedTypeFixture = MappedType.builder().withPreferredType(preferred).withFrameworkType(framework).build();
        // when
        Optional<TypeName> resolved = mappedTypeFixture.getType();
        // then - resolution neither overwrites nor shadows the single accessors
        assertEquals(Optional.of(TypeName.get(CharSequence.class)), mappedTypeFixture.getPreferredType());
        assertEquals(Optional.of(TypeName.get(Object.class)), mappedTypeFixture.getFrameworkType());
        assertEquals(preferred, resolved);
    }

    @Test
    @DisplayName("Group 7 - getType(): resolvable through the IMappedType abstraction")
    void testResolvableThroughInterfaceReference() {
        // given - caller depending only on the abstraction
        IMappedType mapped = MappedType.builder().withFrameworkType(Optional.of(TypeName.get(boolean.class))).build();
        // when
        Optional<TypeName> actual = mapped.getType();
        // then - the @Override binding delivers the fallback behaviour
        assertTrue(actual.isPresent());
        assertEquals(TypeName.get(boolean.class), actual.get());
    }

    @Test
    @DisplayName("Group 7 - getType(): downstream map/orElse consumption never fails")
    void testTypicalConsumptionPattern() {
        // given - fully default instance
        mappedTypeFixture = MappedType.builder().build();
        // when - typical chaining pattern relied upon by downstream code
        String rendered = assertDoesNotThrow(() -> {
            return mappedTypeFixture.getType().map(TypeName::toString).orElse("void");
        });
        // then
        assertEquals("void", rendered, "No NoSuchElementException / NullPointerException is thrown");
    }

    @Test
    @DisplayName("Group 8 - getType(): structurally identical instances agree on equality, hash code and resolved type")
    void testStructurallyIdenticalInstancesAgree() {
        // given - two independent builder runs producing the same configuration
        MappedType instanceA = MappedType.builder().withPreferredType(Optional.of(TypeName.get(char.class))).withFrameworkType(Optional.of(TypeName.get(float.class))).build();
        MappedType instanceB = MappedType.builder().withPreferredType(Optional.of(TypeName.get(char.class))).withFrameworkType(Optional.of(TypeName.get(float.class))).build();
        // then
        assertEquals(instanceA, instanceB);
        assertEquals(instanceA.hashCode(), instanceB.hashCode());
        assertEquals(instanceA.getType(), instanceB.getType());
        assertEquals(Optional.of(TypeName.get(char.class)), instanceA.getType());
    }

    @Test
    @DisplayName("Group 8 - getType(): the hidden framework type still participates in equals/hashCode")
    void testIgnoredFrameworkTypeStillAffectsEquality() {
        // given - instances differing only in the framework type, which getType() ignores
        Optional<TypeName> preferred = Optional.of(TypeName.get(short.class));
        MappedType instanceA = MappedType.builder().withPreferredType(preferred).withFrameworkType(Optional.of(TypeName.get(double.class))).build();
        MappedType instanceB = MappedType.builder().withPreferredType(preferred).withFrameworkType(Optional.of(TypeName.get(float.class))).build();
        // then - documented limitation of the precedence rule
        assertEquals(instanceA.getType(), instanceB.getType(), "Both resolve to the preferred short type");
        assertNotEquals(instanceA, instanceB, "@EqualsAndHashCode still sees the framework type");
    }

    @Test
    @DisplayName("Group 8 - getType(): reconfiguring an already used builder only affects later instances")
    void testBuilderReuseProducesIndependentSnapshots() {
        // given
        MappedType.MappedTypeBuilder builder = MappedType.builder().withFrameworkType(Optional.of(TypeName.get(byte.class)));
        // when - first snapshot, then reconfiguration, then second snapshot
        MappedType first = builder.build();
        builder.withPreferredType(Optional.of(TypeName.get(String.class)));
        MappedType second = builder.build();
        // then - each instance reflects its own snapshot
        assertEquals(Optional.of(TypeName.get(byte.class)), first.getType());
        assertEquals(Optional.of(TypeName.get(String.class)), second.getType());
    }

    @Test
    @DisplayName("Group 9 - getType(): parallel readers all observe the same deterministic result")
    void testGetTypeIsStableUnderConcurrentAccess() throws Exception {
        // given - a single shared, immutable instance
        final MappedType sharedInstance = MappedType.builder().withPreferredType(Optional.of(TypeName.get(BigDecimal.class))).withFrameworkType(Optional.of(TypeName.get(Number.class))).build();
        final int threadCount = 16;
        final Optional<TypeName> expected = Optional.of(TypeName.get(BigDecimal.class));
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CyclicBarrier startBarrier = new CyclicBarrier(threadCount);
        List<Future<Optional<TypeName>>> futures = new ArrayList<>();
        try {
            // when - all threads are released simultaneously
            for (int i = 0; i < threadCount; i++) {
                futures.add(pool.submit(() -> {
                    startBarrier.await();
                    return sharedInstance.getType();
                }));
            }
            // then - no race, no null, no exception
            for (Future<Optional<TypeName>> future : futures) {
                Optional<TypeName> result = future.get(5, TimeUnit.SECONDS);
                assertNotNull(result, "Concurrent reads must never yield null");
                assertEquals(expected, result);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("Group 10 - getType(): a null frameworkType silently leaks out of the fallback branch")
    void testNullFrameworkTypeLeaksOutOfFallbackBranch() {
        // given - preferred absent, framework slot corrupted with null
        mappedTypeFixture = MappedType.builder().withPreferredType(Optional.empty()).withFrameworkType(null).build();
        // when - the 'false' branch hands back the null field reference without dereferencing it
        Optional<TypeName> actual = mappedTypeFixture.getType();
        // then - the documented "never returns null" guarantee is violated
        assertNull(actual, "getType() returns null instead of an empty Optional");
    }

    @Test
    @DisplayName("Group 10 - getType(): the NullPointerException surfaces at the consumer, not inside getType()")
    void testConsumerSideFailureForNullFrameworkType() {
        // given
        MappedType instance = MappedType.builder().withPreferredType(Optional.empty()).withFrameworkType(null).build();
        // when - the consumer dereferences the returned (null) reference
        NullPointerException npe = assertThrows(NullPointerException.class, () -> {
            instance.getType().isPresent();
        });
        // then - the failure originates from the call site, proving getType() completed normally
        assertTrue(Arrays.stream(npe.getStackTrace()).noneMatch(element -> MappedType.class.getName().equals(element.getClassName())), "The exception must not be raised inside MappedType.getType()");
    }

    @Test
    @DisplayName("Group 10 - getType(): the corrupted framework slot is invisible in the preferred accessor")
    void testAsymmetryBetweenAccessorsAndResolvedType() {
        // given - only the frameworkType slot is corrupted, preferred keeps its builder default
        mappedTypeFixture = MappedType.builder().withFrameworkType(null).build();
        // then - the two read paths disagree, isolating the null to the frameworkType slot
        assertEquals(Optional.empty(), mappedTypeFixture.getPreferredType(), "Builder default of the preferred slot is intact");
        assertNull(mappedTypeFixture.getType(), "A single corrupted field is turned into a null result by getType()");
    }
}