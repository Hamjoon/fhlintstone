/*
 *
 * Fhlintstone FHIR implementation generator
 *
 * Copyright (C) 2025 Fhlintstone authors and contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package de.fhlintstone.generator.structuredefinition;

import ca.uhn.fhir.model.api.annotation.Binding;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.Description;
import ca.uhn.fhir.model.api.annotation.Extension;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import de.fhlintstone.accessors.implementations.IFrameworkTypeLocator;
import de.fhlintstone.accessors.implementations.IMappedType;
import de.fhlintstone.fhir.dependencies.IDependencyGraph;
import de.fhlintstone.generator.GeneratorException;
import de.fhlintstone.generator.structuredefinition.code.AccessorGenerationMode;
import de.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import de.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ClassData;
import de.fhlintstone.generator.structuredefinition.code.FixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import de.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import de.fhlintstone.generator.structuredefinition.code.IFixedValueRule;
import de.fhlintstone.generator.structuredefinition.code.NestedClass;
import de.fhlintstone.generator.structuredefinition.code.TopLevelClass;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeFixedValue;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import de.fhlintstone.generator.structuredefinition.intermediate.ITypeInformationBuilder;
import de.fhlintstone.packages.FhirResourceType;
import de.fhlintstone.process.config.ProcessConfiguration;
import de.fhlintstone.process.config.StructureClassInstantiation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.XSlf4j;

/**
 * Default implementation of {@link IStructureDefinitionGenerator}.
 */
@Named
@XSlf4j
public class StructureDefinitionGenerator implements IStructureDefinitionGenerator {

    private final IFrameworkTypeLocator frameworkTypeLocator;
    private final ITypeInformationBuilder typeInformationBuilder;
    private final ICodeEmitter codeEmitter;

    /**
     * Constructor for dependency injection.
     *
     * @param frameworkTypeLocator            {@link IFrameworkTypeLocator} to use
     * @param typeInformationBuilder the {@link ITypeInformationBuilder} to use
     * @param codeEmitter                     the {@link ICodeEmitter} to use
     */
    @Inject
    public StructureDefinitionGenerator(
            IFrameworkTypeLocator frameworkTypeLocator,
            ITypeInformationBuilder typeInformationBuilder,
            ICodeEmitter codeEmitter) {
        super();
        this.frameworkTypeLocator = frameworkTypeLocator;
        this.typeInformationBuilder = typeInformationBuilder;
        this.codeEmitter = codeEmitter;
    }

    @Override
    public boolean generate(ProcessConfiguration globalConfiguration, IDependencyGraph dependencyGraph) {
        logger.entry();
        var result = true;
        final var structureDefinitionNodes = dependencyGraph.getOrderedNodeList().stream()
                .filter(n -> n.getResourceType().isPresent()
                        && n.getResourceType().get().equals(FhirResourceType.STRUCTURE_DEFINITION))
                .toList();
        for (final var node : structureDefinitionNodes) {
            Optional<ITypeInformation> typeInformation = Optional.empty();
            try {
                typeInformation = this.typeInformationBuilder.buildTypeInformation(globalConfiguration, node);
            } catch (final GeneratorException e) {
                logger.error("Unable to generate StructureDefinition type information", e);
                result = false;
            }
            if (typeInformation.isPresent() && typeInformation.get().isGenerated()) {
                try {
                    generate(globalConfiguration, typeInformation.get());
                } catch (final GeneratorException e) {
                    logger.error(
                            "Unable to generate StructureDefinition class {}",
                            typeInformation.get().getTypeName(),
                            e);
                    result = false;
                }
            }
        }
        return logger.exit(result);
    }

    /**
     *
     * @param configuration
     * @param typeInformation
     * @throws GeneratorException
     */
    private void generate(ProcessConfiguration configuration, ITypeInformation typeInformation)
            throws GeneratorException {
        logger.entry(typeInformation);

        if (typeInformation.getTypeName() instanceof final ClassName className) {
            logger.info(
                    "Generating class {} for StructureDefinition {}",
                    typeInformation.getTypeName(),
                    typeInformation.getResourceURI());
            final var topLevelClass = createTopLevelClass(configuration, typeInformation, className);
            createAttributes(topLevelClass, typeInformation);
            createFixedValues(topLevelClass, typeInformation);
            createNestedTypes(topLevelClass, typeInformation);
            this.codeEmitter.generate(topLevelClass);
        } else {
            throw new GeneratorException(String.format(
                    "Target type name %s for StructureDefinition %s is not a ClassName",
                    typeInformation.getTypeName(), typeInformation.getResourceURI()));
        }

        logger.exit();
    }

    /**
     * Creates the class header data.
     */
    private TopLevelClass createTopLevelClass(
            ProcessConfiguration configuration, ITypeInformation typeInformation, ClassName className) {
        logger.entry(className);
        final var classConfig = typeInformation.getTopLevelConfiguration().orElseThrow();
        final var isAbstract = classConfig.getInstantiation() == StructureClassInstantiation.ABSTRACT;
        final var superClassName = typeInformation.getParentTypeName().orElseThrow();

        final var classData = TopLevelClass.builder()
                .withOutputPath(configuration.getOutputPath())
                .withClassName(className)
                .withSuperclassName(superClassName)
                .withAbstractClass(isAbstract)
                .withDerivedFromPrimitiveType(this.frameworkTypeLocator.isDerivedFromPrimitiveType(superClassName))
                .withStructureDefinitionURL(determineStructureDefintionUrl(typeInformation))
                .withStructureDefinitionName(typeInformation.getDefinitionName())
                .withDescription(typeInformation.getDescription())
                .withClassAnnotation(typeInformation.getClassAnnotation())
                .build();
        return logger.exit(classData);
    }

    /**
     * Adds the attributes to the class data.
     */
    private void createAttributes(ClassData classData, ITypeInformation typeInformation) {
        logger.entry(classData);
        for (final var sourceAttribute : typeInformation.getAttributes()) {
            logger.debug("Transferring attribute {}", sourceAttribute.getJavaName());
            final var description = getAttributeDescription(sourceAttribute);
            final var annotations = getAttributeAnnotations(sourceAttribute);
            final var primitiveType = getAttributePrimitiveType(sourceAttribute);
            final var classAttribute = ClassAttribute.builder()
                    .withName(sourceAttribute.getJavaName())
                    .withFhirName(sourceAttribute.getFhirName())
                    .withElementId(sourceAttribute.getElementId())
                    .withAttributeType(sourceAttribute.getAttributeType())
                    .withActualType(getActualAttributeType(sourceAttribute))
                    .withCreationType(getAttributeCreationType(sourceAttribute))
                    .withPrimitiveType(primitiveType)
                    .withModelTypes(sourceAttribute.getModelTypes())
                    .withPropertyTypes(getPropertyTypes(sourceAttribute))
                    .withBaseCastingMethod(getBaseCastingMethod(sourceAttribute))
                    .withAccessorGenerationMode(getAttributeAccessorGenerationMode(sourceAttribute, primitiveType))
                    .withDescription(description)
                    .withDefinition(sourceAttribute.getDefinition())
                    .withMin(sourceAttribute.getMin())
                    .withMax(sourceAttribute.getMax())
                    .withDerivedFromPrimitiveType(
                            this.frameworkTypeLocator.isDerivedFromPrimitiveType(sourceAttribute.getAttributeType()))
                    .withExtensionUrl(sourceAttribute.getExtensionUrl())
                    .withExtension(sourceAttribute.isExtension())
                    .withModifierExtension(sourceAttribute.isModifier())
                    .withAnnotations(annotations)
                    .build();
            classData.addAttribute(classAttribute);
        }
        logger.exit();
    }

    /**
     * Adds the nested types to the class data.
     */
    private void createNestedTypes(TopLevelClass topLevelClass, ITypeInformation typeInformation) {
        logger.entry(topLevelClass);
        for (final var nestedType : typeInformation.getNestedTypes()) {
            logger.debug("Transferring nested type {}", nestedType.getTypeName());
            final var nestedClass = createNestedClass(nestedType, (ClassName) nestedType.getTypeName());
            createAttributes(nestedClass, nestedType);
            createFixedValues(nestedClass, nestedType);
            topLevelClass.addNestedClass(nestedClass);
        }
        logger.exit();
    }

    /**
     * Creates the class header data.
     */
    private NestedClass createNestedClass(ITypeInformation typeInformation, ClassName className) {
        logger.entry(className);
        final var classConfig = typeInformation.getNestedConfiguration().orElseThrow();
        final var isAbstract = classConfig.getInstantiation() == StructureClassInstantiation.ABSTRACT;
        final var superClassName = typeInformation.getParentTypeName().orElseThrow();

        final var classData = NestedClass.builder()
                .withElementId(typeInformation.getElementId().orElseThrow())
                .withClassName(className)
                .withSuperclassName(superClassName)
                .withAbstractClass(isAbstract)
                .withStructureDefinitionURL(determineStructureDefintionUrl(typeInformation))
                .withStructureDefinitionName(typeInformation.getDefinitionName())
                .withDerivedFromPrimitiveType(this.frameworkTypeLocator.isDerivedFromPrimitiveType(superClassName))
                .withClassAnnotation(typeInformation.getClassAnnotation())
                .build();
        return logger.exit(classData);
    }

    /**
     * Determines the description for an attribute.
     */
    private Optional<String> getAttributeDescription(final ITypeAttribute attribute) {
        logger.entry(attribute);
        final var descriptionBuilder = new StringBuilder();
        final var shortDefinition = attribute.getShortDefinition();
        final var definition = attribute.getDefinition();
        if (shortDefinition.isPresent()) {
            descriptionBuilder.append(shortDefinition.get());
        }
        if (shortDefinition.isPresent() && definition.isPresent()) {
            descriptionBuilder.append("\n\n");
        }
        if (definition.isPresent()) {
            descriptionBuilder.append(definition.get());
        }
        if (shortDefinition.isEmpty() && definition.isEmpty()) {
            descriptionBuilder.append(String.format(
                    "FHIR element %s (no further definition provided in the model).", attribute.getFhirName()));
        }
        final var description = Optional.of(descriptionBuilder.toString());
        return logger.exit(description);
    }

    /**
     * Determines the annotations to generate for an attribute.
     */
    private Collection<IClassAttributeAnnotation> getAttributeAnnotations(ITypeAttribute attribute) {
        logger.entry(attribute);
        final var result = new ArrayList<IClassAttributeAnnotation>();
        // the @Child annotation is added unconditionally
        result.add(generateAttributeAnnotationChild(attribute));

        // the @Extension attribute is added if the attribute is an extension
        if (attribute.isExtension()) {
            result.add(generateAttributeAnnotationExtension(attribute));
        }

        // the @Description annotation is added when at least one of the texts is
        // available
        if (attribute.getDefinition().isPresent()
                || attribute.getShortDefinition().isPresent()) {
            result.add(generateAttributeAnnotationDescription(attribute));
        }

        // the @Binding annotation is added when a binding is defined
        if (attribute.getBindingValueSet().isPresent()) {
            result.add(generateAttributeAnnotationBinding(attribute));
        }

        return logger.exit(result);
    }

    /**
     * Generates the {@link Child} annotation for an attribute.
     */
    private IClassAttributeAnnotation generateAttributeAnnotationChild(ITypeAttribute attribute) {
        logger.entry(attribute);
        final var childAnnotationBuilder =
                ClassAttributeAnnotation.builder().withAnnotation(ClassName.get(Child.class));
        childAnnotationBuilder.withParameter("name", attribute.getFhirName());
        // TODO #39 support order attribute of @Child annotation
        if (attribute.getMin() != 0) {
            childAnnotationBuilder.withParameter("min", attribute.getMin());
        }
        if (attribute.getMax() != 1) {
            childAnnotationBuilder.withParameter("max", attribute.getMax());
        }
        final var modelTypes = attribute.getModelTypes();
        if (modelTypes.size() > 1) {
            // for the type, see ca.uhn.fhir.model.api.annotation.Child#type
            childAnnotationBuilder.withParameter(
                    "type",
                    modelTypes.stream()
                            .map(t -> t.getType())
                            .filter(t -> t.isPresent())
                            .map(t -> t.get())
                            .toArray(TypeName[]::new));
        }
        if (attribute.isModifier()) {
            childAnnotationBuilder.withParameter("modifier", Boolean.TRUE);
        }
        // TODO #39 support summary attribute of @Child annotation
        return logger.exit(childAnnotationBuilder.build());
    }

    /**
     * Generates the {@link Extension} annotation for an attribute.
     */
    private IClassAttributeAnnotation generateAttributeAnnotationExtension(ITypeAttribute attribute) {
        logger.entry(attribute);
        final var extensionAnnotationBuilder =
                ClassAttributeAnnotation.builder().withAnnotation(ClassName.get(Extension.class));
        // TODO #39 support attribute definedLocally of @Extension annotation
        if (attribute.isModifier()) {
            extensionAnnotationBuilder.withParameter("isModifier", Boolean.TRUE);
        }
        extensionAnnotationBuilder.withParameter(
                "url", attribute.getExtensionUrl().orElseThrow());
        return logger.exit(extensionAnnotationBuilder.build());
    }

    /**
     * Generates the {@link Description} annotation for an attribute.
     */
    private IClassAttributeAnnotation generateAttributeAnnotationDescription(ITypeAttribute attribute) {
        logger.entry(attribute);
        final var descriptionAnnotationBuilder =
                ClassAttributeAnnotation.builder().withAnnotation(ClassName.get(Description.class));
        final var definition = attribute.getDefinition();
        if (definition.isPresent()) {
            descriptionAnnotationBuilder.withParameter("value", definition.get());
        }
        final var shortDefinition = attribute.getShortDefinition();
        if (shortDefinition.isPresent()) {
            descriptionAnnotationBuilder.withParameter("shortDefinition", shortDefinition.get());
        }
        // TODO #39 support attribute example of @Description annotation
        return logger.exit(descriptionAnnotationBuilder.build());
    }

    /**
     * Generates the {@link Binding} annotation for an attribute.
     */
    private IClassAttributeAnnotation generateAttributeAnnotationBinding(ITypeAttribute attribute) {
        logger.entry(attribute);
        return logger.exit(ClassAttributeAnnotation.builder()
                .withAnnotation(ClassName.get(Binding.class))
                .withParameter("valueSet", attribute.getBindingValueSet().orElseThrow())
                .build());
    }

    /**
     * Determines the primitive type of an attribute, if applicable.
     */
    private Optional<TypeName> getAttributePrimitiveType(ITypeAttribute attribute) {
        logger.entry(attribute);
        if (attribute.getMax() != 1) {
            // list attributes never have a primitive type
            return logger.exit(Optional.empty());
        } else {
            return logger.exit(this.frameworkTypeLocator.determinePrimitiveType(attribute.getAttributeType()));
        }
    }

    /**
     * Determines the actual Java type to use when generating or exposing the attribute.
     */
    private TypeName getActualAttributeType(final ITypeAttribute attribute) {
        return getAttributeCollectionType(attribute, ClassName.get(List.class));
    }

    /**
     * Determines the actual Java type to use when creating an instance of the attribute.
     */
    private TypeName getAttributeCreationType(final ITypeAttribute attribute) {
        return getAttributeCollectionType(attribute, ClassName.get(ArrayList.class));
    }

    /**
     * Determines the a type for an attribute, wrapping it in a collection type if necessary to represent a repeatable element.
     */
    private TypeName getAttributeCollectionType(final ITypeAttribute attribute, ClassName collectionType) {
        logger.entry(attribute);
        if (attribute.getMax() != 1) {
            // generate a parameterized type (List<TheActualType>)
            final var attributeType = attribute.getAttributeType();
            if (attributeType.isPrimitive()) {
                // we have to box primitive types
                return logger.exit(ParameterizedTypeName.get(collectionType, attributeType.box()));
            } else {
                return logger.exit(ParameterizedTypeName.get(collectionType, attributeType));
            }
        } else {
            return logger.exit(attribute.getAttributeType());
        }
    }

    /**
     * Determines which mode to use when generating the accessors.
     *
     * @param primitiveType
     */
    private AccessorGenerationMode getAttributeAccessorGenerationMode(
            ITypeAttribute attribute, Optional<TypeName> primitiveType) {
        logger.entry(attribute);
        final var modelTypes = attribute.getModelTypes();
        if (modelTypes.size() > 1) {
            // the ElementDefinition specifies multiple types
            if (attribute.getMax() != 1) {
                // ElementDefinition.max > 1, so the attribute is a List<Type>
                return logger.exit(AccessorGenerationMode.MULTI_TYPE_REPEATING);
            } else {
                // ElementDefinition.max = 1, so the attribute is a Type
                return logger.exit(AccessorGenerationMode.MULTI_TYPE_NON_REPEATING);
            }
        }
        // at this point, the element specifies a single type
        if (attribute.getMax() != 1) {
            // ElementDefinition.max > 1, so the attribute is a List<SomeType>
            if (primitiveType.isPresent()) {
                // the element has a primitive type, so SomeType is a StringType, IntegerType, ...
                return logger.exit(AccessorGenerationMode.SINGLE_TYPE_REPEATING_PRIMITIVE);
            } else {
                // the element does not have a primitive type, so SomeType is an Address, Patient, ...
                return logger.exit(AccessorGenerationMode.SINGLE_TYPE_REPEATING_ELEMENT);
            }
        } else {
            // ElementDefinition.max = 1, so the attribute is a SomeType
            if (primitiveType.isPresent()) {
                // the element has a primitive type, so SomeType is a StringType, IntegerType, ...
                return logger.exit(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_PRIMITIVE);
            } else {
                // the element does not have a primitive type, so SomeType is an Address, Patient, ...
                return logger.exit(AccessorGenerationMode.SINGLE_TYPE_NON_REPEATING_ELEMENT);
            }
        }
    }

    /**
     * Determines the property types of the attribute.
     */
    private Iterable<String> getPropertyTypes(ITypeAttribute sourceAttribute) {
        logger.entry(sourceAttribute);
        final var typeCodes = sourceAttribute.getModelTypes().stream()
                .map(IMappedType::getTypeCode)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        return logger.exit(typeCodes);
    }

    /**
     * Determines the casting method provided by the Base class for the attribute type.
     */
    private Optional<String> getBaseCastingMethod(ITypeAttribute sourceAttribute) {
        logger.entry(sourceAttribute);
        final var result = this.frameworkTypeLocator.getBaseCastingMethod(sourceAttribute.getAttributeType());
        return logger.exit(result);
    }

    /**
     * Adds the fixed values to the class data.
     */
    private void createFixedValues(ClassData targetClass, ITypeInformation typeInformation) {
        logger.entry(targetClass);
        for (final var fixedValue : typeInformation.getFixedValues()) {
            logger.debug("Transferring fixed value of element {}", fixedValue.getElementPath());
            targetClass.addFixedValueRule(createFixedValueRule(fixedValue, Optional.empty()));
        }
        logger.exit();
    }

    private IFixedValueRule createFixedValueRule(ITypeFixedValue fixedValue, Optional<String> prefix) {
        logger.entry(fixedValue);
        final var elementId = fixedValue.getLocalName();
        final var ruleBuilder = FixedValueRule.builder()
                .withPath(fixedValue.getElementPath())
                .withPropertyName(elementId)
                .withPrefix(prefix)
                .withPropertyType(fixedValue.getType());
        if (fixedValue.isComplex()) {
            final var componentPrefix = prefix.isPresent() ? prefix.get() + "_" + elementId : elementId;
            for (final var componentValue : fixedValue.getComponentValues()) {
                final var componentRule = createFixedValueRule(componentValue, Optional.of(componentPrefix));
                ruleBuilder.withProperty(componentRule);
            }
        } else {
            final var stringifiedValue = fixedValue.getValue();
            if (stringifiedValue.isPresent()) {
                ruleBuilder
                        .withValue(Optional.of(stringifiedValue.get().getValue()))
                        .withLiteral(stringifiedValue.get().isLiteral());
            } else {
                logger.warn("Unable to obtain stringified fixed value for element {}", fixedValue.getElementId());
            }
        }
        return logger.exit(ruleBuilder.build());
    }

    private String determineStructureDefintionUrl(ITypeInformation typeInformation) {
        logger.entry(typeInformation);
        final var topLevelClassConfig =
                typeInformation.getTopLevelConfiguration().orElseThrow();
        if (topLevelClassConfig.useVersion()
                && typeInformation.getVersionedResourceUrl().isPresent()) {
            return logger.exit(typeInformation.getVersionedResourceUrl().get());
        } else {
            return logger.exit(typeInformation.getResourceURI().toString());
        }
    }
}
