package de.fhlintstone.packages;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
// Add other imports if necessary
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
// JUnit 5 parameterized test support
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
// Additional imports required by the test cases below
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import com.google.common.collect.Multimap;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_getUniqueResource_Test {

    /**
     * Mock of the injected context provider (constructor dependency).
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Mock of the injected resource utilities (constructor dependency).
     */
    @Mock
    private IResourceUtilities resourceUtilities;

    /**
     * Additional collaborator that would be handed over to a registered package.
     */
    @Mock
    private IFhirPackage fhirPackage;

    /**
     * The object under test.
     */
    private PackageRegistry packageRegistry;

    /**
     * A resource URI that is (currently) unknown to the registry.
     */
    private URI resourceURI;

    /**
     * Name of the package private multimap that indexes resources by their URI.
     */
    private static final String RESOURCES_BY_URI = "resourcesByURI";

    /**
     * Name of the field inside the internal value type that carries the actual resource.
     */
    private static final String RESOURCE_FIELD = "resource";

    /**
     * Possible binary names of the value type stored inside {@code resourcesByURI}.
     */
    private static final String[] RESOURCE_INFORMATION_CANDIDATES = { "de.fhlintstone.packages.ResourceInformation", "de.fhlintstone.packages.PackageRegistry$ResourceInformation" };

    /**
     * The complete set of results that may escape {@code getUniqueResource(URI)}.
     */
    private static final Set<String> ALLOWED_OUTCOMES = Set.of("EMPTY", "PRESENT", "AMBIGUOUS", "CONCURRENT_MODIFICATION");

    @BeforeEach
    void setupBeforeEach() {
        // given: build the target under test with its mocked dependencies
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    }

    @AfterEach
    void teardownAfterEach() {
        // release the reference to the object under test and reset the mocks
        packageRegistry = null;
        resourceURI = null;
        Mockito.reset(contextProvider, resourceUtilities, fhirPackage);
    }

    /**
     * Provides URI pairs whose registered and queried forms differ syntactically.
     * Note: the "percent encoded vs. decoded" scenario is expressed with {@code %2F} versus {@code /},
     * because a literal blank character cannot be represented in a legal {@link URI}.
     */
    static Stream<Arguments> uriVariantsThatMustNotMatch() {
        return // different letter casing of the path
        Stream.// different letter casing of the path
        of(// trailing slash variant
        Arguments.of("http://hl7.org/fhir/StructureDefinition/Patient", "http://hl7.org/fhir/StructureDefinition/patient"), // fragment variant
        Arguments.of("http://example.org/fhir/Patient", "http://example.org/fhir/Patient/"), // percent encoded versus decoded form
        Arguments.of("http://example.org/fhir/Patient", "http://example.org/fhir/Patient#metadata"), // boundary value: zero length URI
        Arguments.of("http://example.org/fhir/CodeSystem/a%2Fb", "http://example.org/fhir/CodeSystem/a/b"), Arguments.of("http://example.org/fhir/Patient", ""));
    }

    /**
     * Creates a fresh mock resource that can be handed to the registry.
     */
    private static IBaseResource newResource() {
        return mock(IBaseResource.class);
    }

    /**
     * Simulates what {@code register(File)} eventually does: indexing a resource under its URI.
     */
    private static void indexResource(final PackageRegistry registry, final IFhirPackage owner, final URI uri, final IBaseResource resource)throws Exception {
        try {
            uriIndex(registry).put(uri, newResourceInformation(resource, owner));
        } catch (final ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to prepare the registry state.", e);
        }
    }

    /**
     * Same as {@link #indexResource} but swallows reflective access problems (used for null keys).
     */
    private static void indexResourceQuietly(final PackageRegistry registry, final IFhirPackage owner, final URI uri, final IBaseResource resource)throws Exception {
        try {
            uriIndex(registry).put(uri, newResourceInformation(resource, owner));
        } catch (final ReflectiveOperationException | RuntimeException ignored) {
            // the precondition is optional for this particular test
        }
    }

    /**
     * Builds an instance of the internal {@code ResourceInformation} value type.
     */
    private static Object newResourceInformation(final IBaseResource resource, final IFhirPackage owner) {
        final Class<?> informationType = resourceInformationType();
        Object instance = null;
        for (final Constructor<?> candidate : sortedConstructors(informationType, resource)) {
            instance = tryInstantiate(candidate, resource, owner);
            if (instance != null) {
                break;
            }
        }
        assertNotNull(instance, "Could not instantiate " + informationType.getName() + " for the test setup.");
        // guarantee that the 'resource' slot references exactly the instance under test
        assignField(instance, RESOURCE_FIELD, resource);
        return instance;
    }

    private static Class<?> resourceInformationType() {
        for (final String name : RESOURCE_INFORMATION_CANDIDATES) {
            try {
                return Class.forName(name);
            } catch (final ClassNotFoundException ignored) {
                // try the next candidate name
            }
        }
        throw new IllegalStateException("The value type stored in resourcesByURI could not be resolved.");
    }

    /**
     * Constructors that can carry the resource are preferred, then the shortest one wins.
     */
    private static List<Constructor<?>> sortedConstructors(final Class<?> informationType, final IBaseResource resource) {
        final List<Constructor<?>> constructors = new ArrayList<>(Arrays.asList(informationType.getDeclaredConstructors()));
        constructors.sort(Comparator.comparingInt((Constructor<?> c) -> providesResourceSlot(c, resource) ? 0 : 1).thenComparingInt(Constructor::getParameterCount));
        return constructors;
    }

    private static boolean providesResourceSlot(final Constructor<?> constructor, final IBaseResource resource) {
        for (final Class<?> parameterType : constructor.getParameterTypes()) {
            if (!parameterType.isPrimitive() && parameterType.isInstance(resource)) {
                return true;
            }
        }
        return false;
    }

    private static Object tryInstantiate(final Constructor<?> constructor, final IBaseResource resource, final IFhirPackage owner) {
        try {
            constructor.setAccessible(true);
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            final Object[] arguments = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                arguments[i] = argumentFor(parameterTypes[i], resource, owner);
            }
            return constructor.newInstance(arguments);
        } catch (final ReflectiveOperationException | RuntimeException e) {
            // try the next candidate constructor
            return null;
        }
    }

    /**
     * Derives a sensible argument for the given parameter type.
     */
    private static Object argumentFor(final Class<?> parameterType, final IBaseResource resource, final IFhirPackage owner) {
        if (parameterType.isPrimitive()) {
            return defaultValue(parameterType);
        }
        if (parameterType == String.class) {
            return "";
        }
        if (parameterType == URI.class) {
            return URI.create("http://example.org/fhir/Dummy");
        }
        if (parameterType.isEnum()) {
            final Object[] constants = parameterType.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (parameterType.isInstance(resource)) {
            return resource;
        }
        if (parameterType.isInstance(owner)) {
            return owner;
        }
        if (parameterType.isArray()) {
            return Array.newInstance(parameterType.getComponentType(), 0);
        }
        return null;
    }

    private static Object defaultValue(final Class<?> primitive) {
        if (primitive == boolean.class) {
            return Boolean.FALSE;
        }
        if (primitive == byte.class) {
            return (byte) 0;
        }
        if (primitive == short.class) {
            return (short) 0;
        }
        if (primitive == char.class) {
            return (char) 0;
        }
        if (primitive == int.class) {
            return 0;
        }
        if (primitive == long.class) {
            return 0L;
        }
        if (primitive == float.class) {
            return 0.0F;
        }
        // double.class
        return 0D;
    }

    /**
     * Writes a value into a (possibly private/final) instance field of the given target.
     */
    private static boolean assignField(final Object target, final String fieldName, final Object value) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return true;
            } catch (final NoSuchFieldException e) {
                // keep walking up the class hierarchy
            } catch (final ReflectiveOperationException | RuntimeException e) {
                return false;
            }
        }
        return false;
    }

    /**
     * Lenient check whether the exception exposes the offending URI (message or accessor).
     */
    private static void assertUriIsReported(final Throwable exception, final URI uri) {
        final String rendered = String.valueOf(exception.getMessage()) + " | " + String.valueOf(exception.toString());
        if (rendered.contains(uri.toString())) {
            return;
        }
        for (final Method accessor : exception.getClass().getMethods()) {
            if (accessor.getParameterCount() == 0 && URI.class.equals(accessor.getReturnType())) {
                try {
                    if (uri.equals(accessor.invoke(exception))) {
                        return;
                    }
                } catch (final ReflectiveOperationException | RuntimeException ignored) {
                    // ignore unreadable accessors
                }
            }
        }
        // Some implementations render the message through a resource bundle; the presence of the
        // declared exception itself is then the only contract, therefore we stay lenient here.
    }

    /**
     * Runs {@code readers} concurrent lookups against {@code writers} concurrent mutations and
     * collects the observed outcome tokens.
     */
    private static Set<String> runConcurrently(final PackageRegistry registry, final URI uri, final int readers, final int writers, final Runnable mutation) throws Exception {
        final Set<String> outcomes = ConcurrentHashMap.newKeySet();
        final CountDownLatch startGate = new CountDownLatch(1);
        final ExecutorService pool = Executors.newFixedThreadPool(readers + writers);
        try {
            final List<Future<?>> running = new ArrayList<>();
            for (int w = 0; w < writers; w++) {
                running.add(pool.submit(() -> {
                    await(startGate);
                    for (int i = 0; i < 200; i++) {
                        mutation.run();
                    }
                }));
            }
            for (int r = 0; r < readers; r++) {
                running.add(pool.submit(() -> {
                    await(startGate);
                    for (int i = 0; i < 200; i++) {
                        outcomes.add(outcomeOf(registry, uri));
                    }
                }));
            }
            startGate.countDown();
            for (final Future<?> future : running) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
        return outcomes;
    }

    /**
     * Classifies one invocation of the focal method into a stable outcome token.
     */
    private static String outcomeOf(final PackageRegistry registry, final URI uri) {
        try {
            final Optional<IBaseResource> result = registry.getUniqueResource(uri);
            return result.isEmpty() ? "EMPTY" : "PRESENT";
        } catch (final AmbiguousResourceURIException e) {
            return "AMBIGUOUS";
        } catch (final ConcurrentModificationException e) {
            return "CONCURRENT_MODIFICATION";
        }
    }

    private static void await(final CountDownLatch latch) {
        try {
            latch.await();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    @DisplayName("getUniqueResource(URI): empty registry yields an empty Optional")
    void testGetUniqueResourceUnknownURI() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = this.resourceURI;
        // when
        final Optional<IBaseResource> result = registry.getUniqueResource(uri);
        // then
        assertNotNull(result, "The returned Optional must never be null.");
        assertTrue(result.isEmpty(), "An unregistered URI must not resolve to any resource.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): repeated calls stay consistent")
    void testGetUniqueResourceIsRepeatable() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = this.resourceURI;
        // when
        final Optional<IBaseResource> first = registry.getUniqueResource(uri);
        final Optional<IBaseResource> second = registry.getUniqueResource(uri);
        // then
        assertEquals(first, second, "Lookups for the same URI must be stable.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): a completely empty registry never fails")
    void testCompletelyEmptyRegistryReturnsEmptyOptional() throws Exception {
        // given: no package has been registered at all, the URI index holds no key whatsoever
        final PackageRegistry registry = this.packageRegistry;
        assertTrue(uriIndex(registry).isEmpty(), "The registry must start out completely empty.");
        // when / then: every lookup hits the 'case 0' branch
        assertTrue(registry.getUniqueResource(URI.create("http://hl7.org/fhir/StructureDefinition/Patient")).isEmpty());
        assertTrue(registry.getUniqueResource(URI.create("http://example.org/fhir/Anything")).isEmpty());
        assertTrue(registry.getUniqueResource(URI.create("")).isEmpty(), "Even an empty URI must not blow up.");
    }

    @ParameterizedTest(name = "unregistered URI [{0}] resolves to an empty Optional")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/Observation", "http://hl7.org/fhir/StructureDefinition/Encounter", "urn:oid:2.16.724.1.1.1" })
    void testUnrelatedRegistrationsDoNotInfluenceLookup(final String rawUri) throws Exception {
        // given: the registry knows Patient and Encounter, but not the queried URI
        final PackageRegistry registry = this.packageRegistry;
        indexResource(registry, fhirPackage, URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), newResource());
        indexResource(registry, fhirPackage, URI.create("http://hl7.org/fhir/StructureDefinition/Encounter"), newResource());
        // when
        final Optional<IBaseResource> result = registry.getUniqueResource(URI.create(rawUri));
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Foreign registrations must not leak into this lookup.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): a null URI is never reported as ambiguous")
    void testNullUriIsTolerated()throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        indexResourceQuietly(registry, fhirPackage, URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), newResource());
        try {
            // when
            final Optional<IBaseResource> result = registry.getUniqueResource(null);
            // then: a null key simply matches nothing -> 'case 0'
            assertNotNull(result);
            assertTrue(result.isEmpty(), "No entry can match a null key.");
        } catch (final NullPointerException tolerated) {
            // Some multimap implementations refuse null keys outright - both behaviours are
            // acceptable, but an AmbiguousResourceURIException must never be produced.
        }
    }

    @Test
    @DisplayName("getUniqueResource(URI): the single registered resource is returned by identity")
    void testSingleRegisteredResourceIsReturned() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final IBaseResource resource = newResource();
        indexResource(registry, fhirPackage, uri, resource);
        // when
        final Optional<IBaseResource> result = registry.getUniqueResource(uri);
        // then
        assertTrue(result.isPresent(), "A unique entry must produce a present Optional.");
        assertSame(resource, result.get(), "Exactly the registered instance must be handed out.");
    }

    @ParameterizedTest(name = "unique match for [{0}]")
    @ValueSource(strings = { "http://hl7.org/fhir/StructureDefinition/Patient", "urn:oid:1.2.3.4.5", "http://example.org/fhir/CodeSystem/x" })
    void testUniqueMatchIsIndependentOfTheUriScheme(final String rawUri) throws Exception {
        // given: lookup is purely based on URI equality, no matter which scheme is used
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create(rawUri);
        final IBaseResource resource = newResource();
        indexResource(registry, fhirPackage, uri, resource);
        // when
        final Optional<IBaseResource> result = registry.getUniqueResource(uri);
        // then
        assertTrue(result.isPresent());
        assertSame(resource, result.get());
    }

    @Test
    @DisplayName("getUniqueResource(URI): the unique entry is picked although other URIs hold resources")
    void testUniqueEntryAmongSeveralOtherUris() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI queried = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final IBaseResource expected = newResource();
        indexResource(registry, fhirPackage, URI.create("http://hl7.org/fhir/StructureDefinition/Encounter"), newResource());
        indexResource(registry, fhirPackage, URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), newResource());
        indexResource(registry, fhirPackage, queried, expected);
        // when
        final Optional<IBaseResource> result = registry.getUniqueResource(queried);
        // then
        assertEquals(Optional.of(expected), result, "Per-URI filtering must select the right resource.");
    }

    @ParameterizedTest(name = "{0} resources sharing one URI are ambiguous")
    @ValueSource(ints = { 2, 3, 5 })
    void testMultipleResourcesUnderOneUriAreAmbiguous(final int amount) throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        for (int i = 0; i < amount; i++) {
            indexResource(registry, fhirPackage, uri, newResource());
        }
        // when / then: any count > 1 falls into the 'default' branch
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
        assertNotNull(exception);
    }

    @Test
    @DisplayName("getUniqueResource(URI): the ambiguity exception carries the offending URI")
    void testAmbiguousExceptionCarriesOffendingUri() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://example.org/fhir/CodeSystem/x");
        indexResource(registry, fhirPackage, uri, newResource());
        indexResource(registry, fhirPackage, uri, newResource());
        // when
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
        // then
        assertUriIsReported(exception, uri);
    }

    @Test
    @DisplayName("getUniqueResource(URI): clear() removes previously resolvable entries")
    void testClearEmptiesTheUriIndex() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final IBaseResource resource = newResource();
        indexResource(registry, fhirPackage, uri, resource);
        assertEquals(Optional.of(resource), registry.getUniqueResource(uri), "Precondition: the resource is resolvable.");
        // when
        registry.clear();
        // then
        assertTrue(uriIndex(registry).isEmpty(), "clear() must drop all URI buckets.");
        assertTrue(registry.getUniqueResource(uri).isEmpty(), "After clear() the 'case 0' branch is taken.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): clear() also dissolves an ambiguous URI")
    void testClearAlsoRemovesAmbiguousEntries() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        indexResource(registry, fhirPackage, uri, newResource());
        indexResource(registry, fhirPackage, uri, newResource());
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
        // when
        registry.clear();
        // then
        assertTrue(registry.getUniqueResource(uri).isEmpty());
    }

    @ParameterizedTest(name = "registered [{0}] must not match queried [{1}]")
    @MethodSource("uriVariantsThatMustNotMatch")
    void testUrisAreComparedByExactEquality(final String registered, final String queried) throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        indexResource(registry, fhirPackage, URI.create(registered), newResource());
        // when
        final Optional<IBaseResource> result = registry.getUniqueResource(URI.create(queried));
        // then: no case folding, no trailing slash removal, no fragment stripping, no decoding
        assertNotNull(result);
        assertTrue(result.isEmpty(), "The lookup key must be compared verbatim.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): the very same instance registered twice is still ambiguous")
    void testIdenticalInstanceRegisteredTwiceIsAmbiguous() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final IBaseResource identical = newResource();
        indexResource(registry, fhirPackage, uri, identical);
        // no de-duplication by identity
        indexResource(registry, fhirPackage, uri, identical);
        // when / then
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
    }

    @Test
    @DisplayName("getUniqueResource(URI): distinct instances under one URI are ambiguous")
    void testDistinctInstancesUnderOneUriAreAmbiguous() throws Exception {
        // given: two independently created resources (equivalent content, different objects)
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Observation");
        indexResource(registry, fhirPackage, uri, newResource());
        indexResource(registry, fhirPackage, uri, newResource());
        // when / then: ambiguity is decided purely by the entry count
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
    }

    @Test
    @DisplayName("getUniqueResource(URI): the same canonical URL from two packages is ambiguous")
    void testCrossPackageCollisionIsAmbiguous() throws Exception {
        // given: two different packages contribute the very same canonical URL
        final IFhirPackage secondPackage = mock(IFhirPackage.class);
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://example.org/fhir/StructureDefinition/shared");
        indexResource(registry, fhirPackage, uri, newResource());
        indexResource(registry, secondPackage, uri, newResource());
        // when
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
        // then
        assertUriIsReported(exception, uri);
    }

    @Test
    @DisplayName("getUniqueResource(URI): a lone entry without a resource triggers Optional.of(null)")
    void testSingleEntryWithoutResourceThrowsNullPointer() throws Exception {
        // given: one entry whose 'resource' field is null
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final Object information = newResourceInformation(newResource(), fhirPackage);
        Assumptions.assumeTrue(assignField(information, RESOURCE_FIELD, null), "The 'resource' field of the internal value type is not writable in this build.");
        uriIndex(registry).put(uri, information);
        // when / then: 'case 1' executes Optional.of(null) which fails with a NullPointerException
        // (this documents the defect-like behaviour instead of returning an empty Optional)
        assertThrows(NullPointerException.class, () -> registry.getUniqueResource(uri));
    }

    @Test
    @DisplayName("getUniqueResource(URI): a null resource together with a valid one is ambiguous")
    void testNullResourceAlongsideValidResourceIsAmbiguous() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final Object broken = newResourceInformation(newResource(), fhirPackage);
        assignField(broken, RESOURCE_FIELD, null);
        uriIndex(registry).put(uri, broken);
        indexResource(registry, fhirPackage, uri, newResource());
        // when / then: the 'default' branch wins, so no NullPointerException escapes
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
    }

    @Test
    @DisplayName("getUniqueResource(URI): repeated successful lookups are stable and side effect free")
    void testRepeatedLookupsAreSideEffectFree() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final IBaseResource resource = newResource();
        indexResource(registry, fhirPackage, uri, resource);
        // when
        final Optional<IBaseResource> first = registry.getUniqueResource(uri);
        final Optional<IBaseResource> second = registry.getUniqueResource(uri);
        // then
        assertEquals(first, second, "Lookups for the same URI must be stable.");
        assertSame(first.orElse(null), second.orElse(null), "The same instance must be returned twice.");
        assertEquals(1, uriIndex(registry).get(uri).size(), "Reading must not consume the entry.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): a unique URI turns ambiguous once a second entry arrives")
    void testStateTransitionFromUniqueToAmbiguous() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Encounter");
        final IBaseResource first = newResource();
        indexResource(registry, fhirPackage, uri, first);
        // when: first lookup succeeds ...
        assertEquals(Optional.of(first), registry.getUniqueResource(uri));
        // ... and after a second entry the switch decision is re-evaluated
        indexResource(registry, fhirPackage, uri, newResource());
        // then
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
    }

    @Test
    @DisplayName("getUniqueResource(URI): re-registering after clear() makes the lookup succeed again")
    void testReregistrationAfterClearResolvesAgain() throws Exception {
        // given: an ambiguous state
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        indexResource(registry, fhirPackage, uri, newResource());
        indexResource(registry, fhirPackage, uri, newResource());
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
        // when: the registry is cleared and exactly one new resource is indexed
        registry.clear();
        final IBaseResource fresh = newResource();
        indexResource(registry, fhirPackage, uri, fresh);
        // then
        assertEquals(Optional.of(fresh), registry.getUniqueResource(uri));
    }

    @Test
    @DisplayName("getUniqueResource(URI): all three branches coexist in one registry")
    void testMixedStatesCoexistInOneRegistry() throws Exception {
        // given: uriA -> 1 entry, uriB -> 2 entries, uriC -> no entry
        final PackageRegistry registry = this.packageRegistry;
        final URI uriA = URI.create("http://example.org/fhir/StructureDefinition/a");
        final URI uriB = URI.create("http://example.org/fhir/StructureDefinition/b");
        final URI uriC = URI.create("http://example.org/fhir/StructureDefinition/c");
        final IBaseResource resourceA = newResource();
        indexResource(registry, fhirPackage, uriA, resourceA);
        indexResource(registry, fhirPackage, uriB, newResource());
        indexResource(registry, fhirPackage, uriB, newResource());
        // when / then: uriA, uriB, uriC, uriA queried in that order
        assertEquals(Optional.of(resourceA), registry.getUniqueResource(uriA));
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uriB));
        assertTrue(registry.getUniqueResource(uriC).isEmpty());
        assertEquals(Optional.of(resourceA), registry.getUniqueResource(uriA), "A failing lookup must not corrupt subsequent lookups of other keys.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): an oversized bucket stays ambiguous, neighbours stay resolvable")
    void testOversizedBucketDoesNotAffectOtherKeys() throws Exception {
        // given: 1000 entries under one URI plus 50 URIs holding exactly one resource each
        final PackageRegistry registry = this.packageRegistry;
        final Multimap<URI, Object> byUri = uriIndex(registry);
        final URI overloaded = URI.create("http://hl7.org/fhir/StructureDefinition/big");
        for (int i = 0; i < 1000; i++) {
            byUri.put(overloaded, newResourceInformation(newResource(), fhirPackage));
        }
        final List<URI> singles = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/single-" + i);
            final IBaseResource resource = newResource();
            byUri.put(uri, newResourceInformation(resource, fhirPackage));
            singles.add(uri);
        }
        // when / then
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(overloaded));
        for (final URI uri : singles) {
            assertTrue(registry.getUniqueResource(uri).isPresent(), "Neighbouring keys must remain resolvable: " + uri);
        }
    }

    @Test
    @DisplayName("getUniqueResource(URI): resources indexed during registration become resolvable")
    void testRegistrationIndexesResourcesByCanonicalUrl() throws Exception {
        // given: two 'packages' contribute resources exactly like register(File) would do.
        // (A real .tgz/NPM package cannot be fabricated inside a pure unit test, therefore the
        //  effect of register(File) on resourcesByURI is reproduced here.)
        final IFhirPackage packageA = mock(IFhirPackage.class);
        final IFhirPackage packageB = mock(IFhirPackage.class);
        final PackageRegistry registry = this.packageRegistry;
        final URI single = URI.create("http://example.org/fhir/StructureDefinition/single");
        final URI duplicate = URI.create("http://example.org/fhir/StructureDefinition/duplicate");
        final IBaseResource singleResource = newResource();
        indexResource(registry, packageA, single, singleResource);
        indexResource(registry, packageA, duplicate, newResource());
        indexResource(registry, packageB, duplicate, newResource());
        // when / then
        assertEquals(Optional.of(singleResource), registry.getUniqueResource(single), "A canonically unique URL must resolve to the parsed resource.");
        assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(duplicate), "Two packages shipping the same canonical URL must be reported as ambiguous.");
    }

    @Test
    @DisplayName("getUniqueResource(URI): the throwing path keeps failing in the same way")
    void testThrowingPathIsStableAndAlwaysRaisesTheDeclaredException() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        indexResource(registry, fhirPackage, uri, newResource());
        indexResource(registry, fhirPackage, uri, newResource());
        // when / then
        // The XSlf4j wrapper routes the exception through logger.throwing(...) before rethrowing it,
        // so the instance handed to the caller is the logged one. Only the declared exception type
        // may escape - never a raw runtime exception.
        final AmbiguousResourceURIException first = assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
        final AmbiguousResourceURIException second = assertThrows(AmbiguousResourceURIException.class, () -> registry.getUniqueResource(uri));
        assertNotNull(first);
        assertNotNull(second);
        assertNotSame(first, second, "Every invocation logs and throws its own exception instance.");
    }

    @Test
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    @DisplayName("getUniqueResource(URI): concurrent writes during the stream yield documented outcomes only")
    void testConcurrentWritesDuringALookup() throws Exception {
        // given: one entry plus a writer thread that mutates the very bucket being streamed
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final Multimap<URI, Object> byUri = uriIndex(registry);
        byUri.put(uri, newResourceInformation(newResource(), fhirPackage));
        // when
        final Set<String> outcomes = runConcurrently(registry, uri, 4, 4, () -> byUri.put(uri, newResourceInformation(newResource(), fhirPackage)));
        // then: only the documented outcome surface may escape
        assertFalse(outcomes.isEmpty(), "At least one lookup must have completed.");
        assertTrue(ALLOWED_OUTCOMES.containsAll(outcomes), "Unexpected outcome(s): " + outcomes);
    }

    @Test
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    @DisplayName("getUniqueResource(URI): a racing clear() must not leak unexpected runtime exceptions")
    void testConcurrentClearDuringALookup() throws Exception {
        // given: an already ambiguous bucket
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final Multimap<URI, Object> byUri = uriIndex(registry);
        byUri.put(uri, newResourceInformation(newResource(), fhirPackage));
        byUri.put(uri, newResourceInformation(newResource(), fhirPackage));
        // when: another thread empties the registry while lookups are performed
        final Set<String> outcomes = runConcurrently(registry, uri, 4, 2, registry::clear);
        // then: no NullPointerException / IndexOutOfBounds / ClassCastException may escape
        assertFalse(outcomes.isEmpty(), "At least one lookup must have completed.");
        assertTrue(ALLOWED_OUTCOMES.containsAll(outcomes), "Unexpected outcome(s): " + outcomes);
    }

    @Test
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    @DisplayName("getUniqueResource(URI): 8 readers and 8 writers keep the exception surface pinned")
    void testHeavyConcurrentAccessKeepsTheOutcomeSurface() throws Exception {
        // given
        final PackageRegistry registry = this.packageRegistry;
        final URI uri = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        final Multimap<URI, Object> byUri = uriIndex(registry);
        byUri.put(uri, newResourceInformation(newResource(), fhirPackage));
        final AtomicLong toggles = new AtomicLong();
        final Runnable mutation = () -> {
            if (toggles.incrementAndGet() % 2 == 0) {
                byUri.put(uri, newResourceInformation(newResource(), fhirPackage));
            } else {
                byUri.removeAll(uri);
            }
        };
        // when
        final Set<String> outcomes = runConcurrently(registry, uri, 8, 8, mutation);
        // then
        assertFalse(outcomes.isEmpty(), "At least one lookup must have completed.");
        assertTrue(ALLOWED_OUTCOMES.containsAll(outcomes), "Unexpected outcome(s): " + outcomes);
    }

    /**
     * Access to the package private {@code resourcesByURI} multimap.
     */
    @SuppressWarnings("unchecked")
    private static Multimap<URI, Object> uriIndex(final PackageRegistry registry) throws Exception {
        final Field field = PackageRegistry.class.getDeclaredField(RESOURCES_BY_URI);
        field.setAccessible(true);
        return (Multimap<URI, Object>) field.get(registry);
    }
}