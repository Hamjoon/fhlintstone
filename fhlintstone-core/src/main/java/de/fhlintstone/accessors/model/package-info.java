/**
 * Core: HAPI Model Accessors.
 *
 * This package contains the actual accessors that hide the version-specific
 * HAPI implementations. Each FHIR type that is used by Fhlintstone is
 * represented by an interface that has version-specific implementation classes.
 * Only the methods required for the implementation of Fhlintstone are exposed.
 *
 * Because these implementations need to access the underlying HAPI classes
 * directly, they are part of the accessor package.
 */
package de.fhlintstone.accessors.model;
