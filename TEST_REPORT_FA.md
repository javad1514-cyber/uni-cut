# گزارش آزمون UNI 0.6.0

## آزمون موتور Java
مجموعه آزمون دودویی شامل چیدمان MaxRects، کنترل تعداد قطعات، محدوده ورق، فاصله تیغ، چرخش، رد قطعه بزرگ‌تر از ورق، محاسبه شاخه و 250 چیدمان تصادفی است.

برای اجرای آزمون با JDK:

```bash
mkdir -p build-test
javac -d build-test app/src/main/java/com/unicut/app/CutEngine.java tools/CutEngineSmokeTest.java
java -cp build-test CutEngineSmokeTest
```

## محدودیت گزارش
اجرای این آزمون‌ها معادل تأیید صنعتی برنامه نیست. ساخت APK، اجرای رابط Android روی گوشی، آزمون پایگاه داده روی دستگاه و تطبیق خروجی با برش واقعی کارگاه باید جداگانه انجام شوند.
