package de.fhlintstone.packages;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Comprehensive JUnit 4 test suite for {@link PackageRegistry}.
 *
 * <p>Covers every public method of {@link PackageRegistry} / {@link IPackageRegistry}:
 * typical use, boundary conditions and error scenarios.</p>
 *
 * <p>Note: the registry's resource indexes can only be filled by {@code register(File)}, which needs a
 * genuine npm {@code .tar.gz} fixture. Those fixtures are not available here, therefore the reachable
 * branches of {@code register()} (file validation and archive/manifest parsing failures) are covered,
 * and the query methods are covered for the "nothing registered yet" contract plus the guard clauses.</p>
 */
public class PackageRegistryTest {

    /** An URI that can never be resolved while no package has been loaded. */
    private static final URI UNKNOWN_URI =
            URI.create("http://example.org/fhir/StructureDefinition/does-not-exist");

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private PackageRegistry registry;

    @Before
    public void setUp() {
        // IContextProvider / IResourceUtilities are library interfaces without any public
        // implementation in the supplied API, hence they are the only collaborators that
        // can be supplied to the public constructor.
        registry = new PackageRegistry(
                Mockito.mock(IContextProvider.class), Mockito.mock(IResourceUtilities.class));
    }

    /* ------------------------------------------------------------------ */
    /* helpers                                                             */
    /* ------------------------------------------------------------------ */

    /**
     * Builds a stand-in for a loaded FHIR package. Only the three accessors that
     * {@code getUnmetPackageDependencies()} relies upon are stubbed.
     */
    private static IFhirPackage fakePackage(String name, String version, Map<String, String> dependencies) {
        final IFhirPackage result = Mockito.mock(IFhirPackage.class);
        Mockito.when(result.getName()).thenReturn(name);
        Mockito.when(result.getVersion()).thenReturn(version);
        Mockito.when(result.getDependencies()).thenReturn(ImmutableMap.copyOf(dependencies));
        return result;
    }

    /* ------------------------------------------------------------------ */
    /* construction / initial state                                        */
    /* ------------------------------------------------------------------ */

    @Test
    public void testNewRegistryIsCompletelyEmpty() {
        assertNotNull(registry);
        assertTrue("no package may be pre-registered", registry.packages.isEmpty());
        assertTrue("resource index by package must be empty", registry.resourcesByPackage.isEmpty());
        assertTrue("resource index by URI must be empty", registry.resourcesByURI.isEmpty());
        assertTrue("resource index by type must be empty", registry.resourcesByType.isEmpty());
    }

    @Test
    public void testRegistryIsUsableThroughItsInterface() {
        final IPackageRegistry subject = registry;
        assertThat(subject.getUnmetPackageDependencies(), empty());
        assertEquals(Optional.empty(), subject.getPackageOfResource(UNKNOWN_URI));
    }

    /* ------------------------------------------------------------------ */
    /* clear()                                                             */
    /* ------------------------------------------------------------------ */

    @Test
    public void testClearResetsAllIndexes() {
        registry.packages.add(fakePackage("hl7.fhir.r4.core", "4.0.1", Collections.emptyMap()));

        assertFalse("precondition: the registry must hold the package", registry.packages.isEmpty());

        registry.clear();

        assertTrue("clear() must drop all packages", registry.packages.isEmpty());
        assertTrue("clear() must drop the package index", registry.resourcesByPackage.isEmpty());
        assertTrue("clear() must drop the URI index", registry.resourcesByURI.isEmpty());
        assertTrue("clear() must drop the type index", registry.resourcesByType.isEmpty());
    }

    @Test
    public void testQueriesDegradeGracefullyAfterClear() throws Exception {
        registry.packages.add(fakePackage("hl7.fhir.r4.core", "4.0.1", Collections.emptyMap()));
        registry.clear();

        assertThat(registry.getUnmetPackageDependencies(), empty());
        assertThat(registry.getResources(UNKNOWN_URI), empty());
        assertEquals(Optional.empty(), registry.getUniqueResource(UNKNOWN_URI));
        assertEquals(Optional.empty(), registry.getPackageOfResource(UNKNOWN_URI));
    }

    @Test
    public void testClearOnFreshRegistryIsIdempotent() {
        registry.clear();
        registry.clear();

        assertTrue(registry.packages.isEmpty());
        assertTrue(registry.resourcesByURI.isEmpty());
    }

    /* ------------------------------------------------------------------ */
    /* register(File)                                                      */
    /* ------------------------------------------------------------------ */

    @Test
    public void testRegisterRejectsNonExistingFile() throws Exception {
        final File missing = new File(temporaryFolder.getRoot(), "no-such-package.tgz");

        final PackageFileException e = assertThrows(PackageFileException.class, () -> registry.register(missing));

        assertThat(e.getMessage(), containsString("is not a file or could not be read"));
        assertThat(e.getMessage(), containsString(missing.getAbsolutePath()));
        assertTrue("a rejected file must not be registered", registry.packages.isEmpty());
    }

    @Test
    public void testRegisterRejectsDirectory() throws Exception {
        final File directory = temporaryFolder.newFolder("a-directory-instead-of-a-package");

        final PackageFileException e = assertThrows(PackageFileException.class, () -> registry.register(directory));

        assertThat(e.getMessage(), containsString("is not a file or could not be read"));
        assertTrue(registry.packages.isEmpty());
    }

    @Test
    public void testRegisterRejectsCorruptedArchive() throws Exception {
        final File corrupted = temporaryFolder.newFile("corrupted.tgz");
        Files.write(corrupted.toPath(),
                "this is definitely not a gzipped tar archive".getBytes(StandardCharsets.UTF_8));

        final PackageFileException e = assertThrows(PackageFileException.class, () -> registry.register(corrupted));

        assertThat(e.getMessage(), containsString("is not a valid .tar.gz archive"));
        assertThat(e.getMessage(), containsString(corrupted.getAbsolutePath()));
        assertNotNull("the underlying failure must be attached as cause", e.getCause());
        assertTrue("a failed registration must not leave partial state behind", registry.packages.isEmpty());
    }

    @Test
    public void testRegisterRejectsEmptyFile() throws Exception {
        final File empty = temporaryFolder.newFile("empty.tgz"); // zero bytes

        final PackageFileException e = assertThrows(PackageFileException.class, () -> registry.register(empty));

        assertThat(e.getMessage(), containsString("is not a valid .tar.gz archive"));
        assertNotNull(e.getCause());
        assertTrue(registry.packages.isEmpty());
    }

    /* ------------------------------------------------------------------ */
    /* getResources(IFhirPackage) / getResources(FhirResourceType, ...)    */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetResourcesForUnregisteredPackageThrows() {
        final IFhirPackage unknown = fakePackage("hl7.fhir.r4.core", "4.0.1", Collections.emptyMap());

        final IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> registry.getResources(unknown));

        assertThat(e.getMessage(), containsString("hl7.fhir.r4.core"));
        assertThat(e.getMessage(), containsString("has not been registered"));
    }

    @Test
    public void testGetResourcesForTypeAndUnregisteredPackageThrows() {
        final IFhirPackage unknown = fakePackage("hl7.fhir.uv.extensions.r4", "1.0.0", Collections.emptyMap());

        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> registry.getResources(FhirResourceType.VALUE_SET, unknown));

        assertThat(e.getMessage(), containsString("hl7.fhir.uv.extensions.r4"));
        assertThat(e.getMessage(), containsString("has not been registered"));
    }

    @Test
    public void testPackageWithKnownManifestButNoIndexedResourcesStillThrows() {
        // Being present in the package collection does NOT index any resource,
        // therefore the guard clause of getResources() still applies.
        final IFhirPackage pkg = fakePackage("hl7.fhir.r4.core", "4.0.1", Collections.emptyMap());
        registry.packages.add(pkg);

        assertThrows(IllegalArgumentException.class, () -> registry.getResources(pkg));
        assertThrows(IllegalArgumentException.class,
                () -> registry.getResources(FhirResourceType.CODE_SYSTEM, pkg));
    }

    /* ------------------------------------------------------------------ */
    /* getResources(URI) / getResources(FhirResourceType, URI)             */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetResourcesByUriReturnsEmptyListForUnknownUri() {
        final ImmutableList<IBaseResource> result = registry.getResources(UNKNOWN_URI);

        assertNotNull("the registry must never return null", result);
        assertThat(result, empty());
    }

    @Test
    public void testGetResourcesByTypeAndUriReturnsEmptyListForUnknownUri() {
        final ImmutableList<IBaseResource> result =
                registry.getResources(FhirResourceType.NAMING_SYSTEM, UNKNOWN_URI);

        assertNotNull(result);
        assertThat(result, empty());
    }

    @Test
    public void testUrisAreMatchedByExactEquality() {
        final URI nearMiss = URI.create(UNKNOWN_URI.toASCIIString() + "/");

        assertThat(registry.getResources(nearMiss), empty());
        assertThat(registry.getResources(FhirResourceType.VALUE_SET, nearMiss), empty());
    }

    /* ------------------------------------------------------------------ */
    /* getUniqueResource(...)                                              */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetUniqueResourceReturnsEmptyForUnknownUri() throws Exception {
        assertEquals(Optional.empty(), registry.getUniqueResource(UNKNOWN_URI));
    }

    @Test
    public void testGetUniqueResourceByTypeReturnsEmptyForUnknownUri() throws Exception {
        assertEquals(Optional.empty(),
                registry.getUniqueResource(FhirResourceType.IMPLEMENTATION_GUIDE, UNKNOWN_URI));
    }

    /* ------------------------------------------------------------------ */
    /* getPackageOfResource(URI)                                           */
    /* ------------------------------------------------------------------ */

    @Test
    public void testGetPackageOfResourceReturnsEmptyForUnknownUri() throws Exception {
        assertEquals(Optional.empty(), registry.getPackageOfResource(UNKNOWN_URI));
    }

    @Test
    public void testGetPackageOfResourceDoesNotThrowForUnknownUri() {
        // no ambiguity is possible while the URI index is empty
        final Optional<IFhirPackage> result = assertDoesNotThrow(() -> registry.getPackageOfResource(UNKNOWN_URI));
        assertFalse(result.isPresent());
    }

    private static Optional<IFhirPackage> assertDoesNotThrow(ThrowingSupplier<Optional<IFhirPackage>> supplier) {
        try {
            return supplier.get();
        } catch (final Exception e) {
            throw new AssertionError("unexpected exception: " + e, e);
        }
    }

    private interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    /* ------------------------------------------------------------------ */
    /* getUnmetPackageDependencies()                                       */
    /* ------------------------------------------------------------------ */

    @Test
    public void testUnmetDependenciesWithoutAnyPackageIsEmpty() {
        assertThat(registry.getUnmetPackageDependencies(), empty());
    }

    @Test
    public void testUnmetDependenciesWithoutAnyDependencyIsEmpty() {
        registry.packages.add(fakePackage("hl7.fhir.r4.core", "4.0.1", Collections.emptyMap()));
        registry.packages.add(fakePackage("hl7.fhir.r4.bcpync", "1.0.0", Collections.emptyMap()));

        assertThat(registry.getUnmetPackageDependencies(), empty());
    }

    @Test
    public void testUnmetDependenciesReportsMissingDependency() {
        registry.packages.add(fakePackage("hl7.fhir.r4.core", "4.0.1", Collections.emptyMap()));
        registry.packages.add(fakePackage("hl7.fhir.uv.extensions.r4", "1.0.0",
                Map.of("hl7.fhir.nonexistent.package", "5.0.0")));

        final ImmutableList<String> result = registry.getUnmetPackageDependencies();

        assertThat(result, hasSize(1));
        assertThat(result, hasItem("hl7.fhir.nonexistent.package#5.0.0"));
    }

    @Test
    public void testUnmetDependenciesIgnoresExactlySatisfiedDependency() {
        registry.packages.add(fakePackage("hl7.fhir.r4.core", "4.0.1", Collections.emptyMap()));
        registry.packages.add(fakePackage("hl7.fhir.uv.extensions.r4", "1.0.0",
                Map.of("hl7.fhir.r4.core", "4.0.1")));

        assertThat(registry.getUnmetPackageDependencies(), empty());
    }

    @Test
    public void testUnmetDependenciesAcceptsPatchLevelWildcard() {
        registry.packages.add(fakePackage("de.example.core", "1.2.3", Collections.emptyMap()));
        registry.packages.add(fakePackage("dependent.package", "0.9.0",
                Map.of("de.example.core", "1.2.x")));

        assertThat(registry.getUnmetPackageDependencies(), empty());
    }

    @Test
    public void testUnmetDependenciesReportsWildcardThatDoesNotMatch() {
        registry.packages.add(fakePackage("de.example.core", "1.2.3", Collections.emptyMap()));
        registry.packages.add(fakePackage("dependent.package", "0.9.0",
                Map.of("de.example.core", "1.3.x")));

        final ImmutableList<String> result = registry.getUnmetPackageDependencies();

        assertThat(result, hasItem("de.example.core#1.3.x"));
    }

    @Test
    public void testUnmetDependenciesMatchesNamesIgnoringCase() {
        // provider is published with upper case letters, the consumer asks in lower case
        registry.packages.add(fakePackage("HL7.FHIR.R4.Core", "4.0.1", Collections.emptyMap()));
        registry.packages.add(fakePackage("dependent.package", "0.9.0",
                Map.of("hl7.fhir.r4.core", "4.0.1")));

        assertThat(registry.getUnmetPackageDependencies(), empty());
    }

    @Test
    public void testUnmetDependenciesTrimsSurroundingWhitespace() {
        // npm allows arbitrary whitespace around the version
        registry.packages.add(fakePackage("hl7.fhir.r4.core", "  4.0.1  ", Collections.emptyMap()));
        registry.packages.add(fakePackage("dependent.package", "0.9.0",
                Map.of("hl7.fhir.r4.core", "4.0.1")));                       // satisfied
        registry.packages.add(fakePackage("another.package", "0.9.0",
                Map.of("hl7.fhir.other.core", "  9.9.9  ")));                // reported trimmed

        final ImmutableList<String> result = registry.getUnmetPackageDependencies();

        assertThat(result, hasSize(1));
        assertThat(result, hasItem("hl7.fhir.other.core#9.9.9"));
    }

    @Test
    public void testUnmetDependenciesPreservesDuplicateEntries() {
        // the result is backed by an ArrayList, so repeated misses are kept
        registry.packages.add(fakePackage("first.package", "0.1.0", Map.of("hl7.fhir.missing", "1.0.0")));
        registry.packages.add(fakePackage("second.package", "0.1.0", Map.of("hl7.fhir.missing", "1.0.0")));

        final ImmutableList<String> result = registry.getUnmetPackageDependencies();

        assertThat(result, hasSize(2));
        assertThat(result, hasItem("hl7.fhir.missing#1.0.0"));
    }

    @Test
    public void testUnmetDependenciesLowerCasesTheReportedName() {
        registry.packages.add(fakePackage("provider.package", "1.0.0", Collections.emptyMap()));
        registry.packages.add(fakePackage("consumer.package", "0.1.0",
                Map.of("MISSING.PACKAGE", "2.0.0")));

        final ImmutableList<String> result = registry.getUnmetPackageDependencies();

        assertThat(result, hasSize(1));
        assertThat(result, hasItem("missing.package#2.0.0"));
    }
}
