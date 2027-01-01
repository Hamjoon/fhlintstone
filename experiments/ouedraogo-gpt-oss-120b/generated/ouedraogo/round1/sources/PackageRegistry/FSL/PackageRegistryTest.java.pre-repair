package de.fhlintstone.packages;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class PackageRegistryTest {

    private PackageRegistry registry;
    private StubContextProvider contextProvider;
    private StubResourceUtilities resourceUtilities;

    @Before
    public void setUp() {
        contextProvider = new StubContextProvider();
        resourceUtilities = new StubResourceUtilities();
        registry = new PackageRegistry(contextProvider, resourceUtilities);
    }

    /*** Helper stub implementations ***/

    /** Simple stub for {@link IContextProvider}. The parser is never used in these tests. */
    private static class StubContextProvider implements IContextProvider {
        @Override public Optional<FhirVersionEnum> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { }
        @Override public IParser newJsonParser() { return new StubParser(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { return Optional.empty(); }
    }

    /** Very small parser that just returns the resource object that was supplied during construction. */
    private static class StubParser implements IParser {
        @Override public IParser setParserErrorHandler(Object handler) { return this; }
        @Override public IBaseResource parseResource(String theString) {
            // the test never calls parseResource on this stub – resources are injected directly.
            throw new UnsupportedOperationException("StubParser.parseResource should not be called in these tests");
        }
    }

    /** Simple stub for {@link IResourceUtilities}. */
    private static class StubResourceUtilities implements IResourceUtilities {
        @Override
        public ResourceURIContents readResourceURI(IBaseResource resource) {
            // The test supplies the URI directly when constructing ResourceInformation,
            // so we never reach this method. Return a dummy value to satisfy the compiler.
            return new StubResourceURIContents(Optional.empty(), Optional.empty());
        }

        @Override public ResourceURIContents parseResourceURI(String resourceURL) { return null; }
        @Override public Optional<String> readResourceURL(IBaseResource resource) { return Optional.empty(); }
        @Override public URI determineURIFromTypeCode(String typeCode) { return null; }
    }

    /** Minimal implementation of {@link IResourceUtilities.ResourceURIContents}. */
    private static class StubResourceURIContents implements IResourceUtilities.ResourceURIContents {
        private final Optional<URI> uri;
        private final Optional<String> version;

        StubResourceURIContents(Optional<URI> uri, Optional<String> version) {
            this.uri = uri;
            this.version = version;
        }

        @Override public Optional<URI> uri() { return uri; }
        @Override public Optional<String> version() { return version; }
    }

    /** Minimal {@link IBaseResource} implementation used for testing. */
    private static class DummyResource implements IBaseResource { }

    /** Simple {@link IFhirPackage} implementation. */
    private static class StubFhirPackage implements IFhirPackage {
        private final File sourceFile;
        private final String name;
        private final String version;
        private final Optional<URL> canonicalURL;
        private final ImmutableMap<String, String> dependencies;

        StubFhirPackage(String name, String version, Map<String, String> deps) {
            this.sourceFile = new File(name + ".tgz"); // dummy file reference
            this.name = name;
            this.version = version;
            this.canonicalURL = Optional.empty();
            this.dependencies = ImmutableMap.copyOf(deps);
        }

        @Override public File getSourceFile() { return sourceFile; }
        @Override public String getName() { return name; }
        @Override public String getVersion() { return version; }
        @Override public Optional<URL> getCanonicalURL() { return canonicalURL; }
        @Override public ImmutableMap<String, String> getDependencies() { return dependencies; }
    }

    /** Helper to create a ResourceInformation instance via reflection (the class is private). */
    private Object createResourceInformation(FhirResourceType type,
                                              URI uri,
                                              Optional<String> version,
                                              IFhirPackage pkg,
                                              IBaseResource resource) throws Exception {
        Class<?> riClass = Class.forName("de.fhlintstone.packages.PackageRegistry$ResourceInformation");
        return riClass.getDeclaredConstructor(FhirResourceType.class, URI.class,
                Optional.class, IFhirPackage.class, IBaseResource.class)
                .newInstance(type, uri, version, pkg, resource);
    }

    /*** Test cases ***/

    @Test
    public void testClearEmptiesAllInternalCollections() throws Exception {
        // Populate the registry with a package and a resource
        StubFhirPackage pkg = new StubFhirPackage("pkgA", "1.0.0", Collections.emptyMap());
        DummyResource res = new DummyResource();
        URI uri = new URI("http://example.org/StructureDefinition/foo");
        Object info = createResourceInformation(FhirResourceType.STRUCTURE_DEFINITION, uri,
                Optional.empty(), pkg, res);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info);
        registry.resourcesByURI.put(uri, info);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info);

        // Verify collections are populated
        assertFalse(registry.packages.isEmpty());
        assertFalse(registry.resourcesByPackage.isEmpty());

        // Execute clear
        registry.clear();

        // Verify everything is empty
        assertTrue(registry.packages.isEmpty());
        assertTrue(registry.resourcesByPackage.isEmpty());
        assertTrue(registry.resourcesByURI.isEmpty());
        assertTrue(registry.resourcesByType.isEmpty());
    }

    @Test
    public void testGetResourcesByPackageAndType() throws Exception {
        StubFhirPackage pkg = new StubFhirPackage("pkgA", "1.0.0", Collections.emptyMap());
        DummyResource res1 = new DummyResource();
        DummyResource res2 = new DummyResource();
        URI uri1 = new URI("http://example.org/StructureDefinition/foo");
        URI uri2 = new URI("http://example.org/ValueSet/bar");

        Object info1 = createResourceInformation(FhirResourceType.STRUCTURE_DEFINITION, uri1,
                Optional.empty(), pkg, res1);
        Object info2 = createResourceInformation(FhirResourceType.VALUE_SET, uri2,
                Optional.empty(), pkg, res2);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info1);
        registry.resourcesByPackage.put(pkg, info2);
        registry.resourcesByURI.put(uri1, info1);
        registry.resourcesByURI.put(uri2, info2);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info1);
        registry.resourcesByType.put(FhirResourceType.VALUE_SET, info2);

        // Retrieve all resources for the package
        ImmutableList<IBaseResource> all = registry.getResources(pkg);
        assertEquals(2, all.size());
        assertThat(all, Matchers.hasItems(res1, res2));

        // Retrieve only STRUCTURE_DEFINITION resources for the package
        ImmutableList<IBaseResource> structDefs = registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, pkg);
        assertEquals(1, structDefs.size());
        assertEquals(res1, structDefs.get(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetResourcesForUnregisteredPackageThrows() {
        StubFhirPackage unknown = new StubFhirPackage("unknown", "1.0.0", Collections.emptyMap());
        registry.getResources(unknown);
    }

    @Test
    public void testGetResourcesByURIAndType() throws Exception {
        StubFhirPackage pkg = new StubFhirPackage("pkgA", "1.0.0", Collections.emptyMap());
        DummyResource res = new DummyResource();
        URI uri = new URI("http://example.org/StructureDefinition/foo");

        Object info = createResourceInformation(FhirResourceType.STRUCTURE_DEFINITION, uri,
                Optional.empty(), pkg, res);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info);
        registry.resourcesByURI.put(uri, info);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info);

        // By URI
        ImmutableList<IBaseResource> byUri = registry.getResources(uri);
        assertEquals(1, byUri.size());
        assertEquals(res, byUri.get(0));

        // By type + URI
        ImmutableList<IBaseResource> byTypeAndUri = registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, uri);
        assertEquals(1, byTypeAndUri.size());
        assertEquals(res, byTypeAndUri.get(0));
    }

    @Test
    public void testGetUniqueResourceReturnsOptionalAndHandlesAmbiguity() throws Exception {
        // Single resource case
        StubFhirPackage pkg = new StubFhirPackage("pkgA", "1.0.0", Collections.emptyMap());
        DummyResource res = new DummyResource();
        URI uri = new URI("http://example.org/StructureDefinition/foo");
        Object info = createResourceInformation(FhirResourceType.STRUCTURE_DEFINITION, uri,
                Optional.empty(), pkg, res);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info);
        registry.resourcesByURI.put(uri, info);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info);

        Optional<IBaseResource> unique = registry.getUniqueResource(uri);
        assertTrue(unique.isPresent());
        assertEquals(res, unique.get());

        // Ambiguous case – add a second resource with the same URI but a different package
        StubFhirPackage pkg2 = new StubFhirPackage("pkgB", "2.0.0", Collections.emptyMap());
        DummyResource res2 = new DummyResource();
        Object info2 = createResourceInformation(FhirResourceType.STRUCTURE_DEFINITION, uri,
                Optional.empty(), pkg2, res2);

        registry.packages.add(pkg2);
        registry.resourcesByPackage.put(pkg2, info2);
        registry.resourcesByURI.put(uri, info2);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info2);

        try {
            registry.getUniqueResource(uri);
            fail("Expected AmbiguousResourceURIException");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }

        // Ambiguous with type filter
        try {
            registry.getUniqueResource(FhirResourceType.STRUCTURE_DEFINITION, uri);
            fail("Expected AmbiguousResourceURIException with type filter");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }
    }

    @Test
    public void testGetPackageOfResourceSingleAndAmbiguous() throws Exception {
        StubFhirPackage pkg = new StubFhirPackage("pkgA", "1.0.0", Collections.emptyMap());
        DummyResource res = new DummyResource();
        URI uri = new URI("http://example.org/StructureDefinition/foo");
        Object info = createResourceInformation(FhirResourceType.STRUCTURE_DEFINITION, uri,
                Optional.empty(), pkg, res);

        registry.packages.add(pkg);
        registry.resourcesByPackage.put(pkg, info);
        registry.resourcesByURI.put(uri, info);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info);

        Optional<IFhirPackage> found = registry.getPackageOfResource(uri);
        assertTrue(found.isPresent());
        assertEquals(pkg, found.get());

        // Add a second package with same URI – now ambiguous
        StubFhirPackage pkg2 = new StubFhirPackage("pkgB", "2.0.0", Collections.emptyMap());
        DummyResource res2 = new DummyResource();
        Object info2 = createResourceInformation(FhirResourceType.STRUCTURE_DEFINITION, uri,
                Optional.empty(), pkg2, res2);

        registry.packages.add(pkg2);
        registry.resourcesByPackage.put(pkg2, info2);
        registry.resourcesByURI.put(uri, info2);
        registry.resourcesByType.put(FhirResourceType.STRUCTURE_DEFINITION, info2);

        try {
            registry.getPackageOfResource(uri);
            fail("Expected AmbiguousResourceURIException when multiple packages own same URI");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }
    }

    @Test
    public void testGetUnmetPackageDependenciesVariousScenarios() {
        // Package A depends on B version 2.0.0 (unmet)
        StubFhirPackage pkgA = new StubFhirPackage("PackageA", "1.0.0",
                Map.of("PackageB", "2.0.0"));
        // Package B is present but with a different version (1.5.0) – still unmet
        StubFhirPackage pkgB = new StubFhirPackage("PackageB", "1.5.0", Collections.emptyMap());
        // Package C depends on D version 3.1.x, and D is present with version 3.1.4 (wildcard satisfied)
        StubFhirPackage pkgC = new StubFhirPackage("PackageC", "0.9.0",
                Map.of("PackageD", "3.1.x"));
        StubFhirPackage pkgD = new StubFhirPackage("PackageD", "3.1.4", Collections.emptyMap());

        // Register packages manually (bypassing the file‑based register method)
        registry.packages.addAll(List.of(pkgA, pkgB, pkgC, pkgD));

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();

        // Expected unmet: PackageB#2.0.0 (lower‑cased name, trimmed version)
        assertEquals(1, unmet.size());
        assertEquals("packageb#2.0.0", unmet.get(0));
    }

    @Test
    public void testGetUnmetPackageDependenciesWildcardAndWhitespace() {
        // Package X depends on Y version " 1.2 .x " (whitespace should be trimmed)
        StubFhirPackage pkgX = new StubFhirPackage("X", "1.0.0",
                Map.of("Y", " 1.2 .x "));
        // Package Y present with version "1.2.5" – wildcard should match
        StubFhirPackage pkgY = new StubFhirPackage("Y", "1.2.5", Collections.emptyMap());

        registry.packages.addAll(List.of(pkgX, pkgY));

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();

        // No unmet dependencies because wildcard matches after trimming
        assertTrue(unmet.isEmpty());
    }
}
