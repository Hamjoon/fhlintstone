# FHIR packages provided by this module
 
| Name    | Tooling   | Contents |
| ------- | --------- | -------- |
| pkg0001 | manual    | empty package, minimal manifest, depends on R4 core only, no index |
| pkg0002 | manual    | empty package, minimal manifest, depends on R4 core and pkg0001, no index |
| pkg0003 | FSH/sushi | contains a code system and a value set, depends on R4 core only, no index |
| pkg0004 | manual    | empty package, minimal manifest w/o canonical URL, depends on R4 core only, no index |
| pkg0005 | manual    | INVALID package (no package folder) |
| pkg0006 | manual    | INVALID package (syntax error in package.json) |
| pkg0007 | manual    | empty package, minimal manifest, depends on R4 core with .X as patch dependency, no index |

When using FSH/sushi, the generated package files are currently checked into the Git repository because the tooling is (not) yet integrated into the Maven build process.

Since the [index file is optional](https://hl7.org/fhir/packages.html#2.1.10.4), not all packages contain an index.

# References

[HL7 FHIR Packages](https://hl7.org/fhir/packages.html)