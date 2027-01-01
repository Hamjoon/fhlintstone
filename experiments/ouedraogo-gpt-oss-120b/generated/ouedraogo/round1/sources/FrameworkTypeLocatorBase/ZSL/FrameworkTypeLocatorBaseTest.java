package de.fhlintstone.accessors.implementations;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.FrameworkTypeLocatorBase;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FrameworkTypeLocatorBaseTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of library interfaces used only for testing
     *  ---------------------------------------------------------------------*/

    // Stub for BaseRuntimeElementDefinition (real class lives in the library)
    private static class StubBaseRuntimeElementDefinition implements de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<Object> {
        private final Class<?> implClass;

        StubBaseRuntimeElementDefinition(Class<?> implClass) {
            this.implClass = implClass;
        }

        @Override
        public Class<?> getImplementingClass() {
            return implClass;
        }
    }

    // Stub for RuntimeResourceDefinition (real class lives in the library)
    private static class StubRuntimeResourceDefinition implements de.fhlintstone.accessors.model.RuntimeResourceDefinition {
        private final Class<?> implClass;

        StubRuntimeResourceDefinition(Class<?> implClass) {
            this.implClass = implClass;
        }

        @Override
        public Class<?> getImplementingClass() {
            return implClass;
        }
    }

    // Very small stub IContextProvider that can be configured with element / resource mappings
    private static class StubContextProvider implements IContextProvider {
        private final Map<String, Class<?>> elementMap = new HashMap<>();
        private final Map<String, Class<?>> resourceMap = new HashMap<>();

        void addElementDefinition(String name, Class<?> implClass) {
            elementMap.put(name, implClass);
        }

        void addResourceDefinition(String name, Class<?> implClass) {
            resourceMap.put(name, implClass);
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.FhirVersionEnum> getFhirVersion() {
            return Optional.empty();
        }

        @Override
        public void setFhirVersion(de.fhlintstone.accessors.model.FhirVersionEnum fhirVersion) {
            // no‑op for tests
        }

        @Override
        public de.fhlintstone.accessors.model.IParser newJsonParser() {
            return null;
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) {
            Class<?> c = elementMap.get(theElementName);
            return c == null ? Optional.empty() : Optional.of(new StubBaseRuntimeElementDefinition(c));
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhlintstone.accessors.model.IBase> theElementType) {
            return Optional.empty();
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
            Class<?> c = resourceMap.get(theResourceName);
            return c == null ? Optional.empty() : Optional.of(new StubRuntimeResourceDefinition(c));
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(de.fhlintstone.accessors.model.IBaseResource theResource) {
            return Optional.empty();
        }
    }

    // Minimal ICanonicalTypeAccessor – only getValue() is needed
    private static class StubCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final String value;

        StubCanonicalTypeAccessor(String value) {
            this.value = value;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(value);
        }
    }

    // Minimal IElementTypeRefComponentAccessor – code and profile list
    private static class StubElementTypeRefComponentAccessor implements IElementTypeRefComponentAccessor {
        private final String code; // may be null
        private final List<ICanonicalTypeAccessor> profile;

        StubElementTypeRefComponentAccessor(String code, List<String> profileValues) {
            this.code = code;
            List<ICanonicalTypeAccessor> list = new ArrayList<>();
            for (String v : profileValues) {
                list.add(new StubCanonicalTypeAccessor(v));
            }
            this.profile = list;
        }

        @Override
        public Optional<String> getCode() {
            return Optional.ofNullable(code);
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return ImmutableList.copyOf(profile);
        }

        // methods from IElementAccessor (super‑interface) – not used in the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
    }

    // Minimal IElementDefinitionAccessor – id and type list
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final String id;
        private final List<IElementTypeRefComponentAccessor> types;

        StubElementDefinitionAccessor(String id, List<IElementTypeRefComponentAccessor> types) {
            this.id = id;
            this.types = types;
        }

        @Override
        public Optional<String> getId() {
            return Optional.ofNullable(id);
        }

        @Override
        public ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return ImmutableList.copyOf(types);
        }

        // The remaining methods are irrelevant for the tests – return empty / default
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
    }

    /** -----------------------------------------------------------------------
     *  Concrete implementation of the abstract base class – only getWiredImplementation
     *  ---------------------------------------------------------------------*/
    private static class TestFrameworkLocator extends FrameworkTypeLocatorBase {
        private final Map<String, TypeName> wiredMap = new HashMap<>();

        TestFrameworkLocator(IContextProvider cp) {
            super(cp);
        }

        void addWired(String uriString, TypeName typeName) {
            wiredMap.put(uriString, typeName);
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(String resourceURI) {
            return Optional.ofNullable(wiredMap.get(resourceURI));
        }

        // The following methods are part of IFrameworkTypeLocator but not needed for these tests.
        @Override public TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { return null; }
        @Override public TypeName getConfigurationType() { return null; }
        @Override public TypeName getBackboneElementType() { return null; }
        @Override public TypeName getExtensionType() { return null; }
        @Override public TypeName getBaseType() { return null; }
        @Override public TypeName getGenericType() { return null; }
        @Override public TypeName getCodingType() { return null; }
        @Override public TypeName getPropertyType() { return null; }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** -----------------------------------------------------------------------
     *  Tests for determineType()
     *  ---------------------------------------------------------------------*/

    @Test
    public void testDetermineType_WiredImplementation() {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);
        locator.addWired("custom:mytype", ClassName.get(Integer.class));

        Optional<TypeName> result = locator.determineType(URI.create("custom:mytype"));
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(Integer.class), result.get());
    }

    @Test
    public void testDetermineType_ElementDefinitionFallback() {
        StubContextProvider cp = new StubContextProvider();
        cp.addElementDefinition("MyElement", String.class); // element definition exists
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyElement"));
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(String.class), result.get());
    }

    @Test
    public void testDetermineType_ResourceDefinitionFallback() {
        StubContextProvider cp = new StubContextProvider();
        cp.addResourceDefinition("MyResource", Double.class); // resource definition exists
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyResource"));
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(Double.class), result.get());
    }

    @Test
    public void testDetermineType_NoMatchReturnsEmpty() {
        StubContextProvider cp = new StubContextProvider(); // no mappings
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        Optional<TypeName> result = locator.determineType(
                URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Unknown"));
        assertFalse(result.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Tests for the absolute‑reference helpers
     *  ---------------------------------------------------------------------*/

    @Test
    public void testMakeAbsoluteStructureDefinitionReference_AlreadyAbsolute() throws URISyntaxException {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        URI absolute = new URI("http://example.com/StructureDefinition/Foo");
        URI result = locator.makeAbsoluteStructureDefinitionReference(absolute.toString());
        assertEquals(absolute, result);
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReference_Relative() throws URISyntaxException {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        URI result = locator.makeAbsoluteStructureDefinitionReference("Bar");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Bar"), result);
    }

    @Test
    public void testMakeAbsoluteValueSetReference_AlreadyAbsolute() throws URISyntaxException {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        URI absolute = new URI("http://example.com/ValueSet/VS");
        URI result = locator.makeAbsoluteValueSetReference(absolute.toString());
        assertEquals(absolute, result);
    }

    @Test
    public void testMakeAbsoluteValueSetReference_Relative() throws URISyntaxException {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        URI result = locator.makeAbsoluteValueSetReference("MyVS");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "MyVS"), result);
    }

    /** -----------------------------------------------------------------------
     *  Tests for determineModelTypes()
     *  ---------------------------------------------------------------------*/

    @Test
    public void testDetermineModelTypes_ElementHasNoTypes_ReturnsEmpty() throws Exception {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elem1", Collections.emptyList());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testDetermineModelTypes_ProfilePreferredMapper() throws Exception {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        // Element with a single type that has a profile but no code
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                null,
                Arrays.asList("MyProfile"));
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elem2",
                Collections.singletonList(type));

        // Preferred mapper returns a type for the absolute profile URI
        Function<URI, Optional<TypeName>> prefMapper = uri -> {
            if (uri.toString().equals(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyProfile")) {
                return Optional.of(ClassName.get(Long.class));
            }
            return Optional.empty();
        };

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertThat(result, hasSize(1));
        IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("MyProfile"), mapped.getProfile());
        assertEquals(Optional.of(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyProfile")),
                mapped.getProfileURI());
        assertEquals(Optional.empty(), mapped.getPreferredType().map(TypeName::toString)); // we test presence later
        assertTrue(mapped.getPreferredType().isPresent());
        assertEquals(ClassName.get(Long.class), mapped.getPreferredType().get());
        assertEquals(Optional.empty(), mapped.getFrameworkType());
    }

    @Test
    public void testDetermineModelTypes_ProfileFrameworkFallback() throws Exception {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        // Profile that is not handled by the preferred mapper
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                null,
                Arrays.asList("OtherProfile"));
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elem3",
                Collections.singletonList(type));

        // Wire the framework type for the absolute profile URI
        locator.addWired(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "OtherProfile",
                ClassName.get(Float.class));

        // Preferred mapper never returns a type
        Function<URI, Optional<TypeName>> prefMapper = uri -> Optional.empty();

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertThat(result, hasSize(1));
        IMappedType mapped = result.iterator().next();

        assertEquals(Optional.of("OtherProfile"), mapped.getProfile());
        assertEquals(Optional.of(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "OtherProfile")),
                mapped.getProfileURI());
        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(ClassName.get(Float.class), mapped.getFrameworkType().get());
        assertEquals(Optional.empty(), mapped.getPreferredType());
    }

    @Test
    public void testDetermineModelTypes_TypeCodePreferredMapper() throws Exception {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        // Type with a code but no profile
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                "MyCode",
                Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elem4",
                Collections.singletonList(type));

        Function<URI, Optional<TypeName>> prefMapper = uri -> {
            if (uri.toString().equals(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyCode")) {
                return Optional.of(ClassName.get(Short.class));
            }
            return Optional.empty();
        };

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertThat(result, hasSize(1));
        IMappedType mapped = result.iterator().next();

        assertEquals(Optional.of("MyCode"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyCode")),
                mapped.getTypeCodeURI());
        assertTrue(mapped.getPreferredType().isPresent());
        assertEquals(ClassName.get(Short.class), mapped.getPreferredType().get());
        assertEquals(Optional.empty(), mapped.getFrameworkType());
    }

    @Test
    public void testDetermineModelTypes_TypeCodeFrameworkFallback() throws Exception {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        // Type with a code but no profile
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                "AnotherCode",
                Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elem5",
                Collections.singletonList(type));

        // Wire a framework type for the absolute code URI
        locator.addWired(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "AnotherCode",
                ClassName.get(Byte.class));

        // Preferred mapper returns empty
        Function<URI, Optional<TypeName>> prefMapper = uri -> Optional.empty();

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertThat(result, hasSize(1));
        IMappedType mapped = result.iterator().next();

        assertEquals(Optional.of("AnotherCode"), mapped.getTypeCode());
        assertEquals(Optional.of(URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "AnotherCode")),
                mapped.getTypeCodeURI());
        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(ClassName.get(Byte.class), mapped.getFrameworkType().get());
        assertEquals(Optional.empty(), mapped.getPreferredType());
    }

    @Test(expected = TypeLocatorException.class)
    public void testDetermineModelTypes_InvalidProfileUriThrowsException() throws Exception {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        // Profile value that is not a valid URI
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                null,
                Arrays.asList("://bad"));
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elemBad",
                Collections.singletonList(type));

        locator.determineModelTypes(element);
    }

    @Test(expected = TypeLocatorException.class)
    public void testDetermineModelTypes_InvalidTypeCodeUriThrowsException() throws Exception {
        StubContextProvider cp = new StubContextProvider();
        TestFrameworkLocator locator = new TestFrameworkLocator(cp);

        // Invalid type code
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                "://badcode",
                Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elemBad2",
                Collections.singletonList(type));

        locator.determineModelTypes(element);
    }
}
