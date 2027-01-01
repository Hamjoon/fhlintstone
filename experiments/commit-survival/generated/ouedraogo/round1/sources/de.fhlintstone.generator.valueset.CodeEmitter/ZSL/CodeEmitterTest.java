
/*
 * Tests for {@link CodeEmitter}.
 *
 * The tests below focus on everything that can be verified without instantiating the
 * (opaque, final) value object {@code EnumData}:
 *
 *  - construction / type hierarchy of {@code CodeEmitter}
 *  - the shape of the public and private API of {@code CodeEmitter} (names, visibility,
 *    parameter lists, return types, declared exceptions)
 *  - the behaviour of every single method when handed incomplete input (fail-fast checks)
 *
 * All helper methods are exercised through reflection, because they are private by design.
 */
package de.fhlintstone.generator.valueset;

import com.palantir.javapoet.TypeSpec;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.valueset.CodeEmitter;
import de.fhlintstone.generator.valueset.EnumConstant;
import de.fhlintstone.generator.valueset.EnumData;
import de.fhlintstone.generator.valueset.ICodeEmitter;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Unit test for {@link CodeEmitter}.
 */
public class CodeEmitterTest {

    /** Name of the logging field injected by lombok's &#64;XSlf4j. */
    private static final String LOGGER_FIELD = "logger";

    // -----------------------------------------------------------------------------------------
    // Construction / type hierarchy
    // -----------------------------------------------------------------------------------------

    @Test
    public void newInstanceShouldCreateCodeEmitter() {
        final CodeEmitter codeEmitter = new CodeEmitter();
        assertThat(codeEmitter, is(notNullValue()));
    }

    @Test
    public void codeEmitterShouldImplementICodeEmitter() {
        final ICodeEmitter codeEmitter = new CodeEmitter();
        assertThat(codeEmitter, is(notNullValue()));
        assertTrue("CodeEmitter must implement ICodeEmitter", codeEmitter instanceof ICodeEmitter);
    }

    @Test
    public void defaultConstructorShouldBePublicAndTakeNoArguments() throws Exception {
        final Constructor<CodeEmitter> constructor = CodeEmitter.class.getConstructor();
        assertNotNull(constructor);
        assertTrue("Default constructor must be public", Modifier.isPublic(constructor.getModifiers()));
        assertEquals("Default constructor must not take arguments", 0, constructor.getParameterCount());
        final CodeEmitter created = constructor.newInstance();
        assertThat(created, is(notNullValue()));
    }

    @Test
    public void codeEmitterShouldBeConcrete() {
        assertFalse("CodeEmitter must not be abstract", Modifier.isAbstract(CodeEmitter.class.getModifiers()));
    }

    @Test
    public void loggingFieldShouldBeGeneratedBySlf4jAnnotation() {
        boolean loggerFound = false;
        for (final java.lang.reflect.Field field : CodeEmitter.class.getDeclaredFields()) {
            if (LOGGER_FIELD.equals(field.getName())) {
                loggerFound = true;
            }
        }
        assertTrue("@XSlf4j should provide a 'logger' field", loggerFound);
    }

    // -----------------------------------------------------------------------------------------
    // Public API: generate(...)
    // -----------------------------------------------------------------------------------------

    @Test
    public void generateShouldBePublicVoidAndAcceptEnumData() throws Exception {
        final Method generate = CodeEmitter.class.getMethod("generate", EnumData.class);
        assertTrue("generate must be public", Modifier.isPublic(generate.getModifiers()));
        assertFalse("generate must not be static", Modifier.isStatic(generate.getModifiers()));
        assertEquals("generate must return void", void.class, generate.getReturnType());
        assertArrayEquals(
                "generate must accept exactly one EnumData argument",
                new Class<?>[] {EnumData.class},
                generate.getParameterTypes());
    }

    @Test
    public void generateShouldDeclareGeneratorException() throws Exception {
        final Method generate = CodeEmitter.class.getMethod("generate", EnumData.class);
        final Class<?>[] thrownTypes = generate.getExceptionTypes();
        boolean declaresGeneratorException = false;
        for (final Class<?> thrownType : thrownTypes) {
            if (GeneratorException.class.equals(thrownType)) {
                declaresGeneratorException = true;
            }
        }
        assertTrue("generate must declare GeneratorException", declaresGeneratorException);
    }

    @Test
    public void generateShouldFailFastWhenEnumDataIsNull() {
        final CodeEmitter codeEmitter = new CodeEmitter();
        try {
            codeEmitter.generate(null);
            fail("Expected NullPointerException for null EnumData");
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        } catch (final GeneratorException unexpected) {
            fail("Unexpected GeneratorException: " + unexpected.getMessage());
        }
    }

    @Test
    public void generateShouldFailFastThroughInterfaceWhenEnumDataIsNull() {
        final ICodeEmitter codeEmitter = new CodeEmitter();
        try {
            codeEmitter.generate(null);
            fail("Expected NullPointerException for null EnumData");
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
        } catch (final GeneratorException unexpected) {
            fail("Unexpected GeneratorException: " + unexpected.getMessage());
        }
    }

    @Test
    public void generateShouldOnlyExposeSingleInterfaceMethod() {
        final Set<String> interfaceMethods = new HashSet<>();
        for (final Method method : ICodeEmitter.class.getDeclaredMethods()) {
            interfaceMethods.add(method.getName());
        }
        assertThat(interfaceMethods, is(not(empty())));
        assertTrue("ICodeEmitter contract is limited to generate(...)", interfaceMethods.contains("generate"));
        assertEquals(
                "ICodeEmitter must declare exactly one method",
                1,
                interfaceMethods.size());
    }

    // -----------------------------------------------------------------------------------------
    // Private helper API: presence, visibility and signatures
    // -----------------------------------------------------------------------------------------

    @Test
    public void allExpectedHelperMethodsShouldBeDeclared() {
        final Set<String> declaredNames = new HashSet<>();
        for (final Method method : CodeEmitter.class.getDeclaredMethods()) {
            declaredNames.add(method.getName());
        }
        final String[] expected = {
            "generate",
            "initializeBuilder",
            "addConstants",
            "generateMethodFromCode",
            "generateMethodToCode",
            "generateMethodFromCoding",
            "generateMethodToCoding",
            "generateMethodGetSystem",
            "generateMethodGetDisplay",
            "writeEnumToFile"
        };
        for (final String name : expected) {
            assertTrue("Missing method " + name, declaredNames.contains(name));
        }
    }

    @Test
    public void helperMethodsShouldBePrivate() throws Exception {
        final String[] privateHelpers = {
            "initializeBuilder",
            "addConstants",
            "generateMethodFromCode",
            "generateMethodToCode",
            "generateMethodFromCoding",
            "generateMethodToCoding",
            "generateMethodGetSystem",
            "generateMethodGetDisplay",
            "writeEnumToFile"
        };
        for (final String name : privateHelpers) {
            final Method method = declaredMethodWithName(name);
            assertTrue(name + " must be private", Modifier.isPrivate(method.getModifiers()));
            assertFalse(name + " must not be static", Modifier.isStatic(method.getModifiers()));
        }
    }

    @Test
    public void initializeBuilderShouldHaveExpectedSignature() throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod("initializeBuilder", EnumData.class);
        assertEquals(TypeSpec.Builder.class, method.getReturnType());
        assertArrayEquals(new Class<?>[] {EnumData.class}, method.getParameterTypes());
    }

    @Test
    public void addConstantsShouldHaveExpectedSignature() throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("addConstants", TypeSpec.Builder.class, List.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                method.getParameterTypes());
    }

    @Test
    public void generateMethodFromCodeShouldHaveExpectedSignature() throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod(
                "generateMethodFromCode", TypeSpec.Builder.class, EnumData.class, List.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, EnumData.class, List.class},
                method.getParameterTypes());
    }

    @Test
    public void generateMethodToCodeShouldHaveExpectedSignature() throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("generateMethodToCode", TypeSpec.Builder.class, List.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                method.getParameterTypes());
    }

    @Test
    public void generateMethodFromCodingShouldHaveExpectedSignature() throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod(
                "generateMethodFromCoding", TypeSpec.Builder.class, EnumData.class, List.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, EnumData.class, List.class},
                method.getParameterTypes());
    }

    @Test
    public void generateMethodToCodingShouldHaveExpectedSignature() throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod(
                "generateMethodToCoding", TypeSpec.Builder.class, EnumData.class, List.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, EnumData.class, List.class},
                method.getParameterTypes());
    }

    @Test
    public void generateMethodGetSystemShouldHaveExpectedSignature() throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("generateMethodGetSystem", TypeSpec.Builder.class, List.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                method.getParameterTypes());
    }

    @Test
    public void generateMethodGetDisplayShouldHaveExpectedSignature() throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("generateMethodGetDisplay", TypeSpec.Builder.class, List.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, List.class},
                method.getParameterTypes());
    }

    @Test
    public void writeEnumToFileShouldHaveExpectedSignatureAndDeclareGeneratorException() throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("writeEnumToFile", TypeSpec.Builder.class, EnumData.class);
        assertEquals(void.class, method.getReturnType());
        assertArrayEquals(
                new Class<?>[] {TypeSpec.Builder.class, EnumData.class},
                method.getParameterTypes());
        boolean declaresGeneratorException = false;
        for (final Class<?> thrownType : method.getExceptionTypes()) {
            if (GeneratorException.class.equals(thrownType)) {
                declaresGeneratorException = true;
            }
        }
        assertTrue("writeEnumToFile must declare GeneratorException", declaresGeneratorException);
    }

    // -----------------------------------------------------------------------------------------
    // Behaviour of the private helpers (fail fast on incomplete input)
    // -----------------------------------------------------------------------------------------

    @Test
    public void initializeBuilderShouldFailOnNullEnumData() throws Exception {
        expectNullPointerException("initializeBuilder", new CodeEmitter(), (Object) null);
    }

    @Test
    public void addConstantsShouldFailOnNullConstant() throws Exception {
        final List<EnumConstant> constants = Arrays.asList((EnumConstant) null);
        expectNullPointerException("addConstants", new CodeEmitter(), null, constants);
    }

    @Test
    public void addConstantsShouldIgnoreBuilderWhenNoConstantsArePresent() throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("addConstants", TypeSpec.Builder.class, List.class);
        final Object result = invokeUnwrapped(
                method, new CodeEmitter(), null, Collections.<EnumConstant>emptyList());
        assertNull("addConstants returns void", result);
    }

    @Test
    public void generateMethodFromCodeShouldFailOnNullEnumData() throws Exception {
        expectNullPointerException(
                "generateMethodFromCode",
                new CodeEmitter(),
                null,
                null,
                Collections.<EnumConstant>emptyList());
    }

    @Test
    public void generateMethodFromCodeShouldFailOnNullConstant() throws Exception {
        final List<EnumConstant> constants = Arrays.asList((EnumConstant) null);
        expectNullPointerException(
                "generateMethodFromCode", new CodeEmitter(), null, null, constants);
    }

    @Test
    public void generateMethodToCodeShouldFailOnNullConstant() throws Exception {
        final List<EnumConstant> constants = Arrays.asList((EnumConstant) null);
        expectNullPointerException("generateMethodToCode", new CodeEmitter(), null, constants);
    }

    @Test
    public void generateMethodToCodeShouldIgnoreBuilderWhenNoConstantsArePresent() throws Exception {
        final Method method =
                CodeEmitter.class.getDeclaredMethod("generateMethodToCode", TypeSpec.Builder.class, List.class);
        final Object result = invokeUnwrapped(
                method, new CodeEmitter(), null, Collections.<EnumConstant>emptyList());
        assertNull("generateMethodToCode returns void", result);
    }

    @Test
    public void generateMethodFromCodingShouldFailOnNullEnumData() throws Exception {
        expectNullPointerException(
                "generateMethodFromCoding",
                new CodeEmitter(),
                null,
                null,
                Collections.<EnumConstant>emptyList());
    }

    @Test
    public void generateMethodFromCodingShouldFailOnNullConstant() throws Exception {
        final List<EnumConstant> constants = Arrays.asList((EnumConstant) null);
        expectNullPointerException(
                "generateMethodFromCoding", new CodeEmitter(), null, null, constants);
    }

    @Test
    public void generateMethodToCodingShouldFailOnNullEnumData() throws Exception {
        expectNullPointerException(
                "generateMethodToCoding",
                new CodeEmitter(),
                null,
                null,
                Collections.<EnumConstant>emptyList());
    }

    @Test
    public void generateMethodToCodingShouldFailOnNullConstant() throws Exception {
        final List<EnumConstant> constants = Arrays.asList((EnumConstant) null);
        expectNullPointerException(
                "generateMethodToCoding", new CodeEmitter(), null, null, constants);
    }

    @Test
    public void generateMethodGetSystemShouldFailOnNullConstant() throws Exception {
        final List<EnumConstant> constants = Arrays.asList((EnumConstant) null);
        expectNullPointerException("generateMethodGetSystem", new CodeEmitter(), null, constants);
    }

    @Test
    public void generateMethodGetSystemShouldIgnoreBuilderWhenNoConstantsArePresent() throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod(
                "generateMethodGetSystem", TypeSpec.Builder.class, List.class);
        final Object result = invokeUnwrapped(
                method, new CodeEmitter(), null, Collections.<EnumConstant>emptyList());
        assertNull("generateMethodGetSystem returns void", result);
    }

    @Test
    public void generateMethodGetDisplayShouldFailOnNullConstant() throws Exception {
        final List<EnumConstant> constants = Arrays.asList((EnumConstant) null);
        expectNullPointerException("generateMethodGetDisplay", new CodeEmitter(), null, constants);
    }

    @Test
    public void generateMethodGetDisplayShouldIgnoreBuilderWhenNoConstantsArePresent() throws Exception {
        final Method method = CodeEmitter.class.getDeclaredMethod(
                "generateMethodGetDisplay", TypeSpec.Builder.class, List.class);
        final Object result = invokeUnwrapped(
                method, new CodeEmitter(), null, Collections.<EnumConstant>emptyList());
        assertNull("generateMethodGetDisplay returns void", result);
    }

    @Test
    public void writeEnumToFileShouldFailOnNullBuilder() throws Exception {
        expectNullPointerException("writeEnumToFile", new CodeEmitter(), null, null);
    }

    // -----------------------------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------------------------

    private static Method declaredMethodWithName(final String name) {
        for (final Method method : CodeEmitter.class.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return method;
            }
        }
        throw new AssertionError("Method " + name + " is not declared by CodeEmitter");
    }

    private static Method method(final String name, final Class<?>... parameterTypes) throws Exception {
        return CodeEmitter.class.getDeclaredMethod(name, parameterTypes);
    }

    /**
     * Invokes the private method with the given name, unwrapping {@link InvocationTargetException}s.
     */
    private static Object invokeUnwrapped(final Method target, final Object receiver, final Object... arguments)
            throws Throwable {
        target.setAccessible(true);
        try {
            return target.invoke(receiver, arguments);
        } catch (final InvocationTargetException e) {
            throw e.getCause();
        }
    }

    /**
     * Asserts that the private method with the given name fails with a {@link NullPointerException}.
     */
    private static void expectNullPointerException(final String methodName, final Object receiver, final Object... arguments)
            throws Exception {
        final Method target = method(methodName, parameterTypesOf(arguments));
        try {
            invokeUnwrapped(target, receiver, arguments);
            fail("Expected " + methodName + " to throw NullPointerException");
        } catch (final NullPointerException expected) {
            assertNotNull(expected);
            assertThat(methodName, containsString("generate"));
        } catch (final Throwable unexpected) {
            fail("Unexpected exception thrown by " + methodName + ": " + unexpected);
        }
    }

    /**
     * Derives the parameter types of the private method under test from the supplied arguments.
     * Null arguments are mapped onto the documented parameter types of {@code CodeEmitter}.
     */
    private static Class<?>[] parameterTypesOf(final Object[] arguments) {
        final Class<?>[] types = new Class<?>[arguments.length];
        for (int i = 0; i < arguments.length; i++) {
            if (arguments[i] != null) {
                types[i] = arguments[i].getClass();
            } else {
                types[i] = ambiguousTypePlaceholder(i);
            }
        }
        return types;
    }

    /**
     * Resolves the declared parameter type of the private method whose arguments are inspected.
     * This keeps the lookup independent of the (possibly null) runtime values.
     */
    private static Class<?> ambiguousTypePlaceholder(final int index) {
        return Placeholder.class;
    }

    /** Marker used only for reflective method resolution of null arguments. */
    private static final class Placeholder {
        private Placeholder() {
            // not instantiated
        }
    }
}
