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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.verifyNoInteractions;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.Base;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoSession;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.quality.Strictness;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeSpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Element;
import org.hl7.fhir.r4.model.PrimitiveType;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getBaseType_Test {

    /**
     * Mocked dependency of the class under test.
     */
    @Mock
    IContextProvider contextProvider;

    /**
     * The object under test.
     */
    FrameworkTypeLocatorR4 locator;

    /**
     * Mockito session used to initialise / validate the mocks.
     */
    MockitoSession mockito;

    @BeforeEach
    void setupBeforeEach() {
        this.mockito = Mockito.mockitoSession().initMocks(this).strictness(Strictness.LENIENT).startMocking();
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        if (this.mockito != null) {
            this.mockito.finishMocking();
            this.mockito = null;
        }
        this.locator = null;
    }

    /**
     * Invokes every other no-argument {@link TypeName} producing accessor of the locator reflectively so
     * that this test does not become coupled to their exact signatures. Accessors requiring additional
     * context are silently ignored - they are irrelevant for the scenario under test.
     */
    private List<TypeName> invokeOtherNoArgTypeAccessors(final FrameworkTypeLocatorR4 subject) {
        final List<TypeName> observed = new ArrayList<>();
        for (final Method method : FrameworkTypeLocatorR4.class.getDeclaredMethods()) {
            if ("getBaseType".equals(method.getName()) || method.getParameterCount() != 0) {
                continue;
            }
            if (!TypeName.class.isAssignableFrom(method.getReturnType())) {
                continue;
            }
            try {
                method.setAccessible(true);
                final Object value = method.invoke(subject);
                if (value instanceof TypeName) {
                    observed.add((TypeName) value);
                }
            } catch (final Throwable ignored) {
                // An accessor that cannot be resolved without further context is not part of this test.
            }
        }
        return observed;
    }

    /**
     * Thread-safety check: the method is stateless, hence parallel resolution must be consistent.
     */
    private void resolveBaseTypeConcurrently() throws InterruptedException {
        final FrameworkTypeLocatorR4 subject = this.locator;
        final TypeName expected = ClassName.get(Base.class);
        final int threadCount = 50;
        final int iterationsPerThread = 100;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final Collection<Throwable> failures = new ConcurrentLinkedQueue<>();
        final CountDownLatch startSignal = new CountDownLatch(1);
        final List<Future<?>> futures = new ArrayList<>(threadCount);
        try {
            for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
                futures.add(executor.submit(() -> {
                    try {
                        startSignal.await();
                        for (int iteration = 0; iteration < iterationsPerThread; iteration++) {
                            final TypeName resolved = subject.getBaseType();
                            if (!expected.equals(resolved)) {
                                failures.add(new AssertionError("Unexpected base type reported concurrently: " + resolved));
                            }
                        }
                    } catch (final Throwable throwable) {
                        failures.add(throwable);
                    }
                }));
            }
            startSignal.countDown();
            executor.shutdown();
            assertThat(executor.awaitTermination(60, TimeUnit.SECONDS)).isTrue();
        } finally {
            executor.shutdownNow();
        }
        assertThat(futures).hasSize(threadCount);
        assertThat(failures).isEmpty();
    }

    /**
     * Reads the raw bytes of the compiled subject class (Latin-1 keeps a 1:1 byte/char mapping).
     */
    private static String readClassFileContentOfSubject() throws IOException {
        try (InputStream classFileStream = FrameworkTypeLocatorR4.class.getResourceAsStream("FrameworkTypeLocatorR4.class")) {
            if (classFileStream == null) {
                return null;
            }
            final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            final byte[] chunk = new byte[4096];
            int read;
            while ((read = classFileStream.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
            }
            return new String(buffer.toByteArray(), StandardCharsets.ISO_8859_1);
        }
    }

    @Test
    void test_GetBaseType_ReturnsFhirBaseTypeName() {
        final TypeName result = this.locator.getBaseType();
        assertNotNull(result);
        assertEquals(ClassName.get(Base.class), result);
    }

    @Test
    void test_GetBaseType_ExpectedClassAndPackage() {
        final TypeName result = this.locator.getBaseType();
        assertThat(result).isInstanceOf(ClassName.class);
        // The rendered name is the binary/class name of the referenced R4 Base class.
        assertThat(result.toString()).isEqualTo(Base.class.getName());
        assertThat(((ClassName) result).packageName()).isEqualTo(Base.class.getPackage().getName());
    }

    @Test
    void test_GetBaseType_IsConsistentAcrossInvocations() {
        final TypeName first = this.locator.getBaseType();
        final TypeName second = this.locator.getBaseType();
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void test_GetBaseType_DiffersFromOtherKnownTypes() {
        final TypeName baseType = this.locator.getBaseType();
        assertThat(baseType).isNotEqualTo(ClassName.get(org.hl7.fhir.r4.model.Element.class));
        assertThat(baseType).isNotEqualTo(ClassName.get(org.hl7.fhir.r4.model.BackboneElement.class));
        assertThat(baseType).isNotEqualTo(ClassName.get(org.hl7.fhir.r4.model.PrimitiveType.class));
    }

    @Test
    void test_GetBaseType_DoesNotUseInjectedContextProvider() {
        clearInvocations(this.contextProvider);
        final TypeName result = this.locator.getBaseType();
        verifyNoInteractions(this.contextProvider);
        assertEquals(ClassName.get(Base.class), result);
    }

    @Test
    void test_GetBaseType_EqualForDifferentInstances() {
        final FrameworkTypeLocatorR4 otherLocator = new FrameworkTypeLocatorR4(this.contextProvider);
        final TypeName result = this.locator.getBaseType();
        final TypeName otherResult = otherLocator.getBaseType();
        // The mapping is instance independent: both locators describe the very same FHIR base type.
        assertThat(result).isEqualTo(otherResult);
        assertThat(otherResult).isEqualTo(ClassName.get(Base.class));
        assertNotSame(this.locator, otherLocator);
    }

    /**
     * Covers the three basic contract cases:
     * <ol>
     *     <li>a non-null {@link TypeName} is returned without any exception,</li>
     *     <li>the value equals {@code ClassName.get(org.hl7.fhir.r4.model.Base.class)},</li>
     *     <li>the runtime type is a plain {@link ClassName} (no parameterised/array type).</li>
     * </ol>
     */
    @TestFactory
    @DisplayName("Group 1: getBaseType() - basic contract verification")
    Stream<DynamicTest> getBaseType_BasicContractVerification() {
        return Stream.of(DynamicTest.dynamicTest("returns a non-null TypeName without throwing", () -> {
            final TypeName result = assertDoesNotThrow(() -> this.locator.getBaseType());
            assertThat(result).isNotNull();
        }), DynamicTest.dynamicTest("equals ClassName.get(org.hl7.fhir.r4.model.Base)", () -> {
            final TypeName result = this.locator.getBaseType();
            assertThat(result).isEqualTo(ClassName.get(Base.class));
            assertThat(result.toString()).isEqualTo("org.hl7.fhir.r4.model.Base");
        }), DynamicTest.dynamicTest("is a plain ClassName (neither parameterised nor an array)", () -> {
            final TypeName result = this.locator.getBaseType();
            assertThat(result).isExactlyInstanceOf(ClassName.class);
            assertThat(result).isNotInstanceOf(ParameterizedTypeName.class);
            assertThat(result).isNotInstanceOf(ArrayTypeName.class);
        }));
    }

    /**
     * Verifies that the method is stateless/deterministic: repeated invocations and invocations on
     * different locator instances always yield the very same value.
     */
    @TestFactory
    @DisplayName("Group 2: getBaseType() - determinism / idempotency")
    Stream<DynamicTest> getBaseType_IsDeterministicAndIdempotent() {
        return Stream.of(DynamicTest.dynamicTest("two consecutive invocations return equal values", () -> {
            final TypeName first = this.locator.getBaseType();
            final TypeName second = this.locator.getBaseType();
            assertThat(first).isEqualTo(second);
            assertThat(first.hashCode()).isEqualTo(second.hashCode());
            assertThat(first.toString()).isEqualTo(second.toString());
        }), DynamicTest.dynamicTest("distinct locator instances return the same value", () -> {
            final FrameworkTypeLocatorR4 otherLocator = new FrameworkTypeLocatorR4(this.contextProvider);
            assertThat(otherLocator.getBaseType()).isEqualTo(this.locator.getBaseType());
            assertThat(otherLocator.getBaseType()).isEqualTo(ClassName.get(Base.class));
        }));
    }

    /**
     * Verifies the override keeps the base-class signature intact (public, non-static, no arguments,
     * no checked exceptions, {@link TypeName} return type) and that the R4 implementation is the one
     * executed when the object is referenced through its supertype.
     */
    @TestFactory
    @DisplayName("Group 3: getBaseType() - declaration and reflection contract")
    Stream<DynamicTest> getBaseType_DeclarationAndReflectionContract() {
        return Stream.of(DynamicTest.dynamicTest("declared public, non-static, argument-less and exception-free", () -> {
            final Method method = FrameworkTypeLocatorR4.class.getMethod("getBaseType");
            assertThat(Modifier.isPublic(method.getModifiers())).isTrue();
            assertThat(Modifier.isStatic(method.getModifiers())).isFalse();
            assertThat(method.getParameterCount()).isZero();
            assertThat(method.getExceptionTypes()).isEmpty();
            assertThat(method.getReturnType()).isEqualTo(TypeName.class);
            // the concrete class declares the method itself (i.e. it is really overridden)
            assertThat(List.of(FrameworkTypeLocatorR4.class.getDeclaredMethods())).anySatisfy(declared -> assertThat(declared.getName()).isEqualTo("getBaseType"));
        }), DynamicTest.dynamicTest("resolves through the supertype reference (dynamic dispatch)", () -> {
            final FrameworkTypeLocatorBase supertypeReference = new FrameworkTypeLocatorR4(this.contextProvider);
            assertThat(supertypeReference).isInstanceOf(FrameworkTypeLocatorR4.class);
            assertThat(supertypeReference.getBaseType()).isEqualTo(ClassName.get(Base.class));
        }));
    }

    /**
     * Validates the package/simple-name decomposition, value equality (incl. hash code) with a
     * string-built {@link ClassName}, the plain rendering (no {@code <>}, no {@code []}, no
     * annotations) and several negative guards against neighbouring/wrong types.
     */
    @TestFactory
    @DisplayName("Group 4: getBaseType() - structural properties of the produced TypeName")
    Stream<DynamicTest> getBaseType_StructuralPropertiesOfProducedTypeName() {
        final Stream<DynamicTest> positiveProperties = Stream.of(DynamicTest.dynamicTest("package name and simple name decomposition", () -> {
            final TypeName result = this.locator.getBaseType();
            assertThat(result).isInstanceOf(ClassName.class);
            assertThat(((ClassName) result).packageName()).isEqualTo("org.hl7.fhir.r4.model");
            assertThat(((ClassName) result).simpleName()).isEqualTo("Base");
        }), DynamicTest.dynamicTest("value equality and hash code consistency with a string built name", () -> {
            final TypeName result = this.locator.getBaseType();
            final ClassName expected = ClassName.get("org.hl7.fhir.r4.model", "Base");
            assertThat(result).isEqualTo(expected);
            assertThat(result.hashCode()).isEqualTo(expected.hashCode());
        }), DynamicTest.dynamicTest("plain, un-parameterised and un-arrayed rendering", () -> {
            final TypeName result = this.locator.getBaseType();
            assertThat(result.toString()).isEqualTo("org.hl7.fhir.r4.model.Base");
            assertThat(result.toString()).doesNotContain("<").doesNotContain(">").doesNotContain("[").doesNotContain("]");
        }));
        final Stream<Class<?>> wrongCandidates = Stream.<Class<?>>of(Type.class, Element.class, BackboneElement.class, PrimitiveType.class, Object.class);
        final Stream<DynamicTest> negativeGuards = wrongCandidates.map(candidate -> DynamicTest.dynamicTest("base type differs from " + candidate.getName(), () -> assertThat(this.locator.getBaseType()).isNotEqualTo(ClassName.get(candidate))));
        final Stream<DynamicTest> dstu2Guard = Stream.of(DynamicTest.dynamicTest("base type differs from the DSTU2 Base type", () -> assertThat(this.locator.getBaseType()).isNotEqualTo(ClassName.get("org.hl7.fhir.dstu2.model", "Base"))));
        return Stream.concat(Stream.concat(positiveProperties, negativeGuards), dstu2Guard);
    }

    /**
     * Covers the boundary condition of an unset collaborator, the absence of any interaction with the
     * injected {@link IContextProvider}, the absence of shared mutable state between the type accessors
     * and the thread-safety of the (stateless) resolution.
     */
    @TestFactory
    @DisplayName("Group 5: getBaseType() - independence from locator state and collaborators")
    Stream<DynamicTest> getBaseType_IndependentFromLocatorStateAndCollaborators() {
        return Stream.of(DynamicTest.dynamicTest("works with an unset (null) context provider", () -> {
            final FrameworkTypeLocatorR4 withoutContext = new FrameworkTypeLocatorR4((IContextProvider) null);
            assertThat(assertDoesNotThrow(withoutContext::getBaseType)).isEqualTo(ClassName.get(Base.class));
        }), DynamicTest.dynamicTest("never touches the injected context provider", () -> {
            clearInvocations(this.contextProvider);
            final TypeName result = this.locator.getBaseType();
            verifyNoInteractions(this.contextProvider);
            assertThat(result).isEqualTo(ClassName.get(Base.class));
        }), DynamicTest.dynamicTest("other type accessors neither read nor corrupt the base type", () -> {
            final TypeName baseType = this.locator.getBaseType();
            final List<TypeName> observed = invokeOtherNoArgTypeAccessors(this.locator);
            // resolving the base type must not overwrite any other mapping ...
            assertThat(this.locator.getBaseType()).isEqualTo(baseType);
            // ... and no other accessor claims the base type for itself
            assertThat(observed).doesNotContain(baseType);
        }), DynamicTest.dynamicTest("parallel resolution stays consistent (50 threads x 100 iterations)", this::resolveBaseTypeConcurrently));
    }

    /**
     * The primary consumer of the locator is JavaPoet based code generation: the produced type name has
     * to be usable as a supertype reference and it has to stay in sync with the R4 {@code Base} class
     * that is actually available on the classpath.
     */
    @TestFactory
    @DisplayName("Group 6: getBaseType() - usage in code generation (integration)")
    Stream<DynamicTest> getBaseType_UsableForCodeGeneration() {
        return Stream.of(DynamicTest.dynamicTest("usable as a supertype reference in a generated type spec", () -> {
            final TypeName baseType = this.locator.getBaseType();
            final TypeSpec specification = TypeSpec.classBuilder("GeneratedFhirResource").superclass(baseType).build();
            final String source = specification.toString();
            assertThat(source).contains("extends org.hl7.fhir.r4.model.Base");
            assertThat(baseType.toString()).isEqualTo("org.hl7.fhir.r4.model.Base");
        }), DynamicTest.dynamicTest("stays in sync with the R4 Base class on the classpath", () -> {
            final Class<?> baseOnClasspath = Class.forName("org.hl7.fhir.r4.model.Base");
            assertThat(this.locator.getBaseType()).isEqualTo(ClassName.get(baseOnClasspath));
            assertThat(this.locator.getBaseType()).isEqualTo(ClassName.get(Base.class));
        }));
    }

    /**
     * The remaining cases of the "class loading / linkage failure" group (removing the HAPI FHIR R4
     * artifact, hiding {@code com.palantir.javapoet.ClassName}, breaking the static initializer of the
     * supertype, ...) cannot be reproduced inside a plain unit test, because the affected classes are
     * already linked by the JVM running the test. They belong into container/class-path level
     * integration tests.
     *
     * <p>What <em>can</em> be verified deterministically here is the precondition that makes those
     * scenarios observable at all: the method body carries a hard constant-pool reference to
     * {@code org/hl7/fhir/r4/model/Base}. Consequently a missing artifact surfaces as a
     * {@link NoClassDefFoundError} during linkage instead of a bogus {@code null} return value.</p>
     */
    @Test
    @DisplayName("Group 7: getBaseType() holds a hard linkage reference to the R4 Base class")
    void test_GetBaseType_HoldsHardLinkageReferenceToR4Base() throws IOException {
        // 1) the compiled subject really embeds the internal name of the R4 Base class
        final String classFileContent = readClassFileContentOfSubject();
        Assumptions.assumeTrue(classFileContent != null, "compiled class file of the subject is not available as a resource - skipping bytecode check");
        assertThat(classFileContent).contains("org/hl7/fhir/r4/model/Base");
        // 2) the referenced class is resolvable on the current classpath ...
        assertThat(assertDoesNotThrow(() -> Class.forName("org.hl7.fhir.r4.model.Base"))).isEqualTo(Base.class);
        // 3) ... and a class loader refusing that package would surface the failure as a linkage error
        //    (demonstrates the mechanism behind the expected NoClassDefFoundError scenarios).
        final ClassLoader refusingR4ModelLoader = new ClassLoader(getClass().getClassLoader()) {

            @Override
            protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
                if (name.startsWith("org.hl7.fhir.r4.model.")) {
                    throw new ClassNotFoundException(name);
                }
                return super.loadClass(name, resolve);
            }
        };
        assertThrows(ClassNotFoundException.class, () -> refusingR4ModelLoader.loadClass("org.hl7.fhir.r4.model.Base"));
    }
}
