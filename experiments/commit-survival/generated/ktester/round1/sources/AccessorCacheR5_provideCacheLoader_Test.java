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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.List;
import java.util.stream.Stream;
import org.hl7.fhir.r5.model.Address;
import org.hl7.fhir.r5.model.Base;
import org.hl7.fhir.r5.model.Bundle;
import org.hl7.fhir.r5.model.CanonicalType;
import org.hl7.fhir.r5.model.CodeSystem;
import org.hl7.fhir.r5.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r5.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.ElementDefinition;
import org.hl7.fhir.r5.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r5.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r5.model.Extension;
import org.hl7.fhir.r5.model.HumanName;
import org.hl7.fhir.r5.model.Identifier;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.r5.model.Period;
import org.hl7.fhir.r5.model.Property;
import org.hl7.fhir.r5.model.Quantity;
import org.hl7.fhir.r5.model.Questionnaire;
import org.hl7.fhir.r5.model.Reference;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.model.BaseAccessorR5;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR5;
import de.fhlintstone.accessors.model.CodeSystemAccessorR5;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR5;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR5;
import de.fhlintstone.accessors.model.DomainResourceAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR5;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR5;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR5;
import de.fhlintstone.accessors.model.ExtensionAccessorR5;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR5;
import de.fhlintstone.accessors.model.PropertyAccessorR5;
import de.fhlintstone.accessors.model.ResourceAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR5;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR5;
import de.fhlintstone.accessors.model.UriTypeAccessorR5;
import de.fhlintstone.accessors.model.ValueSetAccessorR5;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR5;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import java.time.LocalDate;
import java.util.Date;
import org.hl7.fhir.r5.model.BackboneElement;
import org.hl7.fhir.r5.model.BackboneType;
import org.hl7.fhir.r5.model.CanonicalResource;
import org.hl7.fhir.r5.model.DataType;
import org.hl7.fhir.r5.model.DomainResource;
import org.hl7.fhir.r5.model.Element;
import org.hl7.fhir.r5.model.MetadataResource;
import org.hl7.fhir.r5.model.Resource;
import com.google.common.cache.CacheBuilder;
import de.fhlintstone.accessors.model.BackboneElementAccessorR5;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR5;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR5;
import de.fhlintstone.accessors.model.ElementAccessorR5;
import de.fhlintstone.accessors.model.MetadataResourceAccessorR5;
import de.fhlintstone.accessors.model.TypeAccessorR5;
import com.google.common.util.concurrent.UncheckedExecutionException;

@ExtendWith(MockitoExtension.class)
class AccessorCacheR5_provideCacheLoader_Test {

    /**
     * System under test (created fresh for every single test).
     */
    private AccessorCacheR5 underTest;

    /**
     * The cache loader delivered by the focal method.
     */
    private CacheLoader<Object, IAccessor> cacheLoader;

    /**
     * Minimal concrete {@link Base} implementation used to exercise the fallback branch.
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

        @Override
        public FhirPublication getFHIRPublicationVersion() {
            // not required for this test
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // given: a freshly created cache instance and the loader provided by the focal method
        underTest = new AccessorCacheR5();
        cacheLoader = underTest.provideCacheLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        // release the references so that no state leaks into the next test
        cacheLoader = null;
        underTest = null;
    }

    static Stream<Arguments> wrappableTypeProvider() {
        return Stream.of(arguments(PropertyAccessorR5.class, mock(Property.class)), arguments(CodeSystemAccessorR5.class, new CodeSystem()), arguments(StructureDefinitionAccessorR5.class, new StructureDefinition()), arguments(ValueSetAccessorR5.class, new ValueSet()), arguments(DomainResourceAccessorR5.class, new Patient()), arguments(ResourceAccessorR5.class, new Bundle()), arguments(ConceptDefinitionComponentAccessorR5.class, new ConceptDefinitionComponent()), arguments(ConceptPropertyComponentAccessorR5.class, new ConceptPropertyComponent()), arguments(ConceptReferenceComponentAccessorR5.class, new ConceptReferenceComponent()), arguments(ConceptSetComponentAccessorR5.class, new ConceptSetComponent()), arguments(ConceptSetFilterComponentAccessorR5.class, new ConceptSetFilterComponent()), arguments(StructureDefinitionDifferentialComponentAccessorR5.class, new StructureDefinitionDifferentialComponent()), arguments(StructureDefinitionSnapshotComponentAccessorR5.class, new StructureDefinitionSnapshotComponent()), arguments(ValueSetComposeComponentAccessorR5.class, new ValueSetComposeComponent()), arguments(ElementDefinitionAccessorR5.class, new ElementDefinition()), arguments(ElementDefinitionBindingComponentAccessorR5.class, new ElementDefinitionBindingComponent()), arguments(ElementTypeRefComponentAccessorR5.class, new TypeRefComponent()), arguments(ExtensionAccessorR5.class, new Extension()), arguments(CanonicalTypeAccessorR5.class, new CanonicalType()), arguments(UriTypeAccessorR5.class, new UriType()), arguments(PrimitiveTypeAccessorR5.class, new StringType("red")), arguments(BaseAccessorR5.class, new MyBase()));
    }

    static Stream<Arguments> additionalWrappableTypeProvider() {
        return Stream.of(arguments(new Questionnaire()), arguments(new Questionnaire.QuestionnaireItemComponent()), arguments(new Address()), arguments(new Coding()), arguments(new HumanName()), arguments(new Identifier()), arguments(new Period()), arguments(new Quantity()), arguments(new Reference()), arguments(new Timing()));
    }

    /**
     * Walks the whole cause chain of the given throwable and reports whether an
     * {@link UnsupportedTypeException} occurs anywhere inside it.
     *
     * @param throwable the throwable to inspect (may be {@code null})
     * @return {@code true} if the chain contains an {@link UnsupportedTypeException}
     */
    private static boolean hasUnsupportedTypeExceptionInCauseChain(final Throwable throwable) {
        var current = throwable;
        while (current != null) {
            if (current instanceof UnsupportedTypeException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    /**
     * Resource level FHIR types (Property, resources and resource super classes).
     */
    static Stream<Arguments> resourceLevelTypeProvider() {
        return Stream.of(arguments(PropertyAccessorR5.class, mock(Property.class)), arguments(CodeSystemAccessorR5.class, new CodeSystem()), arguments(StructureDefinitionAccessorR5.class, new StructureDefinition()), arguments(ValueSetAccessorR5.class, new ValueSet()), arguments(MetadataResourceAccessorR5.class, mock(MetadataResource.class)), arguments(CanonicalResourceAccessorR5.class, mock(CanonicalResource.class)), arguments(DomainResourceAccessorR5.class, mock(DomainResource.class)), arguments(ResourceAccessorR5.class, mock(Resource.class)));
    }

    /**
     * Component / backbone level FHIR types.
     */
    static Stream<Arguments> componentTypeProvider() {
        return // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        Stream.// precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        of(// precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(ConceptDefinitionComponentAccessorR5.class, mock(ConceptDefinitionComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(ConceptPropertyComponentAccessorR5.class, mock(ConceptPropertyComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(ConceptReferenceComponentAccessorR5.class, mock(ConceptReferenceComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(ConceptSetComponentAccessorR5.class, mock(ConceptSetComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(ConceptSetFilterComponentAccessorR5.class, mock(ConceptSetFilterComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(StructureDefinitionDifferentialComponentAccessorR5.class, mock(StructureDefinitionDifferentialComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(StructureDefinitionSnapshotComponentAccessorR5.class, mock(StructureDefinitionSnapshotComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(ValueSetComposeComponentAccessorR5.class, mock(ValueSetComposeComponent.class)), // precedence check: ElementDefinition is a BackboneElement/Element/Base as well,
        arguments(BackboneElementAccessorR5.class, mock(BackboneElement.class)), // but the more specific pattern label has to win
        arguments(ElementDefinitionAccessorR5.class, mock(ElementDefinition.class)), arguments(ElementDefinitionBindingComponentAccessorR5.class, mock(ElementDefinitionBindingComponent.class)), arguments(ElementTypeRefComponentAccessorR5.class, mock(TypeRefComponent.class)));
    }

    /**
     * Data types, primitive types and the generic Base fallback.
     */
    static Stream<Arguments> dataTypeAndFallbackTypeProvider() {
        return // CanonicalType extends UriType extends PrimitiveType<String>:
        Stream.// CanonicalType extends UriType extends PrimitiveType<String>:
        of(// CanonicalType extends UriType extends PrimitiveType<String>:
        arguments(BackboneTypeAccessorR5.class, mock(BackboneType.class)), // CanonicalType extends UriType extends PrimitiveType<String>:
        arguments(ExtensionAccessorR5.class, mock(Extension.class)), // the dedicated label has to win over the inherited ones
        arguments(CanonicalTypeAccessorR5.class, mock(CanonicalType.class)), arguments(UriTypeAccessorR5.class, mock(UriType.class)), arguments(PrimitiveTypeAccessorR5.class, mock(StringType.class)), arguments(TypeAccessorR5.class, mock(DataType.class)), arguments(ElementAccessorR5.class, mock(Element.class)), arguments(BaseAccessorR5.class, mock(Base.class)));
    }

    /**
     * Keys that match none of the type patterns of the switch expression.
     */
    static Stream<Arguments> unsupportedKeyTypeProvider() {
        return // container objects are rejected as a whole - the contained FHIR object is not
        Stream.// container objects are rejected as a whole - the contained FHIR object is not
        of(// container objects are rejected as a whole - the contained FHIR object is not
        arguments("http://hl7.org/fhir/CodeSystem/example"), // container objects are rejected as a whole - the contained FHIR object is not
        arguments(Integer.valueOf(42)), // container objects are rejected as a whole - the contained FHIR object is not
        arguments(new Object()), // container objects are rejected as a whole - the contained FHIR object is not
        arguments(mock(Runnable.class)), // container objects are rejected as a whole - the contained FHIR object is not
        arguments(LocalDate.now()), // container objects are rejected as a whole - the contained FHIR object is not
        arguments(new Date()), // unwrapped element-wise
        arguments(List.of(new CodeSystem())), arguments(AccessorCacheR5.class));
    }

    @Test
    @DisplayName("provideCacheLoader() delivers a non-null cache loader")
    void test_provideCacheLoader_returnsCacheLoader() {
        // when / then (the loader has already been requested in the given phase)
        assertNotNull(cacheLoader);
        assertThat(cacheLoader).isInstanceOf(CacheLoader.class);
        // the loader is implemented by an anonymous inner class of the class under test
        assertThat(cacheLoader.getClass().getEnclosingClass()).isEqualTo(AccessorCacheR5.class);
    }

    @Test
    @DisplayName("provideCacheLoader() delivers an independent loader on each invocation")
    void test_provideCacheLoader_isRepeatable() {
        // when
        final var secondLoader = underTest.provideCacheLoader();
        final var thirdLoader = underTest.provideCacheLoader();
        // then: repeated calls never fail and always produce a (new) cache loader,
        // i.e. the creation logic contains no state dependent branching
        assertThat(secondLoader).isNotNull().isNotSameAs(cacheLoader);
        assertThat(thirdLoader).isNotNull().isNotSameAs(cacheLoader);
        assertThat(thirdLoader).isNotSameAs(secondLoader);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("wrappableTypeProvider")
    @DisplayName("the delivered loader wraps a supported object into the expected accessor")
    void test_load_wrapsSupportedObject(final Class<? extends IAccessor> expectedAccessorClass, final Object key) throws Exception {
        // when
        final var accessor = cacheLoader.load(key);
        // then
        assertThat(accessor).isNotNull();
        assertThat(accessor).isInstanceOf(expectedAccessorClass);
        assertThat(accessor.getClass()).isEqualTo(expectedAccessorClass);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalWrappableTypeProvider")
    @DisplayName("the delivered loader wraps further supported object types")
    void test_load_wrapsFurtherSupportedObjects(final Object key) throws Exception {
        // when
        final var accessor = cacheLoader.load(key);
        // then
        assertThat(accessor).isNotNull().isInstanceOf(IAccessor.class);
    }

    @Test
    @DisplayName("the delivered loader rejects unsupported object types")
    void test_load_rejectsUnsupportedObjectType() {
        // given
        final var key = Integer.valueOf(42);
        // expect
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(key));
    }

    @Test
    @DisplayName("the delivered loader creates a new accessor for every request")
    void test_load_createsNewAccessorPerRequest() throws Exception {
        // given
        final var key = new CodeSystem();
        // when
        final var first = cacheLoader.load(key);
        final var second = cacheLoader.load(key);
        // then
        assertThat(first).isNotNull().isInstanceOf(CodeSystemAccessorR5.class);
        assertThat(second).isNotNull().isNotSameAs(first);
    }

    @Test
    @DisplayName("the delivered loader stays usable for arbitrary keys after a failed lookup")
    void test_load_isUsableAfterFailedLookup() throws Exception {
        // given
        final Object unsupportedKey = "unsupported-string";
        // expect: the very first lookup fails ...
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(unsupportedKey));
        // ... and the very same loader instance still works afterwards (no lasting side effects)
        final var accessor = cacheLoader.load(new CodeSystem());
        assertThat(accessor).isNotNull().isInstanceOf(CodeSystemAccessorR5.class);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("resourceLevelTypeProvider")
    @DisplayName("load() maps resource level FHIR types onto their dedicated accessor")
    void test_load_wrapsResourceLevelTypes(final Class<? extends IAccessor> expectedAccessorClass, final Object key) throws Exception {
        // when
        final var accessor = cacheLoader.load(key);
        // then
        assertThat(accessor).isNotNull();
        assertThat(accessor).isInstanceOf(expectedAccessorClass);
        assertThat(accessor.getClass()).isEqualTo(expectedAccessorClass);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("componentTypeProvider")
    @DisplayName("load() maps component / backbone level FHIR types onto their dedicated accessor")
    void test_load_wrapsComponentAndBackboneTypes(final Class<? extends IAccessor> expectedAccessorClass, final Object key) throws Exception {
        // when
        final var accessor = cacheLoader.load(key);
        // then
        assertThat(accessor).isNotNull();
        assertThat(accessor).isInstanceOf(expectedAccessorClass);
        assertThat(accessor.getClass()).isEqualTo(expectedAccessorClass);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("dataTypeAndFallbackTypeProvider")
    @DisplayName("load() maps data types, primitives and the generic fallbacks correctly")
    void test_load_wrapsDataTypesAndFallbacks(final Class<? extends IAccessor> expectedAccessorClass, final Object key) throws Exception {
        // when
        final var accessor = cacheLoader.load(key);
        // then
        assertThat(accessor).isNotNull();
        assertThat(accessor).isInstanceOf(expectedAccessorClass);
        assertThat(accessor.getClass()).isEqualTo(expectedAccessorClass);
    }

    @Test
    @DisplayName("load() never silently succeeds for a null key")
    void test_load_rejectsNullKey() {
        // given / when / then: a null key matches no type pattern and therefore reaches the
        // default branch. Depending on whether UnsupportedTypeException.forObjectType()
        // dereferences the key, either the expected exception or an NPE propagates - in both
        // variants no accessor is ever returned.
        assertThatThrownBy(() -> cacheLoader.load(null)).isInstanceOfAny(UnsupportedTypeException.class, NullPointerException.class);
    }

    @Test
    @DisplayName("using the loader inside a Guava LoadingCache wraps the UnsupportedTypeException")
    void test_guavaLoadingCache_get_wrapsUnsupportedTypeException() {
        // given
        final var cache = CacheBuilder.newBuilder().build(cacheLoader);
        // expect: the exception of the default branch is propagated (wrapped) by Guava
        assertThatExceptionOfType(UncheckedExecutionException.class).isThrownBy(() -> cache.get("not-a-fhir-object")).satisfies(throwable -> assertThat(hasUnsupportedTypeExceptionInCauseChain(throwable)).isTrue());
    }

    @Test
    @DisplayName("reload() delegates to load() and therefore rejects unsupported keys")
    void test_reload_delegatesToLoad() {
        // expect: the inherited CacheLoader.reload() forwards to load() and re-throws
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.reload("unsupported-key", null));
    }

    @Test
    @DisplayName("loadAll() aborts as soon as an unsupported key is encountered")
    void test_loadAll_abortsOnUnsupportedKey() {
        // given
        final List<Object> keys = List.of(new CodeSystem(), "unsupported-key");
        // when
        final Throwable thrown = catchThrowable(() -> cacheLoader.loadAll(keys));
        // then: bulk loading fails, caused by the UnsupportedTypeException of the default branch
        assertThat(thrown).isNotNull();
        assertThat(hasUnsupportedTypeExceptionInCauseChain(thrown)).isTrue();
    }

//     @Test
//     @DisplayName("getDefaultValue() returns null instead of throwing for unsupported keys")
//     void test_getDefaultValue_returnsNullForUnsupportedKey() {
//         // the inherited default value hook never raises the UnsupportedTypeException
//         assertThat(cacheLoader.getDefaultValue("unsupported-key")).isNull();
//     }

    @Test
    @DisplayName("loadAll() resolves every supported key (positive control)")
    void test_loadAll_resolvesSupportedKeys() throws Exception {
        // given
        final List<Object> keys = List.of(new CodeSystem(), new ValueSet());
        // when
        final var result = cacheLoader.loadAll(keys);
        // then: no exception, both keys are mapped onto their dedicated accessor
        assertThat(result).hasSize(2);
        assertThat(result.values()).anySatisfy(value -> assertThat(value).isInstanceOf(CodeSystemAccessorR5.class));
        assertThat(result.values()).anySatisfy(value -> assertThat(value).isInstanceOf(ValueSetAccessorR5.class));
    }
}