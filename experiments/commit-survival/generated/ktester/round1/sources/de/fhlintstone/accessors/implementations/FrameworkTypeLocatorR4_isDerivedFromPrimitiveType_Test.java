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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import java.util.List;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.DateTimeType;
import org.hl7.fhir.r4.model.DecimalType;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.UriType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import de.fhlintstone.process.IContextProvider;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.MarkdownType;
import org.hl7.fhir.r4.model.UnsignedIntType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FrameworkTypeLocatorR4_isDerivedFromPrimitiveType_Test {

    /**
     * Package of the FHIR R4 model classes that are used within these tests.
     */
    private static final String FHIR_R4_MODEL_PACKAGE = "org.hl7.fhir.r4.model";

    /**
     * The mocked dependency that is injected into the class under test.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The instance under test.
     */
    private FrameworkTypeLocatorR4 locator;

    @BeforeEach
    void setupBeforeEach() {
        Mockito.reset(this.contextProvider);
        // given: a type locator that is wired with the mocked context provider
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
        assertNotNull(this.locator, "The type locator under test must be created.");
    }

    @AfterEach
    void teardownAfterEach() {
        // when: releasing the reference to the instance under test
        this.locator = null;
        Mockito.reset(this.contextProvider);
    }

    /**
     * Provides all {@link ClassName} arguments that resolve to a FHIR R4 primitive datatype
     * (i.e. a class assignable to {@link PrimitiveType}).
     */
    private static Stream<Arguments> resolvablePrimitiveTypeNames() {
        return Stream.of(// constructed from package + simple name (no class literal available)
        Arguments.of("StringType via package/simple name", ClassName.get(FHIR_R4_MODEL_PACKAGE, "StringType")), // constructed from a class literal
        Arguments.of("BooleanType via class literal", ClassName.get(BooleanType.class)), Arguments.of("DecimalType via class literal", ClassName.get(DecimalType.class)), Arguments.of("UriType via package/simple name", ClassName.get(FHIR_R4_MODEL_PACKAGE, "UriType")));
    }

    /**
     * Provides all {@link ClassName} arguments whose class is resolvable but which are
     * <strong>not</strong> derived from {@link PrimitiveType}.
     */
    private static Stream<Arguments> resolvableNonPrimitiveTypeNames() {
        return Stream.of(Arguments.of("Patient is a Resource", ClassName.get(FHIR_R4_MODEL_PACKAGE, "Patient")), Arguments.of("BackboneElement is a complex element", ClassName.get(FHIR_R4_MODEL_PACKAGE, "BackboneElement")), Arguments.of("Base is a very general supertype", ClassName.get(FHIR_R4_MODEL_PACKAGE, "Base")), Arguments.of("java.lang.String is a JDK class unrelated to FHIR", ClassName.get("java.lang", "String")));
    }

    /**
     * Provides all {@link ClassName} arguments that cannot be resolved by {@code Class.forName(..)}
     * and therefore trigger the {@code ClassNotFoundException} handling.
     */
    private static Stream<Arguments> unresolvableTypeNames() {
        return Stream.of(Arguments.of("Completely unknown package/class combination", ClassName.get("de.fhlintstone.does.not.exist", "MissingType")), Arguments.of("Canonical name 'int' is not loadable via Class.forName", ClassName.get("int", "")), Arguments.of("Known package but absent class", ClassName.get(FHIR_R4_MODEL_PACKAGE, "NotPresentAtRuntime")));
    }

    /**
     * Provides {@link TypeName} arguments which are <em>not</em> instances of {@link ClassName},
     * hence the pattern matching branch of the method under test is skipped completely.
     */
    private static Stream<Arguments> nonClassNameTypeNames() {
        return Stream.of(Arguments.of("ParameterizedTypeName (List<String>)", ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(String.class))), Arguments.of("ArrayTypeName (String[])", ArrayTypeName.of(ClassName.get(String.class))), Arguments.of("Arbitrary foreign TypeName implementation", // A hand written/custom TypeName implementation cannot be expressed outside
        // of the com.palantir.javapoet package, therefore an arbitrary TypeName
        // instance (which is neither a ClassName, a ParameterizedTypeName nor an
        // ArrayTypeName) is used as stand-in.
        Mockito.mock(TypeName.class)), Arguments.of("null argument", null));
    }

    /**
     * Provides further FHIR R4 datatypes that are derived from {@link PrimitiveType} and which
     * additionally stress different areas of the inheritance chain.
     */
    private static Stream<Arguments> additionalPrimitiveTypeNames() {
        return Stream.of(Arguments.of("IntegerType (numeric primitive)", ClassName.get(FHIR_R4_MODEL_PACKAGE, "IntegerType")), Arguments.of("DateTimeType via class literal", ClassName.get(DateTimeType.class)), Arguments.of("CodeType (deep primitive hierarchy)", ClassName.get(CodeType.class)), Arguments.of("MarkdownType (text oriented primitive)", ClassName.get(MarkdownType.class)), Arguments.of("IdType (identifier style primitive)", ClassName.get(IdType.class)), Arguments.of("Base64BinaryType (binary primitive)", ClassName.get(Base64BinaryType.class)), Arguments.of("UnsignedIntType (unusual numeric primitive)", ClassName.get(UnsignedIntType.class)), Arguments.of("PrimitiveType itself (reflexive assignability)", ClassName.get(PrimitiveType.class)));
    }

    @Test
    void testIsDerivedFromPrimitiveType_booleanType_isTrue() {
        // given
        final TypeName typeName = ClassName.get(BooleanType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "BooleanType derives from PrimitiveType and must be reported as primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_stringType_isTrue() {
        // given
        final TypeName typeName = ClassName.get(StringType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "StringType derives from PrimitiveType and must be reported as primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_integerType_isTrue() {
        // given
        final TypeName typeName = ClassName.get(IntegerType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "IntegerType derives from PrimitiveType and must be reported as primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_decimalType_isTrue() {
        // given
        final TypeName typeName = ClassName.get(DecimalType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "DecimalType derives from PrimitiveType and must be reported as primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_codeType_isTrue() {
        // given
        final TypeName typeName = ClassName.get(CodeType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "CodeType derives from PrimitiveType and must be reported as primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_uriType_isTrue() {
        // given
        final TypeName typeName = ClassName.get(UriType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "UriType derives from PrimitiveType and must be reported as primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_dateTimeType_isTrue() {
        // given
        final TypeName typeName = ClassName.get(DateTimeType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "DateTimeType derives from PrimitiveType and must be reported as primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_resourceType_isFalse() {
        // given
        final TypeName typeName = ClassName.get(Patient.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertFalse(result, "A Resource such as Patient does not derive from PrimitiveType.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_elementType_isFalse() {
        // given
        final TypeName typeName = ClassName.get(Element.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertFalse(result, "Element is the super type of PrimitiveType but not a primitive itself.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_baseType_isFalse() {
        // given
        final TypeName typeName = ClassName.get(Base.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertFalse(result, "Base does not derive from PrimitiveType.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_unresolvableClassName_isFalse() {
        // given: a class name that cannot be resolved on the classpath
        final TypeName typeName = ClassName.get(FHIR_R4_MODEL_PACKAGE, "ThisClassDoesNotExist");
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertFalse(result, "An unresolvable class name must be handled and reported as not primitive.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_parameterizedTypeName_isFalse() {
        // given
        final TypeName typeName = ParameterizedTypeName.get(ClassName.get(List.class), ClassName.get(String.class));
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertFalse(result, "A parameterized type name is not a plain class name and must be false.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_arrayTypeName_isFalse() {
        // given
        final TypeName typeName = ArrayTypeName.of(ClassName.get(StringType.class));
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertFalse(result, "An array type name is not a plain class name and must be false.");
    }

    @Test
    void testIsDerivedFromPrimitiveType_primitiveTypeItself_isTrue() {
        // given
        final TypeName typeName = ClassName.get(PrimitiveType.class);
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(typeName);
        // then
        assertTrue(result, "PrimitiveType itself is assignable to PrimitiveType.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("resolvablePrimitiveTypeNames")
    @DisplayName("ClassName resolving to a FHIR primitive datatype returns true")
    void testIsDerivedFromPrimitiveType_resolvablePrimitiveType_returnsTrue(final String description, final TypeName typeName) {
        // given: the type name is prepared by the data provider
        // when
        final boolean result = assertDoesNotThrow(() -> this.locator.isDerivedFromPrimitiveType(typeName));
        // then
        assertTrue(result, () -> description + ": the class is assignable to PrimitiveType and must be reported as primitive.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("resolvableNonPrimitiveTypeNames")
    @DisplayName("ClassName resolving to a non-primitive type returns false")
    void testIsDerivedFromPrimitiveType_resolvableNonPrimitiveType_returnsFalse(final String description, final TypeName typeName) {
        // given: the type name is prepared by the data provider
        // when
        final boolean result = assertDoesNotThrow(() -> this.locator.isDerivedFromPrimitiveType(typeName));
        // then
        assertFalse(result, () -> description + ": the class is resolvable but not derived from PrimitiveType.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unresolvableTypeNames")
    @DisplayName("Unresolvable ClassName is handled gracefully and returns false")
    void testIsDerivedFromPrimitiveType_unresolvableClassName_returnsFalse(final String description, final TypeName typeName) {
        // given: the canonical name cannot be loaded by Class.forName(..)
        // when: the exception must be caught internally and logged as error
        final boolean result = assertDoesNotThrow(() -> this.locator.isDerivedFromPrimitiveType(typeName), "An unresolvable class name must not propagate an exception.");
        // then
        assertFalse(result, () -> description + ": ClassNotFoundException must lead to a 'false' result.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonClassNameTypeNames")
    @DisplayName("Type names that are no ClassName return false without any class loading")
    void testIsDerivedFromPrimitiveType_nonClassNameTypeName_returnsFalse(final String description, final TypeName typeName) {
        // given: the supplied type name is not a plain ClassName (or is null)
        // when
        final boolean result = assertDoesNotThrow(() -> this.locator.isDerivedFromPrimitiveType(typeName), () -> description + ": no exception (e.g. NullPointerException) may be thrown.");
        // then
        assertFalse(result, () -> description + ": the trailing 'return false' path must be taken.");
    }

    @Test
    @DisplayName("A foreign TypeName implementation is not treated as a ClassName")
    void testIsDerivedFromPrimitiveType_foreignTypeNameImplementation_returnsFalse() {
        // given: a TypeName implementation which is neither ClassName, ParameterizedTypeName
        //        nor ArrayTypeName - it simply fails the 'instanceof ClassName' check
        final TypeName customTypeName = Mockito.mock(TypeName.class);
        assertFalse(customTypeName instanceof ClassName, "Precondition: the mock must not be an instance of ClassName.");
        // when
        final boolean result = this.locator.isDerivedFromPrimitiveType(customTypeName);
        // then
        assertFalse(result, "Arbitrary TypeName implementations must default to 'false'.");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalPrimitiveTypeNames")
    @DisplayName("Further FHIR R4 primitive datatypes are recognised as primitive")
    void testIsDerivedFromPrimitiveType_additionalPrimitiveTypes_returnsTrue(final String description, final TypeName typeName) {
        // given: the type name is prepared by the data provider
        // when
        final boolean result = assertDoesNotThrow(() -> this.locator.isDerivedFromPrimitiveType(typeName));
        // then
        assertTrue(result, () -> description + ": the datatype must be detected as derived from PrimitiveType.");
    }

    @Test
    @DisplayName("Sanity check: well known FHIR primitives are reported as primitive")
    void testIsDerivedFromPrimitiveType_wellKnownPrimitives_arePrimitive() {
        // given / when / then: a compact set of representative primitives
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(BooleanType.class)), "BooleanType derives from PrimitiveType.");
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(StringType.class)), "StringType derives from PrimitiveType.");
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(IntegerType.class)), "IntegerType derives from PrimitiveType.");
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(UriType.class)), "UriType derives from PrimitiveType.");
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(DateTimeType.class)), "DateTimeType derives from PrimitiveType.");
    }

    @Test
    @DisplayName("Sanity check: well known FHIR complex types are not reported as primitive")
    void testIsDerivedFromPrimitiveType_wellKnownComplexTypes_areNotPrimitive() {
        // given / when / then
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(Patient.class)), "A Resource such as Patient does not derive from PrimitiveType.");
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(Element.class)), "Element is the super type of PrimitiveType but not a primitive itself.");
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(Base.class)), "Base does not derive from PrimitiveType.");
        assertFalse(this.locator.isDerivedFromPrimitiveType(ClassName.get(BackboneElement.class)), "BackboneElement is a complex element and not a primitive.");
    }
}
