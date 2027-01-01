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
import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.model.BaseAccessorR4;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR4;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4;
import de.fhlintstone.accessors.model.PropertyAccessorR4;
import de.fhlintstone.accessors.model.TypeAccessorR4;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.ICodeSystemAccessor;
import de.fhlintstone.accessors.model.IConceptDefinitionComponentAccessor;
import de.fhlintstone.accessors.model.IConceptPropertyComponentAccessor;
import de.fhlintstone.accessors.model.IConceptReferenceComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetComponentAccessor;
import de.fhlintstone.accessors.model.IConceptSetFilterComponentAccessor;
import de.fhlintstone.accessors.model.IDomainResourceAccessor;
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
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.Base;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.CanonicalType;
import org.hl7.fhir.r4.model.CodeSystem;
import org.hl7.fhir.r4.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4.model.ElementDefinition;
import org.hl7.fhir.r4.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4.model.Extension;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Property;
import org.hl7.fhir.r4.model.Questionnaire;
import org.hl7.fhir.r4.model.StringType;
import org.hl7.fhir.r4.model.StructureDefinition;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4.model.Timing;
import org.hl7.fhir.r4.model.UriType;
import org.hl7.fhir.r4.model.ValueSet;
import org.hl7.fhir.r4.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4.model.ValueSet.ValueSetComposeComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.catchThrowable;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableList;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4;
import de.fhlintstone.accessors.model.ElementAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4;
import de.fhlintstone.accessors.model.ExtensionAccessorR4;
import de.fhlintstone.accessors.model.ResourceAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4;
import de.fhlintstone.accessors.model.UriTypeAccessorR4;
import de.fhlintstone.accessors.model.ValueSetAccessorR4;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.BackboneElement;
import org.hl7.fhir.r4.model.BackboneType;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.Enumerations;
import org.hl7.fhir.r4.model.IntegerType;
import org.hl7.fhir.r4.model.MetadataResource;
import org.hl7.fhir.r4.model.Narrative;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Resource;
import org.hl7.fhir.r4.model.Type;
import org.junit.jupiter.api.Assumptions;
import org.mockito.Mockito;
import org.hl7.fhir.instance.model.api.IBase;
import org.hl7.fhir.r4.model.ResourceType;
import org.hl7.fhir.r4.model.Resource;
import java.lang.reflect.Method;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class AccessorCacheR4_provideCacheLoader_Test {

    /**
     * Instance which is shared by all tests of this class (created once).
     */
    private static AccessorCacheR4 sharedCache;

    /**
     * Instance which is used by every single test.
     */
    private AccessorCacheR4 cache;

    /**
     * The cache loader which is provided by the instance under test.
     */
    private CacheLoader<Object, IAccessor> cacheLoader;

    private static final ThreadLocal<CacheLoader<Object, IAccessor>> CURRENT_LOADER = new ThreadLocal<>();

    /**
     * Minimal {@link Base} implementation which is used to test the fallback mapping.
     */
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
    }

    /**
     * Small functional interface used by {@link #runConcurrently(int, Object[], LoadAction)}.
     */
    @FunctionalInterface
    private interface LoadAction {

        void load(CacheLoader<Object, IAccessor> loader, Object key) throws Exception;
    }

    /**
     * Test local subclass used to verify the protected visibility contract.
     */
    static class TestAccessorCacheR4 extends AccessorCacheR4 {
    }

    /**
     * Test local {@link Resource} subclass used to verify assignability based dispatch.
     */
    static class MyResource extends Resource {

        @Override
        public ResourceType getResourceType() {
            return ResourceType.Bundle;
        }

        @Override
        public String fhirType() {
            return "Resource";
        }

        @Override
        protected void listChildren(final List<Property> result) {
            // not required for this test
        }

        @Override
        public String getIdBase() {
            // not required for this test
            return null;
        }

        @Override
        public void setIdBase(final String value) {
            // not required for this test
        }

        @Override
        public Resource copy() {
            // not required for this test
            return null;
        }
    }

    /**
     * Test local {@link BackboneElement} subclass used to verify assignability based dispatch.
     */
    static class MyBackbone extends BackboneElement {

        @Override
        public String fhirType() {
            return "BackboneElement";
        }

        @Override
        protected void listChildren(final List<Property> result) {
            // not required for this test
        }

        @Override
        public String getIdBase() {
            // not required for this test
            return null;
        }

        @Override
        public void setIdBase(final String value) {
            // not required for this test
        }

        @Override
        public BackboneElement copy() {
            // not required for this test
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // no external resources required - only a single (expensive) instance is created up-front
        sharedCache = new AccessorCacheR4();
    }

    @BeforeEach
    void setupBeforeEach() {
        cache = new AccessorCacheR4();
        cacheLoader = cache.provideCacheLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        cacheLoader = null;
        cache = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedCache = null;
    }

    static Stream<Arguments> supportedObjectTypeProvider() {
        return Stream.of(arguments(IPropertyAccessor.class, createProperty()), arguments(ICodeSystemAccessor.class, new CodeSystem()), arguments(IStructureDefinitionAccessor.class, new StructureDefinition()), arguments(IValueSetAccessor.class, new ValueSet()), arguments(IMetadataResourceAccessor.class, new Questionnaire()), arguments(IDomainResourceAccessor.class, new Patient()), arguments(IResourceAccessor.class, new Bundle()), arguments(IConceptDefinitionComponentAccessor.class, new ConceptDefinitionComponent()), arguments(IConceptPropertyComponentAccessor.class, new ConceptPropertyComponent()), arguments(IConceptReferenceComponentAccessor.class, new ConceptReferenceComponent()), arguments(IConceptSetComponentAccessor.class, new ConceptSetComponent()), arguments(IConceptSetFilterComponentAccessor.class, new ConceptSetFilterComponent()), arguments(IStructureDefinitionDifferentialComponentAccessor.class, new StructureDefinitionDifferentialComponent()), arguments(IStructureDefinitionSnapshotComponentAccessor.class, new StructureDefinitionSnapshotComponent()), arguments(IValueSetComposeComponentAccessor.class, new ValueSetComposeComponent()), arguments(IElementDefinitionAccessor.class, new ElementDefinition()), arguments(IElementDefinitionBindingComponentAccessor.class, new ElementDefinitionBindingComponent()), arguments(IElementTypeRefComponentAccessor.class, new TypeRefComponent()), arguments(IExtensionAccessor.class, new Extension()), arguments(ICanonicalTypeAccessor.class, new CanonicalType()), arguments(IUriTypeAccessor.class, new UriType()), arguments(IPrimitiveTypeAccessor.class, new StringType("red")), arguments(ITypeAccessor.class, new Timing()), arguments(ITypeAccessor.class, new Address()), arguments(IBaseAccessor.class, new MyBase()));
    }

    static Stream<Arguments> resourceLevelKeysProvider() {
        return Stream.of(arguments(PropertyAccessorR4.class, createProperty()), arguments(CodeSystemAccessorR4.class, new CodeSystem()), arguments(StructureDefinitionAccessorR4.class, new StructureDefinition()), arguments(ValueSetAccessorR4.class, new ValueSet()), arguments(MetadataResourceAccessorR4.class, Mockito.mock(MetadataResource.class)), arguments(DomainResourceAccessorR4.class, new Patient()), arguments(ResourceAccessorR4.class, new Bundle()));
    }

    static Stream<Arguments> componentKeysProvider() {
        return Stream.of(arguments(ConceptDefinitionComponentAccessorR4.class, new ConceptDefinitionComponent()), arguments(ConceptPropertyComponentAccessorR4.class, new ConceptPropertyComponent()), arguments(ConceptReferenceComponentAccessorR4.class, new ConceptReferenceComponent()), arguments(ConceptSetComponentAccessorR4.class, new ConceptSetComponent()), arguments(ConceptSetFilterComponentAccessorR4.class, new ConceptSetFilterComponent()), arguments(StructureDefinitionDifferentialComponentAccessorR4.class, new StructureDefinitionDifferentialComponent()), arguments(StructureDefinitionSnapshotComponentAccessorR4.class, new StructureDefinitionSnapshotComponent()), arguments(ValueSetComposeComponentAccessorR4.class, new ValueSetComposeComponent()), arguments(BackboneElementAccessorR4.class, new MyBackbone()), arguments(ElementTypeRefComponentAccessorR4.class, new TypeRefComponent()), arguments(BackboneTypeAccessorR4.class, Mockito.mock(BackboneType.class)));
    }

    static Stream<Arguments> unmappedComponentKeysProvider() {
        return Stream.of(arguments(new ValueSet.ValueSetExpansionComponent()), arguments(new StructureDefinition.StructureDefinitionContextComponent()));
    }

    static Stream<Arguments> unsupportedKeysProvider() {
        return Stream.of(arguments("this is not a FHIR object"), arguments(new Object()), arguments(new ArrayList<String>()), arguments(Integer.valueOf(7)), arguments(Long.valueOf(7L)), arguments(LocalDate.of(2025, 1, 31)), arguments(Enumerations.AdministrativeGender.MALE), arguments(Optional.of("some text")), arguments((Function<Object, Object>) value -> value));
    }

    static Stream<Arguments> otherFhirVersionKeysProvider() {
        return Stream.of(arguments("org.hl7.fhir.r5.model.CodeSystem"), arguments("org.hl7.fhir.dstu3.model.Patient"));
    }

    /**
     * Runs {@code threadCount} threads which all invoke {@code action} with one of the given keys.
     *
     * @return the list of throwables which have been caught while executing the actions
     */
//     private static List<Throwable> runConcurrently(final int threadCount, final Object[] keys, final LoadAction action) throws InterruptedException {
//         final var loader = this.cacheLoader;
//         final var failures = Collections.synchronizedList(new ArrayList<Throwable>());
//         final ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         final var startSignal = new CountDownLatch(1);
//         final var doneSignal = new CountDownLatch(threadCount);
//         try {
//             for (int i = 0; i < threadCount; i++) {
//                 final var key = keys[i % keys.length];
//                 executor.submit(() -> {
//                     try {
//                         startSignal.await();
//                         action.load(loader, key);
//                     } catch (final Throwable throwable) {
//                         failures.add(throwable);
//                     } finally {
//                         doneSignal.countDown();
//                     }
//                 });
//             }
//             startSignal.countDown();
//             assertThat(doneSignal.await(30, TimeUnit.SECONDS)).as("all threads finished in time").isTrue();
//         } finally {
//             executor.shutdownNow();
//         }
//         return failures;
//     }

    /**
     * The concurrent actions need access to the loader of the current test - it is handed over via a
     * thread local to keep the helper independent of the test instance state.
     */
    private static CacheLoader<Object, IAccessor> cacheLoaderOfCurrentTest(final Object key) {
        return CURRENT_LOADER.get();
    }

    private static int indexOf(final Object[] array, final Object value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Checks whether the given object holds a direct (non static) field reference to {@code expected}.
     * Reflection is used because the accessor fields are private by design.
     */
    private static boolean hasFieldReferenceTo(final Object target, final Object expected) {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (final Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    if (expected == field.get(target)) {
                        return true;
                    }
                } catch (final IllegalAccessException | IllegalArgumentException e) {
                    // ignore fields which cannot be read
                }
            }
        }
        return false;
    }

    /**
     * Checks whether {@code throwable} or one of its causes is an instance of {@code expectedType}.
     */
    private static boolean hasCauseOfType(final Throwable throwable, final Class<? extends Throwable> expectedType) {
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (expectedType.isInstance(current)) {
                return true;
            }
            if (current.getCause() == current) {
                break;
            }
        }
        return false;
    }

    /**
     * Instantiates the given class reflectively or returns {@code null} if it is not available.
     */
    private static Object newInstanceIfAvailable(final String className) {
        try {
            return Class.forName(className).getDeclaredConstructor().newInstance();
        } catch (final ReflectiveOperationException e) {
            return null;
        }
    }

    /**
     * Creates an object which is assignable to {@link Property} - the model class itself does not
     * provide a no-args constructor.
     */
    private static Property createProperty() {
        return Mockito.mock(Property.class);
    }

    /**
     * Searches {@link CacheLoader} for a public method with exactly one parameter and one of the
     * given names - the availability of such a method depends on the used Guava version.
     */
    private static Method findSingleParameterMethod(final String... names) {
        for (final Method method : CacheLoader.class.getMethods()) {
            if (method.getParameterCount() == 1 && Arrays.asList(names).contains(method.getName())) {
                return method;
            }
        }
        return null;
    }

    @Test
    void test_provideCacheLoader_returnsCacheLoader() {
        assertThat(cacheLoader).as("the provided cache loader").isNotNull();
        assertThat(cache.provideCacheLoader()).as("another cache loader").isNotNull();
        assertThat(sharedCache.provideCacheLoader()).as("cache loader of shared instance").isNotNull();
    }

    @Test
    void test_providedCacheLoader_isReusable() throws Exception {
        final var anotherLoader = cache.provideCacheLoader();
        assertThat(anotherLoader).isNotNull();
        assertThat(anotherLoader.load(new CodeSystem())).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(anotherLoader.load(createProperty())).isInstanceOf(PropertyAccessorR4.class);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("supportedObjectTypeProvider")
    void test_load_supportedObjectType(final Class<? extends IAccessor> expectedType, final Object object) throws Exception {
        final var accessor = cacheLoader.load(object);
        assertThat(accessor).as("the accessor for %s", object).isNotNull();
        assertThat(accessor).isInstanceOf(expectedType);
    }

    @Test
    void test_load_domainResource() throws Exception {
        final var accessor = cacheLoader.load(new Patient());
        assertThat(accessor).isInstanceOf(IDomainResourceAccessor.class);
        assertThat(accessor).isInstanceOf(IResourceAccessor.class);
        assertThat(accessor).isInstanceOf(DomainResourceAccessorR4.class);
    }

    @Test
    void test_load_metadataResource_takesPrecedenceOverDomainResource() throws Exception {
        final var accessor = cacheLoader.load(new Questionnaire());
        assertThat(accessor).isInstanceOf(IMetadataResourceAccessor.class);
        assertThat(accessor).isInstanceOf(MetadataResourceAccessorR4.class);
        assertThat(accessor).isInstanceOf(IDomainResourceAccessor.class);
        assertThat(accessor).isInstanceOf(IResourceAccessor.class);
    }

    @Test
    void test_load_resource() throws Exception {
        final var accessor = cacheLoader.load(new Bundle());
        assertThat(accessor).isInstanceOf(IDomainResourceAccessor.class);
        assertThat(accessor).isInstanceOf(IResourceAccessor.class);
    }

    @Test
    void test_load_elementDefinition_isAlsoBackboneElement() throws Exception {
        final var accessor = cacheLoader.load(new ElementDefinition());
        assertThat(accessor).isInstanceOf(IElementDefinitionAccessor.class);
        assertThat(accessor).isInstanceOf(IBackboneElementAccessor.class);
    }

    @Test
    void test_load_primitiveType() throws Exception {
        final var accessor = cacheLoader.load(new StringType("red"));
        assertThat(accessor).isInstanceOf(IPrimitiveTypeAccessor.class);
        assertThat(accessor).isInstanceOf(PrimitiveTypeAccessorR4.class);
        assertThat(accessor).isInstanceOf(ITypeAccessor.class);
    }

    @Test
    void test_load_typeWhichIsNoPrimitiveType() throws Exception {
        final var timingAccessor = cacheLoader.load(new Timing());
        assertThat(timingAccessor).isInstanceOf(ITypeAccessor.class);
        assertThat(timingAccessor).isInstanceOf(TypeAccessorR4.class);
        final var addressAccessor = cacheLoader.load(new Address());
        assertThat(addressAccessor).isInstanceOf(ITypeAccessor.class);
        assertThat(addressAccessor).isInstanceOf(TypeAccessorR4.class);
    }

    @Test
    void test_load_canonicalAndUriType() throws Exception {
        assertThat(cacheLoader.load(new CanonicalType())).isInstanceOf(ICanonicalTypeAccessor.class);
        assertThat(cacheLoader.load(new UriType())).isInstanceOf(IUriTypeAccessor.class);
    }

    @Test
    void test_load_base() throws Exception {
        final var accessor = cacheLoader.load(new MyBase());
        assertThat(accessor).isInstanceOf(IBaseAccessor.class);
        assertThat(accessor).isInstanceOf(BaseAccessorR4.class);
    }

    @Test
    void test_load_valueSetComponents() throws Exception {
        assertThat(cacheLoader.load(new ValueSetComposeComponent())).isInstanceOf(IValueSetComposeComponentAccessor.class);
        assertThat(cacheLoader.load(new ConceptSetComponent())).isInstanceOf(IConceptSetComponentAccessor.class);
        assertThat(cacheLoader.load(new ConceptSetFilterComponent())).isInstanceOf(IConceptSetFilterComponentAccessor.class);
        assertThat(cacheLoader.load(new ConceptReferenceComponent())).isInstanceOf(IConceptReferenceComponentAccessor.class);
    }

    @Test
    void test_load_codeSystemComponents() throws Exception {
        assertThat(cacheLoader.load(new ConceptDefinitionComponent())).isInstanceOf(IConceptDefinitionComponentAccessor.class);
        assertThat(cacheLoader.load(new ConceptPropertyComponent())).isInstanceOf(IConceptPropertyComponentAccessor.class);
    }

    @Test
    void test_load_unsupportedObjectType() {
        final var object = Integer.valueOf(42);
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(object));
    }

    @Test
    void test_load_unsupportedObjectType_messageContainsObjectType() {
        final var object = Integer.valueOf(42);
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(object)).withMessageContaining(String.valueOf(object));
    }

    @Test
    void test_cache_usesProvidedCacheLoader() throws Exception {
        final var codeSystem = new CodeSystem();
        assertThat(cache.getAccessor(codeSystem)).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(cache.getAccessor(codeSystem, ICodeSystemAccessor.class)).isInstanceOf(ICodeSystemAccessor.class);
    }

    @Test
    void test_cache_throwsForUnsupportedObjectType() {
        final var object = Integer.valueOf(42);
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cache.getAccessor(object));
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cache.getAccessor(object, IBaseAccessor.class));
    }

    /**
     * Every invocation of {@code provideCacheLoader()} must build a brand new cache loader -
     * the method must not hand out a shared/cached instance.
     */
    @Test
    void test_provideCacheLoader_createsANewLoaderOnEveryInvocation() {
        final var firstLoader = cache.provideCacheLoader();
        final var secondLoader = cache.provideCacheLoader();
        assertThat(firstLoader).isNotNull();
        assertThat(secondLoader).isNotNull();
        assertThat(firstLoader).as("each invocation creates a new loader").isNotSameAs(secondLoader);
        assertThat(cache.provideCacheLoader()).isNotSameAs(sharedCache.provideCacheLoader());
    }

    /**
     * {@code provideCacheLoader()} is protected, therefore a subclass located in the same package
     * must be able to call it without any prior initialisation.
     */
    @Test
    void test_provideCacheLoader_isCallableFromSubclass() {
        final var subClassCache = new TestAccessorCacheR4();
        assertThat(subClassCache.provideCacheLoader()).isNotNull();
    }

    /**
     * Covers the resource level labels of the switch expression
     * (Property, CodeSystem, StructureDefinition, ValueSet, MetadataResource, DomainResource, Resource)
     * and proves that the most specific label wins over the more general ones.
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("resourceLevelKeysProvider")
    void test_load_resourceLevelKeys(final Class<? extends IAccessor> expectedAccessor, final Object key) throws Exception {
        assertThat(cacheLoader.load(key)).isInstanceOf(expectedAccessor);
    }

    /**
     * A cyclic object graph cannot cause infinite recursion - only the runtime type is inspected.
     */
    @Test
    void test_load_cyclicObjectGraphIsResolvedImmediately() throws Exception {
        final var bundle = new Bundle();
        bundle.addEntry().setResource(bundle);
        assertThat(cacheLoader.load(bundle)).isInstanceOf(ResourceAccessorR4.class);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("componentKeysProvider")
    void test_load_componentKeys(final Class<? extends IAccessor> expectedAccessor, final Object key) throws Exception {
        assertThat(cacheLoader.load(key)).isInstanceOf(expectedAccessor);
    }

    /**
     * {@link ElementDefinition} and its binding component are backbone elements; depending on the
     * label precedence of the switch expression one of the two accessors is returned.
     */
    @Test
    void test_load_elementDefinitionAndBindingComponent() throws Exception {
        assertThat(cacheLoader.load(new ElementDefinition())).isInstanceOfAny(ElementDefinitionAccessorR4.class, BackboneElementAccessorR4.class);
        assertThat(cacheLoader.load(new ElementDefinitionBindingComponent())).isInstanceOfAny(ElementDefinitionBindingComponentAccessorR4.class, BackboneElementAccessorR4.class);
    }

    @Test
    void test_load_extension() throws Exception {
        assertThat(cacheLoader.load(new Extension())).isInstanceOf(ExtensionAccessorR4.class);
    }

    @Test
    void test_load_canonicalAndUriTypeWithValues() throws Exception {
        final var canonical = new CanonicalType("http://example.com/fhir/ValueSet/example");
        final var uri = new UriType("http://example.com/fhir");
        assertThat(cacheLoader.load(canonical)).isInstanceOf(CanonicalTypeAccessorR4.class);
        assertThat(cacheLoader.load(uri)).isInstanceOf(UriTypeAccessorR4.class);
    }

    /**
     * All {@code PrimitiveType} subtypes must be handled by the generic wildcard label.
     */
    @Test
    void test_load_allPrimitiveTypeSubtypes() throws Exception {
        assertThat(cacheLoader.load(new StringType("some string value"))).isInstanceOf(PrimitiveTypeAccessorR4.class);
        assertThat(cacheLoader.load(new IntegerType(42))).isInstanceOf(PrimitiveTypeAccessorR4.class);
        assertThat(cacheLoader.load(new BooleanType(Boolean.TRUE))).isInstanceOf(PrimitiveTypeAccessorR4.class);
        assertThat(cacheLoader.load(new Quantity(10))).as("a complex primitive still matches the PrimitiveType label").isInstanceOf(PrimitiveTypeAccessorR4.class);
    }

    @Test
    void test_load_genericTypeAndGenericBase() throws Exception {
        assertThat(cacheLoader.load(Mockito.mock(Type.class))).isInstanceOf(TypeAccessorR4.class);
        assertThat(cacheLoader.load(Mockito.mock(Base.class))).isInstanceOf(BaseAccessorR4.class);
    }

    /**
     * Model types without a dedicated label degrade gracefully to the most general matching label
     * instead of failing.
     */
    @Test
    void test_load_unmappedModelTypesFallBackToAGenericAccessor() throws Exception {
        assertThat(cacheLoader.load(new Coding())).isInstanceOfAny(ElementAccessorR4.class, TypeAccessorR4.class);
        assertThat(cacheLoader.load(new Narrative())).isInstanceOfAny(ElementAccessorR4.class, TypeAccessorR4.class);
        assertThat(cacheLoader.load(new Reference())).isInstanceOfAny(ElementAccessorR4.class, TypeAccessorR4.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unmappedComponentKeysProvider")
    void test_load_unmappedComponentsFallBackToAGenericAccessor(final Object key) throws Exception {
        final var accessor = cacheLoader.load(key);
        assertThat(accessor).as("accessor for %s", key.getClass().getSimpleName()).isNotNull();
        assertThat(accessor).isInstanceOfAny(ElementAccessorR4.class, TypeAccessorR4.class, BackboneElementAccessorR4.class);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedKeysProvider")
    void test_load_unsupportedKeysHitTheDefaultBranch(final Object key) {
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(key));
    }

    /**
     * A pattern switch selector may not be null.
     */
    @Test
    void test_load_nullKeyThrowsNullPointerException() {
        assertThatExceptionOfType(NullPointerException.class).isThrownBy(() -> cacheLoader.load(null));
    }

    /**
     * FHIR model objects of other FHIR versions share the simple names of the R4 labels but are not
     * assignable to any R4 type - they must reach the default branch. The classes are resolved
     * reflectively so that the test is skipped when the corresponding artifact is not on the
     * classpath.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("otherFhirVersionKeysProvider")
    void test_load_modelObjectsOfOtherFhirVersionsAreRejected(final String className) {
        final var key = newInstanceIfAvailable(className);
        Assumptions.assumeTrue(key != null, () -> className + " is not available on the classpath");
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(key));
    }

    /**
     * Pure FHIR marker interfaces are not part of any switch label and must be rejected.
     */
    @Test
    void test_load_markerInterfacesAreRejected() {
        final var iBase = Mockito.mock(IBase.class);
        final var iBaseResource = Mockito.mock(IBaseResource.class);
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(iBase));
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(iBaseResource));
    }

    @Test
    void test_load_mixedKeyTypesWithTheSameLoader() throws Exception {
        assertThat(cacheLoader.load(new CodeSystem())).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(cacheLoader.load(new ValueSet())).isInstanceOf(ValueSetAccessorR4.class);
        assertThat(cacheLoader.load(new StringType("x"))).isInstanceOf(PrimitiveTypeAccessorR4.class);
    }

    @Test
    void test_load_sameKeyTwiceProducesAStableResultType() throws Exception {
        final var key = new CodeSystem();
        final var first = cacheLoader.load(key);
        final var second = cacheLoader.load(key);
        assertThat(first).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(second).isInstanceOf(CodeSystemAccessorR4.class);
    }

    /**
     * A failing default branch must not corrupt the loader for subsequent, valid keys.
     */
    @Test
    void test_load_unsupportedKeyDoesNotCorruptTheLoader() throws Exception {
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load("invalid-key"));
        assertThat(cacheLoader.load(new CodeSystem())).isInstanceOf(CodeSystemAccessorR4.class);
    }

    @Test
    void test_loadingCache_getUsesTheProvidedLoader() throws Exception {
        final var loadingCache = CacheBuilder.newBuilder().build(cacheLoader);
        assertThat(loadingCache.get(new CodeSystem())).isInstanceOf(CodeSystemAccessorR4.class);
    }

    /**
     * The loader result must be stable so that Guava can store and reuse it.
     */
    @Test
    void test_loadingCache_returnsTheIdenticalAccessorForTheSameKey() throws Exception {
        final var loadingCache = CacheBuilder.newBuilder().build(cacheLoader);
        final var key = new CodeSystem();
        final var first = loadingCache.get(key);
        final var second = loadingCache.get(key);
        assertThat(first).isNotNull();
        assertThat(second).isSameAs(first);
    }

    @Test
    void test_loadingCache_surfacesUnsupportedTypeException() {
        final var loadingCache = CacheBuilder.newBuilder().build(cacheLoader);
        final var thrown = catchThrowable(() -> loadingCache.get("not-a-fhir-object"));
        assertThat(thrown).as("an exception is thrown").isNotNull();
        assertThat(hasCauseOfType(thrown, UnsupportedTypeException.class)).as("the UnsupportedTypeException is not swallowed").isTrue();
    }

    @Test
    void test_loadingCache_getAllWithHeterogeneousKeys() throws Exception {
        final var loadingCache = CacheBuilder.newBuilder().build(cacheLoader);
        final var keys = ImmutableList.<Object>of(new StructureDefinition(), new ElementDefinition(), new StringType("abc"));
        final var result = loadingCache.getAll(keys);
        assertThat(result).hasSize(3);
        assertThat(result.get(keys.get(0))).isInstanceOf(StructureDefinitionAccessorR4.class);
        assertThat(result.get(keys.get(1))).isNotNull();
        assertThat(result.get(keys.get(2))).isInstanceOf(PrimitiveTypeAccessorR4.class);
    }

    /**
     * Boundary test with a tiny cache - eviction must never mix up accessor types.
     */
    @Test
    void test_loadingCache_withTinyMaximumSizeStillDispatchesCorrectly() throws Exception {
        final var loadingCache = CacheBuilder.newBuilder().maximumSize(1).build(cacheLoader);
        assertThat(loadingCache.get(new CodeSystem())).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(loadingCache.get(new ValueSet())).isInstanceOf(ValueSetAccessorR4.class);
        assertThat(loadingCache.get(new StringType("x"))).isInstanceOf(PrimitiveTypeAccessorR4.class);
    }

    @Test
    void test_loadAll_delegatesPerKeyAndPreservesTypeDiscrimination() throws Exception {
        final var keys = ImmutableList.<Object>of(createProperty(), new MyBackbone(), new UriType("http://example.com"));
        final var result = cacheLoader.loadAll(keys);
        assertThat(result).hasSize(3);
        assertThat(result.get(keys.get(0))).isInstanceOf(PropertyAccessorR4.class);
        assertThat(result.get(keys.get(1))).isInstanceOf(BackboneElementAccessorR4.class);
        assertThat(result.get(keys.get(2))).isInstanceOf(UriTypeAccessorR4.class);
    }

    @Test
    void test_loadAll_withEmptyIterableReturnsEmptyMap() throws Exception {
        assertThat(cacheLoader.loadAll(ImmutableList.<Object>of())).isEmpty();
    }

    @Test
    void test_loadAll_propagatesTheUnsupportedTypeException() {
        final var keys = ImmutableList.<Object>of(new CodeSystem(), "bad-key", new ValueSet());
        final var thrown = catchThrowable(() -> cacheLoader.loadAll(keys));
        assertThat(thrown).as("the bulk loading path fails").isNotNull();
        assertThat(hasCauseOfType(thrown, UnsupportedTypeException.class)).isTrue();
    }

    /**
     * {@code reload} is not overridden - it simply re-uses {@code load}.
     */
    @Test
    void test_reload_reusesTheLoadImplementation() throws Exception {
        final var reloaded = cacheLoader.reload(new ElementDefinition(), null);
        assertThat(reloaded).isNotNull();
    }

    /**
     * {@code getDefaultValue} is not overridden and therefore never masks the default branch.
     */
    @Test
    void test_getDefaultValue_alwaysReturnsNull() throws Exception {
        final var method = findSingleParameterMethod("getDefaultValue", "defaultValue");
        Assumptions.assumeTrue(method != null, "the used Guava version does not provide such a method");
        method.setAccessible(true);
        assertThat(method.invoke(cacheLoader, new CodeSystem())).isNull();
        assertThat(method.invoke(cacheLoader, "unsupported")).isNull();
        assertThat(method.invoke(cacheLoader, new Object[] { null })).isNull();
    }

    /**
     * The pattern labels are matched by assignability (instanceof), not by exact class identity.
     */
    @Test
    void test_load_mockedModelTypesAreDispatchedByAssignability() throws Exception {
        assertThat(cacheLoader.load(Mockito.mock(CodeSystem.class))).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(cacheLoader.load(Mockito.mock(StringType.class))).isInstanceOf(PrimitiveTypeAccessorR4.class);
        assertThat(cacheLoader.load(Mockito.mock(Property.class))).isInstanceOf(PropertyAccessorR4.class);
    }

    @Test
    void test_load_userDefinedSubclassesOfSupportedFhirTypes() throws Exception {
        assertThat(cacheLoader.load(new MyResource())).isInstanceOf(ResourceAccessorR4.class);
        assertThat(cacheLoader.load(new MyBackbone())).isInstanceOf(BackboneElementAccessorR4.class);
    }

    /**
     * The accessor holds a live reference to the key instead of a copy/snapshot.
     */
    @Test
    void test_load_accessorWrapsExactlyTheGivenKeyInstance() throws Exception {
        final var codeSystem = new CodeSystem();
        codeSystem.setId("test-cs");
        codeSystem.setUrl("http://example.com/CodeSystem/test");
        codeSystem.setName("Test");
        final var concept = new ConceptDefinitionComponent();
        concept.setCode("a");
        concept.setDisplay("A");
        codeSystem.addConcept(concept);
        final var accessor = cacheLoader.load(codeSystem);
        assertThat(accessor).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(hasFieldReferenceTo(accessor, codeSystem)).as("the accessor references the very same CodeSystem instance").isTrue();
    }

    /**
     * Equal (but distinct) keys are not interned/deduplicated by the loader.
     */
    @Test
    void test_load_equalButDistinctKeysProduceSeparateAccessors() throws Exception {
        final var first = new ValueSet();
        final var second = new ValueSet();
        final var firstAccessor = cacheLoader.load(first);
        final var secondAccessor = cacheLoader.load(second);
        assertThat(firstAccessor).isInstanceOf(ValueSetAccessorR4.class);
        assertThat(secondAccessor).isInstanceOf(ValueSetAccessorR4.class);
        assertThat(firstAccessor).isNotSameAs(secondAccessor);
        assertThat(hasFieldReferenceTo(firstAccessor, first)).isTrue();
        assertThat(hasFieldReferenceTo(secondAccessor, second)).isTrue();
    }

    /**
     * End-to-end nesting scenario mixing two component labels obtained from one parent resource.
     */
    @Test
    void test_load_nestedComponentsOfASingleResource() throws Exception {
        final var codeSystem = new CodeSystem();
        final var concept = new ConceptDefinitionComponent();
        concept.setCode("a");
        final var property = new ConceptPropertyComponent();
        property.setCode("level");
        concept.addProperty(property);
        codeSystem.addConcept(concept);
        assertThat(cacheLoader.load(concept)).isInstanceOf(ConceptDefinitionComponentAccessorR4.class);
        assertThat(cacheLoader.load(property)).isInstanceOf(ConceptPropertyComponentAccessorR4.class);
    }

    /**
     * Dispatch depends only on the runtime type - never on the content of the key.
     */
    @Test
    void test_load_completelyEmptyResourceIsStillDispatched() throws Exception {
        final var emptyValueSet = new ValueSet();
        assertThat(emptyValueSet.getCompose()).isNull();
        assertThat(cacheLoader.load(emptyValueSet)).isInstanceOf(ValueSetAccessorR4.class);
    }

    /**
     * Late mutation of a key does not invalidate accessors already produced by the loader.
     */
    @Test
    void test_load_lateMutationOfTheKeyDoesNotInvalidateTheAccessor() throws Exception {
        final var elementDefinition = new ElementDefinition();
        elementDefinition.setPath("Patient.name");
        final var accessor = cacheLoader.load(elementDefinition);
        assertThat(accessor).isNotNull();
        elementDefinition.addType();
        final var binding = elementDefinition.getBinding();
        assertThat(cacheLoader.load(elementDefinition)).isNotNull();
        assertThat(cacheLoader.load(binding)).isNotNull();
    }

    @Test
    void test_load_concurrentLoadsOfASingleKey() throws Exception {
        final int threadCount = 8;
        final var key = new CodeSystem();
        final var failures = runConcurrently(threadCount, new Object[] { key }, (loader, currentKey) -> {
            final var accessor = loader.load(currentKey);
            assertThat(accessor).isInstanceOf(CodeSystemAccessorR4.class);
            assertThat(hasFieldReferenceTo(accessor, key)).isTrue();
        });
        assertThat(failures).as("no concurrent failures").isEmpty();
    }

    @Test
    void test_load_concurrentHeterogeneousKeysDoNotLeakState() throws Exception {
        final int threadCount = 8;
        final Object[] keys = { createProperty(), new ElementDefinition(), new CanonicalType("http://example.com/fhir/ValueSet/example"), new StringType("x"), new Extension(), new UriType("http://example.com/fhir"), new MyBackbone(), Mockito.mock(Base.class) };
        final Class<?>[] expectedAccessors = { PropertyAccessorR4.class, null, CanonicalTypeAccessorR4.class, PrimitiveTypeAccessorR4.class, ExtensionAccessorR4.class, UriTypeAccessorR4.class, BackboneElementAccessorR4.class, BaseAccessorR4.class };
        final var failures = runConcurrently(threadCount, keys, (loader, currentKey) -> {
            final int index = indexOf(keys, currentKey);
            final var accessor = loader.load(currentKey);
            assertThat(accessor).isNotNull();
            if (expectedAccessors[index] != null) {
                assertThat(accessor).isInstanceOf(expectedAccessors[index]);
            }
        });
        assertThat(failures).as("no cross talk between the threads").isEmpty();
    }

    @Test
    void test_load_concurrentMixedSupportedAndUnsupportedKeys() throws Exception {
        final int threadCount = 8;
        final Object[] keys = new Object[threadCount];
        for (int i = 0; i < threadCount; i++) {
            keys[i] = i % 2 == 0 ? new CodeSystem() : Long.valueOf(i);
        }
        final var failures = runConcurrently(threadCount, keys, (loader, currentKey) -> {
            if (currentKey instanceof CodeSystem) {
                assertThat(loader.load(currentKey)).isInstanceOf(CodeSystemAccessorR4.class);
            } else {
                assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> loader.load(currentKey));
            }
        });
        assertThat(failures).as("only the unsupported keys failed").isEmpty();
        // the loader stays usable throughout
        assertThat(cacheLoader.load(new ValueSet())).isInstanceOf(ValueSetAccessorR4.class);
    }

    @Test
    void test_accessorsReferenceTheOwningCacheInstance() throws Exception {
        final var accessor = cacheLoader.load(new CodeSystem());
        assertThat(hasFieldReferenceTo(accessor, cache)).as("the anonymous loader closes over 'this' of the creating cache").isTrue();
    }

    @Test
    void test_twoCacheInstancesDoNotShareState() throws Exception {
        final var otherCache = new AccessorCacheR4();
        final var otherLoader = otherCache.provideCacheLoader();
        final var key = new CodeSystem();
        final var accessorOfCache = cacheLoader.load(key);
        final var accessorOfOtherCache = otherLoader.load(key);
        assertThat(accessorOfCache).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(accessorOfOtherCache).isInstanceOf(CodeSystemAccessorR4.class);
        assertThat(accessorOfCache).isNotSameAs(accessorOfOtherCache);
        assertThat(hasFieldReferenceTo(accessorOfCache, cache)).isTrue();
        assertThat(hasFieldReferenceTo(accessorOfOtherCache, otherCache)).isTrue();
        assertThat(hasFieldReferenceTo(accessorOfCache, otherCache)).isFalse();
        assertThat(hasFieldReferenceTo(accessorOfOtherCache, cache)).isFalse();
    }

    /**
     * The default implementation of {@code load} is used for every key - there is no fallback value
     * which could mask the default branch of the switch expression.
     */
    @Test
    void test_unsupportedKeysNeverProduceAFallbackValue() {
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load("unsupported"));
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(null));
    }
}