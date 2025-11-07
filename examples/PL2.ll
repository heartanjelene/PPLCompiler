declare i32 @printf(ptr, ...)
declare i32 @scanf(ptr, ...)

@.str.0 = private constant [3 x i8] c"%d\00"
@.str.1 = private constant [3 x i8] c"%s\00"
@.str.2 = private constant [5 x i8] c"true\00"
@.str.3 = private constant [6 x i8] c"false\00"

define i32 @main() {
  %slot_x_1 = alloca i32
  store i32 3, ptr %slot_x_1
  %slot_y_2 = alloca i32
  store i32 4, ptr %slot_y_2
  %load_x_3 = load i32, ptr %slot_x_1
  %load_y_4 = load i32, ptr %slot_y_2
  %add5 = add i32 %load_x_3, %load_y_4
  %gep6 = getelementptr inbounds [3 x i8], ptr @.str.0, i32 0, i32 0
  %printfi7 = call i32 @printf(ptr %gep6, i32 %add5)
  ret i32 0
}
