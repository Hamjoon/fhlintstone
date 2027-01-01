package de.fhlintstone.generator.structuredefinition;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.INestedClass;


import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.FixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.accessors.model.StringifiedValue;
import org.junit.Test;

import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;

public class StructureDefinitionGeneratorTest {

    /** -----------------------------------------------------------------
     *  Helper stub implementations used throughout the test suite
     * ----------------------------------------------------------------- */

    /** Minimal stub for {@link IFrameworkTypeLocator}. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        private final Set<TypeName> primitiveDerived = new HashSet<>();
        private final Map<TypeName, TypeName> primitiveMap = new HashMap<>();
        private final Map<TypeName, String> castingMap = new HashMap<>();

        void addDerivedFromPrimitive(TypeName type) { primitiveDerived.add(type); }
        void mapPrimitive(TypeName framework, TypeName primitive) { primitiveMap.put(framework, primitive); }
        void addCastingMethod(TypeName target, String method) { castingMap.put(target, method); }

        @Override
        public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }

        @Override
        public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(
                de.fhlintstone.accessors.model.IElementDefinitionAccessor element) { return com.google.common.collect.ImmutableList.of(); }

        @Override
        public com.google.common.collect.ImmutableCollection<IMappedType> determineModelTypes(
                de.fhlintstone.accessors.model.IElementDefinitionAccessor element,
                java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return com.google.common.collect.ImmutableList.of(); }

        @Override
        public TypeName getPrimitiveType(de.fhlintstone.accessors.model.PrimitiveDatatype type) { return null; }

        @Override
        public TypeName getConfigurationType() { return null; }

        @Override
        public TypeName getBackboneElementType() { return null; }

        @Override
        public TypeName getExtensionType() { return null; }

        @Override
        public TypeName getBaseType() { return null; }

        @Override
        public TypeName getGenericType() { return null; }

        @Override
        public TypeName getCodingType() { return null; }

        @Override
        public TypeName getPropertyType() { return null; }

        @Override
        public boolean isDerivedFromPrimitiveType(TypeName type) {
            return primitiveDerived.contains(type);
        }

        @Override
        public Optional<String> getBaseCastingMethod(TypeName targetType) {
            return Optional.ofNullable(castingMap.get(targetType));
        }

        @Override
        public URI makeAbsoluteStructureDefinitionReference(String reference) { return null; }

        @Override
        public URI makeAbsoluteValueSetReference(String reference) { return null; }

        @Override
        public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) {
            return Optional.ofNullable(primitiveMap.get(frameworkType));
        }
    }

    /** Minimal stub for {@link ICodeEmitter}. */
    private static class StubCodeEmitter implements ICodeEmitter {
        private TopLevelClass generated;

        @Override
        public void generate(de.fhlintstone.generator.structuredefinition.code.ITopLevelClass topLevelClass) {
            this.generated = (TopLevelClass) topLevelClass;
        }

        TopLevelClass getGenerated() { return generated; }
    }

    /** Minimal stub for {@link ITypeInformation}. */
    private static class StubTypeInformation implements ITypeInformation {
        private final URI resourceURI;
        private final TypeName typeName;
        private final Optional<ClassAnnotation> classAnnotation;
        private final Optional<StructureDefinitionClassConfiguration> topLevelConfig;
        private final Optional<NestedClassConfiguration> nestedConfig;
        private final Optional<TypeName> parentTypeName;
        private final List<ITypeAttribute> attributes;
        private final List<ITypeFixedValue> fixedValues;
        private final List<ITypeInformation> nestedTypes;
        private final String definitionName;
        private final Optional<String> description;

        StubTypeInformation(Builder builder) {
            this.resourceURI = builder.resourceURI;
            this.typeName = builder.typeName;
            this.classAnnotation = Optional.ofNullable(builder.classAnnotation);
            this.topLevelConfig = Optional.ofNullable(builder.topLevelConfig);
            this.nestedConfig = Optional.ofNullable(builder.nestedConfig);
            this.parentTypeName = Optional.ofNullable(builder.parentTypeName);
            this.attributes = Collections.unmodifiableList(builder.attributes);
            this.fixedValues = Collections.unmodifiableList(builder.fixedValues);
            this.nestedTypes = Collections.unmodifiableList(builder.nestedTypes);
            this.definitionName = builder.definitionName;
            this.description = Optional.ofNullable(builder.description);
        }

        static class Builder {
            URI resourceURI = URI.create("http://example.org/StructureDefinition/Test");
            TypeName typeName;
            ClassAnnotation classAnnotation;
            StructureDefinitionClassConfiguration topLevelConfig;
            NestedClassConfiguration nestedConfig;
            TypeName parentTypeName;
            List<ITypeAttribute> attributes = new ArrayList<>();
            List<ITypeFixedValue> fixedValues = new ArrayList<>();
            List<ITypeInformation> nestedTypes = new ArrayList<>();
            String definitionName = "TestDefinition";
            String description;

            Builder typeName(TypeName tn) { this.typeName = tn; return this; }
            Builder parent(TypeName pt) { this.parentTypeName = pt; return this; }
            Builder topLevelConfig(StructureDefinitionClassConfiguration cfg) { this.topLevelConfig = cfg; return this; }
            Builder nestedConfig(NestedClassConfiguration cfg) { this.nestedConfig = cfg; return this; }
            Builder attribute(ITypeAttribute attr) { this.attributes.add(attr); return this; }
            Builder fixedValue(ITypeFixedValue fv) { this.fixedValues.add(fv); return this; }
            Builder nested(ITypeInformation nt) { this.nestedTypes.add(nt); return this; }
            Builder definitionName(String name) { this.definitionName = name; return this; }
            Builder description(String desc) { this.description = desc; return this; }
            StubTypeInformation build() { return new StubTypeInformation(this); }
        }

        @Override public URI getResourceURI() { return resourceURI; }
        @Override public de.fhlintstone.fhir.IBaseResource getResource() { return null; }
        @Override public Optional<String> getElementId() { return Optional.empty(); }
        @Override public boolean isGenerated() { return false; }
        @Override public String getDefinitionName() { return definitionName; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public TypeName getTypeName() { return typeName; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return topLevelConfig; }
        @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return nestedConfig; }
        @Override public Optional<TypeName> getParentTypeName() { return parentTypeName; }
        @Override public com.google.common.collect.ImmutableList<ITypeAttribute> getAttributes() {
            return com.google.common.collect.ImmutableList.copyOf(attributes);
        }
        @Override public com.google.common.collect.ImmutableList<ITypeFixedValue> getFixedValues() {
            return com.google.common.collect.ImmutableList.copyOf(fixedValues);
        }
        @Override public com.google.common.collect.ImmutableList<ITypeInformation> getNestedTypes() {
            return com.google.common.collect.ImmutableList.copyOf(nestedTypes);
        }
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

        StubTypeAttribute(Builder builder) {
            this.javaName = builder.javaName;
            this.fhirName = builder.fhirName;
            this.elementId = builder.elementId;
            this.min = builder.min;
            this.max = builder.max;
            this.attributeType = builder.attributeType;
            this.modelTypes = Collections.unmodifiableList(builder.modelTypes);
            this.extension = builder.extension;
            this.modifier = builder.modifier;
            this.extensionUrl = Optional.ofNullable(builder.extensionUrl);
            this.definition = Optional.ofNullable(builder.definition);
            this.shortDefinition = Optional.ofNullable(builder.shortDefinition);
            this.bindingValueSet = Optional.ofNullable(builder.bindingValueSet);
        }

        static class Builder {
            String javaName = "value";
            String fhirName = "value";
            String elementId = "value";
            int min = 0;
            int max = 1;
            TypeName attributeType = ClassName.get(String.class);
            List<IMappedType> modelTypes = new ArrayList<>();
            boolean extension = false;
            boolean modifier = false;
            String extensionUrl;
            String definition;
            String shortDefinition;
            String bindingValueSet;

            Builder javaName(String s) { this.javaName = s; return this; }
            Builder fhirName(String s) { this.fhirName = s; return this; }
            Builder elementId(String s) { this.elementId = s; return this; }
            Builder min(int m) { this.min = m; return this; }
            Builder max(int m) { this.max = m; return this; }
            Builder attributeType(TypeName tn) { this.attributeType = tn; return this; }
            Builder modelTypes(IMappedType... mts) { this.modelTypes.addAll(Arrays.asList(mts)); return this; }
            Builder extension(boolean b) { this.extension = b; return this; }
            Builder modifier(boolean b) { this.modifier = b; return this; }
            Builder extensionUrl(String url) { this.extensionUrl = url; return this; }
            Builder definition(String d) { this.definition = d; return this; }
            Builder shortDefinition(String sd) { this.shortDefinition = sd; return this; }
            Builder bindingValueSet(String bvs) { this.bindingValueSet = bvs; return this; }
            StubTypeAttribute build() { return new StubTypeAttribute(this); }
        }

        @Override public String getJavaName() { return javaName; }
        @Override public String getFhirName() { return fhirName; }
        @Override public String getElementId() { return elementId; }
        @Override public de.fhlintstone.accessors.model.IElementDefinitionAccessor getElement() { return null; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public com.google.common.collect.ImmutableCollection<IMappedType> getModelTypes() {
            return com.google.common.collect.ImmutableList.copyOf(modelTypes);
        }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifier() { return modifier; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public Optional<String> getShortDefinition() { return shortDefinition; }
        @Override public Optional<String> getBindingValueSet() { return bindingValueSet; }
    }

    /** Minimal stub for {@link ITypeFixedValue}. */
    private static class StubTypeFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<StringifiedValue> value;
        private final List<ITypeFixedValue> componentValues;

        StubTypeFixedValue(Builder builder) {
            this.complex = builder.complex;
            this.elementId = builder.elementId;
            this.elementPath = builder.elementPath;
            this.localName = builder.localName;
            this.type = builder.type;
            this.value = Optional.ofNullable(builder.value);
            this.componentValues = Collections.unmodifiableList(builder.componentValues);
        }

        static class Builder {
            boolean complex = false;
            String elementId = "elem";
            String elementPath = "Element";
            String localName = "elem";
            TypeName type = ClassName.get(String.class);
            StringifiedValue value;
            List<ITypeFixedValue> componentValues = new ArrayList<>();

            Builder complex(boolean c) { this.complex = c; return this; }
            Builder elementId(String id) { this.elementId = id; return this; }
            Builder elementPath(String p) { this.elementPath = p; return this; }
            Builder localName(String n) { this.localName = n; return this; }
            Builder type(TypeName tn) { this.type = tn; return this; }
            Builder value(StringifiedValue v) { this.value = v; return this; }
            Builder component(ITypeFixedValue cv) { this.componentValues.add(cv); return this; }
            StubTypeFixedValue build() { return new StubTypeFixedValue(this); }
        }

        @Override public boolean isComplex() { return complex; }
        @Override public String getElementId() { return elementId; }
        @Override public String getElementPath() { return elementPath; }
        @Override public String getLocalName() { return localName; }
        @Override public TypeName getType() { return type; }
        @Override public Optional<StringifiedValue> getValue() { return value; }
        @Override public com.google.common.collect.ImmutableList<ITypeFixedValue> getComponentValues() {
            return com.google.common.collect.ImmutableList.copyOf(componentValues);
        }
    }

    /** Simple stub for {@link StructureDefinitionClassConfiguration}. */
    private static class StubStructureDefinitionClassConfiguration extends StructureDefinitionClassConfiguration {
        private final StructureClassInstantiation instantiation;

        StubStructureDefinitionClassConfiguration(StructureClassInstantiation inst) {
            this.instantiation = inst;
        }

        @Override public StructureClassInstantiation getInstantiation() { return instantiation; }
    }

    /** Simple stub for {@link NestedClassConfiguration}. */
    private static class StubNestedClassConfiguration extends NestedClassConfiguration {
        private final StructureClassInstantiation instantiation;

        StubNestedClassConfiguration(StructureClassInstantiation inst) {
            this.instantiation = inst;
        }

        @Override public StructureClassInstantiation getInstantiation() { return instantiation; }
    }

    /** Simple stub for {@link ClassAnnotation}. */
    private static class StubClassAnnotation extends ClassAnnotation {
        public StubClassAnnotation() { super(); }
    }

    /** -----------------------------------------------------------------
     *  Test Cases
     * ----------------------------------------------------------------- */

    @Test
    public void testGenerateSuccessWithSimpleAttribute() throws Exception {
        // Arrange – framework locator that reports no primitive derivation and no casting method
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        locator.mapPrimitive(ClassName.get(String.class), ClassName.get(String.class));

        // Code emitter that captures the generated class
        StubCodeEmitter emitter = new StubCodeEmitter();

        // Attribute: primitive (String), non‑repeating, single model type
        StubTypeAttribute attr = new StubTypeAttribute.Builder()
                .javaName("name")
                .fhirName("name")
                .elementId("name")
                .min(0)
                .max(1)
                .attributeType(ClassName.get(String.class))
                .modelTypes() // empty list → single type
                .build();

        // TypeInformation for the top‑level class
        StubTypeInformation typeInfo = new StubTypeInformation.Builder()
                .typeName(ClassName.get("com.example", "Patient"))
                .parent(ClassName.get("org.hl7.fhir.instance.model", "DomainResource"))
                .topLevelConfig(new StubStructureDefinitionClassConfiguration(StructureClassInstantiation.DEFAULT))
                .attribute(attr)
                .build();

        // Dummy ProcessConfiguration – only needed for outputPath, which is not used in the test
        ProcessConfiguration processConfig = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfig.getStructureDefinition(Mockito.any())).thenReturn(Optional.empty());

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        // Act
        generator.generate(processConfig, typeInfo);

        // Assert – emitter received a TopLevelClass with exactly one attribute
        TopLevelClass generated = emitter.getGenerated();
        assertNotNull("Generated class should not be null", generated);
        assertEquals("Exactly one attribute expected", 1, generated.getAttributes().size());

        IClassAttribute rawAttr = generated.getAttributes().get(0);
        assertTrue("Attribute should be a ClassAttribute", rawAttr instanceof ClassAttribute);
        ClassAttribute classAttr = (ClassAttribute) rawAttr;

        // The attribute is non‑repeating and not multi‑type
        assertFalse("Attribute should not be repeating", classAttr.isRepeating());
        assertFalse("Attribute should not be multi‑type", classAttr.isMultiType());
    }

    @Test
    public void testGenerateWithRepeatingMultiTypeAttribute() throws Exception {
        // Arrange – framework locator (primitive handling not needed)
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();

        StubCodeEmitter emitter = new StubCodeEmitter();

        // Two dummy mapped types to simulate a multi‑type element
        IMappedType typeA = Mockito.mock(IMappedType.class);
        IMappedType typeB = Mockito.mock(IMappedType.class);
        Mockito.when(typeA.getTypeCode()).thenReturn(Optional.of("string"));
        Mockito.when(typeB.getTypeCode()).thenReturn(Optional.of("boolean"));

        // Attribute: max > 1 (repeating) and two model types (multi‑type)
        StubTypeAttribute attr = new StubTypeAttribute.Builder()
                .javaName("value")
                .fhirName("value")
                .elementId("value")
                .min(0)
                .max(5)                 // repeating
                .attributeType(ClassName.get(Object.class))
                .modelTypes(typeA, typeB) // multi‑type
                .build();

        StubTypeInformation typeInfo = new StubTypeInformation.Builder()
                .typeName(ClassName.get("com.example", "Observation"))
                .parent(ClassName.get("org.hl7.fhir.instance.model", "DomainResource"))
                .topLevelConfig(new StubStructureDefinitionClassConfiguration(StructureClassInstantiation.DEFAULT))
                .attribute(attr)
                .build();

        ProcessConfiguration processConfig = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfig.getStructureDefinition(Mockito.any())).thenReturn(Optional.empty());

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        // Act
        generator.generate(processConfig, typeInfo);

        // Assert
        TopLevelClass generated = emitter.getGenerated();
        assertNotNull(generated);
        assertEquals(1, generated.getAttributes().size());

        ClassAttribute classAttr = (ClassAttribute) generated.getAttributes().get(0);
        assertTrue("Attribute should be repeating (max>1)", classAttr.isRepeating());
        assertTrue("Attribute should be multi‑type (multiple model types)", classAttr.isMultiType());
    }

    @Test
    public void testGenerateWithFixedValuesIncludingComplex() throws Exception {
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();

        // Simple fixed value (primitive)
        StringifiedValue sv = new StringifiedValue("123", false);
        StubTypeFixedValue simpleFixed = new StubTypeFixedValue.Builder()
                .complex(false)
                .elementId("simple")
                .elementPath("Patient.simple")
                .localName("simple")
                .type(ClassName.get(String.class))
                .value(sv)
                .build();

        // Complex fixed value with a nested component
        StubTypeFixedValue component = new StubTypeFixedValue.Builder()
                .complex(false)
                .elementId("comp")
                .elementPath("Patient.complex.comp")
                .localName("comp")
                .type(ClassName.get(Integer.class))
                .value(new StringifiedValue("42", false))
                .build();

        StubTypeFixedValue complexFixed = new StubTypeFixedValue.Builder()
                .complex(true)
                .elementId("complex")
                .elementPath("Patient.complex")
                .localName("complex")
                .type(ClassName.get(Object.class))
                .component(component)
                .build();

        StubTypeInformation typeInfo = new StubTypeInformation.Builder()
                .typeName(ClassName.get("com.example", "Patient"))
                .parent(ClassName.get("org.hl7.fhir.instance.model", "DomainResource"))
                .topLevelConfig(new StubStructureDefinitionClassConfiguration(StructureClassInstantiation.DEFAULT))
                .fixedValue(simpleFixed)
                .fixedValue(complexFixed)
                .build();

        ProcessConfiguration processConfig = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfig.getStructureDefinition(Mockito.any())).thenReturn(Optional.empty());

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);
        generator.generate(processConfig, typeInfo);

        TopLevelClass generated = emitter.getGenerated();
        assertNotNull(generated);
        // Expect two top‑level fixed value rules (simple + complex)
        assertEquals(2, generated.getFixedValueRules().size());

        // Verify simple rule
        IFixedValueRule simpleRule = generated.getFixedValueRules().get(0);
        assertEquals("Patient.simple", simpleRule.getPath());
        assertEquals("simple", simpleRule.getPropertyName());
        assertTrue(simpleRule.getValue().isPresent());
        assertEquals("123", simpleRule.getValue().get());
        assertFalse(simpleRule.isLiteral());

        // Verify complex rule contains a nested property
        IFixedValueRule complexRule = generated.getFixedValueRules().get(1);
        assertEquals("Patient.complex", complexRule.getPath());
        assertEquals("complex", complexRule.getPropertyName());
        assertTrue(complexRule.getProperties().size() == 1);
        IFixedValueRule nested = complexRule.getProperties().get(0);
        assertEquals("Patient.complex.comp", nested.getPath());
        assertEquals("comp", nested.getPropertyName());
        assertTrue(nested.getValue().isPresent());
        assertEquals("42", nested.getValue().get());
    }

    @Test
    public void testGenerateWithNestedTypes() throws Exception {
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();

        // Nested type definition (empty attributes)
        StubTypeInformation nestedInfo = new StubTypeInformation.Builder()
                .typeName(ClassName.get("com.example", "PatientComponent"))
                .parent(ClassName.get("org.hl7.fhir.instance.model", "BackboneElement"))
                .nestedConfig(new StubNestedClassConfiguration(StructureClassInstantiation.DEFAULT))
                .build();

        // Top‑level type containing the nested type
        StubTypeInformation topInfo = new StubTypeInformation.Builder()
                .typeName(ClassName.get("com.example", "Patient"))
                .parent(ClassName.get("org.hl7.fhir.instance.model", "DomainResource"))
                .topLevelConfig(new StubStructureDefinitionClassConfiguration(StructureClassInstantiation.DEFAULT))
                .nested(nestedInfo)
                .build();

        ProcessConfiguration processConfig = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfig.getStructureDefinition(Mockito.any())).thenReturn(Optional.empty());

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);
        generator.generate(processConfig, topInfo);

        TopLevelClass generated = emitter.getGenerated();
        assertNotNull(generated);
        assertEquals(1, generated.getNestedClasses().size());

        INestedClass nestedClass = generated.getNestedClasses().get(0);
        assertTrue(nestedClass instanceof NestedClass);
        NestedClass nc = (NestedClass) nestedClass;
        assertEquals(ClassName.get("com.example", "PatientComponent"), nc.getClassName());
    }

    @Test
    public void testGenerateThrowsWhenTypeNameNotClassName() {
        StubFrameworkTypeLocator locator = new StubFrameworkTypeLocator();
        StubCodeEmitter emitter = new StubCodeEmitter();

        // Use a ParameterizedTypeName (not a ClassName) to trigger the error path
        TypeName badName = com.palantir.javapoet.ParameterizedTypeName.get(
                ClassName.get(List.class), ClassName.get(String.class));

        StubTypeInformation typeInfo = new StubTypeInformation.Builder()
                .typeName(badName)
                .parent(ClassName.get("org.hl7.fhir.instance.model", "DomainResource"))
                .build();

        ProcessConfiguration processConfig = Mockito.mock(ProcessConfiguration.class);
        Mockito.when(processConfig.getStructureDefinition(Mockito.any())).thenReturn(Optional.empty());

        StructureDefinitionGenerator generator = new StructureDefinitionGenerator(locator, emitter);

        try {
            generator.generate(processConfig, typeInfo);
            fail("Expected GeneratorException due to non‑ClassName typeName");
        } catch (GeneratorException ex) {
            String expectedMsgPart = "is not a ClassName";
            assertTrue("Exception message should contain indication of ClassName problem",
                    ex.getMessage().contains(expectedMsgPart));
        } catch (Exception other) {
            fail("Expected GeneratorException, got " + other);
        }
    }
}
