<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/bandeau-ar-sombre.svg">
    <img src="docs/images/bandeau-ar-clair.svg" alt="Licentaire. تراخيص مشروعك على هاتفك." width="100%">
  </picture>
</p>

<p align="center" dir="rtl"><b>لمشاريع JavaScript و Dart و Flutter.</b></p>

<p align="center" dir="rtl">
  <a href="#الوظائف">الوظائف</a> ·
  <b><a href="#التثبيت">التثبيت</a></b> ·
  <a href="#البناء">البناء</a> ·
  <a href="#الاختبار">الاختبار</a> ·
  <a href="#التنظيم">التنظيم</a> ·
  <a href="#المصادر">المصادر</a> ·
  <a href="https://github.com/achrafness/Licentaire">مستودع GitHub</a>
</p>

<p align="center">
  <img src="docs/images/badge-version.svg" alt="version 1.2.0">
  <img src="docs/images/badge-android-en.svg" alt="Android 8.0">
  <img src="docs/images/badge-langues-en.svg" alt="French, English">
  <img src="docs/images/badge-kotlin.svg" alt="Kotlin 2.4.21">
  <img src="docs/images/badge-compose.svg" alt="Jetpack Compose, Material 3">
  <img src="docs/images/badge-tests-en.svg" alt="100 tests">
</p>

<p align="center"><a href="README.md">Français</a> · <a href="README.en.md">English</a> · <b>العربية</b></p>

<div dir="rtl">

**اختر ملفًا واقرأ التراخيص.** يقرأ Licentaire المكتبات المباشرة لمشروع صغير، ويسأل السجلّين العموميين npm و pub.dev عن رخصة كل مكتبة، ثم ينبّه إلى المكتبات التي لم تُصرَّح رخصتها.

</div>

<p align="center">
  <img src="docs/images/accueil.png" alt="الصفحة الرئيسية" width="24%">
  <img src="docs/images/inventaire.png" alt="الجرد" width="24%">
  <img src="docs/images/bibliotheque.png" alt="مكتبة واحدة" width="24%">
  <img src="docs/images/comparaison.png" alt="المقارنة" width="24%">
</p>

<div dir="rtl">

مشروع مصغّر بلغة Kotlin، المدرسة العليا ESTIN، السنة الجامعية 2026–2027. الموضوع: جرد المكتبات والتراخيص.

**فريق Al-many:** Achraf Abdelouadoud NESSIGHAOUI، Majd Takai Eddine ZEGHDAR، Abderrahemane SAHKI، Younes OUNIS (قائد الفريق)، Nasser Saleh Eddine BELKHIRI، Lotfi BAYARASSOU.

**المستودع:** https://github.com/achrafness/Licentaire

## الوظائف

1. **استيراد** ملف `package.json` أو `pubspec.yaml`، أو المجلد الذي يحتويه.
2. **استخراج** المكتبات المباشرة مع نسختها واستعمالها (تشغيل أو تطوير).
3. **سؤال** السجلّين العموميين npm و pub.dev.
4. **التعرّف** على الرخصة (عبارة SPDX أو نص حر) ووضعها في عائلة.
5. **التنبيه** إلى التراخيص غير المصرَّح بها والنقاط الأخرى التي يجب التحقق منها، مع بحث ومرشّحات.
6. **تصدير** الجرد بصيغة JSON.

وأيضًا: مقارنة جردين، وتصحيح رخصة يدويًا، وسياسة تراخيص للمشروع، ومراقبة أسبوعية مع إشعار (متوقفة في البداية).

واجهة التطبيق **بالفرنسية والإنجليزية**. تتبع لغة الهاتف، ويمكن اختيار لغة أخرى من الإعدادات. إذا كان الهاتف بلغة ثالثة، مثل العربية، تظهر الواجهة بالفرنسية.

لا يحلّل التطبيق شجرة المكتبات غير المباشرة، ولا يفحص الأمان، ولا يحدّث المكتبات. هو يعطي معلومات ولا يعوّض استشارة قانونية.

## التثبيت

يلزم هاتف بنظام Android 8.0 أو أحدث.

1. نزّل ملف [`Licentaire.apk`](https://github.com/achrafness/Licentaire/releases/latest/download/Licentaire.apk) وانسخه إلى الهاتف.
2. افتحه واقبل التثبيت من هذا المصدر.
3. اضغط على « Essayer avec un exemple » (جرّب مثالًا)، أو اختر ملفًا من مجلد `exemples`.

يلزم اتصال بالإنترنت للبحث عن التراخيص، ثم تبقى نتائج الجرد متاحة دون اتصال.

## البناء

يلزم JDK 21 و Android SDK 37.2.

</div>

```
git clone https://github.com/achrafness/Licentaire.git
cd Licentaire
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

<div dir="rtl">

## الاختبار

</div>

```
./gradlew :coeur:test
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

<div dir="rtl">

الاختبارات (100) لا تستعمل الإنترنت.

## التنظيم

- مجلد `coeur`: لغة Kotlin فقط دون Android. قراءة الملفات، عائلات التراخيص، المقارنة والتصدير.
- مجلد `app`: تطبيق Android. الشبكة، قاعدة البيانات، الإعدادات، الشاشات والمراقبة الأسبوعية.

## المصادر

قائمة المكتبات والمصادر الخارجية موجودة في [النسخة الفرنسية](README.md#sources).

</div>
