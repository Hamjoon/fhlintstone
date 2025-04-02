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

import java.io.File;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * The configuration of a package source (currently always a file, but might be extended to cover e.g. package
 * downloads in the future).
 */
public class PackageSource {

    @Parameter(name = "sourceFile")
    private File sourceFile = null;

    /**
     * Returns the source file
     * @return the source file
     */
    public File getSourceFile() {
        return this.sourceFile;
    }

    /**
     * Sets the source file
     * @param sourceFile the source file
     */
    public void setSourceFile(File sourceFile) {
        this.sourceFile = sourceFile;
    }
}
