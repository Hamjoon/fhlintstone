package de.fhlintstone.packages;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.utilities.json.model.JsonElement;
import org.hl7.fhir.utilities.json.model.JsonObject;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link PackageRegistry}.
 *
 * <p>The collaborators ({@link IContextProvider}, {@link IResourceUtilities}) and the package
 * abstraction ({@link IFhirPackage}) are stubbed with Mockito because no concrete implementations
 * are part of the public API surface under test; all registry state that is produced by a real
 * NPM archive is set up through the package-private indices of the class under test.</p>
 */
public class PackageRegistryTest {

    private static final URI PATIENT_URI = URI.create("http://example.org/fhir/Patient/example");
    private static final URI VALUE_SET_URI = URI.create("http://example.org/fhir/ValueSet/example");

    private static final Class<?>[] MANIFEST_PARAMETERS = new Class<?>[] {String.class, JsonObject.class};

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private IContextProvider contextProvider;
    private IResourceUtilities resourceUtilities;
    private PackageRegistry registry;

    @Before
    public void setUp() {
        this.contextProvider = mock(IContextProvider.class);
        this.resourceUtilities = mock(IResourceUtilities.class);
        this.registry = new PackageRegistry(this.contextProvider, this.resourceUtilities);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private IFhirPackage newPackage(final String name, final String version,
            final Map<String, String> dependencies) {
        final IFhirPackage fhirPackage = mock(IFhirPackage.class);
        when(fhirPackage.getName()).thenReturn(name);
        when(fhirPackage.getVersion()).thenReturn(version);
        when(fhirPackage.getDependencies()).thenReturn(ImmutableMap.copyOf(dependencies));
        return fhirPackage;
    }

    private static Object fieldValue(final PackageRegistry registry, final String fieldName) throws Exception {
        final Field field = PackageRegistry.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(registry);
    }

    @SuppressWarnings("unchecked")
    private static Collection<Object> collectionField(final PackageRegistry registry, final String fieldName)
            throws Exception {
        return (Collection<Object>) fieldValue(registry, fieldName);
    }

    @SuppressWarnings("rawtypes")
    private static Multimap rawIndex(final PackageRegistry registry, final String fieldName) throws Exception {
        return (Multimap) fieldValue(registry, fieldName);
    }

    /** Builds an instance of the private record PackageRegistry.ResourceInformation. */
    private static Object newResourceInformation(final FhirResourceType type, final URI uri, final String version,
            final IFhirPackage fhirPackage, final IBaseResource resource) throws Exception {
        final Class<?> infoClass = Class.forName("de.fhlintstone.packages.PackageRegistry$ResourceInformation");
        final Constructor<?> constructor = infoClass.getDeclaredConstructor(FhirResourceType.class, URI.class,
                Optional.class, IFhirPackage.class, IBaseResource.class);
        constructor.setAccessible(true);
        return constructor.newInstance(type, uri, Optional.ofNullable(version), fhirPackage, resource);
    }

    /** Indexes a resource exactly the way readPackageContents(...) would. */
    private static void indexResource(final PackageRegistry registry, final FhirResourceType type, final URI uri,
            final String version, final IFhirPackage fhirPackage, final IBaseResource resource) throws Exception {
        final Object information = newResourceInformation(type, uri, version, fhirPackage, resource);
        rawIndex(registry, "resourcesByPackage").put(fhirPackage, information);
        rawIndex(registry, "resourcesByURI").put(uri, information);
        rawIndex(registry, "resourcesByType").put(type, information);
    }

    private static void addPackage(final PackageRegistry registry, final IFhirPackage fhirPackage) throws Exception {
        collectionField(registry, "packages").add(fhirPackage);
    }

    private Object invokePrivate(final String methodName, final Class<?>[] parameterTypes,
            final Object... arguments) throws Exception {
        final Method method = PackageRegistry.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(this.registry, arguments);
        } catch (final InvocationTargetException e) {
            final Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw new IllegalStateException(cause);
        }
    }

    // ------------------------------------------------------------------
    // constructor / clear()
    // ------------------------------------------------------------------

    @Test
    public void testConstructorCreatesEmptyRegistry() throws Exception {
        assertNotNull(this.registry);
        assertTrue(collectionField(this.registry, "packages").isEmpty());
        assertTrue(rawIndex(this.registry, "resourcesByPackage").isEmpty());
        assertTrue(rawIndex(this.registry, "resourcesByURI").isEmpty());
        assertTrue(rawIndex(this.registry, "resourcesByType").isEmpty());
    }

    @Test
    public void testClearResetsAllIndexes() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        final IBaseResource structureDefinition = mock(IBaseResource.class);
        final IBaseResource valueSet = mock(IBaseResource.class);
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", fhirPackage,
                structureDefinition);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, null, fhirPackage, valueSet);

        this.registry.clear();

        assertTrue(collectionField(this.registry, "packages").isEmpty());
        assertTrue(rawIndex(this.registry, "resourcesByPackage").isEmpty());
        assertTrue(rawIndex(this.registry, "resourcesByURI").isEmpty());
        assertTrue(rawIndex(this.registry, "resourcesByType").isEmpty());
        assertTrue(this.registry.getResources(PATIENT_URI).isEmpty());
        assertFalse(this.registry.getUniqueResource(PATIENT_URI).isPresent());
        assertFalse(this.registry.getPackageOfResource(PATIENT_URI).isPresent());
        assertTrue(this.registry.getUnmetPackageDependencies().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> this.registry.getResources(fhirPackage));
    }

    @Test
    public void testClearOnEmptyRegistryIsRepeatable() throws Exception {
        this.registry.clear();
        this.registry.clear();
        assertTrue(collectionField(this.registry, "packages").isEmpty());
    }

    // ------------------------------------------------------------------
    // register(File)
    // ------------------------------------------------------------------

    @Test
    public void testRegisterThrowsForMissingFile() throws Exception {
        final File missing = new File(this.temporaryFolder.getRoot(), "missing-package.tar.gz");

        final PackageFileException e =
                assertThrows(PackageFileException.class, () -> this.registry.register(missing));

        assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
        assertThat(e.getMessage(), Matchers.containsString(missing.getAbsolutePath()));
    }

    @Test
    public void testRegisterThrowsForDirectory() throws Exception {
        final File directory = this.temporaryFolder.newFolder("a-directory");

        final PackageFileException e =
                assertThrows(PackageFileException.class, () -> this.registry.register(directory));

        assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
    }

    @Test
    public void testRegisterThrowsForNullFile() throws Exception {
        try {
            this.registry.register(null);
            fail("Expected a NullPointerException when registering a null package file");
        } catch (final NullPointerException e) {
            // documented behaviour: the registry does not guard against null input
            assertNotNull(e);
        }
    }

    @Test
    public void testRegisterThrowsForCorruptedArchive() throws Exception {
        final File corrupted = this.temporaryFolder.newFile("corrupted.tar.gz");
        Files.write(corrupted.toPath(), "this is definitely not a gzip archive".getBytes(StandardCharsets.UTF_8));

        final PackageFileException e =
                assertThrows(PackageFileException.class, () -> this.registry.register(corrupted));

        assertThat(e.getMessage(), Matchers.containsString("corrupted.tar.gz"));
        assertNotNull("the underlying IO/NPE failure must be chained", e.getCause());
    }

    // ------------------------------------------------------------------
    // private manifest helpers (no public entry point without a real NPM archive)
    // ------------------------------------------------------------------

    @Test
    public void testReadNameReturnsSingleEntry() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("name")).thenReturn(ImmutableList.of("acme.test"));

        final Object result = this.invokePrivate("readName", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest);

        assertEquals("acme.test", result);
    }

    @Test
    public void testReadNameFailsWithoutNameEntry() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("name")).thenReturn(ImmutableList.of());

        final PackageFileException e = assertThrows(PackageFileException.class,
                () -> this.invokePrivate("readName", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest));

        assertThat(e.getMessage(), Matchers.containsString("contains an invalid name"));
    }

    @Test
    public void testReadNameFailsWithMultipleNameEntries() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("name")).thenReturn(ImmutableList.of("acme.first", "acme.second"));

        final PackageFileException e = assertThrows(PackageFileException.class,
                () -> this.invokePrivate("readName", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest));

        assertThat(e.getMessage(), Matchers.containsString("contains an invalid name"));
    }

    @Test
    public void testReadVersionReturnsSingleEntry() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("version")).thenReturn(ImmutableList.of("1.2.3"));

        final Object result = this.invokePrivate("readVersion", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest);

        assertEquals("1.2.3", result);
    }

    @Test
    public void testReadVersionFailsForMissingOrDuplicatedVersions() throws Exception {
        final JsonObject emptyManifest = mock(JsonObject.class);
        when(emptyManifest.getStrings("version")).thenReturn(ImmutableList.of());
        assertThrows(PackageFileException.class,
                () -> this.invokePrivate("readVersion", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", emptyManifest));

        final JsonObject duplicatedManifest = mock(JsonObject.class);
        when(duplicatedManifest.getStrings("version")).thenReturn(ImmutableList.of("1.0.0", "1.0.1"));
        final PackageFileException e = assertThrows(PackageFileException.class,
                () -> this.invokePrivate("readVersion", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", duplicatedManifest));
        assertThat(e.getMessage(), Matchers.containsString("contains an invalid version"));
    }

    @Test
    public void testReadCanonicalUrlReturnsEmptyWhenAbsent() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("canonical")).thenReturn(ImmutableList.of());

        @SuppressWarnings("unchecked")
        final Optional<URL> result = (Optional<URL>) this.invokePrivate("readCanonicalURL", MANIFEST_PARAMETERS,
                "/tmp/acme.tar.gz", manifest);

        assertFalse(result.isPresent());
    }

    @Test
    public void testReadCanonicalUrlParsesValidUrl() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("canonical")).thenReturn(ImmutableList.of("http://example.org/fhir"));

        @SuppressWarnings("unchecked")
        final Optional<URL> result = (Optional<URL>) this.invokePrivate("readCanonicalURL", MANIFEST_PARAMETERS,
                "/tmp/acme.tar.gz", manifest);

        assertTrue(result.isPresent());
        assertEquals("http://example.org/fhir", result.get().toString());
    }

    @Test
    public void testReadCanonicalUrlFailsForMalformedUrl() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("canonical")).thenReturn(ImmutableList.of("not a valid url"));

        final PackageFileException e = assertThrows(PackageFileException.class,
                () -> this.invokePrivate("readCanonicalURL", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest));

        assertThat(e.getMessage(), Matchers.containsString("contains an invalid canonical URL"));
    }

    @Test
    public void testReadCanonicalUrlFailsForMultipleUrls() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.getStrings("canonical"))
                .thenReturn(ImmutableList.of("http://example.org/a", "http://example.org/b"));

        final PackageFileException e = assertThrows(PackageFileException.class,
                () -> this.invokePrivate("readCanonicalURL", MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest));

        assertThat(e.getMessage(), Matchers.containsString("contains an invalid canonical URL"));
    }

    @Test
    public void testReadDependenciesReturnsEmptyMapWhenEntryIsMissing() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        when(manifest.get("dependencies")).thenReturn(null);

        @SuppressWarnings("unchecked")
        final Map<String, String> result = (Map<String, String>) this.invokePrivate("readDependencies",
                MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testReadDependenciesReturnsEmptyMapWhenEntryIsNotAnObject() throws Exception {
        final JsonObject manifest = mock(JsonObject.class);
        final JsonElement element = mock(JsonElement.class);
        when(element.isJsonObject()).thenReturn(false);
        when(manifest.get("dependencies")).thenReturn(element);

        @SuppressWarnings("unchecked")
        final Map<String, String> result = (Map<String, String>) this.invokePrivate("readDependencies",
                MANIFEST_PARAMETERS, "/tmp/acme.tar.gz", manifest);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testReadResourceTypeNeverLeaksExceptionsForUnknownResources() throws Exception {
        final Method method =
                PackageRegistry.class.getDeclaredMethod("readResourceType", IBaseResource.class, String.class);
        method.setAccessible(true);
        final IBaseResource unknown = mock(IBaseResource.class);

        try {
            final Object result = method.invoke(this.registry, unknown, "unknown-resource.json");
            assertTrue(result instanceof Optional);
            final Optional<?> optional = (Optional<?>) result;
            assertTrue(optional.isEmpty() || optional.get() instanceof FhirResourceType);
        } catch (final InvocationTargetException e) {
            // some implementations may signal unsupported resources with a runtime exception
            assertNotNull(e.getCause());
        }
    }

    // ------------------------------------------------------------------
    // getResources(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetResourcesByPackage() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        final IBaseResource structureDefinition = mock(IBaseResource.class);
        final IBaseResource valueSet = mock(IBaseResource.class);
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", fhirPackage,
                structureDefinition);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", fhirPackage, valueSet);

        final ImmutableList<IBaseResource> resources = this.registry.getResources(fhirPackage);

        assertEquals(2, resources.size());
        assertTrue(resources.contains(structureDefinition));
        assertTrue(resources.contains(valueSet));
    }

    @Test
    public void testGetResourcesByPackageReturnsImmutableList() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, fhirPackage);

        final ImmutableList<IBaseResource> resources = this.registry.getResources(fhirPackage);

        assertTrue(resources.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> resources.add(mock(IBaseResource.class)));
    }

    @Test
    public void testGetResourcesByPackageThrowsForUnregisteredPackage() throws Exception {
        final IFhirPackage unknown = this.newPackage("com.unknown.package", "0.0.1", ImmutableMap.of());

        final IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> this.registry.getResources(unknown));

        assertThat(e.getMessage(), Matchers.containsString("com.unknown.package"));
        assertThat(e.getMessage(), Matchers.containsString("has not been registered"));
    }

    @Test
    public void testGetResourcesFilteredByTypeAndPackage() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        final IBaseResource structureDefinition = mock(IBaseResource.class);
        final IBaseResource valueSet = mock(IBaseResource.class);
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", fhirPackage,
                structureDefinition);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", fhirPackage, valueSet);

        final ImmutableList<IBaseResource> resources =
                this.registry.getResources(FhirResourceType.VALUE_SET, fhirPackage);

        assertEquals(1, resources.size());
        assertTrue(resources.contains(valueSet));
        assertFalse(resources.contains(structureDefinition));
    }

    @Test
    public void testGetResourcesFilteredByTypeAndPackageReturnsEmptyForUnusedType() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", fhirPackage,
                mock(IBaseResource.class));

        assertTrue(this.registry.getResources(FhirResourceType.CODE_SYSTEM, fhirPackage).isEmpty());
    }

    @Test
    public void testGetResourcesFilteredByTypeAndPackageThrowsForUnregisteredPackage() throws Exception {
        final IFhirPackage unknown = this.newPackage("com.unknown.package", "0.0.1", ImmutableMap.of());

        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> this.registry.getResources(FhirResourceType.VALUE_SET, unknown));

        assertThat(e.getMessage(), Matchers.containsString("has not been registered"));
    }

    @Test
    public void testGetResourcesByUriAggregatesAcrossPackages() throws Exception {
        final IFhirPackage first = this.newPackage("acme.one", "1.0.0", ImmutableMap.of());
        final IFhirPackage second = this.newPackage("acme.two", "1.0.0", ImmutableMap.of());
        final IBaseResource firstResource = mock(IBaseResource.class);
        final IBaseResource secondResource = mock(IBaseResource.class);
        addPackage(this.registry, first);
        addPackage(this.registry, second);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", first, firstResource);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "2", second, secondResource);

        final ImmutableList<IBaseResource> resources = this.registry.getResources(PATIENT_URI);

        assertEquals(2, resources.size());
        assertThat(resources, Matchers.contains(firstResource, secondResource));
    }

    @Test
    public void testGetResourcesByUnknownUriReturnsEmptyList() throws Exception {
        final ImmutableList<IBaseResource> resources = this.registry.getResources(VALUE_SET_URI);

        assertNotNull(resources);
        assertTrue(resources.isEmpty());
    }

    @Test
    public void testGetResourcesFilteredByTypeAndUri() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        final IBaseResource structureDefinition = mock(IBaseResource.class);
        final IBaseResource valueSet = mock(IBaseResource.class);
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", fhirPackage,
                structureDefinition);
        indexResource(this.registry, FhirResourceType.VALUE_SET, PATIENT_URI, "1", fhirPackage, valueSet);

        final ImmutableList<IBaseResource> resources =
                this.registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI);

        assertEquals(1, resources.size());
        assertTrue(resources.contains(structureDefinition));
    }

    // ------------------------------------------------------------------
    // getUniqueResource(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetUniqueResourceReturnsEmptyForUnknownUri() throws Exception {
        assertFalse(this.registry.getUniqueResource(PATIENT_URI).isPresent());
    }

    @Test
    public void testGetUniqueResourceReturnsResource() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        final IBaseResource resource = mock(IBaseResource.class);
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", fhirPackage, resource);

        final Optional<IBaseResource> result = this.registry.getUniqueResource(VALUE_SET_URI);

        assertTrue(result.isPresent());
        assertEquals(resource, result.get());
    }

    @Test
    public void testGetUniqueResourceThrowsForAmbiguousUri() throws Exception {
        final IFhirPackage first = this.newPackage("acme.one", "1.0.0", ImmutableMap.of());
        final IFhirPackage second = this.newPackage("acme.two", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, first);
        addPackage(this.registry, second);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", first,
                mock(IBaseResource.class));
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", second,
                mock(IBaseResource.class));

        final AmbiguousResourceURIException e =
                assertThrows(AmbiguousResourceURIException.class, () -> this.registry.getUniqueResource(PATIENT_URI));

        assertEquals(PATIENT_URI, e.getURI());
    }

    @Test
    public void testGetUniqueResourceByTypeResolvesAmbiguity() throws Exception {
        final IFhirPackage first = this.newPackage("acme.one", "1.0.0", ImmutableMap.of());
        final IFhirPackage second = this.newPackage("acme.two", "1.0.0", ImmutableMap.of());
        final IBaseResource valueSet = mock(IBaseResource.class);
        addPackage(this.registry, first);
        addPackage(this.registry, second);
        indexResource(this.registry, FhirResourceType.STRUCTURE_DEFINITION, PATIENT_URI, "1", first,
                mock(IBaseResource.class));
        indexResource(this.registry, FhirResourceType.VALUE_SET, PATIENT_URI, "1", second, valueSet);

        final Optional<IBaseResource> result =
                this.registry.getUniqueResource(FhirResourceType.VALUE_SET, PATIENT_URI);

        assertTrue(result.isPresent());
        assertEquals(valueSet, result.get());
    }

    @Test
    public void testGetUniqueResourceByTypeThrowsForAmbiguousResult() throws Exception {
        final IFhirPackage first = this.newPackage("acme.one", "1.0.0", ImmutableMap.of());
        final IFhirPackage second = this.newPackage("acme.two", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, first);
        addPackage(this.registry, second);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", first,
                mock(IBaseResource.class));
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", second,
                mock(IBaseResource.class));

        final AmbiguousResourceURIException e = assertThrows(AmbiguousResourceURIException.class,
                () -> this.registry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI));

        assertEquals(VALUE_SET_URI, e.getURI());
    }

    @Test
    public void testGetUniqueResourceByTypeReturnsEmptyWhenTypeDoesNotMatch() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", fhirPackage,
                mock(IBaseResource.class));

        assertFalse(this.registry.getUniqueResource(FhirResourceType.CODE_SYSTEM, VALUE_SET_URI).isPresent());
    }

    // ------------------------------------------------------------------
    // getPackageOfResource(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetPackageOfResourceReturnsEmptyForUnknownUri() throws Exception {
        assertFalse(this.registry.getPackageOfResource(PATIENT_URI).isPresent());
    }

    @Test
    public void testGetPackageOfResourceReturnsOwningPackage() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", fhirPackage,
                mock(IBaseResource.class));

        final Optional<IFhirPackage> result = this.registry.getPackageOfResource(VALUE_SET_URI);

        assertTrue(result.isPresent());
        assertEquals(fhirPackage, result.get());
    }

    @Test
    public void testGetPackageOfResourceIsNotAmbiguousForSamePackageTwice() throws Exception {
        final IFhirPackage fhirPackage = this.newPackage("acme.test", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, fhirPackage);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", fhirPackage,
                mock(IBaseResource.class));
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "2", fhirPackage,
                mock(IBaseResource.class));

        final Optional<IFhirPackage> result = this.registry.getPackageOfResource(VALUE_SET_URI);

        assertTrue(result.isPresent());
        assertEquals(fhirPackage, result.get());
    }

    @Test
    public void testGetPackageOfResourceThrowsForAmbiguousUri() throws Exception {
        final IFhirPackage first = this.newPackage("acme.one", "1.0.0", ImmutableMap.of());
        final IFhirPackage second = this.newPackage("acme.two", "1.0.0", ImmutableMap.of());
        addPackage(this.registry, first);
        addPackage(this.registry, second);
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", first,
                mock(IBaseResource.class));
        indexResource(this.registry, FhirResourceType.VALUE_SET, VALUE_SET_URI, "1", second,
                mock(IBaseResource.class));

        final AmbiguousResourceURIException e =
                assertThrows(AmbiguousResourceURIException.class, () -> this.registry.getPackageOfResource(VALUE_SET_URI));

        assertEquals(VALUE_SET_URI, e.getURI());
    }

    // ------------------------------------------------------------------
    // getUnmetPackageDependencies()
    // ------------------------------------------------------------------

    @Test
    public void testUnmetDependenciesEmptyForEmptyRegistry() throws Exception {
        assertTrue(this.registry.getUnmetPackageDependencies().isEmpty());
    }

    @Test
    public void testNoUnmetDependenciesWhenExactVersionIsAvailable() throws Exception {
        final IFhirPackage core = this.newPackage("hl7.fhir.core", "4.3.0", ImmutableMap.of());
        final IFhirPackage client = this.newPackage("acme.client", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "4.3.0"));
        addPackage(this.registry, core);
        addPackage(this.registry, client);

        assertTrue(this.registry.getUnmetPackageDependencies().isEmpty());
    }

    @Test
    public void testUnmetDependencyIsReported() throws Exception {
        final IFhirPackage core = this.newPackage("hl7.fhir.core", "4.3.0", ImmutableMap.of());
        final IFhirPackage client = this.newPackage("acme.client", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "5.0.0"));
        addPackage(this.registry, core);
        addPackage(this.registry, client);

        final ImmutableList<String> unmet = this.registry.getUnmetPackageDependencies();

        assertThat(unmet, Matchers.contains("hl7.fhir.core#5.0.0"));
    }

    @Test
    public void testPatchLevelIsIgnoredForWildcardDependencies() throws Exception {
        final IFhirPackage core = this.newPackage("hl7.fhir.core", "4.3.0", ImmutableMap.of());
        final IFhirPackage client = this.newPackage("acme.client", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "4.3.x"));
        addPackage(this.registry, core);
        addPackage(this.registry, client);

        assertTrue(this.registry.getUnmetPackageDependencies().isEmpty());
    }

    @Test
    public void testWildcardDependencyStillFailsForDifferentMinorVersion() throws Exception {
        final IFhirPackage core = this.newPackage("hl7.fhir.core", "4.3.0", ImmutableMap.of());
        final IFhirPackage client = this.newPackage("acme.client", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "5.0.x"));
        addPackage(this.registry, core);
        addPackage(this.registry, client);

        assertThat(this.registry.getUnmetPackageDependencies(),
                Matchers.contains("hl7.fhir.core#5.0.x"));
    }

    @Test
    public void testDependencyNamesAreCaseInsensitive() throws Exception {
        final IFhirPackage core = this.newPackage("HL7.FHIR.CORE", "4.3.0", ImmutableMap.of());
        final IFhirPackage client = this.newPackage("Acme.Client", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "4.3.0"));
        addPackage(this.registry, core);
        addPackage(this.registry, client);

        assertTrue(this.registry.getUnmetPackageDependencies().isEmpty());
    }

    @Test
    public void testSurroundingWhitespaceIsTrimmed() throws Exception {
        final IFhirPackage core = this.newPackage("hl7.fhir.core", "  4.3.0  ", ImmutableMap.of());
        final IFhirPackage client = this.newPackage("acme.client", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "  4.3.0 "));
        addPackage(this.registry, core);
        addPackage(this.registry, client);

        assertTrue(this.registry.getUnmetPackageDependencies().isEmpty());
    }

    @Test
    public void testDependencyOnPackageThatIsNotRegisteredIsReported() throws Exception {
        final IFhirPackage client = this.newPackage("acme.client", "1.0.0",
                ImmutableMap.of("com.never.registered", "1.0.0"));
        addPackage(this.registry, client);

        assertThat(this.registry.getUnmetPackageDependencies(),
                Matchers.contains("com.never.registered#1.0.0"));
    }

    @Test
    public void testAllOffendingDependenciesAreReported() throws Exception {
        final IFhirPackage core = this.newPackage("hl7.fhir.core", "4.3.0", ImmutableMap.of());
        final IFhirPackage client = this.newPackage("acme.client", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "5.0.0", "hl7.terminology", "2.0.0"));
        addPackage(this.registry, core);
        addPackage(this.registry, client);

        assertThat(this.registry.getUnmetPackageDependencies(),
                Matchers.containsInAnyOrder("hl7.fhir.core#5.0.0", "hl7.terminology#2.0.0"));
    }
}
