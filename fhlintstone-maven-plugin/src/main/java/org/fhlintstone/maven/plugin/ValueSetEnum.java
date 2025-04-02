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
package org.fhlintstone.maven.plugin;

import java.net.URI;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * The configuration used to generate an {@link Enum} for a
 * FHIR <a href="https://hl7.org/fhir/valueset.html">ValueSet</a>.
 */
public class ValueSetEnum {

    @Parameter(name = "valueSet", required = true)
    private URI valueSet = null;

    @Parameter(name = "targetNamespace")
    private String targetNamespace = null;

    @Parameter(name = "enumName", required = true)
    private String enumName = null;

    /**
     * @return the URI of the ValueSet
     */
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
