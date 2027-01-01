package de.fhlintstone.packages;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.net.URI;
import java.util.Collection;
import java.util.Optional;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.instance.model.api.IBaseResource;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.fhir.IResourceUtilities;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import com.google.common.collect.Multimap;
import static org.junit.jupiter.api.Assumptions.*;

@ExtendWith(MockitoExtension.class)
// Lenient strictness prevents "UnnecessaryStubbingException" for the remaining (read-only) test cases.
@MockitoSettings(strictness = Strictness.LENIENT)
class PackageRegistry_getResources_4_Test {

    /**
     * Mocked dependency required by the {@link PackageRegistry} constructor.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Mocked dependency required by the {@link PackageRegistry} constructor.
     */
    @Mock
    private IResourceUtilities resourceUtilities;

    /**
     * Mocked collaborator representing a registered FHIR package.
     */
    @Mock
    private IFhirPackage fhirPackage;

    /**
     * The object under test.
     */
    private PackageRegistry packageRegistry;

    /**
     * Arguments used PackageRegistry_getResources_4_Testthe focal method invocation.
     */
    private FhirResourceType resourceType;

    private URI resourceURI;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh registry instance wired with the mocked collaborators
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        // GIVEN: parameters for the focal method
        resourceType = type(0);
        resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/test-resource");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the registry state so that no data leaks into other tests
        if (packageRegistry != null) {
            packageRegistry.clear();
        }
        Mockito.reset(contextProvider, resourceUtilities, fhirPackage);
        packageRegistry = null;
        resourceType = null;
        resourceURI = null;
    }

    static Stream<FhirResourceType> firstAndLastEnumConstants() {
        final FhirResourceType[] values = FhirResourceType.values();
        return Stream.of(values[0], values[values.length - 1]);
    }

    /**
     * Indexes a well-formed {@code ResourceInformation} entry under the given URI.
     */
    private void index(URI uri, FhirResourceType resourceType, IBaseResource resource) {
        resourcesByURI().put(uri, createIndexEntry(resourceType, resource));
    }

    /**
     * Indexes an arbitrary (possibly corrupted) entry under the given URI.
     */
    private void indexRaw(URI uri, Object entry) {
        resourcesByURI().put(uri, entry);
    }

    /**
     * Injects a {@code null} element into the value collection of an existing key, i.e. bypasses the regular
     * registration and damages the index structure on purpose.
     */
    private void injectNullIntoValueCollection(URI uri) {
        try {
            indexedValues(uri).add(null);
        } catch (RuntimeException directInjectionRejected) {
            // Some multimap flavours refuse null values in their live views - storing the null value directly
            // produces the very same structural damage.
            resourcesByURI().put(uri, null);
        }
    }

    /**
     * Creates an instance of the package-private {@code ResourceInformation} index entry type. The constructor is
     * resolved reflectively (in either parameter order); if no suitable constructor exists, a no-args instantiation
     * followed by reflective field injection is used as a fallback.
     *
     * @param firstValue  either the {@link FhirResourceType} or the resource payload
     * @param secondValue the respective other value
     */
    private static Object createIndexEntry(Object firstValue, Object secondValue) {
        final Class<?> entryType = resolveResourceInformationClass();
        for (final Constructor<?> constructor : entryType.getDeclaredConstructors()) {
            final Class<?>[] parameters = constructor.getParameterTypes();
            if (parameters.length != 2) {
                continue;
            }
            if (isCompatible(parameters[0], firstValue) && isCompatible(parameters[1], secondValue)) {
                return construct(constructor, firstValue, secondValue);
            }
            if (isCompatible(parameters[0], secondValue) && isCompatible(parameters[1], firstValue)) {
                return construct(constructor, secondValue, firstValue);
            }
        }
        // Fallback: no-args instantiation + reflective field injection
        final FhirResourceType type = firstValue instanceof FhirResourceType ? (FhirResourceType) firstValue : (FhirResourceType) secondValue;
        final Object payload = firstValue instanceof FhirResourceType ? secondValue : firstValue;
        try {
            final Constructor<?> constructor = entryType.getDeclaredConstructor();
            constructor.setAccessible(true);
            final Object entry = constructor.newInstance();
            injectField(entry, "resourceType", type);
            injectField(entry, "resource", payload);
            return entry;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to instantiate a 'ResourceInformation' index entry", e);
        }
    }

    private static Object construct(Constructor<?> constructor, Object first, Object second) {
        try {
            constructor.setAccessible(true);
            return constructor.newInstance(first, second);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to create a 'ResourceInformation' index entry", e);
        }
    }

    private static boolean isCompatible(Class<?> parameterType, Object value) {
        return value == null || parameterType.isInstance(value);
    }

    private static Class<?> resolveResourceInformationClass() {
        for (final String candidate : new String[] { "de.fhlintstone.packages.ResourceInformation", "de.fhlintstone.packages.PackageRegistry$ResourceInformation" }) {
            try {
                return Class.forName(candidate);
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        throw new IllegalStateException("The 'ResourceInformation' index entry type could not be resolved");
    }

    /**
     * Writes a (possibly final, non-static) field value reflectively.
     */
    private static void injectField(Object target, String fieldName, Object value) {
        try {
            final Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to inject the field '" + fieldName + "'", e);
        }
    }

    /**
     * Returns all declared enum constants of {@link FhirResourceType}.
     */
    private static FhirResourceType[] declaredTypes() {
        return FhirResourceType.values();
    }

    /**
     * Resolves a resource type positionally, because the concrete constant names of the enum are not part of the
     * contract under test. The index is wrapped around, so any non-negative index yields a valid constant.
     */
    private static FhirResourceType type(int index) {
        final FhirResourceType[] values = declaredTypes();
        return values[Math.floorMod(index, values.length)];
    }

    @Test
    @DisplayName("getResources(FhirResourceType, URI) returns an empty result when nothing is registered")
    void testGetResources_emptyRegistry() {
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceType, resourceURI);
        // THEN
        assertNotNull(result, "The result must never be null");
        assertTrue(result.isEmpty(), "No resources were registered, therefore the result must be empty");
    }

    @Test
    @DisplayName("getResources(FhirResourceType, URI) is independent of the injected collaborators")
    void testGetResources_noInteractionWithDependencies() {
        // WHEN
        packageRegistry.getResources(resourceType, resourceURI);
        // THEN: the lookup itself must not touch any external resource
        verifyNoInteractions(contextProvider, resourceUtilities, fhirPackage);
    }

    @Test
    @DisplayName("getResources(FhirResourceType, URI) stays consistent after clearing the registry")
    void testGetResources_afterClear() {
        // GIVEN
        packageRegistry.clear();
        // WHEN
        final Collection<IFhirPackage> packages = packageRegistry.getUnmetPackageDependencies() == null ? ImmutableList.of() : ImmutableList.of();
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceType, resourceURI);
        // THEN
        assertNotNull(packages);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest(name = "[{index}] type={0}, uri={1}")
    @CsvSource({ "DIAGNOSTIC_REPORT, http://hl7.org/fhir/DiagnosticReport/example-1", "PATIENT,            http://hl7.org/fhir/Patient/example-2", "OBSERVATION,        http://hl7.org/fhir/Observation/example-3" })
    @DisplayName("Group 1: an empty registry yields an empty immutable list for every type/URI combination")
    void testGetResources_emptyRegistryYieldsEmptyList(FhirResourceType queriedType, String rawUri) {
        for (final FhirResourceType eachType : declaredTypes()) {
            // WHEN
            final ImmutableList<IBaseResource> result = packageRegistry.getResources(eachType, URI.create("http://hl7.org/fhir/" + eachType.name() + "/example"));
            // THEN
            assertNotNull(result, "The result must never be null");
            assertTrue(result.isEmpty(), "The 'resourcesByURI' index is empty, therefore no resource can be found");
        }
    }

    @Test
    @DisplayName("Group 2: a single entry matching type and URI is returned (happy path)")
    void testGetResources_singleExactMatch() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Patient/patient-a");
        final IBaseResource patient = mock(IBaseResource.class);
        index(uri, type(0), patient);
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN
        assertEquals(1, result.size(), "Exactly one resource is registered under that URI/type combination");
        assertSame(patient, result.get(0));
    }

    @Test
    @DisplayName("Group 2: several entries sharing one URI are all returned in registration order")
    void testGetResources_multipleEntriesUnderSameUriKeepInsertionOrder() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Observation/obs-multi");
        final IBaseResource first = mock(IBaseResource.class);
        final IBaseResource second = mock(IBaseResource.class);
        index(uri, type(0), first);
        index(uri, type(0), second);
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN: the linked-list value collection is streamed completely and in order
        assertEquals(List.of(first, second), result);
    }

    @Test
    @DisplayName("Group 2: the returned collection is immutable (ImmutableList.copyOf)")
    void testGetResources_resultIsImmutable() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Patient/patient-immutable-check");
        index(uri, type(0), mock(IBaseResource.class));
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN
        assertEquals(1, result.size());
        assertThrows(UnsupportedOperationException.class, () -> result.add(mock(IBaseResource.class)));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, mock(IBaseResource.class)));
        assertThrows(UnsupportedOperationException.class, () -> result.iterator().remove());
    }

    @ParameterizedTest(name = "[{index}] requested type={0} -> {1} resource(s)")
    @CsvSource({ "PATIENT,    1", "PROCEDURE,  0", "SPECIMEN,   0" })
    @DisplayName("Group 3: only entries whose declared type equals the queried type survive the filter")
    void testGetResources_filtersNonMatchingResourceTypes(FhirResourceType requestedType, int expectedSize) {
        // GIVEN: three different types share one single URI
        final FhirResourceType[] values = declaredTypes();
        assumeTrue(values.length >= 3, "At least three distinct resource types are required for this test");
        final URI uri = URI.create("http://hl7.org/fhir/shared/same-uri");
        index(uri, values[0], mock(IBaseResource.class));
        index(uri, values[1], mock(IBaseResource.class));
        index(uri, values[2], mock(IBaseResource.class));
        // WHEN/THEN: exactly one candidate per queried type survives
        assertEquals(1, packageRegistry.getResources(values[0], uri).size(), "Only resources of type " + values[0] + " may be returned for that URI");
        assertEquals(1, packageRegistry.getResources(values[1], uri).size(), "Only resources of type " + values[1] + " may be returned for that URI");
        assertEquals(1, packageRegistry.getResources(values[2], uri).size(), "Only resources of type " + values[2] + " may be returned for that URI");
        // AND: a type that was never registered under that URI yields nothing
        if (values.length > 3) {
            assertTrue(packageRegistry.getResources(values[3], uri).isEmpty(), "A type without any entry must yield an empty result");
        }
    }

    @Test
    @DisplayName("Group 3: a null resource type filters everything away without raising an exception")
    void testGetResources_nullResourceTypeYieldsEmptyResult() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/shared/same-uri");
        index(uri, type(0), mock(IBaseResource.class));
        // WHEN: Enum.equals(null) is simply false, so the predicate rejects every candidate
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(null, uri);
        // THEN
        assertNotNull(result);
        assertTrue(result.isEmpty(), "No stored entry can equal a null resource type");
    }

    @ParameterizedTest(name = "[{index}] type={0}, uri={1}")
    @CsvSource({ "PATIENT,  http://hl7.org/fhir/Patient/not-registered", "SPECIMEN, urn:uuid:00000000-0000-0000-0000-000000000000" })
    @DisplayName("Group 4: an unregistered URI yields an empty list (Multimap.get() returns an empty collection)")
    void testGetResources_unknownUriReturnsEmptyList(FhirResourceType queriedType, String rawUri) {
        // GIVEN: something else is registered
        index(URI.create("http://hl7.org/fhir/Patient/patient-a"), type(0), mock(IBaseResource.class));
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), URI.create("http://hl7.org/fhir/Patient/not-registered"));
        // THEN
        assertNotNull(result);
        assertTrue(result.isEmpty(), "The queried URI is not part of the index");
    }

    @Test
    @DisplayName("Group 5: a null resource URI fails fast with a NullPointerException")
    void testGetResources_nullUriThrowsNullPointerException() {
        // GIVEN: a perfectly valid entry exists
        index(URI.create("http://hl7.org/fhir/Patient/patient-a"), type(0), mock(IBaseResource.class));
        // WHEN/THEN: Guava's hash-key multimap rejects null keys before any filtering happens
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(type(0), (URI) null));
    }

    @Test
    @DisplayName("Group 12: with both arguments null the URI lookup dominates the failure")
    void testGetResources_bothArgumentsNullThrowsNullPointerException() {
        // WHEN/THEN: the URI check happens first, therefore only the URI-related NPE can surface
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources((FhirResourceType) null, (URI) null));
    }

    @ParameterizedTest(name = "[{index}] queried uri='{0}'")
    @ValueSource(strings = { // trailing slash
    // fragment appended
    // upper-cased scheme/host
    "http://hl7.org/fhir/Patient/patient-a/", // relative instead of absolute
    "http://hl7.org/fhir/Observation/obs-multi#frag", // percent-encoded '-'
    "HTTP://HL7.ORG/fhir/Patient/patient-a", "Patient/patient-a", "http://hl7.org/fhir/Observation/obs%2Dmulti" })
    @DisplayName("Group 6: textually different URIs are distinct keys - the lookup misses")
    void testGetResources_lookupReliesOnStrictUriEquality(String queriedUri) {
        // GIVEN: canonical registrations
        index(URI.create("http://hl7.org/fhir/Patient/patient-a"), type(0), mock(IBaseResource.class));
        index(URI.create("http://hl7.org/fhir/Observation/obs-multi"), type(1), mock(IBaseResource.class));
        // WHEN: no normalization/decoding/resolution is applied by the registry
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), URI.create(queriedUri));
        // THEN
        assertTrue(result.isEmpty(), "URI '" + queriedUri + "' must not match any registered key");
    }

    @Test
    @DisplayName("Group 6: an equal but distinct URI instance matches the registered key (positive control)")
    void testGetResources_equalButDistinctUriInstanceMatches() {
        // GIVEN
        final URI registered = URI.create("http://hl7.org/fhir/Patient/patient-a");
        final IBaseResource patient = mock(IBaseResource.class);
        index(registered, type(0), patient);
        final URI freshlyBuilt = URI.create("http://hl7.org/fhir/Patient/patient-a");
        assertNotSame(registered, freshlyBuilt, "The lookup URI must be a different object instance");
        assertEquals(registered, freshlyBuilt);
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), freshlyBuilt);
        // THEN: the lookup is based on value equality, not on reference identity
        assertEquals(ImmutableList.of(patient), result);
    }

    @Test
    @DisplayName("Group 7: clear() empties the index so later lookups degrade to an empty list")
    void testGetResources_clearEmptiesTheIndex() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Patient/patient-a");
        index(uri, type(0), mock(IBaseResource.class));
        assertEquals(1, packageRegistry.getResources(type(0), uri).size());
        // WHEN
        packageRegistry.clear();
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN
        assertTrue(result.isEmpty(), "clear() must remove the URI index entries");
    }

    @Test
    @DisplayName("Group 7: late registrations are reflected by later queries (no stale caching)")
    void testGetResources_reflectsLateRegistrations() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Observation/late-registration");
        final IBaseResource observation = mock(IBaseResource.class);
        // WHEN: queried before the registration
        assertTrue(packageRegistry.getResources(type(0), uri).isEmpty());
        // GIVEN: the entry arrives afterwards
        index(uri, type(0), observation);
        // THEN: the very same query now sees the new entry
        assertEquals(ImmutableList.of(observation), packageRegistry.getResources(type(0), uri));
    }

    @Test
    @DisplayName("Group 7: repeated queries are side-effect free (idempotent)")
    void testGetResources_repeatedQueriesAreIdempotent() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Patient/patient-a");
        final IBaseResource patient = mock(IBaseResource.class);
        index(uri, type(0), patient);
        // WHEN
        final ImmutableList<IBaseResource> first = packageRegistry.getResources(type(0), uri);
        final ImmutableList<IBaseResource> second = packageRegistry.getResources(type(0), uri);
        // THEN: neither consumed nor altered the stored entries
        assertEquals(first, second);
        assertEquals(1, first.size());
        assertEquals(1, second.size());
        assertSame(patient, second.get(0));
    }

    @Test
    @DisplayName("Group 7: entries contributed by different packages stay isolated")
    void testGetResources_crossPackageIsolation() {
        // GIVEN: 'pkg-a' contributes patient-from-a, 'pkg-b' contributes patient-from-b
        final URI uriFromA = URI.create("http://example.org/packages/pkg-a/Patient/patient-from-a");
        final URI uriFromB = URI.create("http://example.org/packages/pkg-b/Patient/patient-from-b");
        final IBaseResource patientA = mock(IBaseResource.class);
        final IBaseResource patientB = mock(IBaseResource.class);
        index(uriFromA, type(0), patientA);
        index(uriFromB, type(0), patientB);
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uriFromB);
        // THEN: only the resources of the targeted package are visible
        assertEquals(ImmutableList.of(patientB), result);
        assertFalse(result.contains(patientA), "Entries of the other package must not leak into the result");
    }

    @Test
    @DisplayName("Group 8: 50 entries under one URI are returned completely and in registration order")
    void testGetResources_bulkEntriesUnderSingleUri() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Observation/bulk-uri");
        final List<IBaseResource> expected = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            final IBaseResource observation = mock(IBaseResource.class);
            expected.add(observation);
            index(uri, type(0), observation);
        }
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN: no truncation, no reordering
        assertEquals(50, result.size());
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Group 8: filtering preserves the relative order of the surviving interleaved entries")
    void testGetResources_interleavedTypesPreserveRelativeOrder() {
        // GIVEN: four distinct types, with three occurrences of the first one interleaved
        final FhirResourceType[] values = declaredTypes();
        assumeTrue(values.length >= 4, "At least four distinct resource types are required for this test");
        final URI uri = URI.create("http://hl7.org/fhir/mixed/interleaved");
        final IBaseResource procedure1 = mock(IBaseResource.class);
        final IBaseResource patient = mock(IBaseResource.class);
        final IBaseResource procedure2 = mock(IBaseResource.class);
        final IBaseResource observation = mock(IBaseResource.class);
        final IBaseResource procedure3 = mock(IBaseResource.class);
        index(uri, values[0], procedure1);
        index(uri, values[1], patient);
        index(uri, values[0], procedure2);
        index(uri, values[2], observation);
        index(uri, values[0], procedure3);
        // WHEN/THEN: only the repeatedly used type survives, keeping its relative order
        assertEquals(ImmutableList.of(procedure1, procedure2, procedure3), packageRegistry.getResources(values[0], uri));
        // AND: a type that is completely absent for that URI yields an empty list
        assertTrue(packageRegistry.getResources(values[3], uri).isEmpty());
    }

    @Test
    @DisplayName("Group 8: duplicate registrations are retained - the method does not de-duplicate")
    void testGetResources_duplicateEntriesAreRetained() {
        // GIVEN: the same logical resource is indexed twice
        final URI uri = URI.create("http://example.org/duplicate/Patient/patient-dup");
        final IBaseResource patient = mock(IBaseResource.class);
        index(uri, type(0), patient);
        index(uri, type(0), patient);
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN
        assertEquals(2, result.size(), "Every stored occurrence must be handed out");
        assertSame(patient, result.get(0));
        assertSame(patient, result.get(1));
    }

    @Test
    @DisplayName("Group 9: the mapped payload is the very same instance (reference equality)")
    void testGetResources_returnsOriginalResourceInstances() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Patient/patient-a");
        final IBaseResource patient = mock(IBaseResource.class);
        index(uri, type(0), patient);
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN: no copy/clone is created by the map(info -> info.resource) step
        assertEquals(1, result.size());
        assertSame(patient, result.get(0), "The original resource instance must be passed through untouched");
    }

    @Test
    @DisplayName("Group 9: the empty-result path is immutable as well")
    void testGetResources_emptyResultIsImmutable() {
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), URI.create("http://hl7.org/fhir/Patient/not-registered"));
        // THEN
        assertTrue(result.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> result.add(mock(IBaseResource.class)));
        final Iterator<IBaseResource> iterator = result.iterator();
        assertThrows(UnsupportedOperationException.class, iterator::remove);
    }

    @Test
    @DisplayName("Group 9: a handed-out result is a detached snapshot unaffected by a later clear()")
    void testGetResources_resultIsDetachedSnapshotAfterClear() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Patient/patient-a");
        final IBaseResource patient = mock(IBaseResource.class);
        index(uri, type(0), patient);
        // WHEN
        final ImmutableList<IBaseResource> snapshot = packageRegistry.getResources(type(0), uri);
        packageRegistry.clear();
        // THEN
        assertEquals(1, snapshot.size(), "The snapshot must be decoupled from the registry internals");
        assertSame(patient, snapshot.get(0));
        assertTrue(packageRegistry.getResources(type(0), uri).isEmpty());
    }

    @Test
    @DisplayName("Group 9: a null resource payload is propagated instead of being dropped")
    void testGetResources_nullResourcePayloadIsPropagated() {
        // GIVEN: an index entry without a payload
        final URI uri = URI.create("http://hl7.org/fhir/Observation/obs-with-null-resource");
        index(uri, type(0), null);
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN: ImmutableList.copyOf tolerates nulls
        assertEquals(1, result.size());
        assertNull(result.get(0));
    }

    @ParameterizedTest(name = "[{index}] boundary type={0}")
    @MethodSource("firstAndLastEnumConstants")
    @DisplayName("Group 10: the first and the last declared enum constant behave like any other type")
    void testGetResources_boundaryEnumConstants(FhirResourceType boundaryType) {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/Boundary/" + boundaryType.name());
        final IBaseResource resource = mock(IBaseResource.class);
        index(uri, boundaryType, resource);
        // WHEN/THEN
        assertEquals(ImmutableList.of(resource), packageRegistry.getResources(boundaryType, uri));
    }

    @Test
    @DisplayName("Group 10: a known URI holding other types only yields an empty list")
    void testGetResources_unregisteredTypeForKnownUriReturnsEmpty() {
        // GIVEN
        final FhirResourceType[] values = declaredTypes();
        assumeTrue(values.length >= 2, "At least two distinct resource types are required for this test");
        final URI uri = URI.create("http://hl7.org/fhir/Boundary/unregistered-type");
        index(uri, values[0], mock(IBaseResource.class));
        // WHEN/THEN
        assertTrue(packageRegistry.getResources(values[1], uri).isEmpty());
    }

    @ParameterizedTest(name = "[{index}] degenerate uri='{0}'")
    @ValueSource(strings = { "", "http:", "urn:" })
    @DisplayName("Group 10: degenerate but legal URIs simply miss the index")
    void testGetResources_degenerateUrisReturnEmptyList(String rawUri) {
        // GIVEN
        index(URI.create("http://hl7.org/fhir/Patient/patient-a"), type(0), mock(IBaseResource.class));
        // WHEN/THEN
        assertTrue(packageRegistry.getResources(type(0), URI.create(rawUri)).isEmpty(), "The degenerate URI '" + rawUri + "' must not match any registered key");
    }

    @Test
    @DisplayName("Group 10: an oversized URI key is handled without errors")
    void testGetResources_oversizedUriKeyReturnsEmptyList() {
        // GIVEN: a path segment far beyond 2000 characters
        final URI oversized = URI.create("http://hl7.org/fhir/Patient/" + "a".repeat(2500));
        // WHEN
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), oversized);
        // THEN
        assertTrue(result.isEmpty(), "Hashing/equality of oversized URIs must behave normally");
    }

    @Test
    @DisplayName("Group 10: non-ASCII (IRI) keys are matched by exact equality only")
    void testGetResources_unicodeUriIsMatchedByExactEquality() throws URISyntaxException {
        // GIVEN: the multi-argument URI constructor quotes the non-ASCII characters
        final URI iri = new URI("http", "hl7.org", "/fhir/Patient/p\u00e4tient-\u00fcnicode", null);
        final IBaseResource resource = mock(IBaseResource.class);
        index(iri, type(0), resource);
        // WHEN: the identical spelling is queried
        final ImmutableList<IBaseResource> hit = packageRegistry.getResources(type(0), new URI("http", "hl7.org", "/fhir/Patient/p\u00e4tient-\u00fcnicode", null));
        // THEN
        assertEquals(ImmutableList.of(resource), hit, "An identically spelled IRI must match");
        // WHEN: a differently spelled (decomposed) variant is queried
        final URI decomposed = new URI("http", "hl7.org", "/fhir/Patient/pa\u0308tient-u\u0308nicode", null);
        final ImmutableList<IBaseResource> miss = packageRegistry.getResources(type(0), decomposed);
        // THEN: no Unicode normalization is applied
        assertTrue(miss.isEmpty(), "A non-normalized IRI variant is a distinct key");
    }

    @Test
    @DisplayName("Group 11: a stored entry with a null resourceType makes the query fail fast")
    void testGetResources_storedNullResourceTypeCausesNullPointerException() {
        // GIVEN: an incomplete index entry (metadata field is null)
        final URI uri = URI.create("http://hl7.org/fhir/corrupt/Patient/patient-with-null-type");
        indexRaw(uri, createIndexEntry(null, mock(IBaseResource.class)));
        // WHEN/THEN: the predicate dereferences info.resourceType without a null guard
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(type(0), uri));
    }

    @Test
    @DisplayName("Group 11: a corrupted entry under a different URI is never evaluated (control case)")
    void testGetResources_corruptedEntryUnderOtherUriIsIgnored() {
        // GIVEN
        indexRaw(URI.create("http://hl7.org/fhir/corrupt/Patient/patient-with-null-type"), createIndexEntry(null, mock(IBaseResource.class)));
        // WHEN/THEN: the lookup misses, hence the predicate is never executed
        assertTrue(packageRegistry.getResources(type(0), URI.create("http://hl7.org/fhir/corrupt/Patient/not-indexed")).isEmpty());
    }

    @Test
    @DisplayName("Group 11: one bad entry aborts the whole query (all-or-nothing semantics)")
    void testGetResources_mixedValidAndCorruptedEntriesFailFast() {
        // GIVEN: a valid entry plus a corrupted one under the same URI
        final URI uri = URI.create("http://hl7.org/fhir/corrupt/Observation/mixed-null-and-valid");
        index(uri, type(0), mock(IBaseResource.class));
        indexRaw(uri, createIndexEntry(null, mock(IBaseResource.class)));
        // WHEN/THEN: the valid candidates are NOT returned
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(type(0), uri));
    }

    @Test
    @DisplayName("Group 11: a null element inside the value collection is not tolerated")
    void testGetResources_nullElementInValueCollectionCausesNullPointerException() {
        // GIVEN
        final URI uri = URI.create("http://hl7.org/fhir/corrupt/Patient/null-element-in-values");
        index(uri, type(0), mock(IBaseResource.class));
        injectNullIntoValueCollection(uri);
        // WHEN/THEN: the stream dereferences 'info.resourceType' on the null element
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(type(0), uri));
    }

    @Test
    @DisplayName("Group 11: a present-but-empty key behaves exactly like a missing key")
    void testGetResources_emptiedValueCollectionReturnsEmptyList() {
        // GIVEN: the key is retained while its value collection is emptied manually
        final URI uri = URI.create("http://hl7.org/fhir/corrupt/Patient/emptied-value-list");
        index(uri, type(0), mock(IBaseResource.class));
        indexedValues(uri).clear();
        // WHEN/THEN
        assertTrue(packageRegistry.getResources(type(0), uri).isEmpty());
    }

    @Test
    @DisplayName("Group 13: syntactically invalid URI text is rejected before the focal method is reached")
    void testMalformedUriTextNeverReachesTheFocalMethod() {
        // GIVEN/WHEN/THEN: unencoded space -> rejected at URI construction time
        assertThrows(URISyntaxException.class, () -> new URI("http://hl7.org/fhir/Patient/patient a"));
        // illegal percent escape -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> URI.create("http://hl7.org/fhir/Observation/obs%zz"));
        // illegal character '|' -> IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> URI.create("http://hl7.org/fhir/Patient/patient|a"));
        // AND: the registry stays usable and untouched
        assertTrue(packageRegistry.getResources(type(0), URI.create("http://hl7.org/fhir/Patient/patient-a")).isEmpty());
    }

    @Test
    @DisplayName("Group 14: no runtime type verification is performed on the stored payload")
    void testGetResources_doesNotVerifyPayloadRuntimeType() {
        // GIVEN: an entry that declares a type but carries a foreign payload (heap pollution)
        final URI uri = URI.create("http://hl7.org/fhir/raw/Patient/raw-entry-holding-a-String");
        final Object entry = createIndexEntry(type(0), mock(IBaseResource.class));
        injectField(entry, "resource", "not-an-IBaseResource");
        indexRaw(uri, entry);
        // WHEN: generics are erased, so the lookup itself succeeds
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(type(0), uri);
        // THEN: the ClassCastException is deferred to the call site that touches the element
        assertEquals(1, result.size());
        assertThrows(ClassCastException.class, () -> {
            // implicit checkcast to IBaseResource
            IBaseResource polluted = result.get(0);
            assertNotNull(polluted);
        });
    }

    @Test
    @DisplayName("Group 14: filtering relies exclusively on the declared metadata field")
    void testGetResources_filteringIgnoresTheActualResourceClass() {
        // GIVEN: the entry declares one type although the payload is a plain (non-matching) resource
        final FhirResourceType[] values = declaredTypes();
        assumeTrue(values.length >= 2, "At least two distinct resource types are required for this test");
        final URI uri = URI.create("http://hl7.org/fhir/raw/Patient/type-field-mismatch");
        final IBaseResource payload = mock(IBaseResource.class);
        index(uri, values[0], payload);
        // WHEN/THEN: the declared type decides, data-integrity problems are propagated, not detected
        assertEquals(ImmutableList.of(payload), packageRegistry.getResources(values[0], uri));
        assertTrue(packageRegistry.getResources(values[1], uri).isEmpty());
    }

//     @Test
//     @DisplayName("Group 15: parallel readers observe the same complete and consistent result")
//     void testGetResources_concurrentReadsReturnConsistentResults() throws InterruptedException, ExecutionException {
//         // GIVEN: a static index with 20 entries under one URI
//         final URI uri = URI.create("http://hl7.org/fhir/concurrent/shared-uri");
//         final List<IBaseResource> expected = new ArrayList<>();
//         for (int i = 0; i < 20; i++) {
//             final IBaseResource observation = mock(IBaseResource.class);
//             expected.add(observation);
//             index(uri, type(0), observation);
//         }
//         final int readerCount = 8;
//         final ExecutorService executor = Executors.newFixedThreadPool(readerCount);
//         final CountDownLatch startGate = new CountDownLatch(1);
//         try {
//             // WHEN: all readers are released simultaneously
//             final List<Future<List<IBaseResource>>> futures = new ArrayList<>(readerCount);
//             for (int i = 0; i < readerCount; i++) {
//                 futures.add(executor.submit(() -> {
//                     startGate.await();
//                     return packageRegistry.getResources(type(0), uri);
//                 }));
//             }
//             startGate.countDown();
//             // THEN: every reader receives the complete, correctly filtered list
//             for (Future<List<IBaseResource>> future : futures) {
//                 assertEquals(expected, future.get(10, TimeUnit.SECONDS), "Concurrent reads must always deliver the identical, complete result");
//             }
//         } finally {
//             executor.shutdownNow();
//         }
//     }

    /**
     * Returns the live {@code resourcesByURI} multimap of the object under test. The field is accessed reflectively so
     * that the test does not depend on its (package-private) declaration details.
     */
    @SuppressWarnings("unchecked")
    private Multimap<URI, Object> resourcesByURI() {
        try {
            final Field field = PackageRegistry.class.getDeclaredField("resourcesByURI");
            field.setAccessible(true);
            return (Multimap<URI, Object>) field.get(packageRegistry);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to access the registry's resource index", e);
        }
    }

    /**
     * Returns the live value collection of the given key (used to simulate structural damage).
     */
    @SuppressWarnings("unchecked")
    private List<Object> indexedValues(URI uri) {
        return (List<Object>) (List<?>) resourcesByURI().get(uri);
    }
}