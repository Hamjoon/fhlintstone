package de.fhlintstone.accessors;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.net.URI;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Test;
import org.mockito.Mockito;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.packages.AmbiguousResourceURIException;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;

/**
 * Tests for {@link AccessorProvider}.
 */
public class AccessorProviderTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            URI.create("http://hl7.org/fhir/StructureDefinition/Patient");
    private static final URI VALUE_SET_URI =
            URI.create("http://hl7.org/fhir/ValueSet/administrative-gender");
    private static final URI CODE_SYSTEM_URI =
            URI.create("http://hl7.org/fhir/CodeSystem/administrative-gender");

    // ------------------------------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------------------------------

    private static IContextProvider contextProvider(final FhirVersionEnum fhirVersion) {
        final IContextProvider contextProvider = Mockito.mock(IContextProvider.class);
        Mockito.when(contextProvider.getFhirVersion())
                .thenReturn(fhirVersion == null ? Optional.<FhirVersionEnum>empty() : Optional.of(fhirVersion));
        return contextProvider;
    }

    private static IPackageRegistry packageRegistry() {
        return Mockito.mock(IPackageRegistry.class);
    }

    private static AccessorProvider provider(final FhirVersionEnum fhirVersion) {
        return new AccessorProvider(contextProvider(fhirVersion), packageRegistry());
    }

    private static AccessorProvider provider(final FhirVersionEnum fhirVersion, final IPackageRegistry registry) {
        return new AccessorProvider(contextProvider(fhirVersion), registry);
    }

    // ------------------------------------------------------------------------------------------
    // constructor / equals / hashCode
    // ------------------------------------------------------------------------------------------

    @Test
    public void testConstructorAndEquality() {
        final IContextProvider contextProvider = contextProvider(FhirVersionEnum.R4);
        final IPackageRegistry packageRegistry = packageRegistry();

        final AccessorProvider underTest = new AccessorProvider(contextProvider, packageRegistry);
        final AccessorProvider sameDependencies = new AccessorProvider(contextProvider, packageRegistry);

        assertNotNull(underTest);
        assertEquals(underTest, underTest);
        assertEquals(underTest, sameDependencies);
        assertEquals(underTest.hashCode(), sameDependencies.hashCode());

        final AccessorProvider otherRegistry =
                new AccessorProvider(contextProvider, packageRegistry());
        assertNotEquals(underTest, otherRegistry);

        final AccessorProvider otherContext =
                new AccessorProvider(contextProvider(FhirVersionEnum.R5), packageRegistry);
        assertNotEquals(underTest, otherContext);
    }

    // ------------------------------------------------------------------------------------------
    // provideStructureDefinitionAccessor(IBaseResource)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testProvideStructureDefinitionAccessorR4() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4);
        final IStructureDefinitionAccessor accessor =
                underTest.provideStructureDefinitionAccessor(new StructureDefinition());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorR4WrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4);
        try {
            underTest.provideStructureDefinitionAccessor(new ValueSet());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.StructureDefinition"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.ValueSet"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorR4B() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4B);
        final IStructureDefinitionAccessor accessor = underTest.provideStructureDefinitionAccessor(
                new org.hl7.fhir.r4b.model.StructureDefinition());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorR4BWrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4B);
        try {
            underTest.provideStructureDefinitionAccessor(new org.hl7.fhir.r4.model.StructureDefinition());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4b.model.StructureDefinition"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorR5() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R5);
        final IStructureDefinitionAccessor accessor = underTest.provideStructureDefinitionAccessor(
                new org.hl7.fhir.r5.model.StructureDefinition());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideStructureDefinitionAccessorR5WrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R5);
        try {
            underTest.provideStructureDefinitionAccessor(new org.hl7.fhir.r4b.model.StructureDefinition());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r5.model.StructureDefinition"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4b.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorUnsupportedVersion() {
        final AccessorProvider underTest = provider(FhirVersionEnum.DSTU3);
        try {
            underTest.provideStructureDefinitionAccessor(new StructureDefinition());
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            // expected
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void testProvideStructureDefinitionAccessorWithoutFhirVersion() {
        final AccessorProvider underTest = provider(null);
        underTest.provideStructureDefinitionAccessor(new StructureDefinition());
    }

    // ------------------------------------------------------------------------------------------
    // provideValueSetAccessor(IBaseResource)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testProvideValueSetAccessorR4() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4);
        final IValueSetAccessor accessor = underTest.provideValueSetAccessor(new ValueSet());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideValueSetAccessorR4WrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4);
        try {
            underTest.provideValueSetAccessor(new CodeSystem());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.ValueSet"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.CodeSystem"));
        }
    }

    @Test
    public void testProvideValueSetAccessorR4B() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4B);
        final IValueSetAccessor accessor =
                underTest.provideValueSetAccessor(new org.hl7.fhir.r4b.model.ValueSet());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideValueSetAccessorR4BWrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4B);
        try {
            underTest.provideValueSetAccessor(new org.hl7.fhir.r5.model.ValueSet());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4b.model.ValueSet"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r5.model.ValueSet"));
        }
    }

    @Test
    public void testProvideValueSetAccessorR5() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R5);
        final IValueSetAccessor accessor =
                underTest.provideValueSetAccessor(new org.hl7.fhir.r5.model.ValueSet());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideValueSetAccessorR5WrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R5);
        try {
            underTest.provideValueSetAccessor(new org.hl7.fhir.r4.model.ValueSet());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r5.model.ValueSet"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.ValueSet"));
        }
    }

    @Test
    public void testProvideValueSetAccessorUnsupportedVersion() {
        final AccessorProvider underTest = provider(FhirVersionEnum.DSTU3);
        try {
            underTest.provideValueSetAccessor(new ValueSet());
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            // expected
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void testProvideValueSetAccessorWithoutFhirVersion() {
        final AccessorProvider underTest = provider(null);
        underTest.provideValueSetAccessor(new ValueSet());
    }

    // ------------------------------------------------------------------------------------------
    // provideCodeSystemAccessor(IBaseResource)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testProvideCodeSystemAccessorR4() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4);
        final ICodeSystemAccessor accessor = underTest.provideCodeSystemAccessor(new CodeSystem());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorR4WrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4);
        try {
            underTest.provideCodeSystemAccessor(new StructureDefinition());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.CodeSystem"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorR4B() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4B);
        final ICodeSystemAccessor accessor =
                underTest.provideCodeSystemAccessor(new org.hl7.fhir.r4b.model.CodeSystem());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorR4BWrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R4B);
        try {
            underTest.provideCodeSystemAccessor(new org.hl7.fhir.r5.model.CodeSystem());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4b.model.CodeSystem"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r5.model.CodeSystem"));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorR5() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R5);
        final ICodeSystemAccessor accessor =
                underTest.provideCodeSystemAccessor(new org.hl7.fhir.r5.model.CodeSystem());
        assertNotNull(accessor);
    }

    @Test
    public void testProvideCodeSystemAccessorR5WrongType() {
        final AccessorProvider underTest = provider(FhirVersionEnum.R5);
        try {
            underTest.provideCodeSystemAccessor(new org.hl7.fhir.r4.model.CodeSystem());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r5.model.CodeSystem"));
            assertThat(e.getMessage(), containsString("org.hl7.fhir.r4.model.CodeSystem"));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorUnsupportedVersion() {
        final AccessorProvider underTest = provider(FhirVersionEnum.DSTU3);
        try {
            underTest.provideCodeSystemAccessor(new CodeSystem());
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            // expected
        }
    }

    @Test(expected = NoSuchElementException.class)
    public void testProvideCodeSystemAccessorWithoutFhirVersion() {
        final AccessorProvider underTest = provider(null);
        underTest.provideCodeSystemAccessor(new CodeSystem());
    }

    // ------------------------------------------------------------------------------------------
    // provideStructureDefinitionAccessor(URI)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testProvideStructureDefinitionAccessorByUri() throws Exception {
        final IBaseResource resource = new StructureDefinition();
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(STRUCTURE_DEFINITION_URI)).thenReturn(Optional.of(resource));

        final AccessorProvider underTest = provider(FhirVersionEnum.R4, registry);
        final IStructureDefinitionAccessor accessor =
                underTest.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
        assertNotNull(accessor);
        Mockito.verify(registry).getUniqueResource(STRUCTURE_DEFINITION_URI);
    }

    @Test
    public void testProvideStructureDefinitionAccessorByUriNotPresent() throws Exception {
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.<IBaseResource>empty());

        final AccessorProvider underTest = provider(FhirVersionEnum.R4, registry);
        try {
            underTest.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("cannot be resolved"));
            assertThat(e.getMessage(), containsString(STRUCTURE_DEFINITION_URI.toString()));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorByUriAmbiguous() throws Exception {
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenThrow(new AmbiguousResourceURIException(STRUCTURE_DEFINITION_URI));

        final AccessorProvider underTest = provider(FhirVersionEnum.R4, registry);
        try {
            underTest.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("is not unique"));
            assertTrue(e.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    // ------------------------------------------------------------------------------------------
    // provideValueSetAccessor(URI)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testProvideValueSetAccessorByUri() throws Exception {
        final IBaseResource resource = new ValueSet();
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(resource));

        final AccessorProvider underTest = provider(FhirVersionEnum.R4, registry);
        final IValueSetAccessor accessor = underTest.provideValueSetAccessor(VALUE_SET_URI);
        assertNotNull(accessor);
        Mockito.verify(registry).getUniqueResource(VALUE_SET_URI);
    }

    @Test
    public void testProvideValueSetAccessorByUriNotPresent() throws Exception {
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.<IBaseResource>empty());

        final AccessorProvider underTest = provider(FhirVersionEnum.R5, registry);
        try {
            underTest.provideValueSetAccessor(VALUE_SET_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("cannot be resolved"));
            assertThat(e.getMessage(), containsString(VALUE_SET_URI.toString()));
        }
    }

    @Test
    public void testProvideValueSetAccessorByUriAmbiguous() throws Exception {
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(VALUE_SET_URI))
                .thenThrow(new AmbiguousResourceURIException(VALUE_SET_URI));

        final AccessorProvider underTest = provider(FhirVersionEnum.R4B, registry);
        try {
            underTest.provideValueSetAccessor(VALUE_SET_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("is not unique"));
            assertTrue(e.getCause() instanceof AmbiguousResourceURIException);
        }
    }

    // ------------------------------------------------------------------------------------------
    // provideCodeSystemAccessor(URI)
    // ------------------------------------------------------------------------------------------

    @Test
    public void testProvideCodeSystemAccessorByUri() throws Exception {
        final IBaseResource resource = new CodeSystem();
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(CODE_SYSTEM_URI)).thenReturn(Optional.of(resource));

        final AccessorProvider underTest = provider(FhirVersionEnum.R4, registry);
        final ICodeSystemAccessor accessor = underTest.provideCodeSystemAccessor(CODE_SYSTEM_URI);
        assertNotNull(accessor);
        Mockito.verify(registry).getUniqueResource(CODE_SYSTEM_URI);
    }

    @Test
    public void testProvideCodeSystemAccessorByUriNotPresent() throws Exception {
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(CODE_SYSTEM_URI)).thenReturn(Optional.<IBaseResource>empty());

        final AccessorProvider underTest = provider(FhirVersionEnum.R4, registry);
        try {
            underTest.provideCodeSystemAccessor(CODE_SYSTEM_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("cannot be resolved"));
            assertThat(e.getMessage(), containsString(CODE_SYSTEM_URI.toString()));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorByUriAmbiguous() throws Exception {
        final IPackageRegistry registry = packageRegistry();
        Mockito.when(registry.getUniqueResource(CODE_SYSTEM_URI))
                .thenThrow(new AmbiguousResourceURIException(CODE_SYSTEM_URI));

        final AccessorProvider underTest = provider(FhirVersionEnum.R5, registry);
        try {
            underTest.provideCodeSystemAccessor(CODE_SYSTEM_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("is not unique"));
            assertTrue(e.getCause() instanceof AmbiguousResourceURIException);
        }
    }
}
