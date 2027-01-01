package de.fhlintstone.packages;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.util.Optional;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import com.google.common.collect.Multimap;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_getPackageOfResource_Test {

    // Dependencies of the target class
    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IResourceUtilities resourceUtilities;

    @Mock
    private IFhirPackage fhirPackage;

    // Object under test
    private PackageRegistry packageRegistry;

    /**
     * Maps every generated {@link IFhirPackage} test double onto its canonical name.
     * It is used by the dynamic proxies to implement either value or identity semantics.
     */
    private final Map<Object, String> packageNames = new IdentityHashMap<>();

    /**
     * Number of entries used by the "scale" test group.
     */
    private static final int LARGE_REGISTRY_SIZE = 1000;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the target class for every test using its public constructor
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset all mocks so that no state leaks into the next test
        Mockito.reset(contextProvider, resourceUtilities, fhirPackage);
        packageRegistry = null;
    }

    static Stream<Arguments> nearMissUriProvider() {
        return // registry contains another resource only
        Stream.// registry contains another resource only
        of(// exact-key lookup: a path segment differing only in case is not matched
        Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Observation"), URI.create("http://hl7.org/fhir/StructureDefinition/Patient")), // an additional path segment produces a different key
        Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), URI.create("http://hl7.org/fhir/StructureDefinition/patient")), Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), URI.create("http://hl7.org/fhir/StructureDefinition/Patient/x历史记录")));
    }

    static Stream<Arguments> uniqueOwnerProvider() {
        return Stream.of(Arguments.of(URI.create("http://hl7.org/fhir/StructureDefinition/Patient.json"), 1), Arguments.of(URI.create("http://example.org/fhir/ValueSet/foo"), 2), Arguments.of(URI.create("http://example.org/fhir/CodeSystem/bar"), 3));
    }

    static Stream<Arguments> ambiguousOwnerProvider() {
        return // exactly two owners
        Stream.// exactly two owners
        of(// more than two owners - the guard is a strict "> 1"
        Arguments.of(URI.create("http://example.org/fhir/StructureDefinition/Duplicate"), Arrays.asList("pkgA", "pkgB")), // duplicates of one package combined with a second owner -> set size 2
        Arguments.of(URI.create("http://example.org/fhir/StructureDefinition/Triple"), Arrays.asList("pkgA", "pkgB", "pkgC")), Arguments.of(URI.create("http://example.org/fhir/StructureDefinition/Mixed"), Arrays.asList("pkgA", "pkgA", "pkgB")));
    }

    static Stream<Arguments> uriKeySemanticsProvider() {
        final String patientJson = "http://example.org/fhir/StructureDefinition/Patient.json";
        return // fragment component makes the URI a different key
        Stream.// fragment component makes the URI a different key
        of(// query component participates in the lookup
        Arguments.of(patientJson, patientJson + "#Patient", false), // URI equality is case sensitive for scheme and authority
        Arguments.of(patientJson, patientJson + "?version=1.0", false), // percent-encoded representations are compared verbatim (no URL decoding)
        Arguments.of(patientJson, "HTTP://EXAMPLE.ORG/fhir/StructureDefinition/Patient.json", false), // opaque / non hierarchical URNs are supported as keys
        Arguments.of("http://example.org/fhir/StructureDefinition/Patient%20Name", "http://example.org/fhir/StructureDefinition/Patient%2520Name", false), Arguments.of("urn:oid:1.2.36.14659", "urn:oid:1.2.36.14659", true));
    }

    /**
     * Registers a resource URI together with its owning package in the private multimap.
     */
    private void registerResource(final URI resourceURI, final IFhirPackage owner) throws Exception {
        resourcesByURI().put(resourceURI, newResourceInformation(owner));
    }

    /**
     * Fills the registry with {@value #LARGE_REGISTRY_SIZE} distinct URIs / unique packages.
     */
    private Map<URI, IFhirPackage> populateLargeRegistry() throws Exception {
        final Map<URI, IFhirPackage> registered = new LinkedHashMap<>();
        for (int i = 0; i < LARGE_REGISTRY_SIZE; i++) {
            final URI uri = URI.create(String.format("http://example.org/fhir/StructureDefinition/Resource_%04d", i));
            final IFhirPackage owner = createPackage("package-" + i, true);
            registerResource(uri, owner);
            registered.put(uri, owner);
        }
        return registered;
    }

    /**
     * Creates a {@code ResourceInformation} instance whose {@code fhirPackage} field points to the
     * given owner. The concrete constructor signature of the helper class is irrelevant, therefore
     * the instance is created reflectively.
     */
    private static Object newResourceInformation(final IFhirPackage owner) throws Exception {
        final Object information = allocateResourceInformation();
        setFieldValue(information, "fhirPackage", owner);
        return information;
    }

    /**
     * Resolves the element type of {@code resourcesByURI} (i.e. {@code ResourceInformation}).
     */
    private static Class<?> resourceInformationType() throws Exception {
        final Field field = PackageRegistry.class.getDeclaredField("resourcesByURI");
        final Type genericType = field.getGenericType();
        if (genericType instanceof ParameterizedType) {
            final Type[] typeArguments = ((ParameterizedType) genericType).getActualTypeArguments();
            if (typeArguments.length == 2 && typeArguments[1] instanceof Class) {
                return (Class<?>) typeArguments[1];
            }
        }
        return Class.forName("de.fhlintstone.packages.ResourceInformation");
    }

    /**
     * Instantiates the {@code ResourceInformation} type without relying on its constructor.
     */
    private static Object allocateResourceInformation() throws Exception {
        final Class<?> type = resourceInformationType();
        // (1) preferred: a no-arg constructor
        try {
            final Constructor<?> noArgConstructor = type.getDeclaredConstructor();
            noArgConstructor.setAccessible(true);
            return noArgConstructor.newInstance();
        } catch (final ReflectiveOperationException | LinkageError ignored) {
            // no usable no-arg constructor -> fall back to constructor-less allocation
        }
        // (2) fallback: allocate the instance without executing any constructor
        try {
            final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            return unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, type);
        } catch (final ReflectiveOperationException | LinkageError failure) {
            throw new IllegalStateException("Cannot instantiate " + type.getName() + " for testing", failure);
        }
    }

    /**
     * Sets a (possibly private/final) field, searching the whole class hierarchy.
     */
    private static void setFieldValue(final Object target, final String fieldName, final Object value) throws Exception {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                final Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (final NoSuchFieldException ignored) {
                // continue with the super class
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found on " + target.getClass());
    }

    /**
     * Creates a lightweight {@link IFhirPackage} test double. A dynamic proxy is used because the
     * method set of {@code IFhirPackage} is irrelevant here - only {@code equals()}, {@code
     * hashCode()} and {@code toString()} influence {@code getPackageOfResource()}.
     *
     * @param canonicalName  logical name used for comparison and diagnostics
     * @param valueSemantics {@code true} -&gt; value semantics (equal names are equal packages),
     *                       {@code false} -&gt; identity semantics (every instance is unique)
     */
    private IFhirPackage createPackage(final String canonicalName, final boolean valueSemantics) {
        final IFhirPackage proxy = (IFhirPackage) Proxy.newProxyInstance(IFhirPackage.class.getClassLoader(), new Class<?>[] { IFhirPackage.class }, (self, method, args) -> {
            switch(method.getName()) {
                case "equals":
                    if (args == null || args.length != 1) {
                        return Boolean.FALSE;
                    }
                    final String otherName = packageNames.get(args[0]);
                    if (otherName == null) {
                        return Boolean.FALSE;
                    }
                    return valueSemantics ? Boolean.valueOf(canonicalName.equals(otherName)) : Boolean.valueOf(self == args[0]);
                case "hashCode":
                    return valueSemantics ? Integer.valueOf(canonicalName.hashCode()) : Integer.valueOf(System.identityHashCode(self));
                case "toString":
                    return (valueSemantics ? "ValuePackage[" : "IdentityPackage[") + canonicalName + "]";
                default:
                    return null;
            }
        });
        packageNames.put(proxy, canonicalName);
        return proxy;
    }

    /**
     * Verifies that the thrown exception exposes the offending URI - either through a URI returning
     * accessor (name unknown) or through its message.
     */
    private static void assertCarriesUri(final AmbiguousResourceURIException exception, final URI expected) {
        URI carried = null;
        for (final Method method : exception.getClass().getMethods()) {
            if (method.getParameterCount() == 0 && URI.class.equals(method.getReturnType()) && !Modifier.isStatic(method.getModifiers())) {
                try {
                    carried = (URI) method.invoke(exception);
                    break;
                } catch (final ReflectiveOperationException ignored) {
                    // try the next accessor
                }
            }
        }
        final boolean carriedByAccessor = expected.equals(carried);
        final boolean carriedByMessage = exception.getMessage() != null && exception.getMessage().contains(expected.toString());
        assertTrue(carriedByAccessor || carriedByMessage, "The exception must expose the offending URI " + expected + " but was: " + exception);
    }

    @Test
    @DisplayName("getPackageOfResource returns an empty Optional if the URI is unknown")
    void testGetPackageOfResource_unknownUri_returnsEmptyOptional() throws Exception {
        // given - freshly constructed PackageRegistry, resourcesByURI is empty
        final URI resourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(resourceURI);
        // then - the implicit "info.size() == 0" branch is taken
        assertNotNull(result, "The returned Optional must not be null");
        assertTrue(result.isEmpty(), "No package should be found for an unknown URI");
    }

    @Test
    @DisplayName("getPackageOfResource returns an empty Optional for a null-free, unregistered URI")
    void testGetPackageOfResource_notRegisteredUri_returnsEmptyOptional() throws Exception {
        // given
        final URI resourceURI = new URI("file:/some/unregistered/path/resource.json");
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(resourceURI);
        // then
        assertNotNull(result);
        assertFalse(result.isPresent());
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("getPackageOfResource handles an empty URI without throwing")
    void testGetPackageOfResource_emptyUri_doesNotThrow() {
        // given
        final URI resourceURI = URI.create("");
        // when / then
        assertDoesNotThrow(() -> {
            final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(resourceURI);
            assertNotNull(result);
            assertTrue(result.isEmpty());
        });
    }

    @ParameterizedTest(name = "[{index}] registered={0} queried={1} -> empty Optional")
    @MethodSource("nearMissUriProvider")
    @DisplayName("A populated registry does not match near-miss URIs (info.size() == 0)")
    void testGetPackageOfResource_nearMissUris_returnEmptyOptional(final URI registeredUri, final URI queriedUri) throws Exception {
        // given - the registry holds a resource, but not the queried one
        registerResource(registeredUri, fhirPackage);
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(queriedUri);
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty(), "An unregistered / near-miss URI must not resolve to any package");
    }

    @Test
    @DisplayName("A null URI never resolves to a package (empty Optional or fail-fast NPE)")
    void testGetPackageOfResource_nullUri_neverReturnsAPackage() throws Exception {
        // given - registry contains exactly one resource
        registerResource(URI.create("http://hl7.org/fhir/StructureDefinition/Patient"), fhirPackage);
        final URI nullUri = null;
        // when / then - either the lookup yields nothing or the multimap rejects the null key
        try {
            final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(nullUri);
            assertTrue(result.isEmpty(), "A null URI must never resolve to a package");
        } catch (final NullPointerException expected) {
            // Guava's hashKeys() multimap forbids null keys -> documented fail-fast behaviour
        }
    }

    @ParameterizedTest(name = "[{index}] {1} identical registration(s) of {0} resolve uniquely")
    @MethodSource("uniqueOwnerProvider")
    @DisplayName("A URI owned by exactly one package resolves to that very instance")
    void testGetPackageOfResource_uniqueOwner_returnsExactlyThatPackage(final URI resourceURI, final int registrations) throws Exception {
        // given - the same (uri, package) pair is registered "registrations" times
        final IFhirPackage owner = createPackage("owner-of-" + resourceURI, true);
        for (int i = 0; i < registrations; i++) {
            registerResource(resourceURI, owner);
        }
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(resourceURI);
        // then - collecting into a Set de-duplicates, so size == 1 and findFirst() wins
        assertTrue(result.isPresent(), "The owning package must be returned");
        assertSame(owner, result.get(), "The very registered instance must be returned");
    }

    @ParameterizedTest(name = "[{index}] {0} owned by {1} -> AmbiguousResourceURIException")
    @MethodSource("ambiguousOwnerProvider")
    @DisplayName("A URI provided by several different packages is reported as ambiguous")
    void testGetPackageOfResource_ambiguousUri_throwsAmbiguousResourceURIException(final URI resourceURI, final List<String> ownerNames) throws Exception {
        // given
        for (final String ownerName : ownerNames) {
            registerResource(resourceURI, createPackage(ownerName, true));
        }
        // when / then
        final AmbiguousResourceURIException thrown = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(resourceURI));
        assertCarriesUri(thrown, resourceURI);
    }

    @Test
    @DisplayName("Resolution strictly follows the current registry contents across clear()/re-registration")
    void testGetPackageOfResource_lifecycle_followsRegistryContents() throws Exception {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/StructureDefinition/Lifecycle");
        final IFhirPackage pkgA = createPackage("pkgA", true);
        // (1) unique owner -> resolved
        registerResource(resourceURI, pkgA);
        final Optional<IFhirPackage> first = packageRegistry.getPackageOfResource(resourceURI);
        assertTrue(first.isPresent());
        assertSame(pkgA, first.get());
        // (2) after clear() nothing is known anymore
        packageRegistry.clear();
        assertTrue(resourcesByURI().isEmpty(), "clear() must remove all URI mappings");
        final Optional<IFhirPackage> afterClear = packageRegistry.getPackageOfResource(resourceURI);
        assertTrue(afterClear.isEmpty(), "After clear() no package may be resolved");
        // (3) re-registration makes the URI resolvable again
        registerResource(resourceURI, pkgA);
        final Optional<IFhirPackage> again = packageRegistry.getPackageOfResource(resourceURI);
        assertTrue(again.isPresent());
        assertSame(pkgA, again.get());
    }

    @Test
    @DisplayName("Repeated calls are idempotent and do not mutate the registry")
    void testGetPackageOfResource_repeatedCalls_areIdempotent() throws Exception {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/StructureDefinition/Stable");
        final IFhirPackage pkgA = createPackage("pkgA", true);
        registerResource(resourceURI, pkgA);
        // when - three consecutive invocations
        final Optional<IFhirPackage> first = packageRegistry.getPackageOfResource(resourceURI);
        final Optional<IFhirPackage> second = packageRegistry.getPackageOfResource(resourceURI);
        final Optional<IFhirPackage> third = packageRegistry.getPackageOfResource(resourceURI);
        // then - identical results, no side effects
        assertTrue(first.isPresent());
        assertSame(pkgA, first.get());
        assertSame(pkgA, second.get());
        assertSame(pkgA, third.get());
        assertEquals(1, resourcesByURI().get(resourceURI).size(), "A lookup must not add registry entries");
    }

    @Test
    @DisplayName("Lookup is based on URI equality, not on reference identity")
    void testGetPackageOfResource_distinctButEqualUriInstances_resolve() throws Exception {
        // given - two independently constructed but textually equal URI objects
        final URI registered = URI.create("http://example.org/fhir/StructureDefinition/Patient.json");
        final URI queried = new URI("http://example.org/fhir/StructureDefinition/Patient.json");
        assertNotSame(registered, queried, "Precondition: two distinct URI instances are required");
        assertEquals(registered, queried);
        final IFhirPackage pkgA = createPackage("pkgA", true);
        registerResource(registered, pkgA);
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(queried);
        // then
        assertTrue(result.isPresent(), "An equal-but-not-identical URI must still resolve");
        assertSame(pkgA, result.get());
    }

    @ParameterizedTest(name = "[{index}] registered={0} queried={1} -> present={2}")
    @MethodSource("uriKeySemanticsProvider")
    @DisplayName("URI components take part in the lookup - no normalization is applied")
    void testGetPackageOfResource_uriKeySemantics(final String registeredUri, final String queriedUri, final boolean expectedPresent) throws Exception {
        // given
        final IFhirPackage pkgA = createPackage("pkgA", true);
        registerResource(URI.create(registeredUri), pkgA);
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(URI.create(queriedUri));
        // then
        if (expectedPresent) {
            assertTrue(result.isPresent(), "The identical key must resolve");
            assertSame(pkgA, result.get());
        } else {
            assertTrue(result.isEmpty(), "A different URI key must not resolve");
        }
    }

    @Test
    @DisplayName("Two logically equal package instances collapse - no ambiguity is reported")
    void testGetPackageOfResource_equalButDistinctPackages_doNotTriggerAmbiguity() throws Exception {
        // given - two DIFFERENT instances that compare equal (same canonical name)
        final URI resourceURI = URI.create("http://example.org/fhir/ValueSet/shared");
        final IFhirPackage pkgX1 = createPackage("shared-canonical-name", true);
        final IFhirPackage pkgX2 = createPackage("shared-canonical-name", true);
        assertNotSame(pkgX1, pkgX2);
        assertEquals(pkgX1, pkgX2, "Precondition: the two doubles are logically equal");
        registerResource(resourceURI, pkgX1);
        registerResource(resourceURI, pkgX2);
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(resourceURI);
        // then - the Set de-duplication keeps info.size() == 1
        assertTrue(result.isPresent(), "Equal packages collapse into the size==1 branch");
        assertTrue(result.get() == pkgX1 || result.get() == pkgX2, "The surviving instance must be one of the registered ones");
    }

    @Test
    @DisplayName("Two structurally similar but non-equal packages ARE treated as ambiguous")
    void testGetPackageOfResource_identitySemanticsPackages_triggerAmbiguity() throws Exception {
        // given - identity semantics: same name, but no equals() override
        final URI resourceURI = URI.create("http://example.org/fhir/ValueSet/shared");
        final IFhirPackage pkgY1 = createPackage("shared-canonical-name", false);
        final IFhirPackage pkgY2 = createPackage("shared-canonical-name", false);
        assertNotEquals(pkgY1, pkgY2, "Precondition: identity semantics -> the doubles are not equal");
        registerResource(resourceURI, pkgY1);
        registerResource(resourceURI, pkgY2);
        // when / then - the guard relies on Object.equals()/hashCode() of IFhirPackage
        final AmbiguousResourceURIException thrown = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(resourceURI));
        assertCarriesUri(thrown, resourceURI);
    }

    @Test
    @DisplayName("Additional URIs of the same package cannot inflate the collected set")
    void testGetPackageOfResource_packageOwningMultipleUris_resolvesUniquely() throws Exception {
        // given - one package owns three URIs, another package owns an unrelated one
        final URI namingSystem = URI.create("http://example.org/fhir/NamingSystem/sys-a");
        final IFhirPackage pkgMulti = createPackage("pkgMulti", true);
        final IFhirPackage pkgOther = createPackage("pkgOther", true);
        registerResource(namingSystem, pkgMulti);
        registerResource(URI.create("http://example.org/fhir/CodeSystem/cs-b"), pkgMulti);
        registerResource(URI.create("http://example.org/fhir/ValueSet/vs-c"), pkgOther);
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(namingSystem);
        // then - no false ambiguity
        assertTrue(result.isPresent());
        assertSame(pkgMulti, result.get());
    }

    @Test
    @DisplayName("Ambiguity is signalled with the declared checked exception carrying the URI")
    void testGetPackageOfResource_ambiguity_throwsDeclaredCheckedException() throws Exception {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/StructureDefinition/AmbiguousContract");
        registerResource(resourceURI, createPackage("pkgA", true));
        registerResource(resourceURI, createPackage("pkgB", true));
        // when
        final AmbiguousResourceURIException thrown = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(resourceURI));
        // then - the XSlf4j proxy rethrows the ORIGINAL exception type (not wrapped)
        assertSame(AmbiguousResourceURIException.class, thrown.getClass(), "The declared checked exception type must be preserved");
        assertFalse(RuntimeException.class.isInstance(thrown), "AmbiguousResourceURIException is a checked exception");
        assertCarriesUri(thrown, resourceURI);
    }

    @Test
    @DisplayName("A failing lookup leaves the registry completely unchanged")
    void testGetPackageOfResource_failureDoesNotMutateRegistry() throws Exception {
        // given
        final URI ambiguousURI = URI.create("http://example.org/fhir/StructureDefinition/AmbiguousContract");
        final URI unambiguousURI = URI.create("http://example.org/fhir/StructureDefinition/Unambiguous");
        final IFhirPackage pkgA = createPackage("pkgA", true);
        final IFhirPackage pkgB = createPackage("pkgB", true);
        final IFhirPackage pkgC = createPackage("pkgC", true);
        registerResource(ambiguousURI, pkgA);
        registerResource(ambiguousURI, pkgB);
        registerResource(unambiguousURI, pkgC);
        // when - the first call fails ...
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(ambiguousURI));
        // then ... the second call fails identically and unrelated resolutions still work
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(ambiguousURI));
        final Optional<IFhirPackage> unrelated = packageRegistry.getPackageOfResource(unambiguousURI);
        assertTrue(unrelated.isPresent());
        assertSame(pkgC, unrelated.get());
        assertEquals(2, resourcesByURI().get(ambiguousURI).size(), "No partial mutation on the failing path");
    }

    @Test
    @DisplayName("The ambiguity decision is independent of the registration order")
    void testGetPackageOfResource_ambiguityIsOrderIndependent() throws Exception {
        // given - same two owners, inserted in opposite orders
        final URI forward = URI.create("http://example.org/fhir/StructureDefinition/OrderIndependence");
        registerResource(forward, createPackage("pkgA", true));
        registerResource(forward, createPackage("pkgB", true));
        final URI reversed = URI.create("http://example.org/fhir/StructureDefinition/OrderIndependenceReversed");
        registerResource(reversed, createPackage("pkgB", true));
        registerResource(reversed, createPackage("pkgA", true));
        // when / then
        assertCarriesUri(assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(forward)), forward);
        assertCarriesUri(assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(reversed)), reversed);
    }

    @Test
    @DisplayName("A large registry resolves the package registered for the probed key")
    void testGetPackageOfResource_largeRegistry_existingKey_returnsOwnPackage() throws Exception {
        // given - 1000 distinct URIs, each owned by a unique package
        final Map<URI, IFhirPackage> registered = populateLargeRegistry();
        final URI probed = URI.create("http://example.org/fhir/StructureDefinition/Resource_0777");
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(probed);
        // then
        assertTrue(result.isPresent());
        assertSame(registered.get(probed), result.get(), "Neighbouring keys must not be returned");
    }

    @Test
    @DisplayName("A large registry returns an empty Optional for an absent key")
    void testGetPackageOfResource_largeRegistry_missingKey_returnsEmptyOptional() throws Exception {
        // given
        populateLargeRegistry();
        final URI missing = URI.create("http://example.org/fhir/StructureDefinition/Resource_Missing");
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(missing);
        // then - no spurious match produced by hash collisions
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("All three branches (size==1, size>1, size==0) within one lifecycle")
    void testGetPackageOfResource_allBranchesWithinOneLifecycle() throws Exception {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/StructureDefinition/BranchTransitions");
        final IFhirPackage pkgA = createPackage("pkgA", true);
        final IFhirPackage pkgB = createPackage("pkgB", true);
        // (1) unique owner
        registerResource(resourceURI, pkgA);
        assertTrue(packageRegistry.getPackageOfResource(resourceURI).isPresent());
        assertSame(pkgA, packageRegistry.getPackageOfResource(resourceURI).get());
        // (2) a second owner makes the URI ambiguous
        registerResource(resourceURI, pkgB);
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(resourceURI));
        // (3) clear() removes everything
        packageRegistry.clear();
        assertTrue(packageRegistry.getPackageOfResource(resourceURI).isEmpty());
        // (4) re-registration restores unique resolution
        registerResource(resourceURI, pkgA);
        assertTrue(packageRegistry.getPackageOfResource(resourceURI).isPresent());
        assertSame(pkgA, packageRegistry.getPackageOfResource(resourceURI).get());
    }

    @Test
    @DisplayName("After clear() only the freshly registered package can be resolved")
    void testGetPackageOfResource_afterClearOnlyFreshRegistrationResolves() throws Exception {
        // given - pkgA registered twice, then cleared, then pkgB registered once
        final URI resourceURI = URI.create("http://example.org/fhir/StructureDefinition/ReRegistered");
        final IFhirPackage pkgA = createPackage("pkgA", true);
        final IFhirPackage pkgB = createPackage("pkgB", true);
        registerResource(resourceURI, pkgA);
        registerResource(resourceURI, pkgA);
        packageRegistry.clear();
        registerResource(resourceURI, pkgB);
        // when
        final Optional<IFhirPackage> result = packageRegistry.getPackageOfResource(resourceURI);
        // then - no stale package leaks into the resolution
        assertTrue(result.isPresent());
        assertSame(pkgB, result.get(), "Only the newly registered package may be returned");
        assertEquals(1, resourcesByURI().get(resourceURI).size(), "clear() must have removed the stale entries");
    }

    @Test
    @DisplayName("A null URI fails fast with a NullPointerException on an empty registry")
    void testGetPackageOfResource_nullUri_emptyRegistry_throwsNullPointerException() {
        // given - freshly constructed registry
        final URI nullUri = null;
        // when / then - resourcesByURI.get(null) rejects the key before anything else happens
        assertThrows(NullPointerException.class, () -> packageRegistry.getPackageOfResource(nullUri));
    }

    @Test
    @DisplayName("A null URI never reaches the ambiguity branch, even for an ambiguous key")
    void testGetPackageOfResource_nullUri_withAmbiguousRegistry_throwsNullPointerException() throws Exception {
        // given - the registry currently holds an ambiguous key
        final URI ambiguous = URI.create("http://example.org/fhir/StructureDefinition/Ambig");
        registerResource(ambiguous, createPackage("pkgA", true));
        registerResource(ambiguous, createPackage("pkgB", true));
        final URI nullUri = null;
        // when - key validation happens BEFORE any ambiguity evaluation
        assertThrows(NullPointerException.class, () -> packageRegistry.getPackageOfResource(nullUri));
        // then - the registry is untouched: the real URI is still reported as ambiguous
        assertCarriesUri(assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getPackageOfResource(ambiguous)), ambiguous);
    }

    @Test
    @DisplayName("A null query key is rejected before a broken (null owner) entry is evaluated")
    void testGetPackageOfResource_nullUri_withNullOwnerEntry_throwsNullPointerException() throws Exception {
        // given - a registry entry whose owner is null (never evaluated for a null query)
        registerResource(URI.create("http://example.org/fhir/StructureDefinition/NullOwner"), null);
        final URI nullUri = null;
        // when / then - the NPE stems from the multimap key lookup, not from Stream.findFirst()
        assertThrows(NullPointerException.class, () -> packageRegistry.getPackageOfResource(nullUri));
    }

    /**
     * Returns the private {@code resourcesByURI} multimap of the registry under test so that the
     * state can be prepared without touching production behaviour.
     */
    @SuppressWarnings("unchecked")
    private Multimap<URI, Object> resourcesByURI() throws Exception {
        final Field field = PackageRegistry.class.getDeclaredField("resourcesByURI");
        field.setAccessible(true);
        return (Multimap<URI, Object>) field.get(packageRegistry);
    }
}
