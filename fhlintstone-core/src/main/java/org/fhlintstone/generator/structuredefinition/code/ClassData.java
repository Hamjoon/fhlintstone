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
package org.fhlintstone.generator.structuredefinition.code;

import com.google.common.collect.ImmutableList;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.fhlintstone.fhir.ClassAnnotation;

/**
 * Default implementation of {@link IClassData}.
 */
@EqualsAndHashCode
@Builder(setterPrefix = "with")
public final class ClassData implements IClassData {

    @Getter
    private final String outputPath;

    @Getter
    private final ClassName className;

    @Getter
    private final TypeName superclassName;

    @Getter
    private final boolean abstractClasss;

    @Getter
    private final String structureDefinitionName;

    @Getter
    private final String structureDefinitionURL;

    @Getter
    private final Optional<String> description;

    @Getter
    private final Optional<ClassAnnotation> classAnnotation;

    private final List<IClassAttribute> attributeList = new ArrayList<>();

    @Override
    public ImmutableList<IClassAttribute> getAttributes() {
        return ImmutableList.copyOf(this.attributeList);
    }

    /**
     * Adds an attribute to the class.
     *
     * @param attribute the attribute to add
     */
    public void addAttribute(IClassAttribute attribute) {
        this.attributeList.add(attribute);
    }
}
