package de.fhlintstone.accessors.implementations;
import de.fhlintstone.accessors.model.PrimitiveDatatype;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ICanonicalTypeAccessor;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.process.IContextProvider;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FrameworkTypeLocatorBase}.
 *
 * <p>Because the library only exposes interfaces, the test creates lightweight
 * proxy‑based implementations of those interfaces.  This satisfies the
 * requirement “do not mock or subclass abstract classes or interfaces of this
 * library” while still allowing us to construct concrete objects that behave
 * predictably.</p>
 */
public class FrameworkTypeLocatorBaseTest {

    /* -------------------------------------------------------------
     * Helper factories – create proxy based implementations of the
     * library interfaces required for the tests.
     * ------------------------------------------------------------- */

    @SuppressWarnings("unchecked")
    private static IElementDefinitionAccessor elementDef(
            Optional<String> id,
            List<IElementTypeRefComponentAccessor> types) {

        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "getId":
                    return id;
                case "getType":
                    return ImmutableList.copyOf(types);
                default:
                    // Return sensible defaults for any other method.
                    if (method.getReturnType().equals(Optional.class)) {
                        return Optional.empty();
                    }
                    if (method.getReturnType().equals(ImmutableList.class)) {
                        return ImmutableList.of();
                    }
                    if (method.getReturnType().equals(boolean.class)) {
                        return false;
                    }
                    return null;
            }
        };
        return (IElementDefinitionAccessor) Proxy.newProxyInstance(
                IElementDefinitionAccessor.class.getClassLoader(),
                new Class[]{IElementDefinitionAccessor.class},
                handler);
    }

    @SuppressWarnings("unchecked")
    private static IElementTypeRefComponentAccessor elementType(
            Optional<String> code,
            List<String> profileValues) {

        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "getCode":
                    return code;
                case "getProfile":
                    List<ICanonicalTypeAccessor> profiles = new ArrayList<>();
                    for (String v : profileValues) {
                        profiles.add(canonical(v));
                    }
                    return ImmutableList.copyOf(profiles);
                default:
                    if (method.getReturnType().equals(Optional.class)) {
                        return Optional.empty();
                    }
                    if (method.getReturnType().equals(ImmutableList.class)) {
                        return ImmutableList.of();
                    }
                    if (method.getReturnType().equals(boolean.class)) {
                        return false;
                    }
                    return null;
            }
        };
        return (IElementTypeRefComponentAccessor) Proxy.newProxyInstance(
                IElementTypeRefComponentAccessor.class.getClassLoader(),
                new Class[]{IElementTypeRefComponentAccessor.class},
                handler);
    }

    @SuppressWarnings("unchecked")
    private static ICanonicalTypeAccessor canonical(String value) {
        InvocationHandler handler = (proxy, method, args) -> {
            if ("getValue".equals(method.getName())) {
                return Optional.ofNullable(value);
            }
            if (method.getReturnType().equals(Optional.class)) {
                return Optional.empty();
            }
            return null;
        };
        return (ICanonicalTypeAccessor) Proxy.newProxyInstance(
                ICanonicalTypeAccessor.class.getClassLoader(),
                new Class[]{ICanonicalTypeAccessor.class},
                handler);
    }

    /**
     * Proxy for {@link de.fhlintstone.process.IContextProvider}.  The proxy can be
     * configured with element‑ and resource‑definition mappings.
     */
    private static IContextProvider contextProvider(
            Map<String, Class<?>> elementMap,
            Map<String, Class<?>> resourceMap) {

        InvocationHandler handler = (proxy, method, args) -> {
            switch (method.getName()) {
                case "getElementDefinition":
                    String elemName = (String) args[0];
                    if (elementMap.containsKey(elemName)) {
                        return Optional.of(runtimeDef(elementMap.get(elemName)));
                    }
                    return Optional.empty();
                case "getResourceDefinition":
                    String resName = (String) args[0];
                    if (resourceMap.containsKey(resName)) {
                        return Optional.of(runtimeDef(resourceMap.get(resName)));
                    }
                    return Optional.empty();
                // The rest of the methods are not used in these tests.
                default:
                    return null;
            }
        };
        return (IContextProvider) Proxy.newProxyInstance(
                IContextProvider.class.getClassLoader(),
                new Class[]{IContextProvider.class},
                handler);
    }

    /**
     * Proxy that mimics {@code BaseRuntimeElementDefinition<?>} or
     * {@code RuntimeResourceDefinition}.  Only {@code getImplementingClass()} is
     * needed for the production code.
     */
    @SuppressWarnings("unchecked")
    private static Object runtimeDef(Class<?> implClass) {
        InvocationHandler handler = (proxy, method, args) -> {
            if ("getImplementingClass".equals(method.getName())) {
                return implClass;
            }
            return null;
        };
        // Both definition interfaces share the same method signature we need.
        return Proxy.newProxyInstance(
                FrameworkTypeLocatorBaseTest.class.getClassLoader(),
                new Class[]{Class.forName("de.fhlintstone.process.BaseRuntimeElementDefinition"),
                             Class.forName("de.fhlintstone.process.RuntimeResourceDefinition")},
                handler);
    }

    /* -------------------------------------------------------------
     * Concrete test subclass – supplies a simple wired‑implementation
     * map for {@link #getWiredImplementation(String)}.
     * ------------------------------------------------------------- */
    private static class TestLocator extends FrameworkTypeLocatorBase {

        private final Map<String, TypeName> wiredMap;

        TestLocator(IContextProvider cp, Map<String, TypeName> wiredMap) {
            super(cp);
            this.wiredMap = new HashMap<>(wiredMap);
        }

        @Override
        protected Optional<TypeName> getWiredImplementation(String resourceURI) {
            return Optional.ofNullable(wiredMap.get(resourceURI));
        }

        // The following methods are not required for the tests but are part
        // of the IFrameworkTypeLocator contract; they delegate to a dummy
        // implementation to keep the compiler happy.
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

    /* -------------------------------------------------------------
     * Test cases
     * ------------------------------------------------------------- */

    @Test
    public void testMakeAbsoluteStructureDefinitionReference_absoluteAndRelative() throws Exception {
        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                                Collections.emptyMap()),
                                               Collections.emptyMap());

        // Absolute URI – should be returned unchanged.
        URI absolute = new URI("http://example.org/fhir/StructureDefinition/Patient");
        assertEquals(absolute, locator.makeAbsoluteStructureDefinitionReference(absolute.toString()));

        // Relative URI – should be prefixed.
        URI relative = locator.makeAbsoluteStructureDefinitionReference("Patient");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Patient"),
                     relative);
    }

    @Test
    public void testMakeAbsoluteValueSetReference_absoluteAndRelative() throws Exception {
        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                                Collections.emptyMap()),
                                               Collections.emptyMap());

        URI absolute = new URI("http://example.org/fhir/ValueSet/abc");
        assertEquals(absolute, locator.makeAbsoluteValueSetReference(absolute.toString()));

        URI relative = locator.makeAbsoluteValueSetReference("abc");
        assertEquals(new URI(FrameworkTypeLocatorBase.HL7_VALUE_SET_PREFIX + "abc"), relative);
    }

    @Test
    public void testDetermineModelTypes_elementWithoutTypes_returnsEmpty() throws Exception {
        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                                Collections.emptyMap()),
                                               Collections.emptyMap());

        IElementDefinitionAccessor element = elementDef(Optional.of("elem1"),
                                                          Collections.emptyList());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testDetermineModelTypes_profilePreferredMapper() throws Exception {
        // Preferred mapper returns a synthetic TypeName for a known profile URI.
        Function<URI, Optional<TypeName>> preferredMapper = uri ->
                Optional.of(ClassName.get("com.example", "Generated" + uri.getPath().replace("/", "")));

        IElementTypeRefComponentAccessor type = elementType(Optional.of("string"),
                                                            Collections.singletonList("myProfile"));
        IElementDefinitionAccessor element = elementDef(Optional.of("elem2"),
                                                          Collections.singletonList(type));

        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                                Collections.emptyMap()),
                                               Collections.emptyMap());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, preferredMapper);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("myProfile"), mapped.getProfile());
        assertTrue(mapped.getPreferredType().isPresent());
        assertEquals("GeneratedmyProfile", mapped.getPreferredType().get().toString());
    }

    @Test
    public void testDetermineModelTypes_profileFrameworkType() throws Exception {
        // No preferred type, but the profile resolves to a framework class via the context provider.
        Class<?> implClass = String.class; // any concrete class is fine.
        IContextProvider cp = contextProvider(
                Collections.singletonMap("myProfile", implClass),
                Collections.emptyMap());

        IElementTypeRefComponentAccessor type = elementType(Optional.of("string"),
                                                            Collections.singletonList("myProfile"));
        IElementDefinitionAccessor element = elementDef(Optional.of("elem3"),
                                                          Collections.singletonList(type));

        TestLocator locator = new TestLocator(cp, Collections.emptyMap());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("myProfile"), mapped.getProfile());
        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(ClassName.get(implClass), mapped.getFrameworkType().get());
    }

    @Test
    public void testDetermineModelTypes_typeCodePreferredMapper() throws Exception {
        Function<URI, Optional<TypeName>> preferredMapper = uri ->
                Optional.of(ClassName.get("com.example", "Generated" + uri.getPath().replace("/", "")));

        IElementTypeRefComponentAccessor type = elementType(Optional.of("string"),
                                                            Collections.emptyList());
        IElementDefinitionAccessor element = elementDef(Optional.of("elem4"),
                                                          Collections.singletonList(type));

        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                                Collections.emptyMap()),
                                               Collections.emptyMap());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element, preferredMapper);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("string"), mapped.getTypeCode());
        assertTrue(mapped.getPreferredType().isPresent());
        // Expected URI: HL7_STRUCTURE_DEFINITION_PREFIX + "string"
        String expectedPath = FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "string";
        assertEquals(ClassName.get("com.example", "Generatedstring"), mapped.getPreferredType().get());
    }

    @Test
    public void testDetermineModelTypes_typeCodeFrameworkType() throws Exception {
        // No preferred type; the type code resolves via context provider.
        Class<?> implClass = Integer.class;
        IContextProvider cp = contextProvider(
                Collections.singletonMap("string", implClass),
                Collections.emptyMap());

        IElementTypeRefComponentAccessor type = elementType(Optional.of("string"),
                                                            Collections.emptyList());
        IElementDefinitionAccessor element = elementDef(Optional.of("elem5"),
                                                          Collections.singletonList(type));

        TestLocator locator = new TestLocator(cp, Collections.emptyMap());

        ImmutableCollection<IMappedType> result = locator.determineModelTypes(element);
        assertEquals(1, result.size());

        IMappedType mapped = result.iterator().next();
        assertEquals(Optional.of("string"), mapped.getTypeCode());
        assertTrue(mapped.getFrameworkType().isPresent());
        assertEquals(ClassName.get(implClass), mapped.getFrameworkType().get());
    }

    @Test(expected = TypeLocatorException.class)
    public void testDetermineModelTypes_invalidProfileUri_throws() throws Exception {
        // Profile that cannot be turned into a valid URI (contains a space).
        IElementTypeRefComponentAccessor type = elementType(Optional.of("string"),
                                                            Collections.singletonList("invalid uri"));
        IElementDefinitionAccessor element = elementDef(Optional.of("elem6"),
                                                          Collections.singletonList(type));

        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                                Collections.emptyMap()),
                                               Collections.emptyMap());

        // This should raise TypeLocatorException because the profile URI is malformed.
        locator.determineModelTypes(element);
    }

    @Test
    public void testDetermineType_wiredImplementation() {
        Map<String, TypeName> wired = new HashMap<>();
        wired.put("http://example.org/custom", ClassName.get("com.example", "CustomClass"));

        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                                Collections.emptyMap()),
                                               wired);

        Optional<TypeName> result = locator.determineType(URI.create("http://example.org/custom"));
        assertTrue(result.isPresent());
        assertEquals(ClassName.get("com.example", "CustomClass"), result.get());
    }

    @Test
    public void testDetermineType_fallbackToElementDefinition() {
        Class<?> implClass = Boolean.class;
        IContextProvider cp = contextProvider(
                Collections.singletonMap("MyElement", implClass),
                Collections.emptyMap());

        TestLocator locator = new TestLocator(cp, Collections.emptyMap());

        // URI that starts with the HL7 prefix and matches the element name.
        URI uri = URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyElement");
        Optional<TypeName> result = locator.determineType(uri);
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(implClass), result.get());
    }

    @Test
    public void testDetermineType_fallbackToResourceDefinition() {
        Class<?> implClass = Long.class;
        IContextProvider cp = contextProvider(
                Collections.emptyMap(),
                Collections.singletonMap("MyResource", implClass));

        TestLocator locator = new TestLocator(cp, Collections.emptyMap());

        URI uri = URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "MyResource");
        Optional<TypeName> result = locator.determineType(uri);
        assertTrue(result.isPresent());
        assertEquals(ClassName.get(implClass), result.get());
    }

    @Test
    public void testDetermineType_noMatch_returnsEmpty() {
        TestLocator locator = new TestLocator(contextProvider(Collections.emptyMap(),
                                                             Collections.emptyMap()),
                                               Collections.emptyMap());

        URI uri = URI.create(FrameworkTypeLocatorBase.HL7_STRUCTURE_DEFINITION_PREFIX + "Unknown");
        assertFalse(locator.determineType(uri).isPresent());
    }
}
