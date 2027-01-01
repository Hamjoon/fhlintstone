package de.fhlintstone.generator.valueset;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.Test;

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
import org.mockito.Mockito;

/**
 * Tests for {@link ValueSetGenerator}.
 */
public class ValueSetGeneratorTest {

    private static final URI VALUE_SET_URI = URI.create("http://example.org/fhir/ValueSet/TestValueSet");

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IConstantGenerator constantGenerator;
    private ICodeEmitter codeEmitter;

    private ProcessConfiguration globalConfiguration;
    private ValueSetEnumConfiguration vsConfiguration;

    /**
     * Creates a fresh generator instance with freshly created collaborators.
     */
    private ValueSetGenerator createFixture() {
        this.packageRegistry = mock(IPackageRegistry.class);
        this.accessorProvider = mock(IAccessorProvider.class);
        this.frameworkTypeLocator = mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = mock(IGeneratedTypeNameRegistry.class);
        this.constantGenerator = mock(IConstantGenerator.class);
        this.codeEmitter = mock(ICodeEmitter.class);

        this.globalConfiguration = mock(ProcessConfiguration.class);
        this.vsConfiguration = mock(ValueSetEnumConfiguration.class);

        when(this.vsConfiguration.getValueSet()).thenReturn(VALUE_SET_URI);
        when(this.globalConfiguration.getFhirVersion()).thenReturn(FhirVersionEnum.R4);

        return new ValueSetGenerator(this.packageRegistry, this.accessorProvider, this.frameworkTypeLocator,
                this.generatedTypeNameRegistry, this.constantGenerator, this.codeEmitter);
    }

    /**
     * Stubs the generated type name registry so that a generated name is reported to exist.
     * <p>
     * The contained value is only a placeholder: in all scenarios using this stub the generation
     * is aborted (with a {@link GeneratorException}) before the reported name is dereferenced.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void stubEnumNameAsPresent() {
        final Optional<Object> placeholder = Optional.of(new Object());
        when(this.generatedTypeNameRegistry.getEnumName(VALUE_SET_URI)).thenReturn((Optional) placeholder);
    }

    @Test
    public void testImplementsValueSetGeneratorInterface() {
        final ValueSetGenerator generator = createFixture();

        assertNotNull(generator);
        assertTrue("ValueSetGenerator must implement IValueSetGenerator",
                generator instanceof IValueSetGenerator);
    }

    @Test
    public void testGenerateSkipsGenerationIfNoEnumNameIsRegistered() throws Exception {
        final ValueSetGenerator generator = createFixture();
        when(this.generatedTypeNameRegistry.getEnumName(VALUE_SET_URI)).thenReturn(Optional.empty());

        generator.generate(this.globalConfiguration, this.vsConfiguration);

        verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        verify(this.vsConfiguration, Mockito.atLeastOnce()).getValueSet();

        // Nothing else must be touched when no enum shall be generated
        verifyNoMoreInteractions(this.packageRegistry, this.accessorProvider, this.frameworkTypeLocator,
                this.constantGenerator, this.codeEmitter);
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void testGenerateQueriesEnumNameForConfiguredValueSetOnly() throws Exception {
        final ValueSetGenerator generator = createFixture();
        final URI otherValueSet = URI.create("http://example.org/fhir/ValueSet/Other");
        when(this.generatedTypeNameRegistry.getEnumName(otherValueSet)).thenReturn(Optional.empty());
        when(this.vsConfiguration.getValueSet()).thenReturn(otherValueSet);

        generator.generate(this.globalConfiguration, this.vsConfiguration);

        verify(this.generatedTypeNameRegistry).getEnumName(otherValueSet);
        verify(this.generatedTypeNameRegistry, never()).getEnumName(VALUE_SET_URI);
        verifyNoMoreInteractions(this.packageRegistry, this.accessorProvider, this.frameworkTypeLocator,
                this.constantGenerator, this.codeEmitter);
    }

    @Test
    public void testGenerateThrowsIfValueSetResourceCannotBeLocated() throws Exception {
        final ValueSetGenerator generator = createFixture();
        this.stubEnumNameAsPresent();
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenReturn(Optional.empty());

        try {
            generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for a missing ValueSet resource");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unable to locate resource"));
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
        }

        verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void testGenerateWrapsAmbiguousResourceUriException() throws Exception {
        final ValueSetGenerator generator = createFixture();
        this.stubEnumNameAsPresent();
        final AmbiguousResourceURIException ambiguous = new AmbiguousResourceURIException(VALUE_SET_URI);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenThrow(ambiguous);

        try {
            generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for an ambiguous ValueSet URI");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), Matchers.containsString("is ambiguous"));
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
            assertSame("The ambiguity must be preserved as cause", ambiguous, e.getCause());
        }

        verify(this.packageRegistry).getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }

    @Test
    public void testGenerateUsesFhirVersionOfGlobalConfiguration() throws Exception {
        final ValueSetGenerator generator = createFixture();
        this.stubEnumNameAsPresent();
        final FhirVersionEnum expectedVersion = FhirVersionEnum.R4;
        when(this.globalConfiguration.getFhirVersion()).thenReturn(expectedVersion);
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenReturn(Optional.empty());

        try {
            generator.generate(this.globalConfiguration, this.vsConfiguration);
            fail("Expected a GeneratorException for a missing ValueSet resource");
        } catch (final GeneratorException e) {
            assertThat(e.getMessage(), containsString("Unable to locate resource"));
        }

        verify(this.globalConfiguration).getFhirVersion();
        verify(this.packageRegistry).getUniqueResource(is(FhirResourceType.VALUE_SET), any(URI.class));
    }

    @Test
    public void testCreateValueSetAccessorFailureDoesNotTouchAccessorsOrEmitters() throws Exception {
        final ValueSetGenerator generator = createFixture();
        this.stubEnumNameAsPresent();
        when(this.packageRegistry.getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI))
                .thenReturn(Optional.empty());

        boolean thrown = false;
        try {
            generator.generate(this.globalConfiguration, this.vsConfiguration);
        } catch (final GeneratorException e) {
            thrown = true;
        }
        assertTrue("A GeneratorException is expected", thrown);

        verify(this.accessorProvider, never()).provideValueSetAccessor(any(URI.class));
        verify(this.accessorProvider, never()).provideValueSetAccessor(any());
        verify(this.constantGenerator, never()).generateEnumConstants(any(IValueSetAccessor.class));
        verify(this.frameworkTypeLocator, never()).getCodingType();
        verify(this.codeEmitter, never()).generate(any(EnumData.class));
    }
}
