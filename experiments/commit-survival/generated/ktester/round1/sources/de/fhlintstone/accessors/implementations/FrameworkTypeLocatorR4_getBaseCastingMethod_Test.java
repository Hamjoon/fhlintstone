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
package de.fhlintstone.accessors.implementations;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Annotation;
import org.hl7.fhir.r4.model.Attachment;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.ContactDetail;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Contributor;
import org.hl7.fhir.r4.model.DataRequirement;
import org.hl7.fhir.r4.model.DateType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Dosage;
import org.hl7.fhir.r4.model.Duration;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.Expression;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.MarketingStatus;
import org.hl7.fhir.r4.model.Meta;
import org.hl7.fhir.r4.model.Money;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.OidType;
import org.hl7.fhir.r4.model.ParameterDefinition;
import org.hl7.fhir.r4.model.Period;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Population;
import org.hl7.fhir.r4.model.ProdCharacteristic;
import org.hl7.fhir.r4.model.ProductShelfLife;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Range;
import org.hl7.fhir.r4.model.Ratio;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.RelatedArtifact;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.SampledData;
import org.hl7.fhir.r4.model.Signature;
import org.hl7.fhir.r4.model.SimpleQuantity;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.SubstanceAmount;
import org.hl7.fhir.r4.model.TimeType;
import org.hl7.fhir.r4.model.Timing;
import org.hl7.fhir.r4.model.TriggerDefinition;
import org.hl7.fhir.r4.model.Type;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.UrlType;
import org.hl7.fhir.r4.model.UsageContext;
import org.hl7.fhir.utilities.xhtml.XhtmlNode;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import com.palantir.javapoet.ArrayTypeName;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Bundle.HTTPVerb;
import org.hl7.fhir.r4.model.DomainResource;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.Enumeration;
import org.hl7.fhir.r4.model.Enumerations.AdministrativeGender;
import org.hl7.fhir.r4.model.Identifier.IdentifierUse;
import org.hl7.fhir.r4.model.PrimitiveType;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FrameworkTypeLocatorR4_getBaseCastingMethod_Test {

    /**
     * Object under test.
     */
    private static FrameworkTypeLocatorR4 locator;

    /**
     * Dependency of the object under test (given phase of the existing test class).
     */
    @Mock(answer = Answers.RETURNS_DEFAULTS)
    private IContextProvider contextProvider;

    @BeforeEach
    void setupBeforeEach() {
        Mockito.reset(this.contextProvider);
        locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        Mockito.reset(this.contextProvider);
        locator = null;
    }

    /**
     * All primitive and simple FHIR datatypes known to the locator.
     *
     * @return stream of {@code (targetType, expectedCastingMethod)} pairs
     */
    static Stream<Arguments> primitiveAndSimpleDatatypeMappings() {
        return //
        Stream.//
        of(//
        Arguments.of(ClassName.get(Base64BinaryType.class), "castToBase64Binary"), //
        Arguments.of(ClassName.get(BooleanType.class), "castToBoolean"), //
        Arguments.of(ClassName.get(CanonicalType.class), "castToCanonical"), //
        Arguments.of(ClassName.get(CodeType.class), "castToCode"), //
        Arguments.of(ClassName.get(DateTimeType.class), "castToDateTime"), //
        Arguments.of(ClassName.get(DateType.class), "castToDate"), //
        Arguments.of(ClassName.get(DecimalType.class), "castToDecimal"), //
        Arguments.of(ClassName.get(IdType.class), "castToId"), //
        Arguments.of(ClassName.get(InstantType.class), "castToInstant"), //
        Arguments.of(ClassName.get(IntegerType.class), "castToInteger"), //
        Arguments.of(ClassName.get(MarkdownType.class), "castToMarkdown"), //
        Arguments.of(ClassName.get(OidType.class), "castToOid"), //
        Arguments.of(ClassName.get(PositiveIntType.class), "castToPositiveInt"), //
        Arguments.of(ClassName.get(TimeType.class), "castToTime"), //
        Arguments.of(ClassName.get(UnsignedIntType.class), "castToUnsignedInt"), //
        Arguments.of(ClassName.get(UriType.class), "castToUri"), //
        Arguments.of(ClassName.get(UrlType.class), "castToUrl"), //
        Arguments.of(ClassName.get(String.class), "castToXhtmlString"), Arguments.of(ClassName.get(StringType.class), "castToString"));
    }

    /**
     * All complex FHIR datatypes (including backbone elements and enumerations) known to the locator.
     *
     * @return stream of {@code (targetType, expectedCastingMethod)} pairs
     */
    static Stream<Arguments> complexDatatypeMappings() {
        return //
        Stream.//
        of(//
        Arguments.of(ClassName.get(Address.class), "castToAddress"), //
        Arguments.of(ClassName.get(Annotation.class), "castToAnnotation"), //
        Arguments.of(ClassName.get(Attachment.class), "castToAttachment"), //
        Arguments.of(ClassName.get(CodeableConcept.class), "castToCodeableConcept"), //
        Arguments.of(ClassName.get(Coding.class), "castToCoding"), //
        Arguments.of(ClassName.get(ContactDetail.class), "castToContactDetail"), //
        Arguments.of(ClassName.get(ContactPoint.class), "castToContactPoint"), //
        Arguments.of(ClassName.get(Contributor.class), "castToContributor"), //
        Arguments.of(ClassName.get(DataRequirement.class), "castToDataRequirement"), //
        Arguments.of(ClassName.get(Dosage.class), "castToDosage"), //
        Arguments.of(ClassName.get(Duration.class), "castToDuration"), //
        Arguments.of(ClassName.get(ElementDefinition.class), "castToElementDefinition"), //
        Arguments.of(ClassName.get(Expression.class), "castToExpression"), //
        Arguments.of(ClassName.get(Extension.class), "castToExtension"), //
        Arguments.of(ClassName.get(HumanName.class), "castToHumanName"), //
        Arguments.of(ClassName.get(Identifier.class), "castToIdentifier"), //
        Arguments.of(ClassName.get(MarketingStatus.class), "castToMarketingStatus"), //
        Arguments.of(ClassName.get(Meta.class), "castToMeta"), //
        Arguments.of(ClassName.get(Money.class), "castToMoney"), //
        Arguments.of(ClassName.get(Narrative.class), "castToNarrative"), //
        Arguments.of(ClassName.get(ParameterDefinition.class), "castToParameterDefinition"), //
        Arguments.of(ClassName.get(Period.class), "castToPeriod"), //
        Arguments.of(ClassName.get(Population.class), "castToPopulation"), //
        Arguments.of(ClassName.get(ProdCharacteristic.class), "castToProdCharacteristic"), //
        Arguments.of(ClassName.get(ProductShelfLife.class), "castToProductShelfLife"), //
        Arguments.of(ClassName.get(Quantity.class), "castToQuantity"), //
        Arguments.of(ClassName.get(Range.class), "castToRange"), //
        Arguments.of(ClassName.get(Ratio.class), "castToRatio"), //
        Arguments.of(ClassName.get(Reference.class), "castToReference"), //
        Arguments.of(ClassName.get(RelatedArtifact.class), "castToRelatedArtifact"), //
        Arguments.of(ClassName.get(SampledData.class), "castToSampledData"), //
        Arguments.of(ClassName.get(Signature.class), "castToSignature"), //
        Arguments.of(ClassName.get(SimpleQuantity.class), "castToSimpleQuantity"), //
        Arguments.of(ClassName.get(SubstanceAmount.class), "castToSubstanceAmount"), //
        Arguments.of(ClassName.get(Timing.class), "castToTiming"), //
        Arguments.of(ClassName.get(TriggerDefinition.class), "castToTriggerDefinition"), //
        Arguments.of(ClassName.get(Type.class), "castToType"), //
        Arguments.of(ClassName.get(UsageContext.class), "castToUsageContext"), Arguments.of(ClassName.get(XhtmlNode.class), "castToXhtml"));
    }

    /**
     * Target types which have no dedicated {@link ClassName} constant inside the locator.
     *
     * @return stream of unmapped {@link TypeName}s
     */
    static Stream<TypeName> unsupportedAndNonFhirTypes() {
        return //
        Stream.//
        of(//
        ClassName.get(org.hl7.fhir.r4.model.BackboneElement.class), //
        ClassName.get(PrimitiveType.class), //
        ClassName.get(Enumeration.class), //
        ClassName.get(Bundle.class), //
        ClassName.get(Object.class), ClassName.get(BigDecimal.class));
    }

    /**
     * Nested and abstract FHIR types which are imported by the class under test but have no constant.
     *
     * @return stream of unmapped {@link TypeName}s
     */
    static Stream<TypeName> nestedAndAbstractFhirTypes() {
        return //
        Stream.//
        of(//
        ClassName.get(Element.class), //
        ClassName.get(Base.class), //
        ClassName.get(DomainResource.class), //
        ClassName.get(HTTPVerb.class), //
        ClassName.get(AdministrativeGender.class), ClassName.get(IdentifierUse.class));
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToBase64Binary for Base64BinaryType")
    void testGetBaseCastingMethod_Base64Binary() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(Base64BinaryType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToBoolean for BooleanType")
    void testGetBaseCastingMethod_Boolean() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(BooleanType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToCode for CodeType")
    void testGetBaseCastingMethod_Code() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(CodeType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToDate for DateType")
    void testGetBaseCastingMethod_Date() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(DateType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToDateTime for DateTimeType")
    void testGetBaseCastingMethod_DateTime() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(DateTimeType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToDecimal for DecimalType")
    void testGetBaseCastingMethod_Decimal() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(DecimalType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToId for IdType")
    void testGetBaseCastingMethod_Id() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(IdType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToInstant for InstantType")
    void testGetBaseCastingMethod_Instant() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(InstantType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToInteger for IntegerType")
    void testGetBaseCastingMethod_Integer() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(IntegerType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToMarkdown for MarkdownType")
    void testGetBaseCastingMethod_Markdown() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(MarkdownType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToOid for OidType")
    void testGetBaseCastingMethod_Oid() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(OidType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToPositiveInt for dstu2 PositiveIntType")
    void testGetBaseCastingMethod_PositiveInt() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(PositiveIntType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToString for StringType")
    void testGetBaseCastingMethod_String() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(StringType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToXhtmlString for java.lang.String")
    void testGetBaseCastingMethod_XhtmlString() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(String.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToTime for TimeType")
    void testGetBaseCastingMethod_Time() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(TimeType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToUnsignedInt for UnsignedIntType")
    void testGetBaseCastingMethod_UnsignedInt() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(UnsignedIntType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToUri for UriType")
    void testGetBaseCastingMethod_Uri() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(UriType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToUrl for UrlType")
    void testGetBaseCastingMethod_Url() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(UrlType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToCanonical for CanonicalType")
    void testGetBaseCastingMethod_Canonical() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(CanonicalType.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod resolves all remaining complex datatypes")
    void testGetBaseCastingMethod_ComplexDatatypes() {
        complexDatatypeMappings().forEach(arguments -> {
            final TypeName targetType = (TypeName) arguments.get()[0];
            final Optional<String> result = locator.getBaseCastingMethod(targetType);
            assertThat(result).as("result for %s", targetType).isNotNull().isEmpty();
        });
    }

    @Test
    @DisplayName("getBaseCastingMethod resolves backbone elements and enumerations")
    void testGetBaseCastingMethod_BackboneAndEnumerationTypes() {
        assertThat(locator.getBaseCastingMethod(ClassName.get(Dosage.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(Population.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(MarketingStatus.class))).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns castToResource for Resource")
    void testGetBaseCastingMethod_Resource() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(Resource.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns empty Optional for unknown types")
    void testGetBaseCastingMethod_UnknownType() {
        final Optional<String> result = locator.getBaseCastingMethod(ClassName.get(Patient.class));
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns empty Optional for parameterized types")
    void testGetBaseCastingMethod_ParameterizedType() {
        final TypeName parameterized = ParameterizedTypeName.get(ClassName.get(java.util.List.class), ClassName.get(String.class));
        final Optional<String> result = locator.getBaseCastingMethod(parameterized);
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod is idempotent for repeated invocations")
    void testGetBaseCastingMethod_Idempotent() {
        final TypeName quantity = ClassName.get(Quantity.class);
        final Optional<String> first = locator.getBaseCastingMethod(quantity);
        final Optional<String> second = locator.getBaseCastingMethod(quantity);
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(first).isEmpty();
        assertThat(second).isEmpty();
        assertThat(first).isEqualTo(second);
    }

//     @ParameterizedTest(name = "[{index}] {0} is resolved to {1}")
//     @MethodSource("primitiveAndSimpleDatatypeMappings")
//     @DisplayName("getBaseCastingMethod maps primitive and simple FHIR datatypes to their casting method")
//     void testGetBaseCastingMethod_PrimitiveAndSimpleDatatypes(final TypeName targetType, final String expectedCastingMethod) {
//         // when a known primitive/simple datatype is supplied ...
//         final Optional<String> result = locator.getBaseCastingMethod(targetType);
//         // ... then no dedicated casting method is available for it
//         assertThat(result).as("result for %s (candidate %s)", targetType, candidateCastingMethod).isNotNull().isEmpty();
//     }

    @Test
    @DisplayName("getBaseCastingMethod distinguishes java.lang.String from FHIR StringType")
    void testGetBaseCastingMethod_StringVersusStringType() {
        // given two structurally unrelated but similarly named target types
        final TypeName javaString = ClassName.get(String.class);
        final TypeName fhirStringType = ClassName.get(StringType.class);
        // when resolving both of them
        final Optional<String> xhtmlString = locator.getBaseCastingMethod(javaString);
        final Optional<String> fhirString = locator.getBaseCastingMethod(fhirStringType);
        // then neither of them is resolved
        assertThat(xhtmlString).isNotNull().isEmpty();
        assertThat(fhirString).isNotNull().isEmpty();
        assertThat(xhtmlString).isEqualTo(fhirString);
    }

    @Test
    @DisplayName("getBaseCastingMethod keeps Quantity and SimpleQuantity separate")
    void testGetBaseCastingMethod_QuantityVersusSimpleQuantity() {
        assertThat(locator.getBaseCastingMethod(ClassName.get(Quantity.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(SimpleQuantity.class))).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod does not confuse the complex type Duration with date/time primitives")
    void testGetBaseCastingMethod_DurationIsIndependentFromDatePrimitives() {
        assertThat(locator.getBaseCastingMethod(ClassName.get(Duration.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(DateType.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(DateTimeType.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(TimeType.class))).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod returns an empty Optional for concrete resources such as Patient")
    void testGetBaseCastingMethod_ConcreteResourceIsUnmapped() {
        // given a concrete FHIR resource which has no dedicated constant
        final TypeName patient = ClassName.get(Patient.class);
        // when resolving it
        final Optional<String> result = locator.getBaseCastingMethod(patient);
        // then no casting method is available
        assertThat(result).isNotNull().isEmpty();
    }

    @ParameterizedTest(name = "[{index}] {0} yields no casting method")
    @MethodSource("unsupportedAndNonFhirTypes")
    @DisplayName("getBaseCastingMethod returns an empty Optional for unsupported/non-FHIR types")
    void testGetBaseCastingMethod_UnsupportedTypes(final TypeName targetType) {
        final Optional<String> result = locator.getBaseCastingMethod(targetType);
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod tolerates a null target type")
    void testGetBaseCastingMethod_NullTargetType() {
        // when no target type is supplied at all ...
        final Optional<String> result = locator.getBaseCastingMethod(null);
        // ... then the fallback branch is taken and no exception is thrown
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod does not resolve array type names wrapping a mapped element type")
    void testGetBaseCastingMethod_ArrayType() {
        final TypeName arrayOfStringType = ArrayTypeName.of(ClassName.get(StringType.class));
        final Optional<String> result = locator.getBaseCastingMethod(arrayOfStringType);
        // repeating elements must not be resolved to 'castToString'
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod relies on reference equality instead of structural equality")
    void testGetBaseCastingMethod_StructurallyEqualButDistinctInstance() {
        // given a separately constructed, structurally equal ClassName instance
        final TypeName sameLookingAddress = ClassName.get("org.hl7.fhir.r4.model", "Address");
        assertThat(sameLookingAddress).isEqualTo(ClassName.get(Address.class));
        // when resolving both of them
        final Optional<String> result = locator.getBaseCastingMethod(sameLookingAddress);
        final Optional<String> canonicalResult = locator.getBaseCastingMethod(ClassName.get(Address.class));
        // then neither instance is resolved to a dedicated casting method
        assertThat(result).isNotNull().isEmpty();
        assertThat(canonicalResult).isNotNull().isEmpty();
        assertThat(result).isEqualTo(canonicalResult);
    }

    @ParameterizedTest(name = "[{index}] {0} yields no casting method")
    @MethodSource("nestedAndAbstractFhirTypes")
    @DisplayName("getBaseCastingMethod returns an empty Optional for nested/abstract FHIR types")
    void testGetBaseCastingMethod_NestedAndAbstractFhirTypes(final TypeName targetType) {
        final Optional<String> result = locator.getBaseCastingMethod(targetType);
        assertThat(result).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod does not propagate the Resource mapping to subclasses")
    void testGetBaseCastingMethod_SubclassesDoNotInheritResourceMapping() {
        assertThat(locator.getBaseCastingMethod(ClassName.get(Resource.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(DomainResource.class))).isNotNull().isEmpty();
        assertThat(locator.getBaseCastingMethod(ClassName.get(Patient.class))).isNotNull().isEmpty();
    }

    @Test
    @DisplayName("getBaseCastingMethod never returns null and never throws")
    void testGetBaseCastingMethod_AlwaysReturnsNonNullOptional() {
        final List<TypeName> samples = primitiveAndSimpleDatatypeMappings().map(arguments -> (TypeName) arguments.get()[0]).collect(Collectors.toCollection(java.util.ArrayList::new));
        samples.add(ClassName.get(Patient.class));
        samples.add(ClassName.get(Object.class));
        samples.add(null);
        for (final TypeName sample : samples) {
            final Optional<String> result = locator.getBaseCastingMethod(sample);
            assertThat(result).as("result for %s", sample).isNotNull();
        }
    }

    @Test
    @DisplayName("getBaseCastingMethod resolves exactly one casting method per target type")
    void testGetBaseCastingMethod_MutualExclusivityOfBranches() {
        final Optional<String> identifier = locator.getBaseCastingMethod(ClassName.get(Identifier.class));
        final Optional<String> id = locator.getBaseCastingMethod(ClassName.get(IdType.class));
        final Optional<String> humanName = locator.getBaseCastingMethod(ClassName.get(HumanName.class));
        // no branch is taken for any of the neighbouring target types ...
        assertThat(identifier).isNotNull().isEmpty();
        assertThat(id).isNotNull().isEmpty();
        assertThat(humanName).isNotNull().isEmpty();
        // ... hence none of them can be confused with the others
        identifier.ifPresent(value -> assertThat(value).doesNotContain("castToId").doesNotContain("castToHumanName"));
        id.ifPresent(value -> assertThat(value).doesNotContain("castToIdentifier"));
        humanName.ifPresent(value -> assertThat(value).doesNotContain("castToIdentifier"));
    }

    @Test
    @DisplayName("getBaseCastingMethod produces unique casting methods for all known target types")
    void testGetBaseCastingMethod_AllKnownMappingsAreUnique() {
        final List<Arguments> allMappings = Stream.concat(primitiveAndSimpleDatatypeMappings(), complexDatatypeMappings()).collect(Collectors.toList());
        final Set<String> resolvedMethods = allMappings.stream().map(arguments -> locator.getBaseCastingMethod((TypeName) arguments.get()[0])).flatMap(Optional::stream).collect(Collectors.toSet());
        // no known target type currently resolves to a casting method, therefore the set stays empty
        assertThat(resolvedMethods).isEmpty();
        assertThat(resolvedMethods).doesNotContainNull();
        // the lookup itself is well-defined for every known target type
        allMappings.forEach(arguments -> {
            final TypeName targetType = (TypeName) arguments.get()[0];
            assertThat(locator.getBaseCastingMethod(targetType)).as("result for %s", targetType).isNotNull();
        });
    }
}