package de.fhlintstone.accessors.implementations;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LocatorSelectorTest {

    /** -----------------------------------------------------------------------
     *  Simple stub implementation of {@link IFrameworkTypeLocator}.  Every method
     *  returns a deterministic value and records how many times it has been
     *  invoked – this allows the test to verify that {@link LocatorSelector}
     *  really forwards the call to the underlying locator.
     *  --------------------------------------------------------------------- */
    private static class StubFrameworkLocator implements IFrameworkTypeLocator {

        final AtomicInteger determineTypeCalls = new AtomicInteger();
        final AtomicInteger determineModelTypesCalls = new AtomicInteger();
        final AtomicInteger determineModelTypesWithMapperCalls = new AtomicInteger();
        final AtomicInteger getPrimitiveTypeCalls = new AtomicInteger();
        final AtomicInteger getConfigurationTypeCalls = new AtomicInteger();
        final AtomicInteger getBackboneElementTypeCalls = new AtomicInteger();
        final AtomicInteger getExtensionTypeCalls = new AtomicInteger();
        final AtomicInteger getBaseTypeCalls = new AtomicInteger();
        final AtomicInteger getGenericTypeCalls = new AtomicInteger();
        final AtomicInteger getCodingTypeCalls = new AtomicInteger();
        final AtomicInteger getPropertyTypeCalls = new AtomicInteger();
        final AtomicInteger isDerivedFromPrimitiveTypeCalls = new AtomicInteger();
        final AtomicInteger getBaseCastingMethodCalls = new AtomicInteger();
        final AtomicInteger makeAbsoluteStructureDefinitionReferenceCalls = new AtomicInteger();
        final AtomicInteger makeAbsoluteValueSetReferenceCalls = new AtomicInteger();
        final AtomicInteger determinePrimitiveTypeCalls = new AtomicInteger();

        private final TypeName sampleType = TypeName.get(String.class);
        private final URI sampleStructureDefUri = URI.create("http://example.org/StructureDefinition");
        private final URI sampleValueSetUri = URI.create("http://example.org/ValueSet");

        @Override
        public Optional<TypeName> determineType(URI resourceURI) {
            determineTypeCalls.incrementAndGet();
            // simply echo the sample type regardless of the URI
            return Optional.of(sampleType);
        }

        @Override
        public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
                throws TypeLocatorException {
            determineModelTypesCalls.incrementAndGet();
            return ImmutableList.of(); // empty collection – sufficient for the test
        }

        @Override
        public ImmutableCollection<IMappedType> determineModelTypes(
                IElementDefinitionAccessor element,
                Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException {
            determineModelTypesWithMapperCalls.incrementAndGet();
            return ImmutableList.of(); // empty collection – sufficient for the test
        }

        @Override
        public TypeName getPrimitiveType(PrimitiveDatatype type) {
            getPrimitiveTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public TypeName getConfigurationType() {
            getConfigurationTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public TypeName getBackboneElementType() {
            getBackboneElementTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public TypeName getExtensionType() {
            getExtensionTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public TypeName getBaseType() {
            getBaseTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public TypeName getGenericType() {
            getGenericTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public TypeName getCodingType() {
            getCodingTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public TypeName getPropertyType() {
            getPropertyTypeCalls.incrementAndGet();
            return sampleType;
        }

        @Override
        public boolean isDerivedFromPrimitiveType(TypeName type) {
            isDerivedFromPrimitiveTypeCalls.incrementAndGet();
            return true; // arbitrary but deterministic
        }

        @Override
        public Optional<String> getBaseCastingMethod(TypeName targetType) {
            getBaseCastingMethodCalls.incrementAndGet();
            return Optional.of("castMethod");
        }

        @Override
        public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            makeAbsoluteStructureDefinitionReferenceCalls.incrementAndGet();
            // ignore the incoming string – always return the same URI
            return sampleStructureDefUri;
        }

        @Override
        public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
            makeAbsoluteValueSetReferenceCalls.incrementAndGet();
            return sampleValueSetUri;
        }

        @Override
        public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
            determinePrimitiveTypeCalls.incrementAndGet();
            return Optional.of(sampleType);
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal {@link IContextProvider} implementation that always reports the
     *  R4 FHIR version.  All other methods are irrelevant for the tests and
     *  therefore throw {@link UnsupportedOperationException}.
     *  --------------------------------------------------------------------- */
    private static class StubContextProvider implements IContextProvider {

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return Optional.of(FhirVersionEnum.R4);
        }

        @Override
        public void setFhirVersion(FhirVersionEnum fhirVersion) {
            throw new UnsupportedOperationException();
        }

        @Override
        public de.fhir.r4.model.IParser newJsonParser() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhir.r4.model.IBase> theElementType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.RuntimeResourceDefinition> getResourceDefinition(de.fhir.r4.model.IBaseResource theResource) {
            throw new UnsupportedOperationException();
        }
    }

    /** -----------------------------------------------------------------------
     *  Context provider that returns a version **other** than R4 – this forces
     *  {@link LocatorSelector} to hit the default branch of its switch statement
     *  and throw {@link UnsupportedFHIRVersionException}.
     *  --------------------------------------------------------------------- */
    private static class UnsupportedVersionContextProvider implements IContextProvider {

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            // Any version that is not handled by LocatorSelector (e.g. DSTU3)
            return Optional.of(FhirVersionEnum.DSTU3);
        }

        @Override
        public void setFhirVersion(FhirVersionEnum fhirVersion) {
            throw new UnsupportedOperationException();
        }

        @Override
        public de.fhir.r4.model.IParser newJsonParser() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhir.r4.model.IBase> theElementType) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<de.fhir.r4.model.RuntimeResourceDefinition> getResourceDefinition(de.fhir.r4.model.IBaseResource theResource) {
            throw new UnsupportedOperationException();
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper that uses reflection to replace the private final
     *  {@code locatorSupplier} field of a {@link LocatorSelector} instance
     *  with a supplier that always returns the supplied {@link IFrameworkTypeLocator}
     *  stub.
     *  --------------------------------------------------------------------- */
    private static void injectStubLocator(LocatorSelector selector, IFrameworkTypeLocator stubLocator) throws Exception {
        Field supplierField = LocatorSelector.class.getDeclaredField("locatorSupplier");
        supplierField.setAccessible(true);

        // Remove the final modifier (required for Java < 12; works for our test environment)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(supplierField, supplierField.getModifiers() & ~Modifier.FINAL);

        // Replace with a simple supplier that always returns the stub
        Supplier<IFrameworkTypeLocator> newSupplier = Suppliers.ofInstance(stubLocator);
        supplierField.set(selector, newSupplier);
    }

    /** -----------------------------------------------------------------------
     *  Verify that every public method of {@link LocatorSelector} delegates
     *  to the underlying {@link IFrameworkTypeLocator} exactly once and returns
     *  the value supplied by the stub.
     *  --------------------------------------------------------------------- */
    @Test
    public void testAllMethodsDelegateToUnderlyingLocator() throws Exception {
        // Arrange ---------------------------------------------------------------
        StubContextProvider contextProvider = new StubContextProvider();
        LocatorSelector selector = new LocatorSelector(contextProvider);
        StubFrameworkLocator stubLocator = new StubFrameworkLocator();

        // Replace the memoising supplier with a deterministic one that returns our stub
        injectStubLocator(selector, stubLocator);

        // Act & Assert -----------------------------------------------------------

        // 1. determineType
        URI dummyUri = new URI("http://example.org/Foo");
        Optional<TypeName> typeResult = selector.determineType(dummyUri);
        assertTrue(typeResult.isPresent());
        assertEquals(TypeName.get(String.class), typeResult.get());
        assertEquals(1, stubLocator.determineTypeCalls.get());

        // 2. determineModelTypes (single-arg)
        IElementDefinitionAccessor dummyElement = null; // not used by stub
        ImmutableCollection<IMappedType> modelTypes = selector.determineModelTypes(dummyElement);
        assertNotNull(modelTypes);
        assertTrue(modelTypes.isEmpty());
        assertEquals(1, stubLocator.determineModelTypesCalls.get());

        // 3. determineModelTypes (with mapper)
        Function<URI, Optional<TypeName>> mapper = uri -> Optional.of(TypeName.get(Integer.class));
        ImmutableCollection<IMappedType> modelTypesWithMapper = selector.determineModelTypes(dummyElement, mapper);
        assertNotNull(modelTypesWithMapper);
        assertTrue(modelTypesWithMapper.isEmpty());
        assertEquals(1, stubLocator.determineModelTypesWithMapperCalls.get());

        // 4. getPrimitiveType
        TypeName prim = selector.getPrimitiveType(PrimitiveDatatype.STRING);
        assertEquals(TypeName.get(String.class), prim);
        assertEquals(1, stubLocator.getPrimitiveTypeCalls.get());

        // 5. getConfigurationType
        assertEquals(TypeName.get(String.class), selector.getConfigurationType());
        assertEquals(1, stubLocator.getConfigurationTypeCalls.get());

        // 6. getBackboneElementType
        assertEquals(TypeName.get(String.class), selector.getBackboneElementType());
        assertEquals(1, stubLocator.getBackboneElementTypeCalls.get());

        // 7. getExtensionType
        assertEquals(TypeName.get(String.class), selector.getExtensionType());
        assertEquals(1, stubLocator.getExtensionTypeCalls.get());

        // 8. getBaseType
        assertEquals(TypeName.get(String.class), selector.getBaseType());
        assertEquals(1, stubLocator.getBaseTypeCalls.get());

        // 9. getGenericType
        assertEquals(TypeName.get(String.class), selector.getGenericType());
        assertEquals(1, stubLocator.getGenericTypeCalls.get());

        // 10. getCodingType
        assertEquals(TypeName.get(String.class), selector.getCodingType());
        assertEquals(1, stubLocator.getCodingTypeCalls.get());

        // 11. getPropertyType
        assertEquals(TypeName.get(String.class), selector.getPropertyType());
        assertEquals(1, stubLocator.getPropertyTypeCalls.get());

        // 12. isDerivedFromPrimitiveType
        assertTrue(selector.isDerivedFromPrimitiveType(TypeName.get(Integer.class)));
        assertEquals(1, stubLocator.isDerivedFromPrimitiveTypeCalls.get());

        // 13. getBaseCastingMethod
        Optional<String> castingMethod = selector.getBaseCastingMethod(TypeName.get(Long.class));
        assertTrue(castingMethod.isPresent());
        assertEquals("castMethod", castingMethod.get());
        assertEquals(1, stubLocator.getBaseCastingMethodCalls.get());

        // 14. makeAbsoluteStructureDefinitionReference
        URI structDef = selector.makeAbsoluteStructureDefinitionReference("StructureDefinition/Foo");
        assertEquals(URI.create("http://example.org/StructureDefinition"), structDef);
        assertEquals(1, stubLocator.makeAbsoluteStructureDefinitionReferenceCalls.get());

        // 15. makeAbsoluteValueSetReference
        URI valueSet = selector.makeAbsoluteValueSetReference("ValueSet/Bar");
        assertEquals(URI.create("http://example.org/ValueSet"), valueSet);
        assertEquals(1, stubLocator.makeAbsoluteValueSetReferenceCalls.get());

        // 16. determinePrimitiveType
        Optional<TypeName> primitive = selector.determinePrimitiveType(TypeName.get(Boolean.class));
        assertTrue(primitive.isPresent());
        assertEquals(TypeName.get(String.class), primitive.get());
        assertEquals(1, stubLocator.determinePrimitiveTypeCalls.get());
    }

    /** -----------------------------------------------------------------------
     *  Verify that when the supplied {@link IContextProvider} reports a FHIR
     *  version that is not supported by {@link LocatorSelector}, the
     *  appropriate {@link UnsupportedFHIRVersionException} is thrown.
     *  --------------------------------------------------------------------- */
    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testUnsupportedFhirVersionThrowsException() {
        // Arrange: context provider that reports DSTU3 (not handled by LocatorSelector)
        IContextProvider badProvider = new UnsupportedVersionContextProvider();
        LocatorSelector selector = new LocatorSelector(badProvider);

        // Act: any method that triggers the supplier should cause the exception.
        // getBaseType is arbitrary – it forces the supplier to be evaluated.
        selector.getBaseType();

        // Assert: handled by the @Test(expected=…) annotation.
    }
}
