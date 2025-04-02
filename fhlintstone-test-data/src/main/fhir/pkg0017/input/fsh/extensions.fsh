Extension: TestExtension
Id: test-extension
Context: Patient
Title: "Extension with ValueSet Binding"
Description: "Extension with ValueSet Binding"
* ^url = "http://fhlintstone.org/test/pkg0017/test-extension"
* extension contains
    letter 0..1 and
    class 0..1 and
    validity 1..1

* extension[letter]
  * ^definition = "The formal definition of the letter."
  * ^short = "Letter"
  * value[x] only string
  * value[x] from FhlintstoneTestLettersVS (required)

* extension[class]
  * ^definition = "A demonstration of a Java keyword as a FHIR element name."
  * ^short = "Class"
  * value[x] only string

* extension[validity]
  * ^definition = "The formal definition of the validity period."
  * ^short = "Validity"
  * ^comment = "A comment on the validity period."
  * value[x] only Period
