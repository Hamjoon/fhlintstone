package de.fhlintstone.accessors.implementations;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

public class FrameworkTypeLocatorBaseTest {

    /* ----------------------------------------------------------------------
     * Helper / stub implementations
     * ---------------------------------------------------------------------- */

    /** Minimal stub for {@link IContextProvider}. All methods return empty / no‑op. */
    private static class StubContextProvider implements IContextProvider {
        @Override public Optional<FhirVersionEnum> getFhirVersion() { return Optional.empty(); }
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { }
        @Override public IParser newJsonParser() { return null; }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { return Optional.empty(); }
        @Override public Optional<BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends IBase> theElementType) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { return Optional.empty(); }
        @Override public Optional<RuntimeResourceDefinition> getResourceDefinition(IBaseResource theResource) { return Optional.empty(); }
    }

    /** Concrete subclass of {@link FrameworkTypeLocatorBase} used for testing. */
    private static class TestFrameworkTypeLocator extends FrameworkTypeLocatorBase {
        private final Map<String, TypeName> wiredMap;

        TestFrameworkTypeLocator(IContextProvider cp, Map<String, TypeName> wiredMap) {
            super(cp);
            this.wiredMap = wiredMap;
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(String resourceURI) {
            return Optional.ofNullable(wiredMap.get(resourceURI));
        }
    }

    /** Stub for {@link ICanonicalTypeAccessor}. */
    private static class StubCanonical implements ICanonicalTypeAccessor {
        private final String value;

        StubCanonical(String value) { this.value = value; }

        @Override public Optional<String> getValue() { return Optional.ofNullable(value); }
    }

    /** Stub for {@link IElementTypeRefComponentAccessor}. */
    private static class StubElementType implements IElementTypeRefComponentAccessor {
        private final String code;
        private final List<ICanonicalTypeAccessor> profiles;

        StubElementType(String code, List<String> profileValues) {
            this.code = code;
            this.profiles = new ArrayList<>();
            for (String v : profileValues) {
                this.profiles.add(new StubCanonical(v));
            }
        }

        @Override public Optional<String> getCode() { return Optional.ofNullable(code); }
        @Override public ImmutableList<ICanonicalTypeAccessor> getProfile() { return ImmutableList.copyOf(profiles); }
        // Methods from IElementAccessor (super‑interface) – not needed for the tests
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

    /** Stub for {@link IElementDefinitionAccessor}. */
    private static class StubElementDefinition implements IElementDefinitionAccessor {
        private final String id;
        private final List<IElementTypeRefComponentAccessor> types;

        StubElementDefinition(String id, List<IElementTypeRefComponentAccessor> types) {
            this.id = id;
            this.types = types;
        }

        @Override public Optional<String> getId() { return Optional.ofNullable(id); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public ImmutableList<IElementTypeRefComponentAccessor> getType() { return ImmutableList.copyOf(types); }
    }

    /* ----------------------------------------------------------------------
     * 1. Tests for determineType(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void determineType_returnsWiredImplementation_whenPresent() throws Exception {
        Map<String, TypeName> wired = new HashMap<>();
        wired.put("http://example.org/Foo", ClassName.get("com.example", "Foo"));
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), wired);

        Optional<TypeName> result = locator.determineType(new URI("http://example.org/Foo"));
        assertTrue(result.isPresent());
        assertEquals(ClassName.get("com.example", "Foo"), result.get());
    }

    @Test
    public void determineType_returnsEmpty_whenNoWiringAndNoHL7Prefix() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());

        Optional<TypeName> result = locator.determineType(new URI("http://unknown.org/Bar"));
        assertFalse(result.isPresent());
    }

    @Test
    public void makeAbsoluteStructureDefinitionReference_absoluteUriIsReturnedUnchanged() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());

        URI absolute = new URI("http://hl7.org/fhir/StructureDefinition/Patient");
        URI result = locator.makeAbsoluteStructureDefinitionReference(absolute.toString());

        assertEquals(absolute, result);
    }

    @Test
    public void makeAbsoluteStructureDefinitionReference_relativeUriIsPrefixed() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());

        URI result = locator.makeAbsoluteStructureDefinitionReference("Patient");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"), result);
    }

    @Test(expected = URISyntaxException.class)
    public void makeAbsoluteStructureDefinitionReference_invalidUriThrows() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());

        // ':' is not allowed in a relative reference and will cause URISyntaxException when prefixed
        locator.makeAbsoluteStructureDefinitionReference("http://[invalid]");
    }

    @Test
    public void makeAbsoluteValueSetReference_absoluteUriIsReturnedUnchanged() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());

        URI absolute = new URI("http://hl7.org/fhir/ValueSet/vs1");
        URI result = locator.makeAbsoluteValueSetReference(absolute.toString());

        assertEquals(absolute, result);
    }

    @Test
    public void makeAbsoluteValueSetReference_relativeUriIsPrefixed() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());

        URI result = locator.makeAbsoluteValueSetReference("vs1");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "vs1"), result);
    }

    @Test(expected = URISyntaxException.class)
    public void makeAbsoluteValueSetReference_invalidUriThrows() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());

        locator.makeAbsoluteValueSetReference("http://[bad]");
    }

    /* ----------------------------------------------------------------------
     * 2. Tests for determineModelTypes(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void determineModelTypes_elementWithoutTypes_returnsEmpty() throws Exception {
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), Collections.emptyMap());
        IElementDefinitionAccessor element = new StubElementDefinition("elem1", Collections.emptyList());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);
        assertTrue(result.isEmpty());
    }

    @Test
    public void determineModelTypes_withProfileAndPreferredMapper_returnsMappedType() throws Exception {
        // Prepare a preferred mapper that always returns a dummy TypeName for a given URI
        Function<URI, Optional<TypeName>> prefMapper = uri -> Optional.of(ClassName.get("com.example", "Preferred"));

        // Element has a type with a profile; no wired implementation is needed
        IElementTypeRefComponentAccessor type = new StubElementType(null,
                Collections.singletonList("PatientProfile"));
        IElementDefinitionAccessor element = new StubElementDefinition("elem2",
                Collections.singletonList(type));

        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertTrue(mapped.getPreferredType().isPresent());
        assertEquals(ClassName.get("com.example", "Preferred"), mapped.getPreferredType().get());
        assertEquals(Optional.of("PatientProfile"), mapped.getProfile());
    }

    @Test
    public void determineModelTypes_withProfileAndFrameworkType_returnsMappedType() throws Exception {
        // Wiring will resolve the profile URI to a framework type
        Map<String, TypeName> wired = new HashMap<>();
        wired.put(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "ObsProfile",
                ClassName.get("com.example", "ObsFramework"));
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), wired);

        // No preferred mapper (empty)
        Function<URI, Optional<TypeName>> emptyMapper = uri -> Optional.empty();

        // Type with profile "ObsProfile"
        IElementTypeRefComponentAccessor type = new StubElementType(null,
                Collections.singletonList("ObsProfile"));
        IElementDefinitionAccessor element = new StubElementDefinition("elem3",
                Collections.singletonList(type));

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, emptyMapper);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(ClassName.get("com.example", "ObsFramework"), mapped.getFrameworkType().get());
        assertEquals(Optional.of("ObsProfile"), mapped.getProfile());
    }

    @Test(expected = TypeLocatorException.class)
    public void determineModelTypes_invalidProfileUri_throwsTypeLocatorException() throws Exception {
        // Profile string that is not a valid URI when prefixed
        IElementTypeRefComponentAccessor type = new StubElementType(null,
                Collections.singletonList("http://[bad]"));
        IElementDefinitionAccessor element = new StubElementDefinition("elemBad",
                Collections.singletonList(type));

        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        // Preferred mapper is empty – the code path will try to resolve the profile URI and fail
        locator.determineModelTypes(element, uri -> Optional.empty());
    }

    @Test
    public void determineModelTypes_typeCodeWithoutProfile_andPreferredMapperReturns() throws Exception {
        // Preferred mapper for the type code URI
        Function<URI, Optional<TypeName>> prefMapper = uri -> Optional.of(ClassName.get("com.example", "PreferredCode"));

        // Type with only a code, no profile
        IElementTypeRefComponentAccessor type = new StubElementType("Observation", Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinition("elem4",
                Collections.singletonList(type));

        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(),
                Collections.emptyMap());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, prefMapper);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertTrue(mapped.getPreferredType().isPresent());
        assertEquals(ClassName.get("com.example", "PreferredCode"), mapped.getPreferredType().get());
        assertEquals(Optional.of("Observation"), mapped.getTypeCode());
    }

    @Test
    public void determineModelTypes_typeCodeWithoutProfile_andWiredImplementationReturns() throws Exception {
        // Wiring resolves the absolute type code URI to a framework type
        Map<String, TypeName> wired = new HashMap<>();
        wired.put(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Condition",
                ClassName.get("com.example", "ConditionFramework"));
        FrameworkTypeLocatorBase locator = new TestFrameworkTypeLocator(new StubContextProvider(), wired);

        // No preferred mapper
        Function<URI, Optional<TypeName>> emptyMapper = uri -> Optional.empty();

        // Type with code "Condition"
        IElementTypeRefComponentAccessor type = new StubElementType("Condition", Collections.emptyList());
        IElementDefinitionAccessor element = new StubElementDefinition("elem5",
                Collections.singletonList(type));

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, emptyMapper);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(ClassName.get("com.example", "ConditionFramework"), mapped.getFrameworkType().get());
        assertEquals(Optional.of("Condition"), mapped.getTypeCode());
    }
}
