
/*
 * Tests for {@link PackageRegistry}.
 */
package de.fhlintstone.packages;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.lang.reflect.Constructor;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit 4 test suite for {@link PackageRegistry}.
 */
public class PackageRegistryTest {

    private static final URI URI_VALUE_SET = URI.create("http://example.org/fhir/ValueSet/example");
    private static final URI URI_CODE_SYSTEM = URI.create("http://example.org/fhir/CodeSystem/example");
    private static final URI URI_STRUCTURE_DEF = URI.create("http://example.org/fhir/StructureDefinition/example");

    private IContextProvider contextProvider;
    private IResourceUtilities resourceUtilities;
    private PackageRegistry registry;

    @Before
    public void setUp() {
        this.contextProvider = Mockito.mock(IContextProvider.class);
        this.resourceUtilities = Mockito.mock(IResourceUtilities.class);
        this.registry = new PackageRegistry(this.contextProvider, this.resourceUtilities);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private static IFhirPackage newPackage(final String name, final String version,
            final Map<String, String> dependencies) {
        final IFhirPackage pkg = Mockito.mock(IFhirPackage.class);
        Mockito.when(pkg.getName()).thenReturn(name);
        Mockito.when(pkg.getVersion()).thenReturn(version);
        Mockito.when(pkg.getDependencies()).thenReturn(ImmutableMap.copyOf(dependencies));
        return pkg;
    }

    private static IBaseResource newResource() {
        return Mockito.mock(IBaseResource.class);
    }

    /**
     * Creates an instance of the private record {@code PackageRegistry.ResourceInformation}
     * by means of reflection, since the record is not accessible outside of the declaring class.
     */
    private static Object newResourceInformation(final FhirResourceType type, final URI uri,
            final IFhirPackage pkg, final IBaseResource resource) throws Exception {
        final Class<?> infoClass =
                Class.forName("de.fhlintstone.packages.PackageRegistry$ResourceInformation");
        final Constructor<?> ctor = infoClass.getDeclaredConstructor(
                FhirResourceType.class, URI.class, Optional.class, IFhirPackage.class, IBaseResource.class);
        ctor.setAccessible(true);
        return ctor.newInstance(type, uri, Optional.<String>empty(), pkg, resource);
    }

    /**
     * Inserts a resource information entry into all indexes of the registry.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void indexResource(final IFhirPackage pkg, final FhirResourceType type, final URI uri,
            final IBaseResource resource) throws Exception {
        final Object info = newResourceInformation(type, uri, pkg, resource);
        final Multimap<Object, Object> byPackage = (Multimap) this.registry.resourcesByPackage;
        final Multimap<Object, Object> byURI = (Multimap) this.registry.resourcesByURI;
        final Multimap<Object, Object> byType = (Multimap) this.registry.resourcesByType;
        byPackage.put(pkg, info);
        byURI.put(uri, info);
        byType.put(type, info);
        this.registry.packages.add(pkg);
    }

    // ------------------------------------------------------------------
    // construction / general behaviour
    // ------------------------------------------------------------------

    @Test
    public void testRegistryImplementsPackageRegistryInterface() {
        assertThat(this.registry, Matchers.instanceOf(IPackageRegistry.class));
    }

    @Test
    public void testConstructorAcceptsNullCollaborators() {
        final PackageRegistry local = new PackageRegistry(null, null);
        assertNotNull(local);
        assertThat(local.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testNewRegistryIsEmpty() {
        assertThat(this.registry.packages, Matchers.hasSize(0));
        assertThat(this.registry.resourcesByPackage.isEmpty(), Matchers.is(true));
        assertThat(this.registry.resourcesByURI.isEmpty(), Matchers.is(true));
        assertThat(this.registry.resourcesByType.isEmpty(), Matchers.is(true));
        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testClearRemovesAllRegisteredData() throws Exception {
        final IFhirPackage pkg = newPackage("clear.test", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource resource = newResource();
        indexResource(pkg, FhirResourceType.VALUE_SET, URI_VALUE_SET, resource);

        assertThat(this.registry.getResources(pkg), Matchers.contains(resource));
        assertThat(this.registry.packages, Matchers.hasSize(1));

        this.registry.clear();

        assertThat(this.registry.packages, Matchers.hasSize(0));
        assertThat(this.registry.resourcesByPackage.isEmpty(), Matchers.is(true));
        assertThat(this.registry.resourcesByURI.isEmpty(), Matchers.is(true));
        assertThat(this.registry.resourcesByType.isEmpty(), Matchers.is(true));
        assertThat(this.registry.getResources(URI_VALUE_SET), Matchers.hasSize(0));

        try {
            this.registry.getResources(pkg);
            fail("Expected an IllegalArgumentException to be thrown");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("clear.test"));
        }
    }

    @Test
    public void testClearOnEmptyRegistryDoesNotFail() {
        this.registry.clear();
        assertThat(this.registry.packages, Matchers.hasSize(0));
    }

    // ------------------------------------------------------------------
    // register()
    // ------------------------------------------------------------------

    @Test
    public void testRegisterRejectsMissingFile() {
        final File file = new File(System.getProperty("java.io.tmpdir"),
                "definitely-not-there-" + System.nanoTime() + ".tar.gz");
        try {
            this.registry.register(file);
            fail("Expected a PackageFileException to be thrown");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString(file.getAbsolutePath()));
            assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
        }
        assertThat(this.registry.packages, Matchers.hasSize(0));
    }

    @Test
    public void testRegisterRejectsDirectory() throws Exception {
        final Path directory = Files.createTempDirectory("fhlintstone-not-a-file");
        try {
            this.registry.register(directory.toFile());
            fail("Expected a PackageFileException to be thrown");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString(directory.toFile().getAbsolutePath()));
            assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
        } finally {
            Files.deleteIfExists(directory);
        }
    }

    @Test
    public void testRegisterRejectsCorruptArchive() throws Exception {
        final File file = File.createTempFile("fhlintstone-corrupt", ".tar.gz");
        file.deleteOnExit();
        Files.write(file.toPath(), "this is definitely no gzip archive".getBytes(StandardCharsets.UTF_8));

        try {
            this.registry.register(file);
            fail("Expected a PackageFileException to be thrown");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString(file.getAbsolutePath()));
            assertThat(e.getCause(), Matchers.notNullValue());
        }
        assertThat(this.registry.packages, Matchers.hasSize(0));
    }

    @Test
    public void testRegisterRejectsEmptyFile() throws Exception {
        final File file = File.createTempFile("fhlintstone-empty", ".tar.gz");
        file.deleteOnExit();

        try {
            this.registry.register(file);
            fail("Expected a PackageFileException to be thrown");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString(file.getAbsolutePath()));
        }
    }

    // ------------------------------------------------------------------
    // getResources(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetResourcesForUnregisteredPackageThrows() {
        final IFhirPackage pkg = newPackage("unknown.package", "0.0.1", Collections.<String, String>emptyMap());
        try {
            this.registry.getResources(pkg);
            fail("Expected an IllegalArgumentException to be thrown");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("unknown.package"));
            assertThat(e.getMessage(), Matchers.containsString("has not been registered"));
        }
    }

    @Test
    public void testGetResourcesWithTypeForUnregisteredPackageThrows() {
        final IFhirPackage pkg = newPackage("unknown.package", "0.0.1", Collections.<String, String>emptyMap());
        try {
            this.registry.getResources(FhirResourceType.VALUE_SET, pkg);
            fail("Expected an IllegalArgumentException to be thrown");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("unknown.package"));
            assertThat(e.getMessage(), Matchers.containsString("has not been registered"));
        }
    }

    @Test
    public void testGetResourcesForPackageWithoutResourcesThrows() {
        final IFhirPackage pkg = newPackage("empty.package", "1.0.0", Collections.<String, String>emptyMap());
        this.registry.packages.add(pkg);
        try {
            this.registry.getResources(pkg);
            fail("Expected an IllegalArgumentException to be thrown");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("empty.package"));
        }
    }

    @Test
    public void testGetResourcesReturnsAllResourcesOfPackage() throws Exception {
        final IFhirPackage pkg = newPackage("all.resources", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource valueSet = newResource();
        final IBaseResource codeSystem = newResource();
        indexResource(pkg, FhirResourceType.VALUE_SET, URI_VALUE_SET, valueSet);
        indexResource(pkg, FhirResourceType.CODE_SYSTEM, URI_CODE_SYSTEM, codeSystem);

        assertThat(this.registry.getResources(pkg), Matchers.contains(valueSet, codeSystem));
    }

    @Test
    public void testGetResourcesFiltersByResourceType() throws Exception {
        final IFhirPackage pkg = newPackage("typed.resources", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource valueSet = newResource();
        final IBaseResource codeSystem = newResource();
        final IBaseResource structureDefinition = newResource();
        indexResource(pkg, FhirResourceType.VALUE_SET, URI_VALUE_SET, valueSet);
        indexResource(pkg, FhirResourceType.CODE_SYSTEM, URI_CODE_SYSTEM, codeSystem);
        indexResource(pkg, FhirResourceType.STRUCTURE_DEFINITION, URI_STRUCTURE_DEF, structureDefinition);

        assertThat(this.registry.getResources(FhirResourceType.VALUE_SET, pkg), Matchers.contains(valueSet));
        assertThat(this.registry.getResources(FhirResourceType.CODE_SYSTEM, pkg), Matchers.contains(codeSystem));
        assertThat(this.registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, pkg),
                Matchers.contains(structureDefinition));
        assertThat(this.registry.getResources(FhirResourceType.NAMING_SYSTEM, pkg), Matchers.hasSize(0));
    }

    @Test
    public void testGetResourcesByUnknownUriReturnsEmptyList() {
        assertThat(this.registry.getResources(URI.create("http://example.org/fhir/ValueSet/nope")),
                Matchers.hasSize(0));
    }

    @Test
    public void testGetResourcesByTypeAndUnknownUriReturnsEmptyList() {
        assertThat(this.registry.getResources(FhirResourceType.VALUE_SET,
                URI.create("http://example.org/fhir/ValueSet/nope")), Matchers.hasSize(0));
    }

    @Test
    public void testGetResourcesByUriCollectsResourcesOfAllPackages() throws Exception {
        final IFhirPackage first = newPackage("first.pkg", "1.0.0", Collections.<String, String>emptyMap());
        final IFhirPackage second = newPackage("second.pkg", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource firstResource = newResource();
        final IBaseResource secondResource = newResource();
        indexResource(first, FhirResourceType.VALUE_SET, URI_VALUE_SET, firstResource);
        indexResource(second, FhirResourceType.VALUE_SET, URI_VALUE_SET, secondResource);

        assertThat(this.registry.getResources(URI_VALUE_SET), Matchers.contains(firstResource, secondResource));
    }

    @Test
    public void testGetResourcesByTypeAndUriFiltersCorrectly() throws Exception {
        final IFhirPackage pkg = newPackage("filter.pkg", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource valueSet = newResource();
        final IBaseResource codeSystem = newResource();
        indexResource(pkg, FhirResourceType.VALUE_SET, URI_VALUE_SET, valueSet);
        indexResource(pkg, FhirResourceType.CODE_SYSTEM, URI_VALUE_SET, codeSystem);

        assertThat(this.registry.getResources(FhirResourceType.VALUE_SET, URI_VALUE_SET),
                Matchers.contains(valueSet));
        assertThat(this.registry.getResources(FhirResourceType.CODE_SYSTEM, URI_VALUE_SET),
                Matchers.contains(codeSystem));
        assertThat(this.registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, URI_VALUE_SET),
                Matchers.hasSize(0));
    }

    // ------------------------------------------------------------------
    // getUniqueResource(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetUniqueResourceForUnknownUriReturnsEmpty() throws Exception {
        final Optional<IBaseResource> result =
                this.registry.getUniqueResource(URI.create("http://example.org/fhir/ValueSet/nope"));
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetUniqueResourceForTypeAndUnknownUriReturnsEmpty() throws Exception {
        final Optional<IBaseResource> result = this.registry.getUniqueResource(FhirResourceType.VALUE_SET,
                URI.create("http://example.org/fhir/ValueSet/nope"));
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetUniqueResourceReturnsSingleResource() throws Exception {
        final IFhirPackage pkg = newPackage("unique.pkg", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource resource = newResource();
        indexResource(pkg, FhirResourceType.VALUE_SET, URI_VALUE_SET, resource);

        final Optional<IBaseResource> result = this.registry.getUniqueResource(URI_VALUE_SET);
        assertTrue(result.isPresent());
        assertSame(resource, result.get());
    }

    @Test
    public void testGetUniqueResourceByTypeReturnsMatchingResource() throws Exception {
        final IFhirPackage pkg = newPackage("unique.type.pkg", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource valueSet = newResource();
        final IBaseResource codeSystem = newResource();
        indexResource(pkg, FhirResourceType.VALUE_SET, URI_VALUE_SET, valueSet);
        indexResource(pkg, FhirResourceType.CODE_SYSTEM, URI_VALUE_SET, codeSystem);

        final Optional<IBaseResource> byValueSet =
                this.registry.getUniqueResource(FhirResourceType.VALUE_SET, URI_VALUE_SET);
        assertTrue(byValueSet.isPresent());
        assertSame(valueSet, byValueSet.get());

        final Optional<IBaseResource> byCodeSystem =
                this.registry.getUniqueResource(FhirResourceType.CODE_SYSTEM, URI_VALUE_SET);
        assertTrue(byCodeSystem.isPresent());
        assertSame(codeSystem, byCodeSystem.get());
    }

    @Test
    public void testGetUniqueResourceByTypeReturnsEmptyIfTypeDoesNotMatch() throws Exception {
        final IFhirPackage pkg = newPackage("mismatch.pkg", "1.0.0", Collections.<String, String>emptyMap());
        indexResource(pkg, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());

        final Optional<IBaseResource> result = this.registry.getUniqueResource(
                FhirResourceType.STRUCTURE_DEFINITION, URI_VALUE_SET);
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetUniqueResourceThrowsIfUriIsAmbiguous() throws Exception {
        final IFhirPackage first = newPackage("ambig.first", "1.0.0", Collections.<String, String>emptyMap());
        final IFhirPackage second = newPackage("ambig.second", "1.0.0", Collections.<String, String>emptyMap());
        indexResource(first, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());
        indexResource(second, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());

        try {
            this.registry.getUniqueResource(URI_VALUE_SET);
            fail("Expected an AmbiguousResourceURIException to be thrown");
        } catch (final AmbiguousResourceURIException e) {
            assertEquals(URI_VALUE_SET, e.getURI());
        }
    }

    @Test
    public void testGetUniqueResourceByTypeThrowsIfTypeIsAmbiguous() throws Exception {
        final IFhirPackage first = newPackage("ambigtype.first", "1.0.0", Collections.<String, String>emptyMap());
        final IFhirPackage second = newPackage("ambigtype.second", "1.0.0",
                Collections.<String, String>emptyMap());
        indexResource(first, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());
        indexResource(second, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());

        try {
            this.registry.getUniqueResource(FhirResourceType.VALUE_SET, URI_VALUE_SET);
            fail("Expected an AmbiguousResourceURIException to be thrown");
        } catch (final AmbiguousResourceURIException e) {
            assertEquals(URI_VALUE_SET, e.getURI());
        }
    }

    // ------------------------------------------------------------------
    // getPackageOfResource(...)
    // ------------------------------------------------------------------

    @Test
    public void testGetPackageOfUnknownResourceReturnsEmpty() throws Exception {
        final Optional<IFhirPackage> result = this.registry
                .getPackageOfResource(URI.create("http://example.org/fhir/ValueSet/nope"));
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetPackageOfResourceReturnsOwningPackage() throws Exception {
        final IFhirPackage owner = newPackage("owner.pkg", "1.0.0", Collections.<String, String>emptyMap());
        final IFhirPackage other = newPackage("other.pkg", "1.0.0", Collections.<String, String>emptyMap());
        final IBaseResource resource = newResource();
        indexResource(owner, FhirResourceType.CODE_SYSTEM, URI_CODE_SYSTEM, resource);
        indexResource(other, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());

        final Optional<IFhirPackage> result = this.registry.getPackageOfResource(URI_CODE_SYSTEM);
        assertTrue(result.isPresent());
        assertSame(owner, result.get());
    }

    @Test
    public void testGetPackageOfResourceThrowsIfUriIsAmbiguous() throws Exception {
        final IFhirPackage first = newPackage("pkgofterse.first", "1.0.0", Collections.<String, String>emptyMap());
        final IFhirPackage second = newPackage("pkgofterse.second", "1.0.0",
                Collections.<String, String>emptyMap());
        indexResource(first, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());
        indexResource(second, FhirResourceType.CODE_SYSTEM, URI_VALUE_SET, newResource());

        try {
            this.registry.getPackageOfResource(URI_VALUE_SET);
            fail("Expected an AmbiguousResourceURIException to be thrown");
        } catch (final AmbiguousResourceURIException e) {
            assertEquals(URI_VALUE_SET, e.getURI());
        }
    }

    @Test
    public void testGetPackageOfResourceIsIdempotentForSameResourceTwice() throws Exception {
        final IFhirPackage owner = newPackage("idempotent.pkg", "1.0.0", Collections.<String, String>emptyMap());
        indexResource(owner, FhirResourceType.VALUE_SET, URI_VALUE_SET, newResource());

        assertSame(this.registry.getPackageOfResource(URI_VALUE_SET).get(),
                this.registry.getPackageOfResource(URI_VALUE_SET).get());
    }

    // ------------------------------------------------------------------
    // getUnmetPackageDependencies()
    // ------------------------------------------------------------------

    @Test
    public void testUnmetDependenciesOfEmptyRegistryIsEmpty() {
        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testUnmetDependenciesAreReportedAsEmptyIfAllAreSatisfied() {
        this.registry.packages.add(newPackage("hl7.fhir.app", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "4.0.1")));
        this.registry.packages.add(newPackage("hl7.fhir.core", "4.0.1", Collections.<String, String>emptyMap()));

        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testUnmetDependenciesAreReportedIfPackageIsMissing() {
        this.registry.packages.add(newPackage("hl7.fhir.app", "0.1.0",
                ImmutableMap.of("hl7.fhir.missing", "2.0.0")));

        assertThat(this.registry.getUnmetPackageDependencies(),
                Matchers.contains("hl7.fhir.missing#2.0.0"));
    }

    @Test
    public void testUnmetDependenciesAreReportedIfVersionDiffers() {
        this.registry.packages.add(newPackage("hl7.fhir.app", "0.1.0",
                ImmutableMap.of("hl7.fhir.core", "4.0.1")));
        this.registry.packages.add(newPackage("hl7.fhir.core", "4.0.0", Collections.<String, String>emptyMap()));

        assertThat(this.registry.getUnmetPackageDependencies(),
                Matchers.contains("hl7.fhir.core#4.0.1"));
    }

    @Test
    public void testUnmetDependenciesIgnoreNameCasing() {
        this.registry.packages.add(newPackage("HL7.FHIR.R4.CORE", "4.3.0",
                ImmutableMap.of("hl7.fhir.r4.core", "4.3.0")));

        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testUnmetDependenciesIgnoreNameCasingWhenReporting() {
        this.registry.packages.add(newPackage("Mixed.Case.App", "0.1.0",
                ImmutableMap.of("Some.Missing.Package", "1.2.3")));

        assertThat(this.registry.getUnmetPackageDependencies(),
                Matchers.contains("some.missing.package#1.2.3"));
    }

    @Test
    public void testUnmetDependenciesSupportPatchWildcardVersions() {
        this.registry.packages.add(newPackage("hl7.fhir.core", "4.3.0",
                ImmutableMap.of("hl7.fhir.core", "4.3.x")));

        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testUnmetDependenciesTrimSurroundingWhitespace() {
        this.registry.packages.add(newPackage("hl7.fhir.app", " 1.0.0 ",
                ImmutableMap.of("hl7.fhir.core", "  4.3.0  ")));
        this.registry.packages.add(newPackage("hl7.fhir.core", " 4.3.0 ", Collections.<String, String>emptyMap()));

        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testUnmetDependenciesAcrossSeveralPackages() {
        this.registry.packages.add(newPackage("hl7.fhir.app", "1.0.0",
                ImmutableMap.of("hl7.fhir.core", "4.0.1", "hl7.fhir.ext", "1.0.0")));
        this.registry.packages.add(newPackage("hl7.fhir.core", "4.0.1", Collections.<String, String>emptyMap()));

        assertThat(this.registry.getUnmetPackageDependencies(),
                Matchers.contains("hl7.fhir.ext#1.0.0"));
    }

    @Test
    public void testUnmetDependenciesWithEmptyDependencyMapAreNone() {
        this.registry.packages.add(newPackage("hl7.fhir.core", "1.0.0", Collections.<String, String>emptyMap()));

        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }

    @Test
    public void testUnmetDependenciesAfterClearAreNone() {
        this.registry.packages.add(newPackage("hl7.fhir.app", "1.0.0",
                ImmutableMap.of("hl7.fhir.gone", "9.9.9")));
        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(1));

        this.registry.clear();

        assertThat(this.registry.getUnmetPackageDependencies(), Matchers.hasSize(0));
    }
}
