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

import com.google.common.collect.ImmutableMap;
import com.palantir.javapoet.ClassName;

/**
 * An annotation that is generated for an {@link IClassAttribute}.
 */
public interface IClassAttributeAnnotation {

    /**
     * Returns the annotation class.
     *
     * @return the annotation class
     */
    ClassName getAnnotation();

    /**
     * Returns the annotation parameters.
     *
     * @return the annotation parameters
     */
    ImmutableMap<String, Object> getParameters();
}
