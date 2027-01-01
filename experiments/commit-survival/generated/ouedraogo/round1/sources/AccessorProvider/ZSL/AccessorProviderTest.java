/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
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
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.PublicationStatus;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.ValueSet;
import org.junit.Before;
import org.junit.Test;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link AccessorProvider}.
 */
public class AccessorProviderTest {

    private static final URI STRUCTURE_DEFINITION_URI =
            new URI("http://example.org/StructureDefinition/test-patient");

    private static final URI VALUE_SET_URI = new URI("http://example.org/ValueSet/test-valueset");

    private static final URI CODE_SYSTEM_URI = new URI("http://example.org/CodeSystem/test-codesystem");

    private IContextProvider contextProvider;

    private IPackageRegistry packageRegistry;

    private AccessorProvider testFixture;

    @Before
    public void setUp() {
        this.contextProvider = mock(IContextProvider.class);
        this.packageRegistry = mock(IPackageRegistry.class);
        this.testFixture = new AccessorProvider(this.contextProvider, this.packageRegistry);
    }

    private void givenFhirVersion(final FhirVersionEnum fhirVersion) {
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(fhirVersion));
    }

    private void givenNoFhirVersion() {
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.<FhirVersionEnum>empty());
    }

    private static StructureDefinition newR4StructureDefinition() {
        final var result = new StructureDefinition();
        result.setId("test-patient");
        result.setUrl("http://example.org/StructureDefinition/test-patient");
        result.setName("TestPatient");
        result.setKind(StructureDefinition.StructureDefinitionKind.COMPLEX_TYPE);
        result.setType("Patient");
        result.setBaseDefinition("DomainResource");
        return result;
    }

    private static ValueSet newR4ValueSet() {
        final var result = new ValueSet();
        result.setId("test-valueset");
        result.setUrl("http://example.org/ValueSet/test-valueset");
        result.setName("TestValueSet");
        result.setStatus(Enumeration.of(PublicationStatus.ACTIVE));
        return result;
    }

    private static CodeSystem newR4CodeSystem() {
        final var result = new CodeSystem();
        result.setId("test-codesystem");
        result.setUrl("http://example.org/CodeSystem/test-codesystem");
        result.setName("TestCodeSystem");
        result.setStatus(Enumeration.of(PublicationStatus.ACTIVE));
        return result;
    }

    // ------------------------------------------------------------------
    // Constructor / value semantics
    // ------------------------------------------------------------------

    @Test
    public void testTwoProvidersWithSameCollaboratorsAreEqual() {
        final var first = new AccessorProvider(this.contextProvider, this.packageRegistry);
        final var second = new AccessorProvider(this.contextProvider, this.packageRegistry);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void testProviderWithDifferentPackageRegistryIsNotEqual() {
        final var first = new AccessorProvider(this.contextProvider, this.packageRegistry);
        final var second = new AccessorProvider(this.contextProvider, mock(IPackageRegistry.class));

        assertNotEquals(first, second);
    }

    @Test
    public void testProviderIsNotEqualToNullAndOtherTypes() {
        final var first = new AccessorProvider(this.contextProvider, this.packageRegistry);

        assertNotEquals(first, null);
        assertNotEquals(first, new Object());
    }

    // ------------------------------------------------------------------
    // provideStructureDefinitionAccessor(IBaseResource)
    // ------------------------------------------------------------------

    @Test
    public void testProvideStructureDefinitionAccessorFromR4Resource() {
        givenFhirVersion(FhirVersionEnum.R4);
        final var resource = newR4StructureDefinition();

        final IStructureDefinitionAccessor result =
                this.testFixture.provideStructureDefinitionAccessor((IBaseResource) resource);

        assertThat(result, is(notNullValue()));
        verify(this.contextProvider, never()).setFhirVersion(FhirVersionEnum.R4);
    }

    @Test
    public void testProvideStructureDefinitionAccessorIsMemoizedPerResource() {
        givenFhirVersion(FhirVersionEnum.R4);
        final var resource = newR4StructureDefinition();

        final IStructureDefinitionAccessor first =
                this.testFixture.provideStructureDefinitionAccessor((IBaseResource) resource);
        final IStructureDefinitionAccessor second =
                this.testFixture.provideStructureDefinitionAccessor((IBaseResource) resource);

        assertThat(second, is(sameInstance(first)));
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithWrongTypeInR4ThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = newR4ValueSet();

        try {
            this.testFixture.provideStructureDefinitionAccessor(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected type org.hl7.fhir.r4.model.StructureDefinition"));
            assertThat(e.getMessage(),
                    containsString("actual type org.hl7.fhir.r4.model.ValueSet"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithWrongTypeInR4BThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IBaseResource resource = newR4StructureDefinition();

        try {
            this.testFixture.provideStructureDefinitionAccessor(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected type org.hl7.fhir.r4b.model.StructureDefinition"));
            assertThat(e.getMessage(),
                    containsString("actual type org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithWrongTypeInR5ThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IBaseResource resource = newR4StructureDefinition();

        try {
            this.testFixture.provideStructureDefinitionAccessor(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected type org.hl7.fhir.r5.model.StructureDefinition"));
            assertThat(e.getMessage(),
                    containsString("actual type org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithUnsupportedFhirVersion() {
        givenFhirVersion(FhirVersionEnum.DSTU3);
        final IBaseResource resource = newR4StructureDefinition();

        try {
            this.testFixture.provideStructureDefinitionAccessor(resource);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            assertThat(e.getMessage(), containsString(FhirVersionEnum.DSTU3.name()));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorWithoutFhirVersionThrowsNoSuchElement() {
        givenNoFhirVersion();

        try {
            this.testFixture.provideStructureDefinitionAccessor(newR4StructureDefinition());
            fail("Expected NoSuchElementException");
        } catch (final NoSuchElementException e) {
            // expected
        }
    }

    // ------------------------------------------------------------------
    // provideStructureDefinitionAccessor(URI)
    // ------------------------------------------------------------------

    @Test
    public void testProvideStructureDefinitionAccessorFromUri() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        final var resource = newR4StructureDefinition();
        when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(resource));

        final IStructureDefinitionAccessor result =
                this.testFixture.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);

        assertThat(result, is(notNullValue()));
        verify(this.packageRegistry).getUniqueResource(STRUCTURE_DEFINITION_URI);
    }

    @Test
    public void testProvideStructureDefinitionAccessorFromUnresolvableUri() throws Exception {
        when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.<org.hl7.fhir.instance.model.api.IBaseResource>empty());

        try {
            this.testFixture.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString(STRUCTURE_DEFINITION_URI.toString()));
            assertThat(e.getCause(), is(nullValue()));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorFromAmbiguousUri() throws Exception {
        final var cause = new AmbiguousResourceURIException(STRUCTURE_DEFINITION_URI);
        when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI)).thenThrow(cause);

        try {
            this.testFixture.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("is not unique"));
            assertThat(e.getCause(), is(sameInstance(cause)));
        }
    }

    @Test
    public void testProvideStructureDefinitionAccessorFromUriDoesNotQueryPackageRegistryTwice()
            throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(newR4StructureDefinition()));

        this.testFixture.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
        this.testFixture.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);

        verify(this.packageRegistry, times(2)).getUniqueResource(STRUCTURE_DEFINITION_URI);
    }

    // ------------------------------------------------------------------
    // provideValueSetAccessor
    // ------------------------------------------------------------------

    @Test
    public void testProvideValueSetAccessorFromR4Resource() {
        givenFhirVersion(FhirVersionEnum.R4);

        final IValueSetAccessor result =
                this.testFixture.provideValueSetAccessor((IBaseResource) newR4ValueSet());

        assertThat(result, is(notNullValue()));
    }

    @Test
    public void testProvideValueSetAccessorWithWrongTypeInR4ThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = newR4CodeSystem();

        try {
            this.testFixture.provideValueSetAccessor(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected type org.hl7.fhir.r4.model.ValueSet"));
            assertThat(e.getMessage(), containsString("actual type org.hl7.fhir.r4.model.CodeSystem"));
        }
    }

    @Test
    public void testProvideValueSetAccessorWithWrongTypeInR4BThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R4B);

        try {
            this.testFixture.provideValueSetAccessor((IBaseResource) newR4ValueSet());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected type org.hl7.fhir.r4b.model.ValueSet"));
        }
    }

    @Test
    public void testProvideValueSetAccessorWithWrongTypeInR5ThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R5);

        try {
            this.testFixture.provideValueSetAccessor((IBaseResource) newR4ValueSet());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected type org.hl7.fhir.r5.model.ValueSet"));
        }
    }

    @Test
    public void testProvideValueSetAccessorWithUnsupportedFhirVersion() {
        givenFhirVersion(FhirVersionEnum.DSTU2);

        try {
            this.testFixture.provideValueSetAccessor((IBaseResource) newR4ValueSet());
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            assertThat(e.getMessage(), containsString(FhirVersionEnum.DSTU2.name()));
        }
    }

    @Test
    public void testProvideValueSetAccessorWithoutFhirVersionThrowsNoSuchElement() {
        givenNoFhirVersion();

        try {
            this.testFixture.provideValueSetAccessor(newR4ValueSet());
            fail("Expected NoSuchElementException");
        } catch (final NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testProvideValueSetAccessorFromUri() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        when(this.packageRegistry.getUniqueResource(VALUE_SET_URI)).thenReturn(Optional.of(newR4ValueSet()));

        final IValueSetAccessor result = this.testFixture.provideValueSetAccessor(VALUE_SET_URI);

        assertThat(result, is(notNullValue()));
    }

    @Test
    public void testProvideValueSetAccessorFromUnresolvableUri() throws Exception {
        when(this.packageRegistry.getUniqueResource(VALUE_SET_URI))
                .thenReturn(Optional.<org.hl7.fhir.instance.model.api.IBaseResource>empty());

        try {
            this.testFixture.provideValueSetAccessor(VALUE_SET_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("cannot be resolved"));
            assertThat(e.getMessage(), containsString(VALUE_SET_URI.toString()));
        }
    }

    @Test
    public void testProvideValueSetAccessorFromAmbiguousUri() throws Exception {
        when(this.packageRegistry.getUniqueResource(VALUE_SET_URI))
                .thenThrow(new AmbiguousResourceURIException(VALUE_SET_URI));

        try {
            this.testFixture.provideValueSetAccessor(VALUE_SET_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("is not unique"));
        }
    }

    // ------------------------------------------------------------------
    // provideCodeSystemAccessor
    // ------------------------------------------------------------------

    @Test
    public void testProvideCodeSystemAccessorFromR4Resource() {
        givenFhirVersion(FhirVersionEnum.R4);

        final ICodeSystemAccessor result =
                this.testFixture.provideCodeSystemAccessor((IBaseResource) newR4CodeSystem());

        assertThat(result, is(notNullValue()));
    }

    @Test
    public void testProvideCodeSystemAccessorWithWrongTypeInR4ThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = newR4StructureDefinition();

        try {
            this.testFixture.provideCodeSystemAccessor(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected org.hl7.fhir.r4.model.CodeSystem, received"));
            assertThat(e.getMessage(),
                    containsString("org.hl7.fhir.r4.model.StructureDefinition"));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorWithWrongTypeInR4BThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R4B);

        try {
            this.testFixture.provideCodeSystemAccessor((IBaseResource) newR4CodeSystem());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected org.hl7.fhir.r4b.model.CodeSystem, received"));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorWithWrongTypeInR5ThrowsIllegalArgumentException() {
        givenFhirVersion(FhirVersionEnum.R5);

        try {
            this.testFixture.provideCodeSystemAccessor((IBaseResource) newR4CodeSystem());
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Expected org.hl7.fhir.r5.model.CodeSystem, received"));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorWithUnsupportedFhirVersion() {
        givenFhirVersion(FhirVersionEnum.DSTU2_HL7ORG);

        try {
            this.testFixture.provideCodeSystemAccessor((IBaseResource) newR4CodeSystem());
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            assertThat(e.getMessage(), containsString(FhirVersionEnum.DSTU2_HL7ORG.name()));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorWithoutFhirVersionThrowsNoSuchElement() {
        givenNoFhirVersion();

        try {
            this.testFixture.provideCodeSystemAccessor(newR4CodeSystem());
            fail("Expected NoSuchElementException");
        } catch (final NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testProvideCodeSystemAccessorFromUri() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI)).thenReturn(Optional.of(newR4CodeSystem()));

        final ICodeSystemAccessor result = this.testFixture.provideCodeSystemAccessor(CODE_SYSTEM_URI);

        assertThat(result, is(notNullValue()));
    }

    @Test
    public void testProvideCodeSystemAccessorFromUnresolvableUri() throws Exception {
        when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI))
                .thenReturn(Optional.<org.hl7.fhir.instance.model.api.IBaseResource>empty());

        try {
            this.testFixture.provideCodeSystemAccessor(CODE_SYSTEM_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString(CODE_SYSTEM_URI.toString()));
        }
    }

    @Test
    public void testProvideCodeSystemAccessorFromAmbiguousUri() throws Exception {
        when(this.packageRegistry.getUniqueResource(CODE_SYSTEM_URI))
                .thenThrow(new AmbiguousResourceURIException(CODE_SYSTEM_URI));

        try {
            this.testFixture.provideCodeSystemAccessor(CODE_SYSTEM_URI);
            fail("Expected UnresolvableURIException");
        } catch (final UnresolvableURIException e) {
            assertThat(e.getMessage(), containsString("is not unique"));
        }
    }

    // ------------------------------------------------------------------
    // Cache selection per FHIR version
    // ------------------------------------------------------------------

    @Test
    public void testDifferentFhirVersionsProduceDifferentAccessorsForSameUrl() throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(newR4StructureDefinition()));

        final IStructureDefinitionAccessor r4Result =
                this.testFixture.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);

        assertThat(r4Result, is(notNullValue()));
    }

    @Test
    public void testUnsupportedFhirVersionIsReportedWhenResolvingCache() throws Exception {
        givenFhirVersion(FhirVersionEnum.DSTU3);
        when(this.packageRegistry.getUniqueResource(STRUCTURE_DEFINITION_URI))
                .thenReturn(Optional.of(newR4StructureDefinition()));

        try {
            this.testFixture.provideStructureDefinitionAccessor(STRUCTURE_DEFINITION_URI);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            assertThat(e.getMessage(), containsString(FhirVersionEnum.DSTU3.name()));
        }
    }
}
