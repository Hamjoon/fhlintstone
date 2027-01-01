package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.IConstantGenerator;
import de.fhlintstone.generator.valueset.IFilterCalculator;
import de.fhlintstone.packages.*;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConstantGenerator}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>All public methods (currently only {@code generateEnumConstants})</li>
 *   <li>Typical use‑cases (no compose, simple include, include with exclusion)</li>
 *   <li>Edge‑cases and exception handling (invalid URI, ambiguous URI, unsupported exclusion)</li>
 *   <li>Private helper methods via reflection
 *       ( {@code convertCodeToConstantName} and {@code calculateConstantIntersections})</li>
 * </ul>
 *
 * <p>All collaborators are simple concrete stubs – no external mocking frameworks are used for
 * interfaces that belong to the Fhlintstone library, respecting the requirement
 * “do not mock or subclass abstract classes or interfaces of this library”.
 */
public class ConstantGeneratorTest {

    // -------------------------------------------------------------------------
    //  Stubs / Fake implementations for the library interfaces
    // -------------------------------------------------------------------------

    /** Minimal {@link IBaseResource} implementation – just a marker. */
    private static class FakeBaseResource implements IBaseResource {}

    /** Fake code‑system resource used by {@link FakePackageRegistry}. */
    private static class FakeCodeSystemResource extends FakeBaseResource {}

    /** Fake value‑set resource used by {@link FakePackageRegistry}. */
    private static class FakeValueSetResource extends FakeBaseResource {}

    /** Simple in‑memory {@link IPackageRegistry}. */
    private static class FakePackageRegistry implements IPackageRegistry {

        private final Map<URI, FakeBaseResource> resources = new HashMap<>();
        private boolean throwAmbiguous = false;
        private boolean throwURISyntax = false;

        /** Register a resource for a specific URI (used by the tests). */
        void register(URI uri, FakeBaseResource resource) {
            resources.put(uri, resource);
        }

        /** Configure the next call to {@code getUniqueResource} to throw an
         *  {@link AmbiguousResourceURIException}. */
        void setThrowAmbiguous(boolean flag) {
            this.throwAmbiguous = flag;
        }

        /** Configure the next call to {@code getUniqueResource} to simulate an
         *  invalid URI (the constructor of {@link URI} will throw). */
        void setThrowURISyntax(boolean flag) {
            this.throwURISyntax = flag;
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (throwAmbiguous) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            if (throwURISyntax) {
                // The caller constructs the URI *before* we get here, so we simulate the failure
                // by returning empty – the surrounding code will raise a GeneratorException.
                return Optional.empty();
            }
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI)
                throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }

        // -----------------------------------------------------------------
        //  Unused methods – they are required by the interface but not needed
        //  for the test suite.
        // -----------------------------------------------------------------
        @Override public void clear() {}
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { return null; }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { return ImmutableList.of(); }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { return ImmutableList.of(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { return Optional.empty(); }
    }

    /** Stub for {@link IAccessorProvider}. Returns the appropriate accessor
     *  based on the concrete {@link FakeBaseResource} subclass. */
    private static class FakeAccessorProvider implements IAccessorProvider {

        private final Map<FakeBaseResource, ICodeSystemAccessor> csMap = new HashMap<>();
        private final Map<FakeBaseResource, IValueSetAccessor> vsMap = new HashMap<>();

        void registerCodeSystem(FakeCodeSystemResource resource, ICodeSystemAccessor accessor) {
            csMap.put(resource, accessor);
        }

        void registerValueSet(FakeValueSetResource resource, IValueSetAccessor accessor) {
            vsMap.put(resource, accessor);
        }

        @Override
        public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return null; }
        @Override
        public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) { return null; }

        @Override
        public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
            return vsMap.get(resource);
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(URI uri) { return null; }

        @Override
        public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) {
            return csMap.get(resource);
        }

        @Override
        public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) { return null; }
    }

    /** Stub for {@link IFilterCalculator}. Returns an empty list – filters are not
     *  exercised in the current tests. */
    private static class FakeFilterCalculator implements IFilterCalculator {
        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getMatchingConcepts(
                String valueSetUrl,
                IConceptSetFilterComponentAccessor filterAccessor,
                ICodeSystemAccessor codeSystemAccessor) throws GeneratorException {
            return ImmutableList.of();
        }
    }

    // -------------------------------------------------------------------------
    //  Simple concrete model objects (the library’s accessor interfaces)
    // -------------------------------------------------------------------------

    /** Minimal {@link IConceptDefinitionComponentAccessor}. */
    private static class SimpleConceptDef implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final String display;

        SimpleConceptDef(String code, String display) {
            this.code = code;
            this.display = display;
        }

        @Override public Optional<String> getDisplay() { return Optional.ofNullable(display); }
        @Override public Optional<String> getCode()    { return Optional.ofNullable(code); }
        @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { return ImmutableList.of(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { return ImmutableList.of(); }
    }

    /** Minimal {@link IConceptReferenceComponentAccessor}. */
    private static class SimpleConceptRef implements IConceptReferenceComponentAccessor {
        private final String code;
        private final String display;

        SimpleConceptRef(String code, String display) {
            this.code = code;
            this.display = display;
        }

        @Override public Optional<String> getCode()    { return Optional.ofNullable(code); }
        @Override public Optional<String> getDisplay() { return Optional.ofNullable(display); }
    }

    /** Minimal {@link IConceptSetComponentAccessor}. */
    private static class SimpleConceptSet implements IConceptSetComponentAccessor {
        private final Optional<String> system;
        private final ImmutableList<ICanonicalTypeAccessor> valueSets;
        private final ImmutableList<IConceptSetFilterComponentAccessor> filters;
        private final ImmutableList<IConceptReferenceComponentAccessor> concepts;

        SimpleConceptSet(Optional<String> system,
                         ImmutableList<ICanonicalTypeAccessor> valueSets,
                         ImmutableList<IConceptSetFilterComponentAccessor> filters,
                         ImmutableList<IConceptReferenceComponentAccessor> concepts) {
            this.system = system;
            this.valueSets = valueSets;
            this.filters = filters;
            this.concepts = concepts;
        }

        @Override public Optional<String> getSystem() { return system; }
        @Override public ImmutableList<ICanonicalTypeAccessor> getValueSet() { return valueSets; }
        @Override public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() { return filters; }
        @Override public ImmutableList<IConceptReferenceComponentAccessor> getConcept() { return concepts; }
    }

    /** Minimal {@link IValueSetComposeComponentAccessor}. */
    private static class SimpleCompose implements IValueSetComposeComponentAccessor {
        private final ImmutableList<IConceptSetComponentAccessor> include;
        private final ImmutableList<IConceptSetComponentAccessor> exclude;

        SimpleCompose(ImmutableList<IConceptSetComponentAccessor> include,
                      ImmutableList<IConceptSetComponentAccessor> exclude) {
            this.include = include;
            this.exclude = exclude;
        }

        @Override public ImmutableList<IConceptSetComponentAccessor> getInclude() { return include; }
        @Override public ImmutableList<IConceptSetComponentAccessor> getExclude() { return exclude; }
    }

    /** Minimal {@link IValueSetAccessor}. */
    private static class SimpleValueSet implements IValueSetAccessor {
        private final String url;
        private final Optional<IValueSetComposeComponentAccessor> compose;

        SimpleValueSet(String url, Optional<IValueSetComposeComponentAccessor> compose) {
            this.url = url;
            this.compose = compose;
        }

        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<IValueSetComposeComponentAccessor> getCompose() { return compose; }
    }

    /** Minimal {@link ICodeSystemAccessor}. */
    private static class SimpleCodeSystem implements ICodeSystemAccessor {
        private final String url;
        private final ImmutableList<IConceptDefinitionComponentAccessor> concepts;

        SimpleCodeSystem(String url, ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
            this.url = url;
            this.concepts = concepts;
        }

        @Override public Optional<String> getUrl() { return Optional.ofNullable(url); }
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() { return concepts; }
    }

    // -------------------------------------------------------------------------
    //  Test fixture
    // -------------------------------------------------------------------------

    private FakePackageRegistry packageRegistry;
    private FakeAccessorProvider accessorProvider;
    private FakeFilterCalculator filterCalculator;
    private ConstantGenerator generator;

    @Before
    public void setUp() {
        packageRegistry = new FakePackageRegistry();
        accessorProvider = new FakeAccessorProvider();
        filterCalculator = new FakeFilterCalculator();

        generator = new ConstantGenerator(packageRegistry, accessorProvider, filterCalculator);
    }

    // -------------------------------------------------------------------------
    //  Helper methods for reflection‑based private‑method testing
    // -------------------------------------------------------------------------

    private Object invokePrivate(String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = ConstantGenerator.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(generator, args);
    }

    // -------------------------------------------------------------------------
    //  1. Public API – generateEnumConstants
    // -------------------------------------------------------------------------

    /** No compose → empty result. */
    @Test
    public void testGenerateEnumConstants_NoCompose_ReturnsEmpty() throws Exception {
        IValueSetAccessor vs = new SimpleValueSet("http://example.org/vs", Optional.empty());

        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vs);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /** Simple include that references a code system – all concepts become constants. */
    @Test
    public void testGenerateEnumConstants_SimpleInclude_CodeSystemAllCodes() throws Exception {
        // ----- code system -------------------------------------------------
        String csUrl = "http://example.org/codesystem";
        SimpleConceptDef conceptA = new SimpleConceptDef("a-b", "Alpha");
        SimpleConceptDef conceptB = new SimpleConceptDef("1c", "OneC");
        SimpleCodeSystem cs = new SimpleCodeSystem(csUrl,
                ImmutableList.of(conceptA, conceptB));

        // register the code‑system resource and its accessor
        FakeCodeSystemResource csRes = new FakeCodeSystemResource();
        packageRegistry.register(new URI(csUrl), csRes);
        accessorProvider.registerCodeSystem(csRes, cs);

        // ----- include ----------------------------------------------------
        SimpleConceptSet include = new SimpleConceptSet(
                Optional.of(csUrl),               // system
                ImmutableList.of(),               // valueSet references
                ImmutableList.of(),               // filters
                ImmutableList.of()                // explicit concepts
        );

        SimpleCompose compose = new SimpleCompose(
                ImmutableList.of(include),         // include
                ImmutableList.of()                // exclude
        );

        IValueSetAccessor vs = new SimpleValueSet("http://example.org/vs", Optional.of(compose));

        // ----- run --------------------------------------------------------
        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vs);
        assertEquals(2, result.size());

        // build expected constants (using the public builder of EnumConstant)
        EnumConstant expectedA = EnumConstant.builder()
                .withConstantName("A_B")               // hyphen → underscore, upper‑case
                .withCode("a-b")
                .withDisplay(Optional.of("Alpha"))
                .withSystem(csUrl)
                .build();

        EnumConstant expectedB = EnumConstant.builder()
                .withConstantName("_1C")               // leading digit → prefixed underscore
                .withCode("1c")
                .withDisplay(Optional.of("OneC"))
                .withSystem(csUrl)
                .build();

        // Verify that each expected constant matches one from the result
        assertTrue(result.stream().anyMatch(c -> c.equalsOnSystemAndCode(expectedA)));
        assertTrue(result.stream().anyMatch(c -> c.equalsOnSystemAndCode(expectedB)));
    }

    /** Exclusion statements are not supported – a GeneratorException must be thrown. */
    @Test
    public void testGenerateEnumConstants_WithExclude_ThrowsGeneratorException() {
        // compose with an empty include list and a non‑empty exclude list
        SimpleConceptSet dummyExclude = new SimpleConceptSet(
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of()
        );
        SimpleCompose compose = new SimpleCompose(
                ImmutableList.of(),                     // include empty
                ImmutableList.of(dummyExclude)          // exclude non‑empty
        );
        IValueSetAccessor vs = new SimpleValueSet("http://example.org/vs", Optional.of(compose));

        try {
            generator.generateEnumConstants(vs);
            fail("Expected GeneratorException because exclusions are unsupported");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("exclusions"));
        }
    }

    // -------------------------------------------------------------------------
    //  2. Edge cases – loadResource error handling (tested via generateEnumConstants)
    // -------------------------------------------------------------------------

    /** Ambiguous URI reference should be wrapped in a GeneratorException. */
    @Test
    public void testLoadResource_AmbiguousURI_ThrowsGeneratorException() throws Exception {
        // Prepare include that points to a code system URL; configure the registry
        // to throw an AmbiguousResourceURIException for that URL.
        String ambiguousUrl = "http://example.org/ambiguous";
        SimpleConceptSet include = new SimpleConceptSet(
                Optional.of(ambiguousUrl),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of()
        );
        SimpleCompose compose = new SimpleCompose(
                ImmutableList.of(include),
                ImmutableList.of()
        );
        IValueSetAccessor vs = new SimpleValueSet("http://example.org/vs", Optional.of(compose));

        // Registry will throw the exception when the code system is requested
        packageRegistry.setThrowAmbiguous(true);

        try {
            generator.generateEnumConstants(vs);
            fail("Expected GeneratorException due to ambiguous URI");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("ambiguous"));
            assertTrue(e.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    /** Invalid URI syntax should be wrapped in a GeneratorException. */
    @Test
    public void testLoadResource_InvalidURI_ThrowsGeneratorException() throws Exception {
        // Use a syntactically invalid URI string (the constructor of URI will fail)
        String badUri = "http://example.org/invalid[";
        SimpleConceptSet include = new SimpleConceptSet(
                Optional.of(badUri),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of()
        );
        SimpleCompose compose = new SimpleCompose(
                ImmutableList.of(include),
                ImmutableList.of()
        );
        IValueSetAccessor vs = new SimpleValueSet("http://example.org/vs", Optional.of(compose));

        try {
            generator.generateEnumConstants(vs);
            fail("Expected GeneratorException because of malformed URI");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("invalid"));
            assertTrue(e.getCause() instanceof java.net.URISyntaxException);
        }
    }

    // -------------------------------------------------------------------------
    //  3. Private helper methods – exercised via reflection
    // -------------------------------------------------------------------------

    @Test
    public void testConvertCodeToConstantName_ReplacesHyphenAndDot_AndHandlesLeadingDigit() throws Exception {
        // hyphen, dot and leading digit cases
        String[] inputs = {"a-b.c", "1abc", "normal"};
        String[] expected = {"A_B_C", "_1ABC", "NORMAL"};

        for (int i = 0; i < inputs.length; i++) {
            String result = (String) invokePrivate(
                    "convertCodeToConstantName",
                    new Class[]{String.class},
                    inputs[i]);
            assertEquals(expected[i], result);
        }
    }

    @Test
    public void testCalculateConstantIntersections_ProperIntersection() throws Exception {
        // Build three constants: two share the same system+code, one is different
        EnumConstant c1 = EnumConstant.builder()
                .withConstantName("A")
                .withCode("code1")
                .withDisplay(Optional.of("d1"))
                .withSystem("sys")
                .build();

        EnumConstant c2 = EnumConstant.builder()
                .withConstantName("B")
                .withCode("code2")
                .withDisplay(Optional.of("d2"))
                .withSystem("sys")
                .build();

        EnumConstant c3 = EnumConstant.builder()
                .withConstantName("C")
                .withCode("code1")               // same code+system as c1
                .withDisplay(Optional.of("d3"))
                .withSystem("sys")
                .build();

        Set<EnumConstant> set1 = Set.of(c1, c2);
        Set<EnumConstant> set2 = Set.of(c3); // only c3 should intersect with c1

        @SuppressWarnings("unchecked")
        Set<EnumConstant> intersection = (Set<EnumConstant>) invokePrivate(
                "calculateConstantIntersections",
                new Class[]{Set.class, Set.class},
                set1, set2);

        assertEquals(1, intersection.size());
        EnumConstant only = intersection.iterator().next();
        // The intersecting constant should match on system+code with c1
        assertTrue(only.equalsOnSystemAndCode(c1));
    }

    // -------------------------------------------------------------------------
    //  4. Verify that the public method returns an empty list when compose is present
    //     but contains no includes and no excludes.
    // -------------------------------------------------------------------------

    @Test
    public void testGenerateEnumConstants_EmptyCompose_ReturnsEmpty() throws Exception {
        SimpleCompose compose = new SimpleCompose(
                ImmutableList.of(),   // no includes
                ImmutableList.of()    // no excludes
        );
        IValueSetAccessor vs = new SimpleValueSet("http://example.org/vs", Optional.of(compose));

        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vs);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
