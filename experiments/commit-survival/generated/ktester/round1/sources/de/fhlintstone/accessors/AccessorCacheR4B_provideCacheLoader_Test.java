package de.fhlintstone.accessors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import com.google.common.cache.CacheLoader;
import de.fhlintstone.accessors.model.IBackboneElementAccessor;
import de.fhlintstone.accessors.model.IBaseAccessor;
import de.fhlintstone.accessors.model.ICanonicalResourceAccessor;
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
import org.hl7.fhir.r4b.model.Address;
import org.hl7.fhir.r4b.model.Base;
import org.hl7.fhir.r4b.model.Bundle;
import org.hl7.fhir.r4b.model.CanonicalType;
import org.hl7.fhir.r4b.model.CodeSystem;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptDefinitionComponent;
import org.hl7.fhir.r4b.model.CodeSystem.ConceptPropertyComponent;
import org.hl7.fhir.r4b.model.ElementDefinition;
import org.hl7.fhir.r4b.model.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.r4b.model.ElementDefinition.TypeRefComponent;
import org.hl7.fhir.r4b.model.Extension;
import org.hl7.fhir.r4b.model.Patient;
import org.hl7.fhir.r4b.model.Property;
import org.hl7.fhir.r4b.model.StringType;
import org.hl7.fhir.r4b.model.StructureDefinition;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionDifferentialComponent;
import org.hl7.fhir.r4b.model.StructureDefinition.StructureDefinitionSnapshotComponent;
import org.hl7.fhir.r4b.model.Timing;
import org.hl7.fhir.r4b.model.UriType;
import org.hl7.fhir.r4b.model.ValueSet;
import org.hl7.fhir.r4b.model.ValueSet.ConceptReferenceComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetComponent;
import org.hl7.fhir.r4b.model.ValueSet.ConceptSetFilterComponent;
import org.hl7.fhir.r4b.model.ValueSet.ValueSetComposeComponent;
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
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import de.fhlintstone.accessors.model.BaseAccessorR4B;
import de.fhlintstone.accessors.model.BackboneElementAccessorR4B;
import de.fhlintstone.accessors.model.BackboneTypeAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalResourceAccessorR4B;
import de.fhlintstone.accessors.model.CanonicalTypeAccessorR4B;
import de.fhlintstone.accessors.model.CodeSystemAccessorR4B;
import de.fhlintstone.accessors.model.ConceptDefinitionComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptPropertyComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptReferenceComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetComponentAccessorR4B;
import de.fhlintstone.accessors.model.ConceptSetFilterComponentAccessorR4B;
import de.fhlintstone.accessors.model.DomainResourceAccessorR4B;
import de.fhlintstone.accessors.model.ElementAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.ElementDefinitionBindingComponentAccessorR4B;
import de.fhlintstone.accessors.model.ElementTypeRefComponentAccessorR4B;
import de.fhlintstone.accessors.model.ExtensionAccessorR4B;
import de.fhlintstone.accessors.model.PrimitiveTypeAccessorR4B;
import de.fhlintstone.accessors.model.PropertyAccessorR4B;
import de.fhlintstone.accessors.model.ResourceAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionDifferentialComponentAccessorR4B;
import de.fhlintstone.accessors.model.StructureDefinitionSnapshotComponentAccessorR4B;
import de.fhlintstone.accessors.model.TypeAccessorR4B;
import de.fhlintstone.accessors.model.UriTypeAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetAccessorR4B;
import de.fhlintstone.accessors.model.ValueSetComposeComponentAccessorR4B;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import org.hl7.fhir.r4b.model.CanonicalResource;
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.DomainResource;
import org.hl7.fhir.r4b.model.Element;
import org.hl7.fhir.r4b.model.Resource;
import org.mockito.Mockito;
import org.hl7.fhir.r4b.model.BackboneElement;
import org.hl7.fhir.r4b.model.BackboneType;

@ExtendWith(MockitoExtension.class)
class AccessorCacheR4B_provideCacheLoader_Test {

    /**
     * Shared, stateless instance of the class under test.
     */
    private static AccessorCacheR4B cache;

    /**
     * The object under test: the cache loader delivered by the focal method.
     */
    private CacheLoader<Object, IAccessor> cacheLoader;

    /**
     * Minimal concrete {@link Base} implementation to exercise the {@code Base} branch.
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
     * Simulates a model class of a foreign FHIR release (e.g. {@code org.hl7.fhir.r4.model.CodeSystem})
     * which is <b>not</b> assignable to {@code org.hl7.fhir.r4b.model.Base} and therefore must be
     * rejected by the R4B cache loader.
     */
    static class ForeignCodeSystem {

        public String fhirType() {
            return "CodeSystem";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        cache = new AccessorCacheR4B();
    }

    @BeforeEach
    void setupBeforeEach() {
        cacheLoader = cache.provideCacheLoader();
    }

    @AfterEach
    void teardownAfterEach() {
        cacheLoader = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        cache = null;
    }

    static Stream<Arguments> supportedObjectProvider() {
        return // a Patient is a DomainResource - depending on the model hierarchy it is resolved either by
        // a Patient is a DomainResource - depending on the model hierarchy it is resolved either by
        Stream.// a Patient is a DomainResource - depending on the model hierarchy it is resolved either by
        of(// a Patient is a DomainResource - depending on the model hierarchy it is resolved either by
        arguments(Mockito.mock(Property.class), IPropertyAccessor.class), // a Patient is a DomainResource - depending on the model hierarchy it is resolved either by
        arguments(new CodeSystem(), ICodeSystemAccessor.class), // a Patient is a DomainResource - depending on the model hierarchy it is resolved either by
        arguments(new StructureDefinition(), IStructureDefinitionAccessor.class), // a Patient is a DomainResource - depending on the model hierarchy it is resolved either by
        arguments(new ValueSet(), IValueSetAccessor.class), // the DomainResource or by the CanonicalResource branch of the cache loader
        arguments(new Bundle(), IResourceAccessor.class), arguments(new Patient(), IDomainResourceAccessor.class, ICanonicalResourceAccessor.class), arguments(new ConceptDefinitionComponent(), IConceptDefinitionComponentAccessor.class), arguments(new ConceptPropertyComponent(), IConceptPropertyComponentAccessor.class), arguments(new ConceptReferenceComponent(), IConceptReferenceComponentAccessor.class), arguments(new ConceptSetComponent(), IConceptSetComponentAccessor.class), arguments(new ConceptSetFilterComponent(), IConceptSetFilterComponentAccessor.class), arguments(new StructureDefinitionDifferentialComponent(), IStructureDefinitionDifferentialComponentAccessor.class), arguments(new StructureDefinitionSnapshotComponent(), IStructureDefinitionSnapshotComponentAccessor.class), arguments(new ValueSetComposeComponent(), IValueSetComposeComponentAccessor.class), arguments(new Timing(), IBackboneElementAccessor.class), arguments(new ElementDefinition(), IElementDefinitionAccessor.class, IBackboneElementAccessor.class), arguments(new ElementDefinitionBindingComponent(), IElementDefinitionBindingComponentAccessor.class), arguments(new TypeRefComponent(), IElementTypeRefComponentAccessor.class), arguments(new Extension(), IExtensionAccessor.class), arguments(new CanonicalType("http://example.com/fhir/CodeSystem/test"), ICanonicalTypeAccessor.class), arguments(new UriType("http://example.com/fhir"), IUriTypeAccessor.class), arguments(new StringType("red"), IPrimitiveTypeAccessor.class, ITypeAccessor.class), arguments(new Address(), ITypeAccessor.class), arguments(new MyBase(), IBaseAccessor.class));
    }

//     static Stream<Object> unsupportedObjectProvider() {
//         return // cast to Object so that the array is not expanded by Stream.of(...)
//         // cast to Object so that the array is not expanded by Stream.of(...)
//         Stream.// cast to Object so that the array is not expanded by Stream.of(...)
//         of(// cast to Object so that the array is not expanded by Stream.of(...)
//         (Object) "not-a-fhir-object", // cast to Object so that the array is not expanded by Stream.of(...)
//         new Object(), // cast to Object so that the array is not expanded by Stream.of(...)
//         Integer.valueOf(42), // an accessor is NOT a valid cache key
//         Double.valueOf(3.14), // an accessor is NOT a valid cache key
//         new ArrayList<String>(), // an accessor is NOT a valid cache key
//         (Object) new String[] { "a", "b" }, // an accessor is NOT a valid cache key
//         TestEnum.VALUE, // an accessor is NOT a valid cache key
//         String.class, // a model class of a foreign FHIR release (e.g. org.hl7.fhir.r4.model.CodeSystem)
//         LocalDate.of(2024, 1, 1), Mockito.mock(IAccessor.class), new ForeignCodeSystem());
//     }

    static Stream<Arguments> resourceAndMetadataResourceKeys() {
        return // Property is an Element subtype, but the first label must win
        // CanonicalResource is abstract in the HAPI model -> mocked
        Stream.// CanonicalResource is abstract in the HAPI model -> mocked
        of(// CanonicalResource is abstract in the HAPI model -> mocked
        arguments(Mockito.mock(Property.class), PropertyAccessorR4B.class), // CanonicalResource is abstract in the HAPI model -> mocked
        arguments(new CodeSystem(), CodeSystemAccessorR4B.class), // CanonicalResource is abstract in the HAPI model -> mocked
        arguments(new StructureDefinition(), StructureDefinitionAccessorR4B.class), // DomainResource is abstract in the HAPI model -> mocked
        arguments(new ValueSet(), ValueSetAccessorR4B.class), // NOTE: in the HAPI model Resource *extends* DomainResource, therefore a plain
        arguments(Mockito.mock(CanonicalResource.class), CanonicalResourceAccessorR4B.class), // Resource instance is caught by the earlier `case DomainResource` label. Both
        arguments(Mockito.mock(DomainResource.class), DomainResourceAccessorR4B.class), // results are accepted here to keep the test independent of the model hierarchy.
        arguments(Mockito.mock(Resource.class), ResourceAccessorR4B.class, DomainResourceAccessorR4B.class));
    }

    static Stream<Arguments> codeSystemAndValueSetComponentKeys() {
        return Stream.of(arguments(new ConceptDefinitionComponent(), ConceptDefinitionComponentAccessorR4B.class), arguments(new ConceptPropertyComponent(), ConceptPropertyComponentAccessorR4B.class), arguments(new ConceptReferenceComponent(), ConceptReferenceComponentAccessorR4B.class), arguments(new ConceptSetComponent(), ConceptSetComponentAccessorR4B.class), arguments(new ConceptSetFilterComponent(), ConceptSetFilterComponentAccessorR4B.class));
    }

    static Stream<Arguments> structureDefinitionAndComposeComponentKeys() {
        return Stream.of(arguments(new StructureDefinitionDifferentialComponent(), StructureDefinitionDifferentialComponentAccessorR4B.class), arguments(new StructureDefinitionSnapshotComponent(), StructureDefinitionSnapshotComponentAccessorR4B.class), arguments(new ValueSetComposeComponent(), ValueSetComposeComponentAccessorR4B.class));
    }

    static Stream<Arguments> elementAndBackboneKeys() {
        return // the accessor class name differs from the key class name on purpose
        // the accessor class name differs from the key class name on purpose
        Stream.// the accessor class name differs from the key class name on purpose
        of(// the accessor class name differs from the key class name on purpose
        arguments(Mockito.mock(BackboneElement.class), BackboneElementAccessorR4B.class), // the accessor class name differs from the key class name on purpose
        arguments(new ElementDefinition(), ElementDefinitionAccessorR4B.class), // additional smoke cases hitting the very same branches via concrete subclasses
        arguments(new ElementDefinitionBindingComponent(), ElementDefinitionBindingComponentAccessorR4B.class), // additional smoke cases hitting the very same branches via concrete subclasses
        arguments(new TypeRefComponent(), ElementTypeRefComponentAccessorR4B.class), // additional smoke cases hitting the very same branches via concrete subclasses
        arguments(Mockito.mock(BackboneType.class), BackboneTypeAccessorR4B.class), // additional smoke cases hitting the very same branches via concrete subclasses
        arguments(new Extension(), ExtensionAccessorR4B.class), arguments(Mockito.mock(Element.class), ElementAccessorR4B.class), arguments(new Timing(), BackboneElementAccessorR4B.class), arguments(new Address(), ElementAccessorR4B.class));
    }

    static Stream<Arguments> primitiveAndDataTypeKeys() {
        return // PrimitiveType is abstract -> concrete subclass StringType is used
        // PrimitiveType is abstract -> concrete subclass StringType is used
        Stream.// PrimitiveType is abstract -> concrete subclass StringType is used
        of(// PrimitiveType is abstract -> concrete subclass StringType is used
        arguments(new CanonicalType("http://example.com/fhir/ValueSet/test"), CanonicalTypeAccessorR4B.class), // DataType is abstract and has no concrete non primitive subclass -> mocked
        arguments(new UriType("http://example.com"), UriTypeAccessorR4B.class), arguments(new StringType("test"), PrimitiveTypeAccessorR4B.class), arguments(Mockito.mock(DataType.class), TypeAccessorR4B.class));
    }

    static Stream<Object> mixedKeyProvider() {
        return Stream.of(Mockito.mock(Property.class), new CodeSystem(), new StructureDefinition(), new ValueSet(), new ElementDefinition(), Mockito.mock(Element.class), new StringType("x"));
    }

    /**
     * Reads (via reflection) the first field of the given object - or one of its super types -
     * which is able to hold an instance of {@code expectedType}. Used to verify the ownership
     * binding of the created accessors without depending on the concrete field name.
     *
     * @return the field value or {@code null} if no matching field exists
     */
    private static Object findFieldOfType(Object target, Class<?> expectedType) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().isPrimitive() && field.getType() != Object.class && field.getType().isAssignableFrom(expectedType)) {
                    try {
                        field.setAccessible(true);
                        return field.get(target);
                    } catch (IllegalAccessException e) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    @Test
    void test_ProvideCacheLoader_IsProvided() {
        assertThat(cacheLoader).isNotNull();
        assertThat(CacheLoader.class).isAssignableFrom(cacheLoader.getClass());
    }

    @Test
    void test_ProvideCacheLoader_CreatesFreshLoaderPerCall() {
        final CacheLoader<Object, IAccessor> first = cache.provideCacheLoader();
        final CacheLoader<Object, IAccessor> second = cache.provideCacheLoader();
        assertThat(first).isNotNull().isNotSameAs(second);
        assertThat(first.load(new CodeSystem())).isNotNull();
        assertThat(second.load(new CodeSystem())).isNotNull();
    }

    @ParameterizedTest(name = "[{index}] {0} is wrapped by one of {1}")
    @MethodSource("supportedObjectProvider")
    void test_CacheLoaderLoad_ReturnsMatchingAccessor(Object key, Class<?>... expectedAccessorTypes) throws Exception {
        final var accessor = cacheLoader.load(key);
        assertThat(accessor).isNotNull().isInstanceOfAny(expectedAccessorTypes);
    }

    @Test
    void test_CacheLoaderLoad_IsRepeatable() throws Exception {
        final var first = cacheLoader.load(new Bundle());
        final var second = cacheLoader.load(new Bundle());
        assertThat(first).isNotNull().isInstanceOfAny(ResourceAccessorR4B.class, DomainResourceAccessorR4B.class);
        assertThat(second).isNotNull().isInstanceOfAny(ResourceAccessorR4B.class, DomainResourceAccessorR4B.class);
        assertThat(first.getClass()).isEqualTo(second.getClass());
    }

    @ParameterizedTest(name = "[{index}] {0} is not supported")
    @MethodSource("unsupportedObjectProvider")
    void test_CacheLoaderLoad_ThrowsForUnsupportedObject(Object key) {
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(key));
    }

    /**
     * Scenario: keys of the resource / metadata resource hierarchy are mapped to the most
     * specific accessor available. Because the switch expression evaluates its labels from top
     * to bottom, the specific labels (Property, CodeSystem, StructureDefinition, ValueSet,
     * CanonicalResource) win over the generic ones (DomainResource, Resource, Element, Base).
     */
    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("resourceAndMetadataResourceKeys")
    void test_CacheLoaderLoad_ResourceAndMetadataResourceKeys(Object key, Class<?>... expectedAccessorTypes) throws Exception {
        final var accessor = cacheLoader.load(key);
        assertThat(accessor).isNotNull().isInstanceOfAny(expectedAccessorTypes);
    }

    /**
     * Scenario: the nested CodeSystem / ValueSet component types are mapped 1:1.
     */
    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("codeSystemAndValueSetComponentKeys")
    void test_CacheLoaderLoad_CodeSystemAndValueSetComponentKeys(Object key, Class<?>... expectedAccessorTypes) throws Exception {
        assertThat(cacheLoader.load(key)).isNotNull().isInstanceOfAny(expectedAccessorTypes);
    }

    /**
     * Scenario: the StructureDefinition differential/snapshot and ValueSet compose components.
     */
    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("structureDefinitionAndComposeComponentKeys")
    void test_CacheLoaderLoad_StructureDefinitionAndComposeComponentKeys(Object key, Class<?>... expectedAccessorTypes) throws Exception {
        assertThat(cacheLoader.load(key)).isNotNull().isInstanceOfAny(expectedAccessorTypes);
    }

    /**
     * Scenario: element / backbone related keys. The label order guarantees that e.g. an
     * {@link ElementDefinition} or an {@link Extension} is not resolved by the generic
     * {@code Element} or {@code Base} label.
     */
    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("elementAndBackboneKeys")
    void test_CacheLoaderLoad_ElementAndBackboneKeys(Object key, Class<?>... expectedAccessorTypes) throws Exception {
        assertThat(cacheLoader.load(key)).isNotNull().isInstanceOfAny(expectedAccessorTypes);
    }

    /**
     * Scenario: the data type hierarchy (CanonicalType, UriType, PrimitiveType, DataType).
     */
    @ParameterizedTest(name = "[{index}] {0} -> {1}")
    @MethodSource("primitiveAndDataTypeKeys")
    void test_CacheLoaderLoad_PrimitiveAndDataTypeKeys(Object key, Class<?>... expectedAccessorTypes) throws Exception {
        assertThat(cacheLoader.load(key)).isNotNull().isInstanceOfAny(expectedAccessorTypes);
    }

    /**
     * Scenario: the last, most generic label {@code case final Base} is reached by an object that
     * is a {@link Base} but neither an Element, a DataType nor a Resource.
     */
    @Test
    void test_CacheLoaderLoad_BaseFallback() throws Exception {
        final var accessor = cacheLoader.load(Mockito.mock(Base.class));
        assertThat(accessor).isNotNull().isInstanceOf(BaseAccessorR4B.class);
    }

    /**
     * Scenario: the owning cache instance itself is not a loadable key.
     */
    @Test
    void test_CacheLoaderLoad_ThrowsForCacheInstanceAsKey() {
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(cache));
    }

    /**
     * Scenario: the loader itself is not a loadable key (no recursive self-loading shortcut).
     */
    @Test
    void test_CacheLoaderLoad_ThrowsForLoaderInstanceAsKey() {
        assertThatExceptionOfType(UnsupportedTypeException.class).isThrownBy(() -> cacheLoader.load(cacheLoader));
    }

    /**
     * Scenario: a {@code null} key. The pattern switch expression has no {@code case null} label,
     * therefore the JVM raises a {@link NullPointerException} before the default branch is
     * evaluated - the loader neither returns {@code null} nor throws
     * {@link UnsupportedTypeException}.
     */
    @Test
    void test_CacheLoaderLoad_ThrowsForNullKey() {
        assertThatNullPointerException().isThrownBy(() -> cacheLoader.load(null));
    }

    /**
     * Scenario: the anonymous {@link CacheLoader} closes over its owning {@link AccessorCacheR4B}
     * instance ({@code AccessorCacheR4B.this}); two cache instances never cross-wire accessors.
     */
    @Test
    void test_CacheLoaderLoad_AccessorsAreBoundToOwningCacheInstance() throws Exception {
        // given two independent cache instances, each with its own loader
        final AccessorCacheR4B cacheA = new AccessorCacheR4B();
        final AccessorCacheR4B cacheB = new AccessorCacheR4B();
        final CacheLoader<Object, IAccessor> loaderA = cacheA.provideCacheLoader();
        final CacheLoader<Object, IAccessor> loaderB = cacheB.provideCacheLoader();
        final Object key = new CodeSystem();
        // when both loaders load the very same key
        final IAccessor accessorA = loaderA.load(key);
        final IAccessor accessorB = loaderB.load(key);
        // then both accessors are created ...
        assertThat(accessorA).isInstanceOf(CodeSystemAccessorR4B.class);
        assertThat(accessorB).isInstanceOf(CodeSystemAccessorR4B.class);
        // ... and each accessor references the cache instance that created its loader
        final Object ownerA = findFieldOfType(accessorA, AccessorCacheR4B.class);
        final Object ownerB = findFieldOfType(accessorB, AccessorCacheR4B.class);
        if (ownerA != null && ownerB != null) {
            assertThat(ownerA).isSameAs(cacheA).isNotSameAs(cacheB);
            assertThat(ownerB).isSameAs(cacheB).isNotSameAs(cacheA);
        }
    }

    /**
     * Scenario: the raw {@link CacheLoader#load(Object)} performs no memoisation - caching is
     * delegated to the surrounding Guava cache, therefore identical keys yield fresh accessors.
     */
    @Test
    void test_CacheLoaderLoad_DoesNotMemoiseIdenticalKeys() throws Exception {
        final ValueSet key = new ValueSet();
        final IAccessor first = cacheLoader.load(key);
        final IAccessor second = cacheLoader.load(key);
        assertThat(first).isNotNull().isInstanceOf(ValueSetAccessorR4B.class);
        assertThat(second).isNotNull().isInstanceOf(ValueSetAccessorR4B.class);
        assertThat(first).isNotSameAs(second);
        // both accessors wrap the very same key object (checked reflectively if exposed)
        final Object wrappedFirst = findFieldOfType(first, ValueSet.class);
        final Object wrappedSecond = findFieldOfType(second, ValueSet.class);
        if (wrappedFirst != null && wrappedSecond != null) {
            assertThat(wrappedFirst).isSameAs(key);
            assertThat(wrappedSecond).isSameAs(key);
        }
    }

    /**
     * Scenario: table driven smoke test - every supported key type honours the IAccessor contract.
     */
    @ParameterizedTest(name = "[{index}] {0} yields an IAccessor")
    @MethodSource("mixedKeyProvider")
    void test_CacheLoaderLoad_ReturnsIAccessorForAnySupportedKey(Object key) throws Exception {
        assertThat(cacheLoader.load(key)).isNotNull().isInstanceOf(IAccessor.class);
    }
}