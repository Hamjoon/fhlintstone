Profile: TestCoverage
Id: test-coverage
Parent: Coverage
Title: "Test Coverage"
Description: "Test Coverage"
* ^url = "http://fhlintstone.de/test/pkg0026/test-coverage"

* costToBeneficiary
  * ^slicing.discriminator.type = #value
  * ^slicing.discriminator.path = "testSlice"
  * ^slicing.rules              = #open
  * ^slicing.ordered            = false
* costToBeneficiary contains testSlice 0..1
* costToBeneficiary[testSlice]
  * type 1..1
  * extension contains FooExtension named fooExt 0..1
  * exception
    * ^slicing.discriminator.type = #value
    * ^slicing.discriminator.path = "nestedSlice"
    * ^slicing.rules              = #open
    * ^slicing.ordered            = false
  * exception contains nestedSlice 0..1
  * exception[nestedSlice]
    * period 1..1
    * extension contains BarExtension named barExt 0..1
