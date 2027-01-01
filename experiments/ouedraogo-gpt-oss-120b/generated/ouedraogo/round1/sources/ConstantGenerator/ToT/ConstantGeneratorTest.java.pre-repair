package de.fhlintstone.generator.valueset;

import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.*;
import de.fhlintstone.fhir.FhirUtilities;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class ConstantGeneratorTest {

    /*** -----------------------------------------------------------------------
     *  Simple stub implementations for all required interfaces.
     *  --------------------------------------------------------------------*/

    // Minimal IBaseResource implementation – the real library does not expose any
    // methods that are needed for the tests.
    private static class SimpleBaseResource implements IBaseResource {}

    // Stub for IAccessorProvider – returns the accessor that was supplied when the
    // stub was created.
    private static class StubAccessorProvider implements IAccessorProvider {

        private final Map<IBaseResource, IValueSetAccessor> vsMap = new HashMap<>();
        private final Map<IBaseResource, ICodeSystemAccessor> csMap = new HashMap<>();

        void register(IValueSetAccessor vs, SimpleBaseResource resource) {
            vsMap.put(resource, vs);
        }

        void register(ICodeSystemAccessor cs, SimpleBaseResource resource) {
            csMap.put(resource, cs);
        }

        @Override
        public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) {
            throw new UnsupportedOperationException();
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) {
            return vsMap.get(resource);
        }

        @Override
        public IValueSetAccessor provideValueSetAccessor(URI uri) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) {
            return csMap.get(resource);
        }

        @Override
        public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) {
            throw new UnsupportedOperationException();
        }
    }

    // Stub for IPackageRegistry – a map from URI to a stored resource.
    private static class StubPackageRegistry implements IPackageRegistry {

        private final Map<URI, IBaseResource> resources = new HashMap<>();

        void register(URI uri, IBaseResource resource) {
            resources.put(uri, resource);
        }

        @Override
        public void clear() {
            resources.clear();
        }

        @Override
        public IFhirPackage register(java.io.File packageFile) throws PackageFileException {
            throw new UnsupportedOperationException();
        }

        @Override
        public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ImmutableList<IBaseResource> getResources(URI resourceURI) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            IBaseResource r = resources.get(resourceURI);
            return Optional.ofNullable(r);
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            // type is ignored for the stub – we only store the resource once.
            return getUniqueResource(resourceURI);
        }

        @Override
        public ImmutableList<String> getUnmetPackageDependencies() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException {
            throw new UnsupportedOperationException();
        }
    }

    // Stub for IFilterCalculator – not used in the current test suite but required
    // for constructor injection.
    private static class StubFilterCalculator implements IFilterCalculator {
        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getMatchingConcepts(
                String valueSetUrl,
                IConceptSetFilterComponentAccessor filterAccessor,
                ICodeSystemAccessor codeSystemAccessor) throws GeneratorException {
            return ImmutableList.of();
        }
    }

    // ==== Accessor stubs for value‑set, code‑system and their components =====

    private static class StubValueSetAccessor implements IValueSetAccessor {

        private final String url;
        private final StubValueSetComposeComponentAccessor compose;

        StubValueSetAccessor(String url, StubValueSetComposeComponentAccessor compose) {
            this.url = url;
            this.compose = compose;
        }

        @Override
        public Optional<String> getName() { return Optional.empty(); }

        @Override
        public Optional<String> getUrl() { return Optional.of(url); }

        @Override
        public Optional<String> getDescription() { return Optional.empty(); }

        @Override
        public Optional<IValueSetComposeComponentAccessor> getCompose() {
            return Optional.of(compose);
        }
    }

    private static class StubValueSetComposeComponentAccessor implements IValueSetComposeComponentAccessor {

        private final ImmutableList<IConceptSetComponentAccessor> includes;

        StubValueSetComposeComponentAccessor(List<IConceptSetComponentAccessor> includes) {
            this.includes = ImmutableList.copyOf(includes);
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getInclude() {
            return includes;
        }

        @Override
        public ImmutableList<IConceptSetComponentAccessor> getExclude() {
            return ImmutableList.of();
        }
    }

    private static class StubConceptSetComponentAccessor implements IConceptSetComponentAccessor {

        private final Optional<String> system;
        private final ImmutableList<ICanonicalTypeAccessor> valueSets;
        private final ImmutableList<IConceptSetFilterComponentAccessor> filters;
        private final ImmutableList<IConceptReferenceComponentAccessor> concepts;

        StubConceptSetComponentAccessor(Optional<String> system,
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

        // methods from IBackboneElementAccessor are irrelevant for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    private static class StubConceptReferenceComponentAccessor implements IConceptReferenceComponentAccessor {

        private final Optional<String> code;
        private final Optional<String> display;

        StubConceptReferenceComponentAccessor(String code, String display) {
            this.code = Optional.ofNullable(code);
            this.display = Optional.ofNullable(display);
        }

        @Override public Optional<String> getCode() { return code; }

        @Override public Optional<String> getDisplay() { return display; }

        // IBackboneElementAccessor methods – not needed
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    private static class StubConceptDefinitionComponentAccessor implements IConceptDefinitionComponentAccessor {

        private final Optional<String> code;
        private final Optional<String> display;
        private final ImmutableList<IConceptPropertyComponentAccessor> properties;
        private final ImmutableList<IConceptDefinitionComponentAccessor> children;

        StubConceptDefinitionComponentAccessor(String code, String display) {
            this.code = Optional.ofNullable(code);
            this.display = Optional.ofNullable(display);
            this.properties = ImmutableList.of();
            this.children = ImmutableList.of();
        }

        @Override public Optional<String> getCode() { return code; }

        @Override public Optional<String> getDisplay() { return display; }

        @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { return properties; }

        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { return children; }

        // IBackboneElementAccessor methods – not needed
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    private static class StubCodeSystemAccessor implements ICodeSystemAccessor {

        private final String url;
        private final List<IConceptDefinitionComponentAccessor> concepts;

        StubCodeSystemAccessor(String url, List<IConceptDefinitionComponentAccessor> concepts) {
            this.url = url;
            this.concepts = concepts;
        }

        @Override public Optional<String> getName() { return Optional.empty(); }

        @Override public Optional<String> getUrl() { return Optional.of(url); }

        @Override public Optional<String> getDescription() { return Optional.empty(); }

        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() {
            return ImmutableList.copyOf(concepts);
        }

        // IMetadataResourceAccessor – not needed
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    // -------------------------------------------------------------------------

    private StubPackageRegistry packageRegistry;
    private StubAccessorProvider accessorProvider;
    private StubFilterCalculator filterCalculator;
    private ConstantGenerator generator;

    @Before
    public void setUp() {
        packageRegistry = new StubPackageRegistry();
        accessorProvider = new StubAccessorProvider();
        filterCalculator = new StubFilterCalculator();
        generator = new ConstantGenerator(packageRegistry, accessorProvider, filterCalculator);
    }

    /*** -----------------------------------------------------------------------
     *  1. Test normal generation from a code system (no filters, no explicit
     *     concepts).  The display of a concept without its own display must be
     *     taken from the code‑system concept, otherwise a default string is used.
     *  --------------------------------------------------------------------*/
    @Test
    public void testGenerateEnumConstants_WithCodeSystemAndConcepts() throws Exception {
        // ----- code system ----------------------------------------------------
        String csUrl = "http://example.org/codesystem";
        IConceptDefinitionComponentAccessor csConcept1 =
                new StubConceptDefinitionComponentAccessor("a-1", "Alpha");
        IConceptDefinitionComponentAccessor csConcept2 =
                new StubConceptDefinitionComponentAccessor("b", null); // no display
        StubCodeSystemAccessor csAccessor = new StubCodeSystemAccessor(csUrl,
                List.of(csConcept1, csConcept2));

        SimpleBaseResource csResource = new SimpleBaseResource();
        packageRegistry.register(new URI(csUrl), csResource);
        accessorProvider.register(csAccessor, csResource);

        // ----- value set ------------------------------------------------------
        String vsUrl = "http://example.org/valueset";
        // include only the code system, no explicit concepts → whole system
        StubConceptSetComponentAccessor include = new StubConceptSetComponentAccessor(
                Optional.of(csUrl),
                List.of(),
                List.of(),
                List.of() // empty concept list → use whole system
        );
        StubValueSetComposeComponentAccessor compose = new StubValueSetComposeComponentAccessor(
                List.of(include));
        StubValueSetAccessor vsAccessor = new StubValueSetAccessor(vsUrl, compose);

        SimpleBaseResource vsResource = new SimpleBaseResource();
        packageRegistry.register(new URI(vsUrl), vsResource);
        accessorProvider.register(vsAccessor, vsResource);

        // ----- execution ------------------------------------------------------
        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vsAccessor);

        // ----- verification ---------------------------------------------------
        assertEquals(2, result.size());

        // Helper to locate a constant by its code
        EnumConstant constA1 = result.stream()
                .filter(c -> {
                    try {
                        // use reflection to read the private 'code' field
                        java.lang.reflect.Field f = c.getClass().getDeclaredField("code");
                        f.setAccessible(true);
                        return "a-1".equals(f.get(c));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .findFirst()
                .orElseThrow(() -> new AssertionError("Constant for code a-1 not found"));

        EnumConstant constB = result.stream()
                .filter(c -> {
                    try {
                        java.lang.reflect.Field f = c.getClass().getDeclaredField("code");
                        f.setAccessible(true);
                        return "b".equals(f.get(c));
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .findFirst()
                .orElseThrow(() -> new AssertionError("Constant for code b not found"));

        // constant name conversion (hyphen → underscore, upper‑case)
        java.lang.reflect.Field nameField = constA1.getClass().getDeclaredField("constantName");
        nameField.setAccessible(true);
        assertEquals("A_1", nameField.get(constA1));

        // display from code system (present)
        java.lang.reflect.Field displayField = constA1.getClass().getDeclaredField("display");
        displayField.setAccessible(true);
        assertTrue(((Optional<?>) displayField.get(constA1)).isPresent());
        assertEquals("Alpha", ((Optional<?>) displayField.get(constA1)).get());

        // display fallback to default string because code‑system concept had none
        java.lang.reflect.Field displayFieldB = constB.getClass().getDeclaredField("display");
        displayFieldB.setAccessible(true);
        assertTrue(((Optional<?>) displayFieldB.get(constB)).isPresent());
        assertEquals("(no description available)", ((Optional<?>) displayFieldB.get(constB)).get());

        // system URL must be the code‑system URL for both constants
        java.lang.reflect.Field systemField = constA1.getClass().getDeclaredField("system");
        systemField.setAccessible(true);
        assertEquals(csUrl, systemField.get(constA1));
        assertEquals(csUrl, systemField.get(constB));
    }

    /*** -----------------------------------------------------------------------
     *  2. Private helper: convertCodeToConstantName – edge cases.
     *  --------------------------------------------------------------------*/
    @Test
    public void testConvertCodeToConstantName_EdgeCases() throws Exception {
        Method m = ConstantGenerator.class.getDeclaredMethod("convertCodeToConstantName", String.class);
        m.setAccessible(true);

        String input1 = "123-abc.def";
        String expected1 = "_123_ABC_DEF";
        assertEquals(expected1, m.invoke(generator, input1));

        String input2 = "normalCode";
        String expected2 = "NORMALCODE";
        assertEquals(expected2, m.invoke(generator, input2));
    }

    /*** -----------------------------------------------------------------------
     *  3. Private helper: calculateConstantIntersections – basic set logic.
     *  --------------------------------------------------------------------*/
    @Test
    public void testCalculateConstantIntersections_Basic() throws Exception {
        Method m = ConstantGenerator.class.getDeclaredMethod("calculateConstantIntersections",
                Set.class, Set.class);
        m.setAccessible(true);

        // build two constants with identical system/code but different display
        EnumConstant c1 = EnumConstant.builder()
                .withConstantName("CODE_A")
                .withCode("codeA")
                .withDisplay(Optional.of("First"))
                .withSystem("http://example.org/sys")
                .build();

        EnumConstant c2 = EnumConstant.builder()
                .withConstantName("CODE_A_ALT")
                .withCode("codeA")
                .withDisplay(Optional.of("Second"))
                .withSystem("http://example.org/sys")
                .build();

        EnumConstant c3 = EnumConstant.builder()
                .withConstantName("CODE_B")
                .withCode("codeB")
                .withDisplay(Optional.of("Other"))
                .withSystem("http://example.org/sys")
                .build();

        Set<EnumConstant> set1 = Set.of(c1, c3);
        Set<EnumConstant> set2 = Set.of(c2);

        @SuppressWarnings("unchecked")
        Set<EnumConstant> result = (Set<EnumConstant>) m.invoke(generator, set1, set2);
        assertEquals(1, result.size());
        EnumConstant intersect = result.iterator().next();
        // the intersected constant must be equal on system+code to c1 (and c2)
        assertTrue(intersect.equalsOnSystemAndCode(c1));
        assertTrue(intersect.equalsOnSystemAndCode(c2));
    }

    /*** -----------------------------------------------------------------------
     *  4. Error handling – missing referenced code system leads to GeneratorException.
     *  --------------------------------------------------------------------*/
    @Test
    public void testLoadResource_MissingResourceThrowsGeneratorException() throws Exception {
        // value set that references a non‑existing code system
        String missingCsUrl = "http://example.org/missing-codesystem";
        StubConceptSetComponentAccessor include = new StubConceptSetComponentAccessor(
                Optional.of(missingCsUrl),
                List.of(),
                List.of(),
                List.of()
        );
        StubValueSetComposeComponentAccessor compose = new StubValueSetComposeComponentAccessor(
                List.of(include));
        StubValueSetAccessor vsAccessor = new StubValueSetAccessor(
                "http://example.org/valueset-missing-cs", compose);

        SimpleBaseResource vsResource = new SimpleBaseResource();
        packageRegistry.register(new URI(vsAccessor.getUrl().orElseThrow()), vsResource);
        accessorProvider.register(vsAccessor, vsResource);

        try {
            generator.generateEnumConstants(vsAccessor);
            fail("Expected GeneratorException because the referenced code system is missing");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("not available"));
            assertTrue(e.getMessage().contains(missingCsUrl));
        }
    }
}
