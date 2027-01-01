package de.fhlintstone.generator.valueset;

import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.*;
import de.fhlintstone.generator.valueset.EnumConstant;
import com.google.common.collect.ImmutableList;
import org.junit.Test;
import org.junit.Before;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConstantGeneratorTest {

    /* --------------------------------------------------------------------- *
     *  Helper stub implementations                                           *
     * --------------------------------------------------------------------- */

    /** Minimal {@link IBaseResource} implementation – just a marker. */
    private static class DummyResource implements IBaseResource {}

    /** Stub {@link IConceptDefinitionComponentAccessor}. */
    private static class StubConceptDef implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final String display;

        StubConceptDef(String code, String display) {
            this.code = code;
            this.display = display;
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public Optional<String> getDisplay() { return Optional.ofNullable(display); }
        @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { return ImmutableList.of(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { return ImmutableList.of(); }
        // methods from IBackboneElementAccessor – not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub {@link IConceptReferenceComponentAccessor}. */
    private static class StubConceptRef implements IConceptReferenceComponentAccessor {
        private final String code;
        private final String display;

        StubConceptRef(String code, String display) {
            this.code = code;
            this.display = display;
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public Optional<String> getDisplay() { return Optional.ofNullable(display); }
        // methods from IBackboneElementAccessor – not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub {@link ICodeSystemAccessor}. */
    private static class StubCodeSystem implements ICodeSystemAccessor {
        private final String url;
        private final List<IConceptDefinitionComponentAccessor> concepts;

        StubCodeSystem(String url, List<IConceptDefinitionComponentAccessor> concepts) {
            this.url = url;
            this.concepts = concepts;
        }

        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
            return ImmutableList.copyOf(concepts);
        }
        // methods from IMetadataResourceAccessor – not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public ImmutableList<String> getContact() { return ImmutableList.of(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
    }

    /** Stub {@link IConceptSetComponentAccessor}. */
    private static class StubConceptSet implements IConceptSetComponentAccessor {
        private final Optional<String> system;
        private final ImmutableList<ICanonicalTypeAccessor> valueSets;
        private final ImmutableList<IConceptSetFilterComponentAccessor> filters;
        private final ImmutableList<IConceptReferenceComponentAccessor> concepts;

        StubConceptSet(Optional<String> system,
                       List<ICanonicalTypeAccessor> valueSets,
                       List<IConceptSetFilterComponentAccessor> filters,
                       List<IConceptReferenceComponentAccessor> concepts) {
            this.system = system;
            this.valueSets = ImmutableList.copyOf(valueSets);
            this.filters = ImmutableList.copyOf(filters);
            this.concepts = ImmutableList.copyOf(concepts);
        }

        @Override public Optional<String> getSystem() { return system; }
        @Override public ImmutableList<ICanonicalTypeAccessor> getValueSet() { return valueSets; }
        @Override public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() { return filters; }
        @Override public ImmutableList<IConceptReferenceComponentAccessor> getConcept() { return concepts; }
        // methods from IBackboneElementAccessor – not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub {@link IValueSetComposeComponentAccessor}. */
    private static class StubCompose implements IValueSetComposeComponentAccessor {
        private final ImmutableList<IConceptSetComponentAccessor> includes;
        private final ImmutableList<IConceptSetComponentAccessor> excludes;

        StubCompose(List<IConceptSetComponentAccessor> includes,
                    List<IConceptSetComponentAccessor> excludes) {
            this.includes = ImmutableList.copyOf(includes);
            this.excludes = ImmutableList.copyOf(excludes);
        }

        @Override public ImmutableList<IConceptSetComponentAccessor> getInclude() { return includes; }
        @Override public ImmutableList<IConceptSetComponentAccessor> getExclude() { return excludes; }
        // methods from IBackboneElementAccessor – not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub {@link IValueSetAccessor}. */
    private static class StubValueSet implements IValueSetAccessor {
        private final String url;
        private final StubCompose compose;

        StubValueSet(String url, StubCompose compose) {
            this.url = url;
            this.compose = compose;
        }

        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<IValueSetComposeComponentAccessor> getCompose() {
            return Optional.ofNullable(compose);
        }
        // methods from IMetadataResourceAccessor – not needed for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getVersion() { return Optional.empty(); }
        @Override public Optional<String> getStatus() { return Optional.empty(); }
        @Override public Optional<String> getExperimental() { return Optional.empty(); }
        @Override public Optional<String> getDate() { return Optional.empty(); }
        @Override public Optional<String> getPublisher() { return Optional.empty(); }
        @Override public ImmutableList<String> getContact() { return ImmutableList.of(); }
        @Override public Optional<String> getJurisdiction() { return Optional.empty(); }
        @Override public Optional<String> getPurpose() { return Optional.empty(); }
        @Override public Optional<String> getCopyright() { return Optional.empty(); }
    }

    /** Stub {@link IAccessorProvider}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<IBaseResource, ICodeSystemAccessor> csMap = new HashMap<>();
        private final Map<IBaseResource, IValueSetAccessor> vsMap = new HashMap<>();

        void registerCodeSystem(IBaseResource res, ICodeSystemAccessor cs) { csMap.put(res, cs); }
        void registerValueSet(IBaseResource res, IValueSetAccessor vs) { vsMap.put(res, vs); }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return null; }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) { return null; }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
            return vsMap.get(resource);
        }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) {
            return csMap.get(resource);
        }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) { return null; }
    }

    /** Stub {@link IPackageRegistry}. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();

        void addResource(String uriString, IBaseResource resource) throws URISyntaxException {
            resources.put(new URI(uriString), resource);
        }

        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) { return null; }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) {
            return Optional.ofNullable(resources.get(resourceURI));
        }
        @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) {
            return Optional.ofNullable(resources.get(resourceURI));
        }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) { return Optional.empty(); }
    }

    /** Stub {@link IFilterCalculator}. */
    private static class StubFilterCalculator implements IFilterCalculator {
        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getMatchingConcepts(
                String valueSetUrl,
                IConceptSetFilterComponentAccessor filterAccessor,
                ICodeSystemAccessor codeSystemAccessor) {
            // Return an empty list – tests that do not need filter behaviour.
            return ImmutableList.of();
        }
    }

    private ConstantGenerator generator;
    private StubPackageRegistry packageRegistry;
    private StubAccessorProvider accessorProvider;
    private StubFilterCalculator filterCalculator;

    @Before
    public void setUp() {
        packageRegistry = new StubPackageRegistry();
        accessorProvider = new StubAccessorProvider();
        filterCalculator = new StubFilterCalculator();
        generator = new ConstantGenerator(packageRegistry, accessorProvider, filterCalculator);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for private helper convertCodeToConstantName                     *
     * --------------------------------------------------------------------- */

    @Test
    public void testConvertCodeToConstantName_ReplacesHyphenAndDot_AndHandlesLeadingDigit() throws Exception {
        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod("convertCodeToConstantName", String.class);
        m.setAccessible(true);

        assertEquals("ABC_DEF", m.invoke(generator, "abc-def"));
        assertEquals("A_B_C", m.invoke(generator, "a.b.c"));
        // leading digit should be prefixed with underscore
        assertEquals("_1ABC", m.invoke(generator, "1abc"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for calculateConstantIntersections                              *
     * --------------------------------------------------------------------- */

    @Test
    public void testCalculateConstantIntersections_ReturnsOnlyMatchingOnSystemAndCode() throws Exception {
        // Build three constants: two share system+code, one is different
        EnumConstant c1 = EnumConstant.builder()
                .withConstantName("A")
                .withCode("code1")
                .withDisplay(Optional.of("d1"))
                .withSystem("http://sys")
                .build();

        EnumConstant c2 = EnumConstant.builder()
                .withConstantName("B")
                .withCode("code2")
                .withDisplay(Optional.of("d2"))
                .withSystem("http://sys")
                .build();

        EnumConstant c3 = EnumConstant.builder()
                .withConstantName("C")
                .withCode("code1")
                .withDisplay(Optional.of("d3"))
                .withSystem("http://other")
                .build();

        Set<EnumConstant> set1 = Set.of(c1, c2);
        Set<EnumConstant> set2 = Set.of(c1, c3); // only c1 matches on both system & code

        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod("calculateConstantIntersections",
                Set.class, Set.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<EnumConstant> result = (Set<EnumConstant>) m.invoke(generator, set1, set2);
        assertThat(result, containsInAnyOrder(c1));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for getDisplayForValueSetConcept                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetDisplayForValueSetConcept_UsesValueSetDisplayWhenPresent() throws Exception {
        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod(
                "getDisplayForValueSetConcept",
                IConceptReferenceComponentAccessor.class,
                List.class);
        m.setAccessible(true);

        IConceptReferenceComponentAccessor vsConcept = new StubConceptRef("codeX", "VS Display");
        List<IConceptDefinitionComponentAccessor> csConcepts = List.of(
                new StubConceptDef("codeX", "CS Display")
        );

        Optional<String> result = (Optional<String>) m.invoke(generator, vsConcept, csConcepts);
        assertTrue(result.isPresent());
        assertEquals("VS Display", result.get());
    }

    @Test
    public void testGetDisplayForValueSetConcept_FallsBackToCodeSystemWhenValueSetDisplayMissing() throws Exception {
        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod(
                "getDisplayForValueSetConcept",
                IConceptReferenceComponentAccessor.class,
                List.class);
        m.setAccessible(true);

        IConceptReferenceComponentAccessor vsConcept = new StubConceptRef("codeY", null);
        List<IConceptDefinitionComponentAccessor> csConcepts = List.of(
                new StubConceptDef("codeY", "CS Display")
        );

        Optional<String> result = (Optional<String>) m.invoke(generator, vsConcept, csConcepts);
        assertTrue(result.isPresent());
        assertEquals("CS Display", result.get());
    }

    @Test
    public void testGetDisplayForValueSetConcept_ReturnsEmptyWhenNeitherPresent() throws Exception {
        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod(
                "getDisplayForValueSetConcept",
                IConceptReferenceComponentAccessor.class,
                List.class);
        m.setAccessible(true);

        IConceptReferenceComponentAccessor vsConcept = new StubConceptRef("codeZ", null);
        List<IConceptDefinitionComponentAccessor> csConcepts = List.of(); // no matching CS concept

        Optional<String> result = (Optional<String>) m.invoke(generator, vsConcept, csConcepts);
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for findRelatedCodeSystemConceptForValueSetConcept                *
     * --------------------------------------------------------------------- */

    @Test
    public void testFindRelatedCodeSystemConceptForValueSetConcept_FindsMatchingConcept() throws Exception {
        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod(
                "findRelatedCodeSystemConceptForValueSetConcept",
                IConceptReferenceComponentAccessor.class,
                List.class);
        m.setAccessible(true);

        IConceptReferenceComponentAccessor vsConcept = new StubConceptRef("c1", null);
        List<IConceptDefinitionComponentAccessor> csConcepts = List.of(
                new StubConceptDef("c1", "display1"),
                new StubConceptDef("c2", "display2")
        );

        Optional<IConceptDefinitionComponentAccessor> result =
                (Optional<IConceptDefinitionComponentAccessor>) m.invoke(generator, vsConcept, csConcepts);
        assertTrue(result.isPresent());
        assertEquals("c1", result.get().getCode().orElseThrow());
    }

    @Test
    public void testFindRelatedCodeSystemConceptForValueSetConcept_ReturnsEmptyWhenNoMatch() throws Exception {
        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod(
                "findRelatedCodeSystemConceptForValueSetConcept",
                IConceptReferenceComponentAccessor.class,
                List.class);
        m.setAccessible(true);

        IConceptReferenceComponentAccessor vsConcept = new StubConceptRef("c3", null);
        List<IConceptDefinitionComponentAccessor> csConcepts = List.of(
                new StubConceptDef("c1", "display1")
        );

        Optional<IConceptDefinitionComponentAccessor> result =
                (Optional<IConceptDefinitionComponentAccessor>) m.invoke(generator, vsConcept, csConcepts);
        assertTrue(result.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for collectCodeSystemConstants (via generateEnumConstants)      *
     * --------------------------------------------------------------------- */

    @Test
    public void testGenerateEnumConstants_WithSimpleCodeSystemOnly_ReturnsAllCodes() throws Exception {
        // Prepare a code system with two concepts
        IConceptDefinitionComponentAccessor csConcept1 = new StubConceptDef("a.b", "Alpha");
        IConceptDefinitionComponentAccessor csConcept2 = new StubConceptDef("c-d", "Charlie");
        List<IConceptDefinitionComponentAccessor> csConcepts = List.of(csConcept1, csConcept2);
        StubCodeSystem codeSystem = new StubCodeSystem("http://example.org/cs", csConcepts);

        // Register the code system in the package registry and accessor provider
        DummyResource csResource = new DummyResource();
        packageRegistry.addResource("http://example.org/cs", csResource);
        accessorProvider.registerCodeSystem(csResource, codeSystem);

        // Create an include that only references the code system (no concepts, no filters)
        IConceptSetComponentAccessor include = new StubConceptSet(
                Optional.of("http://example.org/cs"),
                List.of(),
                List.of(),
                List.of()
        );

        StubCompose compose = new StubCompose(List.of(include), List.of());
        StubValueSet valueSet = new StubValueSet("http://example.org/vs", compose);

        // Execute
        ImmutableList<EnumConstant> result = generator.generateEnumConstants(valueSet);

        // Verify we have two constants with transformed names (dots/hyphens replaced)
        assertEquals(2, result.size());

        Set<String> names = new HashSet<>();
        for (EnumConstant ec : result) {
            names.add(ec.getConstantName());
            assertEquals("http://example.org/cs", ec.getSystem());
        }
        // Expected constant names after conversion:
        // "a.b" -> "A_B"
        // "c-d" -> "C_D"
        assertThat(names, containsInAnyOrder("A_B", "C_D"));
    }

    /* --------------------------------------------------------------------- *
     *  Tests for generateEnumConstants error handling (exclusions)           *
     * --------------------------------------------------------------------- */

    @Test
    public void testGenerateEnumConstants_ThrowsWhenExcludesPresent() {
        // Build a compose with an empty include list but a non‑empty exclude list
        IConceptSetComponentAccessor dummyExclude = new StubConceptSet(
                Optional.empty(),
                List.of(),
                List.of(),
                List.of()
        );
        StubCompose compose = new StubCompose(List.of(), List.of(dummyExclude));
        StubValueSet valueSet = new StubValueSet("http://example.org/vs2", compose);

        try {
            generator.generateEnumConstants(valueSet);
            fail("Expected GeneratorException due to unsupported exclusions");
        } catch (GeneratorException ex) {
            assertThat(ex.getMessage(),
                    containsString("The ValueSet http://example.org/vs2 uses exclusions, which are currently not supported"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for loadResource error handling (AmbiguousResourceURIException) *
     * --------------------------------------------------------------------- */

    @Test
    public void testLoadResource_ThrowsGeneratorExceptionOnAmbiguousURI() throws Exception {
        // Simulate ambiguous URI by making the package registry throw AmbiguousResourceURIException
        IPackageRegistry ambiguousRegistry = new IPackageRegistry() {
            @Override public void clear() {}
            @Override public IFhirPackage register(java.io.File packageFile) { return null; }
            @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
            @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
            @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
            @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
            @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
            @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) { return Optional.empty(); }
        };

        ConstantGenerator gen = new ConstantGenerator(ambiguousRegistry, accessorProvider, filterCalculator);

        // Use reflection to invoke the private loadResource method
        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod(
                "loadResource", String.class, String.class, FhirResourceType.class);
        m.setAccessible(true);

        try {
            m.invoke(gen, "vsUrl", "http://ambiguous.org/cs", FhirResourceType.CODE_SYSTEM);
            fail("Expected GeneratorException due to ambiguous URI");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof GeneratorException);
            assertThat(cause.getMessage(),
                    containsString("The ValueSet vsUrl references the CODE_SYSTEM http://ambiguous.org/cs which is ambiguous"));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for loadResource error handling (URISyntaxException)            *
     * --------------------------------------------------------------------- */

    @Test
    public void testLoadResource_ThrowsGeneratorExceptionOnInvalidURI() throws Exception {
        // Use a registry that returns empty for any URI (no exception)
        IPackageRegistry emptyRegistry = new IPackageRegistry() {
            @Override public void clear() {}
            @Override public IFhirPackage register(java.io.File packageFile) { return null; }
            @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
            @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
            @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
            @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
            @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) { return Optional.empty(); }
            @Override public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) { return Optional.empty(); }
            @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
            @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) { return Optional.empty(); }
        };

        ConstantGenerator gen = new ConstantGenerator(emptyRegistry, accessorProvider, filterCalculator);

        java.lang.reflect.Method m = ConstantGenerator.class.getDeclaredMethod(
                "loadResource", String.class, String.class, FhirResourceType.class);
        m.setAccessible(true);

        try {
            // Pass an invalid URI string (space in it)
            m.invoke(gen, "vsUrl", "http://invalid uri", FhirResourceType.CODE_SYSTEM);
            fail("Expected GeneratorException due to URISyntaxException");
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            assertTrue(cause instanceof GeneratorException);
            assertThat(cause.getMessage(),
                    containsString("The ValueSet vsUrl uses the invalid CODE_SYSTEM reference http://invalid uri"));
        }
    }
}
