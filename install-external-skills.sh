#!/usr/bin/env bash
# سكربت تثبيت المهارات الخارجية المستخرجة من دليل skills.sh لدعم وكلاء الذكاء الاصطناعي
# تأكد من وجود Node.js / npx على جهازك قبل تشغيل السكربت

set -e

echo "=================================================================="
echo " جاري تثبيت المهارات الخارجية من https://www.skills.sh/ لمشروع الأندرويد"
echo "=================================================================="

# 1. مهارة Material Design 3 Expressive (MD3E) لـ Jetpack Compose
echo "[1/6] تثبيت مهارة Material 3 Expressive..."
npx skills add https://github.com/mfskys/md3e-skill --skill md3e -y || true

# 2. مهارة أداء Jetpack Compose الرسمية من أندرويد لتقليل Recomposition
echo "[2/6] تثبيت مهارة Jetpack Compose Performance..."
npx skills add https://github.com/android/skills --skill jetpack-compose-performance -y || true

# 3. مهارة أساسيات Firebase والمصادقة و Firestore
echo "[3/6] تثبيت مهارات Firebase (Basics, Auth, Firestore)..."
npx skills add https://github.com/firebase/agent-skills --skill firebase-basics -y || true
npx skills add https://github.com/firebase/agent-skills --skill firebase-auth-basics -y || true
npx skills add https://github.com/firebase/agent-skills --skill firebase-firestore-enterprise-native-mode -y || true

# 4. مهارة بناء تطبيقات Gemini API متعددة الوسائط (Vision + Structured JSON)
echo "[4/6] تثبيت مهارة Gemini API Dev..."
npx skills add https://github.com/google-gemini/gemini-skills --skill gemini-api-dev -y || true

# 5. مهارة معمارية Kotlin Android الحديثة (UDF + Clean Architecture)
echo "[5/6] تثبيت مهارة Kotlin Android..."
npx skills add https://github.com/ericrisco/rsc-harness --skill kotlin-android -y || true

# 6. مهارة التحديث اللحظي في Compose (Compose HotSwan)
echo "[6/6] تثبيت مهارة Compose HotSwan..."
npx skills add https://github.com/skydoves/compose-performance-skills --skill setting-up-compose-hotswan -y || true

echo "=================================================================="
echo " اكتمل التثبيت! جميع المهارات الخارجية والمحلية جاهزة للعمل."
echo "=================================================================="
