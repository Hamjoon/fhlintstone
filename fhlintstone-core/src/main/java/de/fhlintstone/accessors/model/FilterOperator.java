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

/**
 * This type represents the known values in
 * <ul>
 * <li>{@link org.hl7.fhir.r4.model.CodeSystem.FilterOperator}</li>
 * <li>{@link org.hl7.fhir.r4b.model.Enumerations.FilterOperator}</li>
 * <li>{@link org.hl7.fhir.r5.model.Enumerations.FilterOperator}</li>
 * </ul>
 */
public enum FilterOperator {
    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-.61">&equals;</a>
     */
    EQUAL,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-is-a">is-a</a>
     */
    ISA,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-descendent-of">descendent-of</a>
     */
    DESCENDENTOF,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-is-not-a">is-not-a</a>
     */
    ISNOTA,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-regex">regex</a>
     */
    REGEX,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-in">in</a>
     */
    IN,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-not-in">not-in</a>
     */
    NOTIN,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-generalizes">generalizes</a>
     */
    GENERALIZES,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-child-of">child-of</a>
     */
    CHILDOF,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-descendent-leaf">descendent-leaf</a>
     */
    DESCENDENTLEAF,

    /**
     * @see <a href="https://www.hl7.org/fhir/codesystem-filter-operator.html#filter-operator-exists">exists</a>
     */
    EXISTS;

    /**
     * Determines the enum value from the string representation
     * @param value the string representation of the resource type
     * @return the corresponding enum representation
     */
    public static FilterOperator fromString(String value) {
        return switch (value) {
            case "=" -> EQUAL;
            case "is-a" -> ISA;
            case "descendent-of" -> DESCENDENTOF;
            case "is-not-a" -> ISNOTA;
            case "regex" -> REGEX;
            case "in" -> IN;
            case "not-in" -> NOTIN;
            case "generalizes" -> GENERALIZES;
            case "child-of" -> CHILDOF;
            case "descendent-leaf" -> DESCENDENTLEAF;
            case "exists" -> EXISTS;
            default -> throw new IllegalArgumentException(String.format("Unknown FilterOperator %s", value));
        };
    }

    /**
     * Determines the string representation of an enum value
     * @return the corresponding string representation
     */
    @Override
    public String toString() {
        return switch (this) {
            case EQUAL -> "equal";
            case ISA -> "is-a";
            case DESCENDENTOF -> "descendent-of";
            case ISNOTA -> "is-not-a";
            case REGEX -> "regex";
            case IN -> "in";
            case NOTIN -> "not-in";
            case GENERALIZES -> "generalizes";
            case EXISTS -> "child-of";
            case CHILDOF -> "descendent-leaf";
            case DESCENDENTLEAF -> "exists";
        };
    }
}
