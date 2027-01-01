package de.fhlintstone.accessors.implementations;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IBackboneTypeAccessor;
import de.fhlintstone.accessors.model.IElementAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FrameworkTypeLocatorBaseTest {

    /* -----------------------------------------------------------------------
     * Simple stub implementations of the library interfaces – they are *real*
     * objects (no Mockito) and contain only the behaviour needed for the tests.
     * ----------------------------------------------------------------------- */

    /** Minimal ICanonicalTypeAccessor implementation. */
    private static final class StubCanonical implements ICanonicalTypeAccessor {
        private final String value;

        StubCanonical(String value) {
            this.value = value;
        }

        @Override
        public Optional<String> getValue() {
            return Optional.ofNullable(value);
        }
    }

    /** Minimal IElementTypeRefComponentAccessor implementation. */
    private static final class StubElementTypeRef implements IElementTypeRefComponentAccessor {
        private final Optional<String> code;
        private final ImmutableList<ICanonicalTypeAccessor> profiles;

        StubElementTypeRef(String code, List<String> profileValues) {
            this.code = Optional.ofNullable(code);
            ImmutableList.Builder<ICanonicalTypeAccessor> b = ImmutableList.builder();
            for (String p : profileValues) {
                b.add(new StubCanonical(p));
            }
            this.profiles = b.build();
        }

        @Override
        public Optional<String> getCode() {
            return code;
        }

        @Override
        public ImmutableList<ICanonicalTypeAccessor> getProfile() {
            return profiles;
        }

        /* The super‑interface IElementAccessor has many methods that are not used
         * by FrameworkTypeLocatorBase.  They are implemented as no‑ops / empty
         * optionals so that the compiler is satisfied. */
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.of(); }
    }

    /** Minimal IElementDefinitionAccessor implementation. */
    private static final class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;
        private final ImmutableList<IElementTypeRefComponentAccessor> types;

        StubElementDefinition(String id, List<IElementTypeRefComponentAccessor> types) {
            this.id = id;
            this.types = ImmutableList.copyOf(types);
        }

        @Override
        public Optional<String> getId() {
            return Optional.ofNullable(id);
        }

        @Override
        public ImmutableList<IElementTypeRefComponentAccessor> getType() {
            return types;
        }

        /* All other accessor methods are irrelevant for the current tests and are
         * therefore stubbed with empty optionals / lists. */
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
    }

    /** Minimal IContextProvider implementation – all look‑ups return empty. */
    private static final class StubContextProvider implements IContextProvider {
        @Override public Optional<Object> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(Object fv) {}
        @Override public Object newJsonParser() { return null; }
        @Override public Optional<Object> getElementDefinition(String name) { return Optional.empty(); }
        @Override public Optional<Object> getElementDefinition(Class<? extends Object> type) { return Optional.empty(); }
        @Override public Optional<Object> getResourceDefinition(String name) { return Optional.empty(); }
        @Override public Optional<Object> getResourceDefinition(Object resource) { return Optional.empty(); }
    }

    /** Concrete subclass of the abstract base that supplies the wiring map and
     * dummy implementations for the remaining IFrameworkTypeLocator methods. */
    private static final class TestFrameworkTypeLocator extends FrameworkTypeLocatorBase {

        private final Map<String, TypeName> wiredMap;

        TestFrameworkTypeLocator(IContextProvider cp, Map<String, TypeName> wiredMap) {
            super(cp);
            this.wiredMap = new HashMap<>(wiredMap);
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(String resourceURI) {
            return Optional.ofNullable(wiredMap.get(resourceURI));
        }

        /* The remaining methods of IFrameworkTypeLocator are not needed for the
         * unit‑tests below – they are therefore implemented with harmless
         * stubs. */
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return null; }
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
     * 1. Tests for absolute‑reference helpers
     * ----------------------------------------------------------------------- */

    @Test
    public void makeAbsoluteStructureDefinitionReference_relative_isConverted() throws URISyntaxException {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        URI result = locator.makeAbsoluteStructureDefinitionReference("Patient");
        URI expected = new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient");

        assertEquals(expected, result);
    }

    @Test
    public void makeAbsoluteStructureDefinitionReference_absolute_isReturnedUnchanged() throws URISyntaxException {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        String absolute = "http://example.org/StructureDefinition/Observation";
        URI result = locator.makeAbsoluteStructureDefinitionReference(absolute);
        assertEquals(new URI(absolute), result);
    }

    @Test
    public void makeAbsoluteValueSetReference_relative_isConverted() throws URISyntaxException {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        URI result = locator.makeAbsoluteValueSetReference("my-valueset");
        URI expected = new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "my-valueset");
        assertEquals(expected, result);
    }

    @Test
    public void makeAbsoluteValueSetReference_absolute_isReturnedUnchanged() throws URISyntaxException {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        String absolute = "http://example.org/ValueSet/SomeVS";
        URI result = locator.makeAbsoluteValueSetReference(absolute);
        assertEquals(new URI(absolute), result);
    }

    /* -----------------------------------------------------------------------
     * 2. determineModelTypes – element without any type information
     * ----------------------------------------------------------------------- */

    @Test
    public void determineModelTypes_elementWithoutTypes_returnsEmpty() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        IElementDefinitionAccessor element = new StubElementDefinition("elem1", Collections.emptyList());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);
        assertTrue(result.isEmpty());
    }

    /* -----------------------------------------------------------------------
     * 3. Profile handling – preferred mapper wins
     * ----------------------------------------------------------------------- */

    @Test
    public void determineModelTypes_profilePreferredMapper_isUsed() throws Exception {
        // preferred mapper returns a generated TypeName for the absolute profile URI
        Function<URI, Optional<TypeName>> preferredMapper = uri -> {
            if (uri.toString().endsWith("MyProfile")) {
                return Optional.of(ClassName.get("com.example.generated", "MyGenerated"));
            }
            return Optional.empty();
        };

        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        // element has a single type with a profile named "MyProfile"
        IElementTypeRefComponentAccessor type = new StubElementTypeRef(null,
                Collections.singletonList("MyProfile"));
        IElementDefinitionAccessor element = new StubElementDefinition("elem2",
                Collections.singletonList(type));

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, preferredMapper);
        assertThat(result, hasSize(1));

        IMappedType mapped = result.iterator().next();

        // the preferred type must be present and equal to what the mapper supplied
        assertTrue(mapped.getPreferredType().isPresent());
        assertEquals(ClassName.get("com.example.generated", "MyGenerated"),
                mapped.getPreferredType().get());

        // profile value and absolute URI must be populated
        assertEquals(Optional.of("MyProfile"), mapped.getProfile());
        assertTrue(mapped.getProfileURI().isPresent());
        assertEquals(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyProfile",
                mapped.getProfileURI().get().toString());
    }

    /* -----------------------------------------------------------------------
     * 4. Profile handling – fallback to wired implementation (framework type)
     * ----------------------------------------------------------------------- */

    @Test
    public void determineModelTypes_profileWiredImplementation_isUsedWhenNoPreferred() throws Exception {
        String profileName = "MyProfile";
        String absoluteProfile = FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + profileName;
        TypeName frameworkType = ClassName.get("com.example.framework", "FrameworkImpl");

        Map<String, TypeName> wired = new HashMap<>();
        wired.put(absoluteProfile, frameworkType);

        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                wired);

        // preferred mapper returns empty for every URI
        Function<URI, Optional<TypeName>> emptyPreferred = uri -> Optional.empty();

        IElementTypeRefComponentAccessor type = new StubElementTypeRef(null,
                Collections.singletonList(profileName));
        IElementDefinitionAccessor element = new StubElementDefinition("elem3",
                Collections.singletonList(type));

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, emptyPreferred);
        assertThat(result, hasSize(1));

        IMappedType mapped = result.iterator().next();

        // framework type must be present
        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(frameworkType, mapped.getFrameworkType().get());

        // profile information must be present as before
        assertEquals(Optional.of(profileName), mapped.getProfile());
        assertTrue(mapped.getProfileURI().isPresent());
        assertEquals(absoluteProfile, mapped.getProfileURI().get().toString());
    }

    /* -----------------------------------------------------------------------
     * 5. Profile handling – invalid URI leads to TypeLocatorException
     * ----------------------------------------------------------------------- */

    @Test(expected = TypeLocatorException.class)
    public void determineModelTypes_invalidProfileUri_throwsException() throws Exception {
        // a profile string that is not a valid URI fragment
        String badProfile = ":// invalid uri";

        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        IElementTypeRefComponentAccessor type = new StubElementTypeRef(null,
                Collections.singletonList(badProfile));
        IElementDefinitionAccessor element = new StubElementDefinition("elemBad",
                Collections.singletonList(type));

        // preferred mapper is irrelevant – the code will fail before it is consulted
        locator.determineModelTypes(element, uri -> Optional.empty());
    }

    /* -----------------------------------------------------------------------
     * 6. getModelTypesFromCode – preferred mapper supplies a type
     * ----------------------------------------------------------------------- */

    @Test
    public void determineModelTypes_codePreferredMapper_isUsed() throws Exception {
        String code = "String";
        String absoluteCode = FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + code;

        Function<URI, Optional<TypeName>> prefMapper = uri -> {
            if (uri.toString().equals(absoluteCode)) {
                return Optional.of(ClassName.get("com.example.gen", "StringGenerated"));
            }
            return Optional.empty();
        };

        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        IElementTypeRefComponentAccessor type = new StubElementTypeRef(code, Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinition("elemCodePref",
                Collections.singletonList(type));

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertThat(result, hasSize(1));

        IMappedType mapped = result.iterator().next();

        assertTrue(mapped.getPreferredType().isPresent());
        assertEquals(ClassName.get("com.example.gen", "StringGenerated"),
                mapped.getPreferredType().get());

        // type code and its URI must be present
        assertEquals(Optional.of(code), mapped.getTypeCode());
        assertTrue(mapped.getTypeCodeURI().isPresent());
        assertEquals(absoluteCode, mapped.getTypeCodeURI().get().toString());
    }

    /* -----------------------------------------------------------------------
     * 7. getModelTypesFromCode – fallback to wired implementation (framework type)
     * ----------------------------------------------------------------------- */

    @Test
    public void determineModelTypes_codeWiredImplementation_isUsedWhenNoPreferred() throws Exception {
        String code = "Boolean";
        String absoluteCode = FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + code;
        TypeName frameworkType = ClassName.get("ca.uhn.fhir.model", "BooleanType");

        Map<String, TypeName> wired = new HashMap<>();
        wired.put(absoluteCode, frameworkType);

        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                wired);

        Function<URI, Optional<TypeName>> emptyPref = uri -> Optional.empty();

        IElementTypeRefComponentAccessor type = new StubElementTypeRef(code, Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinition("elemCodeFramework",
                Collections.singletonList(type));

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, emptyPref);
        assertThat(result, hasSize(1));

        IMappedType mapped = result.iterator().next();

        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(frameworkType, mapped.getFrameworkType().get());

        // type code information must still be present
        assertEquals(Optional.of(code), mapped.getTypeCode());
        assertTrue(mapped.getTypeCodeURI().isPresent());
        assertEquals(absoluteCode, mapped.getTypeCodeURI().get().toString());
    }

    /* -----------------------------------------------------------------------
     * 8. getModelTypesFromCode – element without a type code yields no mapping
     * ----------------------------------------------------------------------- */

    @Test
    public void determineModelTypes_codeMissing_returnsEmpty() throws Exception {
        TestFrameworkTypeLocator locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        // type component without a code and without profiles
        IElementTypeRefComponentAccessor type = new StubElementTypeRef(null, Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinition("elemNoCode",
                Collections.singletonList(type));

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, uri -> Optional.empty());
        assertTrue(result.isEmpty());
    }
}
