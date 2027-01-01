/*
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
 */
package de.fhlintstone.fhir;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import java.net.URI;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link ResourceUtilities}.
 */
public class ResourceUtilitiesTest {

    private static final String PATIENT_URL = "http://hl7.org/fhir/StructureDefinition/Patient";

    private final ResourceUtilities cut = new ResourceUtilities();

    // ---------------------------------------------------------------------
    // helpers
    // ---------------------------------------------------------------------

    private static IResourceUtilities.ResourceURIContents contents(Optional<URI> uri, Optional<String> version) {
        return new IResourceUtilities.ResourceURIContents(uri, version);
    }

    private static IBaseResource mockResource(FhirVersionEnum version) {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(version);
        return resource;
    }

    private static org.hl7.fhir.r4.model.MetadataResource mockR4Metadata(final String url) {
        final org.hl7.fhir.r4.model.MetadataResource resource =
                Mockito.mock(org.hl7.fhir.r4.model.MetadataResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        Mockito.when(resource.getUrl()).thenReturn(url);
        return resource;
    }

    private static org.hl7.fhir.r4b.model.MetadataResource mockR4bMetadata(final String url) {
        final org.hl7.fhir.r4b.model.MetadataResource resource =
                Mockito.mock(org.hl7.fhir.r4b.model.MetadataResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4B);
        Mockito.when(resource.getUrl()).thenReturn(url);
        return resource;
    }

    private static org.hl7.fhir.r5.model.MetadataResource mockR5Metadata(final String url) {
        final org.hl7.fhir.r5.model.MetadataResource resource =
                Mockito.mock(org.hl7.fhir.r5.model.MetadataResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R5);
        Mockito.when(resource.getUrl()).thenReturn(url);
        return resource;
    }

    // ---------------------------------------------------------------------
    // general
    // ---------------------------------------------------------------------

    @Test
    public void testIsInstanceOfInterface() {
        assertTrue(cut instanceof IResourceUtilities);
        assertNotNull(cut);
    }

    // ---------------------------------------------------------------------
    // readResourceURL
    // ---------------------------------------------------------------------

    @Test
    public void testReadResourceURL_R4_WithUrl() {
        final var result = cut.readResourceURL(mockR4Metadata(PATIENT_URL));
        assertThat(result.isPresent(), Matchers.is(true));
        assertEquals(PATIENT_URL, result.get());
    }

    @Test
    public void testReadResourceURL_R4_WithURLIncludingVersionSuffix() {
        final var url = PATIENT_URL + "|4.0.1";
        final var result = cut.readResourceURL(mockR4Metadata(url));
        assertEquals(url, result.orElse(null));
    }

    @Test
    public void testReadResourceURL_R4_WithNullUrl() {
        final var result = cut.readResourceURL(mockR4Metadata(null));
        assertThat(result.isPresent(), Matchers.is(false));
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURL_R4_WithEmptyUrl() {
        final var result = cut.readResourceURL(mockR4Metadata(""));
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURL_R4_NotAMetadataResource() {
        final var result = cut.readResourceURL(mockResource(FhirVersionEnum.R4));
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURL_R4B_WithUrl() {
        final var result = cut.readResourceURL(mockR4bMetadata(PATIENT_URL));
        assertEquals(PATIENT_URL, result.orElse(null));
    }

    @Test
    public void testReadResourceURL_R4B_WithEmptyUrl() {
        final var result = cut.readResourceURL(mockR4bMetadata(""));
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURL_R4B_NotAMetadataResource() {
        final var result = cut.readResourceURL(mockResource(FhirVersionEnum.R4B));
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURL_R5_WithUrl() {
        final var result = cut.readResourceURL(mockR5Metadata(PATIENT_URL));
        assertEquals(PATIENT_URL, result.orElse(null));
    }

    @Test
    public void testReadResourceURL_R5_WithEmptyUrl() {
        final var result = cut.readResourceURL(mockR5Metadata(""));
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURL_R5_NotAMetadataResource() {
        final var result = cut.readResourceURL(mockResource(FhirVersionEnum.R5));
        assertThat(result, Matchers.is(Optional.empty()));
    }

    @Test
    public void testReadResourceURL_NoFhirVersionReported() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(null);
        try {
            cut.readResourceURL(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("No FHIR version reported for resource", e.getMessage());
        }
    }

    @Test
    public void testReadResourceURL_UnsupportedFhirVersion() {
        final var resource = mockResource(FhirVersionEnum.DSTU3);
        try {
            cut.readResourceURL(resource);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            assertNotNull(e);
        }
    }

    // ---------------------------------------------------------------------
    // parseResourceURI
    // ---------------------------------------------------------------------

    @Test
    public void testParseResourceURI_PlainUri() {
        final var result = cut.parseResourceURI(PATIENT_URL);
        assertEquals(contents(Optional.of(URI.create(PATIENT_URL)), Optional.empty()), result);
    }

    @Test
    public void testParseResourceURI_UriWithVersion() {
        final var result = cut.parseResourceURI(PATIENT_URL + "|4.0.1");
        assertEquals(
                contents(Optional.of(URI.create(PATIENT_URL)), Optional.of("4.0.1")),
                result);
    }

    @Test
    public void testParseResourceURI_VersionOnly() {
        final var result = cut.parseResourceURI("|1.2.3");
        assertEquals(contents(Optional.empty(), Optional.of("1.2.3")), result);
    }

    @Test
    public void testParseResourceURI_TrailingPipeWithoutVersion() {
        final var result = cut.parseResourceURI(PATIENT_URL + "|");
        assertEquals(contents(Optional.of(URI.create(PATIENT_URL)), Optional.of("")), result);
    }

    @Test
    public void testParseResourceURI_PipeOnly() {
        final var result = cut.parseResourceURI("|");
        assertEquals(contents(Optional.empty(), Optional.of("")), result);
    }

    @Test
    public void testParseResourceURI_MultiplePipes_SplitsAtFirstPipe() {
        final var result = cut.parseResourceURI(PATIENT_URL + "|1.0.0|2.0.0");
        assertEquals(
                contents(Optional.of(URI.create(PATIENT_URL)), Optional.of("1.0.0|2.0.0")),
                result);
    }

    @Test
    public void testParseResourceURI_EmptyString() {
        final var result = cut.parseResourceURI("");
        assertEquals(contents(Optional.empty(), Optional.empty()), result);
    }

    @Test
    public void testParseResourceURI_RelativeUri() {
        final var result = cut.parseResourceURI("Patient");
        assertEquals(contents(Optional.of(URI.create("Patient")), Optional.empty()), result);
    }

    @Test
    public void testParseResourceURI_UriWithFragment() {
        final var url = PATIENT_URL + "/fragment";
        final var result = cut.parseResourceURI(url + "|5.0.0");
        assertEquals(contents(Optional.of(URI.create(url)), Optional.of("5.0.0")), result);
    }

    @Test
    public void testParseResourceURI_MalformedUri() {
        final var malformed = "http://bad uri/x";
        try {
            cut.parseResourceURI(malformed);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("Malformed resource URI: " + malformed, e.getMessage());
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void testParseResourceURI_MalformedUriWithVersionSuffix() {
        final var malformed = "http://bad uri/x";
        try {
            cut.parseResourceURI(malformed + "|1.0.0");
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("Malformed resource URI: " + malformed, e.getMessage());
        }
    }

    // ---------------------------------------------------------------------
    // readResourceURI
    // ---------------------------------------------------------------------

    @Test
    public void testReadResourceURI_R4_PlainUrl() {
        final var result = cut.readResourceURI(mockR4Metadata(PATIENT_URL));
        assertEquals(contents(Optional.of(URI.create(PATIENT_URL)), Optional.empty()), result);
    }

    @Test
    public void testReadResourceURI_R4_UrlWithVersion() {
        final var result = cut.readResourceURI(mockR4Metadata(PATIENT_URL + "|4.0.1"));
        assertEquals(
                contents(Optional.of(URI.create(PATIENT_URL)), Optional.of("4.0.1")),
                result);
    }

    @Test
    public void testReadResourceURI_R4_WithoutUrl() {
        final var result = cut.readResourceURI(mockR4Metadata(""));
        assertEquals(contents(Optional.empty(), Optional.empty()), result);
    }

    @Test
    public void testReadResourceURI_R4_NotAMetadataResource() {
        final var result = cut.readResourceURI(mockResource(FhirVersionEnum.R4));
        assertEquals(contents(Optional.empty(), Optional.empty()), result);
    }

    @Test
    public void testReadResourceURI_R4B_UrlWithVersion() {
        final var result = cut.readResourceURI(mockR4bMetadata(PATIENT_URL + "|5.1.0"));
        assertEquals(
                contents(Optional.of(URI.create(PATIENT_URL)), Optional.of("5.1.0")),
                result);
    }

    @Test
    public void testReadResourceURI_R5_UrlWithVersion() {
        final var result = cut.readResourceURI(mockR5Metadata(PATIENT_URL + "|6.0.0-ballot"));
        assertEquals(
                contents(Optional.of(URI.create(PATIENT_URL)), Optional.of("6.0.0-ballot")),
                result);
    }

    @Test
    public void testReadResourceURI_UnsupportedFhirVersion() {
        final var resource = mockResource(FhirVersionEnum.DSTU3);
        try {
            cut.readResourceURI(resource);
            fail("Expected UnsupportedFHIRVersionException");
        } catch (final UnsupportedFHIRVersionException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testReadResourceURI_NoFhirVersionReported() {
        final IBaseResource resource = Mockito.mock(IBaseResource.class);
        Mockito.when(resource.getStructureFhirVersionEnum()).thenReturn(null);
        try {
            cut.readResourceURI(resource);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("No FHIR version reported for resource", e.getMessage());
        }
    }

    // ---------------------------------------------------------------------
    // determineURIFromTypeCode - FHIRPath system types
    // ---------------------------------------------------------------------

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemBoolean() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/boolean"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Boolean"));
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemString() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/string"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.String"));
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemInteger() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/integer"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Integer"));
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemLong() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/integer64"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Long"));
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemDecimal() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/decimal"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Decimal"));
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemDateTime() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/dateTime"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.DateTime"));
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemTime() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/time"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Time"));
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathSystemQuantity() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/Quantity"),
                cut.determineURIFromTypeCode("http://hl7.org/fhirpath/System.Quantity"));
    }

    @Test
    public void testDetermineURIFromTypeCode_UnknownFhirPathType() {
        final var typeCode = "http://hl7.org/fhirpath/System.Base64";
        try {
            cut.determineURIFromTypeCode(typeCode);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertEquals("Unknown FHIRpath type " + typeCode, e.getMessage());
        }
    }

    @Test
    public void testDetermineURIFromTypeCode_FhirPathPrefixOnly() {
        final var typeCode = "http://hl7.org/fhirpath/Something.Else";
        try {
            cut.determineURIFromTypeCode(typeCode);
            fail("Expected IllegalArgumentException");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().startsWith("Unknown FHIRpath type"));
        }
    }

    // ---------------------------------------------------------------------
    // determineURIFromTypeCode - plain type codes and complete URLs
    // ---------------------------------------------------------------------

    @Test
    public void testDetermineURIFromTypeCode_PlainTypeName() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient"),
                cut.determineURIFromTypeCode("Patient"));
    }

    @Test
    public void testDetermineURIFromTypeCode_PlainTypeNameWithLowerCase() {
        assertEquals(
                URI.create("http://hl7.org/fhir/StructureDefinition/patient"),
                cut.determineURIFromTypeCode("patient"));
    }

    @Test
    public void testDetermineURIFromTypeCode_CompleteHttpUrl() {
        final var url = "http://example.org/fhir/StructureDefinition/MyResource";
        assertEquals(URI.create(url), cut.determineURIFromTypeCode(url));
    }

    @Test
    public void testDetermineURIFromTypeCode_CompleteHttpsUrl() {
        final var url = "https://example.org/fhir/StructureDefinition/MyResource";
        assertEquals(URI.create(url), cut.determineURIFromTypeCode(url));
    }

    @Test
    public void testDetermineURIFromTypeCode_ResultIsConsistentWithParse() {
        final var uri = cut.determineURIFromTypeCode("Observation");
        final var parsed = cut.parseResourceURI(uri.toString());
        assertEquals(contents(Optional.of(uri), Optional.empty()), parsed);
    }
}
