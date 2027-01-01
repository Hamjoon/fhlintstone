package de.fhlintstone.packages;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class PackageRegistryTest {

    private PackageRegistry registry;
    private IContextProvider dummyContext;
    private IResourceUtilities dummyResourceUtil;

    @Before
    public void setUp() {
        // Minimal stubs – the tests never invoke parsing logic, so returning null / empty is fine.
        dummyContext = org.mockito.Mockito.mock(IContextProvider.class);
        dummyResourceUtil = org.mockito.Mockito.mock(IResourceUtilities.class);
        registry = new PackageRegistry(dummyContext, dummyResourceUtil);
    }

    /** Helper to obtain the private *packages* collection via reflection. */
    @SuppressWarnings("unchecked")
    private Collection<IFhirPackage> getPackagesCollection() throws Exception {
        Field f = PackageRegistry.class.getDeclaredField("packages");
        f.setAccessible(true);
        return (Collection<IFhirPackage>) f.get(registry);
    }

    /** Helper to obtain a private Multimap field via reflection. */
    @SuppressWarnings("unchecked")
    private <K, V> Multimap<K, V> getMultimap(String fieldName) throws Exception {
        Field f = PackageRegistry.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (Multimap<K, V>) f.get(registry);
    }

    /** Simple concrete implementation of IFhirPackage used in the tests. */
    private static class DummyFhirPackage implements IFhirPackage {
        private final String name;
        private final String version;
        private final ImmutableMap<String, String> dependencies;
        private final File sourceFile;

        DummyFhirPackage(String name, String version, Map<String, String> deps) {
            this.name = name;
            this.version = version;
            this.dependencies = ImmutableMap.copyOf(deps);
            this.sourceFile = new File(name + ".tgz");
        }

        @Override public File getSourceFile() { return sourceFile; }
        @Override public String getName() { return name; }
        @Override public String getVersion() { return version; }
        @Override public Optional<URL> getCanonicalURL() { return Optional.empty(); }
        @Override public ImmutableMap<String, String> getDependencies() { return dependencies; }

        // IFhirPackageBase methods are not used by the tests – provide simple defaults.
        @Override public String toString() { return "DummyFhirPackage{" + name + "}"; }
    }

    /** Creates a ResourceInformation instance via reflection (the record is private). */
    private Object createResourceInfo(FhirResourceType type,
                                      URI uri,
                                      Optional<String> version,
                                      IFhirPackage pkg,
                                      IBaseResource resource) throws Exception {
        Class<?> riClass = Class.forName("de.fhlintstone.packages.PackageRegistry$ResourceInformation");
        Constructor<?> ctor = riClass.getDeclaredConstructor(FhirResourceType.class, URI.class,
                Optional.class, IFhirPackage.class, IBaseResource.class);
        ctor.setAccessible(true);
        return ctor.newInstance(type, uri, version, pkg, resource);
    }

    /** ----------------------------------------------------------------------
     *  1. clear() – after clearing the registry a request for resources must fail.
     * ---------------------------------------------------------------------- */
    @Test
    public void clear_RemovesAllRegisteredData() throws Exception {
        // Register a dummy package *manually* (the public register(File) method is not exercised here).
        DummyFhirPackage pkg = new DummyFhirPackage("testpkg", "1.0.0", Collections.emptyMap());
        getPackagesCollection().add(pkg);

        // Verify that a call to getResources now succeeds.
        IBaseResource dummyRes = org.mockito.Mockito.mock(IBaseResource.class);
        Object info = createResourceInfo(FhirResourceType.STRUCTURE_DEFINITION,
                new URI("http://example.org/StructureDefinition/foo"),
                Optional.empty(),
                pkg,
                dummyRes);
        getMultimap("resourcesByPackage").put(pkg, info);
        getMultimap("resourcesByURI").put(new URI("http://example.org/StructureDefinition/foo"), info);
        getMultimap("resourcesByType").put(FhirResourceType.STRUCTURE_DEFINITION, info);

        // Sanity check – list contains the resource.
        assertThat(registry.getResources(pkg), hasSize(1));

        // Now clear and verify that the same call now throws IllegalArgumentException.
        registry.clear();

        try {
            registry.getResources(pkg);
            fail("Expected IllegalArgumentException after clear()");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("has not been registered"));
        }
    }

    /** ----------------------------------------------------------------------
     *  2. getResources(IFhirPackage) – unregistered package throws.
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void getResources_UnregisteredPackage_Throws() {
        DummyFhirPackage unknown = new DummyFhirPackage("unknown", "1.0.0", Collections.emptyMap());
        registry.getResources(unknown);
    }

    /** ----------------------------------------------------------------------
     *  3. getResources(URI) – returns empty list when no resource matches.
     * ---------------------------------------------------------------------- */
    @Test
    public void getResources_ByURI_EmptyWhenNotPresent() throws Exception {
        URI uri = new URI("http://nonexistent.org/Resource");
        assertThat(registry.getResources(uri), is(empty()));
    }

    /** ----------------------------------------------------------------------
     *  4. getResources(FhirResourceType, URI) – empty when no match.
     * ---------------------------------------------------------------------- */
    @Test
    public void getResources_ByTypeAndURI_EmptyWhenNotPresent() throws Exception {
        URI uri = new URI("http://nonexistent.org/Resource");
        assertThat(registry.getResources(FhirResourceType.CODE_SYSTEM, uri), is(empty()));
    }

    /** ----------------------------------------------------------------------
     *  5. getUniqueResource(URI) – empty Optional when not present.
     * ---------------------------------------------------------------------- */
    @Test
    public void getUniqueResource_NoMatch_ReturnsEmpty() throws Exception {
        URI uri = new URI("http://nowhere.org/Resource");
        Optional<IBaseResource> result = registry.getUniqueResource(uri);
        assertFalse(result.isPresent());
    }

    /** ----------------------------------------------------------------------
     *  6. getUniqueResource(URI) – ambiguous URI throws AmbiguousResourceURIException.
     * ---------------------------------------------------------------------- */
    @Test
    public void getUniqueResource_Ambiguous_Throws() throws Exception {
        // Two different packages containing a resource with the same URI.
        DummyFhirPackage pkg1 = new DummyFhirPackage("pkg1", "1.0.0", Collections.emptyMap());
        DummyFhirPackage pkg2 = new DummyFhirPackage("pkg2", "1.0.0", Collections.emptyMap());
        getPackagesCollection().addAll(Arrays.asList(pkg1, pkg2));

        URI sharedUri = new URI("http://example.org/StructureDefinition/shared");

        IBaseResource res1 = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource res2 = org.mockito.Mockito.mock(IBaseResource.class);

        Object info1 = createResourceInfo(FhirResourceType.STRUCTURE_DEFINITION, sharedUri,
                Optional.empty(), pkg1, res1);
        Object info2 = createResourceInfo(FhirResourceType.STRUCTURE_DEFINITION, sharedUri,
                Optional.empty(), pkg2, res2);

        getMultimap("resourcesByURI").put(sharedUri, info1);
        getMultimap("resourcesByURI").put(sharedUri, info2);

        try {
            registry.getUniqueResource(sharedUri);
            fail("Expected AmbiguousResourceURIException");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(sharedUri, e.getURI());
        }
    }

    /** ----------------------------------------------------------------------
     *  7. getUniqueResource(FhirResourceType, URI) – ambiguous when more than one
     *     resource of the same type shares the URI.
     * ---------------------------------------------------------------------- */
    @Test
    public void getUniqueResourceByType_Ambiguous_Throws() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("pkg", "1.0.0", Collections.emptyMap());
        getPackagesCollection().add(pkg);

        URI uri = new URI("http://example.org/ValueSet/dup");

        IBaseResource resA = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource resB = org.mockito.Mockito.mock(IBaseResource.class);

        Object infoA = createResourceInfo(FhirResourceType.VALUE_SET, uri,
                Optional.empty(), pkg, resA);
        Object infoB = createResourceInfo(FhirResourceType.VALUE_SET, uri,
                Optional.empty(), pkg, resB);

        getMultimap("resourcesByURI").put(uri, infoA);
        getMultimap("resourcesByURI").put(uri, infoB);

        try {
            registry.getUniqueResource(FhirResourceType.VALUE_SET, uri);
            fail("Expected AmbiguousResourceURIException");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }
    }

    /** ----------------------------------------------------------------------
     *  8. getResources(IFhirPackage) – returns the resources that belong to the package.
     * ---------------------------------------------------------------------- */
    @Test
    public void getResources_ByPackage_ReturnsCorrectResources() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("myPkg", "1.2.3", Collections.emptyMap());
        getPackagesCollection().add(pkg);

        IBaseResource res = org.mockito.Mockito.mock(IBaseResource.class);
        URI uri = new URI("http://example.org/StructureDefinition/one");
        Object info = createResourceInfo(FhirResourceType.STRUCTURE_DEFINITION, uri,
                Optional.empty(), pkg, res);

        getMultimap("resourcesByPackage").put(pkg, info);
        getMultimap("resourcesByURI").put(uri, info);
        getMultimap("resourcesByType").put(FhirResourceType.STRUCTURE_DEFINITION, info);

        List<IBaseResource> result = registry.getResources(pkg);
        assertThat(result, contains(res));
    }

    /** ----------------------------------------------------------------------
     *  9. getResources(FhirResourceType, IFhirPackage) – filters by type.
     * ---------------------------------------------------------------------- */
    @Test
    public void getResources_ByTypeAndPackage_FiltersCorrectly() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("filterPkg", "2.0.0", Collections.emptyMap());
        getPackagesCollection().add(pkg);

        IBaseResource sdRes = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource csRes = org.mockito.Mockito.mock(IBaseResource.class);
        URI sdUri = new URI("http://example.org/StructureDefinition/sd");
        URI csUri = new URI("http://example.org/CodeSystem/cs");

        Object sdInfo = createResourceInfo(FhirResourceType.STRUCTURE_DEFINITION, sdUri,
                Optional.empty(), pkg, sdRes);
        Object csInfo = createResourceInfo(FhirResourceType.CODE_SYSTEM, csUri,
                Optional.empty(), pkg, csRes);

        getMultimap("resourcesByPackage").put(pkg, sdInfo);
        getMultimap("resourcesByPackage").put(pkg, csInfo);
        getMultimap("resourcesByURI").put(sdUri, sdInfo);
        getMultimap("resourcesByURI").put(csUri, csInfo);
        getMultimap("resourcesByType").put(FhirResourceType.STRUCTURE_DEFINITION, sdInfo);
        getMultimap("resourcesByType").put(FhirResourceType.CODE_SYSTEM, csInfo);

        List<IBaseResource> sdOnly = registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, pkg);
        assertThat(sdOnly, contains(sdRes));

        List<IBaseResource> csOnly = registry.getResources(FhirResourceType.CODE_SYSTEM, pkg);
        assertThat(csOnly, contains(csRes));
    }

    /** ----------------------------------------------------------------------
     * 10. getUnmetPackageDependencies – detects missing or mismatched dependencies.
     * ---------------------------------------------------------------------- */
    @Test
    public void getUnmetPackageDependencies_DetectsUnmet() throws Exception {
        // Package A depends on B version 2.0.0 (which is not present)
        Map<String, String> depsA = Map.of("pkgB", "2.0.0");
        DummyFhirPackage pkgA = new DummyFhirPackage("pkgA", "1.0.0", depsA);

        // Package B is present but with a different version
        DummyFhirPackage pkgB = new DummyFhirPackage("pkgB", "1.5.0", Collections.emptyMap());

        // Package C depends on C version "1.2.x" – wildcard should match the actual version.
        Map<String, String> depsC = Map.of("pkgC", "1.2.x");
        DummyFhirPackage pkgC = new DummyFhirPackage("pkgC", "1.2.3", depsC);

        // Add them to the registry's internal collection.
        Collection<IFhirPackage> pkgs = getPackagesCollection();
        pkgs.addAll(Arrays.asList(pkgA, pkgB, pkgC));

        // Execute the method under test.
        List<String> unmet = registry.getUnmetPackageDependencies();

        // Expectations:
        // - pkgA's dependency on pkgB#2.0.0 is unmet.
        // - pkgC's dependency should be considered met (wildcard matches).
        assertThat(unmet, containsInAnyOrder("pkgb#2.0.0"));
    }

    /** ----------------------------------------------------------------------
     * 11. getPackageOfResource – returns the unique package that owns a resource.
     * ---------------------------------------------------------------------- */
    @Test
    public void getPackageOfResource_Unique_ReturnsPackage() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("ownerPkg", "3.0.0", Collections.emptyMap());
        getPackagesCollection().add(pkg);

        URI uri = new URI("http://example.org/CapabilityStatement/onlyOne");
        IBaseResource res = org.mockito.Mockito.mock(IBaseResource.class);
        Object info = createResourceInfo(FhirResourceType.CAPABILITY_STATEMENT, uri,
                Optional.empty(), pkg, res);

        getMultimap("resourcesByURI").put(uri, info);

        Optional<IFhirPackage> result = registry.getPackageOfResource(uri);
        assertTrue(result.isPresent());
        assertEquals(pkg, result.get());
    }

    /** ----------------------------------------------------------------------
     * 12. getPackageOfResource – ambiguous URI throws AmbiguousResourceURIException.
     * ---------------------------------------------------------------------- */
    @Test
    public void getPackageOfResource_Ambiguous_Throws() throws Exception {
        DummyFhirPackage pkg1 = new DummyFhirPackage("pkg1", "1.0.0", Collections.emptyMap());
        DummyFhirPackage pkg2 = new DummyFhirPackage("pkg2", "1.0.0", Collections.emptyMap());
        getPackagesCollection().addAll(Arrays.asList(pkg1, pkg2));

        URI uri = new URI("http://example.org/OperationDefinition/shared");
        IBaseResource res1 = org.mockito.Mockito.mock(IBaseResource.class);
        IBaseResource res2 = org.mockito.Mockito.mock(IBaseResource.class);

        Object info1 = createResourceInfo(FhirResourceType.OPERATION_DEFINITION, uri,
                Optional.empty(), pkg1, res1);
        Object info2 = createResourceInfo(FhirResourceType.OPERATION_DEFINITION, uri,
                Optional.empty(), pkg2, res2);

        getMultimap("resourcesByURI").put(uri, info1);
        getMultimap("resourcesByURI").put(uri, info2);

        try {
            registry.getPackageOfResource(uri);
            fail("Expected AmbiguousResourceURIException");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }
    }
}
