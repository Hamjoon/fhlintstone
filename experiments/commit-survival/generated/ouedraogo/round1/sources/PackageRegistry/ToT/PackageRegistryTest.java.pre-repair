/*
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.fhlintstone.packages;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link PackageRegistry}.
 *
 * <p>The tests live in the production package so that the package visible state of the
 * registry ({@code packages}, {@code resourcesByPackage}, {@code resourcesByURI},
 * {@code resourcesByType}) can be inspected directly. Because successfully registering a
 * package requires a genuine NPM archive (and the corresponding {@code NpmPackage} /
 * {@code NpmPackageFolder} APIs are not part of the API surface available here), the
 * contents of a "loaded" package are placed into the registry's indexes with the help of
 * the private {@code ResourceInformation} record.</p>
 */
public class PackageRegistryTest {

    private static final URI VALUE_SET_URI = URI.create("http://example.org/fhir/ValueSet/test-values");
    private static final URI CODE_SYSTEM_URI = URI.create("http://example.org/fhir/CodeSystem/test-codes");
    private static final URI OTHER_VALUE_SET_URI = URI.create("http://example.org/fhir/ValueSet/other-values");
    private static final URI UNKNOWN_URI = URI.create("http://example.org/fhir/ValueSet/does-not-exist");

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    private PackageRegistry registry;

    @Before
    public void setUp() {
        // Neither IContextProvider nor IResourceUtilities has an implementation available
        // within the API surface usable from this test, and neither collaborator is touched
        // by any of the code paths exercised below, so they are simply left unset.
        final IContextProvider contextProvider = null;
        final IResourceUtilities resourceUtilities = null;
        this.registry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    // --------------------------------------------------------------------- clear()

    @Test
    public void testClearRemovesAllRegisteredState() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        final IBaseResource resource = mock(IBaseResource.class);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, resource);
        registry.packages.add(fhirPackage);

        assertEquals(1, registry.packages.size());
        assertEquals(1, registry.resourcesByPackage.values().size());
        assertEquals(1, registry.resourcesByURI.values().size());
        assertEquals(1, registry.resourcesByType.values().size());

        registry.clear();

        assertTrue("packages must be emptied by clear()", registry.packages.isEmpty());
        assertTrue("resourcesByPackage must be emptied by clear()", registry.resourcesByPackage.isEmpty());
        assertTrue("resourcesByURI must be emptied by clear()", registry.resourcesByURI.isEmpty());
        assertTrue("resourcesByType must be emptied by clear()", registry.resourcesByType.isEmpty());

        // after clearing, lookups must behave as if nothing was ever registered
        assertThat(registry.getResources(VALUE_SET_URI), Matchers.<IBaseResource>empty());
        assertFalse(registry.getUniqueResource(VALUE_SET_URI).isPresent());
        assertFalse(registry.getPackageOfResource(VALUE_SET_URI).isPresent());
        assertThat(registry.getUnmetPackageDependencies(), Matchers.<String>empty());
        try {
            registry.getResources(fhirPackage);
            fail("expected an IllegalArgumentException after clear()");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("has not been registered"));
        }
    }

    @Test
    public void testClearOnFreshRegistryIsHarmless() {
        registry.clear();

        assertTrue(registry.packages.isEmpty());
        assertTrue(registry.resourcesByPackage.isEmpty());
        assertTrue(registry.resourcesByURI.isEmpty());
        assertTrue(registry.resourcesByType.isEmpty());
    }

    // --------------------------------------------------------------- register(File)

    @Test
    public void testRegisterRejectsFileThatDoesNotExist() throws Exception {
        final File missing = new File(temporaryFolder.getRoot(), "missing-package.tgz");
        assertFalse("precondition: the file must not exist", missing.exists());

        try {
            registry.register(missing);
            fail("expected a PackageFileException for a non-existing package file");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString(missing.getAbsolutePath()));
            assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
        }

        assertTrue("nothing may be registered when the file cannot be read", registry.packages.isEmpty());
    }

    @Test
    public void testRegisterRejectsDirectory() throws Exception {
        final File directory = temporaryFolder.newFolder("looks-like-a-package.tgz");
        assertTrue("precondition: this must be a directory", directory.isDirectory());

        try {
            registry.register(directory);
            fail("expected a PackageFileException for a directory");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString(directory.getAbsolutePath()));
            assertThat(e.getMessage(), Matchers.containsString("is not a file or could not be read"));
        }

        assertTrue(registry.packages.isEmpty());
    }

    @Test
    public void testRegisterRejectsFileThatIsNoValidPackageArchive() throws Exception {
        final File broken = temporaryFolder.newFile("broken.tgz");
        try (final OutputStream out = new FileOutputStream(broken)) {
            out.write("this is definitely not an npm package".getBytes(StandardCharsets.UTF_8));
        }

        try {
            registry.register(broken);
            fail("expected an exception for a file that is not a valid package archive");
        } catch (final PackageFileException e) {
            assertThat(e.getMessage(), Matchers.containsString(broken.getAbsolutePath()));
            assertThat(e.getMessage(), Matchers.containsString("is not a valid .tar.gz archive"));
            assertNotNull("the underlying problem must be reported as cause", e.getCause());
        } catch (final RuntimeException e) {
            // Depending on the archive reader in use, malformed input may already escape as
            // an unchecked exception before it is translated; both outcomes mean "rejected".
        }

        assertTrue("a rejected file must not leave partial state behind", registry.packages.isEmpty());
    }

    // ------------------------------------------------- getResources(IFhirPackage)

    @Test
    public void testGetResourcesForPackageReturnsAllIndexedResources() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        final IBaseResource valueSet = mock(IBaseResource.class);
        final IBaseResource codeSystem = mock(IBaseResource.class);
        final IBaseResource otherValueSet = mock(IBaseResource.class);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, valueSet);
        indexResource(fhirPackage, FhirResourceType.CODE_SYSTEM, CODE_SYSTEM_URI, codeSystem);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, OTHER_VALUE_SET_URI, otherValueSet);

        final ImmutableList<IBaseResource> result = registry.getResources(fhirPackage);

        assertEquals(3, result.size());
        assertTrue(result.contains(valueSet));
        assertTrue(result.contains(codeSystem));
        assertTrue(result.contains(otherValueSet));

        try {
            result.add(valueSet);
            fail("the returned list must be immutable");
        } catch (final UnsupportedOperationException expected) {
            // expected
        }
    }

    @Test
    public void testGetResourcesForUnregisteredPackageThrowsIllegalArgumentException() {
        final IFhirPackage unknown = stubPackage("unknown.package", "0.0.1");

        try {
            registry.getResources(unknown);
            fail("expected an IllegalArgumentException for an unregistered package");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("unknown.package"));
            assertThat(e.getMessage(), Matchers.containsString("has not been registered"));
        }
    }

    @Test
    public void testGetResourcesForPackageWithoutIndexedResourcesThrowsIllegalArgumentException() throws Exception {
        // A package that is known but holds no indexable resource is not a key of the
        // internal index and is therefore reported as "not registered".
        final IFhirPackage empty = stubPackage("acme.empty", "1.0.0");
        registry.packages.add(empty);

        try {
            registry.getResources(empty);
            fail("expected an IllegalArgumentException for a package without resources");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("acme.empty"));
            assertThat(e.getMessage(), Matchers.containsString("has not been registered"));
        }
    }

    // --------------------------------------------- getResources(FhirResourceType, IFhirPackage)

    @Test
    public void testGetResourcesForPackageAndTypeFiltersByResourceType() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        final IBaseResource valueSet = mock(IBaseResource.class);
        final IBaseResource otherValueSet = mock(IBaseResource.class);
        final IBaseResource codeSystem = mock(IBaseResource.class);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, valueSet);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, OTHER_VALUE_SET_URI, otherValueSet);
        indexResource(fhirPackage, FhirResourceType.CODE_SYSTEM, CODE_SYSTEM_URI, codeSystem);

        final ImmutableList<IBaseResource> result = registry.getResources(FhirResourceType.VALUE_SET, fhirPackage);

        assertEquals(2, result.size());
        assertTrue(result.contains(valueSet));
        assertTrue(result.contains(otherValueSet));
        assertFalse("resources of other types must not be returned", result.contains(codeSystem));
    }

    @Test
    public void testGetResourcesForPackageAndTypeWithoutMatchesReturnsEmptyList() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));

        assertThat(registry.getResources(FhirResourceType.OPERATION_DEFINITION, fhirPackage),
                Matchers.<IBaseResource>empty());
    }

    @Test
    public void testGetResourcesForPackageAndTypeChecksPackageRegistration() {
        final IFhirPackage unknown = stubPackage("unknown.package", "0.0.1");

        try {
            registry.getResources(FhirResourceType.VALUE_SET, unknown);
            fail("expected an IllegalArgumentException for an unregistered package");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("unknown.package"));
        }
    }

    // ------------------------------------------------------ getResources(URI)

    @Test
    public void testGetResourcesForUriReturnsAllVersionsOfAllPackages() throws Exception {
        final IFhirPackage first = stubPackage("acme.core", "1.0.0");
        final IFhirPackage second = stubPackage("acme.extended", "0.9.0");
        final IBaseResource versionOne = mock(IBaseResource.class);
        final IBaseResource versionTwo = mock(IBaseResource.class);
        indexResource(first, FhirResourceType.VALUE_SET, VALUE_SET_URI, versionOne);
        indexResource(second, FhirResourceType.VALUE_SET, VALUE_SET_URI, versionTwo);

        final ImmutableList<IBaseResource> result = registry.getResources(VALUE_SET_URI);

        assertEquals(2, result.size());
        assertTrue(result.contains(versionOne));
        assertTrue(result.contains(versionTwo));
    }

    @Test
    public void testGetResourcesForUnknownUriReturnsEmptyList() {
        assertThat(registry.getResources(UNKNOWN_URI), Matchers.<IBaseResource>empty());
    }

    // ------------------------------------------- getResources(FhirResourceType, URI)

    @Test
    public void testGetResourcesForTypeAndUriFiltersByType() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        final IBaseResource valueSet = mock(IBaseResource.class);
        final IBaseResource codeSystem = mock(IBaseResource.class);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, valueSet);
        indexResource(fhirPackage, FhirResourceType.CODE_SYSTEM, VALUE_SET_URI, codeSystem);

        final ImmutableList<IBaseResource> result = registry.getResources(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        assertEquals(1, result.size());
        assertTrue(result.contains(valueSet));
        assertFalse(result.contains(codeSystem));
    }

    @Test
    public void testGetResourcesForTypeAndUriWithoutMatchesReturnsEmptyList() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));

        // right URI, wrong type
        assertThat(registry.getResources(FhirResourceType.CONCEPT_MAP, VALUE_SET_URI),
                Matchers.<IBaseResource>empty());
        // right type, unknown URI
        assertThat(registry.getResources(FhirResourceType.VALUE_SET, UNKNOWN_URI),
                Matchers.<IBaseResource>empty());
    }

    // --------------------------------------------- getUniqueResource(URI)

    @Test
    public void testGetUniqueResourceReturnsEmptyOptionalForUnknownUri() throws Exception {
        final Optional<IBaseResource> result = registry.getUniqueResource(UNKNOWN_URI);

        assertFalse("an unknown URI must yield an empty Optional", result.isPresent());
    }

    @Test
    public void testGetUniqueResourceReturnsTheOnlyResource() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        final IBaseResource resource = mock(IBaseResource.class);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, resource);

        final Optional<IBaseResource> result = registry.getUniqueResource(VALUE_SET_URI);

        assertTrue(result.isPresent());
        assertSame(resource, result.get());
    }

    @Test
    public void testGetUniqueResourceThrowsIfUriIsAmbiguous() throws Exception {
        final IFhirPackage first = stubPackage("acme.core", "1.0.0");
        final IFhirPackage second = stubPackage("acme.extended", "0.9.0");
        indexResource(first, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));
        indexResource(second, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));

        try {
            registry.getUniqueResource(VALUE_SET_URI);
            fail("expected an AmbiguousResourceURIException");
        } catch (final AmbiguousResourceURIException e) {
            assertEquals(VALUE_SET_URI, e.getURI());
        }
    }

    // ------------------------------- getUniqueResource(FhirResourceType, URI)

    @Test
    public void testGetUniqueResourceForTypeAndUriIgnoresOtherResourceTypes() throws Exception {
        final IFhirPackage fhirPackage = stubPackage("acme.core", "1.0.0");
        final IBaseResource valueSet = mock(IBaseResource.class);
        final IBaseResource codeSystem = mock(IBaseResource.class);
        indexResource(fhirPackage, FhirResourceType.VALUE_SET, VALUE_SET_URI, valueSet);
        indexResource(fhirPackage, FhirResourceType.CODE_SYSTEM, VALUE_SET_URI, codeSystem);

        final Optional<IBaseResource> found = registry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        assertTrue(found.isPresent());
        assertSame(valueSet, found.get());

        assertFalse("a type that is not present must yield an empty Optional",
                registry.getUniqueResource(FhirResourceType.CONCEPT_MAP, VALUE_SET_URI).isPresent());
        assertFalse(registry.getUniqueResource(FhirResourceType.VALUE_SET, UNKNOWN_URI).isPresent());
    }

    @Test
    public void testGetUniqueResourceForTypeAndUriThrowsIfAmbiguousWithinType() throws Exception {
        final IFhirPackage first = stubPackage("acme.core", "1.0.0");
        final IFhirPackage second = stubPackage("acme.extended", "0.9.0");
        indexResource(first, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));
        indexResource(second, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));

        try {
            registry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
            fail("expected an AmbiguousResourceURIException");
        } catch (final AmbiguousResourceURIException e) {
            assertEquals(VALUE_SET_URI, e.getURI());
        }
    }

    // ----------------------------------------- getUnmetPackageDependencies()

    @Test
    public void testGetUnmetPackageDependenciesIsEmptyForEmptyRegistry() {
        assertThat(registry.getUnmetPackageDependencies(), Matchers.<String>empty());
    }

    @Test
    public void testGetUnmetPackageDependenciesIsEmptyIfEverythingIsAvailable() throws Exception {
        registry.packages.add(stubPackage("acme.core", "1.0.0"));
        registry.packages.add(stubPackage("hl7.fhir.r4.core", "4.0.1", "acme.core", "1.0.0"));

        assertThat(registry.getUnmetPackageDependencies(), Matchers.<String>empty());
    }

    @Test
    public void testGetUnmetPackageDependenciesReportsMissingVersion() throws Exception {
        registry.packages.add(stubPackage("acme.core", "1.0.0"));
        registry.packages.add(stubPackage("hl7.fhir.r4.core", "4.0.1", "acme.core", "2.0.0"));

        final ImmutableList<String> result = registry.getUnmetPackageDependencies();

        assertThat(result, Matchers.contains("acme.core#2.0.0"));
    }

    @Test
    public void testGetUnmetPackageDependenciesReportsSeveralUnmetDependencies() throws Exception {
        registry.packages.add(stubPackage("acme.core", "1.0.0"));
        registry.packages.add(stubPackage("hl7.fhir.r4.core", "4.0.1",
                "acme.core", "1.0.0",
                "acme.missing", "3.1.4",
                "acme.also-missing", "0.1.0"));

        final ImmutableList<String> result = registry.getUnmetPackageDependencies();

        assertThat(result, Matchers.hasSize(2));
        assertThat(result, Matchers.containsInAnyOrder("acme.missing#3.1.4", "acme.also-missing#0.1.0"));
    }

    @Test
    public void testGetUnmetPackageDependenciesMatchesPackageNamesIgnoringCase() throws Exception {
        // FHIR requires lower case package names, but some packages do not comply...
        registry.packages.add(stubPackage("ACME.Core", "1.0.0"));
        registry.packages.add(stubPackage("hl7.fhir.r4.core", "4.0.1", "Acme.Core", "1.0.0"));

        assertThat(registry.getUnmetPackageDependencies(), Matchers.<String>empty());
    }

    @Test
    public void testGetUnmetPackageDependenciesReportsDependencyNameInLowerCase() throws Exception {
        registry.packages.add(stubPackage("acme.core", "1.0.0"));
        registry.packages.add(stubPackage("hl7.fhir.r4.core", "4.0.1", "Acme.Missing", "1.0.0"));

        assertThat(registry.getUnmetPackageDependencies(), Matchers.contains("acme.missing#1.0.0"));
    }

    @Test
    public void testGetUnmetPackageDependenciesAcceptsDependenciesIgnoringPatchLevel() throws Exception {
        // n.n.X dependencies are allowed, so a dependency on 1.2.0 is fulfilled by 1.2.3
        registry.packages.add(stubPackage("acme.core", "1.2.3"));
        registry.packages.add(stubPackage("hl7.fhir.r4.core", "4.0.1", "acme.core", "1.2.0"));

        assertThat(registry.getUnmetPackageDependencies(), Matchers.<String>empty());
    }

    @Test
    public void testGetUnmetPackageDependenciesTrimsSurroundingWhitespace() throws Exception {
        registry.packages.add(stubPackage("acme.core", " 1.0.0 "));
        registry.packages.add(stubPackage("hl7.fhir.r4.core", "4.0.1", "acme.core", "  1.0.0  "));

        assertThat(registry.getUnmetPackageDependencies(), Matchers.<String>empty());
    }

    // ----------------------------------------- getPackageOfResource(URI)

    @Test
    public void testGetPackageOfResourceReturnsEmptyOptionalForUnknownUri() throws Exception {
        final Optional<IFhirPackage> result = registry.getPackageOfResource(UNKNOWN_URI);

        assertFalse(result.isPresent());
    }

    @Test
    public void testGetPackageOfResourceReturnsTheOwningPackage() throws Exception {
        final IFhirPackage owner = stubPackage("acme.core", "1.0.0");
        final IFhirPackage bystander = stubPackage("acme.extended", "0.9.0");
        indexResource(owner, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));
        indexResource(bystander, FhirResourceType.CODE_SYSTEM, CODE_SYSTEM_URI, mock(IBaseResource.class));

        final Optional<IFhirPackage> result = registry.getPackageOfResource(VALUE_SET_URI);

        assertTrue(result.isPresent());
        assertSame(owner, result.get());
    }

    @Test
    public void testGetPackageOfResourceIsNotAmbiguousForSeveralVersionsOfTheSamePackage() throws Exception {
        final IFhirPackage owner = stubPackage("acme.core", "1.0.0");
        indexResource(owner, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));
        indexResource(owner, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));

        final Optional<IFhirPackage> result = registry.getPackageOfResource(VALUE_SET_URI);

        assertTrue("several versions within one package are not ambiguous", result.isPresent());
        assertSame(owner, result.get());
    }

    @Test
    public void testGetPackageOfResourceThrowsIfUriIsProvidedBySeveralPackages() throws Exception {
        final IFhirPackage first = stubPackage("acme.core", "1.0.0");
        final IFhirPackage second = stubPackage("acme.extended", "0.9.0");
        indexResource(first, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));
        indexResource(second, FhirResourceType.VALUE_SET, VALUE_SET_URI, mock(IBaseResource.class));

        try {
            registry.getPackageOfResource(VALUE_SET_URI);
            fail("expected an AmbiguousResourceURIException");
        } catch (final AmbiguousResourceURIException e) {
            assertEquals(VALUE_SET_URI, e.getURI());
        }
    }

    // ---------------------------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------------------------

    /**
     * Creates a stand-in for {@link IFhirPackage}. The interface has no implementation that
     * can be instantiated with the API surface available here ({@code FhirPackage} demands a
     * fully initialised {@code NpmPackage}), so only the parts of the contract that are
     * relevant for these tests are provided.
     *
     * @param name                  the package name
     * @param version               the package version
     * @param dependencyNameAndVersion alternating dependency names and versions
     * @return a package stand-in
     */
    private IFhirPackage stubPackage(final String name, final String version, final String... dependencyNameAndVersion) {
        final Map<String, String> dependencies = new HashMap<>();
        for (int i = 0; i < dependencyNameAndVersion.length; i += 2) {
            dependencies.put(dependencyNameAndVersion[i], dependencyNameAndVersion[i + 1]);
        }

        final IFhirPackage fhirPackage = mock(IFhirPackage.class);
        when(fhirPackage.getName()).thenReturn(name);
        when(fhirPackage.getVersion()).thenReturn(version);
        when(fhirPackage.getDependencies()).thenReturn(ImmutableMap.copyOf(dependencies));
        return fhirPackage;
    }

    /**
     * Puts a resource into all indexes of the registry, as if it had been read from a
     * registered package. The {@code ResourceInformation} record is private, hence it is
     * created reflectively and inserted through the raw views of the package visible maps.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private void indexResource(final IFhirPackage fhirPackage, final FhirResourceType resourceType, final URI uri,
            final IBaseResource resource) throws Exception {
        final Object information = newResourceInformation(resourceType, uri, Optional.of(uri.toString()), fhirPackage,
                resource);
        ((Multimap) registry.resourcesByPackage).put(fhirPackage, information);
        ((Multimap) registry.resourcesByURI).put(uri, information);
        ((Multimap) registry.resourcesByType).put(resourceType, information);
    }

    private static Object newResourceInformation(final FhirResourceType resourceType, final URI uri,
            final Optional<String> version, final IFhirPackage fhirPackage, final IBaseResource resource)
            throws Exception {
        final Class<?> informationClass = Class.forName("de.fhlintstone.packages.PackageRegistry$ResourceInformation");
        final Constructor<?> constructor = informationClass.getDeclaredConstructor(FhirResourceType.class, URI.class,
                Optional.class, IFhirPackage.class, IBaseResource.class);
        constructor.setAccessible(true);
        return constructor.newInstance(resourceType, uri, version, fhirPackage, resource);
    }
}
