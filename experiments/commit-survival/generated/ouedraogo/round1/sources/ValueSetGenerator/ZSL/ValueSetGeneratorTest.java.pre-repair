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
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.Optional;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

/**
 * Test fixture for {@link ValueSetGenerator}.
 */
public class ValueSetGeneratorTest {

    private static final URI VALUE_SET_URI = URI.create("http://hl7.org/fhir/ValueSet/test-value-set");
    private static final FhirVersionEnum FHIR_VERSION = FhirVersionEnum.R4;
    private static final FhirVersionEnum OTHER_FHIR_VERSION = FhirVersionEnum.DSTU2;

    private IPackageRegistry packageRegistry;
    private IAccessorProvider accessorProvider;
    private IFrameworkTypeLocator frameworkTypeLocator;
    private IGeneratedTypeNameRegistry generatedTypeNameRegistry;
    private IConstantGenerator constantGenerator;
    private ICodeEmitter codeEmitter;
    private ProcessConfiguration processConfiguration;
    private ValueSetEnumConfiguration valueSetConfiguration;
    private ValueSetGenerator generator;

    @Before
    public void setUp() {
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.accessorProvider = Mockito.mock(IAccessorProvider.class);
        this.frameworkTypeLocator = Mockito.mock(IFrameworkTypeLocator.class);
        this.generatedTypeNameRegistry = Mockito.mock(IGeneratedTypeNameRegistry.class);
        this.constantGenerator = Mockito.mock(IConstantGenerator.class);
        this.codeEmitter = Mockito.mock(ICodeEmitter.class);
        this.processConfiguration = Mockito.mock(ProcessConfiguration.class);
        this.valueSetConfiguration = Mockito.mock(ValueSetEnumConfiguration.class);
        this.generator = createGenerator(this.accessorProvider);
    }

    @Test
    public void testGeneratorImplementsIValueSetGenerator() {
        assertThat(this.generator, Matchers.instanceOf(IValueSetGenerator.class));
        assertNotNull(this.generator);
    }

    @Test
    public void testConstructorAssignsAllCollaborators() throws Exception {
        assertThat(readFieldValue("packageRegistry"), Matchers.sameInstance(this.packageRegistry));
        assertThat(readFieldValue("accessorProvider"), Matchers.sameInstance(this.accessorProvider));
        assertThat(readFieldValue("frameworkTypeLocator"), Matchers.sameInstance(this.frameworkTypeLocator));
        assertThat(readFieldValue("generatedTypeNameRegistry"),
                Matchers.sameInstance(this.generatedTypeNameRegistry));
        assertThat(readFieldValue("constantGenerator"), Matchers.sameInstance(this.constantGenerator));
        assertThat(readFieldValue("codeEmitter"), Matchers.sameInstance(this.codeEmitter));
    }

    @Test
    public void testGenerateDoesNothingWhenNoEnumNameIsRegistered() throws Exception {
        Mockito.when(this.generatedTypeNameRegistry.getEnumName(Mockito.<URI>any()))
                .thenReturn(Optional.empty());

        this.generator.generate(this.processConfiguration, this.valueSetConfiguration);

        Mockito.verify(this.generatedTypeNameRegistry).getEnumName(Mockito.<URI>any());
        Mockito.verify(this.packageRegistry, Mockito.never())
                .getUniqueResource(Mockito.eq(FhirResourceType.VALUE_SET), Mockito.<URI>any());
        Mockito.verify(this.constantGenerator, Mockito.never())
                .generateEnumConstants(Mockito.<IValueSetAccessor>any());
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.<EnumData>any());
    }

    @Test
    public void testGenerateEmitsEnumCodeWhenEnumNameIsRegistered() throws Exception {
        final Object enumName = createGeneratedEnumName();
        Mockito.doReturn(Optional.of(enumName))
                .when(this.generatedTypeNameRegistry).getEnumName(Mockito.<URI>any());
        Mockito.when(this.processConfiguration.getFhirVersion()).thenReturn(FHIR_VERSION);
        Mockito.when(this.valueSetConfiguration.getValueSet()).thenReturn(VALUE_SET_URI);

        final Object resource = createValueSetResourceMock(FHIR_VERSION);
        Mockito.doReturn(Optional.of(resource)).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        final IValueSetAccessor valueSetAccessor = Mockito.mock(IValueSetAccessor.class);
        Mockito.when(valueSetAccessor.getName()).thenReturn(Optional.of("Test ValueSet"));
        Mockito.when(valueSetAccessor.getUrl()).thenReturn(Optional.of(VALUE_SET_URI.toString()));
        Mockito.when(valueSetAccessor.getDescription()).thenReturn(Optional.of("A test value set"));

        Mockito.when(this.constantGenerator.generateEnumConstants(valueSetAccessor))
                .thenReturn(ImmutableList.of());

        final ValueSetGenerator testee = createGenerator(createAccessorProvider(valueSetAccessor));
        testee.generate(this.processConfiguration, this.valueSetConfiguration);

        Mockito.verify(this.generatedTypeNameRegistry).getEnumName(VALUE_SET_URI);
        Mockito.verify(this.constantGenerator).generateEnumConstants(valueSetAccessor);
        Mockito.verify(this.frameworkTypeLocator).getCodingType();
        Mockito.verify(this.codeEmitter).generate(Mockito.<EnumData>any());
        Mockito.verifyNoMoreInteractions(this.codeEmitter);
    }

    @Test
    public void testGenerateThrowsExceptionWhenValueSetResourceIsMissing() throws Exception {
        registerEnumName();
        Mockito.when(this.processConfiguration.getFhirVersion()).thenReturn(FHIR_VERSION);
        Mockito.when(this.valueSetConfiguration.getValueSet()).thenReturn(VALUE_SET_URI);
        Mockito.doReturn(Optional.empty()).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            this.generator.generate(this.processConfiguration, this.valueSetConfiguration);
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException e) {
            assertEquals(String.format("Unable to locate resource for ValueSet URI %s", VALUE_SET_URI),
                    e.getMessage());
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.<EnumData>any());
    }

    @Test
    public void testGenerateWrapsAmbiguousResourceUriException() throws Exception {
        registerEnumName();
        Mockito.when(this.processConfiguration.getFhirVersion()).thenReturn(FHIR_VERSION);
        Mockito.when(this.valueSetConfiguration.getValueSet()).thenReturn(VALUE_SET_URI);
        Mockito.doThrow(new AmbiguousResourceURIException(VALUE_SET_URI)).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            this.generator.generate(this.processConfiguration, this.valueSetConfiguration);
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException e) {
            assertEquals(String.format("The ValueSet URI %s is ambiguous", VALUE_SET_URI), e.getMessage());
            assertTrue(Matchers.instanceOf(AmbiguousResourceURIException.class), e.getCause());
        }

        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.<EnumData>any());
    }

    @Test
    public void testGenerateThrowsExceptionOnFhirVersionMismatch() throws Exception {
        registerEnumName();
        Mockito.when(this.processConfiguration.getFhirVersion()).thenReturn(FHIR_VERSION);
        Mockito.when(this.valueSetConfiguration.getValueSet()).thenReturn(VALUE_SET_URI);

        final Object resource = createValueSetResourceMock(OTHER_FHIR_VERSION);
        Mockito.doReturn(Optional.of(resource)).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            this.generator.generate(this.processConfiguration, this.valueSetConfiguration);
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException e) {
            assertEquals(String.format("FHIR version mismatch for ValueSet URI %s", VALUE_SET_URI),
                    e.getMessage());
        }

        Mockito.verify(this.constantGenerator, Mockito.never())
                .generateEnumConstants(Mockito.<IValueSetAccessor>any());
        Mockito.verify(this.codeEmitter, Mockito.never()).generate(Mockito.<EnumData>any());
    }

    @Test
    public void testCreateValueSetAccessorReturnsProvidedAccessor() throws Throwable {
        final Object resource = createValueSetResourceMock(FHIR_VERSION);
        Mockito.doReturn(Optional.of(resource)).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        final IValueSetAccessor expectedAccessor = Mockito.mock(IValueSetAccessor.class);
        final ValueSetGenerator testee = createGenerator(createAccessorProvider(expectedAccessor));

        final IValueSetAccessor result = invokeCreateValueSetAccessor(testee, FHIR_VERSION, VALUE_SET_URI);

        assertThat(result, Matchers.sameInstance(expectedAccessor));
    }

    @Test
    public void testCreateValueSetAccessorThrowsIfResourceIsMissing() throws Throwable {
        Mockito.doReturn(Optional.empty()).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            invokeCreateValueSetAccessor(this.generator, FHIR_VERSION, VALUE_SET_URI);
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException e) {
            assertEquals(String.format("Unable to locate resource for ValueSet URI %s", VALUE_SET_URI),
                    e.getMessage());
        }
    }

    @Test
    public void testCreateValueSetAccessorThrowsOnFhirVersionMismatch() throws Throwable {
        final Object resource = createValueSetResourceMock(OTHER_FHIR_VERSION);
        Mockito.doReturn(Optional.of(resource)).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            invokeCreateValueSetAccessor(this.generator, FHIR_VERSION, VALUE_SET_URI);
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException e) {
            assertEquals(String.format("FHIR version mismatch for ValueSet URI %s", VALUE_SET_URI),
                    e.getMessage());
        }

        Mockito.verify(this.accessorProvider, Mockito.never())
                .provideValueSetAccessor(Mockito.<URI>any());
    }

    @Test
    public void testCreateValueSetAccessorWrapsAmbiguousUriException() throws Throwable {
        Mockito.doThrow(new AmbiguousResourceURIException(VALUE_SET_URI)).when(this.packageRegistry)
                .getUniqueResource(FhirResourceType.VALUE_SET, VALUE_SET_URI);

        try {
            invokeCreateValueSetAccessor(this.generator, FHIR_VERSION, VALUE_SET_URI);
            fail("Expected a GeneratorException to be thrown");
        } catch (final GeneratorException e) {
            assertEquals(String.format("The ValueSet URI %s is ambiguous", VALUE_SET_URI), e.getMessage());
            assertThat(e.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
        }
    }

    private ValueSetGenerator createGenerator(final IAccessorProvider accessorProviderToUse) {
        return new ValueSetGenerator(
                this.packageRegistry,
                accessorProviderToUse,
                this.frameworkTypeLocator,
                this.generatedTypeNameRegistry,
                this.constantGenerator,
                this.codeEmitter);
    }

    private void registerEnumName() throws Exception {
        Mockito.doReturn(Optional.of(createGeneratedEnumName()))
                .when(this.generatedTypeNameRegistry).getEnumName(Mockito.<URI>any());
    }

    /**
     * Creates an accessor provider that hands out the given value set accessor whenever a value
     * set accessor is requested for a resource (and not for a URI).
     */
    private IAccessorProvider createAccessorProvider(final IValueSetAccessor valueSetAccessor) {
        return Mockito.mock(IAccessorProvider.class, new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                if ("provideValueSetAccessor".equals(invocation.getMethod().getName())
                        && invocation.getArguments().length == 1
                        && invocation.getArguments()[0] != null
                        && !URI.class.isInstance(invocation.getArguments()[0])) {
                    return valueSetAccessor;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    /**
     * Creates a mock of the FHIR resource type used by the package registry, reporting the given
     * structure FHIR version.
     */
    private static Object createValueSetResourceMock(final FhirVersionEnum structureFhirVersion)
            throws Exception {
        final Class<?> resourceClass = resolveOptionalTypeArgument(
                IPackageRegistry.class.getMethod("getUniqueResource", FhirResourceType.class, URI.class));
        return Mockito.mock(resourceClass, new Answer<Object>() {
            @Override
            public Object answer(final InvocationOnMock invocation) throws Throwable {
                if ("getStructureFhirVersionEnum".equals(invocation.getMethod().getName())) {
                    return structureFhirVersion;
                }
                return Mockito.RETURNS_DEFAULTS.answer(invocation);
            }
        });
    }

    /**
     * Creates an instance of the generated type name returned by the type name registry.
     */
    private static Object createGeneratedEnumName() throws Exception {
        final Class<?> typeNameClass = resolveOptionalTypeArgument(
                IGeneratedTypeNameRegistry.class.getMethod("getEnumName", URI.class));
        try {
            final Method factory = typeNameClass.getMethod("get", String.class, String.class);
            return factory.invoke(null, "de.fhlintstone.generator.valueset.test", "TestValueSetEnum");
        } catch (final NoSuchMethodException e) {
            return Mockito.mock(typeNameClass);
        }
    }

    private static Class<?> resolveOptionalTypeArgument(final Method method) {
        final Type returnType = method.getGenericReturnType();
        assertThat(returnType, Matchers.instanceOf(ParameterizedType.class));
        final Type argumentType = ((ParameterizedType) returnType).getActualTypeArguments()[0];
        assertThat(argumentType, Matchers.instanceOf(Class.class));
        return (Class<?>) argumentType;
    }

    private IValueSetAccessor invokeCreateValueSetAccessor(final ValueSetGenerator testee,
            final FhirVersionEnum fhirVersion, final URI valueSetURI) throws Throwable {
        final Method method = ValueSetGenerator.class.getDeclaredMethod(
                "createValueSetAccessor", FhirVersionEnum.class, URI.class);
        method.setAccessible(true);
        try {
            return (IValueSetAccessor) method.invoke(testee, fhirVersion, valueSetURI);
        } catch (final InvocationTargetException e) {
            throw e.getTargetException();
        }
    }

    private Object readFieldValue(final String fieldName) throws Exception {
        final Field field = ValueSetGenerator.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(this.generator);
    }
}
