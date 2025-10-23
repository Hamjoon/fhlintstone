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
package de.fhlintstone.accessors.dependencies;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ca.uhn.fhir.context.FhirVersionEnum;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.fhir.dependencies.DependencyException;
import de.fhlintstone.fhir.dependencies.IDependency.Origin;
import de.fhlintstone.fhir.dependencies.IDependencyCollector;
import de.fhlintstone.process.IContextProvider;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

@Tag("UnitTest")
class VisitorSelectorTest {

    @Mock
    IContextProvider contextProvider;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    MockitoSession mockito;

    VisitorSelector selector;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.LENIENT)
                .startMocking();
        this.selector = new VisitorSelector(this.contextProvider, this.frameworkTypeLocator);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_R4() throws DependencyException {
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4));
        final var resource = mock(org.hl7.fhir.r4.model.CodeSystem.class);
        when(resource.hasSupplements()).thenReturn(true);
        when(resource.getSupplements()).thenReturn("FooBar");
        final var collector = mock(IDependencyCollector.class);
        this.selector.visit(resource, collector);
        verify(collector).collect("FooBar", Origin.CODE_SYSTEM_SUPPLEMENTS);
        ;
    }

    @Test
    void test_R4B() throws DependencyException {
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R4B));
        final var resource = mock(org.hl7.fhir.r4b.model.CodeSystem.class);
        when(resource.hasSupplements()).thenReturn(true);
        when(resource.getSupplements()).thenReturn("FooBar");
        final var collector = mock(IDependencyCollector.class);
        this.selector.visit(resource, collector);
        verify(collector).collect("FooBar", Origin.CODE_SYSTEM_SUPPLEMENTS);
        ;
    }

    @Test
    void test_R5() throws DependencyException {
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.R5));
        final var resource = mock(org.hl7.fhir.r5.model.CodeSystem.class);
        when(resource.hasSupplements()).thenReturn(true);
        when(resource.getSupplements()).thenReturn("FooBar");
        final var collector = mock(IDependencyCollector.class);
        this.selector.visit(resource, collector);
        verify(collector).collect("FooBar", Origin.CODE_SYSTEM_SUPPLEMENTS);
        ;
    }

    @Test
    void test_UninitializedContext() throws DependencyException {
        when(this.contextProvider.getFhirVersion()).thenThrow(IllegalStateException.class);
        final var resource = mock(org.hl7.fhir.r5.model.CodeSystem.class);
        final var collector = mock(IDependencyCollector.class);
        assertThatExceptionOfType(IllegalStateException.class)
                .isThrownBy(() -> this.selector.visit(resource, collector));
    }

    @Test
    void test_UnsupportedVersion() throws DependencyException {
        when(this.contextProvider.getFhirVersion()).thenReturn(Optional.of(FhirVersionEnum.DSTU3));
        final var resource = mock(org.hl7.fhir.r5.model.CodeSystem.class);
        final var collector = mock(IDependencyCollector.class);
        assertThatExceptionOfType(UnsupportedFHIRVersionException.class)
                .isThrownBy(() -> this.selector.visit(resource, collector));
    }
}
