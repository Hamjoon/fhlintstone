Profile: TestPatient
Id: test-patient
Parent: Patient
Title: "Test Patient"
Description: "Test Patient"
* ^url = "http://fhlintstone.org/test/pkg0017/test-patient"

* extension contains
    TestExtension named letter 0..1
* extension[TestExtension]
  * ^definition = "The formal definition of the Letter Extension."
  * ^short = "Letter"
  * ^comment = "A comment on the Letter Extension."
