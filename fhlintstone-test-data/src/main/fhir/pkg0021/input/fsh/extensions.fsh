Extension: TestSimpleExtension
Id: test-extension-simple
Context: Patient
Title: "Simple Extension"
Description: "Simple Extension"
* ^url = "http://fhlintstone.org/test/pkg0021/test-extension-simple"
* value[x] 0..1
* value[x] only string

Extension: TestComplexExtension
Id: test-extension-complex
Context: Patient
Title: "Complex Extension"
Description: "Complex Extension"
* ^url = "http://fhlintstone.org/test/pkg0021/test-extension-complex"
* extension contains 
    field-One 0..* and
    field-Two 0..1 and
    field-Three 1..* and
    field-Four 1..1
* extension[field-One]
  * ^definition = "The formal definition of fieldOne."
  * ^short = "Field: One"
  * ^comment = "A comment on a fieldOne."
  * value[x] only string
* extension[field-Two]
  * value[x] only date
  * ^definition = "The formal definition of fieldTwo."
  * ^short = "Field: Two"
  * ^comment = "A comment on a fieldTwo."
* extension[field-Three]
  * value[x] only integer
  * ^definition = "The formal definition of fieldThree."
  * ^short = "Field: Three"
  * ^comment = "A comment on a fieldThree."
* extension[field-Four]
  * value[x] only boolean  
  * ^definition = "The formal definition of fieldFour."
  * ^short = "Field: Four"
  * ^comment = "A comment on a fieldFour."
