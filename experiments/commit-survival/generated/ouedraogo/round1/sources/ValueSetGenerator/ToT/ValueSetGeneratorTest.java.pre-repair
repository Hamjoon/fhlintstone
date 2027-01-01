package de.fhlintstone.generator.valueset;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetGenerator}.
 *
 * <p>All collaborators of the generator are interfaces (or final configuration classes without a usable
 * public constructor), therefore they are instantiated with {@link Mockito#mock(Class)}. Types that are not
 * part of the published API of the class under test ({@code ClassName}, the FHIR resource type) are created
 * reflectively from the declared signatures, so no additional API dependency is introduced.</p>
 */
public class ValueSetGeneratorTest {

    private static final URI VALUE_SET_URI = URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IConstantGenerator constantGenerator;
    private ICodeEmitter codeEmitter;

    private ProcessConfiguration globalConfiguration;
    private ValueSetEnumConfiguration vsConfiguration;

    /** The accessor handed out by the (stubbed) {@link IAccessorProvider}. */
    private IValueSetAccessor valueSetAccessor;

    private ValueSetGenerator generator;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        this.constantGenerator = Mockito.mock(IConstantGenerator.class);
        this.codeEmitter = Mockito.mock(ICodeEmitter.class);

        // provideValueSetAccessor is overloaded, hence a plain matcher would be ambiguous:
        // dispatch on the method name instead.
        this.valueSetAccessor = null;
        this.accessorProvider = Mockito.mock(IAccessorProvider.class, invocation -> {
            if ("provideValueSetAccessor".equals(invocation.getMethod().getName())) {
                return ValueSetGeneratorTest.this.valueSetAccessor;
            }
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        this.globalConfiguration = Mockito.mock(ProcessConfiguration.class);
        this.vsConfiguration = Mockito.mock(ValueSetEnumConfiguration.class);
        Mockito.when(this.vsConfiguration.getValueSet()).thenReturn(VALUE_SET_URI);

        this.generator = newGenerator();
    }

    private ValueSetGenerator newGenerator() {
        return new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.frameworkTypeLocator,
                this.generatedTypeNameRegistry, this.constantGenerator, this.codeEmitter);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void testConstructorRetainsAllInjectedCollaborators() {
        final ValueSetGenerator freshGenerator = newGenerator();

        assertNotNull(freshGenerator);
        assertTrue(freshGenerator instanceof IValueSetGenerator);
    }

    // ------------------------------------------------------------------
    // generate(...) - nothing to do
    // ------------------------------------------------------------------

    @Test
    public void testGenerateStaysSilentWhenNoEnumNameIsRegistered() throws Exception {
        stubUnknownEnumName();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
        Mockito.verify(this.frameworkTypeLocator, Mockito.never()).getCodingType();
        Mockito.verify(this.constantGenerator, Mockito.never()).generateEnumConstants(Mockito.any());
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
        assertEquals(0, Mockito.mockingDetails(this.accessorProvider).getInvocations().size());
    }

    @Test
    public void testGenerateUsesTheValueSetUriFromTheConfiguration() throws Exception {
        final URI configuredUri = URI.create("http://example.org/fhir/ValueSet/some-other-value-set");
        Mockito.when(this.vsConfiguration.getValueSet()).thenReturn(configuredUri);
        stubUnknownEnumNameFor(configuredUri);

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.generatedTypeNameRegistry).getEnumName(configuredUri);
        Mockito.verify(this.generatedTypeNameRegistry, Mockito.never()).getEnumName(VALUE_SET_URI);
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    @Test
    public void testGenerateDoesNotTouchGlobalConfigurationWhenNothingIsToGenerate() throws Exception {
        stubUnknownEnumName();

        this.generator.generate(null, this.vsConfiguration);

        Mockito.verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        Mockito.verifyNoMoreInteractions(this.globalConfiguration);
    }

    // ------------------------------------------------------------------
    // createValueSetAccessor(...) - error scenarios
    // ------------------------------------------------------------------

    @Test
    public void testGenerateFailsWhenTheValueSetResourceCannotBeLocated() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        stubMissingValueSetResource();

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException when the ValueSet resource is missing.");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to locate resource for ValueSet URI"));
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
        }

        Mockito.verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
        assertEquals(0, Mockito.mockingDetails(this.accessorProvider).getInvocations().size());
    }

    @Test
    public void testGenerateTranslatesAnAmbiguousValueSetUriIntoAGeneratorException() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        final AmbiguousResourceURIException ambiguity =
                new AmbiguousResourceURIException(URI.create("http://example.org/fhir/ValueSet/ambiguous"));
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenThrow(ambiguity);

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for an ambiguous ValueSet URI.");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("is ambiguous"));
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
            assertSame(ambiguity, e.getCause());
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    @Test
    public void testGenerateFailsWhenTheValueSetResourceHasANonMatchingFhirVersion() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        Mockito.when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        stubValueSetResource(FhirVersionEnum.DSTU3);

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for a FHIR version mismatch.");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("FHIR version mismatch"));
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
        }

        assertEquals(0, Mockito.mockingDetails(this.accessorProvider).getInvocations().size());
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    // ------------------------------------------------------------------
    // generate(...) - typical use case
    // ------------------------------------------------------------------

    @Test
    public void testGenerateEmitsEnumDataForAResolvedValueSet() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        Mockito.when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        stubValueSetResource(FhirVersionEnum.R4);
        useValueSetAccessor(Optional.of("Administrative Gender"), Optional.of(VALUE_SET_URI.toString()),
                Optional.of("Codes describing the administrative gender of an entity."));
        Mockito.when(this.constantGenerator.generateEnumConstants(this.valueSetAccessor))
                .thenAnswer(invocation -> Collections.emptyList());

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        assertEquals(1, Mockito.mockingDetails(this.accessorProvider).getInvocations().size());
        Mockito.verify(this.frameworkTypeLocator).getCodingType();
        Mockito.verify(this.constantGenerator).generateEnumConstants(this.valueSetAccessor);

        final ArgumentCaptor<EnumData> emitted = ArgumentCaptor.forClass(EnumData.class);
        Mockito.verify(this.codeEmitter).generate(emitted.capture());
        assertThat(emitted.getValue(), Matchers.notNullValue());
    }

    @Test
    public void testGenerateEmitsEnumDataWithoutADescription() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        Mockito.when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        stubValueSetResource(FhirVersionEnum.R4);
        useValueSetAccessor(Optional.of("Administrative Gender"), Optional.of(VALUE_SET_URI.toString()),
                Optional.empty());
        Mockito.when(this.constantGenerator.generateEnumConstants(this.valueSetAccessor))
                .thenAnswer(invocation -> Collections.emptyList());

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        final ArgumentCaptor<EnumData> emitted = ArgumentCaptor.forClass(EnumData.class);
        Mockito.verify(this.codeEmitter).generate(emitted.capture());
        assertThat(emitted.getValue(), Matchers.notNullValue());
    }

    // ------------------------------------------------------------------
    // generate(...) - boundary cases of the accessor contract
    // ------------------------------------------------------------------

    @Test
    public void testGenerateFailsWhenTheValueSetAccessorProvidesNoName() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        Mockito.when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        stubValueSetResource(FhirVersionEnum.R4);
        useValueSetAccessor(Optional.empty(), Optional.of(VALUE_SET_URI.toString()), Optional.of("some description"));

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a NoSuchElementException because the ValueSet name is mandatory.");
        } catch (final NoSuchElementException e) {
            // expected: Optional.orElseThrow()
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    @Test
    public void testGenerateFailsWhenTheValueSetAccessorProvidesNoUrl() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        Mockito.when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        stubValueSetResource(FhirVersionEnum.R4);
        useValueSetAccessor(Optional.of("Administrative Gender"), Optional.empty(), Optional.of("some description"));

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a NoSuchElementException because the ValueSet URL is mandatory.");
        } catch (final NoSuchElementException e) {
            // expected: Optional.orElseThrow()
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    // ------------------------------------------------------------------
    // generate(...) - failure propagation of the collaborators
    // ------------------------------------------------------------------

    @Test
    public void testGeneratePropagatesAFailingConstantGenerator() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        Mockito.when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        stubValueSetResource(FhirVersionEnum.R4);
        useValueSetAccessor(Optional.of("Administrative Gender"), Optional.of(VALUE_SET_URI.toString()),
                Optional.of("some description"));
        Mockito.when(this.constantGenerator.generateEnumConstants(this.valueSetAccessor))
                .thenThrow(new GeneratorException("Unable to map the ValueSet concepts."));

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected the GeneratorException of the constant generator to be propagated.");
        } catch (final GeneratorException e) {
            assertEquals("Unable to map the ValueSet concepts.", e.getMessage());
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    @Test
    public void testGeneratePropagatesAFailingCodeEmitter() throws Exception {
        stubKnownEnumName("AdministrativeGender");
        Mockito.when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);
        stubValueSetResource(FhirVersionEnum.R4);
        useValueSetAccessor(Optional.of("Administrative Gender"), Optional.of(VALUE_SET_URI.toString()),
                Optional.of("some description"));
        Mockito.when(this.constantGenerator.generateEnumConstants(this.valueSetAccessor))
                .thenAnswer(invocation -> Collections.emptyList());
        Mockito.doThrow(new GeneratorException("Unable to emit the enum."))
                .when(this.codeEmitter).generate(Mockito.any(EnumData.class));

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected the GeneratorException of the code emitter to be propagated.");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("Unable to emit the enum."));
        }
    }

    // ------------------------------------------------------------------
    // Stubbing helpers
    // ------------------------------------------------------------------

    private void stubKnownEnumName(final String simpleName) throws Exception {
        stubEnumNameFor(VALUE_SET_URI, simpleName);
    }

    private void stubUnknownEnumName() throws Exception {
        stubUnknownEnumNameFor(VALUE_SET_URI);
    }

    private void stubUnknownEnumNameFor(final URI valueSetUri) {
        Mockito.when(this.generatedTypeNameRegistry.getEnumName(valueSetUri))
                .thenAnswer(invocation -> Optional.empty());
    }

    private void stubEnumNameFor(final URI valueSetUri, final String simpleName) throws Exception {
        final Object className = createTypeName("de.fhlintstone.generated", simpleName);
        Mockito.when(this.generatedTypeNameRegistry.getEnumName(valueSetUri))
                .thenAnswer(invocation -> Optional.of(className));
    }

    private void stubMissingValueSetResource() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenAnswer(invocation -> Optional.empty());
    }

    private void stubValueSetResource(final FhirVersionEnum fhirVersion) throws Exception {
        final Object resource = createResource(fhirVersion);
        Mockito.when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenAnswer(invocation -> Optional.of(resource));
    }

    private void useValueSetAccessor(final Optional<String> name, final Optional<String> url,
            final Optional<String> description) {
        this.valueSetAccessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(this.valueSetAccessor.getName()).thenReturn(name);
        Mockito.when(this.valueSetAccessor.getUrl()).thenReturn(url);
        Mockito.when(this.valueSetAccessor.getDescription()).thenReturn(description);
    }

    // ------------------------------------------------------------------
    // Reflective fixtures (keeps the test free of undeclared API dependencies)
    // ------------------------------------------------------------------

    /**
     * Creates an instance of the type reported by
     * {@link IGeneratedTypeNameRegistry#getEnumName(URI)} using its own factory method.
     */
    private static Object createTypeName(final String packageName, final String simpleName) throws Exception {
        final Class<?> typeNameType = firstTypeArgument(
                IGeneratedTypeNameRegistry.class.getMethod("getEnumName", URI.class).getGenericReturnType());
        for (final Method factory : typeNameType.getDeclaredMethods()) {
            final Class<?>[] parameters = factory.getParameterTypes();
            if ("get".equals(factory.getName()) && parameters.length == 2 && String.class.equals(parameters[0])
                    && String.class.equals(parameters[1])) {
                return factory.invoke(null, packageName, simpleName);
            }
        }
        throw new IllegalStateException("Unable to create an instance of " + typeNameType.getName());
    }

    /**
     * Creates a stand-in for the FHIR resource returned by
     * {@link IPackageRegistry#getUniqueResource(FhirResourceType, URI)}; only the reported FHIR version is
     * relevant for the generator.
     */
    private static Object createResource(final FhirVersionEnum fhirVersion) throws Exception {
        final Class<?> resourceType = firstTypeArgument(
                IPackageRegistry.class.getMethod("getUniqueResource", FhirResourceType.class, URI.class)
                        .getGenericReturnType());
        final InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(final Object proxy, final Method method, final Object[] args) {
                switch (method.getName()) {
                    case "getStructureFhirVersionEnum":
                        return fhirVersion;
                    case "toString":
                        return "ValueSetResourceStub[" + fhirVersion + "]";
                    case "hashCode":
                        return System.identityHashCode(proxy);
                    case "equals":
                        return args != null && args.length == 1 && proxy == args[0];
                    default:
                        return null;
                }
            }
        };
        final ClassLoader classLoader = resourceType.getClassLoader() != null ? resourceType.getClassLoader()
                : ValueSetGeneratorTest.class.getClassLoader();
        return Proxy.newProxyInstance(classLoader, new Class<?>[] {resourceType}, handler);
    }

    private static Class<?> firstTypeArgument(final Type type) {
        if (!(type instanceof ParameterizedType)) {
            throw new IllegalStateException("Expected a parameterized type but found " + type);
        }
        final Type argument = ((ParameterizedType) type).getActualTypeArguments()[0];
        if (!(argument instanceof Class)) {
            throw new IllegalStateException("Expected a class type argument but found " + argument);
        }
        return (Class<?>) argument;
    }
}
