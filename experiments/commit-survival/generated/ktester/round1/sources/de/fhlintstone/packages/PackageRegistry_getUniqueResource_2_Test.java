package de.fhlintstone.packages;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import java.lang.reflect.Constructor;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.fail;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_getUniqueResource_2_Test {

    private static final URI KNOWN_RESOURCE_URI = URI.create("http://example.org/fhir/StructureDefinition/example");

    private static final URI UNKNOWN_RESOURCE_URI = URI.create("http://example.org/fhir/StructureDefinition/not-registered");

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IResourceUtilities resourceUtilities;

    private PackageRegistry packageRegistry;

    private static FhirResourceType resourceType;

    private static FhirResourceType otherResourceType;

    /**
     * Number of reader threads used by the concurrency test.
     */
    private static final int CONCURRENT_READERS = 4;

    /**
     * Number of lookups each reader thread performs.
     */
    private static final int READS_PER_THREAD = 200;

    /**
     * Upper bound for waiting on the concurrent tasks.
     */
    private static final long CONCURRENCY_TIMEOUT_SECONDS = 30L;

    /**
     * Cache that maps the logical type names used by the tests onto enum constants.
     */
    private static final Map<String, FhirResourceType> RESOLVED_TYPES = new HashMap<>();

    /**
     * Default package used whenever a test registers a resource without naming a package.
     */
    private IFhirPackage fhirPackage;

    @BeforeAll
    static void setupBeforeAll() {
        // Resolve two distinct resource types without depending on concrete enum constants.
        final FhirResourceType[] availableTypes = FhirResourceType.values();
        resourceType = availableTypes[0];
        otherResourceType = availableTypes.length > 1 ? availableTypes[1] : availableTypes[0];
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a freshly created registry under test with mocked dependencies
        fhirPackage = mock(IFhirPackage.class);
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    @AfterEach
    void teardownAfterEach() {
        if (packageRegistry != null) {
            clearIndexes(packageRegistry);
        }
        packageRegistry = null;
        fhirPackage = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        resourceType = null;
        otherResourceType = null;
    }

    /**
     * Puts a new resource information entry into the internal indexes of the registry.
     */
    private void registerResource(FhirResourceType type, URI resourceURI, IBaseResource resource) {
        final Object information = createResourceInformation(type, resourceURI, resource);
        invokePut(findIndex(packageRegistry, "resourcesByURI"), resourceURI, information);
        invokePut(findIndex(packageRegistry, "resourcesByType"), type, information);
        invokePut(findIndex(packageRegistry, "resourcesByPackage"), owner == null ? fhirPackage : owner, information);
    }

    /**
     * Creates a {@link ResourceInformation} instance for the test data. The lookup is done
     * reflectively so that no private member of the class under test or of the dependent class
     * has to be touched.
     */
//     private static ResourceInformation newResourceInformation(FhirResourceType type, URI resourceURI, IBaseResource resource) {
//         Constructor<?> candidate = null;
//         for (Constructor<?> constructor : ResourceInformation.class.getDeclaredConstructors()) {
//             final Class<?>[] parameterTypes = constructor.getParameterTypes();
//             if (isSupported(parameterTypes) && (candidate == null || parameterTypes.length < candidate.getParameterTypes().length)) {
//                 candidate = constructor;
//             }
//         }
//         if (candidate == null) {
//             throw new IllegalStateException("Unable to determine how to create a ResourceInformation instance for this test.");
//         }
//         final Class<?>[] parameterTypes = candidate.getParameterTypes();
//         final Object[] arguments = new Object[parameterTypes.length];
//         for (int i = 0; i < parameterTypes.length; i++) {
//             final Class<?> parameterType = parameterTypes[i];
//             if (parameterType == FhirResourceType.class) {
//                 arguments[i] = type;
//             } else if (parameterType == URI.class) {
//                 arguments[i] = resourceURI;
//             } else if (parameterType == IBaseResource.class) {
//                 arguments[i] = resource;
//             } else if (IFhirPackage.class.isAssignableFrom(parameterType)) {
//                 arguments[i] = mock(IFhirPackage.class);
//             } else {
//                 arguments[i] = null;
//             }
//         }
//         try {
//             candidate.setAccessible(true);
//             return (ResourceInformation) candidate.newInstance(arguments);
//         } catch (ReflectiveOperationException e) {
//             throw new IllegalStateException("Unable to create a ResourceInformation instance for this test.", e);
//         }
//     }

    private static boolean isSupported(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (parameterType != FhirResourceType.class && parameterType != URI.class && parameterType != IBaseResource.class && !IFhirPackage.class.isAssignableFrom(parameterType)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Scenario source: (registered type or {@code null} for an untouched registry,
     * registered URI or {@code null}, queried type, queried URI).
     */
    static Stream<Arguments> noMatchScenarios() {
        return Stream.of(// a) completely empty registry
        Arguments.of(null, null, "PATIENT", "http://example.org/fhir/Patient/unknown"), // b) registered type does not match the queried type
        Arguments.of("PATIENT", "http://example.org/fhir/Patient/1", "OBSERVATION", "http://example.org/fhir/Patient/1"), // c) the URI itself is unknown for the queried type
        Arguments.of("OBSERVATION", "http://example.org/fhir/Observation/1", "PATIENT", "http://example.org/fhir/Observation/1"));
    }

    /**
     * Instantiates a {@link ResourceInformation} using the shortest supported constructor.
     */
//     private static ResourceInformation instantiate(FhirResourceType type, URI resourceURI, IBaseResource resource) {
//         Constructor<?> candidate = null;
//         for (Constructor<?> constructor : ResourceInformation.class.getDeclaredConstructors()) {
//             final Class<?>[] parameterTypes = constructor.getParameterTypes();
//             if (isSupported(parameterTypes) && (candidate == null || parameterTypes.length < candidate.getParameterTypes().length)) {
//                 candidate = constructor;
//             }
//         }
//         if (candidate == null) {
//             throw new IllegalStateException("Unable to determine how to create a ResourceInformation instance for this test.");
//         }
//         final Class<?>[] parameterTypes = candidate.getParameterTypes();
//         final Object[] arguments = new Object[parameterTypes.length];
//         for (int i = 0; i < parameterTypes.length; i++) {
//             final Class<?> parameterType = parameterTypes[i];
//             if (parameterType == FhirResourceType.class) {
//                 arguments[i] = type;
//             } else if (parameterType == URI.class) {
//                 arguments[i] = resourceURI;
//             } else if (parameterType == IBaseResource.class) {
//                 arguments[i] = resource;
//             } else if (IFhirPackage.class.isAssignableFrom(parameterType)) {
//                 arguments[i] = mock(IFhirPackage.class);
//             } else {
//                 arguments[i] = null;
//             }
//         }
//         try {
//             candidate.setAccessible(true);
//             return (ResourceInformation) candidate.newInstance(arguments);
//         } catch (ReflectiveOperationException e) {
//             throw new IllegalStateException("Unable to create a ResourceInformation instance for this test.", e);
//         }
//     }

    /**
     * Sets a (possibly private) field of the given object. Missing fields are ignored because
     * the constructor may already have established the desired state.
     */
    private static void applyFieldValue(Object target, String fieldName, Object value) {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                // continue with the super class
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Unable to set the field '" + fieldName + "'.", e);
            }
        }
    }

    /**
     * Asserts that the given exception refers to the offending URI - either through its
     * message or through one of its state fields.
     */
    private static void assertExceptionMentionsUri(AmbiguousResourceURIException exception, URI expectedUri) {
        assertNotNull(exception);
        final String message = exception.getMessage();
        if (message != null && message.contains(expectedUri.toString())) {
            return;
        }
        for (Class<?> current = exception.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                try {
                    field.setAccessible(true);
                    final Object value = field.get(exception);
                    if (expectedUri.equals(value) || (value != null && expectedUri.toString().equals(value.toString()))) {
                        return;
                    }
                } catch (IllegalAccessException ignored) {
                    // ignore unreadable state
                }
            }
        }
        fail("The exception must carry the offending URI " + expectedUri + " but reported: " + message);
    }

    /**
     * Resolves a logical type name ("PATIENT", "OBSERVATION", ...) onto an enum constant of
     * {@link FhirResourceType} without depending on the concrete constant names. Distinct
     * names are mapped onto distinct enum constants whenever possible.
     */
    private static synchronized FhirResourceType type(String preferredName) {
        final FhirResourceType cached = RESOLVED_TYPES.get(preferredName);
        if (cached != null) {
            return cached;
        }
        final FhirResourceType[] values = FhirResourceType.values();
        FhirResourceType resolved = null;
        for (FhirResourceType value : values) {
            if (value.name().equalsIgnoreCase(preferredName)) {
                resolved = value;
                break;
            }
        }
        if (resolved == null) {
            // The enum does not know the requested constant - use an unused one instead.
            for (FhirResourceType value : values) {
                if (!RESOLVED_TYPES.containsValue(value)) {
                    resolved = value;
                    break;
                }
            }
            if (resolved == null) {
                resolved = values[0];
            }
        }
        RESOLVED_TYPES.put(preferredName, resolved);
        return resolved;
    }

    /**
     * Locates one of the internal indexes of the registry. Missing indexes are ignored so that
     * the tests keep working with slightly different implementations.
     */
    private static Object findIndex(Object target, String fieldName) {
        for (Class<?> current = target.getClass(); current != null; current = current.getSuperclass()) {
            try {
                final Field field = current.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException e) {
                // continue with the super class
            } catch (RuntimeException | IllegalAccessException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Adds an entry to the given (raw) collection without knowing its element type.
     */
    private static void invokePut(Object index, Object key, Object value) {
        if (index == null) {
            return;
        }
        for (Method method : index.getClass().getMethods()) {
            if (!"put".equals(method.getName()) || method.getParameterCount() != 2) {
                continue;
            }
            try {
                method.setAccessible(true);
                method.invoke(index, key, value);
                return;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // try the next candidate
            }
        }
        throw new IllegalStateException("Unable to add an entry to the registry index '" + index.getClass().getName() + "'.");
    }

    /**
     * Creates an instance of the registry's internal resource information type. The type itself
     * is resolved reflectively so that no private member of the class under test has to be named.
     */
    private static Object createResourceInformation(FhirResourceType type, URI resourceURI, IBaseResource resource) {
        final Class<?> informationType = resolveInformationType();
        Constructor<?> candidate = shortestSupportedConstructor(informationType);
        boolean fullySupported = true;
        if (candidate == null) {
            candidate = fewestParameters(informationType);
            fullySupported = false;
        }
        if (candidate == null) {
            throw new IllegalStateException("Unable to determine how to create a resource information instance for this test.");
        }
        final Class<?>[] parameterTypes = candidate.getParameterTypes();
        final Object[] arguments = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = argumentFor(parameterTypes[i], type, resourceURI, resource);
        }
        try {
            candidate.setAccessible(true);
            final Object information = candidate.newInstance(arguments);
            if (!fullySupported) {
                patchFields(information, type, resourceURI, resource);
            }
            return information;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to create a resource information instance for this test.", e);
        }
    }

    private static Object argumentFor(Class<?> parameterType, FhirResourceType type, URI resourceURI, IBaseResource resource) {
        if (parameterType == FhirResourceType.class) {
            return type;
        }
        if (parameterType == URI.class) {
            return resourceURI;
        }
        if (parameterType == IBaseResource.class || parameterType.isAssignableFrom(IBaseResource.class)) {
            return resource;
        }
        if (IFhirPackage.class.isAssignableFrom(parameterType)) {
            return mock(IFhirPackage.class);
        }
        return null;
    }

    private static boolean isSupportedParameter(Class<?> parameterType) {
        return parameterType == FhirResourceType.class || parameterType == URI.class || parameterType == IBaseResource.class || parameterType.isAssignableFrom(IBaseResource.class) || IFhirPackage.class.isAssignableFrom(parameterType);
    }

    private static Constructor<?> shortestSupportedConstructor(Class<?> informationType) {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : informationType.getDeclaredConstructors()) {
            final Class<?>[] parameterTypes = constructor.getParameterTypes();
            if (isFullySupported(parameterTypes) && (candidate == null || parameterTypes.length < candidate.getParameterTypes().length)) {
                candidate = constructor;
            }
        }
        return candidate;
    }

    private static boolean isFullySupported(Class<?>[] parameterTypes) {
        for (Class<?> parameterType : parameterTypes) {
            if (!isSupportedParameter(parameterType)) {
                return false;
            }
        }
        return true;
    }

    private static Constructor<?> fewestParameters(Class<?> informationType) {
        Constructor<?> candidate = null;
        for (Constructor<?> constructor : informationType.getDeclaredConstructors()) {
            if (candidate == null || constructor.getParameterCount() < candidate.getParameterCount()) {
                candidate = constructor;
            }
        }
        return candidate;
    }

    /**
     * Best effort field injection used whenever the information type offers no constructor that
     * accepts the test data directly.
     */
    private static void patchFields(Object information, FhirResourceType type, URI resourceURI, IBaseResource resource) {
        for (Class<?> current = information.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                try {
                    final Class<?> fieldType = field.getType();
                    final Object value;
                    if (fieldType == FhirResourceType.class) {
                        value = type;
                    } else if (fieldType == URI.class) {
                        value = resourceURI;
                    } else if (fieldType == IBaseResource.class || fieldType.isAssignableFrom(IBaseResource.class)) {
                        value = resource;
                    } else {
                        continue;
                    }
                    field.setAccessible(true);
                    field.set(information, value);
                } catch (RuntimeException | IllegalAccessException ignored) {
                    // the constructor may already have established the desired state
                }
            }
        }
    }

    /**
     * Resolves the element type of the registry's internal indexes.
     */
    private static Class<?> resolveInformationType() {
        for (String fieldName : new String[] { "resourcesByURI", "resourcesByType", "resourcesByPackage" }) {
            final Field field = findDeclaredField(PackageRegistry.class, fieldName);
            if (field == null) {
                continue;
            }
            final Class<?> resolved = valueType(field);
            if (resolved != null) {
                return resolved;
            }
        }
        for (Class<?> nested : PackageRegistry.class.getDeclaredClasses()) {
            final String simpleName = nested.getSimpleName();
            if (simpleName.contains("Resource") && simpleName.contains("Information")) {
                return nested;
            }
        }
        throw new IllegalStateException("Unable to determine the internal resource information type.");
    }

    private static Field findDeclaredField(Class<?> type, String fieldName) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                // continue with the super class
            }
        }
        return null;
    }

    private static Class<?> valueType(Field field) {
        final List<Class<?>> candidates = new ArrayList<>();
        collectClasses(field.getGenericType(), candidates);
        for (Class<?> candidate : candidates) {
            if (!isIndexKey(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static void collectClasses(Type type, List<Class<?>> target) {
        if (type instanceof Class<?> clazz) {
            target.add(clazz);
        } else if (type instanceof ParameterizedType parameterized) {
            collectClasses(parameterized.getRawType(), target);
            for (Type argument : parameterized.getActualTypeArguments()) {
                collectClasses(argument, target);
            }
        }
    }

    private static boolean isIndexKey(Class<?> candidate) {
        return candidate == URI.class || candidate == FhirResourceType.class || IFhirPackage.class.isAssignableFrom(candidate) || Collection.class.isAssignableFrom(candidate);
    }

    /**
     * Clears the registry - the public {@code clear()} operation is used when it is available
     * and the internal indexes are emptied otherwise.
     */
    private static void clearRegistry(PackageRegistry registry) {
        try {
            final Method clearMethod = PackageRegistry.class.getMethod("clear");
            clearMethod.setAccessible(true);
            clearMethod.invoke(registry);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall back onto the manual index cleanup below
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to clear the package registry.", e);
        }
        clearIndexes(registry);
    }

    // ------------------------------------------------------------------
    @Test
    @DisplayName("getUniqueResource returns an empty Optional when the URI is not registered")
    void testGetUniqueResourceReturnsEmptyOptionalWhenUriIsUnknown() {
        // given
        final URI resourceURI = UNKNOWN_RESOURCE_URI;
        // when
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(resourceType, resourceURI);
        // then
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isEmpty(), "No resource is registered, therefore the result must be empty.");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    // ------------------------------------------------------------------
    @Test
    @DisplayName("getUniqueResource returns the resource when exactly one resource matches")
    void testGetUniqueResourceReturnsResourceWhenExactlyOneResourceMatches() throws Exception {
        // given
        final IBaseResource expectedResource = mock(IBaseResource.class);
        final URI resourceURI = KNOWN_RESOURCE_URI;
        registerResource(resourceType, resourceURI, expectedResource);
        // when
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(resourceType, resourceURI);
        // then
        assertTrue(result.isPresent(), "Exactly one matching resource must be returned.");
        assertSame(expectedResource, result.get(), "The registered resource must be returned.");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    // ------------------------------------------------------------------
    @Test
    @DisplayName("getUniqueResource returns an empty Optional when the resource type does not match")
    void testGetUniqueResourceReturnsEmptyOptionalWhenResourceTypeDoesNotMatch() throws Exception {
        // given
        final IBaseResource registeredResource = mock(IBaseResource.class);
        final URI resourceURI = KNOWN_RESOURCE_URI;
        registerResource(resourceType, resourceURI, registeredResource);
        // when
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(otherResourceType, resourceURI);
        // then
        assertTrue(result.isEmpty(), "A registered resource of a different type must not be returned.");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    // ------------------------------------------------------------------
    @Test
    @DisplayName("getUniqueResource throws an AmbiguousResourceURIException for multiple matches")
    void testGetUniqueResourceThrowsAmbiguousResourceURIExceptionWhenMultipleResourcesMatch() throws Exception {
        // given
        final IBaseResource firstResource = mock(IBaseResource.class);
        final IBaseResource secondResource = mock(IBaseResource.class);
        final URI resourceURI = KNOWN_RESOURCE_URI;
        registerResource(resourceType, resourceURI, firstResource);
        registerResource(resourceType, resourceURI, secondResource);
        // when / then
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(resourceType, resourceURI));
        assertNotNull(exception, "An exception describing the ambiguity must be thrown.");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @ParameterizedTest(name = "[{index}] registered {0} @ {1} -> queried {2} @ {3}")
    @MethodSource("noMatchScenarios")
    @DisplayName("getUniqueResource returns an empty Optional when no resource matches (case 0)")
    void testReturnsEmptyOptionalWhenNoResourceMatches(String registeredTypeName, String registeredUriLiteral, String queriedTypeName, String queriedUriLiteral) throws Exception {
        // given
        if (registeredTypeName != null) {
            registerResource(type(registeredTypeName), URI.create(registeredUriLiteral), mock(IBaseResource.class));
        }
        final FhirResourceType queriedType = type(queriedTypeName);
        final URI queriedUri = URI.create(queriedUriLiteral);
        // when
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(queriedType, queriedUri);
        // then
        assertNotNull(result, "The result must never be null.");
        assertTrue(result.isEmpty(), "The 'case 0' branch must produce an empty Optional.");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("getUniqueResource returns the very same instance when exactly one resource matches")
    void testReturnsSingleMatchingResourceInstance() throws Exception {
        // given
        final IBaseResource expectedResource = mock(IBaseResource.class);
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/1");
        registerResource(type("PATIENT"), resourceURI, expectedResource);
        // when
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(type("PATIENT"), resourceURI);
        // then
        assertTrue(result.isPresent(), "Exactly one matching resource must be returned.");
        assertSame(expectedResource, result.get(), "The registered resource instance must be returned unchanged.");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @ParameterizedTest(name = "queried type = {0}")
    @ValueSource(strings = { "PATIENT", "OBSERVATION" })
    @DisplayName("getUniqueResource filters by type before the ambiguity check is evaluated")
    void testTypeFilterRunsBeforeAmbiguityCheck(String queriedTypeName) throws Exception {
        // given: two resources share one URI but have different types
        final IBaseResource patient = mock(IBaseResource.class);
        final IBaseResource observation = mock(IBaseResource.class);
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/1");
        registerResource(type("PATIENT"), resourceURI, patient);
        registerResource(type("OBSERVATION"), resourceURI, observation);
        // when
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(type(queriedTypeName), resourceURI);
        // then: only the resource of the requested type survives the filter
        assertTrue(result.isPresent(), "The matching resource of the requested type must be found.");
        final IBaseResource expected = "PATIENT".equalsIgnoreCase(queriedTypeName) ? patient : observation;
        assertSame(expected, result.get(), "Ambiguity detection must be type sensitive.");
    }

    @ParameterizedTest(name = "{0} resources sharing one URI")
    @ValueSource(ints = { 2, 3 })
    @DisplayName("getUniqueResource throws an AmbiguousResourceURIException for multiple matches")
    void testThrowsAmbiguousResourceURIExceptionWhenMultipleResourcesMatch(int numberOfDuplicates) throws Exception {
        // given
        final URI resourceURI = URI.create(numberOfDuplicates == 2 ? "http://example.org/fhir/Patient/duplicate" : "http://example.org/fhir/Patient/triple");
        for (int i = 0; i < numberOfDuplicates; i++) {
            registerResource(type("PATIENT"), resourceURI, mock(IBaseResource.class));
        }
        // when
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), resourceURI));
        // then
        assertNotNull(exception, "An exception describing the ambiguity must be thrown.");
        assertExceptionMentionsUri(exception, resourceURI);
    }

    @Test
    @DisplayName("getUniqueResource never reports ambiguity for a type that is not duplicated")
    void testNonDuplicatedTypeIsNeverReportedAsAmbiguous() throws Exception {
        // given: two Patients share a URI
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/duplicate");
        registerResource(type("PATIENT"), resourceURI, mock(IBaseResource.class));
        registerResource(type("PATIENT"), resourceURI, mock(IBaseResource.class));
        // when: a different (non duplicated) type is requested
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(type("OBSERVATION"), resourceURI);
        // then
        assertTrue(result.isEmpty(), "Only resources of the requested type count towards ambiguity.");
        verifyNoInteractions(contextProvider, resourceUtilities);
    }

    @Test
    @DisplayName("getUniqueResource is side effect free and clear() empties the resource index")
    void testRepeatedInvocationsAndRegistryStateIndependence() throws Exception {
        // given / when / then a) an empty registry always yields an empty Optional
        final URI unknownURI = URI.create("http://example.org/fhir/Patient/unknown");
        final Optional<IBaseResource> emptyFirst = packageRegistry.getUniqueResource(resourceType, unknownURI);
        final Optional<IBaseResource> emptySecond = packageRegistry.getUniqueResource(resourceType, unknownURI);
        assertTrue(emptyFirst.isEmpty());
        assertEquals(emptyFirst, emptySecond, "Repeated lookups must be stable.");
        // b) a registered resource is returned identically on every call
        final IBaseResource resource = mock(IBaseResource.class);
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/1");
        registerResource(type("PATIENT"), resourceURI, resource);
        final Optional<IBaseResource> first = packageRegistry.getUniqueResource(type("PATIENT"), resourceURI);
        final Optional<IBaseResource> second = packageRegistry.getUniqueResource(type("PATIENT"), resourceURI);
        assertEquals(first, second);
        assertSame(resource, first.orElseThrow());
        assertSame(resource, second.orElseThrow());
        // c) an ambiguous state fails deterministically, twice
        registerResource(type("PATIENT"), resourceURI, mock(IBaseResource.class));
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), resourceURI));
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), resourceURI));
        // d) clearing the registry removes the URI index entries
        clearRegistry(packageRegistry);
        assertTrue(packageRegistry.getUniqueResource(type("PATIENT"), resourceURI).isEmpty(), "After clear() the 'case 0' branch must be reached again.");
    }

    @Test
    @DisplayName("getUniqueResource boundary conditions: null URI, null type and foreign URI schemes")
    void testBoundaryConditionsForNullAndDegenerateArguments() throws Exception {
        // given
        final IBaseResource resource = mock(IBaseResource.class);
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/1");
        registerResource(type("PATIENT"), resourceURI, resource);
        // a) a null URI is rejected by the Guava multimap lookup
        assertThrows(NullPointerException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), null), "Multimap.get(null) fails, callers must validate their URI.");
        // b) a null resource type filters every candidate away -> empty Optional, no NPE
        final Optional<IBaseResource> result = packageRegistry.getUniqueResource(null, resourceURI);
        assertNotNull(result);
        assertTrue(result.isEmpty(), "The type filter must be null safe.");
        // c) an opaque URI of another scheme simply misses the index
        final URI opaqueURI = URI.create("urn:oid:1.2.276.0.723248.3.7");
        assertTrue(packageRegistry.getUniqueResource(type("OBSERVATION"), opaqueURI).isEmpty(), "The lookup is a plain hash key comparison over the whole URI.");
    }

    @Test
    @DisplayName("getUniqueResource relies on java.net.URI equality semantics")
    void testUriEqualityAndNormalizationSemantics() throws Exception {
        // given
        final FhirResourceType patientType = type("PATIENT");
        final IBaseResource resource = mock(IBaseResource.class);
        final URI registeredURI = URI.create("http://example.org/fhir/Patient/1");
        registerResource(patientType, registeredURI, resource);
        // a) scheme and host are case insensitive
        final URI upperCaseURI = URI.create("HTTP://EXAMPLE.ORG/fhir/Patient/1");
        assertSame(resource, packageRegistry.getUniqueResource(patientType, upperCaseURI).orElseThrow(), "java.net.URI ignores case for scheme and host.");
        // b) the path is case sensitive
        final URI lowerCasePathURI = URI.create("http://example.org/fhir/patient/1");
        assertTrue(packageRegistry.getUniqueResource(patientType, lowerCasePathURI).isEmpty(), "Paths are case sensitive, therefore the entry is missed.");
        // c) a trailing slash is significant - no normalization happens
        final URI trailingSlashURI = URI.create("http://example.org/fhir/Patient/1/");
        assertTrue(packageRegistry.getUniqueResource(patientType, trailingSlashURI).isEmpty());
        // d) a fragment identifier is part of the key
        final URI fragmentURI = URI.create("http://example.org/fhir/Patient/1#frag");
        assertTrue(packageRegistry.getUniqueResource(patientType, fragmentURI).isEmpty(), "Fragments must not be used when addressing registry resources.");
        // e) percent encoded versus decoded path forms
        final URI decodedForm = new URI("http", "example.org", "/fhir/Patient/a b", null);
        final URI encodedForm = URI.create("http://example.org/fhir/Patient/a%20b");
        registerResource(patientType, decodedForm, mock(IBaseResource.class));
        final Optional<IBaseResource> encodedLookup = packageRegistry.getUniqueResource(patientType, encodedForm);
        if (decodedForm.equals(encodedForm)) {
            // java.net.URI defines equality over the quoted string form, so both spellings
            // denote the very same multimap key in this JVM.
            assertTrue(encodedLookup.isPresent(), "Both spellings address the same registry key.");
        } else {
            // The registry performs a raw key comparison without decoding.
            assertTrue(encodedLookup.isEmpty(), "No decoding/normalisation is applied before the lookup.");
        }
    }

    @Test
    @DisplayName("getUniqueResource behaves identically for every FhirResourceType value")
    void testBehaviourAcrossOtherResourceTypes() throws Exception {
        // a) happy path for a ValueSet
        final URI valueSetURI = URI.create("http://example.org/fhir/ValueSet/vs-1");
        final IBaseResource valueSet = mock(IBaseResource.class);
        registerResource(type("VALUESET"), valueSetURI, valueSet);
        assertSame(valueSet, packageRegistry.getUniqueResource(type("VALUESET"), valueSetURI).orElseThrow());
        // b) ambiguous StructureDefinitions throw as well
        final URI structureDefinitionURI = URI.create("http://example.org/fhir/StructureDefinition/duplicate-sd");
        registerResource(type("STRUCTURE_DEFINITION"), structureDefinitionURI, mock(IBaseResource.class));
        registerResource(type("STRUCTURE_DEFINITION"), structureDefinitionURI, mock(IBaseResource.class));
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("STRUCTURE_DEFINITION"), structureDefinitionURI));
        assertExceptionMentionsUri(exception, structureDefinitionURI);
        // c) a third, unrelated type filters everything out
        final URI sharedURI = URI.create("http://example.org/fhir/Patient/1");
        registerResource(type("PATIENT"), sharedURI, mock(IBaseResource.class));
        registerResource(type("OBSERVATION"), sharedURI, mock(IBaseResource.class));
        assertTrue(packageRegistry.getUniqueResource(type("CODE_SYSTEM"), sharedURI).isEmpty(), "The filter is not limited to a fixed set of types.");
    }

    @Test
    @DisplayName("getUniqueResource evaluates mixed type registrations under a single URI")
    void testMixedTypeRegistrationsUnderOneUri() throws Exception {
        // given: two Patients and one Observation share one URI
        final URI mixedURI = URI.create("http://example.org/fhir/mixed/1");
        final IBaseResource observation = mock(IBaseResource.class);
        registerResource(type("PATIENT"), mixedURI, mock(IBaseResource.class));
        registerResource(type("OBSERVATION"), mixedURI, observation);
        registerResource(type("PATIENT"), mixedURI, mock(IBaseResource.class));
        // a) the duplicated type is ambiguous although another type is registered as well
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), mixedURI));
        // b) the type occurring only once wins over the ambiguity check
        assertSame(observation, packageRegistry.getUniqueResource(type("OBSERVATION"), mixedURI).orElseThrow());
        // c) the very same instance registered twice is still reported as ambiguous
        final URI sameInstanceURI = URI.create("http://example.org/fhir/same-instance/1");
        final IBaseResource singleInstance = mock(IBaseResource.class);
        registerResource(type("PATIENT"), sameInstanceURI, singleInstance);
        registerResource(type("PATIENT"), sameInstanceURI, singleInstance);
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), sameInstanceURI), "The implementation counts list entries and performs no de-duplication.");
        // d) duplicates inside a single package are detected as well
        final URI intraPackageURI = URI.create("http://example.org/fhir/intra-package/1");
        final IFhirPackage singlePackage = mock(IFhirPackage.class);
        registerResource(type("PATIENT"), intraPackageURI, mock(IBaseResource.class), singlePackage);
        registerResource(type("PATIENT"), intraPackageURI, mock(IBaseResource.class), singlePackage);
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), intraPackageURI), "Ambiguity detection must not depend on the originating package.");
    }

    @Test
    @DisplayName("getUniqueResource exposes a precise exception contract and keeps the registry usable")
    void testExceptionContractAndRegistryIntegrityAfterFailure() throws Exception {
        // given
        final URI duplicateURI = URI.create("http://example.org/fhir/Patient/duplicate");
        registerResource(type("PATIENT"), duplicateURI, mock(IBaseResource.class));
        registerResource(type("PATIENT"), duplicateURI, mock(IBaseResource.class));
        // a) the runtime type is exactly AmbiguousResourceURIException and carries the URI
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), duplicateURI));
        assertEquals(AmbiguousResourceURIException.class, exception.getClass(), "No subclass or wrapper may be thrown.");
        assertExceptionMentionsUri(exception, duplicateURI);
        // b) a failed lookup does not corrupt the indexes
        final URI uniqueURI = URI.create("http://example.org/fhir/Patient/unique");
        final IBaseResource uniqueResource = mock(IBaseResource.class);
        registerResource(type("PATIENT"), uniqueURI, uniqueResource);
        assertSame(uniqueResource, packageRegistry.getUniqueResource(type("PATIENT"), uniqueURI).orElseThrow(), "The singleton remains usable after a failed lookup.");
        // c) the failure is reproducible - nothing is memoised or swallowed
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), duplicateURI));
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), duplicateURI));
    }

    @Test
    @DisplayName("getUniqueResource reflects the lifecycle transitions around register()/clear()")
    void testLifecycleTransitionsAroundRegisterAndClear() throws Exception {
        // a) populated registry -> present Optional, cleared registry -> empty Optional
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/1");
        final IBaseResource firstInstance = mock(IBaseResource.class);
        registerResource(type("PATIENT"), resourceURI, firstInstance);
        assertSame(firstInstance, packageRegistry.getUniqueResource(type("PATIENT"), resourceURI).orElseThrow());
        clearRegistry(packageRegistry);
        assertTrue(packageRegistry.getUniqueResource(type("PATIENT"), resourceURI).isEmpty(), "clear() must remove the URI index entries used by the focal method.");
        // b) re-registration returns the freshly loaded instance
        final URI reloadedURI = URI.create("http://example.org/fhir/Patient/reloaded");
        final IBaseResource staleInstance = mock(IBaseResource.class);
        registerResource(type("PATIENT"), reloadedURI, staleInstance);
        clearRegistry(packageRegistry);
        final IBaseResource freshInstance = mock(IBaseResource.class);
        registerResource(type("PATIENT"), reloadedURI, freshInstance);
        final Optional<IBaseResource> reloaded = packageRegistry.getUniqueResource(type("PATIENT"), reloadedURI);
        assertSame(freshInstance, reloaded.orElseThrow(), "Stale entries must be gone.");
        assertNotSame(staleInstance, reloaded.orElseThrow());
        // c) installing a second package makes an already known URL ambiguous
        final URI shadowedURI = URI.create("http://example.org/fhir/Patient/second-pkg");
        final IFhirPackage firstPackage = mock(IFhirPackage.class);
        registerResource(type("PATIENT"), shadowedURI, mock(IBaseResource.class), firstPackage);
        assertTrue(packageRegistry.getUniqueResource(type("PATIENT"), shadowedURI).isPresent());
        final IFhirPackage secondPackage = mock(IFhirPackage.class);
        registerResource(type("PATIENT"), shadowedURI, mock(IBaseResource.class), secondPackage);
        assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), shadowedURI), "Ambiguity arises dynamically as soon as the second entry enters the multimap.");
    }

    @Test
    @DisplayName("concurrent readers observe a consistent snapshot of the registry")
    void testConcurrentAccessOnSharedSingleton() throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_READERS + 1);
        try {
            // ---- case 1: stable state - every reader sees exactly the same resource ----
            final URI stableURI = URI.create("http://example.org/fhir/Patient/concurrent-stable");
            final IBaseResource stableResource = mock(IBaseResource.class);
            registerResource(type("PATIENT"), stableURI, stableResource);
            final List<Future<List<Optional<IBaseResource>>>> readFutures = new ArrayList<>();
            for (int i = 0; i < CONCURRENT_READERS; i++) {
                readFutures.add(executor.submit(() -> {
                    final List<Optional<IBaseResource>> observed = new ArrayList<>(READS_PER_THREAD);
                    for (int j = 0; j < READS_PER_THREAD; j++) {
                        observed.add(packageRegistry.getUniqueResource(type("PATIENT"), stableURI));
                    }
                    return observed;
                }));
            }
            for (Future<List<Optional<IBaseResource>>> future : readFutures) {
                for (Optional<IBaseResource> observed : future.get(CONCURRENCY_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    assertTrue(observed.isPresent(), "Every reader must see the registered resource.");
                    assertSame(stableResource, observed.get(), "Every reader must see the same instance.");
                }
            }
            // ---- case 2: a URI that becomes ambiguous while readers keep polling ----
            final URI evolvingURI = URI.create("http://example.org/fhir/Patient/concurrent-dup");
            final IBaseResource firstDuplicate = mock(IBaseResource.class);
            final IBaseResource secondDuplicate = mock(IBaseResource.class);
            registerResource(type("PATIENT"), evolvingURI, firstDuplicate);
            final Queue<Object> outcomes = new ConcurrentLinkedQueue<>();
            final CountDownLatch readersStarted = new CountDownLatch(CONCURRENT_READERS);
            final List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < CONCURRENT_READERS; i++) {
                futures.add(executor.submit(() -> {
                    readersStarted.countDown();
                    for (int j = 0; j < READS_PER_THREAD; j++) {
                        try {
                            outcomes.add(packageRegistry.getUniqueResource(type("PATIENT"), evolvingURI));
                        } catch (RuntimeException | Error failure) {
                            outcomes.add(failure);
                        }
                    }
                }));
            }
            futures.add(executor.submit(() -> {
                try {
                    readersStarted.await(CONCURRENCY_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    Thread.sleep(5L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                registerResource(type("PATIENT"), evolvingURI, secondDuplicate);
            }));
            for (Future<?> future : futures) {
                future.get(CONCURRENCY_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            }
            assertFalse(outcomes.isEmpty(), "The readers must have produced observations.");
            for (Object outcome : outcomes) {
                if (outcome instanceof Throwable failure) {
                    // Only the documented ambiguity may escape - no corruption of the collections.
                    assertInstanceOf(AmbiguousResourceURIException.class, failure, "Unexpected failure while reading the registry concurrently.");
                } else {
                    @SuppressWarnings("unchecked")
                    final Optional<IBaseResource> observed = (Optional<IBaseResource>) outcome;
                    if (observed.isPresent()) {
                        final IBaseResource seen = observed.get();
                        assertNotNull(seen, "No partially filtered list may be exposed.");
                        assertTrue(seen == firstDuplicate || seen == secondDuplicate, "Only resources of the requested type may be returned.");
                    }
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("getUniqueResource documents the behaviour of half initialised registry entries")
    void testEntriesHoldingNullResourceInstances() throws Exception {
        // a) a single entry with a null resource reaches Optional.of(null) -> NullPointerException
        final URI nullResourceURI = URI.create("http://example.org/fhir/Patient/null-resource");
        registerResource(type("PATIENT"), nullResourceURI, null);
        assertThrows(NullPointerException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), nullResourceURI), "Optional.of(...) rejects null elements.");
        // b) two broken entries: the size check wins over the unwrapping -> ambiguity
        final URI nullResourceDuplicateURI = URI.create("http://example.org/fhir/Patient/null-resource-dup");
        registerResource(type("PATIENT"), nullResourceDuplicateURI, null);
        registerResource(type("PATIENT"), nullResourceDuplicateURI, null);
        final AmbiguousResourceURIException exception = assertThrows(AmbiguousResourceURIException.class, () -> packageRegistry.getUniqueResource(type("PATIENT"), nullResourceDuplicateURI));
        assertExceptionMentionsUri(exception, nullResourceDuplicateURI);
        // c) a valid entry of another type survives the broken one
        final IBaseResource observation = mock(IBaseResource.class);
        registerResource(type("OBSERVATION"), nullResourceURI, observation);
        assertSame(observation, packageRegistry.getUniqueResource(type("OBSERVATION"), nullResourceURI).orElseThrow(), "Only surviving candidates are unwrapped into an Optional.");
        // d) the failed call left the indexes intact
        final URI healthyURI = URI.create("http://example.org/fhir/Patient/healthy");
        final IBaseResource healthyResource = mock(IBaseResource.class);
        registerResource(type("PATIENT"), healthyURI, healthyResource);
        assertSame(healthyResource, packageRegistry.getUniqueResource(type("PATIENT"), healthyURI).orElseThrow(), "An internal failure must not corrupt the multimaps.");
    }

    /**
     * Empties every internal index of the registry. Used instead of touching the (possibly
     * private) fields of the class under test directly.
     */
    @SuppressWarnings("unchecked")
    private static void clearIndexes(Object registry) {
        for (String fieldName : new String[] { "packages", "resourcesByPackage", "resourcesByURI", "resourcesByType" }) {
            final Object index = findIndex(registry, fieldName);
            if (index instanceof Collection<?>) {
                ((Collection<Object>) index).clear();
            } else if (index instanceof Map<?, ?>) {
                ((Map<Object, Object>) index).clear();
            }
        }
    }
}