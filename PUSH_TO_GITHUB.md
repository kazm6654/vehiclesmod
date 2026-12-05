# How to Push to GitHub

## Option 1: GitHub Desktop (أسهل)

1. حمل [GitHub Desktop](https://desktop.github.com/)
2. افتح البرنامج → **File > Add Local Repository**
3. اختر مجلد `D:\واي فاي`
4. اضغط **Publish repository**
5. سمّه `vehiclesmod` واجعله **Public**
6. اضغط **Publish Repository**

---

## Option 2: Command Line (إذا ثبت Git)

```bash
# ثبت Git من https://git-scm.com/

cd "D:\واي فاي"
git init
git add .
git commit -m "Initial commit: Vehicles Mod for NeoForge 1.21.1"

# إنشاء repo على GitHub.com ثم:
git remote add origin https://github.com/YOUR_USERNAME/vehiclesmod.git
git branch -M main
git push -u origin main
```

---

## بعد الرفع: تفعيل GitHub Actions

1. روح لريبو على GitHub
2. تبويب **Actions** → **I understand my workflows, go ahead and enable them**
3. GitHub Actions رح يشتغل تلقائياً على كل push

---

## إنشاء Release (للحصول على JAR جاهز)

### من واجهة GitHub:
1. تبويب **Releases** → **Create a new release**
2. **Tag version**: `v1.0.0`
3. **Release title**: `Vehicles Mod 1.0.0`
4. **Publish release**
5. GitHub Actions رح يبني ويرفع الـ JAR تلقائياً

### من Command Line:
```bash
git tag v1.0.0
git push origin v1.0.0
```

---

## روابط مهمة

- **Repo Settings**: `https://github.com/YOUR_USERNAME/vehiclesmod/settings`
- **Actions**: `https://github.com/YOUR_USERNAME/vehiclesmod/actions`
- **Releases**: `https://github.com/YOUR_USERNAME/vehiclesmod/releases`

---

## ملاحظات

- الـ workflow يشتغل على `push` للـ `main`/`master` ועל `tags` اللي تبدأ بـ `v*`
- الـ JAR يرفع كـ **Artifact** (تحمله من Actions) وكم **Release Asset** (من Releases)
- غير `YOUR_USERNAME` لاسم مستخدمك على GitHub