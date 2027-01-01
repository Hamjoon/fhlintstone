package de.fhlintstone.generator.structuredefinition.code;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.UnresolvableURIException;


import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;
import de.fhlintstone.accessors.IAccessorProvider;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.utilities.StringUtilities;
import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class CodeEmitterTest {

    private CodeEmitter emitter;
    private StubFrameworkTypeLocator frameworkLocator;
    private StubAccessorProvider accessorProvider;

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    @Before
    public void setUp() {
        accessorProvider = new StubAccessorProvider();
        frameworkLocator = new StubFrameworkTypeLocator();
        emitter = new CodeEmitter(accessorProvider, frameworkLocator);
    }

    /* ----------------------------------------------------------------------
     * Helper stub implementations
     * ---------------------------------------------------------------------- */

    /** Minimal stub for IClassAttribute */
    private static class StubClassAttribute implements IClassAttribute {
        private final String name;
        private final String fhirName;
        private final String elementId;
        private final TypeName attributeType;
        private final TypeName actualType;
        private final TypeName creationType;
        private final Optional<TypeName> primitiveType;
        private final boolean multiType;
        private final boolean repeating;
        private final AccessorGenerationMode accessorMode;
        private final int min;
        private final int max;
        private final boolean derivedFromPrimitive;
        private final Optional<String> description;
        private final ImmutableCollection<IMappedType> modelTypes;
        private final ImmutableCollection<String> propertyTypes;
        private final Optional<String> baseCastingMethod;
        private final boolean extension;
        private final boolean modifierExtension;
        private final Optional<String> extensionUrl;
        private final ImmutableList<IClassAttributeAnnotation> annotations;

        StubClassAttribute(String name,
                           String fhirName,
                           String elementId,
                           TypeName attributeType,
                           TypeName actualType,
                           TypeName creationType,
                           Optional<TypeName> primitiveType,
                           boolean multiType,
                           boolean repeating,
                           AccessorGenerationMode accessorMode,
                           int min,
                           int max,
                           boolean derivedFromPrimitive,
                           Optional<String> description,
                           ImmutableCollection<IMappedType> modelTypes,
                           ImmutableCollection<String> propertyTypes,
                           Optional<String> baseCastingMethod,
                           boolean extension,
                           boolean modifierExtension,
                           Optional<String> extensionUrl,
                           ImmutableList<IClassAttributeAnnotation> annotations) {
            this.name = name;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.attributeType = attributeType;
            this.actualType = actualType;
            this.creationType = creationType;
            this.primitiveType = primitiveType;
            this.multiType = multiType;
            this.repeating = repeating;
            this.accessorMode = accessorMode;
            this.min = min;
            this.max = max;
            this.derivedFromPrimitive = derivedFromPrimitive;
            this.description = description;
            this.modelTypes = modelTypes;
            this.propertyTypes = propertyTypes;
            this.baseCastingMethod = baseCastingMethod;
            this.extension = extension;
            this.modifierExtension = modifierExtension;
            this.extensionUrl = extensionUrl;
            this.annotations = annotations;
        }

        @Override public String getName() { return name; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifierExtension() { return modifierExtension; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public TypeName getActualType() { return actualType; }
        @Override public TypeName getCreationType() { return creationType; }
        @Override public Optional<TypeName> getPrimitiveType() { return primitiveType; }
        @Override public ImmutableCollection<IMappedType> getModelTypes() { return modelTypes; }
        @Override public ImmutableCollection<String> getPropertyTypes() { return propertyTypes; }
        @Override public Optional<String> getBaseCastingMethod() { return baseCastingMethod; }
        @Override public boolean isMultiType() { return multiType; }
        @Override public boolean isRepeating() { return repeating; }
        @Override public AccessorGenerationMode getAccessorGenerationMode() { return accessorMode; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public boolean isDerivedFromPrimitiveType() { return derivedFromPrimitive; }
        @Override public Optional<String> getDefinition() { return Optional.empty(); }
        @Override public ImmutableList<IClassAttributeAnnotation> getAnnotations() { return annotations; }
    }

    /** Minimal stub for IClassAttributeAnnotation */
    private static class StubClassAttributeAnnotation implements IClassAttributeAnnotation {
        private final Class<?> annotation;
        private final Map<String, Object> parameters;

        StubClassAttributeAnnotation(Class<?> annotation, Map<String, Object> parameters) {
            this.annotation = annotation;
            this.parameters = parameters;
        }

        @Override public Class<?> getAnnotation() { return annotation; }
        @Override public Map<String, Object> getParameters() { return parameters; }
    }

    /** Minimal stub for IClassData / ITopLevelClass */
    private static class StubTopLevelClass implements ITopLevelClass {
        private final ClassName className;
        private final TypeName superClass;
        private final boolean abstractClass;
        private final String sdName;
        private final String sdUrl;
        private final boolean derivedFromPrimitive;
        private final Optional<ClassAnnotation> classAnnotation;
        private final ImmutableList<IClassAttribute> attributes;
        private final ImmutableList<IFixedValueRule> fixedValueRules;
        private final String outputPath;
        private final Optional<String> description;
        private final ImmutableList<INestedClass> nestedClasses;

        StubTopLevelClass(ClassName className,
                          TypeName superClass,
                          boolean abstractClass,
                          String sdName,
                          String sdUrl,
                          boolean derivedFromPrimitive,
                          Optional<ClassAnnotation> classAnnotation,
                          ImmutableList<IClassAttribute> attributes,
                          ImmutableList<IFixedValueRule> fixedValueRules,
                          String outputPath,
                          Optional<String> description,
                          ImmutableList<INestedClass> nestedClasses) {
            this.className = className;
            this.superClass = superClass;
            this.abstractClass = abstractClass;
            this.sdName = sdName;
            this.sdUrl = sdUrl;
            this.derivedFromPrimitive = derivedFromPrimitive;
            this.classAnnotation = classAnnotation;
            this.attributes = attributes;
            this.fixedValueRules = fixedValueRules;
            this.outputPath = outputPath;
            this.description = description;
            this.nestedClasses = nestedClasses;
        }

        @Override public ClassName getClassName() { return className; }
        @Override public TypeName getSuperclassName() { return superClass; }
        @Override public boolean isAbstractClass() { return abstractClass; }
        @Override public String getStructureDefinitionName() { return sdName; }
        @Override public String getStructureDefinitionURL() { return sdUrl; }
        @Override public boolean isDerivedFromPrimitiveType() { return derivedFromPrimitive; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public ImmutableList<IClassAttribute> getAttributes() { return attributes; }
        @Override public ImmutableList<IFixedValueRule> getFixedValueRules() { return fixedValueRules; }
        @Override public String getOutputPath() { return outputPath; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public ImmutableList<INestedClass> getNestedClasses() { return nestedClasses; }
    }

    /** Minimal stub for INestedClass */
    private static class StubNestedClass implements INestedClass {
        private final ClassName className;
        private final TypeName superClass;
        private final boolean abstractClass;
        private final String sdName;
        private final String sdUrl;
        private final boolean derivedFromPrimitive;
        private final Optional<ClassAnnotation> classAnnotation;
        private final ImmutableList<IClassAttribute> attributes;
        private final ImmutableList<IFixedValueRule> fixedValueRules;
        private final String elementId;

        StubNestedClass(ClassName className,
                        TypeName superClass,
                        boolean abstractClass,
                        String sdName,
                        String sdUrl,
                        boolean derivedFromPrimitive,
                        Optional<ClassAnnotation> classAnnotation,
                        ImmutableList<IClassAttribute> attributes,
                        ImmutableList<IFixedValueRule> fixedValueRules,
                        String elementId) {
            this.className = className;
            this.superClass = superClass;
            this.abstractClass = abstractClass;
            this.sdName = sdName;
            this.sdUrl = sdUrl;
            this.derivedFromPrimitive = derivedFromPrimitive;
            this.classAnnotation = classAnnotation;
            this.attributes = attributes;
            this.fixedValueRules = fixedValueRules;
            this.elementId = elementId;
        }

        @Override public ClassName getClassName() { return className; }
        @Override public TypeName getSuperclassName() { return superClass; }
        @Override public boolean isAbstractClass() { return abstractClass; }
        @Override public String getStructureDefinitionName() { return sdName; }
        @Override public String getStructureDefinitionURL() { return sdUrl; }
        @Override public boolean isDerivedFromPrimitiveType() { return derivedFromPrimitive; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public ImmutableList<IClassAttribute> getAttributes() { return attributes; }
        @Override public ImmutableList<IFixedValueRule> getFixedValueRules() { return fixedValueRules; }
        @Override public String getElementId() { return elementId; }
    }

    /** Minimal stub for IFixedValueRule */
    private static class StubFixedValueRule implements IFixedValueRule {
        private final String path;
        private final String propertyName;
        private final Optional<String> prefix;
        private final TypeName propertyType;
        private final Optional<String> value;
        private final boolean literal;
        private final ImmutableList<IFixedValueRule> properties;

        StubFixedValueRule(String path,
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

        @Override public String getPath() { return path; }
        @Override public String getPropertyName() { return propertyName; }
        @Override public Optional<String> getPrefix() { return prefix; }
        @Override public TypeName getPropertyType() { return propertyType; }
        @Override public Optional<String> getValue() { return value; }
        @Override public boolean isLiteral() { return literal; }
        @Override public ImmutableList<IFixedValueRule> getProperties() { return properties; }
    }

    /** Minimal stub for IMappedType */
    private static class StubMappedType implements IMappedType {
        private final Optional<TypeName> type;
        private final Optional<String> typeCode;

        StubMappedType(Optional<TypeName> type, Optional<String> typeCode) {
            this.type = type;
            this.typeCode = typeCode;
        }

        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return type; }
    }

    /** Minimal stub for IFrameworkTypeLocator */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return ImmutableList.of(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return TypeName.INT; }
        @Override public TypeName getConfigurationType() { return ClassName.get("org.hl7.fhir.r4.model", "FHIRConfiguration"); }
        @Override public TypeName getBackboneElementType() { return ClassName.get(Object.class); }
        @Override public TypeName getExtensionType() { return ClassName.get("org.hl7.fhir.r4.model", "Extension"); }
        @Override public TypeName getBaseType() { return ClassName.get("org.hl7.fhir.r4.model", "Base"); }
        @Override public TypeName getGenericType() { return ClassName.get("org.hl7.fhir.r4.model", "Type"); }
        @Override public TypeName getCodingType() { return ClassName.get("org.hl7.fhir.r4.model", "Coding"); }
        @Override public TypeName getPropertyType() { return ClassName.get("org.hl7.fhir.r4.model", "Property"); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return URI.create("http://example.org/" + reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return URI.create("http://example.org/" + reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Minimal stub for IAccessorProvider (methods never used in tests) */
    private static class StubAccessorProvider implements IAccessorProvider {
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(de.fhlintstone.accessors.model.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IStructureDefinitionAccessor provideStructureDefinitionAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(de.fhlintstone.accessors.model.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.IValueSetAccessor provideValueSetAccessor(URI uri) throws UnresolvableURIException { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(de.fhlintstone.accessors.model.IBaseResource resource) { return null; }
        @Override public de.fhlintstone.accessors.model.ICodeSystemAccessor provideCodeSystemAccessor(URI uri) throws UnresolvableURIException { return null; }
    }

    /* ----------------------------------------------------------------------
     * Tests for private helper methods (accessed via reflection)
     * ---------------------------------------------------------------------- */

    @Test
    public void testInitializeTopLevelBuilderAddsAnnotationsAndJavadoc() throws Exception {
        // build a top‑level class with description and a RESOURCE annotation
        ClassName className = ClassName.get("com.example", "MyResource");
        StubTopLevelClass top = new StubTopLevelClass(
                className,
                ClassName.get(Object.class),
                false,
                "MyResource",
                "http://example.org/StructureDefinition/MyResource",
                false,
                Optional.of(ClassAnnotation.RESOURCE),
                ImmutableList.of(),
                ImmutableList.of(),
                tempFolder.newFolder().getAbsolutePath(),
                Optional.of("This is a test resource"),
                ImmutableList.of()
        );

        Method m = CodeEmitter.class.getDeclaredMethod("initializeTopLevelBuilder", ITopLevelClass.class);
        m.setAccessible(true);
        TypeSpec.Builder builder = (TypeSpec.Builder) m.invoke(emitter, top);
        TypeSpec spec = builder.build();

        // Verify @Generated annotation is present
        boolean hasGenerated = spec.annotations.stream()
                .anyMatch(a -> a.type.equals(ClassName.get(Generated.class)));
        assertTrue("Generated annotation should be present", hasGenerated);

        // Verify @ResourceDef annotation is present with correct profile value
        Optional<AnnotationSpec> resourceDef = spec.annotations.stream()
                .filter(a -> a.type.equals(ClassName.get(ResourceDef.class)))
                .findFirst();
        assertTrue("ResourceDef annotation should be present", resourceDef.isPresent());
        // the profile member is stored as a member; ensure it's set to the URL
        assertTrue(resourceDef.get().members.containsKey("profile"));
        assertEquals("http://example.org/StructureDefinition/MyResource",
                resourceDef.get().members.get("profile").get(0));

        // Verify javadoc contains the description string
        assertTrue(spec.javadoc.toString().contains("This is a test resource"));
    }

    @Test
    public void testInitializeNestedBuilderDatatypeAndBlock() throws Exception {
        // nested class with DATATYPE annotation
        ClassName nestedName = ClassName.get("com.example", "MyNested");
        StubNestedClass nested = new StubNestedClass(
                nestedName,
                ClassName.get(Object.class),
                false,
                "MyNested",
                "http://example.org/StructureDefinition/MyNested",
                false,
                Optional.of(ClassAnnotation.DATATYPE),
                ImmutableList.of(),
                ImmutableList.of(),
                "myNested"
        );

        Method m = CodeEmitter.class.getDeclaredMethod("initializeNestedBuilder", ITopLevelClass.class, INestedClass.class);
        m.setAccessible(true);
        TypeSpec.Builder builder = (TypeSpec.Builder) m.invoke(emitter, new StubTopLevelClass(
                ClassName.get("com.example", "Parent"),
                ClassName.get(Object.class),
                false,
                "Parent",
                "http://example.org/StructureDefinition/Parent",
                false,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                tempFolder.newFolder().getAbsolutePath(),
                Optional.empty(),
                ImmutableList.of()
        ), nested);
        TypeSpec spec = builder.build();

        // Verify @DatatypeDef annotation is present with correct name
        Optional<AnnotationSpec> datatypeDef = spec.annotations.stream()
                .filter(a -> a.type.equals(ClassName.get(DatatypeDef.class)))
                .findFirst();
        assertTrue(datatypeDef.isPresent());
        assertTrue(datatypeDef.get().members.containsKey("name"));
        assertEquals("MyNested", datatypeDef.get().members.get("name").get(0));
    }

    @Test(expected = GeneratorException.class)
    public void testInitializeNestedBuilderThrowsOnResourceAnnotation() throws Throwable {
        // nested class with RESOURCE annotation should cause GeneratorException
        StubNestedClass nested = new StubNestedClass(
                ClassName.get("com.example", "BadNested"),
                ClassName.get(Object.class),
                false,
                "BadNested",
                "http://example.org/StructureDefinition/BadNested",
                false,
                Optional.of(ClassAnnotation.RESOURCE),
                ImmutableList.of(),
                ImmutableList.of(),
                "badNested"
        );
        Method m = CodeEmitter.class.getDeclaredMethod("initializeNestedBuilder", ITopLevelClass.class, INestedClass.class);
        m.setAccessible(true);
        try {
            m.invoke(emitter,
                    new StubTopLevelClass(
                            ClassName.get("com.example", "Parent"),
                            ClassName.get(Object.class),
                            false,
                            "Parent",
                            "http://example.org/StructureDefinition/Parent",
                            false,
                            Optional.empty(),
                            ImmutableList.of(),
                            ImmutableList.of(),
                            tempFolder.newFolder().getAbsolutePath(),
                            Optional.empty(),
                            ImmutableList.of()),
                    nested);
        } catch (java.lang.reflect.InvocationTargetException e) {
            // unwrap the cause
            throw e.getCause();
        }
    }

    @Test
    public void testGetAdderForNewSingleTypeNamePrimitiveAndElement() throws Exception {
        // attribute with primitive type
        StubClassAttribute primitiveAttr = new StubClassAttribute(
                "value",
                "value",
                "value",
                ClassName.get("org.hl7.fhir.r4.model", "StringType"),
                ClassName.get("org.hl7.fhir.r4.model", "StringType"),
                ClassName.get(ArrayList.class),
                Optional.of(TypeName.INT), // primitive type present
                false,
                true,
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE,
                0,
                1,
                false,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                Optional.empty(),
                false,
                false,
                Optional.empty(),
                ImmutableList.of()
        );

        Method m = CodeEmitter.class.getDeclaredMethod("getAdderForNewSingleTypeName", IClassAttribute.class);
        m.setAccessible(true);
        String nameWithPrimitive = (String) m.invoke(emitter, primitiveAttr);
        assertEquals("addValueElement", nameWithPrimitive);

        // attribute without primitive type (element)
        StubClassAttribute elementAttr = new StubClassAttribute(
                "component",
                "component",
                "component",
                ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"),
                ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"),
                ClassName.get(ArrayList.class),
                Optional.empty(),
                false,
                true,
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT,
                0,
                1,
                false,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                Optional.empty(),
                false,
                false,
                Optional.empty(),
                ImmutableList.of()
        );
        String nameWithoutPrimitive = (String) m.invoke(emitter, elementAttr);
        assertEquals("addComponent", nameWithoutPrimitive);
    }

    @Test
    public void testGetFormatStringHandlesDifferentTypes() throws Exception {
        Method m = CodeEmitter.class.getDeclaredMethod("getFormatString", Object.class);
        m.setAccessible(true);
        // String -> $S
        assertEquals("$S", m.invoke(emitter, "hello"));
        // TypeName -> $T.class
        assertEquals("$T.class", m.invoke(emitter, TypeName.INT));
        // Integer -> $L
        assertEquals("$L", m.invoke(emitter, Integer.valueOf(5)));
    }

    @Test
    public void testAddAttributesCreatesFieldWithAnnotationsAndJavadoc() throws Exception {
        // attribute with a description and a dummy annotation @Deprecated
        Map<String, Object> params = Collections.emptyMap();
        StubClassAttributeAnnotation ann = new StubClassAttributeAnnotation(Deprecated.class, params);
        StubClassAttribute attr = new StubClassAttribute(
                "myField",
                "myField",
                "myField",
                TypeName.INT,
                TypeName.INT,
                TypeName.INT,
                Optional.empty(),
                false,
                false,
                AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE,
                0,
                1,
                false,
                Optional.of("Field description"),
                ImmutableList.of(),
                ImmutableList.of(),
                Optional.empty(),
                false,
                false,
                Optional.empty(),
                ImmutableList.of(ann)
        );

        // build a dummy class data container
        StubTopLevelClass top = new StubTopLevelClass(
                ClassName.get("com.example", "Dummy"),
                ClassName.get(Object.class),
                false,
                "Dummy",
                "http://example.org/Dummy",
                false,
                Optional.empty(),
                ImmutableList.of(attr),
                ImmutableList.of(),
                tempFolder.newFolder().getAbsolutePath(),
                Optional.empty(),
                ImmutableList.of()
        );

        Method addAttrs = CodeEmitter.class.getDeclaredMethod("addAttributes", TypeSpec.Builder.class, IClassData.class);
        addAttrs.setAccessible(true);
        TypeSpec.Builder builder = TypeSpec.classBuilder("Dummy");
        addAttrs.invoke(emitter, builder, top);
        TypeSpec spec = builder.build();

        // Verify field exists
        Optional<FieldSpec> fieldOpt = spec.fieldSpecs.stream()
                .filter(f -> f.name.equals("myField"))
                .findFirst();
        assertTrue("Field myField should be present", fieldOpt.isPresent());
        FieldSpec field = fieldOpt.get();

        // Verify type and modifiers
        assertEquals(TypeName.INT, field.type);
        assertTrue(field.modifiers.contains(javax.lang.model.element.Modifier.PRIVATE));

        // Verify javadoc
        assertTrue(field.javadoc.toString().contains("Field description"));

        // Verify @Deprecated annotation
        boolean hasDeprecated = field.annotations.stream()
                .anyMatch(a -> a.type.equals(ClassName.get(Deprecated.class)));
        assertTrue("@Deprecated annotation should be present", hasDeprecated);
    }

    @Test
    public void testGenerateMethodCreateAddsFactoryMethodWhenRulesPresent() throws Exception {
        // Fixed value rule: path = "TestClass.status", propertyName = "status", literal true, value "active"
        StubFixedValueRule rule = new StubFixedValueRule(
                "TestClass.status",
                "status",
                Optional.empty(),
                ClassName.get("org.hl7.fhir.r4.model", "CodeType"),
                Optional.of("active"),
                true,
                ImmutableList.of()
        );

        StubTopLevelClass top = new StubTopLevelClass(
                ClassName.get("com.example", "TestClass"),
                ClassName.get(Object.class),
                false,
                "TestClass",
                "http://example.org/TestClass",
                false,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(rule),
                tempFolder.newFolder().getAbsolutePath(),
                Optional.empty(),
                ImmutableList.of()
        );

        Method genCreate = CodeEmitter.class.getDeclaredMethod("generateMethodCreate", TypeSpec.Builder.class, IClassData.class);
        genCreate.setAccessible(true);
        TypeSpec.Builder builder = TypeSpec.classBuilder("TestClass");
        genCreate.invoke(emitter, builder, top);
        TypeSpec spec = builder.build();

        // Factory method "create" must be present
        Optional<MethodSpec> createMethod = spec.methodSpecs.stream()
                .filter(m -> m.name.equals("create"))
                .findFirst();
        assertTrue("Factory method create should be generated", createMethod.isPresent());

        // Verify that the method body contains the literal value "active"
        String methodBody = createMethod.get().toString();
        assertTrue(methodBody.contains("\"active\""));
    }

    @Test
    public void testFullGenerateWritesFile() throws Exception {
        // Simple attribute to force generation of some methods (e.g., addChild)
        StubClassAttribute attr = new StubClassAttribute(
                "value",
                "value",
                "value",
                ClassName.get("org.hl7.fhir.r4.model", "StringType"),
                ClassName.get("org.hl7.fhir.r4.model", "StringType"),
                ClassName.get(ArrayList.class),
                Optional.of(TypeName.INT), // primitive type present
                false,
                true, // repeating
                AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE,
                0,
                1,
                false,
                Optional.empty(),
                ImmutableList.of(),
                ImmutableList.of(),
                Optional.empty(),
                false,
                false,
                Optional.empty(),
                ImmutableList.of()
        );

        File outDir = tempFolder.newFolder("generated");
        StubTopLevelClass top = new StubTopLevelClass(
                ClassName.get("com.generated", "GeneratedClass"),
                ClassName.get("org.hl7.fhir.r4.model", "BackboneElement"),
                false,
                "GeneratedClass",
                "http://example.org/GeneratedClass",
                false,
                Optional.empty(),
                ImmutableList.of(attr),
                ImmutableList.of(),
                outDir.getAbsolutePath(),
                Optional.empty(),
                ImmutableList.of()
        );

        // invoke public generate – this should write a .java file
        emitter.generate(top);

        // Verify that a .java file exists in the output directory
        File[] files = outDir.listFiles((dir, name) -> name.equals("GeneratedClass.java"));
        assertNotNull("Output directory should be readable", files);
        assertEquals("Exactly one generated file expected", 1, files.length);
        assertTrue("Generated file should exist", files[0].exists());
        // basic sanity check: file should contain the class name
        String content = new String(java.nio.file.Files.readAllBytes(files[0].toPath()));
        assertTrue(content.contains("class GeneratedClass"));
    }
}
