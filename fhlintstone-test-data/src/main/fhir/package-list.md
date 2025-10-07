# FHIR packages provided by this module

| Name    | Tooling   | Contents                                                                                                                                            |
|---------|-----------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| pkg0001 | manual    | empty package, minimal manifest, depends on R4 core only                                                                                            |
| pkg0002 | manual    | empty package, minimal manifest, depends on R4 core and pkg0001                                                                                     |
| pkg0003 | FSH/sushi | contains a code system and a value set, depends on R4 core only                                                                                     |
| pkg0004 | manual    | empty package, minimal manifest w/o canonical URL, depends on R4 core only                                                                          |
| pkg0005 | manual    | INVALID package (no package folder)                                                                                                                 |
| pkg0006 | manual    | INVALID package (syntax error in package.json)                                                                                                      |
| pkg0007 | manual    | empty package, minimal manifest, depends on R4 core with .X as patch dependency                                                                     |
| pkg0008 | FSH/sushi | contains a custom Logical Model, depends on R4 core only                                                                                            |
| pkg0009 | FSH/sushi | contains a Patient Profile with some adaptations to the standard structure, depends on R4 core only                                                 |
| pkg0010 | FSH/sushi | contains a Patient Profile with simple extensions, depends on R4 core only                                                                          |
| pkg0011 | FSH/sushi | contains a Patient Profile with with complex extensions, depends on R4 core only                                                                    |
| pkg0012 | FSH/sushi | contains a Address Profile with extensions to a string field, depends on R4 core only                                                               |
| pkg0013 | FSH/sushi | contains a Patient Profile with sliced name attributes                                                                                              |
| pkg0014 | FSH/sushi | contains a value set with referenced value set and code system concepts to test value intersection and unions                                       |
| pkg0015 | FSH/sushi | contains a value set with filters on a hierarchical code system                                                                                     |
| pkg0016 | FSH/sushi | contains profiles of Extensions, Resources and Datatypes to test annotation determination                                                           |
| pkg0017 | FSH/sushi | extension of Patient that refers to a ValueSet based on a CodeSystem                                                                                |
| pkg0018 | FSH/sushi | extension of Patient that contains a multi-type element                                                                                             |
| pkg0019 | FSH/sushi | two consecutive extensions of Patient with one extension each                                                                                       |
| pkg0020 | FSH/sushi | Patient profile with extensions to the Patient (top-level), the name (derived from a top-level class) and the contact (derived from a nested class) |
| pkg0021 | FSH/sushi | contains a Patient Profile with with simple and complex extensions with dashes in names, depends on R4 core only                                    |
| pkg0022 | FSH/sushi | contains a Patient Profile with nested extensions (complex extensions that in turn contain extensions)                                              |
| pkg0023 | FSH/sushi | contains a Patient Profile with fixed and pattern values                                                                                            |
| pkg0024 | FSH/sushi | contains a comprehensive profile used for the system integration test                                                                               |
| pkg0025 | FSH/sushi | contains a Patient Profile with an extended enum-based element (gender)                                                                             |
| pkg0026 | FSH/sushi | contains a Coverage Profile with nested slices on anonymous types                                                                                   |
| pkg0027 | FSH/sushi | contains a code system, value set and structure definition in different versions                                                                    |

When using FSH/sushi, the generated package files are currently checked into the Git repository because the tooling is (not) yet integrated into the Maven build process.

Caution: Always use `sushi -s` (or the Makefile) to ensure that a snapshot is generated. StructureDefinitions without snapshots are not supported at the moment.

Unless stated otherwise, none of the package files contains a pre-generated index file.

Since the [index file is optional](https://hl7.org/fhir/packages.html#2.1.10.4), not all packages contain an index.

# References

[HL7 FHIR Packages](https://hl7.org/fhir/packages.html)