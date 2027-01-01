package de.fhlintstone.generator.structuredefinition;
import org.hamcrest.Description;
import de.fhlintstone.generator.structuredefinition.code.IClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.ITopLevelClass;
import de.fhlintstone.process.config.NestedClassConfiguration;
import de.fhlintstone.accessors.model.PrimitiveDatatype;


import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.ParameterizedTypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.FixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;
import de.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import de.fhlintstone.fhir.ClassAnnotation;
import de.fhlintstone.accessors.model.IElementDefinitionAccessor;
import de.fhlintstone.accessors.model.StringifiedValue;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableMap;
import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StructureDefinitionGeneratorTest {

    /** -----------------------------------------------------------------------
     *  Helper / stub implementations (no mocking – real concrete classes)
     * ----------------------------------------------------------------------- */

    /** Minimal stub for IFrameworkTypeLocator – returns false for primitive checks
     *  and empty Optional for primitive type resolution. */
    private static class StubFrameworkTypeLocator implements IFrameworkTypeLocator {
        @Override public Optional<TypeName> determineType(URI resourceURI) { return Optional.empty(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element) { return ImmutableList.of(); }
        @Override public ImmutableCollection<IMappedType> determineModelTypes(IElementDefinitionAccessor element,
                                                                              java.util.function.Function<URI, Optional<TypeName>> preferredTypeMapper) { return ImmutableList.of(); }
        @Override public TypeName getPrimitiveType(PrimitiveDatatype type) { return TypeName.get(String.class); }
        @Override public TypeName getConfigurationType() { return TypeName.get(Object.class); }
        @Override public TypeName getBackboneElementType() { return TypeName.get(Object.class); }
        @Override public TypeName getExtensionType() { return TypeName.get(Object.class); }
        @Override public TypeName getBaseType() { return TypeName.get(Object.class); }
        @Override public TypeName getGenericType() { return TypeName.get(Object.class); }
        @Override public TypeName getCodingType() { return TypeName.get(Object.class); }
        @Override public TypeName getPropertyType() { return TypeName.get(Object.class); }
        @Override public boolean isDerivedFromPrimitiveType(TypeName type) { return false; }
        @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        @Override public URI makeAbsoluteStructureDefinitionReference(String reference) { return URI.create(reference); }
        @Override public URI makeAbsoluteValueSetReference(String reference) { return URI.create(reference); }
        @Override public Optional<TypeName> determinePrimitiveType(TypeName frameworkType) { return Optional.empty(); }
    }

    /** Simple stub for ICodeEmitter – stores the generated class for assertions. */
    private static class StubCodeEmitter implements ICodeEmitter {
        ITopLevelClass generatedClass = null;
        @Override public void generate(ITopLevelClass topLevelClass) { this.generatedClass = topLevelClass; }
    }

    /** Stub implementation of ITypeAttribute – only the members needed for the tests are supplied. */
    private static class StubTypeAttribute implements ITypeAttribute {
        private final String javaName;
        private final String fhirName;
        private final String elementId;
        private final int min;
        private final int max;
        private final TypeName attributeType;
        private final ImmutableCollection<IMappedType> modelTypes;
        private final boolean extension;
        private final boolean modifier;
        private final Optional<String> extensionUrl;
        private final Optional<String> definition;
        private final Optional<String> shortDefinition;
        private final Optional<String> bindingValueSet;

        StubTypeAttribute(String javaName, String fhirName, String elementId,
                          int min, int max, TypeName attributeType,
                          ImmutableCollection<IMappedType> modelTypes,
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
        @Override public IElementDefinitionAccessor getElement() { return null; }
        @Override public int getMin() { return min; }
        @Override public int getMax() { return max; }
        @Override public TypeName getAttributeType() { return attributeType; }
        @Override public ImmutableCollection<IMappedType> getModelTypes() { return modelTypes; }
        @Override public boolean isExtension() { return extension; }
        @Override public boolean isModifier() { return modifier; }
        @Override public Optional<String> getExtensionUrl() { return extensionUrl; }
        @Override public Optional<String> getDefinition() { return definition; }
        @Override public Optional<String> getShortDefinition() { return shortDefinition; }
        @Override public Optional<String> getBindingValueSet() { return bindingValueSet; }
    }

    /** Stub for ITypeFixedValue – only the methods used inside createFixedValueRule are required. */
    private static class StubFixedValue implements ITypeFixedValue {
        private final boolean complex;
        private final String elementId;
        private final String elementPath;
        private final String localName;
        private final TypeName type;
        private final Optional<StringifiedValue> value;
        private final ImmutableList<ITypeFixedValue> componentValues;

        StubFixedValue(boolean complex, String elementId, String elementPath,
                       String localName, TypeName type,
                       Optional<StringifiedValue> value,
                       ImmutableList<ITypeFixedValue> componentValues) {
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
        @Override public ImmutableList<ITypeFixedValue> getComponentValues() { return componentValues; }
    }

    /** Stub for ITypeInformation – enough to drive generate(). */
    private static class StubTypeInformation implements ITypeInformation {
        private final URI resourceURI;
        private final TypeName typeName;
        private final Optional<ClassAnnotation> classAnnotation;
        private final Optional<StructureDefinitionClassConfiguration> topLevelConfig;
        private final Optional<NestedClassConfiguration> nestedConfig;
        private final Optional<TypeName> parentTypeName;
        private final ImmutableList<ITypeAttribute> attributes;
        private final ImmutableList<ITypeFixedValue> fixedValues;
        private final ImmutableList<ITypeInformation> nestedTypes;
        private final String definitionName;
        private final Optional<String> description;

        StubTypeInformation(URI resourceURI,
                            TypeName typeName,
                            Optional<ClassAnnotation> classAnnotation,
                            Optional<StructureDefinitionClassConfiguration> topLevelConfig,
                            Optional<NestedClassConfiguration> nestedConfig,
                            Optional<TypeName> parentTypeName,
                            ImmutableList<ITypeAttribute> attributes,
                            ImmutableList<ITypeFixedValue> fixedValues,
                            ImmutableList<ITypeInformation> nestedTypes,
                            String definitionName,
                            Optional<String> description) {
            this.resourceURI = resourceURI;
            this.typeName = typeName;
            this.classAnnotation = classAnnotation;
            this.topLevelConfig = topLevelConfig;
            this.nestedConfig = nestedConfig;
            this.parentTypeName = parentTypeName;
            this.attributes = attributes;
            this.fixedValues = fixedValues;
            this.nestedTypes = nestedTypes;
            this.definitionName = definitionName;
            this.description = description;
        }

        @Override public URI getResourceURI() { return resourceURI; }
        @Override public IBaseResource getResource() { return null; }
        @Override public Optional<String> getElementId() { return Optional.empty(); }
        @Override public boolean isGenerated() { return true; }
        @Override public String getDefinitionName() { return definitionName; }
        @Override public Optional<String> getDescription() { return description; }
        @Override public TypeName getTypeName() { return typeName; }
        @Override public Optional<ClassAnnotation> getClassAnnotation() { return classAnnotation; }
        @Override public Optional<StructureDefinitionClassConfiguration> getTopLevelConfiguration() { return topLevelConfig; }
        @Override public Optional<NestedClassConfiguration> getNestedConfiguration() { return nestedConfig; }
        @Override public Optional<TypeName> getParentTypeName() { return parentTypeName; }
        @Override public ImmutableList<ITypeAttribute> getAttributes() { return attributes; }
        @Override public ImmutableList<ITypeFixedValue> getFixedValues() { return fixedValues; }
        @Override public ImmutableList<ITypeInformation> getNestedTypes() { return nestedTypes; }
    }

    /** Minimal stub for StructureDefinitionClassConfiguration – only the instantiation getter is needed. */
    private static class StubStructureDefinitionClassConfiguration extends StructureDefinitionClassConfiguration {
        private final StructureClassInstantiation instantiation;

        StubStructureDefinitionClassConfiguration(StructureClassInstantiation instantiation) {
            super(null, null, null, null, null, null);
            this.instantiation = instantiation;
        }

        @Override public StructureClassInstantiation getInstantiation() { return instantiation; }
    }

    /** Minimal stub for NestedClassConfiguration – same as above. */
    private static class StubNestedClassConfiguration extends NestedClassConfiguration {
        private final StructureClassInstantiation instantiation;

        StubNestedClassConfiguration(StructureClassInstantiation instantiation) {
            super(null, null, null, null, null);
            this.instantiation = instantiation;
        }

        @Override public StructureClassInstantiation getInstantiation() { return instantiation; }
    }

    private StructureDefinitionGenerator generator;
    private StubFrameworkTypeLocator stubLocator;
    private StubCodeEmitter stubEmitter;

    @Before
    public void setUp() {
        stubLocator = new StubFrameworkTypeLocator();
        stubEmitter = new StubCodeEmitter();
        generator = new StructureDefinitionGenerator(stubLocator, stubEmitter);
    }

    /** -----------------------------------------------------------------------
     *  Test generate() – happy path
     * ----------------------------------------------------------------------- */
    @Test
    public void testGenerateSuccess() throws Exception {
        // Build a simple attribute (non‑repeating, primitive type String)
        ITypeAttribute attr = new StubTypeAttribute(
                "name", "name", "Patient.name", 0, 1,
                TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.of("Patient name definition"),
                Optional.of("Short def"),
                Optional.empty()
        );

        // Minimal top‑level configuration (non‑abstract)
        StructureDefinitionClassConfiguration topConfig =
                new StubStructureDefinitionClassConfiguration(StructureClassInstantiation.DEFAULT);

        // Parent type – use a dummy class name (e.g., org.hl7.fhir.instance.model.api.IBaseResource)
        ClassName parent = ClassName.get("org.hl7.fhir.instance.model.api", "IBaseResource");

        // Build type information
        ITypeInformation typeInfo = new StubTypeInformation(
                URI.create("http://hl7.org/fhir/StructureDefinition/Patient"),
                ClassName.get("org.hl7.fhir.r4.model", "Patient"),
                Optional.empty(),
                Optional.of(topConfig),
                Optional.empty(),
                Optional.of(parent),
                ImmutableList.of(attr),
                ImmutableList.of(),
                ImmutableList.of(),
                "Patient",
                Optional.of("Patient description")
        );

        // Minimal ProcessConfiguration – we never query its content in generate()
        ProcessConfiguration config = new ProcessConfiguration();

        // Execute
        generator.generate(config, typeInfo);

        // Verify that the code emitter received a TopLevelClass instance
        assertNotNull("CodeEmitter should have been called", stubEmitter.generatedClass);
        assertTrue(stubEmitter.generatedClass instanceof TopLevelClass);
        TopLevelClass topLevel = (TopLevelClass) stubEmitter.generatedClass;

        // Verify that the attribute was added
        assertThat(topLevel.getAttributes(), hasSize(1));
        IClassAttribute generatedAttr = topLevel.getAttributes().get(0);
        assertEquals("name", generatedAttr.getName());

        // No nested classes or fixed values in this simple scenario
        assertThat(topLevel.getNestedClasses(), hasSize(0));
        assertThat(topLevel.getFixedValueRules(), hasSize(0));
    }

    /** -----------------------------------------------------------------------
     *  Test generate() – non‑ClassName type name leads to GeneratorException
     * ----------------------------------------------------------------------- */
    @Test(expected = GeneratorException.class)
    public void testGenerateThrowsWhenTypeNameNotClassName() throws Exception {
        // TypeName that is NOT a ClassName (e.g., a primitive)
        TypeName nonClass = TypeName.INT;

        StructureDefinitionClassConfiguration topConfig =
                new StubStructureDefinitionClassConfiguration(StructureClassInstantiation.DEFAULT);

        ITypeInformation typeInfo = new StubTypeInformation(
                URI.create("http://example.org/StructureDefinition/Fake"),
                nonClass,
                Optional.empty(),
                Optional.of(topConfig),
                Optional.empty(),
                Optional.of(ClassName.get(Object.class)),
                ImmutableList.of(),
                ImmutableList.of(),
                ImmutableList.of(),
                "Fake",
                Optional.empty()
        );

        ProcessConfiguration config = new ProcessConfiguration();
        generator.generate(config, typeInfo);
    }

    /** -----------------------------------------------------------------------
     *  Private helper: getAttributeDescription – various edge cases
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetAttributeDescriptionVariations() throws Exception {
        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeDescription", ITypeAttribute.class);
        m.setAccessible(true);

        // 1. both short and definition present
        ITypeAttribute both = new StubTypeAttribute(
                "x", "x", "x", 0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.of("Full definition"),
                Optional.of("Short definition"),
                Optional.empty()
        );
        Optional<String> descBoth = (Optional<String>) m.invoke(generator, both);
        assertTrue(descBoth.isPresent());
        assertThat(descBoth.get(), containsString("Short definition"));
        assertThat(descBoth.get(), containsString("Full definition"));
        assertThat(descBoth.get(), containsString("\n\n"));

        // 2. only short definition
        ITypeAttribute onlyShort = new StubTypeAttribute(
                "x", "x", "x", 0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.of("Only short"),
                Optional.empty()
        );
        Optional<String> descShort = (Optional<String>) m.invoke(generator, onlyShort);
        assertTrue(descShort.isPresent());
        assertEquals("Only short", descShort.get());

        // 3. only full definition
        ITypeAttribute onlyFull = new StubTypeAttribute(
                "x", "x", "x", 0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.of("Only full"),
                Optional.empty(),
                Optional.empty()
        );
        Optional<String> descFull = (Optional<String>) m.invoke(generator, onlyFull);
        assertTrue(descFull.isPresent());
        assertEquals("Only full", descFull.get());

        // 4. neither present – fallback message
        ITypeAttribute none = new StubTypeAttribute(
                "x", "x", "x", 0, 1, TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        Optional<String> descNone = (Optional<String>) m.invoke(generator, none);
        assertTrue(descNone.isPresent());
        assertThat(descNone.get(), containsString("FHIR element x (no further definition provided"));
    }

    /** -----------------------------------------------------------------------
     *  Private helper: getAttributeAnnotations – verify inclusion of optional annotations
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetAttributeAnnotationsIncludesOptionalAnnotations() throws Exception {
        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeAnnotations", ITypeAttribute.class);
        m.setAccessible(true);

        // Attribute that is an extension, has a definition, and a binding value set.
        ITypeAttribute attr = new StubTypeAttribute(
                "ext", "ext", "ext", 0, 1,
                TypeName.get(String.class),
                ImmutableList.of(),
                true,   // isExtension
                false,
                Optional.of("http://example.org/StructureDefinition/ext"),
                Optional.of("Definition for ext"),
                Optional.of("Short def"),
                Optional.of("http://example.org/ValueSet/ext")
        );

        @SuppressWarnings("unchecked")
        Collection<IClassAttributeAnnotation> result =
                (Collection<IClassAttributeAnnotation>) m.invoke(generator, attr);

        // Expected: Child (always), Extension, Description, Binding
        assertThat(result, hasSize(4));

        // Verify each expected annotation class is present
        boolean hasChild = result.stream()
                .anyMatch(a -> a.getAnnotation().equals(ClassName.get(Child.class)));
        boolean hasExtension = result.stream()
                .anyMatch(a -> a.getAnnotation().equals(ClassName.get(Extension.class)));
        boolean hasDescription = result.stream()
                .anyMatch(a -> a.getAnnotation().equals(ClassName.get(Description.class)));
        boolean hasBinding = result.stream()
                .anyMatch(a -> a.getAnnotation().equals(ClassName.get(Binding.class)));

        assertTrue(hasChild);
        assertTrue(hasExtension);
        assertTrue(hasDescription);
        assertTrue(hasBinding);
    }

    /** -----------------------------------------------------------------------
     *  Private helper: getAttributePrimitiveType – list attribute returns empty
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetAttributePrimitiveTypeForRepeatingAttribute() throws Exception {
        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributePrimitiveType", ITypeAttribute.class);
        m.setAccessible(true);

        // max > 1 => list attribute
        ITypeAttribute repeating = new StubTypeAttribute(
                "list", "list", "list", 0, 5,
                TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        Optional<TypeName> result = (Optional<TypeName>) m.invoke(generator, repeating);
        assertFalse("Primitive type should be empty for repeating attribute", result.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Private helper: getAttributeCollectionType – primitive list is boxed
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetAttributeCollectionTypeBoxesPrimitive() throws Exception {
        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeCollectionType", ITypeAttribute.class, ClassName.class);
        m.setAccessible(true);

        // Primitive int, max >1 => should be List<Integer>
        ITypeAttribute attr = new StubTypeAttribute(
                "ints", "ints", "ints", 0, 3,
                TypeName.INT, // primitive
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        ParameterizedTypeName result = (ParameterizedTypeName)
                m.invoke(generator, attr, ClassName.get(List.class));

        assertEquals(List.class, result.rawType().reflect());
        // boxed type should be Integer (java.lang.Integer)
        assertEquals(ClassName.get(Integer.class), result.typeArguments().get(0));
    }

    /** -----------------------------------------------------------------------
     *  Private helper: getAttributeAccessorGenerationMode – several scenarios
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetAttributeAccessorGenerationModeScenarios() throws Exception {
        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getAttributeAccessorGenerationMode", ITypeAttribute.class, Optional.class);
        m.setAccessible(true);

        // Helper to invoke with optional primitive type
        java.util.function.BiFunction<ITypeAttribute, Optional<TypeName>, AccessorGenerationMode> invoke =
                (attr, prim) -> {
                    try {
                        return (AccessorGenerationMode) m.invoke(generator, attr, prim);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                };

        // 1. Single primitive, non‑repeating
        ITypeAttribute singlePrim = new StubTypeAttribute(
                "value", "value", "value", 0, 1,
                TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode1 = invoke.apply(singlePrim, Optional.of(TypeName.get(String.class)));
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE, mode1);

        // 2. Single element, repeating
        ITypeAttribute repeatElem = new StubTypeAttribute(
                "addresses", "address", "address", 0, 5,
                ClassName.get("org.hl7.fhir.r4.model", "Address"),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode2 = invoke.apply(repeatElem, Optional.empty());
        assertEquals(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT, mode2);

        // 3. Multi‑type, non‑repeating
        ImmutableCollection<IMappedType> multiTypes = ImmutableList.of(); // content not needed for mode calc
        ITypeAttribute multiNonRep = new StubTypeAttribute(
                "value[x]", "value[x]", "value[x]", 0, 1,
                TypeName.get(Object.class),
                multiTypes,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode3 = invoke.apply(multiNonRep, Optional.empty());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING, mode3);

        // 4. Multi‑type, repeating
        ITypeAttribute multiRep = new StubTypeAttribute(
                "value[x]", "value[x]", "value[x]", 0, 3,
                TypeName.get(Object.class),
                multiTypes,
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );
        AccessorGenerationMode mode4 = invoke.apply(multiRep, Optional.empty());
        assertEquals(AccessorGenerationMode.MULTI_TYPE_REPEATING, mode4);
    }

    /** -----------------------------------------------------------------------
     *  Private helper: getBaseCastingMethod – when locator returns empty and non‑empty
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetBaseCastingMethodDelegatesToLocator() throws Exception {
        // First, a locator that returns a value
        IFrameworkTypeLocator locatorWithMethod = new StubFrameworkTypeLocator() {
            @Override public Optional<String> getBaseCastingMethod(TypeName targetType) {
                return Optional.of("castTo" + targetType.simpleName());
            }
        };
        StructureDefinitionGenerator genWithMethod = new StructureDefinitionGenerator(locatorWithMethod, stubEmitter);

        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("getBaseCastingMethod", ITypeAttribute.class);
        m.setAccessible(true);

        ITypeAttribute attr = new StubTypeAttribute(
                "code", "code", "code", 0, 1,
                TypeName.get(String.class),
                ImmutableList.of(),
                false, false,
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()
        );

        Optional<String> result = (Optional<String>) m.invoke(genWithMethod, attr);
        assertTrue(result.isPresent());
        assertEquals("castToString", result.get());

        // Second, a locator that returns empty
        IFrameworkTypeLocator locatorEmpty = new StubFrameworkTypeLocator() {
            @Override public Optional<String> getBaseCastingMethod(TypeName targetType) { return Optional.empty(); }
        };
        StructureDefinitionGenerator genEmpty = new StructureDefinitionGenerator(locatorEmpty, stubEmitter);
        Optional<String> emptyResult = (Optional<String>) m.invoke(genEmpty, attr);
        assertFalse(emptyResult.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  Private helper: createFixedValueRule – simple primitive fixed value
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateFixedValueRuleSimplePrimitive() throws Exception {
        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("createFixedValueRule", ITypeFixedValue.class, Optional.class);
        m.setAccessible(true);

        // Simple fixed value (non‑complex) with a literal
        StringifiedValue sv = new StringifiedValue("42", true);
        ITypeFixedValue fixed = new StubFixedValue(
                false,
                "value",
                "Patient.value",
                "value",
                TypeName.INT,
                Optional.of(sv),
                ImmutableList.of()
        );

        IFixedValueRule rule = (IFixedValueRule) m.invoke(generator, fixed, Optional.empty());
        assertEquals("Patient.value", rule.getPath());
        assertEquals("value", rule.getPropertyName());
        assertEquals(Optional.of("42"), rule.getValue());
        assertTrue(rule.isLiteral());
        assertFalse(rule.getPrefix().isPresent());
        assertThat(rule.getProperties(), hasSize(0));
    }

    /** -----------------------------------------------------------------------
     *  Private helper: createFixedValueRule – complex value with nested components
     * ----------------------------------------------------------------------- */
    @Test
    public void testCreateFixedValueRuleComplexWithComponents() throws Exception {
        Method m = StructureDefinitionGenerator.class
                .getDeclaredMethod("createFixedValueRule", ITypeFixedValue.class, Optional.class);
        m.setAccessible(true);

        // Component fixed values
        ITypeFixedValue component1 = new StubFixedValue(
                false,
                "component1",
                "Patient.component1",
                "comp1",
                TypeName.get(String.class),
                Optional.of(new StringifiedValue("A", true)),
                ImmutableList.of()
        );

        ITypeFixedValue component2 = new StubFixedValue(
                false,
                "component2",
                "Patient.component2",
                "comp2",
                TypeName.get(String.class),
                Optional.of(new StringifiedValue("B", true)),
                ImmutableList.of()
        );

        // Complex fixed value that contains the two components
        ITypeFixedValue complex = new StubFixedValue(
                true,
                "complex",
                "Patient.complex",
                "complex",
                TypeName.get(Object.class),
                Optional.empty(),
                ImmutableList.of(component1, component2)
        );

        IFixedValueRule rule = (IFixedValueRule) m.invoke(generator, complex, Optional.empty());

        assertEquals("Patient.complex", rule.getPath());
        assertEquals("complex", rule.getPropertyName());
        assertFalse(rule.getValue().isPresent());
        assertThat(rule.getProperties(), hasSize(2));

        // Verify component prefixes are applied (prefix = "complex")
        IFixedValueRule compRule1 = rule.getProperties().get(0);
        assertEquals(Optional.of("complex_comp1"), compRule1.getPrefix());
        IFixedValueRule compRule2 = rule.getProperties().get(1);
        assertEquals(Optional.of("complex_comp2"), compRule2.getPrefix());
    }
}
