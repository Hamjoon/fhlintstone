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
 * The configuration used to generate an {@link Class} for a
 * FHIR <a href="https://hl7.org/fhir/structuredefinition.html">StructureDefinition</a>.
 */
public class StructureDefinitionClass {

    @Parameter(name = "structureDefinition", required = true)
    private URI structureDefinition = null;

    @Parameter(name = "targetNamespace")
    private String targetNamespace = null;

    @Parameter(name = "enumName", required = true)
    private String className = null;

    @Parameter(name = "instantiation")
    private String instantiation;

    /**
     * @return the URI of the StructureDefinition
     */
    public URI getStructureDefinition() {
        return this.structureDefinition;
    }

    /**
     * @param structureDefinition the URI of the StructureDefinition to set
     */
    public void setStructureDefinition(URI structureDefinition) {
        this.structureDefinition = structureDefinition;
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
     * @return the class name
     */
    public String getClassName() {
        return this.className;
    }

    /**
     * @param className the class name to set
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * @return the instantiation mode
     */
    public String getInstantiation() {
        return this.instantiation;
    }

    /**
     * @param instantiation the instantiation mode to set
     */
    public void setInstantiation(String instantiation) {
        this.instantiation = instantiation;
    }
}
