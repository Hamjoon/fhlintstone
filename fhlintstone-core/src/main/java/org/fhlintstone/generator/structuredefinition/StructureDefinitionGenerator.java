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
package org.fhlintstone.generator.structuredefinition;

import ca.uhn.fhir.model.api.annotation.Binding;
import ca.uhn.fhir.model.api.annotation.Child;
import ca.uhn.fhir.model.api.annotation.Description;
import ca.uhn.fhir.model.api.annotation.Extension;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import javax.inject.Inject;
import javax.inject.Named;
import lombok.extern.slf4j.XSlf4j;
import org.fhlintstone.accessors.IAccessorProvider;
import org.fhlintstone.generator.GeneratorException;
import org.fhlintstone.generator.structuredefinition.code.ClassAttribute;
import org.fhlintstone.generator.structuredefinition.code.ClassAttributeAnnotation;
import org.fhlintstone.generator.structuredefinition.code.ClassData;
import org.fhlintstone.generator.structuredefinition.code.IClassAttributeAnnotation;
import org.fhlintstone.generator.structuredefinition.code.ICodeEmitter;
import org.fhlintstone.generator.structuredefinition.intermediate.ITypeAttribute;
import org.fhlintstone.generator.structuredefinition.intermediate.ITypeInformation;
import org.fhlintstone.process.config.ProcessConfiguration;
import org.fhlintstone.process.config.StructureClassInstantiation;

/**
 * Default implementation of {@link IStructureDefinitionGenerator}.
 */
@Named
@XSlf4j
public class StructureDefinitionGenerator implements IStructureDefinitionGenerator {

    private final IAccessorProvider accessorProvider;
    private final ICodeEmitter codeEmitter;

    /**
     * Constructor for dependency injection.
     * @param accessorProvider the {@link IAccessorProvider} to use
     * @param codeEmitter the {@link ICodeEmitter} to use
     */
    @Inject
    public StructureDefinitionGenerator(IAccessorProvider accessorProvider, ICodeEmitter codeEmitter) {
        super();
        this.accessorProvider = accessorProvider;
        this.codeEmitter = codeEmitter;
    }

    @Override
    public void generate(ProcessConfiguration configuration, ITypeInformation typeInformation)
            throws GeneratorException {
        logger.entry(typeInformation);

        if (typeInformation.getTypeName() instanceof final ClassName className) {
            logger.info(
                    "Generating class {} for StructureDefinition {}",
                    typeInformation.getTypeName(),
                    typeInformation.getResourceURI());
            final var classData = createClassData(configuration, typeInformation, className);
            createAttributes(classData, typeInformation);
            this.codeEmitter.generate(classData);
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
    private ClassData createClassData(
            ProcessConfiguration configuration, ITypeInformation typeInformation, ClassName className) {
        logger.entry(className);
        final var classConfig = typeInformation.getConfiguration().orElseThrow();
        final var isAbstract = classConfig.getInstantiation() == StructureClassInstantiation.ABSTRACT;
        final var superClassName = typeInformation.getParentTypeName().orElseThrow();

        final var classData = ClassData.builder()
                .withOutputPath(configuration.getOutputPath())
                .withClassName(className)
                .withSuperclassName(superClassName)
                .withAbstractClasss(isAbstract)
                .withStructureDefinitionURL(typeInformation.getResourceURI().toString())
                .withStructureDefinitionName(typeInformation.getDefinitionName())
                .withDescription(typeInformation.getDescription())
                .withClassAnnotation(typeInformation.getClassAnnotation())
                .build();
        return logger.exit(classData);
    }

    /**
     * Adds an attribute to the class data.
     * @throws GeneratorException
     */
    private void createAttributes(ClassData classData, ITypeInformation typeInformation) throws GeneratorException {
        logger.entry(classData);
        for (final var sourceAttribute : typeInformation.getAttributes()) {
            final var description = getAttributeDescription(sourceAttribute);
            final var annotations = getAttributeAnnotations(sourceAttribute);
            final var classAttribute = ClassAttribute.builder()
                    .withName(sourceAttribute.getJavaName())
                    .withElementId(sourceAttribute.getElementId())
                    .withAttributeType(sourceAttribute.getAttributeType())
                    .withPrimitiveType(getAttributePrimitiveType(sourceAttribute))
                    .withModelTypes(sourceAttribute.getModelTypes())
                    .withMultiple(sourceAttribute.getMax() != 1)
                    .withDescription(description)
                    .withAnnotations(annotations)
                    .build();
            classData.addAttribute(classAttribute);
            // TODO #48 generate accessors for attributes
        }
        logger.exit();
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
     * @throws GeneratorException
     */
    private Collection<IClassAttributeAnnotation> getAttributeAnnotations(ITypeAttribute attribute)
            throws GeneratorException {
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
     * @throws GeneratorException
     */
    private IClassAttributeAnnotation generateAttributeAnnotationChild(ITypeAttribute attribute)
            throws GeneratorException {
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
            childAnnotationBuilder.withParameter("type", modelTypes.toArray((new TypeName[] {})));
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
            return logger.exit(this.accessorProvider
                    .provideFrameworkTypeLocator()
                    .determinePrimitiveType(attribute.getAttributeType()));
        }
    }
}
