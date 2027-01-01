package de.fhlintstone.generator.structuredefinition;
import de.fhlintstone.fhir.ClassAnnotation;
import org.hamcrest.Description;


import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.FixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.PrimitiveDatatype;
import de.fhlintstone.accessors.model.StringifiedValue;
import de.fhlintstone.accessors.implementations.TypeLocatorException;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;

import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.FixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;

import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.code.FixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ClassData;

import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableCollection;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.*;
import java.util.function.Function;

/**
 * Comprehensive JUnit‑4 test suite for {@link StructureDefinitionGenerator}.
 *
 * The tests deliberately avoid any external mocking framework – concrete stub
 * implementations are supplied for all required interfaces.  Private methods
 * are exercised via reflection, while the public {@code generate} method is
 * verified through a {@link StubCodeEmitter} that records the generated
 * {@link TopLevelClass}.
 */
public class StructureDefinitionGeneratorTest {

    /* --------------------------------------------------------------------- *
     *  Stub implementations
     * --------------------------------------------------------------------- */

    /** Very small stub of {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Map<TypeName, Boolean> derivedFromPrimitive = new HashMap<>();
        private final Map<TypeName, Optional<TypeName>> primitiveMap = new HashMap<>();
        private final Map<TypeName, Optional<String>> castingMethodMap = new HashMap<>();

        void setDerivedFromPrimitive(TypeName t, boolean v) { derivedFromPrimitive.put(t, v); }
        void setPrimitiveResult(TypeName t, Optional<TypeName> v) { primitiveMap.put(t, v); }
        void setCastingMethod(TypeName t, Optional<String> v) { castingMethodMap.put(t, v); }

        @Override public Optional<TypeName> determineType(URI resourceURI) { throw new UnsupportedOperationException(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) throws TypeLocatorException { throw new UnsupportedOperationException(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element, Function<URI, Optional<TypeName>> preferredTypeMapper) throws TypeLocatorException { throw new UnsupportedOperationException(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { throw new UnsupportedOperationException(); }
        @Override public TypeName getConfigurationType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBackboneElementType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getExtensionType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getBaseType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getGenericType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getCodingType() { throw new UnsupportedOperationException(); }
        @Override public TypeName getPropertyType() { throw new UnsupportedOperationException(); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) {
            return derivedFromPrimitive.getOrDefault(type, false);
        }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) {
            return castingMethodMap.getOrDefault(targetType, Optional.empty());
        }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { throw new UnsupportedOperationException(); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { throw new UnsupportedOperationException(); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
            return primitiveMap.getOrDefault(frameworkType, Optional.empty());
        }
    }

    /** Stub {@link ICodeEmitter} that simply captures the generated class. */
    private static class StubCodeEmitter implements ICodeEmitter {
        ITopLevelClass generated;

        @Override public void generate(ITopLevelClass topLevelClass) {
            this.generated = topLevelClass;
        }
    }

    /** Minimal stub for {@link ITypeInformation}. */
    private static class StubTypeInformation implements ITypeInformation {
        private final URI resourceURI;
        private final TypeName typeName;
        private final Optional<StructureDefinitionClassConfiguration> topLevelConfig;
        private final Optional<NestedClassConfiguration> nestedConfig;
        private final Optional<TypeName> parentTypeName;
        private final List<ITypeAttribute> attributes;
        private final List<ITypeFixedValue> fixedValues;
        private final List<ITypeInformation> nestedTypes;
        private final String definitionName;
        private final Optional<String> description;
        private final Optional<String> elementId;
        private final Optional<ClassAnnotation> classAnnotation;

        StubTypeInformation(Builder builder) {
            this.resourceURI = builder.resourceURI;
            this.typeName = builder.typeName;
            this.topLevelConfig = Optional.ofNullable(builder.topLevelConfig);
            this.nestedConfig = Optional.ofNullable(builder.nestedConfig);
            this.parentTypeName = Optional.ofNullable(builder.parentTypeName);
            this.attributes = builder.attributes;
            this.fixedValues = builder.fixedValues;
            this.nestedTypes = builder.nestedTypes;
            this.definitionName = builder.definitionName;
            this.description = Optional.ofNullable(builder.description);
            this.elementId = Optional.ofNullable(builder.elementId);
            this.classAnnotation = Optional.ofNullable(builder.classAnnotation);
        }

        static class Builder {
            URI resourceURI = URI.create("urn:test");
            TypeName typeName = ClassName.get("test", "Dummy");
            StructureDefinitionClassConfiguration topLevelConfig;
            NestedClassConfiguration nestedConfig;
            TypeName parentTypeName;
            List<ITypeAttribute> attributes = Collections.emptyList();
            List<ITypeFixedValue> fixedValues = Collections.emptyList();
            List<ITypeInformation> nestedTypes = Collections.emptyList();
            String definitionName = "Dummy";
            String description;
            String elementId;
            ClassAnnotation classAnnotation;

            Builder withResourceURI(URI uri) { this.resourceURI = uri; return this; }
            Builder withTypeName(TypeName tn) { this.typeName = tn; return this; }
            Builder withTopLevelConfig(StructureDefinitionClassConfiguration cfg) { this.topLevelConfig = cfg; return this; }
            Builder withNestedConfig(NestedClassConfiguration cfg) { this.nestedConfig = cfg; return this; }
            Builder withParentTypeName(TypeName tn) { this.parentTypeName = tn; return this; }
            Builder withAttributes(List<ITypeAttribute> attrs) { this.attributes = attrs; return this; }
            Builder withFixedValues(List<ITypeFixedValue> fixes) { this.fixedValues = fixes; return this; }
            Builder withNestedTypes(List<ITypeInformation> nested) { this.nestedTypes = nested; return this; }
            Builder withDefinitionName(String name) { this.definitionName = name; return this; }
            Builder withDescription(String desc) { this.description = desc; return this; }
            Builder withElementId(String id) { this.elementId = id; return this; }
            Builder withClassAnnotation(ClassAnnotation ann) { this.classAnnotation = ann; return this; }
            StubTypeInformation build() { return new StubTypeInformation(this); }
        }

        @Override public URI getResourceURI() { return resourceURI; }
        @Override public de.fhir.r4.model.IBaseResource getResource() { throw new UnsupportedOperationException(); }
        @Override public Optional<String> getElementId() { return elementId; }
        @Override public boolean isGenerated() { return true; }
        @Override public String getDefinitionName() { return definitionName; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public TypeName getTypeName() { return typeName; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return topLevelConfig; }
        @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return nestedConfig; }
        @Override public Optional<TypeName> getParentTypeName() { return parentTypeName; }
        @Override public ImmutableList<ITypeAttribute> getAttributes() { return ImmutableList.copyOf(attributes); }
        @Override public ImmutableList<ITypeFixedValue> getFixedValues() { return ImmutableList.copyOf(fixedValues); }
        @Override public ImmutableList<ITypeInformation> getNestedTypes() { return ImmutableList.copyOf(nestedTypes); }
    }

    /** Minimal stub for {@link ITypeAttribute}. */
    private static class StubTypeAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;
        private final String elementId;
        private final int min;
        private final int max;
        private final TypeName attributeType;
        private final List<IMappedType> modelTypes;
        private final boolean extension;
        private final boolean modifier;
        private final Optional<String> extensionUrl;
        private final Optional<String> definition;
        private final Optional<String> shortDefinition;
        private final Optional<String> bindingValueSet;

        StubTypeAttribute(String javaName, String fhirName, String elementId,
                          int min, int max, TypeName attributeType,
                          List<IMappedType> modelTypes,
                          boolean extension, boolean modifier,
                          Optional<String> extensionUrl,
                          Optional<String> definition,
                          Optional<String> shortDefinition,
                          Optional<String> bindingValueSet) {
            this.javaName = javaName;
            this.fhirName = fhirName;
            this.elementId = elementId;
            this.min = min;
            this.max = max;
            this.attributeType = attributeType;
            this.modelTypes = modelTypes;
            this.extension = extension;
            this.modifier = modifier;
            this.extensionUrl = extensionUrl;
            this.definition = definition;
            this.shortDefinition = shortDefinition;
            this.bindingValueSet = bindingValueSet;
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public IElementDefinitionAccessor getElement() { throw new UnsupportedOperationException(); }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public ImmutableCollection<IMappedType> getModelTypes() { return ImmutableList.copyOf(modelTypes); }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifier() { return modifier; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public Optional<String> getShortDefinition() { return shortDefinition; }
        @Override public Optional<String> getBindingValueSet() { return bindingValueSet; }
    }

    /** Minimal stub for {@link IMappedType}. */
    private static class StubMappedType implements IMappedType {
        private final Optional<String> typeCode;

        StubMappedType(Optional<String> typeCode) { this.typeCode = typeCode; }

        @Override public Optional<String> getProfile() { return Optional.empty(); }
        @Override public Optional<URI> getProfileURI() { return Optional.empty(); }
        @Override public Optional<String> getTypeCode() { return typeCode; }
        @Override public Optional<URI> getTypeCodeURI() { return Optional.empty(); }
        @Override public Optional<TypeName> getPreferredType() { return Optional.empty(); }
        @Override public Optional<TypeName> getFrameworkType() { return Optional.empty(); }
        @Override public Optional<TypeName> getType() { return Optional.empty(); }
    }

    /** Minimal stub for {@link ITypeFixedValue}. */
    private static class StubFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<StringifiedValue> value;
        private final List<ITypeFixedValue> componentValues;

        StubFixedValue(boolean complex, String elementId, String elementPath,
                       String localName, TypeName type,
                       Optional<StringifiedValue> value,
                       List<ITypeFixedValue> componentValues) {
            this.complex = complex;
            this.elementId = elementId;
            this.elementPath = elementPath;
            this.localName = localName;
            this.type = type;
            this.value = value;
            this.componentValues = componentValues;
        }

        @Override public boolean isComplex() { return complex; }
        @Override public String getElementId() { return elementId; }
        @Override public String getElementPath() { return elementPath; }
        @Override public String getLocalName() { return localName; }
        @Override public TypeName getType() { return type; }
        @Override public Optional<StringifiedValue> getValue() { return value; }
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() { return ImmutableList.copyOf(componentValues); }
    }

    /** Stub for {@link StructureDefinitionClassConfiguration}. */
    private static class StubClassConfig extends StructureDefinitionClassConfiguration {
        private final StructureClassInstantiation inst;

        StubClassConfig(StructureClassInstantiation inst) { this.inst = inst; }

        @Override public StructureClassInstantiation getInstantiation() { return inst; }
    }

    /** Stub for {@link NestedClassConfiguration}. */
    private static class StubNestedConfig extends NestedClassConfiguration {
        private final StructureClassInstantiation inst;

        StubNestedConfig(StructureClassInstantiation inst) { this.inst = inst; }

        @Override public StructureClassInstantiation getInstantiation() { return inst; }
    }

    /** Stub for {@link StringifiedValue}. */
    private static class StubStringifiedValue extends StringifiedValue {
        private final String value;
        private final boolean literal;

        StubStringifiedValue(String value, boolean literal) {
            super(value, literal);
            this.value = value;
            this.literal = literal;
        }

        @Override public String getValue() { return value; }
        @Override public boolean isLiteral() { return literal; }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to invoke private methods via reflection
     * --------------------------------------------------------------------- */

    private static Object invokePrivate(Object target, String methodName, Class<?>... paramTypes) throws Exception {
        Method m = StructureDefinitionGenerator.class.getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target);
    }

    private static Object invokePrivate(Object target, String methodName, Object... args) throws Exception {
        Class<?>[] types = Arrays.stream(args).map(Object::getClass).toArray(Class[]::new);
        return invokePrivate(target, methodName, types);
    }

    /* --------------------------------------------------------------------- *
     *  Tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGenerateCreatesTopLevelClassAndInvokesCodeEmitter() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ClassName className = ClassName.get("test.pkg", "MyClass");
        ClassName parentName = ClassName.get("test.pkg", "ParentClass");

        StubClassConfig classConfig = new StubClassConfig(StructureClassInstantiation.DEFAULT);
        StubTypeInformation typeInfo = new StubTypeInformation.Builder()
                .withTypeName(className)
                .withParentTypeName(parentName)
                .withTopLevelConfig(classConfig)
                .withAttributes(Collections.emptyList())
                .withFixedValues(Collections.emptyList())
                .withNestedTypes(Collections.emptyList())
                .build();

        ProcessConfiguration dummyConfig = new ProcessConfiguration(); // assume default ctor works

        // Act
        generator.generate(dummyConfig, typeInfo);

        // Assert
        assertNotNull("CodeEmitter should have received a generated class", emitter.generated);
        assertTrue(emitter.generated instanceof TopLevelClass);
        TopLevelClass generated = (TopLevelClass) emitter.generated;
        assertEquals(className, generated.getClassName());
        assertEquals(parentName, generated.getSuperclassName());
        assertFalse(generated.isAbstractClass());
        assertEquals(0, generated.getAttributes().size());
        assertEquals(0, generated.getFixedValueRules().size());
        assertEquals(0, generated.getNestedClasses().size());
    }

    @Test(expected = GeneratorException.class)
    public void testGenerateThrowsWhenTypeNameIsNotClassName() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        // Parameterized type (not a ClassName)
        TypeName paramType = ParameterizedTypeName.get(
                ClassName.get("java.util", "List"),
                ClassName.get("java.lang", "String"));

        StubClassConfig classConfig = new StubClassConfig(StructureClassInstantiation.DEFAULT);
        StubTypeInformation typeInfo = new StubTypeInformation.Builder()
                .withTypeName(paramType)
                .withParentTypeName(ClassName.get("test.pkg", "Parent"))
                .withTopLevelConfig(classConfig)
                .build();

        ProcessConfiguration dummyConfig = new ProcessConfiguration();

        // Act
        generator.generate(dummyConfig, typeInfo);
        // Expect exception
    }

    @Test
    public void testGetAttributeDescriptionBothPresent() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1, ClassName.get("java.lang", "String"),
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.of("Long definition text."),
                Optional.of("Short def."),
                Optional.empty());

        // Act
        Optional<String> description = (Optional<String>) invokePrivate(generator, "getAttributeDescription", ITypeAttribute.class, attr);

        // Assert
        assertTrue(description.isPresent());
        assertEquals("Short def.\n\nLong definition text.", description.get());
    }

    @Test
    public void testGetAttributeDescriptionNonePresent() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1, ClassName.get("java.lang", "String"),
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        Optional<String> description = (Optional<String>) invokePrivate(generator, "getAttributeDescription", ITypeAttribute.class, attr);

        // Assert
        assertTrue(description.isPresent());
        assertEquals("FHIR element fhirName (no further definition provided in the model).", description.get());
    }

    @Test
    public void testGetAttributeAnnotationsAllPresent() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                1, 5, ClassName.get("java.lang", "String"),
                Collections.emptyList(),
                true, true,
                Optional.of("http://example.org/ext"),
                Optional.of("Definition text"),
                Optional.of("Short def"),
                Optional.of("http://example.org/valueset"));

        // Act
        Collection<IClassAttributeAnnotation> anns = (Collection<IClassAttributeAnnotation>)
                invokePrivate(generator, "getAttributeAnnotations", ITypeAttribute.class, attr);

        // Assert
        assertEquals(4, anns.size()); // Child, Extension, Description, Binding
        // verify that each expected annotation type is present
        Set<ClassName> types = new HashSet<>();
        for (IClassAttributeAnnotation ann : anns) {
            types.add(ann.getAnnotation());
        }
        assertTrue(types.contains(ClassName.get(Child.class)));
        assertTrue(types.contains(ClassName.get(Extension.class)));
        assertTrue(types.contains(ClassName.get(Description.class)));
        assertTrue(types.contains(ClassName.get(Binding.class)));
    }

    @Test
    public void testGenerateAttributeAnnotationChildParameters() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        // Two model types to trigger the 'type' parameter
        IMappedType mt1 = new StubMappedType(Optional.of("type1"));
        IMappedType mt2 = new StubMappedType(Optional.of("type2"));
        List<IMappedType> modelTypes = List.of(mt1, mt2);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                2, 3, ClassName.get("java.lang", "String"),
                modelTypes,
                false, true,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        IClassAttributeAnnotation childAnn = (IClassAttributeAnnotation)
                invokePrivate(generator, "generateAttributeAnnotationChild", ITypeAttribute.class, attr);

        // Assert
        ImmutableMap<String, Object> params = childAnn.getParameters();
        assertEquals("fhirName", params.get("name"));
        assertEquals(2, params.get("min"));
        assertEquals(3, params.get("max"));
        assertTrue((Boolean) params.get("modifier"));
        // The 'type' parameter should be an array of TypeName
        Object typeParam = params.get("type");
        assertTrue(typeParam instanceof TypeName[]);
        TypeName[] typeArray = (TypeName[]) typeParam;
        assertEquals(2, typeArray.length);
    }

    @Test
    public void testGetAttributePrimitiveTypeWhenRepeatingReturnsEmpty() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 5, ClassName.get("java.lang", "String"),
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        Optional<TypeName> result = (Optional<TypeName>)
                invokePrivate(generator, "getAttributePrimitiveType", ITypeAttribute.class, attr);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testGetAttributePrimitiveTypeSingleReturnsLocatorResult() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        ClassName primitive = ClassName.get("java.lang", "String");
        locator.setPrimitiveResult(primitive, Optional.of(primitive));

        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1, primitive,
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        Optional<TypeName> result = (Optional<TypeName>)
                invokePrivate(generator, "getAttributePrimitiveType", ITypeAttribute.class, attr);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(primitive, result.get());
    }

    @Test
    public void testGetAttributeCollectionTypeRepeatingPrimitive() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 3, TypeName.INT, // primitive int
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        TypeName result = (TypeName) invokePrivate(generator, "getAttributeCollectionType",
                ITypeAttribute.class, attr, ClassName.get(List.class));

        // Assert
        assertTrue(result instanceof ParameterizedTypeName);
        ParameterizedTypeName ptn = (ParameterizedTypeName) result;
        assertEquals(ClassName.get(List.class), ptn.rawType);
        // boxed type should be Integer
        assertEquals(ClassName.get(Integer.class), ptn.typeArguments.get(0));
    }

    @Test
    public void testGetAttributeCollectionTypeRepeatingNonPrimitive() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ClassName custom = ClassName.get("my.pkg", "CustomType");
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 5, custom,
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        TypeName result = (TypeName) invokePrivate(generator, "getAttributeCollectionType",
                ITypeAttribute.class, attr, ClassName.get(ArrayList.class));

        // Assert
        assertTrue(result instanceof ParameterizedTypeName);
        ParameterizedTypeName ptn = (ParameterizedTypeName) result;
        assertEquals(ClassName.get(ArrayList.class), ptn.rawType);
        assertEquals(custom, ptn.typeArguments.get(0));
    }

    @Test
    public void testGetAttributeCollectionTypeNonRepeatingReturnsOriginal() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ClassName custom = ClassName.get("my.pkg", "CustomType");
        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1, custom,
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        TypeName result = (TypeName) invokePrivate(generator, "getAttributeCollectionType",
                ITypeAttribute.class, attr, ClassName.get(List.class));

        // Assert
        assertEquals(custom, result);
    }

    @Test
    public void testGetAttributeAccessorGenerationMode_MultiTypeRepeating() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        // Simulate two model types (multi‑type) with max>1
        IMappedType mt1 = new StubMappedType(Optional.of("typeA"));
        IMappedType mt2 = new StubMappedType(Optional.of("typeB"));
        List<IMappedType> modelTypes = List.of(mt1, mt2);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 5, ClassName.get("java.lang", "Object"),
                modelTypes,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Primitive type absent
        Optional<TypeName> primitive = Optional.empty();

        // Act
        AccessorGenerationMode mode = (AccessorGenerationMode) invokePrivate(
                generator, "getAttributeAccessorGenerationMode", ITypeAttribute.class, attr, Optional.class, primitive);

        // Assert
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING, mode);
    }

    @Test
    public void testGetAttributeAccessorGenerationMode_SingleTypeRepeatingPrimitive() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        ClassName prim = ClassName.get("java.lang", "String");
        locator.setPrimitiveResult(prim, Optional.of(prim));

        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 3, prim,
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        Optional<TypeName> primitive = (Optional<TypeName>) invokePrivate(generator, "getAttributePrimitiveType", ITypeAttribute.class, attr);

        // Act
        AccessorGenerationMode mode = (AccessorGenerationMode) invokePrivate(
                generator, "getAttributeAccessorGenerationMode", ITypeAttribute.class, attr, Optional.class, primitive);

        // Assert
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE, mode);
    }

    @Test
    public void testGetPropertyTypesReturnsAllPresentCodes() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        IMappedType mt1 = new StubMappedType(Optional.of("codeA"));
        IMappedType mt2 = new StubMappedType(Optional.of("codeB"));
        List<IMappedType> modelTypes = List.of(mt1, mt2);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1,
                ClassName.get("java.lang", "Object"),
                modelTypes,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        Iterable<String> result = (Iterable<String>) invokePrivate(generator, "getPropertyTypes", ITypeAttribute.class, attr);

        // Assert
        List<String> list = new ArrayList<>();
        result.forEach(list::add);
        assertEquals(List.of("codeA", "codeB"), list);
    }

    @Test
    public void testGetBaseCastingMethodDelegatesToLocator() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        ClassName target = ClassName.get("my.pkg", "Target");
        locator.setCastingMethod(target, Optional.of("castToTarget"));
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeAttribute attr = new StubTypeAttribute(
                "javaName", "fhirName", "elemId",
                0, 1,
                target,
                Collections.emptyList(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());

        // Act
        Optional<String> result = (Optional<String>) invokePrivate(generator, "getBaseCastingMethod", ITypeAttribute.class, attr);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("castToTarget", result.get());
    }

    @Test
    public void testCreateFixedValueRuleSimple() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        StringifiedValue val = new StubStringifiedValue("42", true);
        ITypeFixedValue fixed = new StubFixedValue(
                false, "elemId", "path.to.elem", "localName",
                ClassName.get("java.lang", "Integer"),
                Optional.of(val),
                Collections.emptyList());

        // Act
        IFixedValueRule rule = (IFixedValueRule) invokePrivate(generator, "createFixedValueRule", ITypeFixedValue.class, fixed, Optional.class, Optional.empty());

        // Assert
        assertEquals("path.to.elem", rule.getPath());
        assertEquals("localName", rule.getPropertyName());
        assertFalse(rule.getPrefix().isPresent());
        assertEquals(ClassName.get("java.lang", "Integer"), rule.getPropertyType());
        assertTrue(rule.getValue().isPresent());
        assertEquals("42", rule.getValue().get());
        assertTrue(rule.isLiteral());
        assertEquals(0, rule.getProperties().size());
    }

    @Test
    public void testCreateFixedValueRuleComplexNested() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        // Component (simple) value
        StringifiedValue compVal = new StubStringifiedValue("comp", false);
        ITypeFixedValue component = new StubFixedValue(
                false, "compId", "parent.path.comp", "compLocal",
                ClassName.get("java.lang", "String"),
                Optional.of(compVal),
                Collections.emptyList());

        // Complex parent
        ITypeFixedValue complex = new StubFixedValue(
                true, "parentId", "parent.path", "parentLocal",
                ClassName.get("my.pkg", "ParentType"),
                Optional.empty(),
                List.of(component));

        // Act
        IFixedValueRule rule = (IFixedValueRule) invokePrivate(generator, "createFixedValueRule", ITypeFixedValue.class, complex, Optional.class, Optional.empty());

        // Assert
        assertEquals("parent.path", rule.getPath());
        assertEquals("parentLocal", rule.getPropertyName());
        assertEquals(1, rule.getProperties().size());
        IFixedValueRule child = rule.getProperties().get(0);
        assertEquals("parent.path.comp", child.getPath());
        assertEquals("compLocal", child.getPropertyName());
        assertEquals("comp", child.getValue().orElse(""));
    }

    @Test
    public void testCreateFixedValuesAddsAllToClassData() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        ITypeFixedValue fv1 = new StubFixedValue(
                false, "id1", "path1", "local1",
                ClassName.get("java.lang", "String"),
                Optional.empty(),
                Collections.emptyList());

        ITypeFixedValue fv2 = new StubFixedValue(
                false, "id2", "path2", "local2",
                ClassName.get("java.lang", "Integer"),
                Optional.empty(),
                Collections.emptyList());

        ClassData classData = new TopLevelClass.Builder()
                .withOutputPath("out")
                .withClassName(ClassName.get("test.pkg", "Dummy"))
                .withSuperclassName(ClassName.get("test.pkg", "Parent"))
                .withAbstractClass(false)
                .withDerivedFromPrimitiveType(false)
                .withStructureDefinitionURL("http://example.org")
                .withStructureDefinitionName("Dummy")
                .withDescription(Optional.empty())
                .withClassAnnotation(Optional.empty())
                .build();

        // Use reflection to invoke private method createFixedValues
        invokePrivate(generator, "createFixedValues", ClassData.class, ITypeInformation.class,
                classData, new StubTypeInformation.Builder()
                        .withFixedValues(List.of(fv1, fv2))
                        .withTopLevelConfig(new StubClassConfig(StructureClassInstantiation.DEFAULT))
                        .withParentTypeName(ClassName.get("test.pkg", "Parent"))
                        .build());

        // Assert
        assertEquals(2, classData.getFixedValueRules().size());
    }

    @Test
    public void testCreateNestedTypesAddsNestedClass() throws Exception {
        // Arrange
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();
        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        // nested type info
        StubNestedConfig nestedConfig = new StubNestedConfig(StructureClassInstantiation.DEFAULT);
        StubTypeInformation nestedInfo = new StubTypeInformation.Builder()
                .withTypeName(ClassName.get("test.pkg", "Nested"))
                .withParentTypeName(ClassName.get("test.pkg", "Parent"))
                .withNestedConfig(nestedConfig)
                .withTopLevelConfig(new StubClassConfig(StructureClassInstantiation.DEFAULT))
                .withAttributes(Collections.emptyList())
                .withFixedValues(Collections.emptyList())
                .build();

        // top level class data
        TopLevelClass topLevel = new TopLevelClass.Builder()
                .withOutputPath("out")
                .withClassName(ClassName.get("test.pkg", "Top"))
                .withSuperclassName(ClassName.get("test.pkg", "Parent"))
                .withAbstractClass(false)
                .withDerivedFromPrimitiveType(false)
                .withStructureDefinitionURL("http://example.org")
                .withStructureDefinitionName("Top")
                .withDescription(Optional.empty())
                .withClassAnnotation(Optional.empty())
                .build();

        // Act
        invokePrivate(generator, "createNestedTypes", TopLevelClass.class, ITypeInformation.class,
                topLevel, new StubTypeInformation.Builder()
                        .withNestedTypes(List.of(nestedInfo))
                        .withTopLevelConfig(new StubClassConfig(StructureClassInstantiation.DEFAULT))
                        .withParentTypeName(ClassName.get("test.pkg", "Parent"))
                        .build());

        // Assert
        assertEquals(1, topLevel.getNestedClasses().size());
        INestedClass nestedClass = topLevel.getNestedClasses().get(0);
        assertEquals(ClassName.get("test.pkg", "Nested"), ((NestedClass) nestedClass).getClassName());
    }
}
