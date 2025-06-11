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

import de.fhlintstone.accessors.UnsupportedTypeException;
import java.util.Optional;

/**
 * Release-independent wrapper for the HAPI FHIR PrimitiveType model type.
 *
 * This interface and the corresponding implementations are used to make as much
 * of the rest of the core library release-independent, i.e. shield it from the
 * various HAPI FHIR release package differences.
 *
 * @see org.hl7.fhir.r4.model.PrimitiveType
 * @see org.hl7.fhir.r4b.model.PrimitiveType
 * @see org.hl7.fhir.r5.model.PrimitiveType
 */
public interface IPrimitiveTypeAccessor extends ITypeAccessor {

    /**
     * Determines whether the actual value is of the primitive data type supplied.
     *
     * @param type the type to check for
     *
     * @return <code>true</code> if the type is of the primitive data type supplied
     *
     */
    boolean isType(PrimitiveDatatype type);

    /**
     * Retrieves the value of the object as a string.
     *
     * @return the value as a string, or an empty {@link Optional} if the value is
     *         not present
     * @throws UnsupportedTypeException if the data type does not support
     *                                  representation as a string value
     */
    Optional<StringifiedValue> getStringifiedValue() throws UnsupportedTypeException;
}
