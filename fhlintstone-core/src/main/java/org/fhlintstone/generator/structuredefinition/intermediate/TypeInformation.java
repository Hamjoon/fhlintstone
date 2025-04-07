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
package org.fhlintstone.generator.structuredefinition.intermediate;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.TypeName;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.fhlintstone.fhir.ClassAnnotation;
import org.fhlintstone.process.config.StructureDefinitionClassConfiguration;
import org.hl7.fhir.instance.model.api.IBaseResource;

/**
 * An {@link ITypeInformationBuilder} for a type that is provided by the HAPI
 * framework.
 */
@EqualsAndHashCode
@Builder(setterPrefix = "with")
public final class TypeInformation implements ITypeInformation {

    @Getter
    private final URI resourceURI;

    @Getter
    private final IBaseResource resource;

    @Getter
    private final boolean generated;

    @Getter
    private final TypeName typeName;

    @Getter
    private final String definitionName;

    @Getter
    @Builder.Default
    private final Optional<String> description = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<ClassAnnotation> classAnnotation = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<StructureDefinitionClassConfiguration> configuration = Optional.empty();

    @Getter
    @Builder.Default
    private final Optional<TypeName> parentTypeName = Optional.empty();

    private final List<ITypeAttribute> attributeList = new ArrayList<>();

    @Override
    public ImmutableList<ITypeAttribute> getAttributes() {
        return ImmutableList.copyOf(this.attributeList);
    }

    /**
     * Adds an attribute to the type information.
     *
     * @param attribute the attribute to add
     */
    public void addAttribute(ITypeAttribute attribute) {
        this.attributeList.add(attribute);
    }
}
