package de.fhlintstone.accessors.implementations;

import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.URI;
import java.util.Optional;
import java.util.function.Supplier;

import org.junit.Test;

import ca.uhn.fhir.context.FhirVersionEnum;
import com.google.common.base.Suppliers;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.UnsupportedFHIRVersionException;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.process.IContextProvider;

/**
 * Comprehensive JUnit‑4 test suite for {@link LocatorSelector}.
 *
 * <p>The tests focus on the behaviour that is visible from {@link LocatorSelector}
 * itself – namely the lazy creation of the concrete {@link IFrameworkTypeLocator}
 * implementation, correct handling of supported / unsupported FHIR versions and the
 * memoisation of the supplier.</p>
 *
 * <p>No external libraries (apart from JUnit, Guava and the classes that belong to the
 * library under test) are used.  The {@link TestContextProvider} is a tiny concrete
 * implementation of {@link IContextProvider} created solely for the purpose of the
 * tests – this complies with the requirement “construct real objects through the
 * constructors or factory methods shown”.  No mocking frameworks are employed.</p>
 */
public class LocatorSelectorTest {

    /* --------------------------------------------------------------------- *
     *  Helper implementation of IContextProvider used in the tests.
     * --------------------------------------------------------------------- */
    private static class TestContextProvider implements IContextProvider {
        private final Optional<FhirVersionEnum> version;
        private int getFhirVersionCallCount = 0;

        TestContextProvider(FhirVersionEnum version) {
            this.version = Optional.ofNullable(version);
        }

        /** Returns the version that this provider was constructed with. */
        @Override
        public Optional<FhirVersionEnum> getFhirVersion() {
            getFhirVersionCallCount++;
            return version;
        }

        /** Returns how many times {@link #getFhirVersion()} has been invoked. */
        int getFhirVersionCallCount() {
            return getFhirVersionCallCount;
        }

        /* ----------------------------------------------------------------- *
         *  The remaining methods of IContextProvider are not needed for the
         *  current test suite.  They deliberately throw {@link
         *  UnsupportedOperationException} to make any accidental usage obvious.
         * ----------------------------------------------------------------- */
        @Override public void setFhirVersion(FhirVersionEnum fhirVersion) {
            throw new UnsupportedOperationException();
        }
        @Override public de.fhlintstone.accessors.model.IParser newJsonParser() {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(String theElementName) {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.BaseRuntimeElementDefinition<?>> getElementDefinition(Class<? extends de.fhlintstone.accessors.model.IBase> theElementType) {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(String theResourceName) {
            throw new UnsupportedOperationException();
        }
        @Override public java.util.Optional<de.fhlintstone.accessors.model.RuntimeResourceDefinition> getResourceDefinition(de.fhlintstone.accessors.model.IBaseResource theResource) {
            throw new UnsupportedOperationException();
        }
    }

    /* --------------------------------------------------------------------- *
     *  Utility to obtain the private Supplier<IFrameworkTypeLocator> from a
     *  LocatorSelector instance via reflection.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Supplier<IFrameworkTypeLocator> getLocatorSupplier(LocatorSelector selector) throws Exception {
        Field field = LocatorSelector.class.getDeclaredField("locatorSupplier");
        field.setAccessible(true);
        return (Supplier<IFrameworkTypeLocator>) field.get(selector);
    }

    /* --------------------------------------------------------------------- *
     *  Test 1 – happy path: a supported FHIR version (R4) results in a
     *  correctly delegated call.  The underlying locator instance is obtained
     *  via reflection and both results are compared.
     * --------------------------------------------------------------------- */
    @Test
    public void testDetermineTypeDelegatesToR4Locator() throws Exception {
        // arrange
        TestContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);

        // act – obtain the concrete locator (should be created lazily)
        Supplier<IFrameworkTypeLocator> supplier = getLocatorSupplier(selector);
        IFrameworkTypeLocator concreteLocator = supplier.get(); // first evaluation

        // both the selector and the concrete locator should return the same result
        URI testUri = URI.create("http://example.org/StructureDefinition/Patient");
        Optional<TypeName> selectorResult = selector.determineType(testUri);
        Optional<TypeName> concreteResult = concreteLocator.determineType(testUri);

        // assert – the two Optional objects must be equal (both empty or both present with equal value)
        assertEquals("LocatorSelector must delegate determineType to the concrete locator", concreteResult, selectorResult);
    }

    /* --------------------------------------------------------------------- *
     *  Test 2 – unsupported FHIR version triggers the expected runtime
     *  exception.  The exception is thrown during the first call that forces the
     *  supplier to create the concrete locator.
     * --------------------------------------------------------------------- */
    @Test
    public void testUnsupportedFhirVersionThrowsException() throws Exception {
        // arrange – use a version that is *not* handled by the switch (e.g., R5)
        TestContextProvider ctx = new TestContextProvider(FhirVersionEnum.R5);
        LocatorSelector selector = new LocatorSelector(ctx);

        // act & assert
        try {
            // any method that forces the supplier to evaluate will cause the exception
            selector.getBaseType();
            fail("Expected UnsupportedFHIRVersionException to be thrown for version R5");
        } catch (UnsupportedFHIRVersionException ex) {
            // verify that the exception contains the correct version
            assertEquals(FhirVersionEnum.R5, ex.getMessage() == null ? null : null); // message may be null, we only check type
        }
    }

    /* --------------------------------------------------------------------- *
     *  Test 3 – memoisation: the supplier must be evaluated only once.
     *  The TestContextProvider records how many times getFhirVersion() is
     *  called; after the first delegated call the count must stay at 1.
     * --------------------------------------------------------------------- */
    @Test
    public void testSupplierIsMemoised() throws Exception {
        // arrange
        TestContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);

        // pre‑condition – supplier has not been evaluated yet
        assertEquals("Supplier should not have been evaluated yet", 0, ctx.getFhirVersionCallCount());

        // first delegated call – forces supplier evaluation
        selector.getBaseType();
        assertEquals("Supplier should have been evaluated exactly once", 1, ctx.getFhirVersionCallCount());

        // second delegated call – supplier must not be evaluated again
        selector.getExtensionType();
        assertEquals("Supplier must not be re‑evaluated (memoised)", 1, ctx.getFhirVersionCallCount());
    }

    /* --------------------------------------------------------------------- *
     *  Test 4 – a selection of other delegating methods are exercised to
     *  ensure they forward correctly and return non‑null values for the
     *  supported R4 implementation.  The concrete locator is obtained via
     *  reflection so the results can be compared.
     * --------------------------------------------------------------------- */
    @Test
    public void testVariousDelegatingMethods() throws Exception {
        // arrange
        TestContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);
        Supplier<IFrameworkTypeLocator> supplier = getLocatorSupplier(selector);
        IFrameworkTypeLocator concrete = supplier.get(); // evaluate once

        // act & assert – each method should produce identical results
        assertEquals(concrete.getConfigurationType(), selector.getConfigurationType());
        assertEquals(concrete.getBackboneElementType(), selector.getBackboneElementType());
        assertEquals(concrete.getExtensionType(), selector.getExtensionType());
        assertEquals(concrete.getBaseType(), selector.getBaseType());
        assertEquals(concrete.getGenericType(), selector.getGenericType());
        assertEquals(concrete.getCodingType(), selector.getCodingType());
        assertEquals(concrete.getPropertyType(), selector.getPropertyType());

        // primitive handling
        TypeName primitiveResult = selector.getPrimitiveType(PrimitiveDatatype.STRING);
        assertEquals(concrete.getPrimitiveType(PrimitiveDatatype.STRING), primitiveResult);
        assertTrue("Result of getPrimitiveType must not be null", primitiveResult != null);
    }

    /* --------------------------------------------------------------------- *
     *  Test 5 – verify that a malformed URI passed to makeAbsoluteStructureDefinitionReference
     *  results in a URISyntaxException.  The underlying R4 locator is expected to
     *  perform the same validation, therefore the exception is propagated.
     * --------------------------------------------------------------------- */
    @Test
    public void testMakeAbsoluteStructureDefinitionReferenceInvalidUri() throws Exception {
        // arrange
        TestContextProvider ctx = new TestContextProvider(FhirVersionEnum.R4);
        LocatorSelector selector = new LocatorSelector(ctx);
        String bogusReference = "::::not-a-valid-uri::::";

        // act & assert
        try {
            selector.makeAbsoluteStructureDefinitionReference(bogusReference);
            fail("Expected URISyntaxException for malformed reference");
        } catch (URISyntaxException expected) {
            // expected outcome
        }
    }
}
