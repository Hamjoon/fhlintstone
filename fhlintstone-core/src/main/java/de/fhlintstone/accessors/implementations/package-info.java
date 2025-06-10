/**
 * Core: HAPI Implementation Type Access.
 *
 * When generating code for a specific FHIR release, the generator needs
 * information about the HAPI structures extended by the the generated code. For
 * example, when producing an extended version of the Patient resource, the
 * generator needs to know the actual HAPI class that represents the base
 * Patient for the targeted FHIR release. The contents of this package provide
 * this kind of access.
 *
 * Because this implementation needs to access the underlying HAPI classes
 * directly, it is part of the accessor package.
 */
package de.fhlintstone.accessors.implementations;
