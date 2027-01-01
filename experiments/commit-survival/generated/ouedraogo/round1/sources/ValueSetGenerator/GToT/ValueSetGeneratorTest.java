/*
 * Comprehensive JUnit 4 test cases for {@link ValueSetGenerator}.
 *
 * The class under test has exactly one externally visible operation
 * (generate(..)) plus a private helper (createValueSetAccessor(..)) that is only
 * reachable through generate(..). All collaborators are therefore supplied through
 * the injecting constructor and verified/stubbed with Mockito.
 *
 * Note: ProcessConfiguration and ValueSetEnumConfiguration are final classes without
 * a usable public factory, so they are provided by Mockito (inline mock maker).
 */
package de.fhlintstone.generator.valueset;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.collect.ImmutableList;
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
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ValueSetGeneratorTest {

    private static final URI VALUE_SET_URI = URI.create("http://example.org/fhir/ValueSet/sample-codes");
    private static final URI OTHER_VALUE_SET_URI = URI.create("http://example.org/fhir/ValueSet/not-configured");
    private static final String VALUE_SET_NAME = "Sample Codes";
    private static final String VALUE_SET_URL = "http://example.org/fhir/ValueSet/sample-codes";
    private static final String VALUE_SET_DESCRIPTION = "A small value set used for testing.";

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IConstantGenerator constantGenerator;
    private ICodeEmitter codeEmitter;

    private ProcessConfiguration globalConfiguration;
    private ValueSetEnumConfiguration vsConfiguration;
    private IValueSetAccessor valueSetAccessor;

    private ValueSetGenerator valueSetGenerator;

    @Before
    public void setUp() {
        this.packageRegistry = mock(IPackageRegistry.class);
        this.accessorProvider = mock(IAccessorProvider.class);
        this.frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = mock(IGeneratedTypeNameRegistry.class);
        this.constantGenerator = mock(IConstantGenerator.class);
        this.codeEmitter = mock(ICodeEmitter.class);

        this.globalConfiguration = mock(ProcessConfiguration.class);
        this.vsConfiguration = mock(ValueSetEnumConfiguration.class);
        this.valueSetAccessor = mock(IValueSetAccessor.class);

        this.valueSetGenerator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider,
                this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.constantGenerator,
                this.codeEmitter);

        when(this.vsConfiguration.getValueSet()).thenReturn(VALUE_SET_URI);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    /**
     * Resolves the (framework internal) type returned by
     * {@link IGeneratedTypeNameRegistry#getEnumName(URI)} reflectively and creates a
     * stand-in for it, so that this test does not depend on the package of that type.
     */
    private static Object createGeneratedTypeName() throws Exception {
        final Method getter = IGeneratedTypeNameRegistry.class.getMethod("getEnumName", URI.class);
        final Class<?> typeNameClass =
                (Class<?>) ((ParameterizedType) getter.getGenericReturnType()).getActualTypeArguments()[0];
        return Mockito.mock(typeNameClass);
    }

    /** Makes the generator believe that an enum shall be written for {@link #VALUE_SET_URI}. */
    private void stubRegisteredEnumName() throws Exception {
        Mockito.doReturn(Optional.of(createGeneratedTypeName()))
                .when(this.generatedTypeNameRegistry)
                .getEnumName(VALUE_SET_URI);
    }

    /** Registers a ValueSet resource reporting the given FHIR version. */
    private IBaseResource stubValueSetResource(final FhirVersionEnum declaredFhirVersion) throws Exception {
        final IBaseResource resource = mock(IBaseResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(declaredFhirVersion);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenReturn(Optional.of(resource));
        when(this.accessorProvider.provideValueSetAccessor(resource)).thenReturn(this.valueSetAccessor);
        return resource;
    }

    /** Complete, well formed accessor. */
    private void stubCompleteAccessor() {
        when(this.valueSetAccessor.getName()).thenReturn(Optional.of(VALUE_SET_NAME));
        when(this.valueSetAccessor.getUrl()).thenReturn(Optional.of(VALUE_SET_URL));
        when(this.valueSetAccessor.getDescription()).thenReturn(Optional.of(VALUE_SET_DESCRIPTION));
    }

    private void stubNoConstants() throws Exception {
        when(this.constantGenerator.generateEnumConstants(any(IValueSetAccessor.class)))
                .thenReturn(ImmutableList.<EnumConstant>of());
    }

    // ------------------------------------------------------------------
    // constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorStoresAllCollaboratorsWithoutTouchingThem() {
        final ValueSetGenerator generator = new ValueSetGenerator(this.packageRegistry, this.accessorProvider,
                this.frameworkTypeLocator, this.generatedTypeNameRegistry, this.constantGenerator,
                this.codeEmitter);

        assertNotNull("The generator must be constructed", generator);

        verify(this.packageRegistry, never()).clear();
        verify(this.generatedTypeNameRegistry, never()).setConfiguration(any(ProcessConfiguration.class));
        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    // ------------------------------------------------------------------
    // generate(..) - typical use case
    // ------------------------------------------------------------------

    @Test
    public void generateCreatesEnumWhenEnumNameIsRegistered() throws Exception {
        stubRegisteredEnumName();
        final IBaseResource resource = stubValueSetResource(FhirVersionEnum.R4_0);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);
        stubCompleteAccessor();
        stubNoConstants();

        valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);

        // the release independent accessor is requested for the configured ValueSet URI
        verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        verify(this.accessorProvider).provideValueSetAccessor(resource);

        // the very accessor handed out by the provider feeds the constant generator
        final ArgumentCaptor<IValueSetAccessor> accessorCaptor =
                ArgumentCaptor.forClass(IValueSetAccessor.class);
        verify(this.constantGenerator).generateEnumConstants(accessorCaptor.capture());
        assertSame("Enum constants must be generated from the created accessor", this.valueSetAccessor,
                accessorCaptor.getValue());

        // the coding type of the target framework is taken from the type locator
        verify(this.frameworkTypeLocator).getCodingType();

        // exactly one enum is emitted, after the constants were resolved
        final InOrder inOrder = inOrder(this.constantGenerator, this.codeEmitter);
        inOrder.verify(this.constantGenerator).generateEnumConstants(this.valueSetAccessor);
        final ArgumentCaptor<EnumData> enumDataCaptor = ArgumentCaptor.forClass(EnumData.class);
        inOrder.verify(this.codeEmitter).generate(enumDataCaptor.capture());
        assertNotNull("An EnumData instance must be emitted", enumDataCaptor.getValue());
        verify(this.codeEmitter).generate(any(EnumData.class));
    }

    @Test
    public void generateUsesTheFhirVersionOfTheGlobalConfigurationForLookup() throws Exception {
        stubRegisteredEnumName();
        stubValueSetResource(FhirVersionEnum.R4B);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4B);
        stubCompleteAccessor();
        stubNoConstants();

        valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);

        verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        // no other resource type is consulted
        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
        verify(this.packageRegistry, never()).getResources(any(URI.class));
        verify(this.codeEmitter).generate(any(EnumData.class));
    }

    // ------------------------------------------------------------------
    // generate(..) - edge cases
    // ------------------------------------------------------------------

    @Test
    public void generateDoesNothingWhenNoEnumNameIsRegistered() throws Exception {
        // default stubbing of IGeneratedTypeNameRegistry#getEnumName returns Optional.empty()
        valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);

        verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        verify(this.packageRegistry, never()).getUniqueResource(any(FhirResourceType.class), any(URI.class));
        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generateSkipsValueSetUrisThatAreNotConfigured() throws Exception {
        stubRegisteredEnumName();
        when(this.vsConfiguration.getValueSet()).thenReturn(OTHER_VALUE_SET_URI);

        valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);

        verify(this.generatedTypeNameRegistry).getEnumName(OTHER_VALUE_SET_URI);
        verify(this.generatedTypeNameRegistry, never()).getEnumName(VALUE_SET_URI);
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generateNeverTouchesTheGlobalConfigurationWhenNothingIsWritten() throws Exception {
        // no enum name registered -> the global configuration is not dereferenced at all
        valueSetGenerator.generate(null, this.vsConfiguration);

        verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generateToleratesValueSetsWithoutDescription() throws Exception {
        stubRegisteredEnumName();
        stubValueSetResource(FhirVersionEnum.R4_0);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);
        when(this.valueSetAccessor.getName()).thenReturn(Optional.of(VALUE_SET_NAME));
        when(this.valueSetAccessor.getUrl()).thenReturn(Optional.of(VALUE_SET_URL));
        when(this.valueSetAccessor.getDescription()).thenReturn(Optional.<String>empty());
        stubNoConstants();

        valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);

        verify(this.codeEmitter).generate(any(EnumData.class));
    }

    // ------------------------------------------------------------------
    // generate(..) - error scenarios (private createValueSetAccessor(..) + delegates)
    // ------------------------------------------------------------------

    @Test
    public void generateFailsWhenTheValueSetResourceCannotBeLocated() throws Exception {
        stubRegisteredEnumName();
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenReturn(Optional.<IBaseResource>empty());
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);

        try {
            valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for a missing ValueSet resource");
        } catch (final GeneratorException e) {
            assertEquals(String.format("Unable to locate resource for ValueSet URI %s", VALUE_SET_URI),
                    e.getMessage());
        }

        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generateFailsOnFhirVersionMismatch() throws Exception {
        stubRegisteredEnumName();
        // the resource belongs to R4B, the process is configured for R4
        stubValueSetResource(FhirVersionEnum.R4B);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);

        try {
            valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for a FHIR version mismatch");
        } catch (final GeneratorException e) {
            assertEquals(String.format("FHIR version mismatch for ValueSet URI %s", VALUE_SET_URI), e.getMessage());
        }

        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generateWrapsAmbiguousResourceUrisIntoAGeneratorException() throws Exception {
        stubRegisteredEnumName();
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);
        final AmbiguousResourceURIException ambiguous = new AmbiguousResourceURIException(VALUE_SET_URI);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI)).thenThrow(ambiguous);

        try {
            valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for an ambiguous ValueSet URI");
        } catch (final GeneratorException e) {
            assertEquals(String.format("The ValueSet URI %s is ambiguous", VALUE_SET_URI), e.getMessage());
            assertTrue("The original exception must be kept as cause",
                    e.getCause() instanceof AmbiguousResourceURIException);
            assertSame(ambiguous, e.getCause());
        }

        verify(this.accessorProvider, never()).provideValueSetAccessor(any(IBaseResource.class));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generateFailsWhenTheValueSetAccessorHasNoName() throws Exception {
        stubRegisteredEnumName();
        stubValueSetResource(FhirVersionEnum.R4_0);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);
        when(this.valueSetAccessor.getName()).thenReturn(Optional.<String>empty());
        when(this.valueSetAccessor.getUrl()).thenReturn(Optional.of(VALUE_SET_URL));

        try {
            valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a NoSuchElementException because the ValueSet has no name");
        } catch (final NoSuchElementException e) {
            // expected: Optional#orElseThrow
        }

        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generateFailsWhenTheValueSetAccessorHasNoUrl() throws Exception {
        stubRegisteredEnumName();
        stubValueSetResource(FhirVersionEnum.R4_0);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);
        when(this.valueSetAccessor.getName()).thenReturn(Optional.of(VALUE_SET_NAME));
        when(this.valueSetAccessor.getUrl()).thenReturn(Optional.<String>empty());

        try {
            valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a NoSuchElementException because the ValueSet has no URL");
        } catch (final NoSuchElementException e) {
            // expected: Optional#orElseThrow
        }

        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generatePropagatesGeneratorExceptionsOfTheConstantGenerator() throws Exception {
        stubRegisteredEnumName();
        stubValueSetResource(FhirVersionEnum.R4_0);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);
        stubCompleteAccessor();
        when(this.constantGenerator.generateEnumConstants(this.valueSetAccessor))
                .thenThrow(new GeneratorException("Unable to derive enum constants"));

        try {
            valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected the GeneratorException of the constant generator");
        } catch (final GeneratorException e) {
            assertEquals("Unable to derive enum constants", e.getMessage());
        }

        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void generatePropagatesGeneratorExceptionsOfTheCodeEmitter() throws Exception {
        stubRegisteredEnumName();
        stubValueSetResource(FhirVersionEnum.R4_0);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4_0);
        stubCompleteAccessor();
        stubNoConstants();
        Mockito.doThrow(new GeneratorException("Unable to write the enum"))
                .when(this.codeEmitter)
                .generate(any(EnumData.class));

        try {
            valueSetGenerator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected the GeneratorException of the code emitter");
        } catch (final GeneratorException e) {
            assertEquals("Unable to write the enum", e.getMessage());
        }

        verify(this.constantGenerator).generateEnumConstants(this.valueSetAccessor);
    }
}
