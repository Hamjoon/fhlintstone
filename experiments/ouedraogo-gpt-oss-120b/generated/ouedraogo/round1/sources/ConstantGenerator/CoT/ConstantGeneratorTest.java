package de.fhlintstone.generator.valueset;
import de.fhlintstone.accessors.UnresolvableURIException;


import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.model.*;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.packages.*;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.IConstantGenerator;
import de.fhlintstone.generator.valueset.ConstantGenerator;
import de.fhlintstone.generator.valueset.IFilterCalculator;
import de.fhlintstone.fhir.FhirUtilities;
import org.junit.Test;

import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

import static org.junit.Assert.*;

public class ConstantGeneratorTest {

    /* ---------------------------------------------------------
     *  Helper / Stub implementations
     * ------------------------------------------------------- */

    /** Minimal stub for {@link IBaseResource}. */
    private static class StubBaseResource implements IBaseResource { }

    /** Stub for {@link IPackageRegistry}. */
    private static class StubPackageRegistry implements IPackageRegistry {
        private final Map<URI, IBaseResource> resources = new HashMap<>();
        private final Set<URI> ambiguousUris = new HashSet<>();
        private final Set<String> invalidUris = new HashSet<>();

        void addResource(String uri, IBaseResource resource) {
            try {
                resources.put(new URI(uri), resource);
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException(e);
            }
        }

        void markAmbiguous(String uri) {
            try {
                ambiguousUris.add(new URI(uri));
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException(e);
            }
        }

        void markInvalid(String uri) {
            invalidUris.add(uri);
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(URI resourceURI) throws AmbiguousResourceURIException {
            if (invalidUris.contains(resourceURI.toString())) {
                // Simulate URISyntaxException handling – the caller will catch it.
                // We simply return empty; the outer loadResource will turn it into a GeneratorException.
                return Optional.empty();
            }
            if (ambiguousUris.contains(resourceURI)) {
                throw new AmbiguousResourceURIException(resourceURI);
            }
            return Optional.ofNullable(resources.get(resourceURI));
        }

        @Override
        public Optional<IBaseResource> getUniqueResource(FhirResourceType resourceType, URI resourceURI) throws AmbiguousResourceURIException {
            return getUniqueResource(resourceURI);
        }

        // -----------------------------------------------------------------
        // The remaining methods are not used in the tests – provide empty bodies.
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

    /** Stub for {@link IAccessorProvider}. */
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(IBaseResource resource) { return null; }
        @Override public IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public IValueSetAccessor provideValueSetAccessor(IBaseResource resource) { return new StubValueSetAccessor((StubValueSetResource) resource); }
        @Override public IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(IBaseResource resource) { return new StubCodeSystemAccessor((StubCodeSystemResource) resource); }
        @Override public ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    /** Stub resources that carry the original accessor objects. */
    private static class StubValueSetResource extends StubBaseResource {
        final StubValueSetAccessor accessor;
        StubValueSetResource(StubValueSetAccessor accessor) { this.accessor = accessor; }
    }

    private static class StubCodeSystemResource extends StubBaseResource {
        final StubCodeSystemAccessor accessor;
        StubCodeSystemResource(StubCodeSystemAccessor accessor) { this.accessor = accessor; }
    }

    /** Stub for {@link IValueSetAccessor}. */
    private static class StubValueSetAccessor implements IValueSetAccessor {
        private final String url;
        private final StubComposeAccessor compose;

        StubValueSetAccessor(String url, StubComposeAccessor compose) {
            this.url = url;
            this.compose = compose;
        }

        // Constructor used when the accessor comes from a resource (used by StubAccessorProvider)
        StubValueSetAccessor(StubValueSetResource resource) {
            this.url = "urn:vs:" + UUID.randomUUID();
            this.compose = new StubComposeAccessor(ImmutableList.of(), ImmutableList.of());
        }

        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.of(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public Optional<IValueSetComposeComponentAccessor> getCompose() { return Optional.of(compose); }
    }

    /** Stub for the compose component of a ValueSet. */
    private static class StubComposeAccessor implements IValueSetComposeComponentAccessor {
        private final ImmutableList<IConceptSetComponentAccessor> include;
        private final ImmutableList<IConceptSetComponentAccessor> exclude;

        StubComposeAccessor(ImmutableList<IConceptSetComponentAccessor> include,
                            ImmutableList<IConceptSetComponentAccessor> exclude) {
            this.include = include;
            this.exclude = exclude;
        }

        @Override public ImmutableList<IConceptSetComponentAccessor> getInclude() { return include; }
        @Override public ImmutableList<IConceptSetComponentAccessor> getExclude() { return exclude; }
    }

    /** Stub for {@link IConceptSetComponentAccessor}. */
    private static class StubConceptSetComponentAccessor implements IConceptSetComponentAccessor {
        private final Optional<String> system;
        private final ImmutableList<ICanonicalTypeAccessor> valueSet;
        private final ImmutableList<IConceptSetFilterComponentAccessor> filter;
        private final ImmutableList<IConceptReferenceComponentAccessor> concept;

        StubConceptSetComponentAccessor(Optional<String> system,
                                       ImmutableList<ICanonicalTypeAccessor> valueSet,
                                       ImmutableList<IConceptSetFilterComponentAccessor> filter,
                                       ImmutableList<IConceptReferenceComponentAccessor> concept) {
            this.system = system;
            this.valueSet = valueSet;
            this.filter = filter;
            this.concept = concept;
        }

        @Override public Optional<String> getSystem() { return system; }
        @Override public ImmutableList<ICanonicalTypeAccessor> getValueSet() { return valueSet; }
        @Override public ImmutableList<IConceptSetFilterComponentAccessor> getFilter() { return filter; }
        @Override public ImmutableList<IConceptReferenceComponentAccessor> getConcept() { return concept; }
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub for {@link IConceptReferenceComponentAccessor}. */
    private static class StubConceptReference implements IConceptReferenceComponentAccessor {
        private final String code;
        private final String display;

        StubConceptReference(String code, String display) {
            this.code = code;
            this.display = display;
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public Optional<String> getDisplay() { return Optional.ofNullable(display); }
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub for {@link IConceptDefinitionComponentAccessor}. */
    private static class StubConceptDefinition implements IConceptDefinitionComponentAccessor {
        private final String code;
        private final String display;
        private final ImmutableList<IConceptDefinitionComponentAccessor> childConcepts;

        StubConceptDefinition(String code, String display) {
            this(code, display, ImmutableList.of());
        }

        StubConceptDefinition(String code, String display,
                              ImmutableList<IConceptDefinitionComponentAccessor> childConcepts) {
            this.code = code;
            this.display = display;
            this.childConcepts = childConcepts;
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public Optional<String> getDisplay() { return Optional.ofNullable(display); }
        @Override public ImmutableList<IConceptPropertyComponentAccessor> getProperty() { return ImmutableList.of(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getChildConcept() { return childConcepts; }
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub for {@link ICodeSystemAccessor}. */
    private static class StubCodeSystemAccessor implements ICodeSystemAccessor {
        private final String url;
        private final ImmutableList<IConceptDefinitionComponentAccessor> concepts;

        StubCodeSystemAccessor(String url, List<IConceptDefinitionComponentAccessor> concepts) {
            this.url = url;
            this.concepts = ImmutableList.copyOf(concepts);
        }

        // Constructor used by StubAccessorProvider when it receives a resource wrapper
        StubCodeSystemAccessor(StubCodeSystemResource resource) {
            this.url = "urn:cs:" + UUID.randomUUID();
            this.concepts = ImmutableList.of();
        }

        @Override public Optional<String> getName() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.of(url); }
        @Override public Optional<String> getDescription() { return Optional.empty(); }
        @Override public ImmutableList<IConceptDefinitionComponentAccessor> getConcept() { return concepts; }
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Stub for {@link IFilterCalculator}. All filters are ignored – we simply return the whole concept list. */
    private static class StubFilterCalculator implements IFilterCalculator {
        @Override
        public ImmutableList<IConceptDefinitionComponentAccessor> getMatchingConcepts(String valueSetUrl,
                                                                                    IConceptSetFilterComponentAccessor filterAccessor,
                                                                                    ICodeSystemAccessor codeSystemAccessor) {
            // For simplicity return all concepts of the supplied code system
            return codeSystemAccessor.getConcept();
        }
    }

    /** Minimal stub for {@link ICanonicalTypeAccessor} – only needed for the value‑set reference list. */
    private static class StubCanonicalAccessor implements ICanonicalTypeAccessor {
        private final String value;

        StubCanonicalAccessor(String value) { this.value = value; }

        @Override public Optional<String> getValue() { return Optional.of(value); }
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /** Minimal stub for {@link IConceptSetFilterComponentAccessor}. */
    private static class StubFilterAccessor implements IConceptSetFilterComponentAccessor {
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getExtension() { return Optional.empty(); }
    }

    /* ---------------------------------------------------------
     *  Utility to invoke private methods via reflection
     * ------------------------------------------------------- */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /* ---------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------- */

    @Test
    public void testGenerateEnumConstants_simpleCodeSystem() throws Exception {
        // ----- arrange -------------------------------------------------
        StubPackageRegistry registry = new StubPackageRegistry();

        // Create a simple code system with two concepts
        StubConceptDefinition conceptA = new StubConceptDefinition("codeA", "Display A");
        StubConceptDefinition conceptB = new StubConceptDefinition("codeB", "Display B");
        StubCodeSystemAccessor csAccessor = new StubCodeSystemAccessor("http://example.org/cs", List.of(conceptA, conceptB));
        StubCodeSystemResource csResource = new StubCodeSystemResource(csAccessor);
        registry.addResource("http://example.org/cs", csResource);

        // ValueSet that includes the whole code system (no filter, no explicit concepts)
        StubConceptSetComponentAccessor include = new StubConceptSetComponentAccessor(
                Optional.of("http://example.org/cs"),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of());

        StubComposeAccessor compose = new StubComposeAccessor(
                ImmutableList.of(include),
                ImmutableList.of());

        StubValueSetAccessor valueSet = new StubValueSetAccessor("http://example.org/vs", compose);

        // Dependency objects
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFilterCalculator filterCalculator = new StubFilterCalculator();

        ConstantGenerator generator = new ConstantGenerator(registry, accessorProvider, filterCalculator);

        // ----- act -------------------------------------------------------
        ImmutableList<EnumConstant> result = generator.generateEnumConstants(valueSet);

        // ----- assert ----------------------------------------------------
        assertEquals("Two constants expected", 2, result.size());
        Set<String> names = new HashSet<>();
        for (EnumConstant ec : result) {
            names.add(ec.toString()); // the toString is not defined – we check via reflection on fields
        }
        // Use reflection to get the constant name field (builder stores it privately)
        Set<String> constantNames = new HashSet<>();
        for (EnumConstant ec : result) {
            Method getName = ec.getClass().getDeclaredMethod("getConstantName");
            getName.setAccessible(true);
            constantNames.add((String) getName.invoke(ec));
        }
        assertTrue(constantNames.contains("CODEA"));
        assertTrue(constantNames.contains("CODEB"));
    }

    @Test
    public void testConvertCodeToConstantName_variations() throws Exception {
        // ----- arrange -------------------------------------------------
        ConstantGenerator generator = new ConstantGenerator(null, null, null);
        // ----- act & assert ---------------------------------------------
        String simple = (String) invokePrivate(generator, "convertCodeToConstantName",
                new Class[]{String.class}, "a-b.c");
        assertEquals("A_B_C", simple);

        String leadingDigit = (String) invokePrivate(generator, "convertCodeToConstantName",
                new Class[]{String.class}, "1code");
        assertEquals("_1CODE", leadingDigit);
    }

    @Test
    public void testGenerateEnumConstants_excludesNotSupported() throws Exception {
        // ----- arrange -------------------------------------------------
        StubPackageRegistry registry = new StubPackageRegistry();
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFilterCalculator filterCalculator = new StubFilterCalculator();

        // Build an include (empty, just to satisfy the branch) and a non‑empty exclude list
        StubConceptSetComponentAccessor include = new StubConceptSetComponentAccessor(
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of());

        StubConceptSetComponentAccessor exclude = new StubConceptSetComponentAccessor(
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of());

        StubComposeAccessor compose = new StubComposeAccessor(
                ImmutableList.of(include),
                ImmutableList.of(exclude));

        StubValueSetAccessor valueSet = new StubValueSetAccessor("http://example.org/vs2", compose);
        ConstantGenerator generator = new ConstantGenerator(registry, accessorProvider, filterCalculator);

        // ----- act -------------------------------------------------------
        try {
            generator.generateEnumConstants(valueSet);
            fail("Expected GeneratorException because excludes are not supported");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("exclusions"));
        }
    }

    @Test
    public void testLoadResource_missingResourceThrowsGeneratorException() throws Exception {
        // ----- arrange -------------------------------------------------
        StubPackageRegistry registry = new StubPackageRegistry(); // no resources added -> missing
        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFilterCalculator filterCalculator = new StubFilterCalculator();

        // Include references a code system that does not exist in the registry
        StubConceptSetComponentAccessor include = new StubConceptSetComponentAccessor(
                Optional.of("http://nonexistent.org/cs"),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of());

        StubComposeAccessor compose = new StubComposeAccessor(
                ImmutableList.of(include),
                ImmutableList.of());

        StubValueSetAccessor valueSet = new StubValueSetAccessor("http://example.org/vs3", compose);
        ConstantGenerator generator = new ConstantGenerator(registry, accessorProvider, filterCalculator);

        // ----- act -------------------------------------------------------
        try {
            generator.generateEnumConstants(valueSet);
            fail("Expected GeneratorException because the referenced CodeSystem is missing");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("not available"));
        }
    }

    @Test
    public void testLoadResource_ambiguousUriThrowsGeneratorException() throws Exception {
        // ----- arrange -------------------------------------------------
        StubPackageRegistry registry = new StubPackageRegistry();
        registry.markAmbiguous("http://example.org/ambiguous");

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFilterCalculator filterCalculator = new StubFilterCalculator();

        StubConceptSetComponentAccessor include = new StubConceptSetComponentAccessor(
                Optional.of("http://example.org/ambiguous"),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of());

        StubComposeAccessor compose = new StubComposeAccessor(
                ImmutableList.of(include),
                ImmutableList.of());

        StubValueSetAccessor valueSet = new StubValueSetAccessor("http://example.org/vs4", compose);
        ConstantGenerator generator = new ConstantGenerator(registry, accessorProvider, filterCalculator);

        // ----- act -------------------------------------------------------
        try {
            generator.generateEnumConstants(valueSet);
            fail("Expected GeneratorException because the CodeSystem URI is ambiguous");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("ambiguous"));
        }
    }

    @Test
    public void testLoadResource_invalidUriThrowsGeneratorException() throws Exception {
        // ----- arrange -------------------------------------------------
        StubPackageRegistry registry = new StubPackageRegistry();
        // Mark the URI as invalid – the loadResource method will catch URISyntaxException
        registry.markInvalid("http://example.org/invalid uri");

        StubAccessorProvider accessorProvider = new StubAccessorProvider();
        StubFilterCalculator filterCalculator = new StubFilterCalculator();

        StubConceptSetComponentAccessor include = new StubConceptSetComponentAccessor(
                Optional.of("http://example.org/invalid uri"),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of());

        StubComposeAccessor compose = new StubComposeAccessor(
                ImmutableList.of(include),
                ImmutableList.of());

        StubValueSetAccessor valueSet = new StubValueSetAccessor("http://example.org/vs5", compose);
        ConstantGenerator generator = new ConstantGenerator(registry, accessorProvider, filterCalculator);

        // ----- act -------------------------------------------------------
        try {
            generator.generateEnumConstants(valueSet);
            fail("Expected GeneratorException because the CodeSystem URI is syntactically invalid");
        } catch (GeneratorException ex) {
            assertTrue(ex.getMessage().contains("invalid"));
        }
    }

    @Test
    public void testCalculateConstantIntersections() throws Exception {
        // ----- arrange -------------------------------------------------
        ConstantGenerator generator = new ConstantGenerator(null, null, null);

        // Build two EnumConstant objects with same system/code and one different
        EnumConstant ec1 = EnumConstant.builder()
                .withConstantName("A")
                .withCode("code")
                .withDisplay(Optional.of("disp"))
                .withSystem("sys")
                .build();

        EnumConstant ec2 = EnumConstant.builder()
                .withConstantName("B")
                .withCode("code")
                .withDisplay(Optional.of("disp"))
                .withSystem("sys")
                .build();

        EnumConstant ec3 = EnumConstant.builder()
                .withConstantName("C")
                .withCode("different")
                .withDisplay(Optional.of("disp"))
                .withSystem("sys")
                .build();

        Set<EnumConstant> set1 = new HashSet<>(Arrays.asList(ec1, ec3));
        Set<EnumConstant> set2 = new HashSet<>(Arrays.asList(ec2));

        // ----- act -------------------------------------------------------
        Set<EnumConstant> intersection = (Set<EnumConstant>) invokePrivate(generator,
                "calculateConstantIntersections",
                new Class[]{Set.class, Set.class},
                set1, set2);

        // ----- assert ----------------------------------------------------
        assertEquals(1, intersection.size());
        EnumConstant only = intersection.iterator().next();
        assertTrue(only.equalsOnSystemAndCode(ec1));
    }
}
