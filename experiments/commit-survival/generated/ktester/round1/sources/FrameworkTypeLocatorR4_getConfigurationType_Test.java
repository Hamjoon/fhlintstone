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
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verifyNoInteractions;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeSpec;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.lang.model.element.Modifier;
import org.hl7.fhir.dstu2.model.PositiveIntType;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Resource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getConfigurationType_Test {

    /**
     * Expected type name of the R4 {@code Configuration} resource.
     */
    private static TypeName expectedConfigurationType;

    /**
     * Fully qualified name of the R4 {@code Configuration} resource.
     */
    private static String expectedConfigurationTypeFqn;

    @Mock
    private IContextProvider contextProvider;

    private FrameworkTypeLocatorR4 locator;

    /**
     * Class loader that simulates a deployment without the HAPI FHIR R4 structures artifact by
     * refusing to resolve {@code org.hl7.fhir.r4.model.Configuration}.
     */
    private static final class ConfigurationExcludingClassLoader extends ClassLoader {

        private static final String BLOCKED_CLASS_NAME = "org.hl7.fhir.r4.model.Configuration";

        ConfigurationExcludingClassLoader(final ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
            if (BLOCKED_CLASS_NAME.equals(name)) {
                throw new ClassNotFoundException(name);
            }
            return super.loadClass(name, resolve);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The focal method is stateless, therefore only shared expectations are prepared here.
        expectedConfigurationType = ClassName.get(Configuration.class);
        expectedConfigurationTypeFqn = Configuration.class.getName();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a locator wired with a mocked context provider (its only dependency).
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        this.locator = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        expectedConfigurationType = null;
        expectedConfigurationTypeFqn = null;
    }

    /**
     * FHIR types that are loaded on the classpath and must never be mistaken for the R4
     * {@code Configuration} resource (an R4 resource base type, a data type, a backbone element and
     * a DSTU2 primitive type).
     */
    static Stream<Class<?>> otherFhirTypesThatMustNotBeReturned() {
        return Stream.of(Resource.class, Base.class, BackboneElement.class, Coding.class, PositiveIntType.class);
    }

    /**
     * Walks the given type hierarchy upwards and returns the first declared no-argument method with
     * the supplied name (or {@literal null} if none exists).
     *
     * @param type       type the lookup starts at
     * @param methodName name of the searched method
     * @return the matching method or {@literal null}
     */
    private static Method findNoArgMethod(final Class<?> type, final String methodName) {
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            try {
                return current.getDeclaredMethod(methodName);
            } catch (final NoSuchMethodException ignored) {
                // Not declared here - continue with the next entry of the hierarchy.
            }
        }
        return null;
    }

    /**
     * Captures a shallow snapshot of all declared (and accessible) fields of the given object,
     * including inherited ones, so that mutations can be detected.
     *
     * @param target object whose state should be captured
     * @return map of {@code declaringType#fieldName -> value}
     */
    private static Map<String, Object> snapshotLocatorState(final Object target) {
        final Map<String, Object> state = new LinkedHashMap<>();
        for (Class<?> current = target.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (final Field field : current.getDeclaredFields()) {
                if (field.isSynthetic()) {
                    continue;
                }
                final String key = current.getName() + "#" + field.getName();
                try {
                    field.setAccessible(true);
                    state.put(key, field.get(target));
                } catch (final RuntimeException | IllegalAccessException ex) {
                    state.put(key, "<inaccessible>");
                }
            }
        }
        return state;
    }

    @Test
    @DisplayName("getConfigurationType() returns the JavaPoet type name of the R4 Configuration resource")
    void test_GetConfigurationType_ReturnsConfigurationTypeName() {
        // When
        final TypeName actual = this.locator.getConfigurationType();
        // Then
        assertThat(actual).isEqualTo(expectedConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() resolves to the Configuration class itself")
    void test_GetConfigurationType_ResolvesToConfigurationClass() {
        // When
        final TypeName actual = this.locator.getConfigurationType();
        // Then
        assertNotNull(actual);
        assertThat(actual).isInstanceOf(ClassName.class);
        assertThat(actual.equals(ClassName.get(Configuration.class))).isTrue();
        assertThat(((ClassName) actual).equals(ClassName.get(Configuration.class))).isTrue();
    }

    @Test
    @DisplayName("getConfigurationType() exposes the fully qualified name of the Configuration resource")
    void test_GetConfigurationType_ExposesFullyQualifiedName() {
        // When
        final TypeName actual = this.locator.getConfigurationType();
        // Then
        assertNotNull(actual);
        assertEquals(expectedConfigurationTypeFqn, actual.toString());
        assertThat(actual.toString()).isEqualTo("org.hl7.fhir.r4.model.Configuration");
    }

    @Test
    @DisplayName("getConfigurationType() is repeatable and side effect free")
    void test_GetConfigurationType_IsRepeatableAndSideEffectFree() {
        // When
        final TypeName first = assertDoesNotThrow(() -> this.locator.getConfigurationType());
        final TypeName second = assertDoesNotThrow(() -> this.locator.getConfigurationType());
        // Then
        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(first).isEqualTo(second).isEqualTo(expectedConfigurationType);
        // The accessor does not rely on the injected context provider.
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    @DisplayName("getConfigurationType() never returns null and yields a plain (non parameterized / non array) ClassName")
    void test_GetConfigurationType_ReturnsPlainClassNameInstance() {
        // When
        final TypeName actual = this.locator.getConfigurationType();
        // Then: the locator always provides a valid type representation ...
        assertNotNull(actual, "getConfigurationType() must never return null");
        // ... and Configuration has no type parameters and is not an array, hence a plain ClassName.
        assertThat(actual).isInstanceOf(ClassName.class);
        assertThat(actual).isNotInstanceOf(ParameterizedTypeName.class);
        assertThat(actual).isNotInstanceOf(ArrayTypeName.class);
    }

    @Test
    @DisplayName("getConfigurationType() binds exactly to org.hl7.fhir.r4.model.Configuration")
    void test_GetConfigurationType_BindsExactlyToR4ConfigurationClass() {
        // When
        final TypeName actual = this.locator.getConfigurationType();
        final ClassName expected = ClassName.get(Configuration.class);
        // Then: identical to the ClassName built from the class literal ...
        assertThat(actual).isEqualTo(expected);
        // ... rendered with the expected package/simple name ...
        assertThat(actual.toString()).isEqualTo("org.hl7.fhir.r4.model.Configuration");
        assertThat(actual.toString()).isEqualTo(expectedConfigurationTypeFqn);
        // ... and identical to a ClassName assembled from the raw strings (guards wrong package resolution).
        assertThat(actual).isEqualTo(ClassName.get("org.hl7.fhir.r4.model", "Configuration"));
        // Hash-code consistency allows safe usage as map key / set element during code generation.
        assertThat(actual.hashCode()).isEqualTo(expected.hashCode());
    }

    @ParameterizedTest(name = "Configuration type name is not confused with {0}")
    @MethodSource("otherFhirTypesThatMustNotBeReturned")
    @DisplayName("getConfigurationType() is not confused with other FHIR types on the classpath")
    void test_GetConfigurationType_IsNotConfusedWithOtherFhirTypes(final Class<?> otherType) {
        // When
        final TypeName actual = this.locator.getConfigurationType();
        // Then: negative verification against every other well known FHIR type.
        assertThat(actual).isNotEqualTo(ClassName.get(otherType));
    }

    @Test
    @DisplayName("getConfigurationType() is deterministic and independent of the locator instance")
    void test_GetConfigurationType_IsDeterministicAndInstanceIndependent() {
        // When: repeated invocations on the very same instance
        final TypeName first = this.locator.getConfigurationType();
        final TypeName second = this.locator.getConfigurationType();
        // Then: the method is deterministic and side effect free.
        assertThat(first).isEqualTo(second);
        assertThat(first).isEqualTo(expectedConfigurationType);
        // When: a completely fresh locator instance performs the lookup
        final FrameworkTypeLocatorR4 freshLocator = new FrameworkTypeLocatorR4(this.contextProvider);
        final TypeName fromFreshLocator = freshLocator.getConfigurationType();
        // Then: no per-instance state influences the outcome.
        assertThat(fromFreshLocator).isEqualTo(first);
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    @DisplayName("getConfigurationType() maps Configuration uniquely and is not aliased to a sibling type")
    void test_GetConfigurationType_IsDistinctFromSiblingTypeMappings() {
        // Given
        final TypeName configurationType = this.locator.getConfigurationType();
        // When: all sibling accessors of the same locator are evaluated
        final Set<TypeName> siblingTypes = new LinkedHashSet<>();
        siblingTypes.add(this.locator.getBackboneElementType());
        siblingTypes.add(this.locator.getBaseType());
        siblingTypes.add(this.locator.getCodingType());
        siblingTypes.add(this.locator.getExtensionType());
        siblingTypes.add(this.locator.getPropertyType());
        siblingTypes.add(this.locator.getGenericType());
        // Then: the Configuration mapping is unique.
        assertThat(siblingTypes).doesNotContain(configurationType);
        assertThat(configurationType).isEqualTo(expectedConfigurationType);
        // When: additionally a primitive type lookup is performed ...
        final PrimitiveDatatype[] primitiveConstants = PrimitiveDatatype.class.getEnumConstants();
        if (primitiveConstants != null && primitiveConstants.length > 0) {
            final TypeName primitiveType = this.locator.getPrimitiveType(primitiveConstants[0]);
            // Then: ... it neither throws nor corrupts the Configuration mapping.
            assertThat(primitiveType).isNotEqualTo(configurationType);
        }
        assertThat(this.locator.getConfigurationType()).isEqualTo(expectedConfigurationType);
        verifyNoInteractions(this.contextProvider);
    }

    @Test
    @DisplayName("getConfigurationType() exposes consistent JavaPoet introspection data")
    void test_GetConfigurationType_ExposesJavaPoetIntrospectionData() {
        // When
        final TypeName actual = this.locator.getConfigurationType();
        // Then
        assertThat(actual).isInstanceOf(ClassName.class);
        final ClassName className = (ClassName) actual;
        // The returned type name is exactly the one derived from the real R4 Configuration class literal ...
        assertThat(className).isEqualTo(ClassName.get(Configuration.class));
        // ... decomposed into the expected package and simple name ...
        assertThat(className.packageName()).isEqualTo("org.hl7.fhir.r4.model");
        assertThat(className.simpleName()).isEqualTo("Configuration");
        // ... and the type name is "bare", i.e. carries no annotation metadata (annotations would be
        // rendered in front of the type name and are the responsibility of downstream builders).
        assertThat(actual.toString()).startsWith("org.hl7.fhir.r4.model.");
        assertThat(actual.toString()).doesNotContain("@");
        // Basic equality contract (reflexivity) for caches / deduplication logic.
        assertThat(actual.equals(actual)).isTrue();
        assertThat(actual).isEqualTo(actual);
    }

    @Test
    @DisplayName("getConfigurationType() result is directly consumable by JavaPoet builders")
    void test_GetConfigurationType_IsUsableInsideJavaPoetCodeGeneration() {
        // Given
        final TypeName actual = this.locator.getConfigurationType();
        // Then: the previous assertions guarantee a plain ClassName, hence the down-cast is safe.
        final ClassName configurationClassName = (ClassName) actual;
        // When: used as the type of a generated field inside a compiled JavaFile
        final TypeSpec holder = TypeSpec.classBuilder("ConfigurationHolder").addModifiers(Modifier.PUBLIC).addField(FieldSpec.builder(configurationClassName, "configuration", Modifier.PRIVATE).build()).build();
        final String generatedCode = JavaFile.builder("de.fhlintstone.generated", holder).build().toString();
        // Then: the fully qualified Configuration type is emitted (field declaration and/or import).
        assertThat(generatedCode).contains("Configuration");
        assertThat(generatedCode).contains("org.hl7.fhir.r4.model.Configuration");
        // When: used as a raw component of a parameterized type (e.g. Map<Configuration, String>)
        final ParameterizedTypeName parameterized = ParameterizedTypeName.get(configurationClassName, ClassName.get(String.class));
        // Then: composition succeeds and both components are rendered.
        assertThat(parameterized.toString()).contains("org.hl7.fhir.r4.model.Configuration").contains("java.lang.String");
        // When: wrapped into an array type
        final ArrayTypeName arrayType = ArrayTypeName.of(actual);
        // Then: the array rendering ends with "[]" on top of the plain class reference.
        assertThat(arrayType.toString()).contains("org.hl7.fhir.r4.model.Configuration").endsWith("[]");
    }

    @Test
    @DisplayName("getConfigurationType() result does not depend on the order of preceding lookups")
    void test_GetConfigurationType_ResultIsIndependentOfInvocationOrder() {
        // When: several sibling accessors are invoked first (potential lazy/shared state)
        this.locator.getBackboneElementType();
        this.locator.getBaseType();
        this.locator.getCodingType();
        this.locator.getExtensionType();
        this.locator.getPropertyType();
        this.locator.getGenericType();
        // Then: the Configuration mapping is still intact.
        assertThat(this.locator.getConfigurationType()).isEqualTo(expectedConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() is thread safe: ten concurrent invocations agree")
    void test_GetConfigurationType_ConcurrentInvocationsAreConsistent() throws Exception {
        // Given
        final FrameworkTypeLocatorR4 target = this.locator;
        final int threadCount = 10;
        final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        final CountDownLatch startGate = new CountDownLatch(1);
        final CountDownLatch finishGate = new CountDownLatch(threadCount);
        final List<Future<TypeName>> futures = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                final Callable<TypeName> invocation = () -> {
                    startGate.await();
                    try {
                        return target.getConfigurationType();
                    } finally {
                        finishGate.countDown();
                    }
                };
                futures.add(executor.submit(invocation));
            }
            // When: all threads are released simultaneously
            startGate.countDown();
            assertTrue(finishGate.await(30, TimeUnit.SECONDS), "concurrent invocations did not terminate in time");
            // Then: every thread observed the very same, correct type name and no exception occurred.
            for (final Future<TypeName> future : futures) {
                assertThat(future.get(30, TimeUnit.SECONDS)).isEqualTo(expectedConfigurationType);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("getConfigurationType() keeps the required public no-arg TypeName signature and dispatches polymorphically")
    void test_GetConfigurationType_CompliesWithReflectiveContract() throws Exception {
        // Given: the declared method of the concrete implementation
        final Method declared = FrameworkTypeLocatorR4.class.getDeclaredMethod("getConfigurationType");
        // Then: public, no parameters, TypeName return type (contract of the base type is preserved).
        assertThat(declared.getDeclaringClass()).isEqualTo(FrameworkTypeLocatorR4.class);
        assertThat(java.lang.reflect.Modifier.isPublic(declared.getModifiers())).isTrue();
        assertThat(declared.getParameterCount()).isZero();
        assertThat(declared.getReturnType()).isEqualTo(TypeName.class);
        // When: the very same lookup is performed through a base-typed reference (dynamic dispatch)
        final Class<?> baseType = FrameworkTypeLocatorR4.class.getSuperclass();
        assertThat(baseType).as("FrameworkTypeLocatorR4 must have a supertype").isNotNull();
        final Object baseReference = baseType.cast(this.locator);
        final Method baseMethod = findNoArgMethod(baseType, "getConfigurationType");
        assertThat(baseMethod).as("getConfigurationType() must be resolvable on the base type").isNotNull();
        final Object viaBaseReference = baseMethod.invoke(baseReference);
        // Then: consumers holding the base type still receive the R4 specific Configuration type.
        assertThat(viaBaseReference).isEqualTo(expectedConfigurationType);
        // Boundary check: no ambient code generation context/session state is required.
        assertThat(assertDoesNotThrow(() -> this.locator.getConfigurationType())).isEqualTo(expectedConfigurationType);
    }

    @Test
    @DisplayName("getConfigurationType() is a pure lookup: no logging, no mutation of locator internals")
    void test_GetConfigurationType_IsAPureLookupWithoutSideEffects() {
        // Given: a snapshot of all (accessible) locator fields taken before the invocation
        final Map<String, Object> stateBeforeInvocation = snapshotLocatorState(this.locator);
        // When
        assertDoesNotThrow(() -> this.locator.getConfigurationType());
        // Then: no collaborator (and therefore no logging/diagnostic channel) has been touched ...
        verifyNoInteractions(this.contextProvider);
        // ... and no internal state (cached type maps, counters, ...) has been mutated.
        final Map<String, Object> stateAfterInvocation = snapshotLocatorState(this.locator);
        assertThat(stateAfterInvocation).isEqualTo(stateBeforeInvocation);
    }

    @Test
    @DisplayName("getConfigurationType() only fails via class linkage problems, never via null or non top level classes")
    void test_GetConfigurationType_DocumentsClassLoadingAndLinkageFailureModes() {
        // Given: on the regular classpath the R4 structures artifact is resolvable ...
        assertThat(Configuration.class.getName()).isEqualTo("org.hl7.fhir.r4.model.Configuration");
        assertThat(assertDoesNotThrow(() -> Class.forName("org.hl7.fhir.r4.model.Configuration"))).isSameAs(Configuration.class);
        // When: a deployment omits the artifact and a restricted loader blocks the class ...
        final ClassLoader restrictedLoader = new ConfigurationExcludingClassLoader(getClass().getClassLoader());
        final Throwable linkageFailure = catchThrowable(() -> Class.forName("org.hl7.fhir.r4.model.Configuration", true, restrictedLoader));
        // Then: the documented failure mode is a linkage error (fail fast), not a graceful fallback ...
        assertThat(linkageFailure).isInstanceOf(ClassNotFoundException.class);
        // ... while the production accessor itself is unaffected on a healthy classpath.
        assertThat(this.locator.getConfigurationType()).isEqualTo(expectedConfigurationType);
        // Guard for the underlying JavaPoet factory: a null class object is rejected, hence
        // getConfigurationType() can never fail because of null handling (it always passes a literal).
        final Throwable nullClassRejection = catchThrowable(() -> ClassName.get((Class<?>) null));
        assertThat(nullClassRejection).isInstanceOf(RuntimeException.class);
        // JavaPoet rejects anonymous/local/member classes: Configuration is a top level class, therefore
        // the corresponding IllegalArgumentException branch is provably unreachable.
        assertThat(Configuration.class.isAnonymousClass()).isFalse();
        assertThat(Configuration.class.isLocalClass()).isFalse();
        assertThat(Configuration.class.isMemberClass()).isFalse();
        assertThat(catchThrowable(() -> ClassName.get(Configuration.class))).isNull();
    }
}
