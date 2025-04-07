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
package org.fhlintstone.cli.config;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import java.net.URI;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * This class describes the configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
@Data
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class ValueSetEnum {

    /**
     * The URI of the ValueSet.
     */
    @XmlElement(name = "valueSet")
    private URI valueSet = null;

    /**
     * The target namespace.
     */
    @XmlElement(name = "targetNamespace")
    private String targetNamespace = null;

    /**
     * The enum name.
     */
    @XmlElement(name = "enumName")
    private String enumName = null;
}
