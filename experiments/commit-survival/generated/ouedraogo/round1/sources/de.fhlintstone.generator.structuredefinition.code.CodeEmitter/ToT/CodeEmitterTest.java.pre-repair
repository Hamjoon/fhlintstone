
package de.fhlintstone.generator.structuredefinition.code;

import de.fhlintstone.generator.structuredefinition.code.CodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassData;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.fhir.ClassAnnotation;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests for {@link CodeEmitter}.
 *
 * <p>The class under test has a single public entry point ({@link ICodeEmitter#generate}), which
 * writes a Java source file. The tests therefore combine
 *
 * <ul>
 *   <li>end-to-end tests that drive {@code generate(...)} against a temporary output directory and
 *       inspect the emitted source, and
 *   <li>reflection based tests for the (deterministic) private helper methods that decide method
 *       names, JavaPoet format strings and type resolution.
 * </ul>
 *
 * <p>No mocking framework is used: all collaborators are hand written stubs of the supplied
 * interfaces. {@link de.fhlintstone.accessors.IAccessorProvider} is passed as {@code null} because
 * {@code CodeEmitter} stores it but never uses it (and its signature refers to a type that is not
 * part of the supplied API).
 */
public class CodeEmitterTest {

    private static final String PACKAGE_NAME = "de.fhlintstone.test.generated";

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private StubFrameworkTypeLocator frameworkTypeLocator;
    private CodeEmitter emitter;

    @Before
    public void setUp() {
        frameworkTypeLocator = new StubFrameworkTypeLocator();
        emitter = new CodeEmitter(null, frameworkTypeLocator);
    }

    // ------------------------------------------------------------------
    // Constructor
    // ------------------------------------------------------------------

    @Test
    public void constructorStoresTheCollaborators() throws Exception {
        Field typeLocatorField = CodeEmitter.class.getDeclaredField("frameworkTypeLocator");
        typeLocatorField.setAccessible(true);
        assertSame(frameworkTypeLocator, typeLocatorField.get(emitter));

        Field accessorProviderField = CodeEmitter.class.getDeclaredField("accessorProvider");
        accessorProviderField.setAccessible(true);
        // The emitter never uses the accessor provider, hence the deliberately unused null.
        assertNull(accessorProviderField.get(emitter));
    }

    // ------------------------------------------------------------------
    // generate(ITopLevelClass) - typical use cases
    // ------------------------------------------------------------------

    @Test
    public void generateWritesResourceClassWithFhirTypeAndCopyMethod() throws Exception {
        StubTopLevelClass topLevelClass = newTopLevelClass("TestPatient", ClassAnnotation.RESOURCE);
        topLevelClass.setSuperclassName(ClassName.get("org.hl7.fhir.r4.model", "DomainResource"));
        topLevelClass.setDescription(Optional.of("A test profile derived from Patient."));

        emitter.generate(topLevelClass);

        String code = readGeneratedFile("TestPatient.java");
        assertTrue(code.contains("package " + PACKAGE_NAME + ";"));
        assertTrue(code.contains("import jakarta.annotation.Generated;"));
        assertTrue(code.contains("public class TestPatient"));
        assertTrue(code.contains("extends DomainResource"));
        assertTrue(code.contains("@Generated"));
        assertTrue(code.contains("@ResourceDef"));
        assertTrue(code.contains(
                "profile = \"http://example.org/StructureDefinition/test-patient\""));
        assertTrue(code.contains(
                "Representation of the HL7 FHIR StructureDefinition TestPatient."));
        assertTrue(code.contains("A test profile derived from Patient."));
        assertTrue(code.contains("public String fhirType()"));
        assertTrue(code.contains("return \"TestPatient\";"));
        assertTrue(code.contains("@Override"));
        // non abstract classes get a copy() override
        assertTrue(code.contains("public TestPatient copy()"));
        assertFalse(code.contains("public abstract class"));
    }

    @Test
    public void generateWritesAbstractDatatypeWithNestedBlockClass() throws Exception {
        StubNestedClass nestedClass = new StubNestedClass();
        nestedClass.setClassName(ClassName.get(PACKAGE_NAME, "TestObservation", "Component"));
        nestedClass.setSuperclassName(ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"));
        nestedClass.setStructureDefinitionName("TestObservationComponent");
        nestedClass.setElementId("TestObservation.component");
        nestedClass.setClassAnnotation(Optional.of(ClassAnnotation.BLOCK));

        StubTopLevelClass topLevelClass = newTopLevelClass("TestObservation", ClassAnnotation.DATATYPE);
        topLevelClass.setSuperclassName(ClassName.get("org.hl7.fhir.r4.model", "DomainResource"));
        topLevelClass.setAbstractClass(true);
        topLevelClass.setNestedClasses(ImmutableList.of(nestedClass));

        emitter.generate(topLevelClass);

        String code = readGeneratedFile("TestObservation.java");
        assertTrue(code.contains("public abstract class TestObservation"));
        assertTrue(code.contains("@DatatypeDef"));
        assertTrue(code.contains("name = \"TestObservation\""));
        assertTrue(code.contains("Representation of the element TestObservation.component."));
        assertTrue(code.contains("static class Component"));
        assertTrue(code.contains("extends BackboneElement"));
        assertTrue(code.contains("@Block"));
        assertFalse(code.contains("@ResourceDef"));
    }

    @Test
    public void generateAddsCreateMethodForFixedValueRules() throws Exception {
        StubFixedValueRule rule = new StubFixedValueRule();
        rule.setPath("TestComposition.status");
        rule.setPropertyName("status");
        rule.setPropertyType(ClassName.get(String.class));
        rule.setValue(Optional.of("active"));
        rule.setLiteral(false);

        StubTopLevelClass topLevelClass = newTopLevelClass("TestComposition", ClassAnnotation.RESOURCE);
        topLevelClass.setFixedValueRules(ImmutableList.of(rule));
        // exercises the "derived from primitive type" branch (no extension attributes -> no methods)
        topLevelClass.setDerivedFromPrimitiveType(true);

        emitter.generate(topLevelClass);

        String code = readGeneratedFile("TestComposition.java");
        assertTrue(code.contains("public static TestComposition create()"));
        assertTrue(code.contains("final var _result = new TestComposition();"));
        assertTrue(code.contains("final var status = new String(\"active\");"));
        assertTrue(code.contains("_result.setProperty(\"status\", status);"));
        assertTrue(code.contains("return _result;"));
        assertTrue(code.contains("<li>TestComposition.status = active</li>"));
    }

    @Test
    public void generateOmitsFhirAnnotationsWhenNoneIsRequested() throws Exception {
        StubTopLevelClass topLevelClass = newTopLevelClass("TestBlock", null);

        emitter.generate(topLevelClass);

        String code = readGeneratedFile("TestBlock.java");
        assertFalse(code.contains("@ResourceDef"));
        assertFalse(code.contains("@DatatypeDef"));
        assertFalse(code.contains("@Block"));
        assertTrue(code.contains(
                "Representation of the HL7 FHIR StructureDefinition TestBlock."));
        assertTrue(code.contains(
                "http://example.org/StructureDefinition/test-block"));
    }

    // ------------------------------------------------------------------
    // generate(ITopLevelClass) - error scenarios
    // ------------------------------------------------------------------

    @Test
    public void generateRejectsResourceAnnotationOnNestedClass() throws Exception {
        StubNestedClass nestedClass = new StubNestedClass();
        nestedClass.setClassName(ClassName.get(PACKAGE_NAME, "TestPatient", "Inner"));
        nestedClass.setElementId("TestPatient.inner");
        nestedClass.setClassAnnotation(Optional.of(ClassAnnotation.RESOURCE));

        StubTopLevelClass topLevelClass = newTopLevelClass("TestPatient", ClassAnnotation.RESOURCE);
        topLevelClass.setNestedClasses(ImmutableList.of(nestedClass));

        try {
            emitter.generate(topLevelClass);
            fail("expected a GeneratorException for a @ResourceDef annotated nested class");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("@ResourceDef annotations to nested classes"));
        }
        assertEquals("no file must be written when generation fails", 0, countFilesWithSuffix(".java"));
    }

    @Test
    public void generateWrapsIOExceptionInGeneratorException() throws Exception {
        // an existing regular file can never be used as (parent of) an output directory
        File blocker = temporaryFolder.newFile("blocker.txt");

        StubTopLevelClass topLevelClass = newTopLevelClass("TestPatient", ClassAnnotation.RESOURCE);
        topLevelClass.setOutputPath(blocker.getAbsolutePath());

        try {
            emitter.generate(topLevelClass);
            fail("expected a GeneratorException because the output path cannot be used");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("Unable to write generated implementation"));
            assertTrue(e.getMessage().contains("de.fhlintstone.test.generated.TestPatient"));
            assertTrue("the IOException must be kept as cause", e.getCause() instanceof IOException);
        }
    }

    // ------------------------------------------------------------------
    // private helpers: method naming
    // ------------------------------------------------------------------

    @Test
    public void getMethodNameBuildsCamelCaseNames() throws Exception {
        StubClassAttribute attribute = new StubClassAttribute();
        Class<?>[] twoArgs = {String.class, IClassAttribute.class};
        Class<?>[] threeArgs = {String.class, IClassAttribute.class, String.class};

        attribute.setName("fooBar");
        assertEquals("getFooBar", invokePrivate("getMethodName", twoArgs, "get", attribute));
        assertEquals("setFooBar", invokePrivate("getMethodName", twoArgs, "set", attribute));
        assertEquals("addFooBar", invokePrivate("getMethodName", twoArgs, "add", attribute));
        assertEquals("hasFooBar", invokePrivate("getMethodName", twoArgs, "has", attribute));
        assertEquals("getFooBarElement", invokePrivate("getMethodName", threeArgs, "get", attribute, "Element"));
        assertEquals("getFooBarFirstRep", invokePrivate("getMethodName", threeArgs, "get", attribute, "FirstRep"));

        // a name that is already capitalized must be normalized
        attribute.setName("Value");
        assertEquals("getValue", invokePrivate("getMethodName", twoArgs, "get", attribute));

        // a name that is fully capitalized keeps its remaining characters
        attribute.setName("someFhirElement");
        assertEquals("getSomeFhirElement", invokePrivate("getMethodName", twoArgs, "get", attribute));
    }

    @Test
    public void adderAndGetterNamesDependOnThePrimitiveType() throws Exception {
        StubClassAttribute attribute = new StubClassAttribute();
        attribute.setName("birthDate");
        Class<?>[] types = {IClassAttribute.class};

        // element typed attribute: addFooBar / getFooBar
        attribute.setPrimitiveType(Optional.empty());
        assertEquals("addBirthDate", invokePrivate("getAdderForNewSingleTypeName", types, attribute));
        assertEquals("getBirthDate", invokePrivate("getGetterForSingleElementTypeName", types, attribute));
        assertEquals("getBirthDate", invokePrivate("getGetterForGenericMultiTypeName", types, attribute));

        // primitive typed attribute: addFooBarElement / getFooBarElement
        TypeName primitive = ClassName.get(String.class);
        attribute.setPrimitiveType(Optional.of(primitive));
        assertEquals("addBirthDateElement", invokePrivate("getAdderForNewSingleTypeName", types, attribute));
        assertEquals("getBirthDateElement", invokePrivate("getGetterForSingleElementTypeName", types, attribute));
        // the generic (list) getter is unaffected by the primitive type
        assertEquals("getBirthDate", invokePrivate("getGetterForGenericMultiTypeName", types, attribute));
    }

    // ------------------------------------------------------------------
    // private helpers: JavaPoet format strings
    // ------------------------------------------------------------------

    @Test
    public void getFormatStringSelectsTheRightPlaceholderForSingleValues() throws Exception {
        Class<?>[] types = {Object.class};

        assertEquals("$S", invokePrivate("getFormatString", types, "some text"));
        assertEquals("$S", invokePrivate("getFormatString", types, ""));
        assertEquals("$T.class", invokePrivate("getFormatString", types, ClassName.get(String.class)));
        assertEquals("$L", invokePrivate("getFormatString", types, Integer.valueOf(7)));
        assertEquals("$L", invokePrivate("getFormatString", types, Boolean.TRUE));
    }

    @Test
    public void getFormatStringExpandsEveryArrayElement() throws Exception {
        Class<?>[] types = {Object[].class};

        assertEquals("{ $S, $S }",
                invokePrivate("getFormatString", types, (Object) new String[] {"a", "b"}));
        assertEquals("{ $T.class }",
                invokePrivate("getFormatString", types, (Object) new TypeName[] {ClassName.get(String.class)}));
        assertEquals("{ $L, $L }",
                invokePrivate("getFormatString", types, (Object) new Integer[] {1, 2}));
        // an Object[] falls back to the literal placeholder
        assertEquals("{ $L }",
                invokePrivate("getFormatString", types, (Object) new Object[] {"not a String"}));
        // degenerate case: an empty array produces an (empty) initializer list
        assertEquals("{  }", invokePrivate("getFormatString", types, (Object) new String[0]));
    }

    // ------------------------------------------------------------------
    // private helpers: type resolution
    // ------------------------------------------------------------------

    @Test
    public void getMappedModelTypeReturnsTheMappedTypeOrFails() throws Exception {
        Class<?>[] types = {IMappedType.class};

        StubMappedType mappedType = new StubMappedType();
        ClassName expected = ClassName.get("org.hl7.fhir.r4.model", "StringType");
        mappedType.setType(Optional.of(expected));
        assertEquals(expected, invokePrivate("getMappedModelType", types, mappedType));

        mappedType.setType(Optional.empty());
        try {
            invokePrivate("getMappedModelType", types, mappedType);
            fail("expected a GeneratorException for an unmapped model type");
        } catch (GeneratorException e) {
            assertEquals("Model type must have been mapped to a Java type", e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // private helpers: builder initialization
    // ------------------------------------------------------------------

    @Test
    public void initializeTopLevelBuilderHandlesEveryClassAnnotation() throws Exception {
        Class<?>[] types = {ITopLevelClass.class};

        String resource = buildTopLevel(ClassAnnotation.RESOURCE, types);
        assertTrue(resource.contains("public class TestResource"));
        assertTrue(resource.contains("@ResourceDef"));
        assertTrue(resource.contains(
                "profile = \"http://example.org/StructureDefinition/test-resource\""));
        assertFalse(resource.contains("@DatatypeDef"));
        assertFalse(resource.contains("@Block"));

        String datatype = buildTopLevel(ClassAnnotation.DATATYPE, types);
        assertTrue(datatype.contains("@DatatypeDef"));
        assertTrue(datatype.contains("name = \"TestResource\""));
        assertFalse(datatype.contains("@ResourceDef"));

        String block = buildTopLevel(ClassAnnotation.BLOCK, types);
        assertTrue(block.contains("@Block"));
        assertFalse(block.contains("@ResourceDef"));
        assertFalse(block.contains("@DatatypeDef"));

        String none = buildTopLevel(null, types);
        assertFalse(none.contains("@ResourceDef"));
        assertFalse(none.contains("@DatatypeDef"));
        assertFalse(none.contains("@Block"));
        assertTrue(none.contains("@Generated"));
    }

    @Test
    public void initializeTopLevelBuilderHandlesModifiersAndDocumentation() throws Exception {
        Class<?>[] types = {ITopLevelClass.class};

        StubTopLevelClass concrete = newTopLevelClass("TestConcrete", ClassAnnotation.RESOURCE);
        concrete.setDescription(Optional.empty());
        TypeSpec concreteSpec = ((TypeSpec.Builder) invokePrivate("initializeTopLevelBuilder", types, concrete))
                .build();
        assertTrue(concreteSpec.toString().contains("public class TestConcrete"));
        assertFalse(concreteSpec.toString().contains("abstract"));
        assertTrue(concreteSpec.toString().contains(
                "Representation of the HL7 FHIR StructureDefinition TestConcrete."));

        StubTopLevelClass abstractClass = newTopLevelClass("TestAbstract", ClassAnnotation.DATATYPE);
        abstractClass.setAbstractClass(true);
        abstractClass.setDescription(Optional.of("An abstract helper type."));
        TypeSpec abstractSpec = ((TypeSpec.Builder) invokePrivate("initializeTopLevelBuilder", types, abstractClass))
                .build();
        assertTrue(abstractSpec.toString().contains("abstract"));
        assertTrue(abstractSpec.toString().contains("An abstract helper type."));
        assertTrue(abstractSpec.toString().contains(
                "http://example.org/StructureDefinition/test-abstract"));
    }

    @Test
    public void initializeNestedBuilderHandlesAnnotationsAndModifiers() throws Exception {
        Class<?>[] types = {ITopLevelClass.class, INestedClass.class};
        StubTopLevelClass topLevelClass = newTopLevelClass("TestPatient", ClassAnnotation.RESOURCE);

        StubNestedClass block = new StubNestedClass();
        block.setClassName(ClassName.get(PACKAGE_NAME, "TestPatient", "BlockElement"));
        block.setElementId("TestPatient.block");
        block.setClassAnnotation(Optional.of(ClassAnnotation.BLOCK));
        String blockCode = ((TypeSpec.Builder) invokePrivate("initializeNestedBuilder", types, topLevelClass, block))
                .build()
                .toString();
        assertTrue(blockCode.contains("public static class BlockElement"));
        assertTrue(blockCode.contains("@Block"));
        assertTrue(blockCode.contains("Representation of the element TestPatient.block."));

        StubNestedClass datatype = new StubNestedClass();
        datatype.setClassName(ClassName.get(PACKAGE_NAME, "TestPatient", "DatatypeElement"));
        datatype.setStructureDefinitionName("TestPatientDatatype");
        datatype.setElementId("TestPatient.datatype");
        datatype.setClassAnnotation(Optional.of(ClassAnnotation.DATATYPE));
        String datatypeCode =
                ((TypeSpec.Builder) invokePrivate("initializeNestedBuilder", types, topLevelClass, datatype))
                        .build()
                        .toString();
        assertTrue(datatypeCode.contains("@DatatypeDef"));
        assertTrue(datatypeCode.contains("name = \"TestPatientDatatype\""));

        StubNestedClass plain = new StubNestedClass();
        plain.setClassName(ClassName.get(PACKAGE_NAME, "TestPatient", "PlainElement"));
        plain.setElementId("TestPatient.plain");
        plain.setAbstractClass(true);
        String plainCode = ((TypeSpec.Builder) invokePrivate("initializeNestedBuilder", types, topLevelClass, plain))
                .build()
                .toString();
        assertTrue(plainCode.contains("static class PlainElement"));
        assertTrue(plainCode.contains("abstract"));
        assertFalse(plainCode.contains("@Block"));
        assertFalse(plainCode.contains("@DatatypeDef"));

        StubNestedClass resource = new StubNestedClass();
        resource.setClassName(ClassName.get(PACKAGE_NAME, "TestPatient", "ResourceElement"));
        resource.setElementId("TestPatient.resource");
        resource.setClassAnnotation(Optional.of(ClassAnnotation.RESOURCE));
        try {
            invokePrivate("initializeNestedBuilder", types, topLevelClass, resource);
            fail("expected a GeneratorException for a @ResourceDef annotated nested class");
        } catch (GeneratorException e) {
            assertTrue(e.getMessage().contains("@ResourceDef annotations to nested classes is not supported"));
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private StubTopLevelClass newTopLevelClass(String simpleName, ClassAnnotation annotation) {
        StubTopLevelClass result = new StubTopLevelClass();
        result.setClassName(ClassName.get(PACKAGE_NAME, simpleName));
        result.setSuperclassName(ClassName.get("org.hl7.fhir.r4.model", "Element"));
        result.setStructureDefinitionName(simpleName);
        result.setStructureDefinitionURL("http://example.org/StructureDefinition/" + simpleName.toLowerCase());
        result.setClassAnnotation(Optional.ofNullable(annotation));
        result.setOutputPath(temporaryFolder.getRoot().getAbsolutePath());
        return result;
    }

    private String buildTopLevel(ClassAnnotation annotation, Class<?>[] types) throws Exception {
        StubTopLevelClass topLevelClass = newTopLevelClass("TestResource", annotation);
        TypeSpec.Builder builder =
                (TypeSpec.Builder) invokePrivate("initializeTopLevelBuilder", types, topLevelClass);
        assertNotNull(builder);
        return builder.build().toString();
    }

    private Object invokePrivate(String methodName, Class<?>[] parameterTypes, Object... arguments)
            throws Exception {
        Method method = CodeEmitter.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(emitter, arguments);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception) {
                throw (Exception) cause;
            }
            throw e;
        }
    }

    private String readGeneratedFile(String fileName) throws IOException {
        Path root = temporaryFolder.getRoot().toPath();
        try (Stream<Path> paths = Files.walk(root)) {
            List<Path> matches = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals(fileName))
                    .collect(Collectors.toList());
            assertEquals("expected exactly one generated file called " + fileName, 1, matches.size());
            return new String(Files.readAllBytes(matches.get(0)), StandardCharsets.UTF_8);
        }
    }

    private int countFilesWithSuffix(String suffix) throws IOException {
        Path root = temporaryFolder.getRoot().toPath();
        try (Stream<Path> paths = Files.walk(root)) {
            return (int) paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(suffix))
                    .count();
        }
    }

    // ------------------------------------------------------------------
    // test doubles
    // ------------------------------------------------------------------

    /**
     * Hand written implementation of {@link IFrameworkTypeLocator}. Only the methods that are
     * actually invoked by the code emitter return meaningful values; everything else fails loudly.
     */
    private static final class StubFrameworkTypeLocator implements IFrameworkTypeLocator {

        @Override
        public Optional<TypeName> determineType(URI resourceURI) {
            throw new UnsupportedOperationException("determineType");
        }

        @Override
        public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element)
                throws TypeLocatorException {
            throw new UnsupportedOperationException("determineModelTypes");
        }

        @Override
        public ImmutableCollection<IMappedType> determineModelTypes(
                IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper)
                throws TypeLocatorException {
            throw new UnsupportedOperationException("determineModelTypes");
        }

        @Override
        public TypeName getPrimitiveType(PrimitiveDatatype type) {
            throw new UnsupportedOperationException("getPrimitiveType");
        }

        @Override
        public TypeName getConfigurationType() {
            return ClassName.bestGuess("de.fhlintstone.Configuration");
        }

        @Override
        public TypeName getBackboneElementType() {
            return ClassName.get("org.hl7.fhir.r4.model", "BackboneElement");
        }

        @Override
        public TypeName getExtensionType() {
            return ClassName.get("org.hl7.fhir.r4.model", "Extension");
        }

        @Override
        public TypeName getBaseType() {
            return ClassName.get("org.hl7.fhir.r4.model", "Element");
        }

        @Override
        public TypeName getGenericType() {
            return ClassName.get("org.hl7.fhir.r4.model", "Base");
        }

        @Override
        public TypeName getCodingType() {
            return ClassName.get("org.hl7.fhir.r4.model", "Coding");
        }

        @Override
        public TypeName getPropertyType() {
            return ClassName.get("org.hl7.fhir.r4.model", "Element", "Property");
        }

        @Override
        public boolean isDerivedFromPrimitiveType(TypeName type) {
            return false;
        }

        @Override
        public Optional<String> getBaseCastingMethod(TypeName targetType) {
            return Optional.empty();
        }

        @Override
        public URI makeAbsoluteStructureDefinitionReference(String reference) throws URISyntaxException {
            return URI.create(reference);
        }

        @Override
        public URI makeAbsoluteValueSetReference(String reference) throws URISyntaxException {
            return URI.create(reference);
        }

        @Override
        public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
            return Optional.empty();
        }
    }

    private abstract static class AbstractStubClassData implements IClassData {

        private ClassName className = ClassName.bestGuess("de.fhlintstone.test.generated.StubClass");
        private TypeName superclassName = ClassName.get("org.hl7.fhir.r4.model", "Element");
        private boolean abstractClass;
        private String structureDefinitionName = "StubClass";
        private String structureDefinitionURL = "http://example.org/StructureDefinition/stub-class";
        private boolean derivedFromPrimitiveType;
        private Optional<ClassAnnotation> classAnnotation = Optional.empty();
        private ImmutableList<IClassAttribute> attributes = ImmutableList.of();
        private ImmutableList<IFixedValueRule> fixedValueRules = ImmutableList.of();

        @Override
        public ClassName getClassName() {
            return className;
        }

        @Override
        public TypeName getSuperclassName() {
            return superclassName;
        }

        @Override
        public boolean isAbstractClass() {
            return abstractClass;
        }

        @Override
        public String getStructureDefinitionName() {
            return structureDefinitionName;
        }

        @Override
        public String getStructureDefinitionURL() {
            return structureDefinitionURL;
        }

        @Override
        public boolean isDerivedFromPrimitiveType() {
            return derivedFromPrimitiveType;
        }

        @Override
        public Optional<ClassAnnotation> getClassAnnotation() {
            return classAnnotation;
        }

        @Override
        public ImmutableList<IClassAttribute> getAttributes() {
            return attributes;
        }

        @Override
        public ImmutableList<IFixedValueRule> getFixedValueRules() {
            return fixedValueRules;
        }

        public void setClassName(ClassName value) {
            this.className = value;
        }

        public void setSuperclassName(TypeName value) {
            this.superclassName = value;
        }

        public void setAbstractClass(boolean value) {
            this.abstractClass = value;
        }

        public void setStructureDefinitionName(String value) {
            this.structureDefinitionName = value;
        }

        public void setStructureDefinitionURL(String value) {
            this.structureDefinitionURL = value;
        }

        public void setDerivedFromPrimitiveType(boolean value) {
            this.derivedFromPrimitiveType = value;
        }

        public void setClassAnnotation(Optional<ClassAnnotation> value) {
            this.classAnnotation = value;
        }

        public void setAttributes(ImmutableList<IClassAttribute> value) {
            this.attributes = value;
        }

        public void setFixedValueRules(ImmutableList<IFixedValueRule> value) {
            this.fixedValueRules = value;
        }
    }

    private static final class StubTopLevelClass extends AbstractStubClassData implements ITopLevelClass {

        private String outputPath = "";
        private Optional<String> description = Optional.empty();
        private ImmutableList<INestedClass> nestedClasses = ImmutableList.of();

        @Override
        public String getOutputPath() {
            return outputPath;
        }

        @Override
        public Optional<String> getDescription() {
            return description;
        }

        @Override
        public ImmutableList<INestedClass> getNestedClasses() {
            return nestedClasses;
        }

        public void setOutputPath(String value) {
            this.outputPath = value;
        }

        public void setDescription(Optional<String> value) {
            this.description = value;
        }

        public void setNestedClasses(ImmutableList<INestedClass> value) {
            this.nestedClasses = value;
        }
    }

    private static final class StubNestedClass extends AbstractStubClassData implements INestedClass {

        private String elementId = "StubClass.element";

        @Override
        public String getElementId() {
            return elementId;
        }

        public void setElementId(String value) {
            this.elementId = value;
        }
    }

    private static final class StubClassAttribute implements IClassAttribute {

        private String name = "fooBar";
        private String fhirName = "fooBar";
        private String elementId = "StubClass.fooBar";
        private Optional<String> extensionUrl = Optional.empty();
        private boolean extension;
        private boolean modifierExtension;
        private Optional<String> description = Optional.empty();
        private TypeName attributeType = ClassName.get("org.hl7.fhir.r4.model", "StringType");
        private TypeName actualType = ParameterizedTypeName.get(
                ClassName.get(List.class), ClassName.get("org.hl7.fhir.r4.model", "StringType"));
        private TypeName creationType = ClassName.get("org.hl7.fhir.r4.model", "StringType");
        private Optional<TypeName> primitiveType = Optional.empty();
        private ImmutableCollection<IMappedType> modelTypes = ImmutableList.of();
        private ImmutableCollection<String> propertyTypes = ImmutableList.of("string");
        private Optional<String> baseCastingMethod = Optional.empty();
        private boolean multiType;
        private boolean repeating;
        private AccessorGenerationMode accessorGenerationMode =
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT;
        private int min;
        private int max = 1;
        private boolean derivedFromPrimitiveType;
        private Optional<String> definition = Optional.empty();

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getFhirName() {
            return fhirName;
        }

        @Override
        public String getElementId() {
            return elementId;
        }

        @Override
        public Optional<String> getExtensionUrl() {
            return extensionUrl;
        }

        @Override
        public boolean isExtension() {
            return extension;
        }

        @Override
        public boolean isModifierExtension() {
            return modifierExtension;
        }

        @Override
        public Optional<String> getDescription() {
            return description;
        }

        @Override
        public TypeName getAttributeType() {
            return attributeType;
        }

        @Override
        public TypeName getActualType() {
            return actualType;
        }

        @Override
        public TypeName getCreationType() {
            return creationType;
        }

        @Override
        public Optional<TypeName> getPrimitiveType() {
            return primitiveType;
        }

        @Override
        public ImmutableCollection<IMappedType> getModelTypes() {
            return modelTypes;
        }

        @Override
        public ImmutableCollection<String> getPropertyTypes() {
            return propertyTypes;
        }

        @Override
        public Optional<String> getBaseCastingMethod() {
            return baseCastingMethod;
        }

        @Override
        public boolean isMultiType() {
            return multiType;
        }

        @Override
        public boolean isRepeating() {
            return repeating;
        }

        @Override
        public AccessorGenerationMode getAccessorGenerationMode() {
            return accessorGenerationMode;
        }

        @Override
        public int getMin() {
            return min;
        }

        @Override
        public int getMax() {
            return max;
        }

        @Override
        public boolean isDerivedFromPrimitiveType() {
            return derivedFromPrimitiveType;
        }

        @Override
        public Optional<String> getDefinition() {
            return definition;
        }

        @Override
        public ImmutableList<de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation>
                getAnnotations() {
            return ImmutableList.of();
        }

        public void setName(String value) {
            this.name = value;
        }

        public void setPrimitiveType(Optional<TypeName> value) {
            this.primitiveType = value;
        }
    }

    private static final class StubFixedValueRule implements IFixedValueRule {

        private String path = "StubClass.fooBar";
        private String propertyName = "fooBar";
        private Optional<String> prefix = Optional.empty();
        private TypeName propertyType = ClassName.get(String.class);
        private Optional<String> value = Optional.empty();
        private boolean literal;
        private ImmutableList<IFixedValueRule> properties = ImmutableList.of();

        @Override
        public String getPath() {
            return path;
        }

        @Override
        public String getPropertyName() {
            return propertyName;
        }

        @Override
        public Optional<String> getPrefix() {
            return prefix;
        }

        @Override
        public TypeName getPropertyType() {
            return propertyType;
        }

        @Override
        public Optional<String> getValue() {
            return value;
        }

        @Override
        public boolean isLiteral() {
            return literal;
        }

        @Override
        public ImmutableList<IFixedValueRule> getProperties() {
            return properties;
        }

        public void setPath(String value) {
            this.path = value;
        }

        public void setPropertyName(String value) {
            this.propertyName = value;
        }

        public void setPrefix(Optional<String> value) {
            this.prefix = value;
        }

        public void setPropertyType(TypeName value) {
            this.propertyType = value;
        }

        public void setValue(Optional<String> value) {
            this.value = value;
        }

        public void setLiteral(boolean value) {
            this.literal = value;
        }

        public void setProperties(ImmutableList<IFixedValueRule> value) {
            this.properties = value;
        }
    }

    private static final class StubMappedType implements IMappedType {

        private Optional<String> profile = Optional.empty();
        private Optional<URI> profileURI = Optional.empty();
        private Optional<String> typeCode = Optional.empty();
        private Optional<URI> typeCodeURI = Optional.empty();
        private Optional<TypeName> preferredType = Optional.empty();
        private Optional<TypeName> frameworkType = Optional.empty();
        private Optional<TypeName> type = Optional.empty();

        @Override
        public Optional<String> getProfile() {
            return profile;
        }

        @Override
        public Optional<URI> getProfileURI() {
            return profileURI;
        }

        @Override
        public Optional<String> getTypeCode() {
            return typeCode;
        }

        @Override
        public Optional<URI> getTypeCodeURI() {
            return typeCodeURI;
        }

        @Override
        public Optional<TypeName> getPreferredType() {
            return preferredType;
        }

        @Override
        public Optional<TypeName> getFrameworkType() {
            return frameworkType;
        }

        @Override
        public Optional<TypeName> getType() {
            return type;
        }

        public void setType(Optional<TypeName> value) {
            this.type = value;
        }

        public void setTypeCode(Optional<String> value) {
            this.typeCode = value;
        }
    }
}

*Note:* `de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation` is fully qualified in `StubClassAttribute#getAnnotations()` on purpose – its API is not part of the supplied signatures, so returning an empty list keeps the test compiling while still exercising the "no annotations" path.

