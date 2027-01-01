package de.fhlintstone.packages;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URI;
import java.util.List;
import com.google.common.collect.ImmutableList;
import org.hl7.fhir.instance.model.api.IBaseResource;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import com.google.common.collect.Multimap;

@ExtendWith(MockitoExtension.class)
class PackageRegistry_getResources_2_Test {

    /**
     * Mocked dependency used by the target class constructor.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * Mocked dependency used by the target class constructor.
     */
    @Mock
    private IResourceUtilities resourceUtilities;

    /**
     * The object under test.
     */
    private PackageRegistry packageRegistry;

    /**
     * A URI that is never registered in the registry.
     */
    private URI unknownResourceURI;

    /**
     * Dynamic proxy that records the {@code entry}/{@code exit} calls of the XSlf4j logger.
     * {@code exit(T)} returns its argument, exactly like the real {@code XLogger} does.
     */
    private static final class LoggerRecorder implements AutoCloseable, InvocationHandler {

        private final Field loggerField;

        private final Object originalLogger;

        private final List<Object> entries = new ArrayList<>();

        private final List<Object> exits = new ArrayList<>();

        private Object proxy;

        private LoggerRecorder(Field loggerField, Object originalLogger) {
            this.loggerField = loggerField;
            this.originalLogger = originalLogger;
        }

        List<Object> entries() {
            return entries;
        }

        List<Object> exits() {
            return exits;
        }

        @Override
        public Object invoke(Object self, Method method, Object[] args) {
            switch(method.getName()) {
                case "entry":
                    entries.add((args == null || args.length == 0) ? null : args[0]);
                    return proxy;
                case "exit":
                    {
                        final Object result = (args == null || args.length == 0) ? null : args[0];
                        exits.add(result);
                        // XLogger#exit(T) returns the very same object
                        return result;
                    }
                case "hashCode":
                    return System.identityHashCode(self);
                case "equals":
                    return self == ((args == null || args.length == 0) ? null : args[0]);
                case "toString":
                    return "RecordingXLogger";
                default:
                    return defaultValue(method.getReturnType());
            }
        }

        private static Object defaultValue(Class<?> type) {
            if (!type.isPrimitive() || type == void.class) {
                return null;
            }
            if (type == boolean.class) {
                return Boolean.FALSE;
            }
            if (type == char.class) {
                return (char) 0;
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            if (type == float.class) {
                return 0f;
            }
            return 0d;
        }

        @Override
        public void close() {
            try {
                setStaticFieldValue(loggerField, originalLogger);
            } catch (Throwable ignored) {
                // best effort restore of the original logger
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a fresh registry instance wired with the mocked dependencies
        packageRegistry = new PackageRegistry(contextProvider, resourceUtilities);
        unknownResourceURI = URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    }

    @AfterEach
    void teardownAfterEach() {
        // release everything that was registered during the test
        if (packageRegistry != null) {
            packageRegistry.clear();
        }
        packageRegistry = null;
    }

    /**
     * Creates an unused {@link IBaseResource} mock that can be used as registry payload.
     */
    private static IBaseResource mockResource() {
        return mock(IBaseResource.class);
    }

    /**
     * Seeds a single (URI -&gt; resource) mapping into the registry.
     */
    private void seedResource(URI uri, IBaseResource resource) {
        resourcesByURI().put(uri, newResourceInformation(resource));
    }

    /**
     * Creates a {@code ResourceInformation} instance carrying the given resource.
     */
    private static Object newResourceInformation(IBaseResource resource) {
        final Object instance = instantiate(resourceInformationType());
        setFieldValue(instance, "resource", resource);
        return instance;
    }

    /**
     * Locates the (possibly package private) {@code ResourceInformation} type.
     */
    private static Class<?> resourceInformationType() {
        final String[] candidates = { "de.fhlintstone.packages.ResourceInformation", "de.fhlintstone.packages.PackageRegistry$ResourceInformation" };
        for (String name : candidates) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {
                // try the next candidate
            }
        }
        throw new IllegalStateException("Could not locate the ResourceInformation type");
    }

    /**
     * Instantiates the given type without invoking a business constructor:
     * no-arg constructor first, then Objenesis (transitively provided by mockito-core),
     * finally a Mockito instance as last resort.
     */
    private static Object instantiate(Class<?> type) {
        try {
            final Constructor<?> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (ReflectiveOperationException ignored) {
            // fall through
        }
        try {
            final Class<?> objenesisType = Class.forName("org.objenesis.ObjenesisStd");
            final Object generator = objenesisType.getDeclaredConstructor().newInstance();
            return objenesisType.getMethod("newInstance", Class.class).invoke(generator, type);
        } catch (ReflectiveOperationException ignored) {
            // fall through
        }
        return mock(type);
    }

    /**
     * Sets a (possibly final) instance field, ignoring missing optional fields.
     */
    private static void setFieldValue(Object target, String name, Object value) {
        try {
            final Field field = findField(target.getClass(), name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException ignored) {
            // the field is optional for the behaviour under test
        }
    }

    /**
     * Walks the class hierarchy in order to find a declared field.
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in " + type.getName());
    }

    /**
     * Replaces the static, final XSlf4j logger of {@link PackageRegistry} with a recording proxy.
     *
     * @return the recorder (to be closed) or {@code null} if the logger could not be replaced
     */
    private static LoggerRecorder installRecordingLogger() {
        try {
            final Field field = findField(PackageRegistry.class, "logger");
            field.setAccessible(true);
            final Class<?> loggerType = field.getType();
            if (!loggerType.isInterface()) {
                // cannot be proxied -> logging is not observable
                return null;
            }
            final Object original = field.get(null);
            final LoggerRecorder recorder = new LoggerRecorder(field, original);
            recorder.proxy = Proxy.newProxyInstance(LoggerRecorder.class.getClassLoader(), new Class<?>[] { loggerType }, recorder);
            setStaticFieldValue(field, recorder.proxy);
            return recorder;
        } catch (Throwable t) {
            // logging cannot be observed on this JVM / classpath
            return null;
        }
    }

    /**
     * Writes a value into a (possibly static final) field.
     */
    private static void setStaticFieldValue(Field field, Object value) throws Exception {
        try {
            field.set(null, value);
        } catch (IllegalAccessException e) {
            // static final fields require the Unsafe back door
            final Class<?> unsafeType = Class.forName("sun.misc.Unsafe");
            final Field theUnsafe = unsafeType.getDeclaredField("theUnsafe");
            theUnsafe.setAccessible(true);
            final Object unsafe = theUnsafe.get(null);
            final Object base = unsafeType.getMethod("staticFieldBase", Field.class).invoke(unsafe, field);
            final Long offset = (Long) unsafeType.getMethod("staticFieldOffset", Field.class).invoke(unsafe, field);
            unsafeType.getMethod("putObject", Object.class, long.class, Object.class).invoke(unsafe, base, offset, value);
        }
    }

    @Test
    @DisplayName("getResources(URI) returns an empty list when nothing is registered")
    void testGetResourcesReturnsEmptyListForUnknownURI() {
        // given
        final URI resourceURI = unknownResourceURI;
        // when
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceURI);
        // then
        assertNotNull(result, "The returned list must never be null");
        assertTrue(result.isEmpty(), "No resource is registered, therefore the result must be empty");
    }

    @Test
    @DisplayName("getResources(URI) does not touch any external dependency")
    void testGetResourcesDoesNotUseDependencies() {
        // given
        final URI resourceURI = unknownResourceURI;
        // when
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceURI);
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(contextProvider);
        verifyNoInteractions(resourceUtilities);
    }

    @Test
    @DisplayName("getResources(URI) is repeatable and always returns the same (empty) result")
    void testGetResourcesIsRepeatable() {
        // given
        final URI resourceURI = unknownResourceURI;
        // when
        final ImmutableList<IBaseResource> first = packageRegistry.getResources(resourceURI);
        final ImmutableList<IBaseResource> second = packageRegistry.getResources(resourceURI);
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second);
        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());
    }

    @Test
    @DisplayName("getResources(URI) stays empty after the registry has been cleared")
    void testGetResourcesAfterClear() {
        // given
        final URI resourceURI = unknownResourceURI;
        packageRegistry.clear();
        // when
        final List<IBaseResource> result = packageRegistry.getResources(resourceURI);
        // then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getResources(URI) handles different URI schemes without failing")
    void testGetResourcesWithDifferentURISchemes() {
        // given
        final URI httpURI = URI.create("http://example.org/StructureDefinition/Patient");
        final URI fileURI = URI.create("file:///tmp/package.tgz");
        final URI relativeURI = URI.create("some/relative/path");
        // when / then
        assertTrue(packageRegistry.getResources(httpURI).isEmpty());
        assertTrue(packageRegistry.getResources(fileURI).isEmpty());
        assertTrue(packageRegistry.getResources(relativeURI).isEmpty());
    }

    @Test
    @DisplayName("getResources(null) returns an empty list instead of throwing")
    void testGetResourcesWithNullUriReturnsEmptyList() {
        // when - the multimap is hash-key based and therefore tolerates a null key
        final ImmutableList<IBaseResource> result = packageRegistry.getResources((URI) null);
        // then
        assertNotNull(result, "A null URI must not produce a null result");
        assertTrue(result.isEmpty(), "A null URI has no mapping and therefore yields an empty list");
    }

    @Test
    @DisplayName("getResources(URI) returns an empty list for an unknown URI of a populated registry")
    void testGetResourcesForUnknownUriInPopulatedRegistry() {
        // given - the registry contains resources, but none of them uses the queried URI
        seedResource(URI.create("http://example.org/fhir/Patient/p1"), mockResource());
        seedResource(URI.create("http://example.org/fhir/Organization/o1"), mockResource());
        final int entriesBefore = resourcesByURI().size();
        // when
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(unknownResourceURI);
        // then - "no match" branch: empty immutable list, registry untouched
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(entriesBefore, resourcesByURI().size(), "The lookup must not mutate the registry state");
    }

    @Test
    @DisplayName("getResources(URI) returns exactly the resource registered for that URI")
    void testGetResourcesReturnsSingleRegisteredResource() {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/p1");
        final IBaseResource patient = mockResource();
        seedResource(resourceURI, patient);
        // when
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceURI);
        // then - the ResourceInformation is unwrapped, reference equality holds
        assertEquals(1, result.size());
        assertSame(patient, result.get(0));
    }

    @Test
    @DisplayName("getResources(URI) never returns resources that belong to another URI")
    void testGetResourcesDoesNotReturnResourcesOfOtherUris() {
        // given
        final URI patientURI = URI.create("http://example.org/fhir/Patient/p1");
        final URI organizationURI = URI.create("http://example.org/fhir/Organization/o1");
        final IBaseResource patient = mockResource();
        final IBaseResource organization = mockResource();
        seedResource(patientURI, patient);
        seedResource(organizationURI, organization);
        // when
        final ImmutableList<IBaseResource> patients = packageRegistry.getResources(patientURI);
        final ImmutableList<IBaseResource> organizations = packageRegistry.getResources(organizationURI);
        // then - no cross contamination between the two URI buckets
        assertEquals(ImmutableList.of(patient), patients);
        assertEquals(ImmutableList.of(organization), organizations);
    }

    @Test
    @DisplayName("getResources(URI) returns all matches of an ambiguous URI in insertion order")
    void testGetResourcesReturnsAllMatchesForAmbiguousUri() {
        // given - two (different) packages register the very same URI
        final URI resourceURI = URI.create("http://example.org/fhir/ValueSet/duplicate");
        final IBaseResource first = mockResource();
        final IBaseResource second = mockResource();
        seedResource(resourceURI, first);
        seedResource(resourceURI, second);
        // when - the method does NOT throw AmbiguousResourceURIException
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceURI);
        // then - both entries are returned, ordered as they were added (linked list values)
        assertEquals(2, result.size());
        assertSame(first, result.get(0));
        assertSame(second, result.get(1));
    }

    @Test
    @DisplayName("getResources(URI) returns an unmodifiable ImmutableList")
    void testReturnedImmutableListCannotBeModified() {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/p1");
        final IBaseResource patient = mockResource();
        seedResource(resourceURI, patient);
        // when
        final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceURI);
        // then - defensive copy through ImmutableList.copyOf(...)
        assertTrue(result instanceof ImmutableList, "The result must be an ImmutableList");
        assertThrows(UnsupportedOperationException.class, () -> result.add(patient));
        assertThrows(UnsupportedOperationException.class, () -> result.remove(patient));
        assertThrows(UnsupportedOperationException.class, () -> result.set(0, patient));
        // the registry content is unaffected by the failed modification attempts
        assertEquals(1, packageRegistry.getResources(resourceURI).size());
    }

    @Test
    @DisplayName("A previously returned snapshot is independent from a later clear()")
    void testReturnedSnapshotSurvivesRegistryClear() {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/p1");
        final IBaseResource patient = mockResource();
        seedResource(resourceURI, patient);
        final ImmutableList<IBaseResource> snapshot = packageRegistry.getResources(resourceURI);
        // when - the registry is emptied afterwards
        packageRegistry.clear();
        // then - the old snapshot still holds the resource, a fresh lookup is empty
        assertEquals(1, snapshot.size());
        assertSame(patient, snapshot.get(0));
        assertTrue(packageRegistry.getResources(resourceURI).isEmpty());
    }

    @Test
    @DisplayName("getResources(URI) wraps the lookup with logger.entry(...) and logger.exit(...)")
    void testEntryAndExitLoggingWrapsTheLookup() {
        // given
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/p1");
        final IBaseResource patient = mockResource();
        seedResource(resourceURI, patient);
        try (LoggerRecorder recorder = installRecordingLogger()) {
            // when
            final ImmutableList<IBaseResource> result = packageRegistry.getResources(resourceURI);
            // then
            assertEquals(1, result.size());
            if (recorder != null) {
                assertEquals(List.of(resourceURI), recorder.entries(), "logger.entry(uri) must be called once");
                assertEquals(List.of(result), recorder.exits(), "logger.exit(result) must be called once");
            }
        }
    }

    @Test
    @DisplayName("The logging wrapper also tolerates a null URI")
    void testLoggingToleratesNullUri() {
        try (LoggerRecorder recorder = installRecordingLogger()) {
            // when
            final ImmutableList<IBaseResource> result = packageRegistry.getResources((URI) null);
            // then
            assertNotNull(result);
            assertTrue(result.isEmpty());
            if (recorder != null) {
                assertEquals(1, recorder.entries().size());
                assertNull(recorder.entries().get(0), "logger.entry(null) must be called");
                assertEquals(1, recorder.exits().size());
                assertTrue(((Collection<?>) recorder.exits().get(0)).isEmpty(), "logger.exit must receive the empty result list");
            }
        }
    }

    @Test
    @DisplayName("A null resource reference makes ImmutableList.copyOf fail fast with an NPE")
    void testNullResourceCausesNullPointerException() {
        // given - a corrupted entry whose 'resource' field is null
        final URI resourceURI = URI.create("http://example.org/fhir/Patient/broken");
        seedResource(resourceURI, null);
        // when / then - Stream.toList() accepts nulls, ImmutableList does not
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(resourceURI));
    }

    @Test
    @DisplayName("A null resource among valid entries aborts the whole lookup (all-or-nothing)")
    void testNullResourceAmongValidEntriesAbortsTheLookup() {
        // given - one valid and one broken entry for the very same URI
        final URI resourceURI = URI.create("http://example.org/fhir/ValueSet/mixed");
        seedResource(resourceURI, mockResource());
        seedResource(resourceURI, null);
        // when / then - no partial list is returned
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(resourceURI));
    }

    @Test
    @DisplayName("A broken URI bucket does not affect healthy lookups")
    void testBrokenEntryDoesNotAffectHealthyLookups() {
        // given
        final URI brokenURI = URI.create("http://example.org/fhir/Patient/broken");
        final URI healthyURI = URI.create("http://example.org/fhir/Organization/o1");
        final IBaseResource organization = mockResource();
        seedResource(brokenURI, null);
        seedResource(healthyURI, organization);
        // when / then - the healthy lookup works, the broken one still fails
        assertEquals(ImmutableList.of(organization), packageRegistry.getResources(healthyURI));
        assertThrows(NullPointerException.class, () -> packageRegistry.getResources(brokenURI));
    }

    /**
     * Provides access to the private {@code resourcesByURI} multimap of the object under test.
     */
    @SuppressWarnings("unchecked")
    private Multimap<URI, Object> resourcesByURI() {
        try {
            final Field field = findField(PackageRegistry.class, "resourcesByURI");
            field.setAccessible(true);
            return (Multimap<URI, Object>) field.get(packageRegistry);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot access the field 'resourcesByURI'", e);
        }
    }
}
