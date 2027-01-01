package de.fhlintstone.packages;

import com.google.common.collect.Multimap;
import com.google.common.collect.MultimapBuilder;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import de.fhlintstone.fhir.IResourceUtilities;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.packages.IFhirPackage;
import de.fhlintstone.packages.PackageFileException;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class PackageRegistryTest {

    private PackageRegistry registry;
    private StubContextProvider stubContextProvider;
    private StubResourceUtilities stubResourceUtilities;

    /** Simple stub for {@link IContextProvider}. All methods that are not used in the tests throw
     *  {@link UnsupportedOperationException}. */
    private static class StubContextProvider implements IContextProvider {
        @Override public Optional<FhirVersionEnum> getFhirVersion() { throw new UnsupportedOperationException(); }
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    /** Simple stub for {@link IResourceUtilities}. Only the methods used by the tests are implemented. */
    private static class StubResourceUtilities implements IResourceUtilities {
        @Override
        public ResourceURIContents readResourceURI(IBaseResource resource) {
            // The dummy resource we create in the tests implements ResourceURIContents via a proxy.
            // The proxy will return the values we need.
            return (ResourceURIContents) java.lang.reflect.Proxy.newProxyInstance(
                    ResourceURIContents.class.getClassLoader(),
                    new Class[]{ResourceURIContents.class},
                    (proxy, method, args) -> {
                        if ("uri".equals(method.getName())) {
                            return Optional.of((URI) args[0]); // first argument is the URI we passed in the proxy
                        } else if ("version".equals(method.getName())) {
                            return Optional.empty();
                        }
                        throw new UnsupportedOperationException();
                    });
        }

        @Override public ResourceURIContents parseResourceURI(String resourceURL) { throw new UnsupportedOperationException(); }
        @Override public Optional<String> readResourceURL(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public URI determineURIFromTypeCode(String typeCode) { throw new UnsupportedOperationException(); }
    }

    /** Minimal implementation of {@link IFhirPackage}. Only the methods required by the
     *  {@link PackageRegistry} are provided. */
    private static class DummyFhirPackage implements IFhirPackage {
        private final File sourceFile;
        private final String name;
        private final String version;
        private final Optional<URL> canonicalURL;
        private final ImmutableMap<String, String> dependencies;

        DummyFhirPackage(String name, String version, Map<String, String> deps) {
            this.sourceFile = new File(name + ".tgz"); // dummy file, never accessed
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

        // methods from IFhirPackageBase (not used in the tests) can be left unimplemented
        @Override public String toString() { return "DummyFhirPackage[" + name + "#" + version + "]"; }
    }

    /** Helper to create a dummy {@link IBaseResource} using a dynamic proxy. */
    private static IBaseResource createDummyResource() {
        return (IBaseResource) java.lang.reflect.Proxy.newProxyInstance(
                IBaseResource.class.getClassLoader(),
                new Class[]{IBaseResource.class},
                (proxy, method, args) -> {
                    // No behaviour needed for the tests – just return defaults or null.
                    if (method.getReturnType().isPrimitive()) {
                        if (method.getReturnType() == boolean.class) return false;
                        if (method.getReturnType() == int.class) return 0;
                        if (method.getReturnType() == long.class) return 0L;
                        if (method.getReturnType() == double.class) return 0.0;
                    }
                    return null;
                });
    }

    /** Reflection helper to obtain the private {@code ResourceInformation} record class. */
    private static Class<?> getResourceInformationClass() throws ClassNotFoundException {
        return Class.forName("de.fhlintstone.packages.PackageRegistry$ResourceInformation");
    }

    /** Adds a {@code ResourceInformation} entry into the registry's private multimaps. */
    private void addResourceInformation(IFhirPackage pkg, FhirResourceType type, URI uri, IBaseResource resource) throws Exception {
        Class<?> riClass = getResourceInformationClass();
        Constructor<?> ctor = riClass.getDeclaredConstructor(FhirResourceType.class, URI.class, Optional.class, IFhirPackage.class, IBaseResource.class);
        ctor.setAccessible(true);
        Object riInstance = ctor.newInstance(type, uri, Optional.empty(), pkg, resource);

        // Insert into the three multimaps
        Field byPackageField = PackageRegistry.class.getDeclaredField("resourcesByPackage");
        Field byURIField = PackageRegistry.class.getDeclaredField("resourcesByURI");
        Field byTypeField = PackageRegistry.class.getDeclaredField("resourcesByType");
        byPackageField.setAccessible(true);
        byURIField.setAccessible(true);
        byTypeField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Multimap<IFhirPackage, Object> byPackage = (Multimap<IFhirPackage, Object>) byPackageField.get(registry);
        @SuppressWarnings("unchecked")
        Multimap<URI, Object> byURI = (Multimap<URI, Object>) byURIField.get(registry);
        @SuppressWarnings("unchecked")
        Multimap<FhirResourceType, Object> byType = (Multimap<FhirResourceType, Object>) byTypeField.get(registry);

        byPackage.put(pkg, riInstance);
        byURI.put(uri, riInstance);
        byType.put(type, riInstance);
    }

    @Before
    public void setUp() throws Exception {
        stubContextProvider = new StubContextProvider();
        stubResourceUtilities = new StubResourceUtilities();
        registry = new PackageRegistry(stubContextProvider, stubResourceUtilities);
    }

    @Test
    public void testClearEmptiesAllCollections() throws Exception {
        // populate packages collection
        DummyFhirPackage pkg = new DummyFhirPackage("testpkg", "1.0.0", Collections.emptyMap());
        registry.packages.add(pkg);

        // populate a multimap entry via reflection
        addResourceInformation(pkg, FhirResourceType.STRUCTURE_DEFINITION,
                new URI("http://example.org/StructureDefinition/One"), createDummyResource());

        // ensure collections are non‑empty
        assertFalse(registry.packages.isEmpty());

        Field byPackageField = PackageRegistry.class.getDeclaredField("resourcesByPackage");
        byPackageField.setAccessible(true);
        Multimap<?, ?> byPackage = (Multimap<?, ?>) byPackageField.get(registry);
        assertFalse(byPackage.isEmpty());

        // invoke clear
        registry.clear();

        // verify everything is empty
        assertTrue(registry.packages.isEmpty());
        assertTrue(byPackage.isEmpty());

        Field byURIField = PackageRegistry.class.getDeclaredField("resourcesByURI");
        Field byTypeField = PackageRegistry.class.getDeclaredField("resourcesByType");
        byURIField.setAccessible(true);
        byTypeField.setAccessible(true);
        assertTrue(((Multimap<?, ?>) byURIField.get(registry)).isEmpty());
        assertTrue(((Multimap<?, ?>) byTypeField.get(registry)).isEmpty());
    }

    @Test
    public void testGetUnmetPackageDependencies_NoUnmet() {
        DummyFhirPackage pkgA = new DummyFhirPackage("a", "1.0.0", Map.of("b", "2.0.0"));
        DummyFhirPackage pkgB = new DummyFhirPackage("b", "2.0.0", Collections.emptyMap());

        registry.packages.add(pkgA);
        registry.packages.add(pkgB);

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();
        assertTrue(unmet.isEmpty());
    }

    @Test
    public void testGetUnmetPackageDependencies_WithUnmetAndWhitespace() {
        DummyFhirPackage pkgX = new DummyFhirPackage("x", " 1.2.3 ", Map.of("y", " 1.2.x "));
        // note: package "y" is missing – should be reported
        registry.packages.add(pkgX);

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();
        assertEquals(1, unmet.size());
        assertEquals("y#1.2.x", unmet.get(0));
    }

    @Test
    public void testGetUnmetPackageDependencies_WildcardSatisfied() {
        DummyFhirPackage pkgY = new DummyFhirPackage("y", "1.2.3", Map.of("y", "1.2.x"));
        registry.packages.add(pkgY);

        ImmutableList<String> unmet = registry.getUnmetPackageDependencies();
        assertTrue(unmet.isEmpty());
    }

    @Test
    public void testGetResourcesByPackageAndType() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("myPkg", "1.0.0", Collections.emptyMap());
        registry.packages.add(pkg);

        IBaseResource sdRes = createDummyResource();
        IBaseResource csRes = createDummyResource();

        URI sdUri = new URI("http://example.org/StructureDefinition/One");
        URI csUri = new URI("http://example.org/CapabilityStatement/One");

        addResourceInformation(pkg, FhirResourceType.STRUCTURE_DEFINITION, sdUri, sdRes);
        addResourceInformation(pkg, FhirResourceType.CAPABILITY_STATEMENT, csUri, csRes);

        // get all resources for the package
        ImmutableList<IBaseResource> all = registry.getResources(pkg);
        assertEquals(2, all.size());
        assertThat(all, Matchers.hasItems(sdRes, csRes));

        // filter by type
        ImmutableList<IBaseResource> sdOnly = registry.getResources(FhirResourceType.STRUCTURE_DEFINITION, pkg);
        assertEquals(1, sdOnly.size());
        assertSame(sdRes, sdOnly.get(0));
    }

    @Test
    public void testGetResourcesByURIAndType() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("p", "1.0.0", Collections.emptyMap());
        registry.packages.add(pkg);

        IBaseResource res1 = createDummyResource();
        IBaseResource res2 = createDummyResource();

        URI commonUri = new URI("http://example.org/ValueSet/common");

        addResourceInformation(pkg, FhirResourceType.VALUE_SET, commonUri, res1);
        addResourceInformation(pkg, FhirResourceType.CONCEPT_MAP, commonUri, res2);

        // retrieve by URI (no type filter)
        ImmutableList<IBaseResource> byUri = registry.getResources(commonUri);
        assertEquals(2, byUri.size());
        assertThat(byUri, Matchers.hasItems(res1, res2));

        // retrieve by URI + type
        ImmutableList<IBaseResource> vsOnly = registry.getResources(FhirResourceType.VALUE_SET, commonUri);
        assertEquals(1, vsOnly.size());
        assertSame(res1, vsOnly.get(0));
    }

    @Test
    public void testGetUniqueResource_SingleAndAmbiguous() throws Exception {
        DummyFhirPackage pkg1 = new DummyFhirPackage("p1", "1.0.0", Collections.emptyMap());
        DummyFhirPackage pkg2 = new DummyFhirPackage("p2", "1.0.0", Collections.emptyMap());
        registry.packages.add(pkg1);
        registry.packages.add(pkg2);

        IBaseResource resA = createDummyResource();
        IBaseResource resB = createDummyResource();

        URI uri = new URI("http://example.org/StructureDefinition/A");

        // single entry
        addResourceInformation(pkg1, FhirResourceType.STRUCTURE_DEFINITION, uri, resA);
        Optional<IBaseResource> unique = registry.getUniqueResource(uri);
        assertTrue(unique.isPresent());
        assertSame(resA, unique.get());

        // add a second entry with same URI -> ambiguous
        addResourceInformation(pkg2, FhirResourceType.STRUCTURE_DEFINITION, uri, resB);
        try {
            registry.getUniqueResource(uri);
            fail("Expected AmbiguousResourceURIException");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }
    }

    @Test
    public void testGetUniqueResource_WithTypeFilter() throws Exception {
        DummyFhirPackage pkg = new DummyFhirPackage("p", "1.0.0", Collections.emptyMap());
        registry.packages.add(pkg);

        IBaseResource vsRes = createDummyResource();
        URI uri = new URI("http://example.org/ValueSet/vs");

        addResourceInformation(pkg, FhirResourceType.VALUE_SET, uri, vsRes);

        Optional<IBaseResource> unique = registry.getUniqueResource(FhirResourceType.VALUE_SET, uri);
        assertTrue(unique.isPresent());
        assertSame(vsRes, unique.get());

        // request with wrong type -> empty
        Optional<IBaseResource> notFound = registry.getUniqueResource(FhirResourceType.CONCEPT_MAP, uri);
        assertFalse(notFound.isPresent());
    }

    @Test
    public void testGetPackageOfResource_SingleAndAmbiguous() throws Exception {
        DummyFhirPackage pkgA = new DummyFhirPackage("pkgA", "1.0.0", Collections.emptyMap());
        DummyFhirPackage pkgB = new DummyFhirPackage("pkgB", "1.0.0", Collections.emptyMap());
        registry.packages.add(pkgA);
        registry.packages.add(pkgB);

        IBaseResource res = createDummyResource();
        URI uri = new URI("http://example.org/StructureDefinition/OnlyOne");

        addResourceInformation(pkgA, FhirResourceType.STRUCTURE_DEFINITION, uri, res);

        Optional<IFhirPackage> result = registry.getPackageOfResource(uri);
        assertTrue(result.isPresent());
        assertEquals(pkgA, result.get());

        // make it ambiguous
        addResourceInformation(pkgB, FhirResourceType.STRUCTURE_DEFINITION, uri, res);
        try {
            registry.getPackageOfResource(uri);
            fail("Expected AmbiguousResourceURIException");
        } catch (AmbiguousResourceURIException e) {
            assertEquals(uri, e.getURI());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetResourcesForUnregisteredPackageThrows() {
        DummyFhirPackage notRegistered = new DummyFhirPackage("notReg", "1.0.0", Collections.emptyMap());
        registry.getResources(notRegistered);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetResourcesByTypeForUnregisteredPackageThrows() {
        DummyFhirPackage notRegistered = new DummyFhirPackage("notReg", "1.0.0", Collections.emptyMap());
        registry.getResources(FhirResourceType.VALUE_SET, notRegistered);
    }
}
