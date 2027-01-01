/*
 * JUnit 4 test cases for de.fhlintstone.generator.valueset.ValueSetGenerator
 */
package de.fhlintstone.generator.valueset;
import org.junit.jupiter.api.ClassOrderer.ClassName;


import ca.uhn.fhir.context.FhirVersionEnum;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.IGeneratedTypeNameRegistry;
import de.fhlintstone.generator.valueset.IValueSetGenerator;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.ValueSetEnumConfiguration;
import java.net.URI;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ValueSetGenerator}.
 */
public class ValueSetGeneratorTest {

    private static final URI VALUE_SET_URI = URI.create("http://hl7.org/fhir/ValueSet/example-value-set");
    private static final FhirVersionEnum CONFIGURED_FHIR_VERSION = FhirVersionEnum.R4;
    private static final ClassName EXPECTED_ENUM_NAME =
            ClassName.bestGuess("de.fhlintstone.generated.ExampleValueSetEnum");

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IConstantGenerator constantGenerator;
    private ICodeEmitter codeEmitter;

    private ProcessConfiguration globalConfiguration;
    private ValueSetEnumConfiguration vsConfiguration;
    private IBaseResource valueSetResource;
    private IValueSetAccessor valueSetAccessor;

    private ValueSetGenerator generator;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        this.constantGenerator = Mockito.mock(IConstantGenerator.class);
        this.codeEmitter = Mockito.mock(ICodeEmitter.class);

        this.globalConfiguration = Mockito.mock(ProcessConfiguration.class);
        this.vsConfiguration = Mockito.mock(ValueSetEnumConfiguration.class);
        this.valueSetResource = Mockito.mock(IBaseResource.class);
        this.valueSetAccessor = Mockito.mock(IValueSetAccessor.class);

        this.generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider,
                this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.constantGenerator,
                this.codeEmitter);

        // Common, non version specific stubbing
        Mockito.doReturn(VALUE_SET_URI).when(this.vsConfiguration).getValueSet();
        Mockito.doReturn(CONFIGURED_FHIR_VERSION).when(this.globalConfiguration).getFhirVersion();
        Mockito.doReturn(TypeName.get(String.class)).when(this.frameworkTypeLocator).getCodingType();
    }

    // ------------------------------------------------------------------
    // helper methods
    // ------------------------------------------------------------------

    private void stubRegisteredEnumName(final ClassName className) {
        Mockito.doReturn(Optional.of(className))
                .when(this.generatedTypeNameRegistry)
                .getEnumName(VALUE_SET_URI);
    }

    private void stubUnregisteredEnumName() {
        Mockito.doReturn(Optional.empty())
                .when(this.generatedTypeNameRegistry)
                .getEnumName(VALUE_SET_URI);
    }

    private void stubResolvedValueSetResource(final FhirVersionEnum resourceFhirVersion)
            throws AmbiguousResourceURIException {
        Mockito.doReturn(Optional.of(this.valueSetResource))
                .when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        Mockito.doReturn(resourceFhirVersion).when(this.valueSetResource).getStructureFhirVersionEnum();
        Mockito.doReturn(this.valueSetAccessor)
                .when(this.accessorProvider)
                .provideValueSetAccessor(this.valueSetResource);
    }

    private void stubAccessorMetadata(final String name, final String url, final Optional<String> description) {
        Mockito.doReturn(Optional.ofNullable(name)).when(this.valueSetAccessor).getName();
        Mockito.doReturn(Optional.ofNullable(url)).when(this.valueSetAccessor).getUrl();
        Mockito.doReturn(description).when(this.valueSetAccessor).getDescription();
    }

    private void stubHappyPath() throws AmbiguousResourceURIException {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        stubResolvedValueSetResource(CONFIGURED_FHIR_VERSION);
        stubAccessorMetadata("Example ValueSet", VALUE_SET_URI.toString(), Optional.of("A short description"));
    }

    // ------------------------------------------------------------------
    // basic functionality
    // ------------------------------------------------------------------

    /**
     * The generator is constructed through its injection constructor and must be usable as
     * {@link IValueSetGenerator}.
     */
    @Test
    public void testConstructorCreatesUsableValueSetGenerator() {
        final IValueSetGenerator underTest = this.generator;

        assertNotNull(underTest);
        assertTrue(underTest instanceof IValueSetGenerator);

        // a fresh instance with the very same dependencies can be built as well
        final ValueSetGenerator another = new ValueSetGenerator(this.packageRegistry, this.accessorProvider,
                this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.constantGenerator,
                this.codeEmitter);
        assertNotNull(another);
    }

    /**
     * Happy path: a qualified enum name is registered, therefore the enum must be emitted.
     */
    @Test
    public void testGenerateEmitsEnumForConfiguredValueSet() throws Exception {
        stubHappyPath();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        Mockito.verify(this.codeEmitter, Mockito.times(1)).generate(Mockito.any(EnumData.class));
    }

    /**
     * The ValueSet must be looked up with the resource type VALUE_SET and the configured URI.
     */
    @Test
    public void testGenerateLooksUpValueSetResourceOfTypeValueSet() throws Exception {
        stubHappyPath();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        final ArgumentCaptor<FhirResourceType> typeCaptor = ArgumentCaptor.forClass(FhirResourceType.class);
        final ArgumentCaptor<URI> uriCaptor = ArgumentCaptor.forClass(URI.class);
        Mockito.verify(this.packageRegistry).getUniqueResource(typeCaptor.capture(), uriCaptor.capture());

        assertEquals(FhirResourceType.VALUE_SET, typeCaptor.getValue());
        assertEquals(VALUE_SET_URI, uriCaptor.getValue());

        // no other overload / resource type may be queried
        Mockito.verify(this.packageRegistry, Mockito.never()).getUniqueResource(Mockito.any(URI.class));
    }

    /**
     * The release independent accessor must be provided for the resolved resource.
     */
    @Test
    public void testGenerateProvidesValueSetAccessorForResolvedResource() throws Exception {
        stubHappyPath();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.accessorProvider).provideValueSetAccessor(this.valueSetResource);
        Mockito.verify(this.accessorProvider, Mockito.never()).provideValueSetAccessor(Mockito.any(URI.class));
    }

    /**
     * The enum constants are delegated to the injected constant generator.
     */
    @Test
    public void testGenerateDelegatesEnumConstantsToConstantGenerator() throws Exception {
        stubHappyPath();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.constantGenerator).generateEnumConstants(this.valueSetAccessor);
        Mockito.verify(this.frameworkTypeLocator).getCodingType();
    }

    /**
     * The collaborators must be used in the expected order.
     */
    @Test
    public void testGenerateFollowsExpectedCollaborationOrder() throws Exception {
        stubHappyPath();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        final InOrder inOrder = Mockito.inOrder(this.generatedTypeNameRegistry, this.packageRegistry,
                this.accessorProvider, this.constantGenerator, this.codeEmitter);
        inOrder.verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        inOrder.verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        inOrder.verify(this.accessorProvider).provideValueSetAccessor(this.valueSetResource);
        inOrder.verify(this.constantGenerator).generateEnumConstants(this.valueSetAccessor);
        inOrder.verify(this.codeEmitter).generate(Mockito.any(EnumData.class));
    }

    /**
     * If no enum name is registered nothing must be generated and no resource may be resolved.
     */
    @Test
    public void testGenerateDoesNothingWhenNoEnumNameIsRegistered() throws Exception {
        stubUnregisteredEnumName();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
        Mockito.verify(this.constantGenerator, Mockito.never()).generateEnumConstants(Mockito.any());
        Mockito.verify(this.accessorProvider, Mockito.never()).provideValueSetAccessor(Mockito.any(IBaseResource.class));
        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.any(FhirResourceType.class), Mockito.any(URI.class));
    }

    /**
     * Repeated invocations are handled independently.
     */
    @Test
    public void testGenerateCanBeInvokedRepeatedly() throws Exception {
        stubHappyPath();

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);
        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.codeEmitter, Mockito.times(2)).generate(Mockito.any(EnumData.class));
        Mockito.verify(this.packageRegistry, Mockito.times(2))
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
    }

    // ------------------------------------------------------------------
    // edge cases and exception handling
    // ------------------------------------------------------------------

    /**
     * The ValueSet resource cannot be located -> GeneratorException with a descriptive message.
     */
    @Test
    public void testGenerateThrowsWhenValueSetResourceCannotBeLocated() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        Mockito.doReturn(Optional.empty())
                .when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException because the ValueSet resource is missing");
        } catch (final GeneratorException e) {
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage(), e.getMessage().contains("Unable to locate resource"));
            assertTrue(e.getMessage(), e.getMessage().contains(VALUE_SET_URI.toString()));
        }

        Mockito.verify(this.accessorProvider, Mockito.never()).provideValueSetAccessor(Mockito.any(IBaseResource.class));
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * The FHIR version of the resource does not match the configured one.
     */
    @Test
    public void testGenerateThrowsOnFhirVersionMismatch() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        stubResolvedValueSetResource(FhirVersionEnum.DSTU3);

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException because of a FHIR version mismatch");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("FHIR version mismatch"));
            assertTrue(e.getMessage(), e.getMessage().contains(VALUE_SET_URI.toString()));
        }

        Mockito.verify(this.accessorProvider, Mockito.never()).provideValueSetAccessor(Mockito.any(IBaseResource.class));
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * An ambiguous URI reported by the package registry is wrapped into a GeneratorException
     * preserving the original cause.
     */
    @Test
    public void testGenerateWrapsAmbiguousResourceUriException() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        final AmbiguousResourceURIException ambiguousException = new AmbiguousResourceURIException(VALUE_SET_URI);
        Mockito.doThrow(ambiguousException)
                .when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException because the ValueSet URI is ambiguous");
        } catch (final GeneratorException e) {
            assertTrue(e.getMessage(), e.getMessage().toLowerCase().contains("ambiguous"));
            assertTrue(e.getMessage(), e.getMessage().contains(VALUE_SET_URI.toString()));
            assertSame(ambiguousException, e.getCause());
            assertEquals(VALUE_SET_URI, ambiguousException.getURI());
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * A ValueSet without a name makes the generation fail (Optional.orElseThrow()).
     */
    @Test
    public void testGenerateThrowsWhenValueSetNameIsMissing() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        stubResolvedValueSetResource(CONFIGURED_FHIR_VERSION);
        stubAccessorMetadata(null, VALUE_SET_URI.toString(), Optional.of("description"));

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a NoSuchElementException because the ValueSet name is missing");
        } catch (final NoSuchElementException e) {
            // expected behaviour of Optional#orElseThrow()
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * A ValueSet without a URL makes the generation fail (Optional.orElseThrow()).
     */
    @Test
    public void testGenerateThrowsWhenValueSetUrlIsMissing() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        stubResolvedValueSetResource(CONFIGURED_FHIR_VERSION);
        stubAccessorMetadata("Example ValueSet", null, Optional.of("description"));

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a NoSuchElementException because the ValueSet URL is missing");
        } catch (final NoSuchElementException e) {
            // expected behaviour of Optional#orElseThrow()
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * A missing description is optional and must not break the generation.
     */
    @Test
    public void testGenerateSupportsValueSetWithoutDescription() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        stubResolvedValueSetResource(CONFIGURED_FHIR_VERSION);
        stubAccessorMetadata("Example ValueSet", VALUE_SET_URI.toString(), Optional.empty());

        this.generator.generate(this.globalConfiguration, this.vsConfiguration);

        Mockito.verify(this.codeEmitter, Mockito.times(1)).generate(Mockito.any(EnumData.class));
    }

    /**
     * Failures of the constant generator are propagated unchanged.
     */
    @Test
    public void testGeneratePropagatesGeneratorExceptionFromConstantGenerator() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        stubResolvedValueSetResource(CONFIGURED_FHIR_VERSION);
        stubAccessorMetadata("Example ValueSet", VALUE_SET_URI.toString(), Optional.of("description"));
        final GeneratorException cause = new GeneratorException("cannot generate constants");
        Mockito.doThrow(cause).when(this.constantGenerator).generateEnumConstants(this.valueSetAccessor);

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected the GeneratorException of the constant generator to be propagated");
        } catch (final GeneratorException e) {
            assertSame(cause, e);
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * Failures of the code emitter are propagated unchanged.
     */
    @Test
    public void testGeneratePropagatesGeneratorExceptionFromCodeEmitter() throws Exception {
        stubHappyPath();
        final GeneratorException cause = new GeneratorException("cannot emit code");
        Mockito.doThrow(cause).when(this.codeEmitter).generate(Mockito.any(EnumData.class));

        try {
            this.generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected the GeneratorException of the code emitter to be propagated");
        } catch (final GeneratorException e) {
            assertSame(cause, e);
        }
    }

    /**
     * A null global configuration is not tolerated once generation really starts.
     */
    @Test
    public void testGenerateWithNullGlobalConfigurationFailsFast() throws Exception {
        stubRegisteredEnumName(EXPECTED_ENUM_NAME);
        stubResolvedValueSetResource(CONFIGURED_FHIR_VERSION);
        stubAccessorMetadata("Example ValueSet", VALUE_SET_URI.toString(), Optional.of("description"));

        try {
            this.generator.generate(null, this.vsConfiguration);
            fail("Expected a NullPointerException for a null global configuration");
        } catch (final NullPointerException e) {
            // documented fail fast behaviour
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * A null ValueSet configuration is not tolerated at all.
     */
    @Test
    public void testGenerateWithNullValueSetConfigurationFailsFast() throws Exception {
        try {
            this.generator.generate(this.globalConfiguration, null);
            fail("Expected a NullPointerException for a null ValueSet configuration");
        } catch (final NullPointerException e) {
            // documented fail fast behaviour
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }

    /**
     * Even without a registered enum name a null global configuration stays unnoticed,
     * because the generator returns before touching the configuration.
     */
    @Test
    public void testGenerateWithNullGlobalConfigurationAndNoEnumNameReturnsSilently() throws Exception {
        stubUnregisteredEnumName();

        this.generator.generate(null, this.vsConfiguration);

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.any(EnumData.class));
    }
}
