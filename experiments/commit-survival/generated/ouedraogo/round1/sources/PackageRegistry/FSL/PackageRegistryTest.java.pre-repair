package de.fhlintstone.packages;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.common.collect.ImmutableMap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Unit tests for {@link PackageRegistry}.
 */
public class PackageRegistryTest {

    private static final URI UNKNOWN_URI = URI.create("http://example.org/fhir/StructureDefinition/something");

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private PackageRegistry registry;

    @Before
    public void setUp() {
        registry = new PackageRegistry(mock(IContextProvider.class), mock(IResourceUtilities.class));
    }

    /**
     * Creates a stand-alone package description which can be added to the registry index.
     */
    private IFhirPackage createPackage(String name, String version, Map<String, String> dependencies) {
        final IFhirPackage result = mock(IFhirPackage.class);
        when(result.getName()).thenReturn(name);
        when(result.getVersion()).thenReturn(version);
        when(result.getDependencies()).thenReturn(ImmutableMap.copyOf(dependencies));
        return result;
    }

    @Test
    public void testNewRegistryIsEmpty() {
        assertTrue(registry.packages.isEmpty());
        assertTrue(registry.resourcesByPackage.isEmpty());
        assertTrue(registry.resourcesByURI.isEmpty());
        assertTrue(registry.resourcesByType.isEmpty());
    }

    @Test
    public void testClearRemovesAllRegisteredData() {
        registry.packages.add(createPackage("acme.first", "1.0.0", Map.of()));
        registry.packages.add(createPackage("acme.second", "2.0.0", Map.of()));

        registry.clear();

        assertTrue(registry.packages.isEmpty());
        assertTrue(registry.resourcesByPackage.isEmpty());
        assertTrue(registry.resourcesByURI.isEmpty());
        assertTrue(registry.resourcesByType.isEmpty());
    }

    @Test
    public void testClearOnEmptyRegistryDoesNothing() {
        registry.clear();

        assertTrue(registry.packages.isEmpty());
        assertTrue(registry.resourcesByPackage.isEmpty());
        assertTrue(registry.resourcesByURI.isEmpty());
        assertTrue(registry.resourcesByType.isEmpty());
    }

    @Test
    public void testRegisterFailsForNonExistentFile() throws Exception {
        final File file = new File(temporaryFolder.getRoot(), "does-not-exist.tar.gz");
        assertFalse(file.exists());

        try {
            registry.register(file);
            fail("Expected a PackageFileException for a non-existent package file.");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), containsString(file.getAbsolutePath()));
            assertThat(e.getMessage(), containsString("is not a file or could not be read"));
        }

        assertTrue(registry.packages.isEmpty());
    }

    @Test
    public void testRegisterFailsForDirectory() throws Exception {
        final File directory = temporaryFolder.newFolder("a-directory");

        try {
            registry.register(directory);
            fail("Expected a PackageFileException for a directory.");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), containsString(directory.getAbsolutePath()));
            assertThat(e.getMessage(), containsString("is not a file or could not be read"));
        }

        assertTrue(registry.packages.isEmpty());
    }

    @Test
    public void testRegisterFailsForInvalidArchive() throws Exception {
        final File file = temporaryFolder.newFile("invalid-package.tar.gz");
        Files.write(file.toPath(), "This is definitely not a valid .tar.gz package.".getBytes(StandardCharsets.UTF_8));

        try {
            registry.register(file);
            fail("Expected a PackageFileException for an invalid archive.");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), containsString(file.getAbsolutePath()));
        }

        assertTrue(registry.packages.isEmpty());
    }

    @Test
    public void testGetResourcesFailsForUnregisteredPackage() {
        final IFhirPackage fhirPackage = createPackage("acme.unknown", "1.0.0", Map.of());

        try {
            registry.getResources(fhirPackage);
            fail("Expected an IllegalArgumentException for an unregistered package.");
        } catch (final IllegalArgumentException e) {
            assertEquals("Package acme.unknown has not been registered", e.getMessage());
        }
    }

    @Test
    public void testGetResourcesByTypeFailsForUnregisteredPackage() {
        final IFhirPackage fhirPackage = createPackage("acme.unknown", "1.0.0", Map.of());

        try {
            registry.getResources(FhirResourceType.VALUE_SET, fhirPackage);
            fail("Expected an IllegalArgumentException for an unregistered package.");
        } catch (final IllegalArgumentException e) {
            assertEquals("Package acme.unknown has not been registered", e.getMessage());
        }
    }

    @Test
    public void testGetResourcesByURIWithoutEntriesReturnsEmptyList() {
        final ImmutableListResultHolder holder = new ImmutableListResultHolder();
        assertThat(registry.getResources(UNKNOWN_URI), is(empty()));
        assertThat(holder.resources, is(empty()));
    }

    @Test
    public void testGetResourcesByTypeAndURIWithoutEntriesReturnsEmptyList() {
        assertThat(registry.getResources(FhirResourceType.CODE_SYSTEM, UNKNOWN_URI), is(empty()));
    }

    @Test
    public void testGetUniqueResourceWithoutEntriesReturnsEmptyOptional() throws Exception {
        final Optional<IBaseResource> result = registry.getUniqueResource(UNKNOWN_URI);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetUniqueResourceByTypeWithoutEntriesReturnsEmptyOptional() throws Exception {
        final Optional<IBaseResource> result = registry.getUniqueResource(FhirResourceType.NAMING_SYSTEM, UNKNOWN_URI);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetPackageOfResourceWithoutEntriesReturnsEmptyOptional() throws Exception {
        final Optional<IFhirPackage> result = registry.getPackageOfResource(UNKNOWN_URI);

        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetUnmetPackageDependenciesWithoutPackagesReturnsEmptyList() {
        assertThat(registry.getUnmetPackageDependencies(), is(empty()));
    }

    @Test
    public void testGetUnmetPackageDependenciesWithoutDependenciesReturnsEmptyList() {
        registry.packages.add(createPackage("acme.package", "1.0.0", Map.of()));

        assertThat(registry.getUnmetPackageDependencies(), is(empty()));
    }

    @Test
    public void testGetUnmetPackageDependenciesWithSatisfiedDependencyReturnsEmptyList() {
        registry.packages.add(createPackage("acme.provider", "1.0.0", Map.of()));
        registry.packages.add(createPackage(
                "acme.consumer",
                "0.9.0",
                Map.of("acme.provider", "1.0.0")));

        assertThat(registry.getUnmetPackageDependencies(), is(empty()));
    }

    @Test
    public void testGetUnmetPackageDependenciesIgnoresPatchLevel() {
        registry.packages.add(createPackage("acme.provider", "1.2.3", Map.of()));
        registry.packages.add(createPackage(
                "acme.consumer",
                "0.9.0",
                Map.of("acme.provider", "1.2.x")));

        assertThat(registry.getUnmetPackageDependencies(), is(empty()));
    }

    @Test
    public void testGetUnmetPackageDependenciesIsCaseInsensitiveForPackageNames() {
        registry.packages.add(createPackage("Acme.Provider", "1.0.0", Map.of()));
        registry.packages.add(createPackage(
                "acme.consumer",
                "0.9.0",
                Map.of("ACME.PROVIDER", "1.0.0")));

        assertThat(registry.getUnmetPackageDependencies(), is(empty()));
    }

    @Test
    public void testGetUnmetPackageDependenciesTrimsVersions() {
        registry.packages.add(createPackage("acme.provider", " 1.0.0 ", Map.of()));
        registry.packages.add(createPackage(
                "acme.consumer",
                "0.9.0",
                Map.of("acme.provider", " 1.0.0 ")));

        assertThat(registry.getUnmetPackageDependencies(), is(empty()));
    }

    @Test
    public void testGetUnmetPackageDependenciesReportsMissingPackage() {
        registry.packages.add(createPackage(
                "acme.consumer",
                "0.9.0",
                Map.of("acme.missing", "1.0.0")));

        assertThat(registry.getUnmetPackageDependencies(), contains("acme.missing#1.0.0"));
    }

    @Test
    public void testGetUnmetPackageDependenciesReportsMismatchedVersion() {
        registry.packages.add(createPackage("acme.provider", "1.0.0", Map.of()));
        registry.packages.add(createPackage(
                "acme.consumer",
                "0.9.0",
                Map.of("acme.provider", "1.1.0")));

        assertThat(registry.getUnmetPackageDependencies(), contains("acme.provider#1.1.0"));
    }

    @Test
    public void testGetUnmetPackageDependenciesReportsMultipleUnmetDependencies() {
        registry.packages.add(createPackage("acme.provider", "1.0.0", Map.of()));
        registry.packages.add(createPackage(
                "acme.consumer",
                "0.9.0",
                Map.of("acme.other", "2.0.0", "acme.more", "3.0.0")));

        assertThat(registry.getUnmetPackageDependencies(), containsInAnyOrder("acme.other#2.0.0", "acme.more#3.0.0"));
    }

    @Test
    public void testGetUnmetPackageDependenciesAfterClearReturnsEmptyList() {
        registry.packages.add(createPackage("acme.consumer", "0.9.0", Map.of("acme.missing", "1.0.0")));
        assertThat(registry.getUnmetPackageDependencies(), contains("acme.missing#1.0.0"));

        registry.clear();

        assertThat(registry.getUnmetPackageDependencies(), is(empty()));
    }

    /**
     * Small helper holder used to keep the compiler happy when checking empty immutable lists.
     */
    private static final class ImmutableListResultHolder {
        private final com.google.common.collect.ImmutableList<IBaseResource> resources =
                com.google.common.collect.ImmutableList.of();
    }
}
