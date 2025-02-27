Logical: TestModel
Id: test-model
Parent: Element
Title: "A Logical Model"
Description: "A Logical Model For Testing With Some Fields"
* ^url = "http://the.name.space/fhlintstone/test/pkg0008/test-model"
* FieldOne 0..* string "any number of strings"
* FieldTwo 0..1 date "an optional date"
* FieldThree 1..* integer "one or multiple integers"
* FieldFour 1..1 boolean "exactly one boolean"
* FieldFive 0..1 BackboneElement "an optional structure"
  * FieldSix 0..1 date "with an an optional date"
  * FieldSeven 0..* string "and any number of strings"