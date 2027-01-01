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
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.Optional;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Patient.PatientCommunicationComponent;
import org.hl7.fhir.r4.model.Reference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.packages.IPackageRegistry;

@ExtendWith(MockitoExtension.class)
class StructureDefinitionIntrospector_getClassAnnotationForFrameworkType_Test {

    /**
     * Shared, immutable fixtures for all test cases of this class.
     */
    private static ClassName patientType;

    private static ClassName referenceType;

    private static ClassName addressType;

    private static ClassName blockType;

    private static ClassName unannotatedType;

    private static ClassName unknownType;

    private static TypeName parameterizedType;

    @Mock
    IAccessorProvider accessorProvider;

    @Mock
    IPackageRegistry packageRegistry;

    @Mock
    IFrameworkTypeLocator frameworkTypeLocator;

    StructureDefinitionIntrospector introspector;

    @BeforeAll
    static void setupBeforeAll() {
        // given: build the (stateless) test fixtures once for all test cases
        patientType = ClassName.get(Patient.class);
        referenceType = ClassName.get(Reference.class);
        addressType = ClassName.get(Address.class);
        blockType = ClassName.get(PatientCommunicationComponent.class);
        unannotatedType = ClassName.get(Base.class);
        unknownType = ClassName.get("de.fhlintstone.does.not.exist", "NoSuchFrameworkClass");
        parameterizedType = ParameterizedTypeName.get(ClassName.get(java.util.List.class), patientType);
    }

    @BeforeEach
    void setupBeforeEach() {
        // the mocks are initialized by the MockitoExtension (strict stubs by default)
        this.introspector = new StructureDefinitionIntrospector(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @AfterEach
    void teardownAfterEach() {
        this.introspector = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        patientType = null;
        referenceType = null;
        addressType = null;
        blockType = null;
        unannotatedType = null;
        unknownType = null;
        parameterizedType = null;
    }

    @Test
    void test_getClassAnnotationForFrameworkType_ForResource() {
        // given
        final var frameworkType = patientType;
        // when
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(annotation).contains(ClassAnnotation.RESOURCE);
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    void test_getClassAnnotationForFrameworkType_ForDatatype() {
        // given
        final var frameworkType = referenceType;
        // when
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(annotation).contains(ClassAnnotation.DATATYPE);
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    void test_getClassAnnotationForFrameworkType_ForSecondDatatype() {
        // given
        final var frameworkType = addressType;
        // when
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(annotation).contains(ClassAnnotation.DATATYPE);
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    void test_getClassAnnotationForFrameworkType_ForBlock() {
        // given
        final var frameworkType = blockType;
        // when
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(annotation).contains(ClassAnnotation.BLOCK);
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    void test_getClassAnnotationForFrameworkType_ForUnannotatedClass() {
        // given
        final var frameworkType = unannotatedType;
        // when
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(annotation).isEmpty();
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    void test_getClassAnnotationForFrameworkType_ForNonLoadableClass() {
        // given
        final var frameworkType = unknownType;
        // when
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(annotation).isEmpty();
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    void test_getClassAnnotationForFrameworkType_ForParameterizedType() {
        // given
        final TypeName frameworkType = parameterizedType;
        // when
        final Optional<ClassAnnotation> annotation = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(annotation).isEmpty();
        verifyNoInteractions(this.accessorProvider, this.packageRegistry, this.frameworkTypeLocator);
    }

    @Test
    void test_getClassAnnotationForFrameworkType_IsIdempotent() {
        // given
        final var frameworkType = patientType;
        // when
        final Optional<ClassAnnotation> first = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        final Optional<ClassAnnotation> second = this.introspector.getClassAnnotationForFrameworkType(frameworkType);
        // then
        assertThat(first).contains(ClassAnnotation.RESOURCE);
        assertThat(second).isEqualTo(first);
    }
}
