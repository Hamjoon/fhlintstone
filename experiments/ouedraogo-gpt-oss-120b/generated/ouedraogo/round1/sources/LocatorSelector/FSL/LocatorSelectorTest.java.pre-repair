package de.fhlintstone.accessors.implementations;

import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.process.IContextProvider;
import com.palantir.javapoet.TypeName;
import ca.uhn.fhir.context.FhirVersionEnum;
import java.net.URI;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocatorSelectorTest {

    /**
     * Minimal concrete {@link IContextProvider} used for the tests.
     * It returns a pre‑configured {@link FhirVersionEnum} and counts how many
     * times {@code getFhirVersion()} is invoked – this allows us to verify that
     * the {@code Supplier} inside {@link LocatorSelector} is memoized.
     */
    private static class TestContextProvider implements IContextProvider {
        private final FhirVersionEnum version;
        private int getFhirVersionCalls = 0;

        TestContextProvider(FhirVersionEnum version) {
            this.version = version;
        }

        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            getFhirVersionCalls++;
            return Optional.ofNullable(version);
        }

        // The remaining methods are not needed for the current test suite.
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) { throw new UnsupportedOperationException(); }
        @Override public de.fhlintstone.accessors.IParser newJsonParser() { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhlintstone.accessors.model.IBase> theElementType) { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) { throw new UnsupportedOperationException(); }
        @Override public Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(de.fhlintstone.accessors.model.IBaseResource theResource) { throw new UnsupportedOperationException(); }

        int getGetFhirVersionCalls() {
            return getFhirVersionCalls;
        }
    }

    /**
     * Verify that when the context provides the supported R4 version the
     * selector delegates to the concrete {@code FrameworkTypeLocatorR4} without
     * throwing an {@link UnsupportedFHIRVersionException}.
     */
    @Test
    public void testDelegateToR4LocatorDoesNotThrow() throws Exception {
        IContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);

        // The concrete locator’s behaviour is not under test – we only need to
        // ensure that the call completes and returns a non‑null Optional.
        Optional<TypeName> result = selector.determineType(URI.create("http://example.org"));
        assertNotNull("Resulting Optional must not be null", result);
    }

    /**
     * The supplier that creates the concrete locator is memoized. The first
     * call should trigger a single invocation of {@code getFhirVersion()}; all
     * subsequent calls must not invoke it again.
     */
    @Test
    public void testLocatorSupplierIsMemoized() throws Exception {
        TestContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);

        // First delegated call – supplier is executed.
        selector.getBaseType();
        assertEquals("Supplier should have been executed exactly once",
                1, ctx.getGetFhirVersionCalls());

        // Second delegated call – supplier must not be executed again.
        selector.getBaseType();
        assertEquals("Supplier must not be re‑executed on subsequent calls",
                1, ctx.getGetFhirVersionCalls());
    }

    /**
     * When the context reports an unsupported FHIR version the selector must
     * throw {@link UnsupportedFHIRVersionException}. The exception is thrown
     * from the memoized supplier, therefore any delegated method triggers it.
     */
    @Test(expected = UnsupportedFHIRVersionException.class)
    public void testUnsupportedVersionThrowsException() throws Exception {
        // DSTU2 is not handled by the switch‑statement in LocatorSelector.
        IContextProvider ctx = new TestContextProvider(FhirVersionEnum.DSTU2);
        LocatorSelector selector = new LocatorSelector(ctx);

        // Any method that forces the supplier to be evaluated will cause the
        // exception to be thrown.
        selector.getConfigurationType();
    }

    /**
     * Exercise a few additional delegated methods to increase coverage.
     * The calls are expected to succeed (i.e. not throw) when the R4 version
     * is supplied. The concrete return values are not asserted because they
     * depend on the actual {@code FrameworkTypeLocatorR4} implementation.
     */
    @Test
    public void testVariousDelegatedMethodsWithR4() throws Exception {
        IContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);

        // No exception should be thrown for any of the following calls.
        selector.getBackboneElementType();
        selector.getExtensionType();
        selector.getCodingType();
        selector.getPropertyType();
        selector.isDerivedFromPrimitiveType(TypeName.get(String.class));
        selector.getBaseCastingMethod(TypeName.get(Integer.class));
        selector.makeAbsoluteStructureDefinitionReference("StructureDefinition/Patient");
        selector.makeAbsoluteValueSetReference("ValueSet/administrative-gender");
        selector.determinePrimitiveType(TypeName.get(Boolean.class));
    }

    /**
     * Verify that the private {@code contextProvider} field is correctly set
     * by the constructor. Access is performed via reflection because the getter
     * is private (generated by Lombok).
     */
    @Test
    public void testConstructorStoresContextProvider() throws Exception {
        IContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);

        java.lang.reflect.Field field = LocatorSelector.class.getDeclaredField("contextProvider");
        field.setAccessible(true);
        Object stored = field.get(selector);
        assertSame("Constructor must store the supplied IContextProvider", ctx, stored);
    }
}
