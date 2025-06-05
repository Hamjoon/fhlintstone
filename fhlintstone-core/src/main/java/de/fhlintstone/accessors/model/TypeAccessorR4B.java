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
package de.fhlintstone.accessors.model;

import de.fhlintstone.accessors.IAccessorCache;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import org.hl7.fhir.r4b.model.DataType;
import org.hl7.fhir.r4b.model.IntegerType;
import org.hl7.fhir.r4b.model.StringType;

/**
 * Implementation of {@link ITypeAccessor} for FHIR release R4B.
 */
@EqualsAndHashCode(callSuper = true)
public class TypeAccessorR4B extends ElementAccessorR4B implements ITypeAccessor {

    private final DataType type;

    /**
     * Creates a new wrapper.
     *
     * @param cache the cache this accessor is managed by
     * @param type the FHIR Type to wrap
     */
    public TypeAccessorR4B(IAccessorCache cache, DataType type) {
        super(cache, type);
        this.type = type;
    }

    @Override
    public boolean isString() {
        return this.type instanceof StringType;
    }

    @Override
    public boolean isInteger() {
        return this.type instanceof IntegerType;
    }

    @Override
    public Optional<String> getValueAsString() {
        switch (this.type) {
            case final StringType stringType -> {
                return Optional.of(stringType.getValue());
            }
            case final IntegerType integerType -> {
                return Optional.of(integerType.getValue().toString());
            }
            default -> throw new IllegalArgumentException(String.format(
                    "Type %s is currently not supported.", this.type.getClass().getName()));
        }
    }
}
