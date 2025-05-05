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
package org.fhlintstone.accessors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;

import java.net.URI;
import java.util.Optional;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.fhlintstone.accessors.codesystem.ICodeSystemAccessor;
import org.fhlintstone.accessors.structuredefinition.IStructureDefinitionAccessor;
import org.fhlintstone.accessors.valueset.IValueSetAccessor;
import org.fhlintstone.packages.AmbiguousResourceURIException;
import org.fhlintstone.packages.IPackageRegistry;
import org.fhlintstone.process.IContextProvider;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class AccessorProviderTest {

    MockitoSession mockito;

    @Mock
    IContextProvider contextProvider;

    @Mock
    IPackageRegistry packageRegistry;

    AccessorProvider accessorProvider;

    @BeforeEach
    public void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.accessorProvider = mock(
                AccessorProvider.class,
                withSettings()
                        .useConstructor(this.contextProvider, this.packageRegistry)
                        .defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    public void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_EqualsContract() {
        EqualsVerifier.forClass(AccessorProvider.class)
                .withIgnoredFields("logger")
                .verify();
    }

    @Test
    void test_provideStructureDefinitionAccessorByURI_Success() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IStructureDefinitionAccessor.class);

        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideStructureDefinitionAccessor(resource);

        assertThat(this.accessorProvider.provideStructureDefinitionAccessor(uri))
                .isEqualTo(accessor);
    }

    @Test
    void test_provideStructureDefinitionAccessorByURI_MissingResources() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");

        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(uri);

        assertThatExceptionOfType(UnresolvableURIException.class)
                .isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(uri));
    }

    @Test
    void test_provideStructureDefinitionAccessorByURI_AmbiguousURI() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");

        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(uri);

        assertThatExceptionOfType(UnresolvableURIException.class)
                .isThrownBy(() -> this.accessorProvider.provideStructureDefinitionAccessor(uri));
    }

    @Test
    void test_provideValueSetAccessorByURI_Success() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(IValueSetAccessor.class);

        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideValueSetAccessor(resource);

        assertThat(this.accessorProvider.provideValueSetAccessor(uri)).isEqualTo(accessor);
    }

    @Test
    void test_provideValueSetAccessorByURI_MissingResources() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");

        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(uri);

        assertThatExceptionOfType(UnresolvableURIException.class)
                .isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
    }

    @Test
    void test_provideValueSetAccessorByURI_AmbiguousURI() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");

        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(uri);

        assertThatExceptionOfType(UnresolvableURIException.class)
                .isThrownBy(() -> this.accessorProvider.provideValueSetAccessor(uri));
    }

    @Test
    void test_provideCodeSystemAccessorByURI_Success() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");
        final var resource = mock(IBaseResource.class);
        final var accessor = mock(ICodeSystemAccessor.class);

        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(accessor).when(this.accessorProvider).provideCodeSystemAccessor(resource);

        assertThat(this.accessorProvider.provideCodeSystemAccessor(uri)).isEqualTo(accessor);
    }

    @Test
    void test_provideCodeSystemAccessorByURI_MissingResources() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");

        doReturn(Optional.empty()).when(this.packageRegistry).getUniqueResource(uri);

        assertThatExceptionOfType(UnresolvableURIException.class)
                .isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(uri));
    }

    @Test
    void test_provideCodeSystemAccessorByURI_AmbiguousURI() throws AmbiguousResourceURIException {
        final var uri = URI.create("http://foo.bar");

        doThrow(AmbiguousResourceURIException.class).when(this.packageRegistry).getUniqueResource(uri);

        assertThatExceptionOfType(UnresolvableURIException.class)
                .isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(uri));
    }
}
