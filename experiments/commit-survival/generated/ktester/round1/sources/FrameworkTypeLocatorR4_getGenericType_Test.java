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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verifyNoInteractions;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeSpec;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.lang.model.element.Modifier;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.StringType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.ThrowingSupplier;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getGenericType_Test {

    /**
     * Mocked dependency of the target class (constructor injection).
     */
    @Mock
    IContextProvider contextProvider;

    /**
     * The object under test.
     */
    FrameworkTypeLocatorR4 locator;

    /**
     * Fully qualified name of the expected generic type.
     */
    private static final String EXPECTED_TYPE_NAME = "org.hl7.fhir.r4.model.Type";

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN a type locator for FHIR R4 with a mocked context provider
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        this.locator = null;
    }

    @Test
    void test_GetGenericType_ReturnsFhirTypeClassName() {
        // WHEN the generic type of the R4 locator is requested
        TypeName genericType = this.locator.getGenericType();
        // THEN a non-null JavaPoet type name is delivered ...
        assertNotNull(genericType, "The generic type must never be null.");
        // ... whose runtime type is the plain ClassName implementation ...
        assertInstanceOf(ClassName.class, genericType, "The generic type must be exposed as a com.palantir.javapoet.ClassName.");
        // ... and whose string representation is the FHIR R4 root datatype.
        assertEquals(EXPECTED_TYPE_NAME, genericType.toString(), "The generic type must be reported as 'org.hl7.fhir.r4.model.Type'.");
        // AND the value is exactly equal to the expected ClassName (TypeName.equals + toString()).
        assertEquals(ClassName.get(Type.class), genericType, "The generic type must equal ClassName.get(Type.class).");
        assertEquals(ClassName.get(Type.class).toString(), genericType.toString(), "The string representations must be identical.");
    }

    @Test
    void test_GetGenericType_UsesRawClassRepresentationOfFhirType() {
        // WHEN
        TypeName genericType = this.locator.getGenericType();
        // THEN the returned type name is the plain (non parameterized) class name of org.hl7.fhir.r4.model.Type
        assertEquals("org.hl7.fhir.r4.model.Type", genericType.toString());
        assertEquals(Type.class.getName(), ClassName.get(Type.class).toString());
    }

    @Test
    void test_GetGenericType_IsStableAcrossMultipleInvocations() {
        // WHEN
        TypeName firstInvocation = this.locator.getGenericType();
        TypeName secondInvocation = this.locator.getGenericType();
        // THEN repeated calls deliver the very same (cached/constant) type name
        assertNotNull(firstInvocation);
        assertSame(ClassName.get(Type.class), firstInvocation);
        assertEquals(secondInvocation, firstInvocation);
    }

    @Test
    void test_GetGenericType_DoesNotRequireAnyCollaboratorInteraction() {
        // WHEN
        this.locator.getGenericType();
        // THEN the injected context provider is not touched by this method
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    @DisplayName("getGenericType() is stateless and idempotent (same and different instances)")
    void test_GetGenericType_IsStatelessAndRepeatable() {
        // WHEN the method is invoked twice on the very same instance
        TypeName firstInvocation = this.locator.getGenericType();
        TypeName secondInvocation = this.locator.getGenericType();
        // THEN repeated calls deliver equal results (idempotency)
        assertNotNull(firstInvocation);
        assertEquals(secondInvocation, firstInvocation, "Repeated invocations on one instance must yield equal type names.");
        assertEquals(EXPECTED_TYPE_NAME, secondInvocation.toString());
        // AND WHEN two separately constructed locators are queried ...
        FrameworkTypeLocatorR4 anotherLocator = new FrameworkTypeLocatorR4(this.contextProvider);
        TypeName fromAnotherInstance = anotherLocator.getGenericType();
        // THEN ... the result does not depend on any instance state
        assertEquals(firstInvocation, fromAnotherInstance, "Different locator instances must report the same generic type.");
        assertEquals(EXPECTED_TYPE_NAME, fromAnotherInstance.toString());
    }

    @Test
    @DisplayName("getGenericType() never throws an exception")
    void test_GetGenericType_NeverThrowsException() {
        // WHEN / THEN the call completes normally - no reflection, no context dependency involved
        TypeName genericType = assertDoesNotThrow(() -> this.locator.getGenericType(), "getGenericType() must not throw any runtime exception.");
        assertNotNull(genericType);
        assertEquals(EXPECTED_TYPE_NAME, genericType.toString());
    }

    @Test
    @DisplayName("getGenericType() is a raw ClassName (no parameterization, no array)")
    void test_GetGenericType_StructuralShapeIsPlainClassName() {
        // WHEN
        TypeName genericType = this.locator.getGenericType();
        // THEN it is a plain ClassName ...
        assertInstanceOf(ClassName.class, genericType);
        // ... and neither a parameterized type (e.g. List<Type>) nor an array type
        assertFalse(genericType instanceof ParameterizedTypeName, "The generic type must not be parameterized.");
        assertFalse(genericType instanceof ArrayTypeName, "The generic type must not be an array type.");
        // AND the decomposition into package/simple name matches org.hl7.fhir.r4.model.Type
        ClassName className = (ClassName) genericType;
        assertEquals("Type", className.simpleName());
        assertEquals("org.hl7.fhir.r4.model", className.packageName());
        // AND the canonical (fully qualified) representation is undecorated
        assertEquals(EXPECTED_TYPE_NAME, className.canonicalName());
        assertEquals(className.canonicalName(), genericType.toString(), "toString() must return the canonical name without generics suffix.");
        assertEquals(genericType.toString().trim(), genericType.toString(), "The type name must not contain leading/trailing whitespace.");
    }

    @Test
    @DisplayName("getGenericType() differs from backbone/element/primitive/Object/Base types")
    void test_GetGenericType_DiffersFromOtherFhirSupertypes() {
        // WHEN
        TypeName genericType = this.locator.getGenericType();
        // THEN it is not confused with the backbone/element supertypes
        assertFalse(genericType.equals(ClassName.get(BackboneElement.class)), "The generic type must not be BackboneElement.");
        assertFalse(genericType.equals(ClassName.get(Element.class)), "The generic type must not be Element.");
        // AND it is the abstract root Type rather than a concrete primitive datatype
        assertFalse(genericType.equals(ClassName.get(PrimitiveType.class)), "The generic type must not be PrimitiveType.");
        assertFalse(genericType.equals(ClassName.get(StringType.class)), "The generic type must not be StringType.");
        // AND it does not degrade to a generic Java root type or the DSTU agnostic Base type
        TypeName javaLangObject = ClassName.get(Object.class);
        assertFalse(genericType.equals(javaLangObject), "The generic type must not be java.lang.Object.");
        assertFalse(genericType.equals(javaLangObject.box()), "The generic type must not be the boxed java.lang.Object type.");
        assertFalse(genericType.equals(ClassName.get(Base.class)), "The generic type must not be org.hl7.fhir.r4.model.Base.");
        // AND the string representations are mutually distinct
        assertFalse(EXPECTED_TYPE_NAME.equals(ClassName.get(Base.class).toString()));
        assertFalse(EXPECTED_TYPE_NAME.equals(javaLangObject.toString()));
    }

    @Test
    @DisplayName("getGenericType() honours the equals/hashCode contract of ClassName")
    void test_GetGenericType_HonoursEqualsHashCodeContract() {
        // WHEN
        TypeName genericType = this.locator.getGenericType();
        TypeName expected = ClassName.get(Type.class);
        // THEN the hash code is consistent with the canonical ClassName (map/set caches work)
        assertEquals(expected.hashCode(), genericType.hashCode(), "Equal TypeNames must deliver equal hash codes.");
        // AND the value behaves as a proper key inside hash based collections
        Set<TypeName> typeNames = new HashSet<>();
        typeNames.add(expected);
        assertTrue(typeNames.contains(genericType), "A set containing the expected value must contain the returned type name.");
        int sizeBefore = typeNames.size();
        typeNames.add(genericType);
        assertEquals(sizeBefore, typeNames.size(), "Adding an equal type name again must not increase the set size.");
    }

    @Test
    @DisplayName("getGenericType() works without a context provider and without prior calls")
    void test_GetGenericType_IndependentOfConstructionArguments() {
        // GIVEN a locator built without any processing context
        FrameworkTypeLocatorR4 locatorWithoutContext = new FrameworkTypeLocatorR4((IContextProvider) null);
        // WHEN the generic type is requested immediately (no other locator method called before)
        TypeName genericType = assertDoesNotThrow(locatorWithoutContext::getGenericType, "A missing context provider must not lead to a NullPointerException.");
        // THEN the correct type name is still reported (no lazy initialization side effects)
        assertNotNull(genericType);
        assertEquals(ClassName.get(Type.class), genericType);
        assertEquals(EXPECTED_TYPE_NAME, genericType.toString());
        // AND the injected context provider of the primary fixture was never touched
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    @DisplayName("getGenericType() is safe for concurrent access on a shared instance")
    void test_GetGenericType_IsThreadSafeUnderConcurrentAccess() throws Exception {
        // GIVEN a single shared locator instance accessed by many threads
        final int threadCount = 16;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<TypeName>> futures = new ArrayList<>(threadCount);
        try {
            // WHEN many threads invoke the method concurrently
            for (int i = 0; i < threadCount; i++) {
                futures.add(executorService.submit(() -> {
                    startLatch.await();
                    return this.locator.getGenericType();
                }));
            }
            // release all waiting threads and stop accepting further work
            startLatch.countDown();
            executorService.shutdown();
            assertTrue(executorService.awaitTermination(10, TimeUnit.SECONDS), "Concurrent invocations must terminate.");
            // THEN every thread receives the same immutable type name and no exception occurred
            for (Future<TypeName> future : futures) {
                ThrowingSupplier<TypeName> getResult = future::get;
                TypeName result = assertDoesNotThrow(getResult, "Concurrent invocation must not raise an exception.");
                assertNotNull(result);
                assertEquals(EXPECTED_TYPE_NAME, result.toString());
            }
        } finally {
            executorService.shutdownNow();
        }
    }

    @Test
    @DisplayName("getGenericType() is consumable by JavaPoet for field and collection types")
    void test_GetGenericType_IsUsableInJavaPoetCodeGeneration() {
        // GIVEN the type name reported by the locator
        TypeName genericType = this.locator.getGenericType();
        // WHEN it is used as the type of a generated field
        TypeSpec holder = TypeSpec.classBuilder("GeneratedHolder").addModifiers(Modifier.PUBLIC).addField(FieldSpec.builder(genericType, "value", Modifier.PRIVATE).build()).build();
        String generatedSource = JavaFile.builder("de.fhlintstone.generated", holder).build().toString();
        // THEN the emitted source references the FHIR root datatype
        assertNotNull(generatedSource);
        assertTrue(generatedSource.contains(EXPECTED_TYPE_NAME), "The generated source must reference '" + EXPECTED_TYPE_NAME + "' but was:\n" + generatedSource);
        assertTrue(generatedSource.contains("Type value;") || generatedSource.contains(EXPECTED_TYPE_NAME + " value;"), "The generated source must declare a field of the FHIR root Type but was:\n" + generatedSource);
        // AND WHEN it is used as a type argument of a parameterized collection type ...
        TypeName listOfTypes = ParameterizedTypeName.get(ClassName.get(List.class), genericType);
        // THEN ... it renders as java.util.List<org.hl7.fhir.r4.model.Type>
        assertEquals("java.util.List<" + EXPECTED_TYPE_NAME + ">", listOfTypes.toString());
    }

    @Test
    @DisplayName("getGenericType() is classified as non-primitive by the locator itself")
    void test_GetGenericType_ConsistentWithIsDerivedFromPrimitiveTypeClassification() {
        // WHEN the generic type is fed back into the locator's own predicate
        TypeName genericType = this.locator.getGenericType();
        // THEN it is classified as non-primitive (it is the abstract root datatype)
        assertFalse(this.locator.isDerivedFromPrimitiveType(genericType), "org.hl7.fhir.r4.model.Type is the abstract root and must not be primitive.");
        // AND a real primitive datatype is still recognized as such (contrast case)
        assertTrue(this.locator.isDerivedFromPrimitiveType(ClassName.get(StringType.class)), "StringType is a primitive datatype and must be recognized as such.");
    }
}
