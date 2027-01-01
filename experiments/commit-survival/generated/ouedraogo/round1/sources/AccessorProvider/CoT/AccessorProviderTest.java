package de.fhlintstone.accessors;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import org.hamcrest.Matchers;

/**
 * Comprehensive JUnit 4 test suite for {@link AccessorProvider}.
 */
public class AccessorProviderTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");
    private static final URI CODE_SYSTEM_URI =
            URI.create("http://hl7.org/fhir/CodeSystem/administrative-gender");

    private IContextProvider contextProvider;
    private IPackageRegistry packageRegistry;
    private AccessorProvider provider;

    @Before
    public void setUp() {
        this.contextProvider = Mockito.mock(IContextProvider.class);
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.provider = new AccessorProvider(this.contextProvider, this.packageRegistry);
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private void givenFhirVersion(final FhirVersionEnum fhirVersion) {
        Mockito.when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
    }

    private void givenNoFhirVersion() {
        Mockito.when(this.contextProvider.getFhirVersion()).thenReturn(Optional.empty());
    }

    private void givenUniqueResource(final URI uri, final IBaseResource resource)
            throws AmbiguousResourceURIException {
        Mockito.when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.of(resource));
    }

    private void givenNoResource(final URI uri) throws AmbiguousResourceURIException {
        Mockito.when(this.packageRegistry.getUniqueResource(uri)).thenReturn(Optional.empty());
    }

    private void givenAmbiguousURI(final URI uri) throws AmbiguousResourceURIException {
        Mockito.when(this.packageRegistry.getUniqueResource(uri))
                .thenThrow(new AmbiguousResourceURIException(uri));
    }

    // ==================================================================
    // construction / value semantics
    // ==================================================================

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(this.provider);
        assertTrue(this.provider instanceof IAccessorProvider);
    }

    @Test
    public void testConstructorDoesNotValidateNullDependencies() {
        final AccessorProvider nullProvider = new AccessorProvider(null, null);
        assertNotNull(nullProvider);
        // the collaborators are dereferenced lazily, on first use
        assertThrows(NullPointerException.class,
                () -> nullProvider.provideStructureDefinitionAccessor((IBaseResource) null));
    }

    @Test
    public void testEqualsAndHashCodeWithIdenticalDependencies() {
        final AccessorProvider other =
                new AccessorProvider(this.contextProvider, this.packageRegistry);
        assertEquals(this.provider, other);
        assertEquals(other, this.provider);
        assertEquals(this.provider.hashCode(), other.hashCode());
    }

    @Test
    public void testEqualsIsReflexive() {
        assertEquals(this.provider, this.provider);
    }

    @Test
    public void testNotEqualsWithDifferentContextProvider() {
        final AccessorProvider other = new AccessorProvider(
                Mockito.mock(IContextProvider.class), this.packageRegistry);
        assertNotEquals(this.provider, other);
    }

    @Test
    public void testNotEqualsWithDifferentPackageRegistry() {
        final AccessorProvider other = new AccessorProvider(
                this.contextProvider, Mockito.mock(IPackageRegistry.class));
        assertNotEquals(this.provider, other);
    }

    @Test
    public void testNotEqualsWithNullAndForeignType() {
        assertNotEquals(this.provider, null);
        assertNotEquals(this.provider, new Object());
        assertNull(this.provider.equals(null) ? Boolean.TRUE : null);
    }

    @Test
    public void testToStringIsNotNull() {
        assertNotNull(this.provider.toString());
    }

    // ==================================================================
    // provideStructureDefinitionAccessor(IBaseResource)
    // ==================================================================

    @Test
    public void testProvideStructureDefinitionAccessorWithR4Resource() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IStructureDefinitionAccessor accessor =
                this.provider.provideStructureDefinitionAccessor(new StructureDefinition());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithR4BResource() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IStructureDefinitionAccessor accessor = this.provider
                .provideStructureDefinitionAccessor(new org.hl7.fhir.r4b.model.StructureDefinition());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithR5Resource() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IStructureDefinitionAccessor accessor = this.provider
                .provideStructureDefinitionAccessor(new org.hl7.fhir.r5.model.StructureDefinition());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithWrongTypeUnderR4() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider.provideStructureDefinitionAccessor(new Patient()));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r4.model.Patient"));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithWrongTypeUnderR4B() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider
                        .provideStructureDefinitionAccessor(new org.hl7.fhir.r4b.model.Patient()));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4b.model.StructureDefinition"));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4b.model.Patient"));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithWrongTypeUnderR5() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider
                        .provideStructureDefinitionAccessor(new org.hl7.fhir.r5.model.Patient()));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r5.model.StructureDefinition"));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r5.model.Patient"));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithCrossVersionResource() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider
                        .provideStructureDefinitionAccessor(new org.hl7.fhir.r5.model.StructureDefinition()));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r5.model.StructureDefinition"));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithUnsupportedFhirVersion() {
        givenFhirVersion(FhirVersionEnum.DSTU3);
        assertThrows(UnsupportedFHIRVersionException.class,
                () -> this.provider.provideStructureDefinitionAccessor(new StructureDefinition()));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithoutFhirVersion() {
        givenNoFhirVersion();
        assertThrows(NoSuchElementException.class,
                () -> this.provider.provideStructureDefinitionAccessor(new StructureDefinition()));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithNullResource() {
        givenFhirVersion(FhirVersionEnum.R4);
        assertThrows(NullPointerException.class,
                () -> this.provider.provideStructureDefinitionAccessor((IBaseResource) null));
    }

    @Test
    public void testProvideStructureDefinitionAccessorResolvesFhirVersionOnEachCall() {
        givenFhirVersion(FhirVersionEnum.R4);
        this.provider.provideStructureDefinitionAccessor(new StructureDefinition());
        this.provider.provideStructureDefinitionAccessor(new StructureDefinition());
        Mockito.verify(this.contextProvider, Mockito.times(2)).getFhirVersion();
    }

    @Test
    public void testProvideStructureDefinitionAccessorRecoversAfterMissingFhirVersion() {
        Mockito.when(this.contextProvider.getFhirVersion())
                .thenReturn(Optional.empty(), Optional.of(FhirVersionEnum.R4));
        assertThrows(NoSuchElementException.class,
                () -> this.provider.provideStructureDefinitionAccessor(new StructureDefinition()));
        assertNotNull(this.provider.provideStructureDefinitionAccessor(new StructureDefinition()));
    }

    // ==================================================================
    // provideStructureDefinitionAccessor(URI)
    // ==================================================================

    @Test
    public void testProvideStructureDefinitionAccessorWithResolvableURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenUniqueResource(STRUCTURE_DEFINITION_URI, new StructureDefinition());

        final IStructureDefinitionAccessor accessor =
                this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);

        assertNotNull(accessor);
        Mockito.verify(this.packageRegistry, Mockito.times(1))
                .getUniqueResource(STRUCTURE_DEFINITION_URI);
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithR4BURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4B);
        givenUniqueResource(STRUCTURE_DEFINITION_URI,
                new org.hl7.fhir.r4b.model.StructureDefinition());
        assertNotNull(this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithR5URI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R5);
        givenUniqueResource(STRUCTURE_DEFINITION_URI,
                new org.hl7.fhir.r5.model.StructureDefinition());
        assertNotNull(this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithUnresolvableURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenNoResource(STRUCTURE_DEFINITION_URI);

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));

        assertThat(thrown.getMessage(), Matchers.containsString("cannot be resolved"));
        assertThat(thrown.getMessage(), Matchers.containsString(STRUCTURE_DEFINITION_URI.toString()));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithAmbiguousURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenAmbiguousURI(STRUCTURE_DEFINITION_URI);

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));

        assertThat(thrown.getMessage(), Matchers.containsString("is not unique"));
        assertThat(thrown.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
        assertEquals(STRUCTURE_DEFINITION_URI,
                ((AmbiguousResourceURIException) thrown.getCause()).getURI());
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithNullURI() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource((URI) null))
                .thenReturn(Optional.empty());

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideStructureDefinitionAccessor((URI) null));

        assertThat(thrown.getMessage(), Matchers.containsString("cannot be resolved"));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithURIResolvingToWrongType() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenUniqueResource(STRUCTURE_DEFINITION_URI, new ValueSet());

        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));

        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithURIAndUnsupportedVersion() throws Exception {
        givenFhirVersion(FhirVersionEnum.DSTU3);
        givenUniqueResource(STRUCTURE_DEFINITION_URI, new StructureDefinition());

        assertThrows(UnsupportedFHIRVersionException.class,
                () -> this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithURIAndMissingVersion() throws Exception {
        givenNoFhirVersion();
        givenUniqueResource(STRUCTURE_DEFINITION_URI, new StructureDefinition());

        assertThrows(NoSuchElementException.class,
                () -> this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI));
    }

    // ==================================================================
    // provideValueSetAccessor(IBaseResource)
    // ==================================================================

    @Test
    public void testProvideValueSetAccessorWithR4Resource() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IValueSetAccessor accessor =
                this.provider.provideValueSetAccessor(new ValueSet());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideValueSetAccessorWithR4BResource() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IValueSetAccessor accessor = this.provider
                .provideValueSetAccessor(new org.hl7.fhir.r4b.model.ValueSet());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideValueSetAccessorWithR5Resource() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IValueSetAccessor accessor = this.provider
                .provideValueSetAccessor(new org.hl7.fhir.r5.model.ValueSet());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideValueSetAccessorWithWrongTypeUnderR4() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider.provideValueSetAccessor(new StructureDefinition()));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r4.model.ValueSet"));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
    }

    @Test
    public void testProvideValueSetAccessorWithWrongTypeUnderR4B() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider
                        .provideValueSetAccessor(new org.hl7.fhir.r4b.model.CodeSystem()));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r4b.model.ValueSet"));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4b.model.CodeSystem"));
    }

    @Test
    public void testProvideValueSetAccessorWithWrongTypeUnderR5() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider
                        .provideValueSetAccessor(new org.hl7.fhir.r5.model.StructureDefinition()));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r5.model.ValueSet"));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r5.model.StructureDefinition"));
    }

    @Test
    public void testProvideValueSetAccessorWithUnsupportedFhirVersion() {
        givenFhirVersion(FhirVersionEnum.DSTU3);
        assertThrows(UnsupportedFHIRVersionException.class,
                () -> this.provider.provideValueSetAccessor(new ValueSet()));
    }

    @Test
    public void testProvideValueSetAccessorWithoutFhirVersion() {
        givenNoFhirVersion();
        assertThrows(NoSuchElementException.class,
                () -> this.provider.provideValueSetAccessor(new ValueSet()));
    }

    @Test
    public void testProvideValueSetAccessorWithNullResource() {
        givenFhirVersion(FhirVersionEnum.R4);
        assertThrows(NullPointerException.class,
                () -> this.provider.provideValueSetAccessor((IBaseResource) null));
    }

    // ==================================================================
    // provideValueSetAccessor(URI)
    // ==================================================================

    @Test
    public void testProvideValueSetAccessorWithResolvableURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenUniqueResource(VALUE_SET_URI, new ValueSet());

        final IValueSetAccessor accessor = this.provider.provideValueSetAccessor(VALUE_SET_URI);

        assertNotNull(accessor);
        Mockito.verify(this.packageRegistry, Mockito.times(1)).getUniqueResource(VALUE_SET_URI);
    }

    @Test
    public void testProvideValueSetAccessorWithR5URI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R5);
        givenUniqueResource(VALUE_SET_URI, new org.hl7.fhir.r5.model.ValueSet());
        assertNotNull(this.provider.provideValueSetAccessor(VALUE_SET_URI));
    }

    @Test
    public void testProvideValueSetAccessorWithUnresolvableURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenNoResource(VALUE_SET_URI);

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideValueSetAccessor(VALUE_SET_URI));

        assertThat(thrown.getMessage(), Matchers.containsString("cannot be resolved"));
        assertThat(thrown.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
    }

    @Test
    public void testProvideValueSetAccessorWithAmbiguousURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenAmbiguousURI(VALUE_SET_URI);

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideValueSetAccessor(VALUE_SET_URI));

        assertThat(thrown.getMessage(), Matchers.containsString("is not unique"));
        assertThat(thrown.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
    }

    @Test
    public void testProvideValueSetAccessorWithURIResolvingToWrongType() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenUniqueResource(VALUE_SET_URI, new CodeSystem());

        assertThrows(IllegalArgumentException.class,
                () -> this.provider.provideValueSetAccessor(VALUE_SET_URI));
    }

    @Test
    public void testProvideValueSetAccessorWithURIAndUnsupportedVersion() throws Exception {
        givenFhirVersion(FhirVersionEnum.DSTU3);
        givenUniqueResource(VALUE_SET_URI, new ValueSet());

        assertThrows(UnsupportedFHIRVersionException.class,
                () -> this.provider.provideValueSetAccessor(VALUE_SET_URI));
    }

    // ==================================================================
    // provideCodeSystemAccessor(IBaseResource)
    // ==================================================================

    @Test
    public void testProvideCodeSystemAccessorWithR4Resource() {
        givenFhirVersion(FhirVersionEnum.R4);
        final ICodeSystemAccessor accessor = this.provider.provideCodeSystemAccessor(new CodeSystem());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorWithR4BResource() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final ICodeSystemAccessor accessor = this.provider
                .provideCodeSystemAccessor(new org.hl7.fhir.r4b.model.CodeSystem());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorWithR5Resource() {
        givenFhirVersion(FhirVersionEnum.R5);
        final ICodeSystemAccessor accessor = this.provider
                .provideCodeSystemAccessor(new org.hl7.fhir.r5.model.CodeSystem());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorWithWrongTypeUnderR4() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider.provideCodeSystemAccessor(new ValueSet()));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4.model.CodeSystem"));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r4.model.ValueSet"));
    }

    @Test
    public void testProvideCodeSystemAccessorWithWrongTypeUnderR4B() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider
                        .provideCodeSystemAccessor(new org.hl7.fhir.r4b.model.ValueSet()));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4b.model.CodeSystem"));
        assertThat(thrown.getMessage(),
                Matchers.containsString("org.hl7.fhir.r4b.model.ValueSet"));
    }

    @Test
    public void testProvideCodeSystemAccessorWithWrongTypeUnderR5() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> this.provider
                        .provideCodeSystemAccessor(new org.hl7.fhir.r5.model.Patient()));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r5.model.CodeSystem"));
        assertThat(thrown.getMessage(), Matchers.containsString("org.hl7.fhir.r5.model.Patient"));
    }

    @Test
    public void testProvideCodeSystemAccessorWithUnsupportedFhirVersion() {
        givenFhirVersion(FhirVersionEnum.DSTU3);
        assertThrows(UnsupportedFHIRVersionException.class,
                () -> this.provider.provideCodeSystemAccessor(new CodeSystem()));
    }

    @Test
    public void testProvideCodeSystemAccessorWithoutFhirVersion() {
        givenNoFhirVersion();
        assertThrows(NoSuchElementException.class,
                () -> this.provider.provideCodeSystemAccessor(new CodeSystem()));
    }

    @Test
    public void testProvideCodeSystemAccessorWithNullResource() {
        givenFhirVersion(FhirVersionEnum.R4);
        assertThrows(NullPointerException.class,
                () -> this.provider.provideCodeSystemAccessor((IBaseResource) null));
    }

    // ==================================================================
    // provideCodeSystemAccessor(URI)
    // ==================================================================

    @Test
    public void testProvideCodeSystemAccessorWithResolvableURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenUniqueResource(CODE_SYSTEM_URI, new CodeSystem());

        final ICodeSystemAccessor accessor = this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI);

        assertNotNull(accessor);
        Mockito.verify(this.packageRegistry, Mockito.times(1))
                .getUniqueResource(CODE_SYSTEM_URI);
    }

    @Test
    public void testProvideCodeSystemAccessorWithR4BURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4B);
        givenUniqueResource(CODE_SYSTEM_URI, new org.hl7.fhir.r4b.model.CodeSystem());
        assertNotNull(this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI));
    }

    @Test
    public void testProvideCodeSystemAccessorWithUnresolvableURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenNoResource(CODE_SYSTEM_URI);

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI));

        assertThat(thrown.getMessage(), Matchers.containsString("cannot be resolved"));
        assertThat(thrown.getMessage(), Matchers.containsString(CODE_SYSTEM_URI.toString()));
    }

    @Test
    public void testProvideCodeSystemAccessorWithAmbiguousURI() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenAmbiguousURI(CODE_SYSTEM_URI);

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI));

        assertThat(thrown.getMessage(), Matchers.containsString("is not unique"));
        assertThat(thrown.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
        assertEquals(CODE_SYSTEM_URI,
                ((AmbiguousResourceURIException) thrown.getCause()).getURI());
    }

    @Test
    public void testProvideCodeSystemAccessorWithNullURI() throws Exception {
        Mockito.when(this.packageRegistry.getUniqueResource((URI) null))
                .thenThrow(new AmbiguousResourceURIException(null));

        final UnresolvableURIException thrown = assertThrows(UnresolvableURIException.class,
                () -> this.provider.provideCodeSystemAccessor((URI) null));

        assertThat(thrown.getMessage(), Matchers.containsString("is not unique"));
    }

    @Test
    public void testProvideCodeSystemAccessorWithURIResolvingToWrongType() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        givenUniqueResource(CODE_SYSTEM_URI, new StructureDefinition());

        assertThrows(IllegalArgumentException.class,
                () -> this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI));
    }

    @Test
    public void testProvideCodeSystemAccessorWithURIAndMissingVersion() throws Exception {
        givenNoFhirVersion();
        givenUniqueResource(CODE_SYSTEM_URI, new CodeSystem());

        assertThrows(NoSuchElementException.class,
                () -> this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI));
    }
}
