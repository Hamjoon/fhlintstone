package de.fhlintstone.accessors.implementations;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.IElementDefinitionBindingComponentAccessor;
import de.fhlintstone.accessors.model.IElementTypeRefComponentAccessor;
import de.fhlintstone.accessors.model.ITypeAccessor;


import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import com.google.common.collect.ImmutableCollection;
import com.palantir.javapoet.TypeName;
import ca.uhn.fhir.context.FhirVersionEnum;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.function.Function;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LocatorSelector}.
 *
 * <p>Because the concrete {@code FrameworkTypeLocatorR4} implementation is not part of the
 * public test surface, the tests concentrate on the behaviour of {@code LocatorSelector}
 * when the underlying {@link IFrameworkTypeLocator} cannot be instantiated.  This is
 * exercised by providing a custom {@link IContextProvider} that returns a FHIR version
 * which is not supported by the selector (any version other than {@code R4}).  In that
 * situation the selector is expected to throw {@link UnsupportedFHIRVersionException}
 * during the first call to any delegated method.</p>
 *
 * <p>In addition to the “unsupported version” path we also verify the handling of
 * edge‑case arguments such as {@code null} values and empty {@link Optional}s.</p>
 */
public class LocatorSelectorTest {

    /** Minimal {@link IContextProvider} implementation used to drive the selector. */
    private static final class TestContextProvider implements IContextProvider {
        private final Optional<FhirVersionEnum> version;

        TestContextProvider(FhirVersionEnum version) {
            this.version = Optional.ofNullable(version);
        }

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            return version;
        }

        // The remaining methods are not required for the current test suite.
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<?> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public Optional<?> getElementDefinition(Class<? extends de.fhlintstone.accessors.IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public Optional<?> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public Optional<?> getResourceDefinition(de.fhlintstone.accessors.IBaseResource theResource) { throw new UnsupportedOperationException(); }
    }

    /**
     * Helper that creates a {@link LocatorSelector} wired with a context provider that
     * returns the supplied {@code version}.  If {@code version} is {@code null} the
     * provider returns {@link Optional#empty()}, which triggers a {@code NoSuchElementException}
     * when the selector attempts to obtain the version.
     */
    private static LocatorSelector createSelector(FhirVersionEnum version) {
        IContextProvider ctx = new TestContextProvider(version);
        return new LocatorSelector(ctx);
    }

    /** --------------------------------------------------------------------- *
     *  1.  Basic construction test                                            *
     *  --------------------------------------------------------------------- */
    @Test
    public void constructor_createsInstance() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        assertNotNull("LocatorSelector should be instantiated", selector);
    }

    /** --------------------------------------------------------------------- *
     *  2.  Unsupported version – supplier throws the expected exception     *
     *  --------------------------------------------------------------------- */
    @Test(expected = UnsupportedFHIRVersionException.class)
    public void determineType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.DSTU3); // any non‑R4 version
        selector.determineType(URI.create("http://example.org/StructureDefinition/Foo"));
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void determineModelTypes_unsupportedVersion_throwsException() throws Exception {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4B);
        selector.determineModelTypes(new DummyElementDefinitionAccessor());
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void determineModelTypesWithMapper_unsupportedVersion_throwsException() throws Exception {
        LocatorSelector selector = createSelector(FhirVersionEnum.R5);
        Function<URI, Optional<TypeName>> mapper = uri -> Optional.empty();
        selector.determineModelTypes(new DummyElementDefinitionAccessor(), mapper);
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getPrimitiveType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4B);
        selector.getPrimitiveType(PrimitiveDatatype.STRING);
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getConfigurationType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R5);
        selector.getConfigurationType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getBackboneElementType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.DSTU3);
        selector.getBackboneElementType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getExtensionType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4B);
        selector.getExtensionType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getBaseType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R5);
        selector.getBaseType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getGenericType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.DSTU3);
        selector.getGenericType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getCodingType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4B);
        selector.getCodingType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getPropertyType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R5);
        selector.getPropertyType();
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void isDerivedFromPrimitiveType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.DSTU3);
        selector.isDerivedFromPrimitiveType(TypeName.get(String.class));
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void getBaseCastingMethod_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4B);
        selector.getBaseCastingMethod(TypeName.get(Integer.class));
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void makeAbsoluteStructureDefinitionReference_unsupportedVersion_throwsException() throws URISyntaxException {
        LocatorSelector selector = createSelector(FhirVersionEnum.R5);
        selector.makeAbsoluteStructureDefinitionReference("StructureDefinition/Patient");
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void makeAbsoluteValueSetReference_unsupportedVersion_throwsException() throws URISyntaxException {
        LocatorSelector selector = createSelector(FhirVersionEnum.DSTU3);
        selector.makeAbsoluteValueSetReference("ValueSet/ObservationCodes");
    }

    @Test(expected = UnsupportedFHIRVersionException.class)
    public void determinePrimitiveType_unsupportedVersion_throwsException() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4B);
        selector.determinePrimitiveType(TypeName.get(Long.class));
    }

    /** --------------------------------------------------------------------- *
     *  3.  Edge‑case argument handling (null arguments)                       *
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void determineType_nullUri_throwsNPE() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        selector.determineType(null);
    }

    @Test(expected = NullPointerException.class)
    public void determineModelTypes_nullElement_throwsNPE() throws Exception {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        selector.determineModelTypes(null);
    }

    @Test(expected = NullPointerException.class)
    public void determineModelTypesWithMapper_nullMapper_throwsNPE() throws Exception {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        selector.determineModelTypes(new DummyElementDefinitionAccessor(), null);
    }

    @Test(expected = NullPointerException.class)
    public void getPrimitiveType_nullDatatype_throwsNPE() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        selector.getPrimitiveType(null);
    }

    @Test(expected = NullPointerException.class)
    public void makeAbsoluteStructureDefinitionReference_nullString_throwsNPE() throws URISyntaxException {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        selector.makeAbsoluteStructureDefinitionReference(null);
    }

    @Test(expected = NullPointerException.class)
    public void makeAbsoluteValueSetReference_nullString_throwsNPE() throws URISyntaxException {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        selector.makeAbsoluteValueSetReference(null);
    }

    @Test(expected = NullPointerException.class)
    public void getBaseCastingMethod_nullTarget_throwsNPE() {
        LocatorSelector selector = createSelector(FhirVersionEnum.R4);
        selector.getBaseCastingMethod(null);
    }

    /** --------------------------------------------------------------------- *
     *  4.  Empty version handling – supplier throws NoSuchElementException   *
     *  --------------------------------------------------------------------- */
    @Test(expected = java.util.NoSuchElementException.class)
    public void determineType_noVersionProvided_throwsNoSuchElementException() {
        LocatorSelector selector = createSelector(null); // provider returns Optional.empty()
        selector.determineType(URI.create("http://example.org/StructureDefinition/Foo"));
    }

    /** --------------------------------------------------------------------- *
     *  Helper dummy implementation of {@link IElementDefinitionAccessor}.    *
     *  Only the methods required for compilation are stubbed.                 *
     *  --------------------------------------------------------------------- */
    private static final class DummyElementDefinitionAccessor implements IElementDefinitionAccessor {
        @Override public Optional<String> getId() { return Optional.empty(); }
        @Override public Optional<String> getPath() { return Optional.empty(); }
        @Override public Optional<Integer> getMin() { return Optional.empty(); }
        @Override public Optional<String> getMax() { return Optional.empty(); }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public Optional<String> getShort() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getFixed() { return Optional.empty(); }
        @Override public Optional<ITypeAccessor> getPattern() { return Optional.empty(); }
        @Override public Optional<IElementDefinitionBindingComponentAccessor> getBinding() { return Optional.empty(); }
        @Override public com.google.common.collect.ImmutableList<IElementTypeRefComponentAccessor> getType() { return com.google.common.collect.ImmutableList.of(); }
        // Methods inherited from IBackboneTypeAccessor are not needed for the tests.
    }
}
