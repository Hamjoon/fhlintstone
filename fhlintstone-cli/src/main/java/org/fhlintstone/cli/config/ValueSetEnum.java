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

import jakarta.xml.bind.annotation.XmlElement;
import java.net.URI;

/**
 * This class describes the configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
public class ValueSetEnum {

    private URI valueSet = null;
    private String targetNamespace = null;
    private String enumName = null;

    /**
     * @return the URI of the ValueSet
     */
    @XmlElement(name = "valueSet")
    public URI getValueSet() {
        return this.valueSet;
    }

    /**
     * @param valueSet the URI of the ValueSet to set
     */
    public void setValueSet(URI valueSet) {
        this.valueSet = valueSet;
    }

    /**
     * @return the target namespace
     */
    @XmlElement(name = "targetNamespace")
    public String getTargetNamespace() {
        return this.targetNamespace;
    }

    /**
     * @param targetNamespace the target namespace to set
     */
    public void setTargetNamespace(String targetNamespace) {
        this.targetNamespace = targetNamespace;
    }

    /**
     * @return the enum name
     */
    @XmlElement(name = "enumName")
    public String getEnumName() {
        return this.enumName;
    }

    /**
     * @param enumName the enum name to set
     */
    public void setEnumName(String enumName) {
        this.enumName = enumName;
    }
}
