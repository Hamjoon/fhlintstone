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
package org.fhlintstone.accessors.implementations;

import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;
import lombok.extern.slf4j.XSlf4j;
import org.fhlintstone.process.IContextProvider;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Bundle.BundleType;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.Bundle.SearchEntryMode;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Composition.CompositionStatus;
import org.hl7.fhir.r4.model.Composition.DocumentConfidentiality;
import org.hl7.fhir.r4.model.Composition.DocumentRelationshipType;
import org.hl7.fhir.r4.model.Composition.SectionMode;
import org.hl7.fhir.r4.model.Configuration;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointSystem;
import org.hl7.fhir.r4.model.ContactPoint.ContactPointUse;
import org.hl7.fhir.r4.model.Coverage.CoverageStatus;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName.NameUse;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Identifier.IdentifierUse;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.Patient.LinkType;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UuidType;
import org.hl7.fhir.r4.model.codesystems.CompositionAttestationMode;

/**
 * Implementation of {@link IFrameworkTypeLocator} for FHIR Release R4.
 */
@XSlf4j
public class FrameworkTypeLocatorR4 extends FrameworkTypeLocatorBase {

    /**
     * Default constructor
     *
     * @param contextProvider the {@link IContextProvider} to use
     */
    public FrameworkTypeLocatorR4(IContextProvider contextProvider) {
        super(contextProvider);
    }

    @Override
    protected Optional<TypeName> getWiredImplementation(String resourceURI) {
        logger.entry(resourceURI);

        // This is a manually curated list, built for a specific use case.
        // TODO #14 find a better way to create this mapping
        // TODO #15 also provide this for R4B and R5

        final TypeName className =
                switch (resourceURI) {

                        // HL4 FHIR primitive types
                        // see https://hl7.org/fhir/R4/datatypes.html#primitive
                        // see also
                        // https://hl7.org/fhir/R4/elementdefinition-definitions.html#ElementDefinition.type.code:
                        // "References are URLs that are relative to
                        // http://hl7.org/fhir/StructureDefinition
                        // e.g. "string" is a reference
                        // tohttp://hl7.org/fhir/StructureDefinition/string."
                    case "http://hl7.org/fhir/StructureDefinition/boolean" -> ClassName.get(BooleanType.class);
                    case "http://hl7.org/fhir/StructureDefinition/integer" -> ClassName.get(IntegerType.class);
                    case "http://hl7.org/fhir/StructureDefinition/string" -> ClassName.get(StringType.class);
                    case "http://hl7.org/fhir/StructureDefinition/decimal" -> ClassName.get(DecimalType.class);
                    case "http://hl7.org/fhir/StructureDefinition/uri" -> ClassName.get(UriType.class);
                    case "http://hl7.org/fhir/StructureDefinition/url" -> ClassName.get(UrlType.class);
                    case "http://hl7.org/fhir/StructureDefinition/canonical" -> ClassName.get(CanonicalType.class);
                    case "http://hl7.org/fhir/StructureDefinition/base64Binary" -> ClassName.get(
                            Base64BinaryType.class);
                    case "http://hl7.org/fhir/StructureDefinition/instant" -> ClassName.get(InstantType.class);
                    case "http://hl7.org/fhir/StructureDefinition/date" -> ClassName.get(DateType.class);
                    case "http://hl7.org/fhir/StructureDefinition/dateTime" -> ClassName.get(DateTimeType.class);
                    case "http://hl7.org/fhir/StructureDefinition/time" -> ClassName.get(TimeType.class);
                    case "http://hl7.org/fhir/StructureDefinition/code" -> ClassName.get(CodeType.class);
                    case "http://hl7.org/fhir/StructureDefinition/oid" -> ClassName.get(OidType.class);
                    case "http://hl7.org/fhir/StructureDefinition/id" -> ClassName.get(IdType.class);
                    case "http://hl7.org/fhir/StructureDefinition/markdown" -> ClassName.get(MarkdownType.class);
                    case "http://hl7.org/fhir/StructureDefinition/unsignedInt" -> ClassName.get(UnsignedIntType.class);
                    case "http://hl7.org/fhir/StructureDefinition/positiveInt" -> ClassName.get(PositiveIntType.class);
                    case "http://hl7.org/fhir/StructureDefinition/uuid" -> ClassName.get(UuidType.class);

                        // FHIRPath types
                        // see https://build.fhir.org/fhirpath.html#types
                    case "http://hl7.org/fhirpath/System.Boolean" -> ClassName.get(BooleanType.class);
                    case "http://hl7.org/fhirpath/System.String" -> ClassName.get(StringType.class);
                    case "http://hl7.org/fhirpath/System.Integer" -> ClassName.get(IntegerType.class);
                    case "http://hl7.org/fhirpath/System.Decimal" -> ClassName.get(DecimalType.class);
                    case "http://hl7.org/fhirpath/System.DateTime" -> ClassName.get(DateTimeType.class);
                    case "http://hl7.org/fhirpath/System.Time" -> ClassName.get(TimeType.class);

                        // ===== StructureDefinitions =====
                    case "http://hl7.org/fhir/StructureDefinition/BackboneElement" -> ClassName.get(
                            BackboneElement.class);
                    case "http://hl7.org/fhir/StructureDefinition/Element" -> ClassName.get(Element.class);
                    case "http://hl7.org/fhir/StructureDefinition/Resource" -> ClassName.get(Resource.class);

                        // ===== ValueSets =====
                    case "http://hl7.org/fhir/ValueSet/administrative-gender" -> ParameterizedTypeName.get(
                            Enumeration.class, AdministrativeGender.class);
                    case "http://hl7.org/fhir/ValueSet/bundle-type" -> ParameterizedTypeName.get(
                            Enumeration.class, BundleType.class);
                    case "http://hl7.org/fhir/ValueSet/composition-attestation-mode" -> ParameterizedTypeName.get(
                            Enumeration.class, CompositionAttestationMode.class);
                    case "http://hl7.org/fhir/ValueSet/composition-status" -> ParameterizedTypeName.get(
                            Enumeration.class, CompositionStatus.class);
                    case "http://hl7.org/fhir/ValueSet/contact-point-system" -> ParameterizedTypeName.get(
                            Enumeration.class, ContactPointSystem.class);
                    case "http://hl7.org/fhir/ValueSet/contact-point-use" -> ParameterizedTypeName.get(
                            Enumeration.class, ContactPointUse.class);
                        // "http://hl7.org/fhir/ValueSet/coverage-class" -> just a CodeableConcept
                        // "http://hl7.org/fhir/ValueSet/coverage-copay-type" -> just a CodeableConcept
                        // "http://hl7.org/fhir/ValueSet/doc-typecodes" -> just a CodeableConcept
                    case "http://hl7.org/fhir/ValueSet/document-relationship-type" -> ParameterizedTypeName.get(
                            Enumeration.class, DocumentRelationshipType.class);
                    case "http://hl7.org/fhir/ValueSet/fm-status" -> ParameterizedTypeName.get(
                            Enumeration.class, CoverageStatus.class);
                    case "http://hl7.org/fhir/ValueSet/http-verb" -> ParameterizedTypeName.get(
                            Enumeration.class, HTTPVerb.class);
                        // "http://hl7.org/fhir/ValueSet/identifier-type" -> just a CodeableConcept
                    case "http://hl7.org/fhir/ValueSet/identifier-use" -> ParameterizedTypeName.get(
                            Enumeration.class, IdentifierUse.class);
                        // "http://hl7.org/fhir/ValueSet/iso3166-1-2" -> apparently not mapped
                        // "http://hl7.org/fhir/ValueSet/languages" -> just a CodeableConcept
                    case "http://hl7.org/fhir/ValueSet/link-type" -> ParameterizedTypeName.get(
                            Enumeration.class, LinkType.class);
                        // "http://hl7.org/fhir/ValueSet/list-empty-reason" -> just a CodeableConcept
                    case "http://hl7.org/fhir/ValueSet/list-mode" -> ParameterizedTypeName.get(
                            Enumeration.class, SectionMode.class);
                        // "http://hl7.org/fhir/ValueSet/list-order" -> just a CodeableConcept
                        // "http://hl7.org/fhir/ValueSet/marital-status" -> just a CodeableConcept
                        // "http://hl7.org/fhir/ValueSet/mimetypes" -> just a CodeType
                        // "http://hl7.org/fhir/ValueSet/name-part-qualifier" -> apparently not mapped
                    case "http://hl7.org/fhir/ValueSet/name-use" -> ParameterizedTypeName.get(
                            Enumeration.class, NameUse.class);
                        // "http://hl7.org/fhir/ValueSet/patient-contactrelationship" -> just a
                        // CodeableConcept
                    case "http://hl7.org/fhir/ValueSet/resource-types" -> ClassName.get(UriType.class);
                    case "http://hl7.org/fhir/ValueSet/search-entry-mode" -> ParameterizedTypeName.get(
                            Enumeration.class, SearchEntryMode.class);
                        // "http://hl7.org/fhir/ValueSet/security-labels" -> just a Coding
                        // "http://hl7.org/fhir/ValueSet/signature-type" -> just a Coding
                        // "http://hl7.org/fhir/ValueSet/subscriber-relationship" -> just a
                        // CodeableConcept
                    case "http://terminology.hl7.org/ValueSet/v3-ConfidentialityClassification" -> ParameterizedTypeName
                            .get(Enumeration.class, DocumentConfidentiality.class);

                        // =====
                    default -> null;
                };
        final Optional<TypeName> result = className == null ? Optional.empty() : Optional.of(className);
        return logger.exit(result);
    }

    @Override
    public TypeName getConfigurationType() {
        return ClassName.get(Configuration.class);
    }

    @Override
    public TypeName getBackboneElementType() {
        return ClassName.get(BackboneElement.class);
    }

    @Override
    public TypeName getExtensionType() {
        return ClassName.get(Extension.class);
    }

    @Override
    public TypeName getGenericType() {
        return ClassName.get(Type.class);
    }

    @Override
    public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
        logger.entry(frameworkType);
        if (frameworkType.equals(ClassName.get(Base64BinaryType.class))) {
            return logger.exit(Optional.of(ArrayTypeName.of(TypeName.BYTE)));
        } else if (frameworkType.equals(ClassName.get(BooleanType.class))) {
            return logger.exit(Optional.of(TypeName.BOOLEAN));
        } else if (frameworkType.equals(ClassName.get(CanonicalType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(CodeType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(DateTimeType.class))) {
            return logger.exit(Optional.of(ClassName.get(Date.class)));
        } else if (frameworkType.equals(ClassName.get(DateType.class))) {
            return logger.exit(Optional.of(ClassName.get(Date.class)));
        } else if (frameworkType.equals(ClassName.get(DecimalType.class))) {
            return logger.exit(Optional.of(ClassName.get(BigDecimal.class)));
        } else if (frameworkType.equals(ClassName.get(IdType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(InstantType.class))) {
            return logger.exit(Optional.of(ClassName.get(Date.class)));
        } else if (frameworkType.equals(ClassName.get(IntegerType.class))) {
            return logger.exit(Optional.of(TypeName.INT));
        } else if (frameworkType.equals(ClassName.get(MarkdownType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(OidType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(PositiveIntType.class))) {
            return logger.exit(Optional.of(TypeName.INT));
        } else if (frameworkType.equals(ClassName.get(StringType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(TimeType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(UnsignedIntType.class))) {
            return logger.exit(Optional.of(TypeName.INT));
        } else if (frameworkType.equals(ClassName.get(UriType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else if (frameworkType.equals(ClassName.get(UuidType.class))) {
            return logger.exit(Optional.of(ClassName.get(String.class)));
        } else {
            return logger.exit(Optional.empty());
        }
    }
}
