Extension: TestSingleExtension
Id: test-extension-single
Context: Patient
Title: "Single Extension"
Description: "Complex Extension (used with multiplicity 0..1)"
* ^url = "http://fhlintstone.org/test/pkg0011/test-extension-single"
* extension contains 
    fieldOne 0..* and
    fieldTwo 0..1 and
    fieldThree 1..* and
    fieldFour 1..1
* extension[fieldOne]
  * ^definition = "The formal definition of fieldOne."
  * ^short = "Field: One"
  * ^comment = "A comment on a fieldOne."
  * value[x] only string
* extension[fieldTwo]
  * value[x] only date
  * ^definition = "The formal definition of fieldTwo."
  * ^short = "Field: Two"
  * ^comment = "A comment on a fieldTwo."
* extension[fieldThree]
  * value[x] only integer
  * ^definition = "The formal definition of fieldThree."
  * ^short = "Field: Three"
  * ^comment = "A comment on a fieldThree."
* extension[fieldFour]
  * value[x] only boolean  
  * ^definition = "The formal definition of fieldFour."
  * ^short = "Field: Four"
  * ^comment = "A comment on a fieldFour."

Extension: TestMultipleExtension
Id: test-extension-multiple
Context: Patient
Title: "Multiple Extension"
Description: "Complex Extension (used with multiplicity 0..*)"
* ^url = "http://fhlintstone.org/test/pkg0011/test-extension-multiple"
* extension contains 
    fieldFive 0..* and
    fieldSix 0..1 and
    fieldSeven 1..* and
    fieldEight 1..1
* extension[fieldFive]
  * value[x] only Period
  * ^definition = "The formal definition of fieldFive."
  * ^short = "Field: Five"
  * ^comment = "A comment on a fieldFive."
* extension[fieldSix]
  * value[x] only Coding
  * ^definition = "The formal definition of fieldSix."
  * ^short = "Field: Six"
  * ^comment = "A comment on a fieldSix."
* extension[fieldSeven]
  * value[x] only CodeableConcept
  * ^definition = "The formal definition of fieldSeven."
  * ^short = "Field: Seven"
  * ^comment = "A comment on a fieldSeven."
* extension[fieldEight]
  * value[x] only Quantity  
  * ^definition = "The formal definition of fieldEight."
  * ^short = "Field: Eight"
  * ^comment = "A comment on a fieldEight."

