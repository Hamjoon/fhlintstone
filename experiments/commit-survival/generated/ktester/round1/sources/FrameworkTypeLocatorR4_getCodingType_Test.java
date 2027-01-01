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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.Base64BinaryType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.CodeType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Element;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getCodingType_Test {

    @Mock
    private IContextProvider contextProvider;

    private FrameworkTypeLocatorR4 locator;

    /**
     * Expected fully qualified class name of the produced type.
     */
    private static final String EXPECTED_FULLY_QUALIFIED_NAME = "org.hl7.fhir.r4.model.Coding";

    /**
     * Expected package part of the produced type.
     */
    private static final String EXPECTED_PACKAGE = "org.hl7.fhir.r4.model";

    /**
     * Expected simple/class name part of the produced type.
     */
    private static final String EXPECTED_SIMPLE_NAME = "Coding";

    @BeforeEach
    void setupBeforeEach() {
        // given
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        this.locator = null;
    }

    /**
     * Provides the FHIR types the produced {@code Coding} type name has to sit in.
     *
     * @return stream with {@link Base}, {@link Element}, {@link BackboneElement} and {@link Coding}
     */
    static Stream<Class<?>> fhirHierarchyTypes() {
        return Stream.of(Base.class, Element.class, Coding.class);
    }

    /**
     * Resolves the raw {@link Class} represented by the given {@link TypeName}. This proves that
     * the produced type name points to a real, loadable class on the test classpath.
     *
     * @param typeName the type name to resolve
     * @return the resolved class
     */
    private static Class<?> resolveRawClass(TypeName typeName) {
        try {
            return Class.forName(typeName.toString());
        } catch (ClassNotFoundException e) {
            throw new AssertionError("The produced type name could not be resolved: " + typeName, e);
        }
    }

    @Test
    void test_GetCodingType_ReturnsNotNull() {
        // when
        TypeName result = this.locator.getCodingType();
        // then
        assertNotNull(result);
    }

    @Test
    void test_GetCodingType_ReturnsCodingTypeName() {
        // given / when
        TypeName result = this.locator.getCodingType();
        // then
        assertEquals(ClassName.get(Coding.class), result);
    }

    @Test
    void test_GetCodingType_FullyQualifiedNameIsFhirCoding() {
        // when
        TypeName result = this.locator.getCodingType();
        // then
        assertNotNull(result);
        assertEquals(Coding.class.getName(), result.toString());
        assertTrue(result.toString().endsWith("Coding"));
    }

    @Test
    void test_GetCodingType_IsNotPrimitiveType() {
        // given
        TypeName codingType = this.locator.getCodingType();
        // when / then
        assertNotEquals(TypeName.get(BooleanType.class), codingType);
        assertNotEquals(TypeName.get(StringType.class), codingType);
        assertNotEquals(TypeName.get(CodeType.class), codingType);
        assertNotEquals(TypeName.get(Base64BinaryType.class), codingType);
        assertNotEquals(TypeName.get(Identifier.class), codingType);
    }

    @Test
    void test_GetCodingType_IsStableAcrossInvocations() {
        // given
        TypeName first = this.locator.getCodingType();
        // when
        TypeName second = this.locator.getCodingType();
        // then - stability is guaranteed on a value basis; JavaPoet type names are value objects
        //         and are therefore not necessarily returned as the very same instance
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second);
        assertEquals(first.toString(), second.toString());
        assertEquals(ClassName.get(Coding.class), first);
        assertEquals(ClassName.get(Coding.class), second);
    }

    @Test
    @DisplayName("Group 1: returns the JavaPoet ClassName of org.hl7.fhir.r4.model.Coding")
    void test_GetCodingType_ReturnValueVerification() {
        // when
        TypeName result = this.locator.getCodingType();
        // then - Case 1: non-null TypeName whose string representation is the FQCN of Coding
        assertNotNull(result);
        assertEquals(EXPECTED_FULLY_QUALIFIED_NAME, result.toString());
        assertEquals(ClassName.get(Coding.class), result);
        // then - Case 2: concrete implementation is a plain ClassName bound to Coding
        //           (Coding is neither generic nor an array type)
        assertInstanceOf(ClassName.class, result);
        assertFalse(result instanceof ParameterizedTypeName, "Coding is not a generic type, therefore no ParameterizedTypeName may be returned");
        assertFalse(result instanceof ArrayTypeName, "Coding is not an array type, therefore no ArrayTypeName may be returned");
        assertEquals(Coding.class, resolveRawClass(result), "The raw class behind the returned TypeName must be org.hl7.fhir.r4.model.Coding");
    }

    @ParameterizedTest(name = "Group 2: repeated invocations (repetitions = {0}) stay consistent")
    @ValueSource(ints = { 1, 2, 5, 25 })
    void test_GetCodingType_ConsistencyAndContractBehavior(int repetitions) {
        // given - a freshly created locator without any configured context/state
        TypeName first = this.locator.getCodingType();
        assertNotNull(first);
        // when / then - Case 1: the method is stateless/idempotent
        for (int i = 1; i < repetitions; i++) {
            TypeName current = this.locator.getCodingType();
            assertNotNull(current);
            assertEquals(first, current, "Every invocation must yield an equal type name");
            assertEquals(first.toString(), current.toString(), "Every invocation must render the very same fully qualified name");
            assertEquals(ClassName.get(Coding.class), current);
        }
        // then - Case 2: no exception is thrown although no context/state is configured
        assertDoesNotThrow(() -> this.locator.getCodingType(), "getCodingType() must not depend on any injected context or internal state");
    }

    @Test
    @DisplayName("Group 3: package/simple name are composed correctly and the type stays raw")
    void test_GetCodingType_FullyQualifiedNameComposition() {
        // given
        TypeName result = this.locator.getCodingType();
        String fullyQualifiedName = result.toString();
        // when - split the rendered name into its components
        int separatorIndex = fullyQualifiedName.lastIndexOf('.');
        assertTrue(separatorIndex > 0, "A fully qualified name must contain a package part");
        String packageName = fullyQualifiedName.substring(0, separatorIndex);
        String simpleName = fullyQualifiedName.substring(separatorIndex + 1);
        // then - Case 1: correct package and simple name (no dstu2/dstu3 mix-up, no typo)
        assertEquals(EXPECTED_PACKAGE, packageName);
        assertEquals(EXPECTED_SIMPLE_NAME, simpleName);
        assertNotEquals("org.hl7.fhir.dstu3.model.Coding", fullyQualifiedName);
        assertNotEquals("org.hl7.fhir.dstu2.model.Coding", fullyQualifiedName);
        assertNotEquals("org.hl7.fhir.r4.model.Codeing", fullyQualifiedName);
        // then - Case 2: boundary check on genericity -> no generic markers may be rendered
        assertFalse(fullyQualifiedName.contains("<"), "Coding must be exposed as a raw (non-parameterized) type");
        assertFalse(fullyQualifiedName.contains(">"), "Coding must be exposed as a raw (non-parameterized) type");
    }

    @ParameterizedTest(name = "Group 3: resolved Coding type is assignable to {0}")
    @MethodSource("fhirHierarchyTypes")
    @DisplayName("Group 3: the produced name resolves to a loadable class within the FHIR hierarchy")
    void test_GetCodingType_ResolvesToLoadableClassInFhirHierarchy(Class<?> expectedSuperType) {
        // given
        TypeName result = this.locator.getCodingType();
        // when - the produced type name must be resolvable on the test classpath
        Class<?> resolvedClass = assertDoesNotThrow(() -> resolveRawClass(result));
        // then - Case 3: real, loadable R4 Coding class sitting in the expected hierarchy
        assertNotNull(resolvedClass);
        assertEquals(Coding.class, resolvedClass);
        assertTrue(expectedSuperType.isAssignableFrom(resolvedClass), () -> "Coding must be assignable to " + expectedSuperType.getName());
    }

    @Test
    @DisplayName("Group 4: thread-safe on a shared instance and independent per instance")
    void test_GetCodingType_ConcurrencySafety_UnderParallelInvocation() throws Exception {
        // given - one shared locator hammered by many threads
        final int threadCount = 8;
        final int iterationsPerThread = 1000;
        final TypeName expected = ClassName.get(Coding.class);
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);
        List<Future<List<TypeName>>> futures = new ArrayList<>(threadCount);
        try {
            // when - Case 1: invoke getCodingType() simultaneously from many threads
            for (int t = 0; t < threadCount; t++) {
                futures.add(executor.submit(() -> {
                    List<TypeName> localResults = new ArrayList<>(iterationsPerThread);
                    startGate.await();
                    for (int i = 0; i < iterationsPerThread; i++) {
                        localResults.add(locator.getCodingType());
                    }
                    doneGate.countDown();
                    return localResults;
                }));
            }
            startGate.countDown();
            // then - no exception (NPE, ISE, CME, class loading errors) and identical results
            assertTrue(doneGate.await(60, TimeUnit.SECONDS), "All worker threads must finish within the timeout");
            for (Future<List<TypeName>> future : futures) {
                List<TypeName> results = future.get(60, TimeUnit.SECONDS);
                assertEquals(iterationsPerThread, results.size());
                for (TypeName actual : results) {
                    assertNotNull(actual);
                    assertEquals(expected, actual);
                    assertEquals(EXPECTED_FULLY_QUALIFIED_NAME, actual.toString());
                }
            }
        } finally {
            executor.shutdownNow();
        }
        // then - Case 2: per-instance independence (no static/cached state leakage)
        TypeName resultOfOriginalLocator = locator.getCodingType();
        List<FrameworkTypeLocatorR4> additionalLocators = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            additionalLocators.add(new FrameworkTypeLocatorR4(contextProvider));
        }
        for (FrameworkTypeLocatorR4 otherLocator : additionalLocators) {
            TypeName typeName = assertDoesNotThrow(otherLocator::getCodingType);
            assertEquals(expected, typeName);
            assertEquals(resultOfOriginalLocator, typeName);
        }
        // the previously obtained result of the original locator is unchanged
        assertEquals(expected, locator.getCodingType());
        assertEquals(TypeName.get(Coding.class), locator.getCodingType());
    }
}
