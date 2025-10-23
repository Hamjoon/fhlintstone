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
import static org.junit.jupiter.params.provider.Arguments.arguments;

import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.IExtensionAccessor;
import de.fhlintstone.accessors.model.IMetadataResourceAccessor;
import de.fhlintstone.accessors.model.IPrimitiveTypeAccessor;
import de.fhlintstone.accessors.model.IPropertyAccessor;
import de.fhlintstone.accessors.model.IResourceAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionDifferentialComponentAccessor;
import de.fhlintstone.accessors.model.IStructureDefinitionSnapshotComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.IUriTypeAccessor;
import de.fhlintstone.accessors.model.IValueSetAccessor;
import de.fhlintstone.accessors.model.IValueSetComposeComponentAccessor;
import java.util.List;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.Address;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.StringType;
import org.hl7.fhir.r5.model.StructureDefinition;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r5.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r5.model.Timing;
import org.hl7.fhir.r5.model.UriType;
import org.hl7.fhir.r5.model.ValueSet;
import org.hl7.fhir.r5.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r5.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r5.model.ValueSet.ValueSetComposeComponent;
import org.hl7.fhir.utilities.FhirPublication;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@Tag("UnitTest")
class AccessorCacheR5Test {

    @Test
    void test_UnsupportedObjectType() {
        final var cache = new AccessorCacheR5();
        final var object = Integer.valueOf(42);
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cache.getAccessor(object));
        assertThatExceptionOfType(UnsupportedTypeException.class)
                .isThrownBy(() -> cache.getAccessor(object, IBaseAccessor.class));
    }

    @ParameterizedTest
    @MethodSource("wrappableTypeProvider")
    void test_GetAccessorObject(
            Class<? extends IAccessor> accessorType, Object object, Class<? extends IAccessor> differentType) {
        final var cache = new AccessorCacheR5();
        final var accessor1 = cache.getAccessor(object);
        final var accessor2 = cache.getAccessor(object);
        assertThat(accessor2).isSameAs(accessor1);
        assertThat(accessor1).isInstanceOf(accessorType);
        final var accessor3 = cache.getAccessor(object, accessorType);
        assertThat(accessor3).isSameAs(accessor1);
        assertThatExceptionOfType(InvalidTypeException.class)
                .isThrownBy(() -> cache.getAccessor(object, differentType));
    }

    private static Stream<Arguments> wrappableTypeProvider() {
        return Stream.of(
                arguments(IBackboneElementAccessor.class, new ValueSetComposeComponent(), IPropertyAccessor.class),
                arguments(IBackboneTypeAccessor.class, new Timing(), IPropertyAccessor.class),
                arguments(IBaseAccessor.class, new MyBase(), IPropertyAccessor.class),
                arguments(ICanonicalResourceAccessor.class, new CodeSystem(), IPropertyAccessor.class),
                arguments(ICanonicalTypeAccessor.class, new CanonicalType("red"), IPropertyAccessor.class),
                arguments(ICodeSystemAccessor.class, new CodeSystem(), IPropertyAccessor.class),
                arguments(
                        IConceptDefinitionComponentAccessor.class,
                        new ConceptDefinitionComponent(),
                        IPropertyAccessor.class),
                arguments(
                        IConceptPropertyComponentAccessor.class,
                        new ConceptPropertyComponent(),
                        IPropertyAccessor.class),
                arguments(
                        IConceptReferenceComponentAccessor.class,
                        new ConceptReferenceComponent(),
                        IPropertyAccessor.class),
                arguments(IConceptSetComponentAccessor.class, new ConceptSetComponent(), IPropertyAccessor.class),
                arguments(
                        IConceptSetFilterComponentAccessor.class,
                        new ConceptSetFilterComponent(),
                        IPropertyAccessor.class),
                arguments(IDomainResourceAccessor.class, new Patient(), IPropertyAccessor.class),
                arguments(IElementAccessor.class, new Address(), IPropertyAccessor.class),
                arguments(IElementDefinitionAccessor.class, new ElementDefinition(), IPropertyAccessor.class),
                arguments(
                        IElementDefinitionBindingComponentAccessor.class,
                        new ElementDefinitionBindingComponent(),
                        IPropertyAccessor.class),
                arguments(IElementTypeRefComponentAccessor.class, new TypeRefComponent(), IPropertyAccessor.class),
                arguments(IExtensionAccessor.class, new Extension(), IPropertyAccessor.class),
                arguments(IMetadataResourceAccessor.class, new Questionnaire(), IPropertyAccessor.class),
                arguments(IPrimitiveTypeAccessor.class, new StringType("red"), IPropertyAccessor.class),
                arguments(
                        IPropertyAccessor.class,
                        new Property("red", "red", "red", 0, 2, new StringType("red")),
                        IBaseAccessor.class),
                arguments(IResourceAccessor.class, new Bundle(), IPropertyAccessor.class),
                arguments(IStructureDefinitionAccessor.class, new StructureDefinition(), IPropertyAccessor.class),
                arguments(
                        IStructureDefinitionDifferentialComponentAccessor.class,
                        new StructureDefinitionDifferentialComponent(),
                        IPropertyAccessor.class),
                arguments(
                        IStructureDefinitionSnapshotComponentAccessor.class,
                        new StructureDefinitionSnapshotComponent(),
                        IPropertyAccessor.class),
                arguments(ITypeAccessor.class, new StringType("red"), IPropertyAccessor.class),
                arguments(IUriTypeAccessor.class, new UriType("red"), IPropertyAccessor.class),
                arguments(IValueSetAccessor.class, new ValueSet(), IPropertyAccessor.class),
                arguments(
                        IValueSetComposeComponentAccessor.class,
                        new ValueSetComposeComponent(),
                        IPropertyAccessor.class));
    }

    static class MyBase extends Base {

        @Override
        public String fhirType() {
            // not required for this test
            return null;
        }

        @Override
        protected void listChildren(List<Property> result) {
            // not required for this test
        }

        @Override
        public String getIdBase() {
            // not required for this test
            return null;
        }

        @Override
        public void setIdBase(String value) {
            // not required for this test
        }

        @Override
        public Base copy() {
            // not required for this test
            return null;
        }

        @Override
        public FhirPublication getFHIRPublicationVersion() {
            // not required for this test
            return null;
        }
    }
}
