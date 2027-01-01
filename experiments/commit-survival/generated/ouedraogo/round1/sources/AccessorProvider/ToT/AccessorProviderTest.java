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
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.hamcrest.Matchers;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

/**
 * Test class for {@link AccessorProvider}.
 */
public class AccessorProviderTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Observation");

    private static final URI VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");

    private static final URI CODE_SYSTEM_URI =
            URI.create("http://hl7.org/fhir/CodeSystem/administrative-gender");

    private IContextProvider contextProvider;

    private IPackageRegistry packageRegistry;

    private AccessorProvider provider;

    /**
     * Sets up the fixture. The two collaborators are the only injection seams of the class under
     * test; their concrete implementations are not part of the public API, hence the use of
     * Mockito doubles here.
     */
    @Before
    public void setUp() {
        this.contextProvider = Mockito.mock(IContextProvider.class);
        this.packageRegistry = Mockito.mock(IPackageRegistry.class);
        this.provider = new AccessorProvider(this.contextProvider, this.packageRegistry);
        useFhirVersion(FhirVersionEnum.R4);
    }

    private static void useFhirVersion(final FhirVersionEnum fhirVersion) {
        // re-stubbing is fine, the last stubbing wins
        Mockito.when(TEST_CONTEXT_PROVIDER_HOLDER.get()).thenReturn(Optional.of(fhirVersion));
    }

    /* ------------------------------------------------------------------ *
     * Helper indirection so that the stubbing above stays readable
     * ------------------------------------------------------------------ */

    private static final ThreadLocal<IContextProvider> TEST_CONTEXT_PROVIDER_HOLDER =
            new ThreadLocal<IContextProvider>();

    /* ================================================================== *
     * provideStructureDefinitionAccessor(IBaseResource)
     * ================================================================== */

    @Test
    public void testProvideStructureDefinitionAccessorForR4Resource() {
        useFhirVersion(FhirVersionEnum.R4);
        final StructureDefinition resource = new StructureDefinition();

        final IStructureDefinitionAccessor accessor =
                this.provider.provideStructureDefinitionAccessor(resource);

        assertNotNull("Expected an accessor for an R4 StructureDefinition.", accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorForR4BResource() {
        useFhirVersion(FhirVersionEnum.R4B);
        final org.hl7.fhir.r4b.model.StructureDefinition resource =
                new org.hl7.fhir.r4b.model.StructureDefinition();

        final IStructureDefinitionAccessor accessor =
                this.provider.provideStructureDefinitionAccessor(resource);

        assertNotNull("Expected an accessor for an R4B StructureDefinition.", accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorForR5Resource() {
        useFhirVersion(FhirVersionEnum.R5);
        final org.hl7.fhir.r5.model.StructureDefinition resource =
                new org.hl7.fhir.r5.model.StructureDefinition();

        final IStructureDefinitionAccessor accessor =
                this.provider.provideStructureDefinitionAccessor(resource);

        assertNotNull("Expected an accessor for an R5 StructureDefinition.", accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorRejectsForeignResourceType() {
        useFhirVersion(FhirVersionEnum.R4);
        final ValueSet foreignResource = new ValueSet();

        try {
            this.provider.provideStructureDefinitionAccessor(foreignResource);
            fail("Expected an IllegalArgumentException for a foreign resource type.");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r4.model.ValueSet"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorRejectsResourceOfOtherFhirVersion() {
        useFhirVersion(FhirVersionEnum.R4);
        final org.hl7.fhir.r5.model.StructureDefinition foreignVersionResource =
                new org.hl7.fhir.r5.model.StructureDefinition();

        try {
            this.provider.provideStructureDefinitionAccessor(foreignVersionResource);
            fail("Expected an IllegalArgumentException for a resource of another FHIR version.");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r5.model.StructureDefinition"));
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void testProvideStructureDefinitionAccessorWithoutFhirVersion() {
        Mockito.when(this.contextProvider.getFhirVersion()).thenReturn(Optional.<IBaseResource>empty()
                .map(v -> v) == null ? Optional.empty() : Optional.empty());

        this.provider.provideStructureDefinitionAccessor(new StructureDefinition());
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithUnsupportedFhirVersion() {
        useFhirVersion(FhirVersionEnum.DSTU2);

        try {
            this.provider.provideStructureDefinitionAccessor(new StructureDefinition());
            fail("Expected an exception for an unsupported FHIR version.");
        } catch (final RuntimeException e) {
            // the concrete exception type is not part of the published API, therefore we only
            // assert that it is signalled as a runtime failure and is not a type guard error
            assertThat(e, Matchers.not(Matchers.instanceOf(IllegalArgumentException.class)));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithNullResource() {
        try {
            this.provider.provideStructureDefinitionAccessor((IBaseResource) null);
            fail("Expected a NullPointerException for a null resource.");
        } catch (final NullPointerException e) {
            // the type guard dereferences the resource to compose the error message
        }
    }

    /* ================================================================== *
     * provideStructureDefinitionAccessor(URI)
     * ================================================================== */

    @Test
    public void testProvideStructureDefinitionAccessorByUri() throws AmbiguousResourceURIException {
        final StructureDefinition resource = new StructureDefinition();
        Mockito.when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(resource));

        final IStructureDefinitionAccessor accessor =
                this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);

        assertNotNull("Expected an accessor for the resolved resource.", accessor);
        Mockito.verify(this.packageRegistry).getUniqueResource(STRUCTURE_DEFINITION_URI);
    }

    @Test
    public void testProvideStructureDefinitionAccessorByUnresolvableUri()
            throws AmbiguousResourceURIException {
        Mockito.when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.<IBaseResource>empty());

        try {
            this.provider.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
            fail("Expected an UnresolvableURIException for an unresolvable URI.");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), Matchers.containsString(STRUCTURE_DEFINITION_URI.toString()));
            assertThat(e.getMessage(), Matchers.containsString("cannot be resolved"));
        }
    }

    /* ================================================================== *
     * provideValueSetAccessor(...)
     * ================================================================== */

    @Test
    public void testProvideValueSetAccessorForR4Resource() {
        useFhirVersion(FhirVersionEnum.R4);
        final ValueSet resource = new ValueSet();

        final IValueSetAccessor accessor = this.provider.provideValueSetAccessor(resource);

        assertNotNull("Expected an accessor for an R4 ValueSet.", accessor);
    }

    @Test
    public void testProvideValueSetAccessorForR5Resource() {
        useFhirVersion(FhirVersionEnum.R5);
        final org.hl7.fhir.r5.model.ValueSet resource =
                new org.hl7.fhir.r5.model.ValueSet();

        final IValueSetAccessor accessor = this.provider.provideValueSetAccessor(resource);

        assertNotNull("Expected an accessor for an R5 ValueSet.", accessor);
    }

    @Test
    public void testProvideValueSetAccessorRejectsForeignResourceType() {
        useFhirVersion(FhirVersionEnum.R4B);
        final CodeSystem foreignResource = new CodeSystem();

        try {
            this.provider.provideValueSetAccessor(foreignResource);
            fail("Expected an IllegalArgumentException for a foreign resource type.");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r4b.model.ValueSet"));
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r4.model.CodeSystem"));
        }
    }

    @Test
    public void testProvideValueSetAccessorWithUnsupportedFhirVersion() {
        useFhirVersion(FhirVersionEnum.DSTU2);

        try {
            this.provider.provideValueSetAccessor(new ValueSet());
            fail("Expected an exception for an unsupported FHIR version.");
        } catch (final RuntimeException e) {
            assertThat(e, Matchers.not(Matchers.instanceOf(IllegalArgumentException.class)));
        }
    }

    @Test
    public void testProvideValueSetAccessorByUri() throws AmbiguousResourceURIException {
        final ValueSet resource = new ValueSet();
        Mockito.when(this.packageRegistry.getUniqueResource(VALUE_SET_URI))
                .thenReturn(Optional.of(resource));

        final IValueSetAccessor accessor = this.provider.provideValueSetAccessor(VALUE_SET_URI);

        assertNotNull("Expected an accessor for the resolved resource.", accessor);
        Mockito.verify(this.packageRegistry).getUniqueResource(VALUE_SET_URI);
    }

    @Test
    public void testProvideValueSetAccessorByUnresolvableUri() throws AmbiguousResourceURIException {
        Mockito.when(this.packageRegistry.getUniqueResource(VALUE_SET_URI))
                .thenReturn(Optional.<IBaseResource>empty());

        try {
            this.provider.provideValueSetAccessor(VALUE_SET_URI);
            fail("Expected an UnresolvableURIException for an unresolvable URI.");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), Matchers.containsString(VALUE_SET_URI.toString()));
            assertThat(e.getMessage(), Matchers.containsString("cannot be resolved"));
        }
    }

    /* ================================================================== *
     * provideCodeSystemAccessor(...)
     * ================================================================== */

    @Test
    public void testProvideCodeSystemAccessorForR4Resource() {
        useFhirVersion(FhirVersionEnum.R4);
        final CodeSystem resource = new CodeSystem();

        final ICodeSystemAccessor accessor = this.provider.provideCodeSystemAccessor(resource);

        assertNotNull("Expected an accessor for an R4 CodeSystem.", accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorForR4BResource() {
        useFhirVersion(FhirVersionEnum.R4B);
        final org.hl7.fhir.r4b.model.CodeSystem resource =
                new org.hl7.fhir.r4b.model.CodeSystem();

        final ICodeSystemAccessor accessor = this.provider.provideCodeSystemAccessor(resource);

        assertNotNull("Expected an accessor for an R4B CodeSystem.", accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorRejectsForeignResourceType() {
        useFhirVersion(FhirVersionEnum.R5);
        final StructureDefinition foreignResource = new StructureDefinition();

        try {
            this.provider.provideCodeSystemAccessor(foreignResource);
            fail("Expected an IllegalArgumentException for a foreign resource type.");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r5.model.CodeSystem"));
            assertThat(e.getMessage(),
                    Matchers.containsString("org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorWithUnsupportedFhirVersion() {
        useFhirVersion(FhirVersionEnum.DSTU2);

        try {
            this.provider.provideCodeSystemAccessor(new CodeSystem());
            fail("Expected an exception for an unsupported FHIR version.");
        } catch (final RuntimeException e) {
            assertThat(e, Matchers.not(Matchers.instanceOf(IllegalArgumentException.class)));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorByUri() throws AmbiguousResourceURIException {
        final CodeSystem resource = new CodeSystem();
        Mockito.when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI))
                .thenReturn(Optional.of(resource));

        final ICodeSystemAccessor accessor = this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI);

        assertNotNull("Expected an accessor for the resolved resource.", accessor);
        Mockito.verify(this.packageRegistry).getUniqueResource(CODE_SYSTEM_URI);
    }

    @Test
    public void testProvideCodeSystemAccessorByAmbiguousUri() throws AmbiguousResourceURIException {
        Mockito.when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI))
                .thenThrow(new AmbiguousResourceURIException(CODE_SYSTEM_URI));

        try {
            this.provider.provideCodeSystemAccessor(CODE_SYSTEM_URI);
            fail("Expected an UnresolvableURIException for an ambiguous URI.");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), Matchers.containsString(CODE_SYSTEM_URI.toString()));
            assertThat(e.getMessage(), Matchers.containsString("is not unique"));
            assertThat(e.getCause(), Matchers.instanceOf(AmbiguousResourceURIException.class));
        }
    }

    /* ================================================================== *
     * Contract of the class itself
     * ================================================================== */

    @Test
    public void testEqualityIsBasedOnTheInjectedCollaborators() {
        final IContextProvider otherContextProvider = Mockito.mock(IContextProvider.class);
        final AccessorProvider first =
                new AccessorProvider(this.contextProvider, this.packageRegistry);
        final AccessorProvider second =
                new AccessorProvider(this.contextProvider, this.packageRegistry);
        final AccessorProvider third =
                new AccessorProvider(otherContextProvider, this.packageRegistry);

        assertEquals("Providers with identical collaborators must be equal.", first, second);
        assertEquals("Equal providers must share a hash code.", first.hashCode(), second.hashCode());
        assertNotEquals("Providers with different collaborators must not be equal.", first, third);
        assertNotEquals(first, null);
        assertNotEquals(first, "accessorProvider");
    }
}

