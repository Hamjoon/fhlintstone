package de.fhlintstone.accessors.implementations;

import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FrameworkTypeLocatorBaseTest {

    /* -----------------------------------------------------------------------
     * Helper / stub implementations
     * --------------------------------------------------------------------- */

    /** Very small stub of {@link IContextProvider}.  Only the methods required by the
     *  tests are implemented. */
    private static class StubContextProvider implements IContextProvider {
        private final Map<String, Class<?>> elementMap = new HashMap<>();
        private final Map<String, Class<?>> resourceMap = new HashMap<>();

        void registerElement(String name, Class<?> impl) {
            elementMap.put(name, impl);
        }

        void registerResource(String name, Class<?> impl) {
            resourceMap.put(name, impl);
        }

        @Override public Optional<de.fhlintstone.accessors.model.FhirVersionEnum> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(de.fhlintstone.accessors.model.FhirVersionEnum fhirVersion) {}
        @Override public de.fhlintstone.accessors.model.IParser newJsonParser() { return null; }

        @Override
        public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) {
            Class<?> impl = elementMap.get(theElementName);
            return impl == null ? Optional.empty()
                    : Optional.of(new de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<>(impl));
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhlintstone.accessors.model.IBase> theElementType) {
            return Optional.empty();
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
            Class<?> impl = resourceMap.get(theResourceName);
            return impl == null ? Optional.empty()
                    : Optional.of(new de.fhlintstone.accessors.model.RuntimeResourceDefinition(impl));
        }

        @Override
        public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(de.fhlintstone.accessors.model.IBaseResource theResource) {
            return Optional.empty();
        }
    }

    /** Stub for {@link IElementDefinitionAccessor}. Only the methods used by the
     *  class under test are implemented. */
    private static class StubElementDefinitionAccessor implements IElementDefinitionAccessor {
        private final Optional<String> id;
        private final List<IElementTypeRefComponentAccessor> types;

        StubElementDefinitionAccessor(String id, List<IElementTypeRefComponentAccessor> types) {
            this.id = Optional.ofNullable(id);
            this.types = types == null ? Collections.emptyList() : types;
        }

        @Override public Optional<String> getId() { return id; }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return com.google.common.collect.ImmutableList.copyOf(types);
        }

        // methods from IBackboneTypeAccessor (super‑interface) are not needed for the tests
        @Override public Optional<String> getExtensionUrl() { return Optional.empty(); }
        @Override public Optional<String> getUrl() { return Optional.empty(); }
    }

    /** Stub for {@link IElementTypeRefComponentAccessor}. */
    private static class StubElementTypeRefComponentAccessor implements IElementTypeRefComponentAccessor {
        private final Optional<String> code;
        private final List<ICanonicalTypeAccessor> profiles;

        StubElementTypeRefComponentAccessor(String code, List<ICanonicalTypeAccessor> profiles) {
            this.code = Optional.ofNullable(code);
            this.profiles = profiles == null ? Collections.emptyList() : profiles;
        }

        @Override public Optional<String> getCode() { return code; }
        @Override public com.google.common.collect.ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return com.google.common.collect.ImmutableList.copyOf(profiles);
        }

        // methods from IElementAccessor are irrelevant for the tests
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<String> getSliceName() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return com.google.common.collect.ImmutableList.of();
        }
    }

    /** Stub for {@link ICanonicalTypeAccessor}. Only the value accessor is required. */
    private static class StubCanonicalTypeAccessor implements ICanonicalTypeAccessor {
        private final String value;

        StubCanonicalTypeAccessor(String value) {
            this.value = value;
        }

        @Override public Optional<String> getValue() { return Optional.ofNullable(value); }
    }

    /** Concrete subclass of {@link FrameworkTypeLocatorBase} that provides a simple
     *  wired‑implementation map for the tests. */
    private static class TestFrameworkTypeLocator extends FrameworkTypeLocatorBase {
        private final Map<String, TypeName> wiredMap = new HashMap<>();

        TestFrameworkTypeLocator(IContextProvider ctx) {
            super(ctx);
        }

        void registerWired(String uriString, TypeName type) {
            wiredMap.put(uriString, type);
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(String resourceURI) {
            return Optional.ofNullable(wiredMap.get(resourceURI));
        }

        // The remaining methods of IFrameworkTypeLocator are not required for the
        // unit tests that focus on the methods defined in FrameworkTypeLocatorBase.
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

    /* -----------------------------------------------------------------------
     * 1. Public method signatures (extracted for documentation)
     * --------------------------------------------------------------------- */

    //   Optional<TypeName> determineType(URI resourceURI)
    //   URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException
    //   URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException
    //   ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException
    //   ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element,
    //                                                       Function<URI, Optional<TypeName>> preferredTypeMapper)
    //                                                       throws TypeLocatorException

    /* -----------------------------------------------------------------------
     * 2. Basic functional tests
     * --------------------------------------------------------------------- */

    @Test
    public void testDetermineType_usesWiredImplementation() throws Exception {
        StubContextProvider ctx = new StubContextProvider();
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(ctx);

        TypeName expected = ClassName.get(String.class);   // arbitrary type
        locator.registerWired("my://custom/type", expected);

        URI uri = new URI("my://custom/type");
        Optional<TypeName> result = locator.determineType(uri);
        assertTrue("Wired implementation should be returned", result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void testDetermineType_fallsBackToElementDefinition() throws Exception {
        StubContextProvider ctx = new StubContextProvider();
        ctx.registerElement("Patient", String.class); // pretend the element implements java.lang.String
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(ctx);

        URI uri = new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient");
        Optional<TypeName> result = locator.determineType(uri);
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(String.class), result.get());
    }

    @Test
    public void testDetermineType_fallsBackToResourceDefinition() throws Exception {
        StubContextProvider ctx = new StubContextProvider();
        ctx.registerResource("Observation", Integer.class);
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(ctx);

        URI uri = new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Observation");
        Optional<TypeName> result = locator.determineType(uri);
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(Integer.class), result.get());
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReference_absolute() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        String absolute = "http://example.org/fhir/StructureDefinition/MyType";
        URI result = locator.makeAbsoluteStructureDefinitionReference(absolute);
        assertEquals(new URI(absolute), result);
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReference_relative() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        String relative = "MyType";
        URI result = locator.makeAbsoluteStructureDefinitionReference(relative);
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyType"), result);
    }

    @Test(expected = URISyntaxException.class)
    public void testMakeAbsoluteStructureDefinitionReference_invalid() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        // space is illegal in a URI without encoding
        locator.makeAbsoluteStructureDefinitionReference("invalid uri");
    }

    @Test
    public void testMakeAbsoluteValueSetReference_absolute() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        String absolute = "http://example.org/fhir/ValueSet/MyVS";
        URI result = locator.makeAbsoluteValueSetReference(absolute);
        assertEquals(new URI(absolute), result);
    }

    @Test
    public void testMakeAbsoluteValueSetReference_relative() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        String relative = "MyVS";
        URI result = locator.makeAbsoluteValueSetReference(relative);
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "MyVS"), result);
    }

    @Test(expected = URISyntaxException.class)
    public void testMakeAbsoluteValueSetReference_invalid() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());
        locator.makeAbsoluteValueSetReference("bad uri");
    }

    @Test
    public void testDetermineModelTypes_noTypesReturnsEmpty() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        IElementDefinitionAccessor element = new StubElementDefinitionAccessor("elem1", Collections.emptyList());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testDetermineModelTypes_typeCodeOnlyMappedViaPreferredMapper() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        // element with a single type that only has a code (no profile)
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                "Patient", Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem2", Collections.singletonList(type));

        // preferred mapper that returns a dummy TypeName for the Patient profile URI
        Function<URI, Optional<TypeName>> prefMapper = uri -> {
            if (uri.toString().endsWith("/Patient")) {
                return Optional.of(ClassName.get(List.class));
            }
            return Optional.empty();
        };

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertThat(result, hasSize(1));

        IMappedType mapped = result.iterator().next();
        assertEquals(Optional.empty(), mapped.getProfile());
        assertEquals(Optional.empty(), mapped.getProfileURI());
        assertEquals(Optional.of("Patient"), mapped.getTypeCode());
        assertTrue(mapped.getTypeCodeURI().isPresent());
        assertEquals(ClassName.get(List.class), mapped.getPreferredType().orElse(null));
        assertFalse(mapped.getFrameworkType().isPresent());
    }

    @Test
    public void testDetermineModelTypes_profileFoundViaPreferredMapper() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        // type with a code and a profile
        ICanonicalTypeAccessor profileAcc = new StubCanonicalTypeAccessor("MyProfile");
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                "Observation",
                Collections.singletonList(profileAcc));

        IElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elem3", Collections.singletonList(type));

        // preferred mapper that knows about the profile URI
        Function<URI, Optional<TypeName>> prefMapper = uri -> {
            if (uri.toString().endsWith("/MyProfile")) {
                return Optional.of(ClassName.get(Map.class));
            }
            return Optional.empty();
        };

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertThat(result, hasSize(1));

        IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("MyProfile"), mapped.getProfile());
        assertTrue(mapped.getProfileURI().isPresent());
        assertEquals(Optional.of("Observation"), mapped.getTypeCode());
        assertTrue(mapped.getTypeCodeURI().isPresent());
        assertEquals(ClassName.get(Map.class), mapped.getPreferredType().orElse(null));
        assertFalse(mapped.getFrameworkType().isPresent());
    }

    @Test
    public void testDetermineModelTypes_invalidProfileUriThrowsException() {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        // profile value that will lead to an invalid URI when the HL7 prefix is added
        ICanonicalTypeAccessor badProfile = new StubCanonicalTypeAccessor("invalid uri with spaces");
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                null,
                Collections.singletonList(badProfile));

        IElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elemBad", Collections.singletonList(type));

        Function<URI, Optional<TypeName>> prefMapper = uri -> Optional.empty();

        try {
            locator.determineModelTypes(element, prefMapper);
            fail("Expected TypeLocatorException because of malformed profile URI");
        } catch (TypeLocatorException e) {
            assertThat(e.getMessage(), containsString("invalid type profile URI"));
        } catch (Exception e) {
            fail("Expected TypeLocatorException, got " + e.getClass().getSimpleName());
        }
    }

    /* -----------------------------------------------------------------------
     * 3. Edge‑case / exception tests for determineModelTypes (code URI malformed)
     * --------------------------------------------------------------------- */

    @Test
    public void testDetermineModelTypes_invalidTypeCodeUriThrowsException() {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider());

        // type with a code that becomes an invalid URI after prefixing
        IElementTypeRefComponentAccessor type = new StubElementTypeRefComponentAccessor(
                "invalid uri", Collections.emptyList());

        IElementDefinitionAccessor element = new StubElementDefinitionAccessor(
                "elemInvalidCode", Collections.singletonList(type));

        Function<URI, Optional<TypeName>> prefMapper = uri -> Optional.empty();

        try {
            locator.determineModelTypes(element, prefMapper);
            fail("Expected TypeLocatorException due to malformed type code URI");
        } catch (TypeLocatorException e) {
            assertThat(e.getMessage(), containsString("invalid type code URI"));
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
