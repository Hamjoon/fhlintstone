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
package de.fhlintstone.fhir;

import static org.assertj.core.api.Assertions.assertThat;

import com.palantir.javapoet.ClassName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.packages.IPackageRegistry;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Patient.PatientCommunicationComponent;
import org.hl7.fhir.r4.model.Reference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.quality.Strictness;

class StructureDefinitionIntrospectorTest {

    // note: getExtensionType(IStructureDefinitionAccessor) and
    // getClassAnnotation(IStructureDefinitionAccessor) are tested by
    // StructureDefinitionIntrospectorIT

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    MockitoSession mockito;

    StructureDefinitionIntrospector introspector;

    @BeforeEach
    void setup() {
        this.mockito = Mockito.mockitoSession()
                .initMocks(this)
                .strictness(Strictness.STRICT_STUBS)
                .startMocking();
        this.introspector = new StructureDefinitionIntrospector(
                this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @AfterEach
    void tearDown() {
        this.mockito.finishMocking();
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForPatient() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Patient.class));
        assertThat(annotation).contains(ClassAnnotation.RESOURCE);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForReference() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Reference.class));
        assertThat(annotation).contains(ClassAnnotation.DATATYPE);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForAddress() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Address.class));
        assertThat(annotation).contains(ClassAnnotation.DATATYPE);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForPatientCommunicationComponent() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(
                ClassName.get(PatientCommunicationComponent.class));
        assertThat(annotation).contains(ClassAnnotation.BLOCK);
    }

    @Test
    void test_determineClassAnnotationForFrameworkType_ForOtherType() {
        final var annotation = this.introspector.getClassAnnotationForFrameworkType(ClassName.get(Base.class));
        assertThat(annotation).isEmpty();
    }
}
