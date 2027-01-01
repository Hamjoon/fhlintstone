package de.fhlintstone.accessors.implementations;

import com.palantir.javapoet.TypeName;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link LocatorSelector}.
 *
 * The tests use a tiny stub implementation of {@link IFrameworkTypeLocator}
 * (named {@code DummyFrameworkLocator}) and a simple {@link IContextProvider}
 * implementation (named {@code SimpleContextProvider}).  By injecting the
 * stub via reflection we can verify that every public method of
 * {@code LocatorSelector} correctly forwards the call to the underlying
 * locator and that error‑handling paths (unsupported or missing FHIR version)
 * behave as expected.
 */
public class LocatorSelectorTest {

    /** Simple {@link IContextProvider} that returns a configurable FHIR version. */
    private static class SimpleContextProvider implements IContextProvider {
        private Optional<de.fhlintstone.accessors.FhirVersionEnum> version;

        SimpleContextProvider(de.fhlintstone.accessors.FhirVersionEnum version) {
            this.version = Optional.ofNullable(version);
        }

        @Override
        public Optional<de.fhlintstone.accessors.FhirVersionEnum> getFhirVersion() {
            return version;
        }

        // The remaining methods are not needed for these tests.
        @Override public void setFhirVersion(de.fhlintstone.accessors.FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhlintstone.accessors.model.IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(de.fhlintstone.accessors.model.IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    /** Very small stub of {@link IFrameworkTypeLocator} that returns predictable values. */
    private static class DummyFrameworkLocator implements IFrameworkTypeLocator {

        private static final TypeName DUMMY_TYPE = TypeName.get(String.class);
        private static final URI DUMMY_URI = URI.create("http://dummy.org/");

        @Override
        public Optional<TypeName> determineType(URI resourceURI) {
            return Optional.of(DUMMY_TYPE);
        }

        @Override
        public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) {
            return ImmutableSet.of(new DummyMappedType());
        }

        @Override
        public ImmutableCollection<IMappedType> determineModelTypes(
                IElementDefinitionAccessor element,
                Function<URI, Optional<TypeName>> preferredTypeMapper) {
            return ImmutableSet.of(new DummyMappedType());
        }

        @Override
        public TypeName getPrimitiveType(PrimitiveDatatype type) {
            return DUMMY_TYPE;
        }

        @Override
        public TypeName getConfigurationType() {
            return DUMMY_TYPE;
        }

        @Override
        public TypeName getBackboneElementType() {
            return DUMMY_TYPE;
        }

        @Override
        public TypeName getExtensionType() {
            return DUMMY_TYPE;
        }

        @Override
        public TypeName getBaseType() {
            return DUMMY_TYPE;
        }

        @Override
        public TypeName getGenericType() {
            return DUMMY_TYPE;
        }

        @Override
        public TypeName getCodingType() {
            return DUMMY_TYPE;
        }

        @Override
        public TypeName getPropertyType() {
            return DUMMY_TYPE;
        }

        @Override
        public boolean isDerivedFromPrimitiveType(TypeName type) {
            return true;
        }

        @Override
        public Optional<String> getBaseCastingMethod(TypeName targetType) {
            return Optional.of("castMethod");
        }

        @Override
        public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return new URI(DUMMY_URI + reference);
        }

        @Override
        public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
            return new URI(DUMMY_URI + "valueset/" + reference);
        }

        @Override
        public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
            return Optional.of(DUMMY_TYPE);
        }
    }

    /** Minimal {@link IMappedType} implementation used by the dummy locator. */
    private static class DummyMappedType implements IMappedType {
        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return Optional.empty(); }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    }

    private LocatorSelector selector;
    private SimpleContextProvider contextProvider;

    /** Helper that replaces the private {@code locatorSupplier} with a stub supplier. */
    private void injectDummyLocator() throws Exception {
        java.lang.reflect.Field field = LocatorSelector.class.getDeclaredField("locatorSupplier");
        field.setAccessible(true);
        // Suppliers.memoize returns a Supplier<T>; we can use Guava's Suppliers.ofInstance.
        com.google.common.base.Supplier<IFrameworkTypeLocator> dummySupplier =
                com.google.common.base.Suppliers.ofInstance(new DummyFrameworkLocator());
        field.set(selector, dummySupplier);
    }

    @Before
    public void setUp() throws Exception {
        // Use a supported version (R4) so that the real supplier would succeed.
        contextProvider = new SimpleContextProvider(de.fhlintstone.accessors.FhirVersionEnum.R4);
        selector = new LocatorSelector(contextProvider);
        injectDummyLocator(); // force the selector to use our dummy locator
    }

    /* --------------------------------------------------------------------- *
     *  Basic delegation tests – each method should return the value supplied
     *  by DummyFrameworkLocator.
     * --------------------------------------------------------------------- */

    @Test
    public void testDetermineTypeDelegates() throws Exception {
        URI uri = new URI("http://example.org/StructureDefinition/Patient");
        Optional<TypeName> result = selector.determineType(uri);
        assertTrue(result.isPresent());
        assertEquals(TypeName.get(String.class), result.get());
    }

    @Test
    public void testDetermineModelTypesDelegates() throws Exception {
        IElementDefinitionAccessor dummyElement = Mockito.mock(IElementDefinitionAccessor.class);
        ImmutableCollection<IMappedType> result = selector.determineModelTypes(dummyElement);
        assertThat(result, hasSize(1));
        assertThat(result.iterator().next(), instanceOf(DummyMappedType.class));
    }

    @Test
    public void testDetermineModelTypesWithMapperDelegates() throws Exception {
        IElementDefinitionAccessor dummyElement = Mockito.mock(IElementDefinitionAccessor.class);
        Function<URI, Optional<TypeName>> mapper = uri -> Optional.of(TypeName.get(Integer.class));
        ImmutableCollection<IMappedType> result = selector.determineModelTypes(dummyElement, mapper);
        assertThat(result, hasSize(1));
        assertThat(result.iterator().next(), instanceOf(DummyMappedType.class));
    }

    @Test
    public void testGetPrimitiveTypeDelegates() {
        TypeName tn = selector.getPrimitiveType(PrimitiveDatatype.STRING);
        assertEquals(TypeName.get(String.class), tn);
    }

    @Test
    public void testGetConfigurationTypeDelegates() {
        assertEquals(TypeName.get(String.class), selector.getConfigurationType());
    }

    @Test
    public void testGetBackboneElementTypeDelegates() {
        assertEquals(TypeName.get(String.class), selector.getBackboneElementType());
    }

    @Test
    public void testGetExtensionTypeDelegates() {
        assertEquals(TypeName.get(String.class), selector.getExtensionType());
    }

    @Test
    public void testGetBaseTypeDelegates() {
        assertEquals(TypeName.get(String.class), selector.getBaseType());
    }

    @Test
    public void testGetGenericTypeDelegates() {
        assertEquals(TypeName.get(String.class), selector.getGenericType());
    }

    @Test
    public void testGetCodingTypeDelegates() {
        assertEquals(TypeName.get(String.class), selector.getCodingType());
    }

    @Test
    public void testGetPropertyTypeDelegates() {
        assertEquals(TypeName.get(String.class), selector.getPropertyType());
    }

    @Test
    public void testIsDerivedFromPrimitiveTypeDelegates() {
        assertTrue(selector.isDerivedFromPrimitiveType(TypeName.get(Integer.class)));
    }

    @Test
    public void testGetBaseCastingMethodDelegates() {
        Optional<String> method = selector.getBaseCastingMethod(TypeName.get(Long.class));
        assertTrue(method.isPresent());
        assertEquals("castMethod", method.get());
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReferenceDelegates() throws Exception {
        URI result = selector.makeAbsoluteStructureDefinitionReference("Patient");
        assertEquals(new URI("http://dummy.org/Patient"), result);
    }

    @Test
    public void testMakeAbsoluteValueSetReferenceDelegates() throws Exception {
        URI result = selector.makeAbsoluteValueSetReference("vs1");
        assertEquals(new URI("http://dummy.org/valueset/vs1"), result);
    }

    @Test
    public void testDeterminePrimitiveTypeDelegates() {
        Optional<TypeName> tn = selector.determinePrimitiveType(TypeName.get(Double.class));
        assertTrue(tn.isPresent());
        assertEquals(TypeName.get(String.class), tn.get());
    }

    /* --------------------------------------------------------------------- *
     *  Edge‑case / exceptional behaviour tests.
     * --------------------------------------------------------------------- */

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testUnsupportedFhirVersionThrows() throws Exception {
        // R5 is not handled by the switch‑statement inside LocatorSelector.
        SimpleContextProvider unsupportedProvider =
                new SimpleContextProvider(de.fhlintstone.accessors.FhirVersionEnum.R5);
        LocatorSelector sel = new LocatorSelector(unsupportedProvider);
        // Force supplier initialisation by calling any method.
        sel.getBaseType();
    }

    @Test(expected = java.util.NoSuchElementException.class)
    public void testMissingFhirVersionThrows() throws Exception {
        SimpleContextProvider emptyProvider = new SimpleContextProvider(null);
        LocatorSelector sel = new LocatorSelector(emptyProvider);
        // The supplier will call getFhirVersion().orElseThrow()
        sel.getBaseType();
    }

    @Test
    public void testDetermineTypeNullArgument() throws Exception {
        try {
            selector.determineType(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected – DummyFrameworkLocator does not guard against null, so NPE bubbles up.
        }
    }

    @Test
    public void testMakeAbsoluteStructureDefinitionReferenceInvalidUri() throws Exception {
        // Replace dummy locator with one that deliberately throws URISyntaxException.
        IFrameworkTypeLocator badLocator = new IFrameworkTypeLocator() {
            @Override public Optional<TypeName> determineType(URI r) { return Optional.empty(); }
            @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor e) { return ImmutableList.of(); }
            @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor e, Function<URI, Optional<TypeName>> f) { return ImmutableList.of(); }
            @Override public TypeName getPrimitiveType(PrimitiveDatatype t) { return TypeName.get(Object.class); }
            @Override public TypeName getConfigurationType() { return TypeName.get(Object.class); }
            @Override public TypeName getBackboneElementType() { return TypeName.get(Object.class); }
            @Override public TypeName getExtensionType() { return TypeName.get(Object.class); }
            @Override public TypeName getBaseType() { return TypeName.get(Object.class); }
            @Override public TypeName getGenericType() { return TypeName.get(Object.class); }
            @Override public TypeName getCodingType() { return TypeName.get(Object.class); }
            @Override public TypeName getPropertyType() { return TypeName.get(Object.class); }
            @Override public boolean isDerivedFromPrimitiveType(TypeName t) { return false; }
            @Override public Optional<String> getBaseCastingMethod(TypeName t) { return Optional.empty(); }
            @Override public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
                throw new URISyntaxException(reference, "invalid");
            }
            @Override public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
                throw new URISyntaxException(reference, "invalid");
            }
            @Override public Optional<TypeName> determinePrimitiveType(TypeName f) { return Optional.empty(); }
        };
        // inject this bad locator
        java.lang.reflect.Field field = LocatorSelector.class.getDeclaredField("locatorSupplier");
        field.setAccessible(true);
        field.set(selector, com.google.common.base.Suppliers.ofInstance(badLocator));

        try {
            selector.makeAbsoluteStructureDefinitionReference("::bad::");
            fail("Expected URISyntaxException");
        } catch (URISyntaxException e) {
            assertThat(e.getMessage(), containsString("invalid"));
        }
    }
}
