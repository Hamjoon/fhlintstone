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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verifyNoInteractions;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.BackboneElement;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getBackboneElementType_Test {

    /**
     * The expected type name of the FHIR R4 backbone element.
     */
    private static ClassName expectedBackboneElementType;

    /**
     * Mocked dependency of the class under test. It is injected through the
     * constructor of {@link FrameworkTypeLocatorR4}.
     */
    @Mock
    private IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private FrameworkTypeLocatorR4 locator;

    /**
     * A runnable that is allowed to throw while being executed by
     * {@link #invokeIgnoringFailures(SilentAction)}.
     */
    @FunctionalInterface
    private interface SilentAction {

        void run() throws Exception;
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The focal method returns a constant type name, so only the expected
        // value has to be prepared once for all test cases.
        expectedBackboneElementType = ClassName.get(BackboneElement.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a type locator that is wired with a mocked context provider
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        this.locator = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        expectedBackboneElementType = null;
    }

    /**
     * Executes an unrelated locator method and swallows any failure, so that the assertions of
     * the surrounding test still focus exclusively on the backbone element type name.
     */
    private static void invokeIgnoringFailures(final SilentAction action) {
        try {
            action.run();
        } catch (final Exception | LinkageError ignored) {
            // Deliberately ignored: unrelated accessors must never influence BACKBONE_ELEMENT.
        }
    }

    /**
     * Extracts the package portion of a fully qualified type name.
     */
    private static String packageNameOf(final String fullyQualifiedName) {
        final int lastDot = fullyQualifiedName.lastIndexOf('.');
        return lastDot < 0 ? "" : fullyQualifiedName.substring(0, lastDot);
    }

    /**
     * Extracts the simple (top-level) class name portion of a fully qualified type name.
     */
    private static String simpleNameOf(final String fullyQualifiedName) {
        final int lastDot = fullyQualifiedName.lastIndexOf('.');
        return lastDot < 0 ? fullyQualifiedName : fullyQualifiedName.substring(lastDot + 1);
    }

    /**
     * Sanity helper used by the metadata tests: splits a fully qualified name into its segments.
     */
    private static String[] segmentsOf(final String fullyQualifiedName) {
        return Arrays.stream(fullyQualifiedName.split("\\.")).toArray(String[]::new);
    }

    @Test
    @DisplayName("getBackboneElementType() returns the ClassName of BackboneElement")
    void test_GetBackboneElementType_ReturnsBackboneElementClassName() {
        // given
        final FrameworkTypeLocatorR4 typeLocator = this.locator;
        // when
        final TypeName result = typeLocator.getBackboneElementType();
        // then: a non-null type name that matches the expected BackboneElement ClassName
        assertNotNull(result);
        assertThat(result).isEqualTo(expectedBackboneElementType);
    }

    @Test
    @DisplayName("getBackboneElementType() returns the fully qualified name of BackboneElement")
    void test_GetBackboneElementType_ReturnsFullyQualifiedName() {
        // given
        final FrameworkTypeLocatorR4 typeLocator = this.locator;
        // when
        final TypeName result = typeLocator.getBackboneElementType();
        // then
        assertAll(() -> assertThat(result.toString()).isEqualTo(BackboneElement.class.getName()), () -> assertThat(result.toString()).isEqualTo("org.hl7.fhir.r4.model.BackboneElement"), () -> assertThat(result).isNotEqualTo(ClassName.get(org.hl7.fhir.r4.model.Element.class)), () -> assertThat(result).isNotEqualTo(ClassName.get(org.hl7.fhir.r4.model.Resource.class)));
    }

    @Test
    @DisplayName("getBackboneElementType() is stateless and always returns the same instance")
    void test_GetBackboneElementType_IsConsistentAcrossInvocations() {
        // given
        final FrameworkTypeLocatorR4 typeLocator = this.locator;
        // when: the very same locator is queried several times
        final TypeName first = typeLocator.getBackboneElementType();
        final TypeName second = typeLocator.getBackboneElementType();
        final TypeName third = typeLocator.getBackboneElementType();
        // then: the cached static constant is returned (identity comparison), not a new instance
        assertAll(() -> assertSame(first, second), () -> assertSame(second, third), () -> assertThat(first).isEqualTo(expectedBackboneElementType));
    }

    @Test
    @DisplayName("getBackboneElementType() does not use the injected context provider")
    void test_GetBackboneElementType_DoesNotUseContextProvider() {
        // given
        final FrameworkTypeLocatorR4 typeLocator = this.locator;
        // when
        typeLocator.getBackboneElementType();
        // then: the accessor is a pure constant read
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    @DisplayName("getBackboneElementType() returns a plain ClassName (no parameterized/array wrapper)")
    void test_GetBackboneElementType_ReturnsPlainClassNameInstance() {
        // given
        final FrameworkTypeLocatorR4 typeLocator = this.locator;
        // when
        final TypeName result = typeLocator.getBackboneElementType();
        // then: BACKBONE_ELEMENT is built with ClassName.get(Class), therefore the concrete
        //       runtime type must be a plain ClassName and never a ParameterizedTypeName
        //       or ArrayTypeName wrapper.
        assertAll(() -> assertThat(result).isNotNull(), () -> assertThat(result).isInstanceOf(ClassName.class), () -> assertThat(result).isNotInstanceOf(ParameterizedTypeName.class), () -> assertThat(result).isNotInstanceOf(ArrayTypeName.class));
    }

    @Test
    @DisplayName("getBackboneElementType() is unaffected by invocations of other locator methods")
    void test_GetBackboneElementType_IsUnaffectedByOtherLocatorMethods() {
        // given
        final FrameworkTypeLocatorR4 typeLocator = this.locator;
        final TypeName before = typeLocator.getBackboneElementType();
        // when: unrelated accessors of the same locator are invoked in between. Any failure of
        //       those unrelated methods must not influence the shared BACKBONE_ELEMENT constant.
        invokeIgnoringFailures(() -> typeLocator.getBaseType());
        invokeIgnoringFailures(() -> typeLocator.getCodingType());
        invokeIgnoringFailures(() -> typeLocator.getConfigurationType());
        invokeIgnoringFailures(() -> typeLocator.getExtensionType());
        invokeIgnoringFailures(() -> typeLocator.getPropertyType());
        // then
        final TypeName after = typeLocator.getBackboneElementType();
        assertAll(() -> assertSame(before, after), () -> assertThat(after).isEqualTo(expectedBackboneElementType));
    }

    @Test
    @DisplayName("getBackboneElementType() is deterministic and independent of the locator instance state")
    void test_GetBackboneElementType_IsIndependentFromLocatorState() {
        // given: several independently constructed locators sharing the same mock dependency
        final FrameworkTypeLocatorR4 firstLocator = new FrameworkTypeLocatorR4(this.contextProvider);
        final FrameworkTypeLocatorR4 secondLocator = new FrameworkTypeLocatorR4(this.contextProvider);
        // when/then: no parameters, no branching and no side effects => always the same result
        assertDoesNotThrow(() -> {
            final TypeName resultA = firstLocator.getBackboneElementType();
            final TypeName resultB = secondLocator.getBackboneElementType();
            final TypeName resultC = this.locator.getBackboneElementType();
            assertAll(() -> assertThat(resultA).isEqualTo(expectedBackboneElementType), () -> assertThat(resultB).isEqualTo(expectedBackboneElementType), () -> assertThat(resultC).isEqualTo(expectedBackboneElementType), () -> assertSame(resultA, resultB), () -> assertSame(resultB, resultC));
        });
    }

    @TestFactory
    @DisplayName("getBackboneElementType() exposes correct ClassName metadata")
    Stream<DynamicTest> test_GetBackboneElementType_ClassNameMetadata() {
        final TypeName result = this.locator.getBackboneElementType();
        final String fullyQualifiedName = result.toString();
        final String[] segments = fullyQualifiedName.split("\\.");
        return Stream.of(DynamicTest.dynamicTest("package name is 'org.hl7.fhir.r4.model'", () -> assertThat(packageNameOf(fullyQualifiedName)).isEqualTo("org.hl7.fhir.r4.model")), DynamicTest.dynamicTest("simple class name is 'BackboneElement'", () -> assertThat(simpleNameOf(fullyQualifiedName)).isEqualTo("BackboneElement")), DynamicTest.dynamicTest("type reference consists of top-level segments only", () -> assertAll(() -> assertThat(segments).containsExactly("org", "hl7", "fhir", "r4", "model", "BackboneElement"), // no inner/nested class segments ('$', i.e. Outer$Inner) may occur
        () -> assertThat(fullyQualifiedName).doesNotContain("$"))), DynamicTest.dynamicTest("value-equality and hash-code contract hold", () -> {
            final ClassName equivalent = ClassName.get(BackboneElement.class);
            assertAll(() -> assertThat(result.equals(equivalent)).isTrue(), () -> assertThat(equivalent.equals(result)).isTrue(), () -> assertThat(result).hasSameHashCodeAs(equivalent));
        }), DynamicTest.dynamicTest("type name is identical to the statically expected constant", () -> assertThat(result).isEqualTo(expectedBackboneElementType)));
    }

    @Test
    @DisplayName("class initialization: the HAPI FHIR R4 BackboneElement is resolvable at runtime")
    void test_ClassInitialization_BackboneElementIsResolvableAtRuntime() {
        // given/when/then: the eager static initializer `ClassName.get(BackboneElement.class)`
        // requires BackboneElement to be loadable. If the HAPI FHIR R4 model artifact were
        // missing/incompatible, the very first call would raise an ExceptionInInitializerError
        // (caused by a NoClassDefFoundError). Here the class is resolvable, so the accessor
        // simply returns the expected type name without any error.
        assertDoesNotThrow(() -> {
            final Class<?> resolved = Class.forName("org.hl7.fhir.r4.model.BackboneElement");
            assertThat(resolved).isEqualTo(BackboneElement.class);
            final TypeName result = this.locator.getBackboneElementType();
            assertThat(result).isEqualTo(expectedBackboneElementType);
        });
    }

    @Test
    @DisplayName("class initialization: the backbone type name is held in an eagerly initialized static final field")
    void test_ClassInitialization_BackboneElementConstantIsEagerStaticFinal() throws NoSuchFieldException {
        // given: the structural precondition of the failure path described above - the type name
        //        is cached in a private static final field of the class under test.
        final Field constant = FrameworkTypeLocatorR4.class.getDeclaredField("BACKBONE_ELEMENT");
        // when/then: because the field is static and final, its initialization happens during
        //            class initialization; a failing initializer therefore surfaces as an
        //            ExceptionInInitializerError / NoClassDefFoundError and never as a silent
        //            null return value.
        assertAll(() -> assertThat(constant.getType()).isEqualTo(ClassName.class), () -> assertTrue(Modifier.isStatic(constant.getModifiers()), "BACKBONE_ELEMENT must be a static field"), () -> assertTrue(Modifier.isFinal(constant.getModifiers()), "BACKBONE_ELEMENT must be a final field"));
    }

    @Test
    @DisplayName("failure modes: no checked exception is declared and no privileged operation is performed")
    void test_FailureModes_NoCheckedExceptionsAndNoPrivilegedWork() throws NoSuchMethodException {
        // given: the focal method signature
        final Method method = FrameworkTypeLocatorR4.class.getMethod("getBackboneElementType");
        // when/then: the accessor neither declares nor throws checked exceptions and performs no
        //            resource access or instantiation per call, hence even a restrictive
        //            class-loading/security environment cannot make it fail.
        assertAll(() -> assertThat(method.getExceptionTypes()).isEmpty(), () -> assertThat(method.getParameterCount()).isZero(), () -> assertThat(method.getReturnType()).isEqualTo(TypeName.class), () -> assertDoesNotThrow(() -> {
            for (int i = 0; i < 10; i++) {
                assertThat(this.locator.getBackboneElementType()).isEqualTo(expectedBackboneElementType);
            }
        }));
    }
}
