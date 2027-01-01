package de.fhlintstone.packages;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import com.google.common.collect.Multimap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.util.Iterator;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMultimap;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_clear_Test {

    /**
     * Mocked dependency required by the PackageRegistry constructor.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Mocked dependency required by the PackageRegistry constructor.
     */
    @Mock
    private IResourceUtilities resourceUtilities;

    /**
     * The object under test.
     */
    private PackageRegistry packageRegistry;

    /**
     * Name of the internal package collection.
     */
    private static final String FIELD_PACKAGES = "packages";

    /**
     * Name of the resource index keyed by package.
     */
    private static final String FIELD_BY_PACKAGE = "resourcesByPackage";

    /**
     * Name of the resource index keyed by URI.
     */
    private static final String FIELD_BY_URI = "resourcesByURI";

    /**
     * Name of the resource index keyed by resource type.
     */
    private static final String FIELD_BY_TYPE = "resourcesByType";

    @BeforeEach
    void setupBeforeEach() {
        // "given": build the target class with its mocked collaborators
        when(contextProvider.toString()).thenReturn("mock-context-provider");
        lenient().when(resourceUtilities.toString()).thenReturn("mock-resource-utilities");
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    @AfterEach
    void teardownAfterEach() {
        // "when": release the reference to the object under test
        packageRegistry = null;
    }

    /**
     * Reads a private field of the registry under test.
     */
    private static Object readInternalState(Object target, String fieldName) throws Exception {
        Field field = PackageRegistry.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    /**
     * Overwrites a private field of the registry under test (used to simulate corrupted state).
     */
    private static void overwriteInternalState(Object target, String fieldName, Object newValue) throws Exception {
        Field field = PackageRegistry.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, newValue);
    }

    /**
     * Adds a (mocked) package to the internal package collection.
     */
    private static void registerFakePackage(IFhirPackage fakePackage) throws Exception {
        asCollection(FIELD_PACKAGES).add(fakePackage);
    }

    /**
     * Determines the first available {@code FhirResourceType} constant without compiling against it
     * (the type may be an enum or a small value class). Returns {@code null} if it cannot be resolved.
     */
    private static Object firstResourceType() {
        try {
            Class<?> resourceTypeClass = Class.forName("de.fhlintstone.packages.FhirResourceType");
            if (resourceTypeClass.isEnum()) {
                Object[] constants = (Object[]) resourceTypeClass.getMethod("values").invoke(null);
                if (constants.length > 0) {
                    return constants[0];
                }
            } else {
                return resourceTypeClass.getDeclaredConstructor(String.class).newInstance("Patient");
            }
        } catch (ReflectiveOperationException | LinkageError notResolvable) {
            // The type index is simply left empty - the emptiness assertions still hold.
        }
        return null;
    }

    /**
     * TC_clear_1: clear() on a freshly created registry must complete without any exception.
     */
    @Test
    void testClearOnEmptyRegistry() {
        // given
        assertNotNull(packageRegistry, "The registry under test must be initialized.");
        // when
        packageRegistry.clear();
        // then
        assertNotNull(packageRegistry, "The registry must still be usable after clearing.");
        verifyNoInteractions(contextProvider);
        verifyNoInteractions(resourceUtilities);
    }

    /**
     * TC_clear_2: clear() must be idempotent - calling it several times keeps working.
     */
    @Test
    void testClearIsIdempotent() {
        // given
        assertNotNull(packageRegistry, "The registry under test must be initialized.");
        // when
        packageRegistry.clear();
        packageRegistry.clear();
        packageRegistry.clear();
        // then
        assertNotNull(packageRegistry, "The registry must still be usable after repeated clearing.");
        verifyNoInteractions(contextProvider);
        verifyNoInteractions(resourceUtilities);
    }

    /**
     * TC_clear_3: clear() must leave the internal state in an empty (but non null) condition,
     * therefore subsequent lookups must simply deliver empty results instead of failing.
     */
    @Test
    void testStateIsEmptyAfterClear() {
        // given
        packageRegistry.clear();
        // when
        List<String> unmetDependencies = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(unmetDependencies, "No package dependencies may remain after clearing.");
        assertTrue(unmetDependencies.isEmpty(), "The registry must not contain any package dependency information after clearing.");
        verifyNoInteractions(contextProvider);
        verifyNoInteractions(resourceUtilities);
    }

    /**
     * TC_clear_1b: after clearing an empty registry every accessor of the public API reports an empty
     * result set - no stale data, no exceptions.
     */
    @Test
    void testAllAccessorsReportEmptyResultsAfterClearOnEmptyRegistry() throws Exception {
        // given
        packageRegistry.clear();
        URI unknownUri = new URI("http://example.org/fhir/Patient/unknown");
        // when
        List<?> resourcesByUri = packageRegistry.getResources(unknownUri);
        List<?> resourcesByPackage = packageRegistry.getResources(mock(IFhirPackage.class));
        Optional<?> packageOfResource = packageRegistry.getPackageOfResource(unknownUri);
        List<String> unmetDependencies = packageRegistry.getUnmetPackageDependencies();
        // then
        assertNotNull(resourcesByUri, "getResources(URI) must deliver a list, never null.");
        assertTrue(resourcesByUri.isEmpty(), "No resource may be found in a cleared registry.");
        assertNotNull(resourcesByPackage, "getResources(IFhirPackage) must deliver a list, never null.");
        assertTrue(resourcesByPackage.isEmpty(), "No resource may be found in a cleared registry.");
        assertEquals(Optional.empty(), packageOfResource, "No package may be resolved in a cleared registry.");
        assertTrue(unmetDependencies.isEmpty(), "No dependency information may survive a clear().");
    }

    /**
     * TC_clear_2: a populated registry is completely wiped by clear() - the package collection and all
     * three resource indexes end up empty.
     */
    @Test
    void testClearRemovesRegisteredPackagesAndIndexedResources() throws Exception {
        // given: one package plus resources indexed by package, by URI and (if resolvable) by type
        IFhirPackage firstPackage = mock(IFhirPackage.class);
        IFhirPackage secondPackage = mock(IFhirPackage.class);
        registerFakePackage(firstPackage);
        registerFakePackage(secondPackage);
        URI patientUri = new URI("http://example.org/fhir/Patient/1");
        URI observationUri = new URI("http://example.org/fhir/Observation/1");
        indexResource(FIELD_BY_PACKAGE, firstPackage, new Object());
        indexResource(FIELD_BY_PACKAGE, secondPackage, new Object());
        indexResource(FIELD_BY_URI, patientUri, new Object());
        indexResource(FIELD_BY_URI, observationUri, new Object());
        Object resourceType = firstResourceType();
        if (resourceType != null) {
            indexResource(FIELD_BY_TYPE, resourceType, new Object());
        }
        // sanity check of the fixture
        assertEquals(2, sizeOf(FIELD_PACKAGES), "Fixture: two packages must be registered.");
        assertEquals(2, sizeOf(FIELD_BY_PACKAGE), "Fixture: two package-indexed resources expected.");
        assertEquals(2, sizeOf(FIELD_BY_URI), "Fixture: two URI-indexed resources expected.");
        // when
        packageRegistry.clear();
        // then: every single index has been reset
        assertEquals(0, sizeOf(FIELD_PACKAGES), "The package collection must be emptied.");
        assertEquals(0, sizeOf(FIELD_BY_PACKAGE), "The package index must be emptied.");
        assertEquals(0, sizeOf(FIELD_BY_URI), "The URI index must be emptied.");
        assertEquals(0, sizeOf(FIELD_BY_TYPE), "The type index must be emptied.");
    }

    /**
     * TC_clear_2b: ambiguous URI mappings (the same URI indexed more than once) and the unmet dependency
     * information are removed as well, so no ambiguity can be reported any more.
     */
    @Test
    void testClearRemovesAmbiguousUriMappingsAndDependencyInformation() throws Exception {
        // given: the very same URI is indexed twice -> an ambiguous mapping
        URI ambiguousUri = new URI("http://example.org/fhir/ValueSet/shared");
        indexResource(FIELD_BY_URI, ambiguousUri, new Object());
        indexResource(FIELD_BY_URI, ambiguousUri, new Object());
        assertEquals(2, sizeOf(FIELD_BY_URI), "Fixture: the URI must be indexed twice.");
        // when
        packageRegistry.clear();
        // then
        assertEquals(0, sizeOf(FIELD_BY_URI), "Duplicate URI mappings must be gone.");
        assertEquals(Optional.empty(), packageRegistry.getPackageOfResource(ambiguousUri), "The ambiguity information must have been deleted.");
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "The unmet dependency reporting must be reset together with the packages.");
    }

    /**
     * TC_clear_3b: clear() resets the registry to a fully functional initial state - new registrations
     * are accepted and readable afterwards.
     */
    @Test
    void testRegistryAcceptsNewRegistrationsAfterClear() throws Exception {
        // given: a registry that was populated and then reset
        registerFakePackage(mock(IFhirPackage.class));
        packageRegistry.clear();
        assertEquals(0, sizeOf(FIELD_PACKAGES), "The registry must be empty right after clear().");
        // when: a new package is registered onto the cleared registry
        IFhirPackage reRegisteredPackage = mock(IFhirPackage.class);
        registerFakePackage(reRegisteredPackage);
        // then
        assertEquals(1, sizeOf(FIELD_PACKAGES), "The cleared registry must accept new packages.");
        assertTrue(asCollection(FIELD_PACKAGES).contains(reRegisteredPackage), "The newly registered package must be part of the registry.");
        assertTrue(packageRegistry.getResources(new URI("http://example.org/fhir/Patient/42")).isEmpty(), "The public API must keep working after a reset.");
    }

    /**
     * TC_clear_4: the {@code logger.entry()} / {@code logger.exit()} tracing wrapper is executed on every
     * invocation but neither changes the outcome nor prevents the state reset.
     */
    @Test
    void testTracingWrapperDoesNotChangeObservableBehaviour() throws Exception {
        // given
        registerFakePackage(mock(IFhirPackage.class));
        assertEquals(1, sizeOf(FIELD_PACKAGES), "Fixture: one package must be registered.");
        // when: five consecutive invocations - each one logs entry() and exit() exactly once
        for (int invocation = 0; invocation < 5; invocation++) {
            assertDoesNotThrow(() -> packageRegistry.clear(), "Invocation #" + invocation + " of clear() must not throw.");
        }
        // then: the tracing wrapper neither resurrects data nor blocks the reset
        assertEquals(0, sizeOf(FIELD_PACKAGES), "The state reset must have been performed.");
        assertEquals(0, sizeOf(FIELD_BY_PACKAGE), "The state reset must have been performed.");
        assertEquals(0, sizeOf(FIELD_BY_URI), "The state reset must have been performed.");
        assertEquals(0, sizeOf(FIELD_BY_TYPE), "The state reset must have been performed.");
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "The registry stays queryable after the traced invocations.");
    }

    /**
     * TC_clear_5: clear() dereferences all four collections unconditionally. If one of them was never
     * initialised (null) a {@link NullPointerException} is thrown - the method never fails silently.
     */
    @ParameterizedTest(name = "nulled collection ''{0}'' -> NullPointerException")
    @ValueSource(strings = { FIELD_PACKAGES, FIELD_BY_PACKAGE, FIELD_BY_URI, FIELD_BY_TYPE })
    void testClearFailsFastOnCorruptedInternalState(String corruptedField) {
        // given: simulate a wrongly injected registry whose collection was never initialised
        assertDoesNotThrow(() -> overwriteInternalState(packageRegistry, corruptedField, null));
        // when / then
        NullPointerException failure = assertThrows(NullPointerException.class, () -> packageRegistry.clear(), "clear() must not swallow the failure caused by a null collection.");
        assertNotNull(failure, "The NullPointerException must be propagated to the caller.");
    }

    /**
     * TC_clear_5b: clear() is <b>not</b> atomic. A failure on a later collection leaves the earlier
     * collections already emptied, i.e. the registry ends up in a partially cleared state.
     */
    @Test
    void testClearIsNotAtomicAndLeavesAPartiallyClearedState() throws Exception {
        // given: only the URI index is broken, everything before it is intact
        IFhirPackage registeredPackage = mock(IFhirPackage.class);
        registerFakePackage(registeredPackage);
        indexResource(FIELD_BY_PACKAGE, registeredPackage, new Object());
        indexResource(FIELD_BY_URI, new URI("http://example.org/fhir/Patient/1"), new Object());
        overwriteInternalState(packageRegistry, FIELD_BY_URI, null);
        // when
        assertThrows(NullPointerException.class, () -> packageRegistry.clear());
        // then: the collections processed before the failure have already been wiped
        assertEquals(0, sizeOf(FIELD_PACKAGES), "clear() is not atomic - the package collection was already cleared.");
        assertEquals(0, sizeOf(FIELD_BY_PACKAGE), "clear() is not atomic - the package index was already cleared.");
    }

    /**
     * TC_clear_6: clear() relies on mutability. Swapping any of the four collections for an immutable
     * Guava collection makes the corresponding {@code clear()} call fail loudly with an
     * {@link UnsupportedOperationException}.
     */
    @ParameterizedTest(name = "immutable ''{0}'' -> UnsupportedOperationException")
    @ValueSource(strings = { FIELD_PACKAGES, FIELD_BY_PACKAGE, FIELD_BY_URI, FIELD_BY_TYPE })
    void testClearRejectsImmutableCollections(String frozenField) {
        // given: replace the mutable collection with an immutable one
        Object immutableReplacement = FIELD_PACKAGES.equals(frozenField) ? ImmutableList.of() : ImmutableMultimap.of();
        overwriteInternalState(packageRegistry, frozenField, immutableReplacement);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> packageRegistry.clear(), "The immutable '" + frozenField + "' must reject the clear() request.");
    }

    /**
     * TC_clear_7: several components of the application may reset the shared {@code @Singleton} at the
     * same time. Parallel clear() invocations must not raise any exception and leave an empty registry.
     */
    @Test
    void testConcurrentClearInvocationsAreHarmless() throws Exception {
        // given
        final int threadCount = 4;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<?>> clearCalls = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                clearCalls.add(executor.submit(() -> {
                    startGate.await();
                    packageRegistry.clear();
                    return null;
                }));
            }
            // when: all threads are released simultaneously
            startGate.countDown();
            for (Future<?> clearCall : clearCalls) {
                // re-throws everything that escaped from a clear() invocation
                clearCall.get(10, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        // then: a consistent, completely empty state
        assertEquals(0, sizeOf(FIELD_PACKAGES), "No package may survive the concurrent resets.");
        assertEquals(0, sizeOf(FIELD_BY_PACKAGE), "The package index must be empty.");
        assertEquals(0, sizeOf(FIELD_BY_URI), "The URI index must be empty.");
        assertEquals(0, sizeOf(FIELD_BY_TYPE), "The type index must be empty.");
    }

    /**
     * TC_clear_7b: a reset racing against ongoing indexing operations must not propagate a
     * {@code java.util.ConcurrentModificationException}; a final reset always yields a consistent state.
     */
    @Test
    void testClearSurvivesConcurrentIndexingOperations() throws Exception {
        // given: a background thread continuously adds resources to the indexes
        final IFhirPackage indexedPackage = mock(IFhirPackage.class);
        final URI indexedUri = new URI("http://example.org/fhir/Patient/race");
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<?> indexer = executor.submit(() -> {
                for (int i = 0; i < 200; i++) {
                    indexResource(FIELD_BY_PACKAGE, indexedPackage, new Object());
                    indexResource(FIELD_BY_URI, indexedUri, new Object());
                }
                return null;
            });
            // when: the reset races against the indexing
            assertDoesNotThrow(() -> packageRegistry.clear(), "clear() must not propagate a ConcurrentModificationException.");
            indexer.get(10, TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }
        // then: one last reset produces a fully empty (and therefore consistent) registry
        packageRegistry.clear();
        assertEquals(0, sizeOf(FIELD_PACKAGES), "The registry must be completely empty.");
        assertEquals(0, sizeOf(FIELD_BY_PACKAGE), "The package index must be completely empty.");
        assertEquals(0, sizeOf(FIELD_BY_URI), "The URI index must be completely empty.");
    }

    /**
     * TC_clear_7c: readers holding an iterator over one of the indexes must not break clear(). The reset
     * stays exception free; a possible {@code ConcurrentModificationException} originates from the reader.
     */
    @Test
    void testClearDoesNotThrowWhileReadersIterateTheIndexes() throws Exception {
        // given: the type index holds at least one entry so that a reader really iterates something
        indexResource(FIELD_BY_TYPE, "Patient", new Object());
        AtomicReference<Throwable> readerProblem = new AtomicReference<>();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<?> reader = executor.submit(() -> {
                try {
                    Iterator<?> entries = entriesOf(FIELD_BY_TYPE).iterator();
                    while (entries.hasNext()) {
                        entries.next();
                        Thread.sleep(2L);
                    }
                } catch (Throwable problem) {
                    // acceptable: the exception comes from the reader's iterator, not from clear()
                    readerProblem.set(problem);
                }
                return null;
            });
            // let the reader install its iterator before resetting
            Thread.sleep(50L);
            // when
            assertDoesNotThrow(() -> packageRegistry.clear(), "clear() must stay exception free while consumers traverse the indexes.");
            // then
            reader.get(10, TimeUnit.SECONDS);
            Throwable observed = readerProblem.get();
            if (observed != null) {
                assertTrue(observed instanceof java.util.ConcurrentModificationException, "Only a ConcurrentModificationException may escape from the reading thread, but got: " + observed);
            }
            assertEquals(0, sizeOf(FIELD_BY_TYPE), "The traversed index must be empty after clear().");
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * TC_clear_8: an early failure (analogous to a broken {@code logger.entry()}, which is the very first
     * statement of the method) aborts before any collection is touched - the registry keeps its content.
     */
    @Test
    void testEarlyFailureLeavesTheRegistryCompletelyUntouched() throws Exception {
        // given: the first collection of clear() is broken, the rest is populated
        IFhirPackage registeredPackage = mock(IFhirPackage.class);
        registerFakePackage(registeredPackage);
        indexResource(FIELD_BY_PACKAGE, registeredPackage, new Object());
        indexResource(FIELD_BY_URI, new URI("http://example.org/fhir/Patient/1"), new Object());
        overwriteInternalState(packageRegistry, FIELD_PACKAGES, null);
        // when
        assertThrows(NullPointerException.class, () -> packageRegistry.clear());
        // then: nothing has been reset - the previous content is still there
        assertEquals(1, sizeOf(FIELD_BY_PACKAGE), "No index may be cleared after an early failure.");
        assertEquals(1, sizeOf(FIELD_BY_URI), "No index may be cleared after an early failure.");
    }

    /**
     * TC_clear_8b: a late failure (analogous to a broken {@code logger.exit()}) surfaces to the caller
     * although all preceding collections have already been emptied successfully.
     */
    @Test
    void testLateFailureStillResetsThePrecedingCollections() throws Exception {
        // given: only the very last collection of clear() is broken
        IFhirPackage registeredPackage = mock(IFhirPackage.class);
        registerFakePackage(registeredPackage);
        indexResource(FIELD_BY_PACKAGE, registeredPackage, new Object());
        indexResource(FIELD_BY_URI, new URI("http://example.org/fhir/Patient/1"), new Object());
        overwriteInternalState(packageRegistry, FIELD_BY_TYPE, null);
        // when
        assertThrows(NullPointerException.class, () -> packageRegistry.clear());
        // then: the state reset has already been performed although an exception is raised
        assertEquals(0, sizeOf(FIELD_PACKAGES), "The packages must be cleared despite the late failure.");
        assertEquals(0, sizeOf(FIELD_BY_PACKAGE), "The package index must be cleared.");
        assertEquals(0, sizeOf(FIELD_BY_URI), "The URI index must be cleared.");
    }

    /**
     * TC_clear_9: even after a failed registration (missing file -> {@code PackageFileException}, or a
     * malformed FHIR payload that aborted the resource loading) clear() always restores a clean state.
     */
    @Test
    void testClearRecoversAfterFailedRegistrationAttempts() throws Exception {
        // given: a registration attempt that cannot succeed
        File missingPackageFile = new File(System.getProperty("java.io.tmpdir"), "definitely-not-there-" + System.nanoTime() + ".npm");
        assertFalse(missingPackageFile.exists(), "Fixture: the package file must not exist.");
        try {
            packageRegistry.register(missingPackageFile);
            // Even if the implementation swallows the error the following assertions still hold.
        } catch (Exception expected) {
            // ignored on purpose - only the recovery behaviour matters here
        }
        // simulate resources that were indexed before a parsing failure poisoned the registry
        indexResource(FIELD_BY_PACKAGE, mock(IFhirPackage.class), new Object());
        indexResource(FIELD_BY_URI, new URI("http://example.org/fhir/Patient/broken"), new Object());
        // when
        assertDoesNotThrow(() -> packageRegistry.clear(), "clear() must always be able to recover the registry.");
        // then
        assertEquals(0, sizeOf(FIELD_PACKAGES), "Poisoned package data must be wiped.");
        assertEquals(0, sizeOf(FIELD_BY_PACKAGE), "Partially loaded resources must be wiped.");
        assertEquals(0, sizeOf(FIELD_BY_URI), "Partially loaded resources must be wiped.");
        assertTrue(packageRegistry.getUnmetPackageDependencies().isEmpty(), "No dependency information may survive the recovery.");
    }

    /**
     * TC_clear_10: {@code clear()} keeps its signature contract - public, void, no arguments and no
     * declared checked exceptions - so that callers compiled against {@code IPackageRegistry} keep working.
     */
    @Test
    void testClearSignatureMatchesTheInterfaceContract() throws Exception {
        // when
        Method clearMethod = PackageRegistry.class.getDeclaredMethod("clear");
        // then
        assertTrue(Modifier.isPublic(clearMethod.getModifiers()), "clear() must remain public.");
        assertEquals(void.class, clearMethod.getReturnType(), "clear() must not return anything.");
        assertEquals(0, clearMethod.getParameterCount(), "clear() must not take any argument.");
        assertEquals(0, clearMethod.getExceptionTypes().length, "clear() must not declare any checked exception.");
        assertDoesNotThrow(() -> clearMethod.invoke(packageRegistry), "Reflective invocation must never wrap an unexpected checked exception.");
    }

    /**
     * TC_clear_10b: clear() mutates the existing singleton instance in place - neither the registry nor
     * its collection objects are replaced, only their content is dropped.
     */
    @Test
    void testClearMutatesTheExistingInstanceInPlace() throws Exception {
        // given
        Object packagesBefore = readInternalState(packageRegistry, FIELD_PACKAGES);
        Object resourcesByPackageBefore = readInternalState(packageRegistry, FIELD_BY_PACKAGE);
        PackageRegistry registryUnderTest = packageRegistry;
        registerFakePackage(mock(IFhirPackage.class));
        // when
        registryUnderTest.clear();
        // then
        assertSame(registryUnderTest, packageRegistry, "The singleton instance must not be replaced by clear().");
        assertSame(packagesBefore, readInternalState(packageRegistry, FIELD_PACKAGES), "The package collection object must be reused.");
        assertSame(resourcesByPackageBefore, readInternalState(packageRegistry, FIELD_BY_PACKAGE), "The package index object must be reused.");
        assertEquals(0, sizeOf(FIELD_PACKAGES), "Only the content of the collections may change.");
    }

    /**
     * Number of entries currently held by one of the four internal collections.
     */
//     @SuppressWarnings("rawtypes")
//     private static int sizeOf(String fieldName) throws Exception {
//         Object value = readInternalState(packageRegistry, fieldName);
//         if (value instanceof Collection) {
//             return ((Collection) value).size();
//         }
//         if (value instanceof Multimap) {
//             return ((Multimap) value).size();
//         }
//         fail("The internal state '" + fieldName + "' is neither a Collection nor a Multimap, but: " + value);
//         return -1;
//     }

    /**
     * Typed view on the package collection.
     */
//     @SuppressWarnings("unchecked")
//     private static Collection<IFhirPackage> asCollection(String fieldName) throws Exception {
//         return (Collection<IFhirPackage>) readInternalState(packageRegistry, fieldName);
//     }

    /**
     * Entries view of one of the resource indexes.
     */
//     @SuppressWarnings("rawtypes")
//     private static Collection<?> entriesOf(String fieldName) throws Exception {
//         return ((Multimap) readInternalState(packageRegistry, fieldName)).entries();
//     }

    /**
     * Inserts a placeholder resource information entry into one of the resource indexes. The generic type
     * is erased at runtime, therefore arbitrary placeholder keys/values can be used to fill the index.
     */
//     @SuppressWarnings("rawtypes")
//     private static void indexResource(String fieldName, Object key, Object resourceInformation) throws Exception {
//         ((Multimap) readInternalState(packageRegistry, fieldName)).put(key, resourceInformation);
//     }
}