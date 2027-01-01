package de.fhlintstone.generator.valueset;
import de.fhlintstone.accessors.UnresolvableURIException;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.fhir.FhirUtilities;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.*;
import de.fhlintstone.generator.valueset.IFilterCalculator;
import org.junit.Test;
import org.junit.Before;

import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class ConstantGeneratorTest {

    // -------------------------------------------------------------------------
    // Simple stub implementations of the library interfaces
    // -------------------------------------------------------------------------

    /** Minimal implementation of {@link IBaseResource}. */
    private static class DummyBaseResource implements IBaseResource {}

    /** Stub for {@link IPackageRegistry}. Only the method used by {@link ConstantGenerator} is implemented. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<String, IBaseResource> resources = new HashMap<>();

        void addResource(FhirResourceType type, String uri, IBaseResource resource) {
            resources.put(type.name() + ":" + uri, resource);
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI)
                throws AmbiguousResourceURIException {
            return Optional.ofNullable(resources.get(resourceType.name() + ":" + resourceURI.toString()));
        }

        // -----------------------------------------------------------------
        // All other methods are not required for these tests.
        // -----------------------------------------------------------------
        @Override public void clear() { throw new UnsupportedOperationException(); }
        @Override public IFhirPackage register(java.io.File packageFile) throws PackageFileException { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, IFhirPackage fhirPackage) { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<IBaseResource> getResources(FhirResourceType resourceType, URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException { throw new UnsupportedOperationException(); }
        @Override public ImmutableList<String> getUnmetPackageDependencies() { throw new UnsupportedOperationException(); }
        @Override public Optional<IFhirPackage> getPackageOfResource(URI resourceURI) throws AmbiguousResourceURIException { throw new UnsupportedOperationException(); }
    }

    /** Stub for {@link IAccessorProvider}. Returns the accessor that was pre‑registered for a given resource. */
    private static class StubAccessorProvider implements IAccessorProvider {
        private final Map<IBaseResource, ICodeSystemAccessor> csMap = new HashMap<>();
        private final Map<IBaseResource, IValueSetAccessor> vsMap = new HashMap<>();

        void registerCodeSystem(IBaseResource resource, ICodeSystemAccessor accessor) {
            csMap.put(resource, accessor);
        }

        void registerValueSet(IBaseResource resource, IValueSetAccessor accessor) {
            vsMap.put(resource, accessor);
        }

        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { throw new UnsupportedOperationException(); }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return vsMap.get(resource); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return csMap.get(resource); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { throw new UnsupportedOperationException(); }
    }

    /** Stub for {@link IFilterCalculator}. Returns a pre‑configured list of concepts irrespective of the filter details. */
    private static class StubFilterCalculator implements IFilterCalculator {
        private final ImmutableList<IConceptDefinitionComponentAccessor> conceptsToReturn;

        StubFilterCalculator(ImmutableList<IConceptDefinitionComponentAccessor> concepts) {
            this.conceptsToReturn = concepts;
        }

        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getMatchingConcepts(
                String valueSetUrl,
                IConceptSetFilterComponentAccessor filterAccessor,
                ICodeSystemAccessor codeSystemAccessor) throws GeneratorException {
            return conceptsToReturn;
        }
    }

    // -------------------------------------------------------------------------
    // Simple concrete accessor implementations used in the tests
    // -------------------------------------------------------------------------

    private static class SimpleConceptDefinition implements IConceptDefinitionComponentAccessor {
        private final Optional<String> code;
        private final Optional<String> display;
        private final ImmutableList<IConceptDefinitionComponentAccessor> children;
        private final ImmutableList<IConceptPropertyComponentAccessor> properties;

        SimpleConceptDefinition(String code, String display) {
            this.code = Optional.ofNullable(code);
            this.display = Optional.ofNullable(display);
            this.children = ImmutableList.of();
            this.properties = ImmutableList.of();
        }

        @Override public Optional<String> getCode() { return code; }
        @Override public Optional<String> getDisplay() { return display; }
        @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { return properties; }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { return children; }
        // methods from IBackboneElementAccessor are not required for the tests
    }

    private static class SimpleConceptReference implements IConceptReferenceComponentAccessor {
        private final Optional<String> code;
        private final Optional<String> display;

        SimpleConceptReference(String code, String display) {
            this.code = Optional.ofNullable(code);
            this.display = Optional.ofNullable(display);
        }

        @Override public Optional<String> getCode() { return code; }
        @Override public Optional<String> getDisplay() { return display; }
    }

    private static class SimpleCanonical implements ICanonicalTypeAccessor {
        private final Optional<String> value;

        SimpleCanonical(String value) {
            this.value = Optional.ofNullable(value);
        }

        @Override public Optional<String> getValue() { return value; }
    }

    private static class SimpleConceptSet implements IConceptSetComponentAccessor {
        private final Optional<String> system;
        private final ImmutableList<ICanonicalTypeAccessor> valueSetRefs;
        private final ImmutableList<IConceptSetFilterComponentAccessor> filters;
        private final ImmutableList<IConceptReferenceComponentAccessor> concepts;

        SimpleConceptSet(Optional<String> system,
                         List<ICanonicalTypeAccessor> valueSetRefs,
                         List<IConceptSetFilterComponentAccessor> filters,
                         List<IConceptReferenceComponentAccessor> concepts) {
            this.system = system;
            this.valueSetRefs = ImmutableList.copyOf(valueSetRefs);
            this.filters = ImmutableList.copyOf(filters);
            this.concepts = ImmutableList.copyOf(concepts);
        }

        @Override public Optional<String> getSystem() { return system; }
        @Override public ImmutableList<ICanonicalTypeAccessor> getValueSet() { return valueSetRefs; }
        @Override public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() { return filters; }
        @Override public ImmutableList<IConceptReferenceComponentAccessor> getConcept() { return concepts; }
    }

    private static class SimpleCompose implements IValueSetComposeComponentAccessor {
        private final ImmutableList<IConceptSetComponentAccessor> include;
        private final ImmutableList<IConceptSetComponentAccessor> exclude;

        SimpleCompose(List<IConceptSetComponentAccessor> include, List<IConceptSetComponentAccessor> exclude) {
            this.include = ImmutableList.copyOf(include);
            this.exclude = ImmutableList.copyOf(exclude);
        }

        @Override public ImmutableList<IConceptSetComponentAccessor> getInclude() { return include; }
        @Override public ImmutableList<IConceptSetComponentAccessor> getExclude() { return exclude; }
    }

    private static class SimpleValueSet implements IValueSetAccessor {
        private final String url;
        private final SimpleCompose compose;

        SimpleValueSet(String url, SimpleCompose compose) {
            this.url = url;
            this.compose = compose;
        }

        @Override public Optional<String> getUrl() { return Optional.of(url); }
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<IValueSetComposeComponentAccessor> getCompose() { return Optional.of(compose); }
    }

    private static class SimpleCodeSystem implements ICodeSystemAccessor {
        private final String url;
        private final ImmutableList<IConceptDefinitionComponentAccessor> concepts;

        SimpleCodeSystem(String url, List<IConceptDefinitionComponentAccessor> concepts) {
            this.url = url;
            this.concepts = ImmutableList.copyOf(concepts);
        }

        @Override public Optional<String> getUrl() { return Optional.of(url); }
        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() { return concepts; }
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private StubPackageRegistry packageRegistry;
    private StubAccessorProvider accessorProvider;
    private ConstantGenerator generator;

    private static final String CODE_SYSTEM_URL = "http://example.org/fhir/CodeSystem/test";
    private static final String VALUESET_A_URL = "http://example.org/fhir/ValueSet/A";
    private static final String VALUESET_B_URL = "http://example.org/fhir/ValueSet/B";

    private IConceptDefinitionComponentAccessor csConcept1;
    private IConceptDefinitionComponentAccessor csConcept2;
    private ICodeSystemAccessor codeSystemAccessor;

    @Before
    public void setUp() throws Exception {
        // ----- create a simple code system with two concepts -----
        csConcept1 = new SimpleConceptDefinition("code-1", "First concept");
        csConcept2 = new SimpleConceptDefinition("code.2", "Second concept");
        codeSystemAccessor = new SimpleCodeSystem(CODE_SYSTEM_URL, List.of(csConcept1, csConcept2));

        // ----- stub the package registry -----
        packageRegistry = new StubPackageRegistry();

        // resources that the generator will load
        DummyBaseResource csResource = new DummyBaseResource();
        DummyBaseResource vsResourceA = new DummyBaseResource();
        DummyBaseResource vsResourceB = new DummyBaseResource();

        packageRegistry.addResource(FhirResourceType.CODE_SYSTEM, CODE_SYSTEM_URL, csResource);
        packageRegistry.addResource(FhirResourceType.VALUE_SET, VALUESET_A_URL, vsResourceA);
        packageRegistry.addResource(FhirResourceType.VALUE_SET, VALUESET_B_URL, vsResourceB);

        // ----- stub the accessor provider -----
        accessorProvider = new StubAccessorProvider();
        accessorProvider.registerCodeSystem(csResource, codeSystemAccessor);
        // ValueSet B will be created in individual tests where needed
        // (its accessor will be registered on the fly).

        // ----- generator under test -----
        // filter calculator is injected per test (default: empty list)
        generator = new ConstantGenerator(packageRegistry, accessorProvider, new StubFilterCalculator(ImmutableList.of()));
    }

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /** Registers a ValueSet accessor for the given URI and returns the accessor instance. */
    private IValueSetAccessor registerValueSet(String url, SimpleCompose compose) {
        SimpleValueSet vs = new SimpleValueSet(url, compose);
        DummyBaseResource res = new DummyBaseResource();
        packageRegistry.addResource(FhirResourceType.VALUE_SET, url, res);
        accessorProvider.registerValueSet(res, vs);
        return vs;
    }

    /** Builds an {@link EnumConstant} that matches the builder usage inside ConstantGenerator. */
    private EnumConstant buildExpected(String code, String display, String system) {
        return EnumConstant.builder()
                .withConstantName(generator.convertCodeToConstantName(code))
                .withCode(code)
                .withDisplay(Optional.of(display))
                .withSystem(system)
                .build();
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    /** 1. Include only a code system – all concepts of the system become constants. */
    @Test
    public void testGenerateEnumConstants_CodeSystemOnly() throws Exception {
        SimpleCompose compose = new SimpleCompose(
                List.of(new SimpleConceptSet(Optional.of(CODE_SYSTEM_URL),
                        List.of(),
                        List.of(),
                        List.of())),
                List.of());

        IValueSetAccessor vs = registerValueSet(VALUESET_A_URL, compose);

        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vs);
        assertEquals(2, result.size());

        EnumConstant exp1 = buildExpected("code-1", "First concept", CODE_SYSTEM_URL);
        EnumConstant exp2 = buildExpected("code.2", "Second concept", CODE_SYSTEM_URL);

        assertTrue(result.contains(exp1));
        assertTrue(result.contains(exp2));
    }

    /** 2. Include a code system with an explicit concept list – only those concepts are emitted. */
    @Test
    public void testGenerateEnumConstants_WithExplicitConcepts() throws Exception {
        // concept list contains only "code-1", without a display (should fall back to code system display)
        SimpleConceptReference vsConcept = new SimpleConceptReference("code-1", null);

        SimpleCompose compose = new SimpleCompose(
                List.of(new SimpleConceptSet(Optional.of(CODE_SYSTEM_URL),
                        List.of(),
                        List.of(),
                        List.of(vsConcept))),
                List.of());

        IValueSetAccessor vs = registerValueSet(VALUESET_A_URL, compose);

        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vs);
        assertEquals(1, result.size());

        EnumConstant expected = buildExpected("code-1", "First concept", CODE_SYSTEM_URL);
        assertTrue(result.contains(expected));
    }

    /** 3. Include a code system with a filter – the filter calculator determines which concepts survive. */
    @Test
    public void testGenerateEnumConstants_WithFilter() throws Exception {
        // Create a filter stub (content is irrelevant – the calculator returns only csConcept2)
        IConceptSetFilterComponentAccessor dummyFilter = Mockito.mock(IConceptSetFilterComponentAccessor.class);
        SimpleCompose compose = new SimpleCompose(
                List.of(new SimpleConceptSet(Optional.of(CODE_SYSTEM_URL),
                        List.of(),
                        List.of(dummyFilter),
                        List.of())),
                List.of());

        // Replace generator with a filter calculator that returns only csConcept2
        generator = new ConstantGenerator(packageRegistry, accessorProvider,
                new StubFilterCalculator(ImmutableList.of((IConceptDefinitionComponentAccessor) csConcept2)));

        IValueSetAccessor vs = registerValueSet(VALUESET_A_URL, compose);

        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vs);
        assertEquals(1, result.size());

        EnumConstant expected = buildExpected("code.2", "Second concept", CODE_SYSTEM_URL);
        assertTrue(result.contains(expected));
    }

    /** 4. Include a referenced ValueSet – constants are taken from the referenced set. */
    @Test
    public void testGenerateEnumConstants_ReferencedValueSet() throws Exception {
        // ValueSet B: includes the same code system (all concepts)
        SimpleCompose composeB = new SimpleCompose(
                List.of(new SimpleConceptSet(Optional.of(CODE_SYSTEM_URL),
                        List.of(),
                        List.of(),
                        List.of())),
                List.of());
        registerValueSet(VALUESET_B_URL, composeB);

        // ValueSet A: references ValueSet B
        SimpleCanonical vsRef = new SimpleCanonical(VALUESET_B_URL);
        SimpleCompose composeA = new SimpleCompose(
                List.of(new SimpleConceptSet(Optional.empty(),
                        List.of(vsRef),
                        List.of(),
                        List.of())),
                List.of());

        IValueSetAccessor vsA = registerValueSet(VALUESET_A_URL, composeA);

        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vsA);
        assertEquals(2, result.size());

        EnumConstant exp1 = buildExpected("code-1", "First concept", CODE_SYSTEM_URL);
        EnumConstant exp2 = buildExpected("code.2", "Second concept", CODE_SYSTEM_URL);
        assertTrue(result.contains(exp1));
        assertTrue(result.contains(exp2));
    }

    /** 5. Include both a referenced ValueSet and a code system – intersection is applied. */
    @Test
    public void testGenerateEnumConstants_IntersectionBetweenReferenceAndSystem() throws Exception {
        // ValueSet B: only contains "code-1"
        SimpleConceptReference vsBConcept = new SimpleConceptReference("code-1", null);
        SimpleCompose composeB = new SimpleCompose(
                List.of(new SimpleConceptSet(Optional.of(CODE_SYSTEM_URL),
                        List.of(),
                        List.of(),
                        List.of(vsBConcept))),
                List.of());
        registerValueSet(VALUESET_B_URL, composeB);

        // ValueSet A: references B and also includes the whole code system
        SimpleCanonical vsRef = new SimpleCanonical(VALUESET_B_URL);
        SimpleCompose composeA = new SimpleCompose(
                List.of(new SimpleConceptSet(Optional.of(CODE_SYSTEM_URL),
                        List.of(vsRef),
                        List.of(),
                        List.of())),
                List.of());

        IValueSetAccessor vsA = registerValueSet(VALUESET_A_URL, composeA);

        ImmutableList<EnumConstant> result = generator.generateEnumConstants(vsA);
        // Intersection should leave only "code-1"
        assertEquals(1, result.size());

        EnumConstant expected = buildExpected("code-1", "First concept", CODE_SYSTEM_URL);
        assertTrue(result.contains(expected));
    }

    /** 6. Exclude statements are not supported – a GeneratorException must be thrown. */
    @Test(expected = GeneratorException.class)
    public void testGenerateEnumConstants_WithExcludeThrows() throws Exception {
        SimpleCompose compose = new SimpleCompose(
                List.of(),
                List.of(new SimpleConceptSet(Optional.of(CODE_SYSTEM_URL),
                        List.of(),
                        List.of(),
                        List.of()))); // an exclude entry

        IValueSetAccessor vs = registerValueSet(VALUESET_A_URL, compose);
        generator.generateEnumConstants(vs);
    }

    /** 7. Verify the private convertCodeToConstantName logic via reflection. */
    @Test
    public void testConvertCodeToConstantName() throws Exception {
        java.lang.reflect.Method method = ConstantGenerator.class.getDeclaredMethod("convertCodeToConstantName", String.class);
        method.setAccessible(true);

        String input = "1-abc.def";
        String expected = "_1_ABC_DEF";

        String actual = (String) method.invoke(generator, input);
        assertEquals(expected, actual);
    }
}
