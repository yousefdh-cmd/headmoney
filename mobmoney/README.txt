Mob Money - Minecraft 1.21.1 NeoForge

طريقة الحصول على ملف jar (مجانا عبر GitHub):
1. افتح حسابا في github.com وأنشئ مستودعا جديدا (New repository).
2. فك ضغط الملف، ثم ارفع محتويات مجلد mobmoney كلها (uploading an existing file).
   تأكد أن مجلد .github رُفع أيضا. إن لم يرفع: Add file > Create new file
   واكتب الاسم .github/workflows/build.yml والصق محتوى ذلك الملف.
3. افتح تبويب Actions وانتظر انتهاء build.
4. ادخل إلى النتيجة وحمل mobmoney-jar من قسم Artifacts، وفك ضغطه.
5. ضع ملف jar في مجلد mods (بعد تثبيت NeoForge 21.1).

أو على الحاسوب: ثبت JDK 21 و Gradle 8.10 ثم اكتب: gradle build
الملف يخرج في build/libs

إذا فشل البناء (علامة حمراء): انسخ رسالة الخطأ وأرسلها لي.
