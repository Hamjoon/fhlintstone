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
package org.fhlintstone.utilities;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import org.fhlintstone.accessors.UnsupportedFHIRVersionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ResourceUtilitiesTest {

    private static final String RESOURCE_URL = "http://foo.bar/baz";
    private static final String RESOURCE_VERSION = "1.2.3";

    IResourceUtilities resourceUtilities;

    @BeforeEach
    public void setup() {
        this.resourceUtilities = new ResourceUtilities();
    }

    @Test
    void test_ReadResourceURL_WithValidResource_FhirVersion4() {
        final var resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(resource.getUrl()).thenReturn(RESOURCE_URL);
        final var url = this.resourceUtilities.readResourceURL(resource);
        assertTrue(url.isPresent());
        assertEquals(RESOURCE_URL, url.get());
    }

    @Test
    void test_ReadResourceURL_WithValidResource_FhirVersion4b() {
        final var resource = mock(org.hl7.fhir.r4b.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4B);
        when(resource.getUrl()).thenReturn(RESOURCE_URL);
        final var url = this.resourceUtilities.readResourceURL(resource);
        assertTrue(url.isPresent());
        assertEquals(RESOURCE_URL, url.get());
    }

    @Test
    void test_ReadResourceURL_WithValidResource_FhirVersion5() {
        final var resource = mock(org.hl7.fhir.r5.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R5);
        when(resource.getUrl()).thenReturn(RESOURCE_URL);
        final var url = this.resourceUtilities.readResourceURL(resource);
        assertTrue(url.isPresent());
        assertEquals(RESOURCE_URL, url.get());
    }

    @Test
    void test_ReadResourceURL_WithValidResource_NoUrl() {
        final var resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(resource.getUrl()).thenReturn("");
        final var url = this.resourceUtilities.readResourceURL(resource);
        assertFalse(url.isPresent());
    }

    @Test
    void test_ReadResourceURL_MustThrowException_OnUnsupportedFhirVersion() {
        final var resource = mock(org.hl7.fhir.dstu3.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.DSTU3);
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class)
                .isThrownBy(() -> this.resourceUtilities.readResourceURL(resource));
    }

    @Test
    void test_ReadResourceURI_WithURL() {
        final var resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(resource.getUrl()).thenReturn(RESOURCE_URL);
        final var uriContents = this.resourceUtilities.readResourceURI(resource);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(RESOURCE_URL, uriContents.uri().get().toString());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ReadResourceURI_WithURLAndVersion() {
        final var resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(resource.getUrl()).thenReturn(RESOURCE_URL + "|" + RESOURCE_VERSION);
        final var uriContents = this.resourceUtilities.readResourceURI(resource);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(RESOURCE_URL, uriContents.uri().get().toString());
        assertTrue(uriContents.version().isPresent());
        assertEquals(RESOURCE_VERSION, uriContents.version().get());
    }

    @Test
    void test_ReadResourceURI_WithEmptyString() {
        final var resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(resource.getUrl()).thenReturn("");
        final var uriContents = this.resourceUtilities.readResourceURI(resource);
        assertFalse(uriContents.uri().isPresent());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ReadResourceURI_MustThrowException_OnInvalidURL() {
        final var resource = mock(org.hl7.fhir.r4.model.MetadataResource.class);
        when(resource.getStructureFhirVersionEnum()).thenReturn(FhirVersionEnum.R4);
        when(resource.getUrl()).thenReturn("T0tAlLy-$%&$%$%&-bR0kEn");
        assertThrows(IllegalArgumentException.class, () -> this.resourceUtilities.readResourceURI(resource));
    }

    @Test
    void test_ParseResourceURI_WithURL() {
        final var uriContents = this.resourceUtilities.parseResourceURI(RESOURCE_URL);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(RESOURCE_URL, uriContents.uri().get().toString());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ParseResourceURI_WithURLAndVersion() {
        final var uriContents = this.resourceUtilities.parseResourceURI(RESOURCE_URL + "|" + RESOURCE_VERSION);
        assertTrue(uriContents.uri().isPresent());
        assertEquals(RESOURCE_URL, uriContents.uri().get().toString());
        assertTrue(uriContents.version().isPresent());
        assertEquals(RESOURCE_VERSION, uriContents.version().get());
    }

    @Test
    void test_ParseResourceURI_WithEmptyString() {
        final var uriContents = this.resourceUtilities.parseResourceURI("");
        assertFalse(uriContents.uri().isPresent());
        assertFalse(uriContents.version().isPresent());
    }

    @Test
    void test_ParseResourceURI_MustThrowException_OnInvalidURL() {
        assertThrows(
                IllegalArgumentException.class,
                () -> this.resourceUtilities.parseResourceURI("T0tAlLy-$%&$%$%&-bR0kEn"));
    }
}
