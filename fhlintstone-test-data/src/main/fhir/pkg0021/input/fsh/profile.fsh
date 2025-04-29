Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with some complex extensions"
* ^url = "http://fhlintstone.org/test/pkg0021/test-patient"

* extension contains
    TestSimpleExtension   named simple-Ext  0..* and
    TestComplexExtension  named complex-Ext 0..1 

* extension[TestSimpleExtension]
  * ^definition = "The formal definition of the Simple Extension."
  * ^short = "Short: Simple"
  * ^comment = "A comment on a Simple Extension."

* extension[TestComplexExtension]
  * ^definition = "The formal definition of the Complex Extension."
  * ^short = "Short: Complex"
  * ^comment = "A comment on a Complex Extension."
