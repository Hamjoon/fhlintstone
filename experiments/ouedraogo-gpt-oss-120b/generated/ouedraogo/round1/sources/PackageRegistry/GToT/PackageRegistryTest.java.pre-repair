package de.fhlintstone.packages;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PackageRegistryTest {

    // -------------------------------------------------------------------------
    // Simple stub implementations for the required interfaces
    // -------------------------------------------------------------------------

    /** Minimal {@link IBaseResource} implementation – acts as a placeholder. */
    private static class DummyResource implements IBaseResource {
        // No behaviour required for the tests
    }

    /** Minimal {@link IParser} implementation that always returns a {@link DummyResource}. */
    private static class DummyParser implements ca.uhn.fhir.parser.IParser {
        @Override
        public IBaseResource parseResource(String theString) {
            return new DummyResource();
        }

        @Override
        public void setParserErrorHandler(ca.uhn.fhir.parser.IParserErrorHandler theHandler) {
            // no‑op
        }

        // The remaining methods of IParser are not used by PackageRegistry;
        // provide empty implementations to satisfy the compiler.
        @Override public String encodeResourceToString(IBaseResource theResource) { return ""; }
        @Override public void encodeResourceToWriter(IBaseResource theResource, java.io.Writer theWriter) {}
        @Override public void encodeResourceToOutputStream(IBaseResource theResource, java.io.OutputStream theStream) {}
        @Override public ca.uhn.fhir.parser.EncodingEnum getEncodeForceResourceId() { return null; }
        @Override public void setEncodeForceResourceId(boolean theEncodeForceResourceId) {}
        @Override public ca.uhn.fhir.parser.EncodingEnum getEncodeElementsAppliesToResourceId() { return null; }
        @Override public void setEncodeElementsAppliesToResourceId(boolean theEncodeElementsAppliesToResourceId) {}
        @Override public boolean isEncodeElementsAppliesToResourceId() { return false; }
        @Override public boolean isEncodeForceResourceId() { return false; }
        @Override public ca.uhn.fhir.parser.EncodingEnum getEncodeVersion() { return null; }
        @Override public void setEncodeVersion(ca.uhn.fhir.parser.EncodingEnum theEncodeVersion) {}
        @Override public boolean isEncodeVersion() { return false; }
        @Override public ca.uhn.fhir.parser.EncodingEnum getEncodeVersionInBundle() { return null; }
        @Override public void setEncodeVersionInBundle(ca.uhn.fhir.parser.EncodingEnum theEncodeVersionInBundle) {}
        @Override public boolean isEncodeVersionInBundle() { return false; }
        @Override public ca.uhn.fhir.parser.EncodingEnum getEncodeBundleType() { return null; }
        @Override public void setEncodeBundleType(ca.uhn.fhir.parser.EncodingEnum theEncodeBundleType) {}
        @Override public boolean isEncodeBundleType() { return false; }
        @Override public ca.uhn.fhir.parser.EncodingEnum getEncodeNarrative() { return null; }
        @Override public void setEncodeNarrative(ca.uhn.fhir.parser.EncodingEnum theEncodeNarrative) {}
        @Override public boolean isEncodeNarrative() { return false; }
        @Override public boolean isPrettyPrint() { return false; }
        @Override public void setPrettyPrint(boolean thePrettyPrint) {}
        @Override public boolean isEncodeElementsAppliesToResourceId() { return false; }
        @Override public String getParserErrorHandler() { return null; }
    }

    /** Minimal {@link IContextProvider} that returns our {@link DummyParser}. */
    private static class DummyContextProvider implements IContextProvider {
        @Override public Optional<de.fhlintstone.process.FhirVersionEnum> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(de.fhlintstone.process.FhirVersionEnum fhirVersion) {}
        @Override public ca.uhn.fhir.parser.IParser newJsonParser() { return new DummyParser(); }
        @Override public Optional<de.fhlintstone.process.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.process.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.process.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.process.RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { return Optional.empty(); }
    }

    /** Minimal {@link IResourceUtilities} implementation. */
    private static class DummyResourceUtilities implements IResourceUtilities {

        /** Simple holder for the URI and optional version – mimics the real return type. */
        static class ResourceURIContents {
            private final Optional<URI> uri;
            private final Optional<String> version;

            ResourceURIContents(Optional<URI> uri, Optional<String> version) {
                this.uri = uri;
                this.version = version;
            }

            public Optional<URI> uri() { return uri; }
            public Optional<String> version() { return version; }
        }

        private final Map<IBaseResource, ResourceURIContents> map = new HashMap<>();

        /** Register a mapping for a dummy resource – used from the test setup. */
        void register(IBaseResource resource, URI uri, String version) {
            map.put(resource, new ResourceURIContents(Optional.ofNullable(uri), Optional.ofNullable(version)));
        }

        @Override
        public ResourceURIContents readResourceURI(IBaseResource resource) {
            return map.get(resource);
        }

        @Override public ResourceURIContents parseResourceURI(String resourceURL) { return null; }
        @Override public Optional<String> readResourceURL(IBaseResource resource) { return Optional.empty(); }
        @Override public URI determineURIFromTypeCode(String typeCode) { return null; }
    }

    /** Minimal {@link IFhirPackage} implementation. */
    private static class DummyFhirPackage implements IFhirPackage {

        private final String name;
        private final String version;
        private final ImmutableMap<String, String> dependencies;
        private final File sourceFile;

        DummyFhirPackage(String name, String version, Map<String, String> dependencies, File sourceFile) {
            this.name = name;
            this.version = version;
            this.dependencies = ImmutableMap.copyOf(dependencies);
            this.sourceFile = sourceFile;
        }

        @Override public File getSourceFile() { return sourceFile; }
        @Override public String getName() { return name; }
        @Override public String getVersion() { return version; }
        @Override public Optional<URL> getCanonicalURL() { return Optional.empty(); }
        @Override public ImmutableMap<String, String> getDependencies() { return dependencies; }

        // IFhirPackageBase methods – the test does not need them, return defaults.
        @Override public String getId() { return null; }
        @Override public String getTitle() { return null; }
        @Override public String getDescription() { return null; }
        @Override public String getLicense() { return null; }
        @Override public String getUrl() { return null; }
        @Override public String getVersion() { return version; }
        @Override public String getFhirVersion() { return null; }
        @Override public String getStatus() { return null; }
        @Override public String getExperimental() { return null; }
        @Override public String getDate() { return null; }
        @Override public String getPublisher() { return null; }
        @Override public String getContact() { return null; }
        @Override public String getJurisdiction() { return null; }
        @Override public String getPurpose() { return null; }
        @Override public String getCopyright() { return null; }
        @Override public String getContent() { return null; }
        @Override public String getExtension() { return null; }
        @Override public String getFhirVersion() { return null; }
    }

    // -------------------------------------------------------------------------
    // Test fixture
    // -------------------------------------------------------------------------

    private PackageRegistry registry;
    private DummyContextProvider contextProvider;
    private DummyResourceUtilities resourceUtilities;

    @Before
    public void setUp() {
        contextProvider = new DummyContextProvider();
        resourceUtilities = new DummyResourceUtilities();
        registry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    // -------------------------------------------------------------------------
    // Helper methods to manipulate the private state via reflection
    // -------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private void addPackage(IFhirPackage pkg) throws Exception {
        var packagesField = PackageRegistry.class.getDeclaredField("packages");
        packagesField.setAccessible(true);
        Collection<IFhirPackage> packages = (Collection<IFhirPackage>) packagesField.get(registry);
        packages.add(pkg);
    }

    @SuppressWarnings("unchecked")
    private void addResource(IFhirPackage pkg, FhirResourceType type, URI uri, DummyResource resource) throws Exception {
        // Register URI mapping in the dummy utilities so that readResourceURI works
        resourceUtilities.register(resource, uri, null);

        // Build the ResourceInformation record via reflection
        var infoClass = PackageRegistry.ResourceInformation.class;
        var ctor = infoClass.getDeclaredConstructor(FhirResourceType.class, URI.class,
                Optional.class, IFhirPackage.class, IBaseResource.class);
        ctor.setAccessible(true);
        var info = ctor.newInstance(type, uri, Optional.empty(), pkg, resource);

        // Insert into the three multimaps
        var byPkgField = PackageRegistry.class.getDeclaredField("resourcesByPackage");
        var byURIField = PackageRegistry.class.getDeclaredField("resourcesByURI");
        var byTypeField = PackageRegistry.class.getDeclaredField("resourcesByType");
        byPkgField.setAccessible(true);
        byURIField.setAccessible(true);
        byTypeField.setAccessible(true);

        var byPkg = (com.google.common.collect.Multimap<IFhirPackage, Object>) byPkgField.get(registry);
        var byURI = (com.google.common.collect.Multimap<URI, Object>) byURIField.get(registry);
        var byType = (com.google.common.collect.Multimap<FhirResourceType, Object>) byTypeField.get(registry);

        byPkg.put(pkg, info);
        byURI.put(uri, info);
        byType.put(type, info);
    }

    // -------------------------------------------------------------------------
    // 1. clear()
    // -------------------------------------------------------------------------

    @Test
    public void testClearEmptiesAllCollections() throws Exception {
        // arrange – create a package and a resource
        DummyFhirPackage pkg = new DummyFhirPackage("testpkg", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource res = new DummyResource();
        URI uri = new URI("http://example.org/Resource/1");
        addResource(pkg, FhirResourceType.CODE_SYSTEM, uri, res);

        // act
        registry.clear();

        // assert – use reflection to verify emptiness
        var packagesField = PackageRegistry.class.getDeclaredField("packages");
        var byPkgField = PackageRegistry.class.getDeclaredField("resourcesByPackage");
        var byURIField = PackageRegistry.class.getDeclaredField("resourcesByURI");
        var byTypeField = PackageRegistry.class.getDeclaredField("resourcesByType");
        packagesField.setAccessible(true);
        byPkgField.setAccessible(true);
        byURIField.setAccessible(true);
        byTypeField.setAccessible(true);

        Collection<?> packages = (Collection<?>) packagesField.get(registry);
        assertTrue("packages collection should be empty after clear()", packages.isEmpty());

        com.google.common.collect.Multimap<?, ?> byPkg = (com.google.common.collect.Multimap<?, ?>) byPkgField.get(registry);
        com.google.common.collect.Multimap<?, ?> byURI = (com.google.common.collect.Multimap<?, ?>) byURIField.get(registry);
        com.google.common.collect.Multimap<?, ?> byType = (com.google.common.collect.Multimap<?, ?>) byTypeField.get(registry);
        assertTrue(byPkg.isEmpty());
        assertTrue(byURI.isEmpty());
        assertTrue(byType.isEmpty());
    }

    // -------------------------------------------------------------------------
    // 2. getResources(IFhirPackage)
    // -------------------------------------------------------------------------

    @Test
    public void testGetResourcesForPackage() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("pkgA", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource res1 = new DummyResource();
        DummyResource res2 = new DummyResource();
        addResource(pkg, FhirResourceType.CODE_SYSTEM, new URI("urn:res1"), res1);
        addResource(pkg, FhirResourceType.VALUE_SET, new URI("urn:res2"), res2);

        ImmutableList<IBaseResource> result = registry.getResources(pkg);
        assertThat(result, containsInAnyOrder(res1, res2));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetResourcesForUnregisteredPackageThrows() {
        DummyFhirPackage unregistered = new DummyFhirPackage("unknown", "1.0.0", Collections.emptyMap(), new File("dummy"));
        registry.getResources(unregistered);
    }

    // -------------------------------------------------------------------------
    // 3. getResources(FhirResourceType, IFhirPackage)
    // -------------------------------------------------------------------------

    @Test
    public void testGetResourcesByTypeAndPackage() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("pkgB", "2.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource cs1 = new DummyResource();
        DummyResource cs2 = new DummyResource();
        DummyResource vs = new DummyResource();
        addResource(pkg, FhirResourceType.CODE_SYSTEM, new URI("urn:cs1"), cs1);
        addResource(pkg, FhirResourceType.CODE_SYSTEM, new URI("urn:cs2"), cs2);
        addResource(pkg, FhirResourceType.VALUE_SET, new URI("urn:vs"), vs);

        ImmutableList<IBaseResource> csResources = registry.getResources(FhirResourceType.CODE_SYSTEM, pkg);
        assertThat(csResources, containsInAnyOrder(cs1, cs2));
        assertThat(csResources, not(hasItem(vs)));
    }

    // -------------------------------------------------------------------------
    // 4. getResources(URI)
    // -------------------------------------------------------------------------

    @Test
    public void testGetResourcesByURI() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("pkgC", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource r1 = new DummyResource();
        DummyResource r2 = new DummyResource();
        URI shared = new URI("http://example.org/shared");
        addResource(pkg, FhirResourceType.CODE_SYSTEM, shared, r1);
        addResource(pkg, FhirResourceType.VALUE_SET, shared, r2);

        ImmutableList<IBaseResource> result = registry.getResources(shared);
        assertThat(result, containsInAnyOrder(r1, r2));
    }

    // -------------------------------------------------------------------------
    // 5. getResources(FhirResourceType, URI)
    // -------------------------------------------------------------------------

    @Test
    public void testGetResourcesByTypeAndURI() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("pkgD", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource cs = new DummyResource();
        DummyResource vs = new DummyResource();
        URI uri = new URI("http://example.org/unique");
        addResource(pkg, FhirResourceType.CODE_SYSTEM, uri, cs);
        addResource(pkg, FhirResourceType.VALUE_SET, uri, vs);

        ImmutableList<IBaseResource> csOnly = registry.getResources(FhirResourceType.CODE_SYSTEM, uri);
        assertThat(csOnly, contains(cs));
        assertThat(csOnly, not(hasItem(vs)));
    }

    // -------------------------------------------------------------------------
    // 6. getUniqueResource(URI)
    // -------------------------------------------------------------------------

    @Test
    public void testGetUniqueResourceSingle() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("pkgE", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource only = new DummyResource();
        URI uri = new URI("urn:only");
        addResource(pkg, FhirResourceType.CODE_SYSTEM, uri, only);

        Optional<IBaseResource> opt = registry.getUniqueResource(uri);
        assertTrue(opt.isPresent());
        assertSame(only, opt.get());
    }

    @Test
    public void testGetUniqueResourceNone() throws Exception {
        URI missing = new URI("urn:missing");
        Optional<IBaseResource> opt = registry.getUniqueResource(missing);
        assertFalse(opt.isPresent());
    }

    @Test(expected = AmbiguousResourceURIException.class)
    public void testGetUniqueResourceAmbiguousThrows() throws Exception {
        DummyFhirPackage pkg1 = new DummyFhirPackage("pkg1", "1.0.0", Collections.emptyMap(), new File("dummy"));
        DummyFhirPackage pkg2 = new DummyFhirPackage("pkg2", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg1);
        addPackage(pkg2);
        DummyResource r1 = new DummyResource();
        DummyResource r2 = new DummyResource();
        URI shared = new URI("urn:ambiguous");
        addResource(pkg1, FhirResourceType.CODE_SYSTEM, shared, r1);
        addResource(pkg2, FhirResourceType.CODE_SYSTEM, shared, r2);

        registry.getUniqueResource(shared);
    }

    // -------------------------------------------------------------------------
    // 7. getUniqueResource(FhirResourceType, URI)
    // -------------------------------------------------------------------------

    @Test
    public void testGetUniqueResourceByTypeSingle() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("pkgF", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource cs = new DummyResource();
        URI uri = new URI("urn:typed");
        addResource(pkg, FhirResourceType.CODE_SYSTEM, uri, cs);

        Optional<IBaseResource> opt = registry.getUniqueResource(FhirResourceType.CODE_SYSTEM, uri);
        assertTrue(opt.isPresent());
        assertSame(cs, opt.get());
    }

    @Test(expected = AmbiguousResourceURIException.class)
    public void testGetUniqueResourceByTypeAmbiguousThrows() throws Exception {
        DummyFhirPackage pkg1 = new DummyFhirPackage("pkg1", "1.0.0", Collections.emptyMap(), new File("dummy"));
        DummyFhirPackage pkg2 = new DummyFhirPackage("pkg2", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg1);
        addPackage(pkg2);
        DummyResource r1 = new DummyResource();
        DummyResource r2 = new DummyResource();
        URI uri = new URI("urn:ambiguousTyped");
        addResource(pkg1, FhirResourceType.CODE_SYSTEM, uri, r1);
        addResource(pkg2, FhirResourceType.CODE_SYSTEM, uri, r2);

        registry.getUniqueResource(FhirResourceType.CODE_SYSTEM, uri);
    }

    // -------------------------------------------------------------------------
    // 8. getUnmetPackageDependencies()
    // -------------------------------------------------------------------------

    @Test
    public void testGetUnmetPackageDependenciesDetectsMissing() throws Exception {
        // Package A depends on B#1.0.0 (present) and C#2.0.0 (missing)
        Map<String, String> depsA = new HashMap<>();
        depsA.put("b", "1.0.0");
        depsA.put("c", "2.0.0");
        DummyFhirPackage pkgA = new DummyFhirPackage("a", "1.0.0", depsA, new File("dummyA"));
        DummyFhirPackage pkgB = new DummyFhirPackage("b", "1.0.0", Collections.emptyMap(), new File("dummyB"));
        addPackage(pkgA);
        addPackage(pkgB);

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();
        assertThat(unmet, contains("c#2.0.0"));
    }

    @Test
    public void testGetUnmetPackageDependenciesIgnoresCaseAndWhitespace() throws Exception {
        // Package X depends on Y version " 1.2 .x " (wildcard) – we provide Y version "1.2.3"
        Map<String, String> depsX = new HashMap<>();
        depsX.put("Y", " 1.2 .x ");
        DummyFhirPackage pkgX = new DummyFhirPackage("x", "1.0.0", depsX, new File("dummyX"));
        DummyFhirPackage pkgY = new DummyFhirPackage("y", "1.2.3", Collections.emptyMap(), new File("dummyY"));
        addPackage(pkgX);
        addPackage(pkgY);

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();
        assertTrue("No unmet dependencies expected", unmet.isEmpty());
    }

    // -------------------------------------------------------------------------
    // 9. getPackageOfResource(URI)
    // -------------------------------------------------------------------------

    @Test
    public void testGetPackageOfResourceUnique() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("singlePkg", "1.0.0", Collections.emptyMap(), new File("dummy"));
        addPackage(pkg);
        DummyResource res = new DummyResource();
        URI uri = new URI("urn:owner");
        addResource(pkg, FhirResourceType.CODE_SYSTEM, uri, res);

        Optional<IFhirPackage> opt = registry.getPackageOfResource(uri);
        assertTrue(opt.isPresent());
        assertSame(pkg, opt.get());
    }

    @Test(expected = AmbiguousResourceURIException.class)
    public void testGetPackageOfResourceAmbiguousThrows() throws Exception {
        DummyFhirPackage pkg1 = new DummyFhirPackage("pkg1", "1.0.0", Collections.emptyMap(), new File("dummy1"));
        DummyFhirPackage pkg2 = new DummyFhirPackage("pkg2", "1.0.0", Collections.emptyMap(), new File("dummy2"));
        addPackage(pkg1);
        addPackage(pkg2);
        DummyResource r1 = new DummyResource();
        DummyResource r2 = new DummyResource();
        URI uri = new URI("urn:sharedPkg");
        addResource(pkg1, FhirResourceType.CODE_SYSTEM, uri, r1);
        addResource(pkg2, FhirResourceType.CODE_SYSTEM, uri, r2);

        registry.getPackageOfResource(uri);
    }

    // -------------------------------------------------------------------------
    // 10. register(File) – basic validation tests (no real tar.gz parsing)
    // -------------------------------------------------------------------------

    @Test(expected = PackageFileException.class)
    public void testRegisterFileDoesNotExistThrows() throws Exception {
        File nonExistent = new File("does-not-exist.tgz");
        registry.register(nonExistent);
    }

    @Test(expected = PackageFileException.class)
    public void testRegisterFileNotReadableThrows() throws Exception {
        // Create a temporary file and make it non‑readable
        File temp = File.createTempFile("pkg", ".tgz");
        temp.setReadable(false);
        try {
            registry.register(temp);
        } finally {
            // cleanup – make it readable again so it can be deleted
            temp.setReadable(true);
            temp.delete();
        }
    }

    // Note: Full parsing of a real .tar.gz package is out of scope for unit tests
    // without external libraries. The above two tests verify the early‑exit
    // validation logic inside register().
}
