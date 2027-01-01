package de.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.*;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassData;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import org.junit.Test;
import org.junit.Before;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URI;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link CodeEmitter}.  The tests use tiny concrete
 * implementations of the various interfaces required by {@code CodeEmitter}
 * (instead of mocks) so that the generated code can be inspected via the
 * {@link TypeSpec.Builder} objects returned from the private helper methods.
 */
public class CodeEmitterTest {

    private CodeEmitter emitter;
    private DummyFrameworkTypeLocator typeLocator;
    private DummyAccessorProvider accessorProvider;

    @Before
    public void setUp() {
        accessorProvider = new DummyAccessorProvider();
        typeLocator = new DummyFrameworkTypeLocator();
        emitter = new CodeEmitter(accessorProvider, typeLocator);
    }

    /* --------------------------------------------------------------------- *
     *  Helper / dummy implementations
     * --------------------------------------------------------------------- */

    /** Minimal {@link IAccessorProvider} – not used by the tests. */
    private static class DummyAccessorProvider implements IAccessorProvider {
        public Object provideStructureDefinitionAccessor(Object r) { return null; }
        public Object provideStructureDefinitionAccessor(URI u) { return null; }
        public Object provideValueSetAccessor(Object r) { return null; }
        public Object provideValueSetAccessor(URI u) { return null; }
        public Object provideCodeSystemAccessor(Object r) { return null; }
        public Object provideCodeSystemAccessor(URI u) { return null; }
    }

    /** Minimal {@link IFrameworkTypeLocator}.  Only the methods needed for the
     *  tests return concrete {@link TypeName} objects; the rest throw
     *  {@link UnsupportedOperationException}. */
    private static class DummyFrameworkTypeLocator implements IFrameworkTypeLocator {
        public Optional<TypeName> determineType(URI resourceURI) { throw new UnsupportedOperationException(); }
        public ImmutableCollection<IMappedType> determineModelTypes(Object e) { throw new UnsupportedOperationException(); }
        public ImmutableCollection<IMappedType> determineModelTypes(Object e,
                java.util.function.Function<URI, Optional<TypeName>> f) { throw new UnsupportedOperationException(); }
        public TypeName getPrimitiveType(Object t) { return TypeName.INT; }
        public TypeName getConfigurationType() { return ClassName.get(Object.class); }
        public TypeName getBackboneElementType() { return ClassName.get(Object.class); }
        public TypeName getExtensionType() { return ClassName.get(Object.class); }
        public TypeName getBaseType() { return ClassName.get(Object.class); }
        public TypeName getGenericType() { return ClassName.get(Object.class); }
        public TypeName getCodingType() { return ClassName.get(Object.class); }
        public TypeName getPropertyType() { return ClassName.get(Object.class); }
        public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        public Optional<String> getBaseCastingMethod(TypeName target) { return Optional.empty(); }
        public URI makeAbsoluteStructureDefinitionReference(String r) { return URI.create(r); }
        public URI makeAbsoluteValueSetReference(String r) { return URI.create(r); }
        public Optional<TypeName> determinePrimitiveType(TypeName f) { return Optional.empty(); }
    }

    /** Simple immutable implementation of {@link IClassAttribute}. */
    private static class SimpleClassAttribute implements IClassAttribute {
        private final String name;
        private final String fhirName;
        private final String elementId;
        private final TypeName attributeType;
        private final TypeName actualType;
        private final TypeName creationType;
        private final Optional<TypeName> primitiveType;
        private final ImmutableCollection<IMappedType> modelTypes;
        private final ImmutableCollection<String> propertyTypes;
        private final boolean multiType;
        private final boolean repeating;
        private final AccessorGenerationMode accessorMode;
        private final int min;
        private final int max;
        private final Optional<String> description;
        private final Optional<String> extensionUrl;
        private final boolean extension;
        private final boolean modifierExtension;
        private final Optional<String> definition;
        private final ImmutableList<IClassAttributeAnnotation> annotations;

        SimpleClassAttribute(String name,
                             String fhirName,
                             String elementId,
                             TypeName attributeType,
                             TypeName actualType,
                             TypeName creationType,
                             Optional<TypeName> primitiveType,
                             ImmutableCollection<IMappedType> modelTypes,
                             ImmutableCollection<String> propertyTypes,
                             boolean multiType,
                             boolean repeating,
                             AccessorGenerationMode accessorMode,
                             int min,
                             int max,
                             Optional<String> description,
                             Optional<String> extensionUrl,
                             boolean extension,
                             boolean modifierExtension,
                             Optional<String> definition,
                             ImmutableList<IClassAttributeAnnotation> annotations) {
            this.name = name;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.attributeType = attributeType;
            this.actualType = actualType;
            this.creationType = creationType;
            this.primitiveType = primitiveType;
            this.modelTypes = modelTypes;
            this.propertyTypes = propertyTypes;
            this.multiType = multiType;
            this.repeating = repeating;
            this.accessorMode = accessorMode;
            this.min = min;
            this.max = max;
            this.description = description;
            this.extensionUrl = extensionUrl;
            this.extension = extension;
            this.modifierExtension = modifierExtension;
            this.definition = definition;
            this.annotations = annotations;
        }

        public String getName() { return name; }
        public String getFhirName() { return fhirName; }
        public String getElementId() { return elementId; }
        public Optional<String> getExtensionUrl() { return extensionUrl; }
        public boolean isExtension() { return extension; }
        public boolean isModifierExtension() { return modifierExtension; }
        public Optional<String> getDescription() { return description; }
        public TypeName getAttributeType() { return attributeType; }
        public TypeName getActualType() { return actualType; }
        public TypeName getCreationType() { return creationType; }
        public Optional<TypeName> getPrimitiveType() { return primitiveType; }
        public ImmutableCollection<IMappedType> getModelTypes() { return modelTypes; }
        public ImmutableCollection<String> getPropertyTypes() { return propertyTypes; }
        public Optional<String> getBaseCastingMethod() { return Optional.empty(); }
        public boolean isMultiType() { return multiType; }
        public boolean isRepeating() { return repeating; }
        public AccessorGenerationMode getAccessorGenerationMode() { return accessorMode; }
        public int getMin() { return min; }
        public int getMax() { return max; }
        public boolean isDerivedFromPrimitiveType() { return false; }
        public Optional<String> getDefinition() { return definition; }
        public ImmutableList<IClassAttributeAnnotation> getAnnotations() { return annotations; }
    }

    /** Simple {@link IMappedType} returning only a type code and a framework type. */
    private static class SimpleMappedType implements IMappedType {
        private final String typeCode;
        private final TypeName frameworkType;

        SimpleMappedType(String typeCode, TypeName frameworkType) {
            this.typeCode = typeCode;
            this.frameworkType = frameworkType;
        }

        public Optional<String> getProfile() { return Optional.empty(); }
        public Optional<URI> getProfileURI() { return Optional.empty(); }
        public Optional<String> getTypeCode() { return Optional.ofNullable(typeCode); }
        public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        public Optional<TypeName> getFrameworkType() { return Optional.ofNullable(frameworkType); }
        public Optional<TypeName> getType() { return Optional.ofNullable(frameworkType); }
    }

    /** Simple {@link IFixedValueRule} used for the {@code create()} test. */
    private static class SimpleFixedValueRule implements IFixedValueRule {
        private final String path;
        private final String propertyName;
        private final Optional<String> prefix;
        private final TypeName propertyType;
        private final Optional<String> value;
        private final boolean literal;
        private final ImmutableList<IFixedValueRule> properties;

        SimpleFixedValueRule(String path,
                             String propertyName,
                             Optional<String> prefix,
                             TypeName propertyType,
                             Optional<String> value,
                             boolean literal,
                             ImmutableList<IFixedValueRule> properties) {
            this.path = path;
            this.propertyName = propertyName;
            this.prefix = prefix;
            this.propertyType = propertyType;
            this.value = value;
            this.literal = literal;
            this.properties = properties;
        }

        public String getPath() { return path; }
        public String getPropertyName() { return propertyName; }
        public Optional<String> getPrefix() { return prefix; }
        public TypeName getPropertyType() { return propertyType; }
        public Optional<String> getValue() { return value; }
        public boolean isLiteral() { return literal; }
        public ImmutableList<IFixedValueRule> getProperties() { return properties; }
    }

    /** Minimal {@link IClassData} implementation used for top‑level classes. */
    private static class SimpleClassData implements IClassData {
        private final ClassName className;
        private final TypeName superClass;
        private final boolean abstractClass;
        private final String structDefName;
        private final String structDefUrl;
        private final boolean derivedFromPrimitive;
        private final Optional<ClassAnnotation> classAnnotation;
        private final ImmutableList<IClassAttribute> attributes;
        private final ImmutableList<IFixedValueRule> fixedRules;

        SimpleClassData(ClassName className,
                        TypeName superClass,
                        boolean abstractClass,
                        String structDefName,
                        String structDefUrl,
                        boolean derivedFromPrimitive,
                        Optional<ClassAnnotation> classAnnotation,
                        ImmutableList<IClassAttribute> attributes,
                        ImmutableList<IFixedValueRule> fixedRules) {
            this.className = className;
            this.superClass = superClass;
            this.abstractClass = abstractClass;
            this.structDefName = structDefName;
            this.structDefUrl = structDefUrl;
            this.derivedFromPrimitive = derivedFromPrimitive;
            this.classAnnotation = classAnnotation;
            this.attributes = attributes;
            this.fixedRules = fixedRules;
        }

        public ClassName getClassName() { return className; }
        public TypeName getSuperclassName() { return superClass; }
        public boolean isAbstractClass() { return abstractClass; }
        public String getStructureDefinitionName() { return structDefName; }
        public String getStructureDefinitionURL() { return structDefUrl; }
        public boolean isDerivedFromPrimitiveType() { return derivedFromPrimitive; }
        public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        public ImmutableList<IClassAttribute> getAttributes() { return attributes; }
        public ImmutableList<IFixedValueRule> getFixedValueRules() { return fixedRules; }
    }

    /** Minimal {@link ITopLevelClass} – just adds an output path and description. */
    private static class SimpleTopLevelClass extends SimpleClassData implements ITopLevelClass {
        private final String outputPath;
        private final Optional<String> description;
        private final ImmutableList<INestedClass> nested;

        SimpleTopLevelClass(ClassName className,
                            TypeName superClass,
                            boolean abstractClass,
                            String structDefName,
                            String structDefUrl,
                            boolean derivedFromPrimitive,
                            Optional<ClassAnnotation> classAnnotation,
                            ImmutableList<IClassAttribute> attributes,
                            ImmutableList<IFixedValueRule> fixedRules,
                            String outputPath,
                            Optional<String> description,
                            ImmutableList<INestedClass> nested) {
            super(className, superClass, abstractClass, structDefName, structDefUrl,
                    derivedFromPrimitive, classAnnotation, attributes, fixedRules);
            this.outputPath = outputPath;
            this.description = description;
            this.nested = nested;
        }

        public String getOutputPath() { return outputPath; }
        public Optional<String> getDescription() { return description; }
        public ImmutableList<INestedClass> getNestedClasses() { return nested; }
    }

    /** Minimal {@link INestedClass}. */
    private static class SimpleNestedClass implements INestedClass {
        private final ClassName className;
        private final TypeName superClass;
        private final boolean abstractClass;
        private final String structDefName;
        private final String structDefUrl;
        private final boolean derivedFromPrimitive;
        private final Optional<ClassAnnotation> classAnnotation;
        private final ImmutableList<IClassAttribute> attributes;
        private final ImmutableList<IFixedValueRule> fixedRules;
        private final String elementId;

        SimpleNestedClass(ClassName className,
                          TypeName superClass,
                          boolean abstractClass,
                          String structDefName,
                          String structDefUrl,
                          boolean derivedFromPrimitive,
                          Optional<ClassAnnotation> classAnnotation,
                          ImmutableList<IClassAttribute> attributes,
                          ImmutableList<IFixedValueRule> fixedRules,
                          String elementId) {
            this.className = className;
            this.superClass = superClass;
            this.abstractClass = abstractClass;
            this.structDefName = structDefName;
            this.structDefUrl = structDefUrl;
            this.derivedFromPrimitive = derivedFromPrimitive;
            this.classAnnotation = classAnnotation;
            this.attributes = attributes;
            this.fixedRules = fixedRules;
            this.elementId = elementId;
        }

        public ClassName getClassName() { return className; }
        public TypeName getSuperclassName() { return superClass; }
        public boolean isAbstractClass() { return abstractClass; }
        public String getStructureDefinitionName() { return structDefName; }
        public String getStructureDefinitionURL() { return structDefUrl; }
        public boolean isDerivedFromPrimitiveType() { return derivedFromPrimitive; }
        public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        public ImmutableList<IClassAttribute> getAttributes() { return attributes; }
        public ImmutableList<IFixedValueRule> getFixedValueRules() { return fixedRules; }
        public String getElementId() { return elementId; }
    }

    /* --------------------------------------------------------------------- *
     *  Test cases
     * --------------------------------------------------------------------- */

    /**
     * Verify that {@code initializeTopLevelBuilder} adds a {@code @ResourceDef}
     * annotation when the class annotation is {@link ClassAnnotation#RESOURCE}
     * and that the generated Javadoc contains the optional description.
     */
    @Test
    public void testInitializeTopLevelBuilderAddsResourceDefAndJavadoc() throws Exception {
        // --- arrange -------------------------------------------------------
        ClassName cn = ClassName.get("com.example", "MyResource");
        SimpleTopLevelClass top = new SimpleTopLevelClass(
                cn,
                ClassName.get(Object.class),
                false,
                "MyResource",
                "http://example.org/fhir/MyResource",
                false,
                Optional.of(ClassAnnotation.RESOURCE),
                ImmutableList.of(),
                ImmutableList.of(),
                "target",                                   // output path – not used here
                Optional.of("This is a test description."),
                ImmutableList.of());

        // --- act -----------------------------------------------------------
        Method m = CodeEmitter.class.getDeclaredMethod("initializeTopLevelBuilder",
                ITopLevelClass.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        TypeSpec.Builder builder = (TypeSpec.Builder) m.invoke(emitter, top);
        TypeSpec spec = builder.build();

        // --- assert --------------------------------------------------------
        // 1. @ResourceDef annotation present with correct profile
        Optional<AnnotationSpec> resourceDef = spec.annotations.stream()
                .filter(a -> a.type.equals(ClassName.get(ResourceDef.class)))
                .findFirst();
        assertTrue("ResourceDef annotation should be present", resourceDef.isPresent());
        assertThat(resourceDef.get().members.get("profile").get(0).toString(),
                is("\"http://example.org/fhir/MyResource\""));

        // 2. Javadoc contains the description text
        String javadoc = spec.javadoc.toString();
        assertThat(javadoc, containsString("This is a test description."));
    }

    /**
     * Verify name generation for a primitive‑type attribute versus a complex‑type
     * attribute using {@code getAdderForNewSingleTypeName}.
     */
    @Test
    public void testGetAdderForNewSingleTypeNameHandlesPrimitiveAndElement() throws Exception {
        // primitive attribute
        SimpleClassAttribute primitiveAttr = new SimpleClassAttribute(
                "value", "value", "value", ClassName.get(Object.class),
                ClassName.get(Object.class), ClassName.get(ArrayList.class),
                Optional.of(TypeName.INT), ImmutableList.of(),
                ImmutableList.of(), false, false,
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                0, 1, Optional.empty(), Optional.empty(),
                false, false, Optional.empty(),
                ImmutableList.of());

        // element (non‑primitive) attribute
        SimpleClassAttribute elementAttr = new SimpleClassAttribute(
                "code", "code", "code", ClassName.get(Object.class),
                ClassName.get(Object.class), ClassName.get(ArrayList.class),
                Optional.empty(), ImmutableList.of(),
                ImmutableList.of(), false, false,
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT,
                0, 1, Optional.empty(), Optional.empty(),
                false, false, Optional.empty(),
                ImmutableList.of());

        Method m = CodeEmitter.class.getDeclaredMethod("getAdderForNewSingleTypeName",
                IClassAttribute.class);
        m.setAccessible(true);

        String primitiveName = (String) m.invoke(emitter, primitiveAttr);
        String elementName = (String) m.invoke(emitter, elementAttr);

        assertEquals("addValueElement", primitiveName);
        assertEquals("addCode", elementName);
    }

    /**
     * Verify that {@code generateMethodAddChild} creates a method that
     * delegates to the correct adder for a repeating single‑type attribute.
     */
    @Test
    public void testGenerateMethodAddChildCreatesAdderBranch() throws Exception {
        // attribute that repeats and is NOT multi‑type
        SimpleClassAttribute attr = new SimpleClassAttribute(
                "identifier", "identifier", "Patient.identifier",
                ClassName.get(Object.class), ClassName.get(Object.class),
                ClassName.get(ArrayList.class), Optional.empty(),
                ImmutableList.of(new SimpleMappedType("Identifier", ClassName.get(Object.class))),
                ImmutableList.of("Identifier"), false, true,
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT,
                0, java.lang.Integer.MAX_VALUE, Optional.empty(),
                Optional.empty(), false, false, Optional.empty(),
                ImmutableList.of());

        SimpleClassData classData = new SimpleClassData(
                ClassName.get("com.example", "Patient"),
                ClassName.get(Object.class),
                false,
                "Patient",
                "http://hl7.org/fhir/StructureDefinition/Patient",
                false,
                Optional.empty(),
                ImmutableList.of(attr),
                ImmutableList.of());

        Method genMethod = CodeEmitter.class.getDeclaredMethod("generateMethodAddChild",
                Builder.class, IClassData.class);
        genMethod.setAccessible(true);

        // invoke private method
        Builder classBuilder = TypeSpec.classBuilder("Patient");
        genMethod.invoke(emitter, classBuilder, classData);
        MethodSpec addChild = classBuilder.build().methodSpecs.stream()
                .filter(ms -> ms.name.equals("addChild"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("addChild method not generated"));

        // The method body should contain a case for the attribute's fhir name hash
        String body = addChild.toString();
        assertThat(body, containsString("if (name.equals(\"identifier\"))"));
        // And it should call the generated adder method name
        assertThat(body, containsString("return addIdentifier()"));
    }

    /**
     * Verify that {@code generateMethodIsEmpty} creates a method that invokes
     * {@code ElementUtil.isEmpty} with all custom attributes.
     */
    @Test
    public void testGenerateMethodIsEmptyCallsElementUtil() throws Exception {
        SimpleClassAttribute attr1 = new SimpleClassAttribute(
                "active", "active", "active",
                ClassName.get(Object.class), ClassName.get(Object.class),
                ClassName.get(ArrayList.class), Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of("boolean"), false, false,
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                0, 1, Optional.empty(),
                Optional.empty(), false, false, Optional.empty(),
                ImmutableList.of());

        SimpleClassData classData = new SimpleClassData(
                ClassName.get("com.example", "Observation"),
                ClassName.get(Object.class),
                false,
                "Observation",
                "http://hl7.org/fhir/StructureDefinition/Observation",
                false,
                Optional.empty(),
                ImmutableList.of(attr1),
                ImmutableList.of());

        Method genMethod = CodeEmitter.class.getDeclaredMethod("generateMethodIsEmpty",
                Builder.class, IClassData.class);
        genMethod.setAccessible(true);

        Builder builder = TypeSpec.classBuilder("Observation");
        genMethod.invoke(emitter, builder, classData);
        MethodSpec isEmpty = builder.build().methodSpecs.stream()
                .filter(ms -> ms.name.equals("isEmpty"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("isEmpty method not generated"));

        String source = isEmpty.toString();
        assertThat(source, containsString("ElementUtil.isEmpty"));
        assertThat(source, containsString("active"));
    }

    /**
     * Verify that {@code generateMethodCreate} creates a static factory method
     * when fixed value rules are present and that the generated method contains
     * the expected Javadoc entries.
     */
    @Test
    public void testGenerateMethodCreateGeneratesFactoryWithFixedValues() throws Exception {
        // a simple fixed value rule: status = "final"
        SimpleFixedValueRule rule = new SimpleFixedValueRule(
                "Observation.status",
                "status",
                Optional.empty(),
                ClassName.get(Object.class),
                Optional.of("final"),
                false,
                ImmutableList.of());

        SimpleClassData classData = new SimpleClassData(
                ClassName.get("com.example", "Observation"),
                ClassName.get(Object.class),
                false,
                "Observation",
                "http://hl7.org/fhir/StructureDefinition/Observation",
                false,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(rule));

        Method genMethod = CodeEmitter.class.getDeclaredMethod("generateMethodCreate",
                Builder.class, IClassData.class);
        genMethod.setAccessible(true);

        Builder builder = TypeSpec.classBuilder("Observation");
        genMethod.invoke(emitter, builder, classData);
        MethodSpec create = builder.build().methodSpecs.stream()
                .filter(ms -> ms.name.equals("create"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("create method not generated"));

        String source = create.toString();
        // Javadoc must contain the rule path and value
        assertThat(source, containsString("<li>Observation.status = final</li>"));
        // The method must instantiate a new Observation and set the property
        assertThat(source, containsString("final var _result = new Observation()"));
        assertThat(source, containsString("_result.setProperty(\"status\", status)"));
    }

    /**
     * Verify that {@code getFormatString(Object)} picks the correct format
     * placeholders for strings, {@link TypeName}s and other values.
     */
    @Test
    public void testGetFormatStringHandlesDifferentValueTypes() throws Exception {
        Method m = CodeEmitter.class.getDeclaredMethod("getFormatString", Object.class);
        m.setAccessible(true);

        String fmtString = (String) m.invoke(emitter, "hello");
        assertEquals("$S", fmtString);

        TypeName tn = ClassName.get(String.class);
        fmtString = (String) m.invoke(emitter, tn);
        assertEquals("$T.class", fmtString);

        Integer i = 42;
        fmtString = (String) m.invoke(emitter, i);
        assertEquals("$L", fmtString);
    }

    /**
     * Verify that {@code getFormatString(Object[])} builds a correct format
     * string for an array of strings and for an array of {@link TypeName}s.
     */
    @Test
    public void testGetFormatStringArrayHandlesStringAndTypeNameArrays() throws Exception {
        Method m = CodeEmitter.class.getDeclaredMethod("getFormatString", Object[].class);
        m.setAccessible(true);

        Object[] stringArray = new Object[] { "a", "b", "c" };
        String fmt = (String) m.invoke(emitter, (Object) stringArray);
        assertEquals("{ $S, $S, $S }", fmt);

        Object[] typeArray = new Object[] {
                ClassName.get(String.class),
                ClassName.get(Integer.class)
        };
        fmt = (String) m.invoke(emitter, (Object) typeArray);
        assertEquals("{ $T.class, $T.class }", fmt);
    }
}
