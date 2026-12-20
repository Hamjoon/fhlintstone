# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.3.0]

### Added

### Changed

  - **Breaking:** The command line interface's configuration file format changed from XML to YAML.
    Existing configuration files must be converted to the equivalent YAML structure; there is no automatic conversion tool.
    See the user manual's "Command Line Interface" section for the new format, including the `--define`/`--pass-env` options for substitution variables.
    (Issue [#87](https://codeberg.org/Fhlintstone/fhlintstone/issues/87))
  - **Breaking:** The Maven plugin no longer reads its configuration from the POM's `<configuration>` element.
    It now reads the same YAML configuration file format as the command line interface, via a new `<configFile>` parameter (defaulting to `${project.basedir}/fhlintstone-config.yaml`).
    Substitution variables can be supplied via a new `<variables>` parameter, either as a direct `<key>`/`<value>` pair or as a `<passthrough>` of a named Maven expression (e.g. `project.basedir`).
    Existing POM `<configuration>` blocks must be converted to an external YAML file; there is no automatic conversion tool.
    See the user manual's "Maven Integration" section for the new format.
    (Issue [#87](https://codeberg.org/Fhlintstone/fhlintstone/issues/87))
  - The versions of dependencies and used tooling was updated to the latest stable versions available.
    Equalsverifier was excluded because the update caused unclear error messages that need to be investigated.
    (Issue [#280](https://codeberg.org/Fhlintstone/fhlintstone/issues/280))

### Deprecated

### Removed

### Fixed

### Security

## [0.2.1]

### Added

  - When generating fixed / pattern values, extensions (which are slices of the extension or modifierExtension) element are now processed as well.
    (Issue [#148](https://codeberg.org/Fhlintstone/fhlintstone/issues/148))
  - When creating a Coding from a generated enum, the version is now transferred if the underlying ValueSet/CodeSystem have a version set.
    (Issue [#253](https://codeberg.org/Fhlintstone/fhlintstone/issues/253))

### Changed

  - The versions of dependencies and used tooling was updated to the latest stable versions available.
    Javapoet was excluded due to API changes that need to be investigated.
    Equalsverifier was excluded because the update caused unclear error messages that need to be investigated.
    (Issue [#252](https://codeberg.org/Fhlintstone/fhlintstone/issues/252))

### Deprecated

(no entries)

### Removed

(no entries)

### Fixed

  - If the codes of a ValueSet contained whitespace, invalid constant names were generated 
    This issue has been fixed.
    (Issue [#228](https://codeberg.org/Fhlintstone/fhlintstone/issues/228))
  - The fixed value generation for extension slices was traversing too far down the extension tree
    This resulted in fixed values of (complex) extensions to be added to the generated top level class instead of the generated extension class.
    This issue has been fixed.
    (Issue [#255](https://codeberg.org/Fhlintstone/fhlintstone/issues/255))

### Security

(no entries)

## [0.2.0]

### Added

 - It is now possible to generate subclasses of parameterized classes. 
   For example, assume `Patient.gender` has been extended with an extension. 
   `Patient.gender` is represented as `org.hl7.fhir.r4.model.Enumeration<org.hl7.fhir.r4.model.Enumerations.AdministrativeGender>` in the HAPI `Patient` class. 
   To generate a nested subclass, it is now possible to specify a parameterized class as superclass in the configuration.
   (Issue [#178](https://codeberg.org/Fhlintstone/fhlintstone/issues/178))

 - It is now possible to add the resource version to the canonical URL by adding the `useVersion` parameter to the configuration.
   (Issue [#223](https://codeberg.org/Fhlintstone/fhlintstone/issues/223))

 - It is now possible to have multiple resources with the same canonical URI within the set of configured source packages.
   The generator will attempt to select the resource with the latest version in this case.
   (Issue [#181](https://codeberg.org/Fhlintstone/fhlintstone/issues/181))

### Changed

 - When the canonical URI of a resource is not unique within the configured packages, the error message reported now includes a list of the packages and resource files that cause the ambiguity.
   Note that the error message will occur much less frequently due to the changes introduced with Issue [#223](https://codeberg.org/Fhlintstone/fhlintstone/issues/223)
   (Issues [#23](https://codeberg.org/Fhlintstone/fhlintstone/issues/23), [#177](https://codeberg.org/Fhlintstone/fhlintstone/issues/177))

 - The versions of dependencies and used tooling was updated to the latest stable versions available.
   (Issue [#240](https://codeberg.org/Fhlintstone/fhlintstone/issues/240))

### Deprecated

(no entries)

### Removed

(no entries)

### Fixed

 - When a StructureDefinition made use of a single extension for multiple slices, only a single attribute was generated in the target class.
   This issue has been fixed.
   (Issue [#230](https://codeberg.org/Fhlintstone/fhlintstone/issues/230))

 - When generating an implementation class for a StructureDefinition with named slices, too many attributes were generated. 
   For example, in the demo project, for the `SpecializedPatient` element `Patient.link:duplicate`, a class with a type attribute was generated even though that attribute is already present in the parent class.
   This issue has been fixed.
   (Issue [#127](https://codeberg.org/Fhlintstone/fhlintstone/issues/127))

 - When an ElementDefinition profile reference contains a canonical URI that includes a version number, the code generation failrd with an error message stating that the URI was invalid.
   This issue has been fixed.
   (Issue [#219](https://codeberg.org/Fhlintstone/fhlintstone/issues/219))

 - When generating code for a StructureDefinition with a `coding` element that has a pattern or fixed value assigned to it, a warning was issued and the pattern value was omitted from the `create` method.
   This issue has been fixed.
   (Issue [#189](https://codeberg.org/Fhlintstone/fhlintstone/issues/189))

 - Several warnings in the generated StructureDefinition classes were removed.
   (Issue [#157](https://codeberg.org/Fhlintstone/fhlintstone/issues/157))

 - During a normal (and otherwise successful) code generation run, a number of warnings ("Unable to resolve class ...") were issued. 
   This issue has been fixed.
   (Issue [#190](https://codeberg.org/Fhlintstone/fhlintstone/issues/190))

### Security

(no entries)

## [0.1.0] - 2025-07-21

Initial release. Note that the release entry was created much later than the actual release.

[Unreleased]: https://codeberg.org/Fhlintstone/fhlintstone/milestones
[0.1.0]: https://codeberg.org/Fhlintstone/fhlintstone/releases/tag/release/0.1.0
[0.2.0]: https://codeberg.org/Fhlintstone/fhlintstone/releases/tag/release/0.2.0
[0.2.1]: https://codeberg.org/Fhlintstone/fhlintstone/releases/tag/release/0.2.1

