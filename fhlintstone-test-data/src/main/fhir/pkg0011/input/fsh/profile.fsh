Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient with some complex extensions"
* ^url = "http://fhlintstone.org/test/pkg0011/test-patient"

* extension contains
    TestSingleExtension   named singleExt   0..1 and
    TestMultipleExtension named multipleExt 0..*

* extension[TestSingleExtension]
  * ^definition = "The formal definition of the Single Extension."
  * ^short = "Short: Single"
  * ^comment = "A comment on a Single Extension."

* extension[TestMultipleExtension]
  * ^definition = "The formal definition of the Multiple Extension."
  * ^short = "Short: Multiple"
  * ^comment = "A comment on a Multiple Extension."
