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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.withSettings;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;
import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.packages.IPackageRegistry;
import de.fhlintstone.process.IContextProvider;

class AccessorProvider_provideCodeSystemAccessor_Test {

    private static MockitoSession mockito;

    @Mock
    private IContextProvider contextProvider;

    @Mock
    private IPackageRegistry packageRegistry;

    private AccessorProvider accessorProvider;

    @BeforeEach
    void setupBeforeEach() {
        this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
        this.accessorProvider = mock(AccessorProvider.class, withSettings().useConstructor(this.contextProvider, this.packageRegistry).defaultAnswer(CALLS_REAL_METHODS));
    }

    @AfterEach
    void teardownAfterEach() {
        if (this.mockito != null) {
            this.mockito.finishMocking();
            this.mockito = null;
        }
    }

    private void givenFhirVersion(final FhirVersionEnum fhirVersion) {
        doReturn(Optional.of(fhirVersion)).when(this.contextProvider).getFhirVersion();
    }

    private static org.hl7.fhir.r4.model.CodeSystem newR4CodeSystem() {
        final var codeSystem = new org.hl7.fhir.r4.model.CodeSystem();
        codeSystem.setId("CodeSystem/example");
        codeSystem.setUrl("http://example.com/CodeSystem/example");
        return codeSystem;
    }

    private static org.hl7.fhir.r4b.model.CodeSystem newR4BCodeSystem() {
        final var codeSystem = new org.hl7.fhir.r4b.model.CodeSystem();
        codeSystem.setId("CodeSystem/example");
        codeSystem.setUrl("http://example.com/CodeSystem/example");
        return codeSystem;
    }

    private static org.hl7.fhir.r5.model.CodeSystem newR5CodeSystem() {
        final var codeSystem = new org.hl7.fhir.r5.model.CodeSystem();
        codeSystem.setId("CodeSystem/example");
        codeSystem.setUrl("http://example.com/CodeSystem/example");
        return codeSystem;
    }

    @Test
    void test_provideCodeSystemAccessor_R4_Success() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = newR4CodeSystem();
        final ICodeSystemAccessor result = this.accessorProvider.provideCodeSystemAccessor(resource);
        assertThat(result).isNotNull().isInstanceOf(ICodeSystemAccessor.class);
    }

    @Test
    void test_provideCodeSystemAccessor_R4_WrongResourceType() {
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource resource = mock(IBaseResource.class);
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(resource));
    }

    @Test
    void test_provideCodeSystemAccessor_R4B_Success() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IBaseResource resource = newR4BCodeSystem();
        final ICodeSystemAccessor result = this.accessorProvider.provideCodeSystemAccessor(resource);
        assertThat(result).isNotNull().isInstanceOf(ICodeSystemAccessor.class);
    }

    @Test
    void test_provideCodeSystemAccessor_R4B_WrongResourceType() {
        givenFhirVersion(FhirVersionEnum.R4B);
        final IBaseResource resource = newR4CodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(resource));
    }

    @Test
    void test_provideCodeSystemAccessor_R5_Success() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IBaseResource resource = newR5CodeSystem();
        final ICodeSystemAccessor result = this.accessorProvider.provideCodeSystemAccessor(resource);
        assertThat(result).isNotNull().isInstanceOf(ICodeSystemAccessor.class);
    }

    @Test
    void test_provideCodeSystemAccessor_R5_WrongResourceType() {
        givenFhirVersion(FhirVersionEnum.R5);
        final IBaseResource resource = newR4BCodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(resource));
    }

    @Test
    void test_provideCodeSystemAccessor_MissingFhirVersion() {
        doReturn(Optional.empty()).when(this.contextProvider).getFhirVersion();
        final IBaseResource resource = newR4CodeSystem();
        assertThatExceptionOfType(NoSuchElementException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(resource));
    }

    @Test
    void test_provideCodeSystemAccessor_ByURI_DelegatesToResourceVariant()throws Exception {
        givenFhirVersion(FhirVersionEnum.R4);
        final java.net.URI uri = java.net.URI.create("http://foo.bar");
        final IBaseResource resource = newR4CodeSystem();
        final ICodeSystemAccessor expected = mock(ICodeSystemAccessor.class);
        doReturn(Optional.of(resource)).when(this.packageRegistry).getUniqueResource(uri);
        doReturn(expected).when(this.accessorProvider).provideCodeSystemAccessor(resource);
        assertThat(this.accessorProvider.provideCodeSystemAccessor(uri)).isEqualTo(expected);
    }

    /**
     * Covers every case of the {@code case R4 :} branch:
     * <ol>
     *   <li>a matching {@code org.hl7.fhir.r4.model.CodeSystem} is resolved through the memoized
     *       R4 accessor cache,</li>
     *   <li>a wrong R4 resource type is rejected with an {@link IllegalArgumentException} naming the
     *       canonical class of the received resource,</li>
     *   <li>a {@code null} resource fails the {@code instanceof} check and the error message
     *       construction dereferences {@code null} resulting in a {@link NullPointerException},</li>
     *   <li>an R4B {@code CodeSystem} is rejected while R4 is declared (strict version isolation),</li>
     *   <li>repeated lookups of the same resource reuse the cached accessor ({@code result1 == result2}).</li>
     * </ol>
     */
    @Test
    void test_provideCodeSystemAccessor_R4_Branch() {
        // --- Case 1: matching resource type -> accessor from the memoized R4 cache ---------------
        givenFhirVersion(FhirVersionEnum.R4);
        final IBaseResource r4CodeSystem = newR4CodeSystem();
        final ICodeSystemAccessor accessor = this.accessorProvider.provideCodeSystemAccessor(r4CodeSystem);
        assertThat(accessor).isNotNull().isInstanceOf(ICodeSystemAccessor.class);
        // --- Case 2: wrong R4 resource type ----------------------------------------------------
        final IBaseResource r4ValueSet = new org.hl7.fhir.r4.model.ValueSet();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(r4ValueSet)).withMessage("Expected org.hl7.fhir.r4.model.CodeSystem, received org.hl7.fhir.r4.model.ValueSet");
        // --- Case 3: null resource -> NPE while building the error message ----------------------
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor((IBaseResource) null));
        // --- Case 4: strict version isolation - R4B CodeSystem while R4 is declared -------------
        final IBaseResource r4bCodeSystem = newR4BCodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(r4bCodeSystem)).withMessage("Expected org.hl7.fhir.r4.model.CodeSystem, received org.hl7.fhir.r4b.model.CodeSystem");
        // --- Case 5: the memoized cache is reused -> identical accessor instances ---------------
        final ICodeSystemAccessor firstLookup = this.accessorProvider.provideCodeSystemAccessor(r4CodeSystem);
        final ICodeSystemAccessor secondLookup = this.accessorProvider.provideCodeSystemAccessor(r4CodeSystem);
        assertThat(firstLookup).isNotNull();
        assertThat(secondLookup).isSameAs(firstLookup);
    }

    /**
     * Covers every case of the {@code case R4B :} branch:
     * <ol>
     *   <li>a matching {@code org.hl7.fhir.r4b.model.CodeSystem} is resolved through the memoized
     *       R4B accessor cache,</li>
     *   <li>a wrong R4B resource type is rejected with an {@link IllegalArgumentException},</li>
     *   <li>an R4 {@code CodeSystem} is rejected while R4B is declared (strict version isolation),</li>
     *   <li>a {@code null} resource yields a {@link NullPointerException},</li>
     *   <li>repeated lookups of the same resource reuse the cached accessor.</li>
     * </ol>
     */
    @Test
    void test_provideCodeSystemAccessor_R4B_Branch() {
        // --- Case 1: matching resource type -> accessor from the memoized R4B cache -------------
        givenFhirVersion(FhirVersionEnum.R4B);
        final IBaseResource r4bCodeSystem = newR4BCodeSystem();
        final ICodeSystemAccessor accessor = this.accessorProvider.provideCodeSystemAccessor(r4bCodeSystem);
        assertThat(accessor).isNotNull().isInstanceOf(ICodeSystemAccessor.class);
        // --- Case 2: wrong R4B resource type ---------------------------------------------------
        final IBaseResource r4bValueSet = new org.hl7.fhir.r4b.model.ValueSet();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(r4bValueSet)).withMessage("Expected org.hl7.fhir.r4b.model.CodeSystem, received org.hl7.fhir.r4b.model.ValueSet");
        // --- Case 3: strict version isolation - R4 CodeSystem while R4B is declared -------------
        final IBaseResource r4CodeSystem = newR4CodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(r4CodeSystem)).withMessage("Expected org.hl7.fhir.r4b.model.CodeSystem, received org.hl7.fhir.r4.model.CodeSystem");
        // --- Case 4: null resource -> NPE while building the error message ----------------------
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor((IBaseResource) null));
        // --- Case 5: the memoized cache is reused -> identical accessor instances ---------------
        final ICodeSystemAccessor firstLookup = this.accessorProvider.provideCodeSystemAccessor(r4bCodeSystem);
        final ICodeSystemAccessor secondLookup = this.accessorProvider.provideCodeSystemAccessor(r4bCodeSystem);
        assertThat(firstLookup).isNotNull();
        assertThat(secondLookup).isSameAs(firstLookup);
    }

    /**
     * Covers every case of the {@code case R5 :} branch:
     * <ol>
     *   <li>a matching {@code org.hl7.fhir.r5.model.CodeSystem} is resolved through the memoized
     *       R5 accessor cache,</li>
     *   <li>a wrong R5 resource type is rejected with an {@link IllegalArgumentException},</li>
     *   <li>an R4 {@code CodeSystem} is rejected while R5 is declared (strict version isolation),</li>
     *   <li>an R4B {@code CodeSystem} is rejected while R5 is declared (strict version isolation),</li>
     *   <li>a {@code null} resource yields a {@link NullPointerException},</li>
     *   <li>repeated lookups of the same resource reuse the cached accessor.</li>
     * </ol>
     */
    @Test
    void test_provideCodeSystemAccessor_R5_Branch() {
        // --- Case 1: matching resource type -> accessor from the memoized R5 cache --------------
        givenFhirVersion(FhirVersionEnum.R5);
        final IBaseResource r5CodeSystem = newR5CodeSystem();
        final ICodeSystemAccessor accessor = this.accessorProvider.provideCodeSystemAccessor(r5CodeSystem);
        assertThat(accessor).isNotNull().isInstanceOf(ICodeSystemAccessor.class);
        // --- Case 2: wrong R5 resource type ----------------------------------------------------
        final IBaseResource r5ValueSet = new org.hl7.fhir.r5.model.ValueSet();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(r5ValueSet)).withMessage("Expected org.hl7.fhir.r5.model.CodeSystem, received org.hl7.fhir.r5.model.ValueSet");
        // --- Case 3: strict version isolation - R4 CodeSystem while R5 is declared --------------
        final IBaseResource r4CodeSystem = newR4CodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(r4CodeSystem)).withMessage("Expected org.hl7.fhir.r5.model.CodeSystem, received org.hl7.fhir.r4.model.CodeSystem");
        // --- Case 4: strict version isolation - R4B CodeSystem while R5 is declared -------------
        final IBaseResource r4bCodeSystem = newR4BCodeSystem();
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor(r4bCodeSystem)).withMessage("Expected org.hl7.fhir.r5.model.CodeSystem, received org.hl7.fhir.r4b.model.CodeSystem");
        // --- Case 5: null resource -> NPE while building the error message ----------------------
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> this.accessorProvider.provideCodeSystemAccessor((IBaseResource) null));
        // --- Case 6: the memoized cache is reused -> identical accessor instances ---------------
        final ICodeSystemAccessor firstLookup = this.accessorProvider.provideCodeSystemAccessor(r5CodeSystem);
        final ICodeSystemAccessor secondLookup = this.accessorProvider.provideCodeSystemAccessor(r5CodeSystem);
        assertThat(firstLookup).isNotNull();
        assertThat(secondLookup).isSameAs(firstLookup);
    }
}