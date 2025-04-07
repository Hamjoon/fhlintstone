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
package org.fhlintstone.generator.valueset;

import java.util.Optional;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * An enum constant representing a ValueSet value.
 */
@EqualsAndHashCode
@Builder(setterPrefix = "with")
public final class EnumConstant {

    /**
     * The name of the constant.
     */
    @Getter
    private final String constantName;

    /**
     * The code according to the FHIR definition.
     */
    @Getter
    private final String code;

    /**
     * The coding system according to the FHIR definition.
     */
    @Getter
    private final String system;

    /**
     * The display text according to the FHIR definition.
     */
    @Getter
    @Builder.Default
    private final Optional<String> display = Optional.empty();
}
