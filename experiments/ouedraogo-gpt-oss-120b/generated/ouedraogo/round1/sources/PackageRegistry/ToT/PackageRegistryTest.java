package de.fhlintstone.packages;

import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.utilities.json.model.JsonObject;
import org.hl7.fhir.utilities.npm.NpmPackage;
import org.hl7.fhir.utilities.npm.NpmPackage.NpmPackageFolder;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class PackageRegistryTest {

    /** -----------------------------------------------------------------------
     *  Helper / stub implementations
     *  ---------------------------------------------------------------------*/

    /** Minimal stub for {@link IFhirPackage}. */
    private static class SimpleFhirPackage implements IFhirPackage {

        private final File sourceFile;
        private final String name;
        private final String version;
        private final Optional<URL> canonicalUrl;
        private final ImmutableMap<String, String> dependencies;

        SimpleFhirPackage(File sourceFile,
                          String name,
                          String version,
                          Optional<URL> canonicalUrl,
                          Map<String, String> dependencies) {
            this.sourceFile = sourceFile;
            this.name = name;
            this.version = version;
            this.canonicalUrl = canonicalUrl;
            this.dependencies = ImmutableMap.copyOf(dependencies);
        }

        @Override public File getSourceFile() { return sourceFile; }
        @Override public String getName() { return name; }
        @Override public String getVersion() { return version; }
        @Override public Optional<URL> getCanonicalURL() { return canonicalUrl; }
        @Override public ImmutableMap<String, String> getDependencies() { return dependencies; }

        // methods from IFhirPackageBase – not needed for the tests
        @Override public String getId() { return null; }
        @Override public String getUrl() { return null; }
        @Override public String getTitle() { return null; }
        @Override public String getDescription() { return null; }
        @Override public String getStatus() { return null; }
        @Override public String getExperimental() { return null; }
        @Override public String getDate() { return null; }
        @Override public String getPublisher() { return null; }
        @Override public String getContact() { return null; }
        @Override public String getCopyright() { return null; }
        @Override public String getFhirVersion() { return null; }
        @Override public String getKind() { return null; }
        @Override public String getSoftwareName() { return null; }
        @Override public String getSoftwareVersion() { return null; }
        @Override public String getSoftwareReleaseDate() { return null; }
        @Override public String getImplementationDescription() { return null; }
        @Override public String getImplementationUrl() { return null; }
    }

    /** Minimal stub for {@link IContextProvider}. The parser is never used in the
     *  tests that exercise the registry logic directly, therefore we can return null. */
    private static class SimpleContextProvider implements IContextProvider {
        @Override public Optional<FhirVersionEnum> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {}
        @Override public org.hl7.fhir.parser.IParser newJsonParser() { return null; }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { return Optional.empty(); }
    }

    /** Minimal stub for {@link IResourceUtilities}. */
    private static class SimpleResourceUtilities implements IResourceUtilities {

        private final URI uriToReturn;
        private final Optional<String> versionToReturn;

        SimpleResourceUtilities(URI uriToReturn, Optional<String> versionToReturn) {
            this.uriToReturn = uriToReturn;
            this.versionToReturn = versionToReturn;
        }

        @Override
        public ResourceURIContents readResourceURI(IBaseResource resource) {
            return new ResourceURIContents() {
                @Override public Optional<URI> uri() { return Optional.of(uriToReturn); }
                @Override public Optional<String> version() { return versionToReturn; }
            };
        }

        @Override public ResourceURIContents parseResourceURI(String resourceURL) { return null; }
        @Override public Optional<String> readResourceURL(IBaseResource resource) { return Optional.empty(); }
        @Override public URI determineURIFromTypeCode(String typeCode) { return null; }
    }

    private PackageRegistry registry;
    private SimpleContextProvider contextProvider;
    private SimpleResourceUtilities resourceUtilities;

    @Before
    public void setUp() {
        contextProvider = new SimpleContextProvider();
        // a dummy URI – will be overridden per‑test where needed
        resourceUtilities = new SimpleResourceUtilities(URI.create("urn:dummy"), Optional.empty());
        registry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    /** -----------------------------------------------------------------------
     *  Utility to create a {@link PackageRegistry.ResourceInformation} instance
     *  via reflection (the record is private).
     *  ---------------------------------------------------------------------*/
    private PackageRegistry.ResourceInformation createResourceInfo(FhirResourceType type,
                                                                   URI uri,
                                                                   Optional<String> version,
                                                                   IFhirPackage pkg,
                                                                   IBaseResource resource) throws Exception {
        Class<?> riClass = Class.forName("de.fhlintstone.packages.PackageRegistry$ResourceInformation");
        java.lang.reflect.Constructor<?> ctor = riClass.getDeclaredConstructor(
                FhirResourceType.class, URI.class, Optional.class, IFhirPackage.class, IBaseResource.class);
        ctor.setAccessible(true);
        return (PackageRegistry.ResourceInformation) ctor.newInstance(type, uri, version, pkg, resource);
    }

    /** -----------------------------------------------------------------------
     *  1. clear()
     *  ---------------------------------------------------------------------*/
    @Test
    public void testClearEmptiesAllInternalCollections() throws Exception {
        // prepare a package and a resource entry
        SimpleFhirPackage pkg = new SimpleFhirPackage(
                new File("dummy.pkg"), "testpkg", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource mockResource = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = new URI("urn:test:resource");
        PackageRegistry.ResourceInformation info = createResourceInfo(
                FhirResourceType.STRUCTURE_DEFINITION,
                uri,
                Optional.empty(),
                pkg,
                mockResource);

        // manually populate the collections (they have package‑private visibility)
        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info);
        registry.resourcesByURI.put(uri, info);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info);

        // verify they are populated
        assertFalse(registry.packages.isEmpty());
        assertTrue(registry.resourcesByPackage.containsKey(pkg));
        assertTrue(registry.resourcesByURI.containsKey(uri));
        assertTrue(registry.resourcesByType.containsKey(FhirResourceType.STRUCTURE_DEFINITION));

        // now clear
        registry.clear();

        // all collections must be empty
        assertTrue(registry.packages.isEmpty());
        assertTrue(registry.resourcesByPackage.isEmpty());
        assertTrue(registry.resourcesByURI.isEmpty());
        assertTrue(registry.resourcesByType.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  2. register(File) – error path (non‑readable file)
     *  ---------------------------------------------------------------------*/
    @Test(expected = PackageFileException.class)
    public void testRegisterWithNonFileThrowsException() throws Exception {
        File notAFile = new File("does-not-exist-" + System.nanoTime());
        registry.register(notAFile);
    }

    /** -----------------------------------------------------------------------
     *  3. getResources(IFhirPackage)
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetResourcesByPackageReturnsAllResources() throws Exception {
        SimpleFhirPackage pkg = new SimpleFhirPackage(
                new File("pkg1"), "pkg1", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource r1 = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource r2 = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri1 = new URI("urn:test:res1");
        URI uri2 = new URI("urn:test:res2");

        PackageRegistry.ResourceInformation info1 = createResourceInfo(
                FhirResourceType.CODE_SYSTEM, uri1, Optional.empty(), pkg, r1);
        PackageRegistry.ResourceInformation info2 = createResourceInfo(
                FhirResourceType.VALUE_SET, uri2, Optional.empty(), pkg, r2);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info1);
        registry.resourcesByPackage.put(pkg, info2);
        registry.resourcesByURI.put(uri1, info1);
        registry.resourcesByURI.put(uri2, info2);
        registry.resourcesByType.put(FhirResourceType.CODE_SYSTEM, info1);
        registry.resourcesByType.put(FhirResourceType.VALUE_SET, info2);

        ImmutableList<IBaseResource> result = registry.getResources(pkg);
        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(r1, r2)));
    }

    /** -----------------------------------------------------------------------
     *  4. getResources(FhirResourceType, IFhirPackage) – filtered by type
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetResourcesByTypeAndPackageFiltersCorrectly() throws Exception {
        SimpleFhirPackage pkg = new SimpleFhirPackage(
                new File("pkg2"), "pkg2", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource cs = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource vs = org.mockito.Mockito.mock(IBaseResource.class);
        URI csUri = new URI("urn:cs");
        URI vsUri = new URI("urn:vs");

        PackageRegistry.ResourceInformation csInfo = createResourceInfo(
                FhirResourceType.CODE_SYSTEM, csUri, Optional.empty(), pkg, cs);
        PackageRegistry.ResourceInformation vsInfo = createResourceInfo(
                FhirResourceType.VALUE_SET, vsUri, Optional.empty(), pkg, vs);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, csInfo);
        registry.resourcesByPackage.put(pkg, vsInfo);
        registry.resourcesByURI.put(csUri, csInfo);
        registry.resourcesByURI.put(vsUri, vsInfo);
        registry.resourcesByType.put(FhirResourceType.CODE_SYSTEM, csInfo);
        registry.resourcesByType.put(FhirResourceType.VALUE_SET, vsInfo);

        ImmutableList<IBaseResource> csOnly = registry.getResources(FhirResourceType.CODE_SYSTEM, pkg);
        assertEquals(1, csOnly.size());
        assertSame(cs, csOnly.get(0));
    }

    /** -----------------------------------------------------------------------
     *  5. getResources(URI)
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetResourcesByURIReturnsAllMatchingResources() throws Exception {
        SimpleFhirPackage pkg = new SimpleFhirPackage(
                new File("pkg3"), "pkg3", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource r1 = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource r2 = org.mockito.Mockito.mock(IBaseResource.class);
        URI shared = new URI("urn:shared");

        PackageRegistry.ResourceInformation info1 = createResourceInfo(
                FhirResourceType.CONCEPT_MAP, shared, Optional.empty(), pkg, r1);
        PackageRegistry.ResourceInformation info2 = createResourceInfo(
                FhirResourceType.OPERATION_DEFINITION, shared, Optional.empty(), pkg, r2);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info1);
        registry.resourcesByPackage.put(pkg, info2);
        registry.resourcesByURI.put(shared, info1);
        registry.resourcesByURI.put(shared, info2);
        registry.resourcesByType.put(FhirResourceType.CONCEPT_MAP, info1);
        registry.resourcesByType.put(FhirResourceType.OPERATION_DEFINITION, info2);

        ImmutableList<IBaseResource> result = registry.getResources(shared);
        assertEquals(2, result.size());
        assertTrue(result.containsAll(List.of(r1, r2)));
    }

    /** -----------------------------------------------------------------------
     *  6. getResources(FhirResourceType, URI) – filtered by type + URI
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetResourcesByTypeAndURIFiltersCorrectly() throws Exception {
        SimpleFhirPackage pkg = new SimpleFhirPackage(
                new File("pkg4"), "pkg4", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource cm = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource od = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = new URI("urn:example");

        PackageRegistry.ResourceInformation cmInfo = createResourceInfo(
                FhirResourceType.CONCEPT_MAP, uri, Optional.empty(), pkg, cm);
        PackageRegistry.ResourceInformation odInfo = createResourceInfo(
                FhirResourceType.OPERATION_DEFINITION, uri, Optional.empty(), pkg, od);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, cmInfo);
        registry.resourcesByPackage.put(pkg, odInfo);
        registry.resourcesByURI.put(uri, cmInfo);
        registry.resourcesByURI.put(uri, odInfo);
        registry.resourcesByType.put(FhirResourceType.CONCEPT_MAP, cmInfo);
        registry.resourcesByType.put(FhirResourceType.OPERATION_DEFINITION, odInfo);

        ImmutableList<IBaseResource> onlyCM = registry.getResources(FhirResourceType.CONCEPT_MAP, uri);
        assertEquals(1, onlyCM.size());
        assertSame(cm, onlyCM.get(0));
    }

    /** -----------------------------------------------------------------------
     *  7. getUniqueResource(URI) – single match
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetUniqueResourceReturnsOptionalWhenExactlyOne() throws Exception {
        SimpleFhirPackage pkg = new SimpleFhirPackage(
                new File("pkg5"), "pkg5", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource only = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = new URI("urn:unique");

        PackageRegistry.ResourceInformation info = createResourceInfo(
                FhirResourceType.NAMING_SYSTEM, uri, Optional.empty(), pkg, only);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info);
        registry.resourcesByURI.put(uri, info);
        registry.resourcesByType.put(FhirResourceType.NAMING_SYSTEM, info);

        Optional<IBaseResource> result = registry.getUniqueResource(uri);
        assertTrue(result.isPresent());
        assertSame(only, result.get());
    }

    /** -----------------------------------------------------------------------
     *  8. getUniqueResource(URI) – ambiguous (multiple resources)
     *  ---------------------------------------------------------------------*/
    @Test(expected = AmbiguousResourceURIException.class)
    public void testGetUniqueResourceThrowsWhenAmbiguous() throws Exception {
        SimpleFhirPackage pkg1 = new SimpleFhirPackage(
                new File("pkg6a"), "pkg6a", "1.0.0", Optional.empty(), Collections.emptyMap());
        SimpleFhirPackage pkg2 = new SimpleFhirPackage(
                new File("pkg6b"), "pkg6b", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource r1 = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource r2 = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = new URI("urn:ambiguous");

        PackageRegistry.ResourceInformation info1 = createResourceInfo(
                FhirResourceType.STRUCTURE_MAP, uri, Optional.empty(), pkg1, r1);
        PackageRegistry.ResourceInformation info2 = createResourceInfo(
                FhirResourceType.STRUCTURE_MAP, uri, Optional.empty(), pkg2, r2);

        registry.packages.add(pkg1);
        registry.packages.add(pkg2);
        registry.resourcesByPackage.put(pkg1, info1);
        registry.resourcesByPackage.put(pkg2, info2);
        registry.resourcesByURI.put(uri, info1);
        registry.resourcesByURI.put(uri, info2);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_MAP, info1);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_MAP, info2);

        // should throw
        registry.getUniqueResource(uri);
    }

    /** -----------------------------------------------------------------------
     *  9. getUnmetPackageDependencies()
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetUnmetPackageDependenciesDetectsMissingVersions() {
        // package A depends on B#2.0.0 (which is not present)
        SimpleFhirPackage pkgA = new SimpleFhirPackage(
                new File("A.pkg"), "packagea", "1.0.0", Optional.empty(),
                Map.of("packageb", "2.0.0"));
        // package B is present but with version 1.5.0 (different)
        SimpleFhirPackage pkgB = new SimpleFhirPackage(
                new File("B.pkg"), "packageb", "1.5.0", Optional.empty(),
                Collections.emptyMap());

        registry.packages.add(pkgA);
        registry.packages.add(pkgB);

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();
        // only the dependency on packageb#2.0.0 should be reported
        assertEquals(1, unmet.size());
        assertEquals("packageb#2.0.0", unmet.get(0));
    }

    /** -----------------------------------------------------------------------
     * 10. getPackageOfResource(URI) – unique owner
     *  ---------------------------------------------------------------------*/
    @Test
    public void testGetPackageOfResourceReturnsOwningPackage() throws Exception {
        SimpleFhirPackage pkg = new SimpleFhirPackage(
                new File("pkg7"), "pkg7", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource res = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = new URI("urn:owner");

        PackageRegistry.ResourceInformation info = createResourceInfo(
                FhirResourceType.SEARCH_PARAMETER, uri, Optional.empty(), pkg, res);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info);
        registry.resourcesByURI.put(uri, info);
        registry.resourcesByType.put(FhirResourceType.SEARCH_PARAMETER, info);

        Optional<IFhirPackage> owner = registry.getPackageOfResource(uri);
        assertTrue(owner.isPresent());
        assertSame(pkg, owner.get());
    }

    /** -----------------------------------------------------------------------
     * 11. getPackageOfResource(URI) – ambiguous (resource in two packages)
     *  ---------------------------------------------------------------------*/
    @Test(expected = AmbiguousResourceURIException.class)
    public void testGetPackageOfResourceThrowsWhenAmbiguous() throws Exception {
        SimpleFhirPackage pkg1 = new SimpleFhirPackage(
                new File("pkg8a"), "pkg8a", "1.0.0", Optional.empty(), Collections.emptyMap());
        SimpleFhirPackage pkg2 = new SimpleFhirPackage(
                new File("pkg8b"), "pkg8b", "1.0.0", Optional.empty(), Collections.emptyMap());

        IBaseResource r1 = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource r2 = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = new URI("urn:ambigOwner");

        PackageRegistry.ResourceInformation info1 = createResourceInfo(
                FhirResourceType.IMPLEMENTATION_GUIDE, uri, Optional.empty(), pkg1, r1);
        PackageRegistry.ResourceInformation info2 = createResourceInfo(
                FhirResourceType.IMPLEMENTATION_GUIDE, uri, Optional.empty(), pkg2, r2);

        registry.packages.add(pkg1);
        registry.packages.add(pkg2);
        registry.resourcesByPackage.put(pkg1, info1);
        registry.resourcesByPackage.put(pkg2, info2);
        registry.resourcesByURI.put(uri, info1);
        registry.resourcesByURI.put(uri, info2);
        registry.resourcesByType.put(FhirResourceType.IMPLEMENTATION_GUIDE, info1);
        registry.resourcesByType.put(FhirResourceType.IMPLEMENTATION_GUIDE, info2);

        // should throw
        registry.getPackageOfResource(uri);
    }

    /** -----------------------------------------------------------------------
     *  12. getResources(FhirResourceType, IFhirPackage) – package not registered
     *  ---------------------------------------------------------------------*/
    @Test(expected = IllegalArgumentException.class)
    public void testGetResourcesThrowsWhenPackageNotRegistered() {
        SimpleFhirPackage unregistered = new SimpleFhirPackage(
                new File("nopkg"), "nopkg", "1.0.0", Optional.empty(), Collections.emptyMap());

        // no registration performed
        registry.getResources(FhirResourceType.CODE_SYSTEM, unregistered);
    }

    /** -----------------------------------------------------------------------
     *  13. getResources(IFhirPackage) – package not registered
     *  ---------------------------------------------------------------------*/
    @Test(expected = IllegalArgumentException.class)
    public void testGetResourcesByPackageThrowsWhenNotRegistered() {
        SimpleFhirPackage unregistered = new SimpleFhirPackage(
                new File("nopkg2"), "nopkg2", "1.0.0", Optional.empty(), Collections.emptyMap());

        registry.getResources(unregistered);
    }
}
