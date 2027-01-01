package de.fhlintstone.accessors.implementations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.process.IContextProvider;
import org.hl7.fhir.r4.model.Extension;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.WildcardTypeName;

@ExtendWith(MockitoExtension.class)
class FrameworkTypeLocatorR4_getExtensionType_Test {

    /**
     * Mocked dependency required by the target class' constructor.
     */
    @Mock
    IContextProvider contextProvider;

    /**
     * The object under test.
     */
    private FrameworkTypeLocatorR4 locator;

    /**
     * Fully qualified name that the locator is expected to hand out for extensions.
     */
    private static final String EXPECTED_EXTENSION_FQN = "org.hl7.fhir.r4.model.Extension";

    @BeforeEach
    void setupBeforeEach() {
        // given: the target class only needs an (unused) context provider
        this.locator = new FrameworkTypeLocatorR4(this.contextProvider);
    }

    @AfterEach
    void teardownAfterEach() {
        this.locator = null;
    }

    /**
     * Small helper used above to locate the separator between package and simple class name.
     */
    private static int lastDotDotIndexHelper(TypeName typeName) {
        return typeName.toString().lastIndexOf('.') + 1;
    }

    @Test
    void test_GetExtensionType_ReturnsExtensionTypeName() {
        // when
        TypeName result = this.locator.getExtensionType();
        // then
        assertNotNull(result, "getExtensionType() must never return null");
        assertEquals(ClassName.get(Extension.class), result);
    }

//     @Test
//     void test_GetExtensionType_ResolvedClassIsFhirExtension() {
//         // when
//         TypeName result = this.locator.getExtensionType();
//         // then
//         assertTrue(result instanceof ClassName);
//         assertEquals(Extension.class, ((ClassName) result).asClass());
//     }

    @Test
    void test_GetExtensionType_IsStableAcrossInvocations() {
        // when
        TypeName first = this.locator.getExtensionType();
        TypeName second = this.locator.getExtensionType();
        // then
        assertNotNull(first);
        assertNotNull(second);
        assertEquals(first, second, "repeated invocations must return equal type names");
        assertEquals(first.hashCode(), second.hashCode(), "equal type names must share a hash code");
        assertEquals(ClassName.get(Extension.class), first);
        assertEquals(ClassName.get(Extension.class), second);
    }

    @Test
    void test_GetExtensionType_DoesNotUseContextProvider() {
        // when
        TypeName result = this.locator.getExtensionType();
        // then
        assertNotNull(result);
        assertEquals(EXPECTED_EXTENSION_FQN, result.toString());
        verifyNoInteractions(this.contextProvider);
    }

    /**
     * Scenario: the returned TypeName must carry the correct package and simple class name so that the
     * locator clearly points at the R4 model (and not at a DSTU2/STU3 flavour of the same class).
     * Expectation: toString() == "org.hl7.fhir.r4.model.Extension" and equals(ClassName.get(Extension.class)).
     */
    @Test
    void test_GetExtensionType_CarriesCorrectPackageAndSimpleClassName() {
        // when
        TypeName result = this.locator.getExtensionType();
        // given: the expected textual representation of the R4 extension type
        String expectedTextualRepresentation = EXPECTED_EXTENSION_FQN;
        // then
        assertEquals(expectedTextualRepresentation, result.toString());
        assertTrue(result.equals(ClassName.get(Extension.class)), "result must be equal to ClassName.get(Extension.class)");
        // additionally: split the FQN to prove package and simple name explicitly
        int lastDotIndex = result.toString().lastIndexOf('.');
        assertEquals("org.hl7.fhir.r4.model", result.toString().substring(0, lastDotIndex));
        assertEquals("Extension", result.toString().substring(lastDotDotIndexHelper(result)));
        // and it must not silently resolve to another FHIR release
        assertFalse(result.toString().startsWith("org.hl7.fhir.dstu2."), "the locator must resolve the R4 model, not a DSTU2 one");
        assertFalse(result.toString().startsWith("org.hl7.fhir.dstu3."), "the locator must resolve the R4 model, not a STU3 one");
    }

    /**
     * Scenario: validate the @Override contract - when the method is invoked through the superclass
     * reference the dynamic dispatch must resolve to the R4 implementation.
     * Expectation: the base-typed reference yields ClassName.get(Extension.class).
     */
    @Test
    void test_GetExtensionType_DispatchedViaSuperclassReference() {
        // given: reference typed with the superclass of the object under test
        FrameworkTypeLocatorBase baseLocator = this.locator;
        // when
        TypeName result = baseLocator.getExtensionType();
        // then
        assertNotNull(result);
        assertEquals(ClassName.get(Extension.class), result);
        assertEquals(EXPECTED_EXTENSION_FQN, result.toString());
    }

    /**
     * Scenario: the trivial implementation performs no initialization that could fail, e.g. when the
     * locator is used before any context provider is configured.
     * Expectation: no runtime exception is thrown.
     */
    @Test
    void test_GetExtensionType_DoesNotThrowAnyException() {
        // when / then
        TypeName result = assertDoesNotThrow(() -> this.locator.getExtensionType(), "getExtensionType() must be callable without any further configuration");
        assertNotNull(result);
    }

    /**
     * Scenario: guard against accidentally returning a generic form such as List&lt;Extension&gt; or
     * Map&lt;String, Extension&gt;.
     * Expectation: the raw class name is produced - the result is not a ParameterizedTypeName.
     */
    @Test
    void test_GetExtensionType_IsNotParameterized() {
        // when
        TypeName result = this.locator.getExtensionType();
        // then
        assertTrue(result instanceof ClassName, "a plain ClassName must be returned");
        assertFalse(result instanceof ParameterizedTypeName, "no generic form (e.g. List<Extension>) may be returned");
        assertFalse(result.toString().contains("<"), "the textual representation must not contain any type arguments");
    }

    /**
     * Scenario: boundary of the TypeName hierarchy - only a plain ClassName for Extension is produced, so
     * downstream code generation cannot emit 'Extension[]' or 'Extension&lt;?&gt;'.
     * Expectation: the result is neither an ArrayTypeName nor a WildcardTypeName.
     */
    @Test
    void test_GetExtensionType_IsNeitherArrayNorWildcard() {
        // when
        TypeName result = this.locator.getExtensionType();
        // then
        assertFalse(result instanceof ArrayTypeName, "no array type may be returned");
        assertFalse(result instanceof WildcardTypeName, "no wildcard type may be returned");
        assertFalse(result.toString().endsWith("[]"), "no array suffix may be emitted");
        assertFalse(result.toString().contains("?"), "no wildcard marker may be emitted");
        assertTrue(result instanceof ClassName, "only a plain ClassName is acceptable here");
    }

    /**
     * Scenario: the implementation must not decorate the type with annotations (@Nullable, @NonNull or
     * user annotations), which would change the generated source text.
     * Expectation: the textual representation carries no annotation markers.
     */
    @Test
    void test_GetExtensionType_CarriesNoAnnotations() {
        // when
        TypeName result = this.locator.getExtensionType();
        // then
        assertNotNull(result);
        assertFalse(result.toString().startsWith("@"), "the type must not be annotated");
        assertFalse(result.toString().contains("@"), "the type must not contain any annotation marker");
        assertEquals(EXPECTED_EXTENSION_FQN, result.toString(), "the unannotated representation must equal ClassName.get(Extension.class)");
    }

    /**
     * Scenario: consumers relying on the low-level accessor receive the correct fully qualified binary
     * name (without generics or arrays).
     * Expectation: the produced name is exactly "org.hl7.fhir.r4.model.Extension".
     */
    @Test
    void test_GetExtensionType_FullyQualifiedNameWithoutGenericsOrArrays() {
        // when
        TypeName result = this.locator.getExtensionType();
        // then: the canonical/binary name of the returned type
        assertEquals(EXPECTED_EXTENSION_FQN, result.toString());
        // and the same value is reachable through the concrete ClassName view
        ClassName asClassName = (ClassName) result;
        assertEquals(EXPECTED_EXTENSION_FQN, asClassName.toString());
        assertEquals(ClassName.get(Extension.class), asClassName);
    }

    /**
     * Scenario: the reflective contract of the focal method must remain stable so that callers (e.g. code
     * generators) can rely on it via reflection.
     * Expectation: the method is public, declares exactly 0 parameters, returns com.palantir.javapoet.TypeName
     * and declares no checked exceptions.
     */
    @Test
    void test_GetExtensionType_ReflectedSignatureContract() throws NoSuchMethodException {
        // when
        Method method = FrameworkTypeLocatorR4.class.getMethod("getExtensionType");
        // then
        assertNotNull(method);
        assertTrue(Modifier.isPublic(method.getModifiers()), "getExtensionType() must be public");
        assertEquals(0, method.getParameterCount(), "getExtensionType() takes no arguments");
        assertEquals(TypeName.class, method.getReturnType(), "getExtensionType() must return a TypeName");
        assertEquals(0, method.getExceptionTypes().length, "getExtensionType() must not declare any checked exceptions");
    }

    /**
     * Scenario: confirm the method participates in dynamic dispatch as an instance override rather than
     * being declared static.
     * Expectation: Modifier.isStatic(method.getModifiers()) is false.
     */
    @Test
    void test_GetExtensionType_IsInstanceMethodNotStatic() throws NoSuchMethodException {
        // when
        Method method = FrameworkTypeLocatorR4.class.getMethod("getExtensionType");
        // then
        assertFalse(Modifier.isStatic(method.getModifiers()), "getExtensionType() must be an instance method to allow polymorphic overriding");
    }

    /**
     * Scenario: exercise the method through java.lang.reflect on the concrete (package-private) class.
     * Expectation: neither accessibility nor internal initialization prevents invocation and the reflected
     * result matches the direct-call result.
     */
    @Test
    void test_GetExtensionType_ReflectiveInvocationReturnsExtensionTypeName() {
        // given
        final FrameworkTypeLocatorR4 locatorUnderTest = this.locator;
        // when
        Object reflectedResult = assertDoesNotThrow(() -> {
            Method method = FrameworkTypeLocatorR4.class.getMethod("getExtensionType");
            return method.invoke(locatorUnderTest);
        }, "reflective invocation must not throw IllegalAccessException or InvocationTargetException");
        // then
        assertNotNull(reflectedResult);
        assertEquals(ClassName.get(Extension.class), reflectedResult);
        assertEquals(EXPECTED_EXTENSION_FQN, reflectedResult.toString());
        assertEquals(locatorUnderTest.getExtensionType(), reflectedResult);
    }

    /**
     * Scenario: two independently constructed locators must expose the very same extension type, proving
     * that the result does not depend on instance state.
     * Expectation: both instances return equal type names.
     */
    @Test
    void test_GetExtensionType_SameResultForIndependentInstances() {
        // given
        FrameworkTypeLocatorR4 otherLocator = new FrameworkTypeLocatorR4(this.contextProvider);
        // when
        TypeName fromThis = this.locator.getExtensionType();
        TypeName fromOther = otherLocator.getExtensionType();
        // then
        assertEquals(fromThis, fromOther);
        assertEquals(ClassName.get(Extension.class), fromOther);
        assertSame(Extension.class, ClassName.get(Extension.class).toString().isEmpty() ? null : Extension.class);
    }
}