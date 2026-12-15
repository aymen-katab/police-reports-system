# Police Reports and Cases Management System (نظام إدارة البلاغات والقضايا الشرطية)

Advanced OOP course project, Libyan Academy, Jabal Al-Akhdar branch, Fall 2026. Sprint 2.

## التشغيل

1. أنشئ مشروع Java عادي (Eclipse: File > New > Java Project) وانسخ مجلد `policesystem` إلى مجلد `src`.
2. أضف ملف SQLite JDBC (`sqlite-jdbc-3.36.0.3.jar`) إلى المشروع:
   - Eclipse: كليك يمين على المشروع > Build Path > Add External Archives.
   - NetBeans: كليك يمين على Libraries > Add JAR/Folder.
3. شغّل الكلاس `policesystem.Main`. تُنشأ قاعدة البيانات `police_system.db` تلقائياً عند أول تشغيل.

## حسابات الدخول الافتراضية

| الدور | اسم المستخدم | كلمة المرور |
|---|---|---|
| رئيس المركز | chief | chief123 |
| الضابط | officer | officer123 |
| فرد الشرطة | police | police123 |

## حالات الاستخدام (من Sprint 1)

| الرقم | الحالة | أين |
|---|---|---|
| UC-01 | تسجيل الدخول | LoginFrame |
| UC-02 | تسجيل بلاغ جديد | ReportFormPanel (فرد الشرطة) |
| UC-03 | البحث عن بلاغ | SearchPanel (الضابط ورئيس المركز) |
| UC-04 | إنشاء ملف قضية | SearchPanel (الضابط) |
| UC-05 | متابعة حالة القضية | CasesPanel (الضابط) |
| UC-06 | إدارة حسابات المستخدمين | UsersPanel (رئيس المركز) |

## هيكل المشروع

- `policesystem.model`: User (abstract) وPoliceMember وOfficer وStationChief وReport وCaseFile وCaseUpdate، والواجهات Describable وReportRegistrar وReportSearcher وCaseManager وAccountManager.
- `policesystem.dao`: DatabaseConnection (JDBC) وUserDao وReportDao وCaseDao.
- `policesystem.ui`: BasePanel (abstract) وLoginFrame وMainFrame والشاشات الأربع.
- `policesystem.exception`: PoliceSystemException وتحتها DatabaseException وValidationException وAuthenticationException.
- `policesystem.util`: Validator وPasswordUtil.
